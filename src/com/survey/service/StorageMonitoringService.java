package com.survey.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;
import java.io.IOException;
import java.nio.file.FileStore;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.stream.Stream;

@Named
@ApplicationScoped
public class StorageMonitoringService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(StorageMonitoringService.class.getName());

    private static class FileEntry {
        final String filename;
        final long bytes;

        FileEntry(String filename, long bytes) {
            this.filename = filename;
            this.bytes = bytes;
        }
    }

    public void runMonitoringAndLog() {
        try {
            Path baseDir = Paths.get(getPhotoStorageDir());
            Files.createDirectories(baseDir);

            Path fullDir = baseDir.resolve("full");
            Path thumbsDir = baseDir.resolve("thumbs");

            long fullBytes = calculateDirectorySize(fullDir);
            long thumbsBytes = calculateDirectorySize(thumbsDir);
            int totalFileCount = countFiles(baseDir);
            long totalPhotosBytes = fullBytes + thumbsBytes;

            FileStore store = Files.getFileStore(baseDir);
            long partitionTotal = store.getTotalSpace();
            long partitionUsable = store.getUsableSpace();
            long partitionUsed = partitionTotal - store.getUnallocatedSpace();

            String topFilesJson = buildTopFilesJson(fullDir, 15);
            String orgUsageJson = buildOrgUsageJson();

            String sql = "INSERT INTO public.system_storage_log (" +
                         "total_file_count, full_dir_bytes, thumbs_dir_bytes, total_photos_bytes, " +
                         "partition_total_bytes, partition_usable_bytes, partition_used_bytes, " +
                         "org_usage_json, top_files_json) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?::jsonb)";

            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, totalFileCount);
                ps.setLong(2, fullBytes);
                ps.setLong(3, thumbsBytes);
                ps.setLong(4, totalPhotosBytes);
                ps.setLong(5, partitionTotal);
                ps.setLong(6, partitionUsable);
                ps.setLong(7, partitionUsed);
                ps.setString(8, orgUsageJson);
                ps.setString(9, topFilesJson);
                ps.executeUpdate();
            }

            logger.info("Daily storage monitoring logged successfully: " + totalFileCount + " files, " + totalPhotosBytes + " bytes.");
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to run daily storage monitoring", e);
        }
    }

    private long calculateDirectorySize(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return 0L;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            return stream.filter(Files::isRegularFile)
                         .mapToLong(p -> {
                             try {
                                 return Files.size(p);
                             } catch (IOException e) {
                                 return 0L;
                             }
                         })
                         .sum();
        }
    }

    private int countFiles(Path dir) throws IOException {
        if (!Files.exists(dir)) {
            return 0;
        }
        try (Stream<Path> stream = Files.walk(dir)) {
            return (int) stream.filter(Files::isRegularFile).count();
        }
    }

    private String buildTopFilesJson(Path fullDir, int limit) throws IOException {
        if (!Files.exists(fullDir)) {
            return "[]";
        }
        List<FileEntry> entries = new ArrayList<>();
        try (Stream<Path> stream = Files.walk(fullDir)) {
            stream.filter(Files::isRegularFile).forEach(p -> {
                try {
                    entries.add(new FileEntry(p.getFileName().toString(), Files.size(p)));
                } catch (IOException ignored) {
                }
            });
        }
        entries.sort(Comparator.comparingLong((FileEntry e) -> e.bytes).reversed());

        StringBuilder json = new StringBuilder("[");
        int count = Math.min(limit, entries.size());
        for (int i = 0; i < count; i++) {
            FileEntry e = entries.get(i);
            if (i > 0) {
                json.append(",");
            }
            json.append("{\"filename\":\"").append(escapeJson(e.filename)).append("\",")
                .append("\"bytes\":").append(e.bytes).append("}");
        }
        json.append("]");
        return json.toString();
    }

    private String buildOrgUsageJson() throws SQLException {
        String sql = "SELECT o.organisation_name, " +
                     "COUNT(qp.quote_photograph_id) AS photo_count, " +
                     "COALESCE(SUM(qp.file_size_bytes), 0) AS full_size_bytes " +
                     "FROM public.organisation o " +
                     "LEFT JOIN public.quote_photograph qp ON o.organisation_id = qp.organisation_id " +
                     "GROUP BY o.organisation_name " +
                     "ORDER BY full_size_bytes DESC";

        StringBuilder json = new StringBuilder("[");
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            boolean first = true;
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                first = false;
                String orgName = rs.getString("organisation_name");
                int photoCount = rs.getInt("photo_count");
                long fullSizeBytes = rs.getLong("full_size_bytes");
                json.append("{\"organisation\":\"").append(escapeJson(orgName)).append("\",")
                    .append("\"photo_count\":").append(photoCount).append(",")
                    .append("\"full_size_bytes\":").append(fullSizeBytes).append("}");
            }
        }
        json.append("]");
        return json.toString();
    }

    private String escapeJson(String val) {
        if (val == null) {
            return "";
        }
        return val.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}

