package com.survey.service;

// Key Highlights of `QuotePhotographService`
//   **Batch Loading (`findByQuoteIds`)**: Loads all photos for all displayed quotes in **one single SQL query** 
// instead of firing an extra query per table row (avoiding the N+1 query bottleneck).
//   **Zero External JARs**: Uses `javax.imageio.ImageIO` and `java.awt.Graphics2D` to create crisp 160px JPEG thumbnails on upload.
//   **Transaction Safety**: If the PostgreSQL `INSERT` fails for any reason, the newly written files are immediately deleted from 
// disk so orphan files never accumulate on your Oracle Cloud volume.
//
//<FollowUp>
//Next, we need the **Image Servlet** to serve these files to the browser, plus the updates to **`QuoteController.java`** and **`quotes.xhtml`**. 
//Could you share `QuoteController.java` and `quotes.xhtml` so I can wire everything cleanly into your existing dialogs and table?
//</FollowUp>

import com.survey.model.QuotePhotograph;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.*;
import java.time.OffsetDateTime;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.imageio.IIOImage;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.io.ByteArrayOutputStream;

@Named
@ApplicationScoped
public class QuotePhotographService extends BaseDatabaseService {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(QuotePhotographService.class.getName());
    private static final int THUMB_MAX_DIMENSION = 160;
    private static final int FULL_MAX_DIMENSION = 1600;
    private static final float FULL_JPEG_QUALITY = 0.85f;

