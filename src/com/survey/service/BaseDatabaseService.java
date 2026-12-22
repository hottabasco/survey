package com.survey.service;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.OffsetDateTime;

public abstract class BaseDatabaseService implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final Logger logger = Logger.getLogger(BaseDatabaseService.class.getName());

    private String dbUrl;
    private String dbUser;
    private String dbPassword;
    private String photoStorageDir;
    private Properties appProperties;

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            logger.log(Level.SEVERE, "Error loading PostgreSQL JDBC driver", e);
        }
    }

    @PostConstruct
    public void init() {
        String rawEnv = System.getenv("SURVEY_ENV");
        String env = (rawEnv != null && !rawEnv.isBlank()) ? rawEnv.trim().toLowerCase() : "dev";
        String propsFilename = "survey-" + env + ".properties";

        Properties props = new Properties();
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        InputStream input = cl.getResourceAsStream(propsFilename);

        if (input == null) {
            logger.log(Level.WARNING, "{0} not found on classpath; falling back to survey.properties", propsFilename);
            propsFilename = "survey.properties";
            input = cl.getResourceAsStream(propsFilename);
        }

        if (input == null) {
            throw new IllegalStateException("Missing " + propsFilename + " on classpath");
        }

        try (InputStream stream = input) {
            props.load(stream);
            this.appProperties = props;
            this.dbUrl = getProperty("db.url", null);
            this.dbUser = getProperty("db.user", null);
            this.dbPassword = getProperty("db.password", null);
            this.photoStorageDir = getProperty("quote.photos.dir", "/var/app-data/quote-photos");
            logger.log(Level.INFO, "Loaded configuration from {0} (SURVEY_ENV={1})", new Object[]{propsFilename, env});
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load " + propsFilename, e);
        }
    }

    protected Connection getConnection() throws SQLException {
        return DriverManager.getConnection(dbUrl, dbUser, dbPassword);
    }

    protected String trimOrNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }

    protected String getPhotoStorageDir() {
        return photoStorageDir;
    }

    protected String getProperty(String key, String defaultValue) {
        String envKey = "SURVEY_" + key.toUpperCase().replace('.', '_');
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue.trim();
        }
        return (appProperties != null) ? appProperties.getProperty(key, defaultValue) : defaultValue;
    }

    public OffsetDateTime getLastDatabaseModified() {
        String sql = "SELECT last_db_modified FROM app_metadata WHERE id = 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getObject("last_db_modified", OffsetDateTime.class);
            }
        } catch (SQLException e) {
            logger.log(Level.WARNING, "Failed to retrieve last_db_modified timestamp", e);
        }
        return null;
    }

    public OffsetDateTime getLastDatabaseBackup() {
        String sql = "SELECT last_db_backup FROM app_metadata WHERE id = 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getObject("last_db_backup", OffsetDateTime.class);
            }
        } catch (SQLException e) {
            logger.log(Level.WARNING, "Failed to retrieve last_db_backup timestamp", e);
        }
        return null;
    }

}

