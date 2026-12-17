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
        Properties props = new Properties();
        try (InputStream input = Thread.currentThread().getContextClassLoader().getResourceAsStream("survey.properties")) {
            if (input == null) {
                throw new IllegalStateException("Missing survey.properties on classpath");
            }
            props.load(input);
            this.appProperties = props;
            this.dbUrl = props.getProperty("db.url");
            this.dbUser = props.getProperty("db.user");
            this.dbPassword = props.getProperty("db.password");
            this.photoStorageDir = props.getProperty("quote.photos.dir", "/var/app-data/quote-photos");
        } catch (IOException e) {
            throw new IllegalStateException("Failed to load survey.properties", e);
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
}