    public List < QuotePhotograph > findByQuoteId(int quoteId) throws SQLException {
        String sql = "SELECT quote_photograph_id, quote_id, organisation_id, original_filename, " +
            "storage_filename, thumbnail_filename, content_type, file_size_bytes, " +
            "caption, display_order, uploaded_at " +
            "FROM public.quote_photograph WHERE quote_id = ? " +
            "ORDER BY display_order ASC, quote_photograph_id ASC";

        List < QuotePhotograph > photos = new ArrayList < > ();
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quoteId);
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    photos.add(mapRow(rs));
                }
            }
        }
        return photos;
    }

    public Map < Integer, List < QuotePhotograph >> findByQuoteIds(Collection < Integer > quoteIds) throws SQLException {
        Map < Integer, List < QuotePhotograph >> result = new HashMap < > ();
        if(quoteIds == null || quoteIds.isEmpty()) {
            return result;
        }

        String placeholders = String.join(",", Collections.nCopies(quoteIds.size(), "?"));
        String sql = "SELECT quote_photograph_id, quote_id, organisation_id, original_filename, " +
            "storage_filename, thumbnail_filename, content_type, file_size_bytes, " +
            "caption, display_order, uploaded_at " +
            "FROM public.quote_photograph WHERE quote_id IN (" + placeholders + ") " +
            "ORDER BY quote_id ASC, display_order ASC, quote_photograph_id ASC";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            int idx = 1;
            for(Integer id: quoteIds) {
                ps.setInt(idx++, id);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while(rs.next()) {
                    QuotePhotograph photo = mapRow(rs);
                    result.computeIfAbsent(photo.getQuoteId(), k -> new ArrayList<>()).add(photo);
                }
            }
        }
        return result;
    }

    public QuotePhotograph savePhotograph(int quoteId, Integer organisationId, String originalFilename,
        String contentType, byte[] imageBytes) throws IOException, SQLException {
        Path baseDir = Paths.get(getPhotoStorageDir());
        Path fullDir = baseDir.resolve("full");
        Path thumbDir = baseDir.resolve("thumbs");
        Files.createDirectories(fullDir);
        Files.createDirectories(thumbDir);

        BufferedImage decoded = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if(decoded == null) {
            throw new IOException("Unsupported or unreadable image format");
        }

        byte[] bytesToStore = imageBytes;
        String storedContentType = contentType;
        String extension = resolveExtension(originalFilename, contentType);

        if(decoded.getWidth() > FULL_MAX_DIMENSION || decoded.getHeight() > FULL_MAX_DIMENSION) {
            bytesToStore = downscaleToJpeg(decoded, FULL_MAX_DIMENSION, FULL_JPEG_QUALITY);
            storedContentType = "image/jpeg";
            extension = ".jpg";
        }

        String uuid = UUID.randomUUID().toString();
        String storageFilename = uuid + extension;
        String thumbnailFilename = uuid + "_thumb.jpg";

        Path fullPath = fullDir.resolve(storageFilename);
        Path thumbPath = thumbDir.resolve(thumbnailFilename);

        // Write full-size (or downscaled) image
        Files.write(fullPath, bytesToStore);

        // Generate and write lightweight JPEG thumbnail
        createThumbnail(bytesToStore, thumbPath);

        String sql = "INSERT INTO public.quote_photograph " +
            "(quote_id, organisation_id, original_filename, storage_filename, thumbnail_filename, " +
            "content_type, file_size_bytes) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?) RETURNING quote_photograph_id, uploaded_at";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, quoteId);
            if(organisationId != null) {
                ps.setInt(2, organisationId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setString(3, originalFilename);
            ps.setString(4, storageFilename);
            ps.setString(5, thumbnailFilename);
            ps.setString(6, storedContentType);
            ps.setLong(7, bytesToStore.length);

            try (ResultSet rs = ps.executeQuery()) {
                if(rs.next()) {
                    QuotePhotograph photo = new QuotePhotograph();
                    photo.setQuotePhotographId(rs.getInt("quote_photograph_id"));
                    photo.setQuoteId(quoteId);
                    photo.setOrganisationId(organisationId);
                    photo.setOriginalFilename(originalFilename);
                    photo.setStorageFilename(storageFilename);
                    photo.setThumbnailFilename(thumbnailFilename);
                    photo.setContentType(storedContentType);
                    photo.setFileSizeBytes((long) bytesToStore.length);
                    photo.setDisplayOrder(0);
                    photo.setUploadedAt(rs.getObject("uploaded_at", OffsetDateTime.class));
                    return photo;
                }
            }
        } catch (SQLException e) {
            // Roll back disk files if database insert fails
            Files.deleteIfExists(fullPath);
            Files.deleteIfExists(thumbPath);
            throw e;
        }
        return null;
    }

    public void deletePhotograph(QuotePhotograph photo) throws SQLException {
        if(photo == null || photo.getQuotePhotographId() == null) {
            return;
        }

        String sql = "DELETE FROM public.quote_photograph WHERE quote_photograph_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, photo.getQuotePhotographId());
            ps.executeUpdate();
        }

        // Remove files from disk after DB deletion succeeds
        try {
            Path baseDir = Paths.get(getPhotoStorageDir());
            Files.deleteIfExists(baseDir.resolve("full").resolve(photo.getStorageFilename()));
            Files.deleteIfExists(baseDir.resolve("thumbs").resolve(photo.getThumbnailFilename()));
        } catch (IOException e) {
            logger.log(Level.WARNING, "Deleted DB record but failed to remove image files from disk for photo ID " + photo.getQuotePhotographId(), e);
        }
    }

    public void updateCaption(int quotePhotographId, Integer organisationId, String caption) throws SQLException {
        String trimmed = (caption != null && !caption.isBlank()) ? caption.trim() : null;
        String sql = "UPDATE public.quote_photograph SET caption = ? " +
            "WHERE quote_photograph_id = ? AND organisation_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            if(trimmed != null) {
                ps.setString(1, trimmed);
            } else {
                ps.setNull(1, Types.VARCHAR);
            }
            ps.setInt(2, quotePhotographId);
            if(organisationId != null) {
                ps.setInt(3, organisationId);
            } else {
                ps.setNull(3, Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }

    public Path resolveImagePath(String type, String filename) {
        if(filename == null || filename.contains("..") || filename.contains("/") || filename.contains("\\")) {
            return null;
        }
        String subFolder = "thumb".equalsIgnoreCase(type) ? "thumbs" : "full";
        return Paths.get(getPhotoStorageDir(), subFolder, filename);
    }

    public String buildClipboardDataUri(QuotePhotograph photo) {
        if(photo == null || photo.getStorageFilename() == null) {
            return null;
        }
        Path imagePath = resolveImagePath("full", photo.getStorageFilename());
        if(imagePath == null || !Files.exists(imagePath)) {
            return null;
        }
        try {
            BufferedImage original = ImageIO.read(imagePath.toFile());
            if(original == null) {
                byte[] raw = Files.readAllBytes(imagePath);
                String mime = (photo.getContentType() != null) ? photo.getContentType() : "image/jpeg";
                return "data:" + mime + ";base64," + Base64.getEncoder().encodeToString(raw);
            }

            int maxWidth = 650;
            BufferedImage output = original;
            if(original.getWidth() > maxWidth) {
                int newHeight = (int) Math.round((double) original.getHeight() * maxWidth / original.getWidth());
                BufferedImage scaled = new BufferedImage(maxWidth, newHeight, BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = scaled.createGraphics();
                g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g2d.drawImage(original, 0, 0, maxWidth, newHeight, null);
                g2d.dispose();
                output = scaled;
            } else if(original.getType() != BufferedImage.TYPE_INT_RGB) {
                BufferedImage rgb = new BufferedImage(original.getWidth(), original.getHeight(), BufferedImage.TYPE_INT_RGB);
                Graphics2D g2d = rgb.createGraphics();
                g2d.drawImage(original, 0, 0, null);
                g2d.dispose();
                output = rgb;
            }

            java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
            ImageIO.write(output, "jpg", baos);
            String base64 = Base64.getEncoder().encodeToString(baos.toByteArray());
            return "data:image/jpeg;base64," + base64;
        } catch (IOException e) {
            logger.log(Level.WARNING, "Failed to encode photo for clipboard: " + photo.getStorageFilename(), e);
            return null;
        }
    }

    private byte[] downscaleToJpeg(BufferedImage original, int maxDimension, float quality) throws IOException {
        int origWidth = original.getWidth();
        int origHeight = original.getHeight();
        double scale = Math.min((double) maxDimension / origWidth, (double) maxDimension / origHeight);
        int targetWidth = Math.max(1, (int) Math.round(origWidth * scale));
        int targetHeight = Math.max(1, (int) Math.round(origHeight * scale));

        BufferedImage resized = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(original, 0, 0, targetWidth, targetHeight, null);
        g2d.dispose();

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        Iterator < ImageWriter > writers = ImageIO.getImageWritersByFormatName("jpg");
        if(!writers.hasNext()) {
            ImageIO.write(resized, "jpg", baos);
            return baos.toByteArray();
        }

        ImageWriter writer = writers.next();
        try (ImageOutputStream ios = ImageIO.createImageOutputStream(baos)) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();
            if(param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
            }
            writer.write(null, new IIOImage(resized, null, null), param);
        } finally {
            writer.dispose();
        }
        return baos.toByteArray();
    }

    private void createThumbnail(byte[] imageBytes, Path thumbPath) throws IOException {
        BufferedImage original = ImageIO.read(new ByteArrayInputStream(imageBytes));
        if(original == null) {
            throw new IOException("Unsupported or unreadable image format");
        }

        int origWidth = original.getWidth();
        int origHeight = original.getHeight();
        double scale = Math.min((double) THUMB_MAX_DIMENSION / origWidth, (double) THUMB_MAX_DIMENSION / origHeight);
        int targetWidth = Math.max(1, (int) Math.round(origWidth * scale));
        int targetHeight = Math.max(1, (int) Math.round(origHeight * scale));

        BufferedImage resized = new BufferedImage(targetWidth, targetHeight, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2d = resized.createGraphics();
        g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2d.drawImage(original, 0, 0, targetWidth, targetHeight, null);
        g2d.dispose();

        ImageIO.write(resized, "jpg", thumbPath.toFile());
    }

    private String resolveExtension(String filename, String contentType) {
        if(filename != null && filename.contains(".")) {
            String ext = filename.substring(filename.lastIndexOf('.')).toLowerCase();
            if(ext.matches("\\.(jpg|jpeg|png|webp|gif)")) {
                return ext;
            }
        }
        if("image/png".equalsIgnoreCase(contentType)) return ".png";
        if("image/webp".equalsIgnoreCase(contentType)) return ".webp";
        return ".jpg";
    }

    private QuotePhotograph mapRow(ResultSet rs) throws SQLException {
        QuotePhotograph photo = new QuotePhotograph();
        photo.setQuotePhotographId(rs.getInt("quote_photograph_id"));
        photo.setQuoteId(rs.getInt("quote_id"));
        int orgId = rs.getInt("organisation_id");
        photo.setOrganisationId(rs.wasNull() ? null : orgId);
        photo.setOriginalFilename(rs.getString("original_filename"));
        photo.setStorageFilename(rs.getString("storage_filename"));
        photo.setThumbnailFilename(rs.getString("thumbnail_filename"));
        photo.setContentType(rs.getString("content_type"));
        photo.setFileSizeBytes(rs.getLong("file_size_bytes"));
        photo.setCaption(rs.getString("caption"));
        photo.setDisplayOrder(rs.getInt("display_order"));
        photo.setUploadedAt(rs.getObject("uploaded_at", OffsetDateTime.class));
        return photo;
    }

    public int getClipboardMaxPhotos() {
        try (java.io.InputStream in = Thread.currentThread()
                .getContextClassLoader()
                .getResourceAsStream("survey.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                String val = props.getProperty("quote.clipboard.max.photos");
                if (val != null && !val.isBlank()) {
                    int parsed = Integer.parseInt(val.trim());
                    if (parsed > 0) {
                        return parsed;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return 5;
    }
}
