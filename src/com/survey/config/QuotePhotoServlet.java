package com.survey.config;

import com.survey.controller.LoginController;
import com.survey.service.QuotePhotographService;
import jakarta.inject.Inject;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class QuotePhotoServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    @Inject
    private QuotePhotographService photographService;

    @Inject
    private LoginController loginController;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Ensure user is logged in
        if (loginController == null || loginController.getCurrentUser() == null) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        // Expected URL format: /quote-photo/thumb/{filename} or /quote-photo/full/{filename}
        String pathInfo = req.getPathInfo();
        if (pathInfo == null || pathInfo.length() < 2) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String[] parts = pathInfo.substring(1).split("/", 2);
        if (parts.length != 2) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        String type = parts[0];     // "thumb" or "full"
        String filename = parts[1]; // UUID filename

        Path imagePath = photographService.resolveImagePath(type, filename);
        if (imagePath == null || !Files.exists(imagePath) || !Files.isRegularFile(imagePath)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Truncate milliseconds to whole seconds to match HTTP-date header precision
        long lastModified = (Files.getLastModifiedTime(imagePath).toMillis() / 1000L) * 1000L;
        long ifModifiedSince = req.getDateHeader("If-Modified-Since");

        resp.setHeader("Cache-Control", "private, no-cache");
        resp.setDateHeader("Last-Modified", lastModified);

        if (ifModifiedSince != -1 && lastModified <= ifModifiedSince) {
            resp.setStatus(HttpServletResponse.SC_NOT_MODIFIED);
            return;
        }

        String contentType = Files.probeContentType(imagePath);
        if (contentType == null) {
            contentType = "image/jpeg";
        }

        resp.setContentType(contentType);
        resp.setContentLengthLong(Files.size(imagePath));

        Files.copy(imagePath, resp.getOutputStream());
    }
}

