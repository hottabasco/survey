package com.survey.config;

import com.survey.controller.LoginController;
import jakarta.inject.Inject;
import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Set;

public class AuthFilter implements Filter {

    private static final Set<String> EDIT_RESTRICTED_PATHS = Set.of(
        "/import.xhtml",
        "/datasets.xhtml",
        "/contractors.xhtml",
        "/quotes.xhtml"
    );

    private static final Set<String> ADMIN_RESTRICTED_PATHS = Set.of(
        "/users.xhtml",
        "/storage.xhtml",
        "/organisations.xhtml"
    );

    @Inject
    private LoginController loginController;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        String contextPath = request.getContextPath();
        String path = request.getRequestURI().substring(contextPath.length());

        boolean isLoginPage = path.startsWith("/login.xhtml");
        boolean isResetPage = path.startsWith("/reset-password.xhtml");
        boolean isRequestAccountPage = path.startsWith("/request-account.xhtml");
        boolean isResource = path.startsWith("/jakarta.faces.resource/") || path.startsWith("/resources/");
        boolean isQuotePhoto = path.startsWith("/quote-photo/");
        boolean isLoggedIn = (loginController != null && loginController.isLoggedIn());

        if (!isLoggedIn && !isLoginPage && !isResetPage && !isRequestAccountPage && !isResource) {
            response.sendRedirect(contextPath + "/login.xhtml");
            return;
        }

        if (isLoggedIn) {
            // Restrict editor pages to roles with edit capability
            if (EDIT_RESTRICTED_PATHS.contains(path) && !loginController.isCanEdit()) {
                response.sendRedirect(contextPath + "/index.xhtml");
                return;
            }
            // Restrict administrative pages strictly to roles with admin capability
            if (ADMIN_RESTRICTED_PATHS.contains(path) && !loginController.isAdmin()) {
                response.sendRedirect(contextPath + "/index.xhtml");
                return;
            }
        }

        if (!isResource && !isQuotePhoto) {
            response.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            response.setHeader("Pragma", "no-cache");
            response.setDateHeader("Expires", 0);
        }

        chain.doFilter(req, res);
    }
}
