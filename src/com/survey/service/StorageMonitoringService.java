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
import java.lang.management.ManagementFactory;
import java.time.Duration;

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

            Path tomeeLogsDir = resolveTomeeLogsDir();
            long tomeeLogsBytes = calculateDirectorySize(tomeeLogsDir);
            int tomeeLogsFileCount = countFiles(tomeeLogsDir);
            String topLogFilesJson = buildTopFilesJson(tomeeLogsDir, 10);

            String sql = "INSERT INTO public.system_storage_log (" +
                         "total_file_count, full_dir_bytes, thumbs_dir_bytes, total_photos_bytes, " +
                         "partition_total_bytes, partition_usable_bytes, partition_used_bytes, " +
                         "tomee_logs_file_count, tomee_logs_dir_bytes, " +
                         "org_usage_json, top_files_json, top_log_files_json) " +
                         "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?::jsonb, ?::jsonb, ?::jsonb)";

            try (Connection conn = getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, totalFileCount);
                ps.setLong(2, fullBytes);
                ps.setLong(3, thumbsBytes);
                ps.setLong(4, totalPhotosBytes);
                ps.setLong(5, partitionTotal);
                ps.setLong(6, partitionUsable);
                ps.setLong(7, partitionUsed);
                ps.setInt(8, tomeeLogsFileCount);
                ps.setLong(9, tomeeLogsBytes);
                ps.setString(10, orgUsageJson);
                ps.setString(11, topFilesJson);
                ps.setString(12, topLogFilesJson);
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

    public List<com.survey.model.StorageLogEntry> findRecentLogs(int limit) throws SQLException {
        String sql = "SELECT log_id, recorded_at, total_file_count, full_dir_bytes, thumbs_dir_bytes, " +
                     "total_photos_bytes, partition_total_bytes, partition_usable_bytes, partition_used_bytes, " +
                     "tomee_logs_file_count, tomee_logs_dir_bytes, " +
                     "org_usage_json::text, top_files_json::text, top_log_files_json::text " +
                     "FROM public.system_storage_log " +
                     "ORDER BY recorded_at DESC LIMIT ?";

        List<com.survey.model.StorageLogEntry> logs = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    com.survey.model.StorageLogEntry entry = new com.survey.model.StorageLogEntry();
                    entry.setLogId(rs.getInt("log_id"));
                    entry.setRecordedAt(rs.getObject("recorded_at", java.time.OffsetDateTime.class));
                    entry.setTotalFileCount(rs.getInt("total_file_count"));
                    entry.setFullDirBytes(rs.getLong("full_dir_bytes"));
                    entry.setThumbsDirBytes(rs.getLong("thumbs_dir_bytes"));
                    entry.setTotalPhotosBytes(rs.getLong("total_photos_bytes"));
                    entry.setPartitionTotalBytes(rs.getLong("partition_total_bytes"));
                    entry.setPartitionUsableBytes(rs.getLong("partition_usable_bytes"));
                    entry.setPartitionUsedBytes(rs.getLong("partition_used_bytes"));
                    entry.setOrgStats(parseOrgJson(rs.getString("org_usage_json")));
                    entry.setTopFiles(parseTopFilesJson(rs.getString("top_files_json")));
                    entry.setTomeeLogsFileCount(rs.getInt("tomee_logs_file_count"));
                    entry.setTomeeLogsDirBytes(rs.getLong("tomee_logs_dir_bytes"));
                    entry.setTopLogFiles(parseTopFilesJson(rs.getString("top_log_files_json")));
                    logs.add(entry);
                }
            }
        }
        return logs;
    }

    private List<com.survey.model.StorageLogEntry.OrgStat> parseOrgJson(String jsonText) {
        List<com.survey.model.StorageLogEntry.OrgStat> list = new ArrayList<>();
        if (jsonText == null || jsonText.isBlank()) {
            return list;
        }
        try (jakarta.json.JsonReader reader = jakarta.json.Json.createReader(new java.io.StringReader(jsonText))) {
            jakarta.json.JsonArray arr = reader.readArray();
            for (jakarta.json.JsonValue val : arr) {
                jakarta.json.JsonObject obj = val.asJsonObject();
                list.add(new com.survey.model.StorageLogEntry.OrgStat(
                    obj.getString("organisation", "Unknown"),
                    obj.getInt("photo_count", 0),
                    obj.getJsonNumber("full_size_bytes").longValue()
                ));
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Failed to parse org_usage_json", e);
        }
        return list;
    }

    private List<com.survey.model.StorageLogEntry.FileStat> parseTopFilesJson(String jsonText) {
        List<com.survey.model.StorageLogEntry.FileStat> list = new ArrayList<>();
        if (jsonText == null || jsonText.isBlank()) {
            return list;
        }
        try (jakarta.json.JsonReader reader = jakarta.json.Json.createReader(new java.io.StringReader(jsonText))) {
            jakarta.json.JsonArray arr = reader.readArray();
            for (jakarta.json.JsonValue val : arr) {
                jakarta.json.JsonObject obj = val.asJsonObject();
                list.add(new com.survey.model.StorageLogEntry.FileStat(
                    obj.getString("filename", ""),
                    obj.getJsonNumber("bytes").longValue()
                ));
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Failed to parse top_files_json", e);
        }
        return list;
    }

    private Path resolveTomeeLogsDir() {
        String catalinaBase = System.getProperty("catalina.base");
        if (catalinaBase == null || catalinaBase.isBlank()) {
            catalinaBase = System.getProperty("catalina.home");
        }
        if (catalinaBase == null || catalinaBase.isBlank()) {
            return Paths.get("/opt/tomee/logs");
        }
        return Paths.get(catalinaBase, "logs");
    }

    public String getSystemUptime() {
        try {
            String content = Files.readString(Path.of("/proc/uptime")).trim();
            double uptimeSeconds = Double.parseDouble(content.split("\\s+")[0]);
            return formatDuration(Duration.ofSeconds((long) uptimeSeconds));
        } catch (Exception e) {
            return "Unavailable";
        }
    }
    
    public String getTomeeUptime() {
        long uptimeMillis = ManagementFactory.getRuntimeMXBean().getUptime();
        return formatDuration(Duration.ofMillis(uptimeMillis));
    }
    
    private String formatDuration(Duration d) {
        long days = d.toDays();
        int hours = d.toHoursPart();
        int minutes = d.toMinutesPart();
        if (days > 0) {
            return String.format("%dd %02dh %02dm", days, hours, minutes);
        }
        return String.format("%02dh %02dm", hours, minutes);
    }

    public String getPostgresUptime() {
        String sql = "SELECT EXTRACT(EPOCH FROM (now() - pg_postmaster_start_time()))::bigint";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                long uptimeSeconds = rs.getLong(1);
                return formatDuration(Duration.ofSeconds(uptimeSeconds));
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Failed to retrieve PostgreSQL uptime", e);
        }
        return "Unavailable";
    }

}

