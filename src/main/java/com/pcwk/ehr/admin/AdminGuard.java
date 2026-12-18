package com.pcwk.ehr.admin;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

/** Authorize the resolved controller, independent of URL spelling or aliases. */
public class AdminGuard implements HandlerInterceptor {
    private static final SecureRandom RANDOM = new SecureRandom();
    static final String ADMIN = "npzy.adminId";
    static final String VERSION = "npzy.adminVersion";
    private static final String CSRF = "npzy.adminCsrf";
    private final AdminAuthService auth;

    public AdminGuard(AdminAuthService auth) { this.auth = auth; }

    private static String csrf(HttpSession session) {
        String token = (String)session.getAttribute(CSRF);
        if (token == null) {
            byte[] random = new byte[32];
            RANDOM.nextBytes(random);
            token = Base64.getUrlEncoder().withoutPadding().encodeToString(random);
            session.setAttribute(CSRF, token);
        }
        return token;
    }

    @Override
    public boolean preHandle(HttpServletRequest req, HttpServletResponse res, Object handler) throws Exception {
        if (!(handler instanceof HandlerMethod)) return true;
        HandlerMethod method = (HandlerMethod) handler;
        Class<?> type = method.getBeanType();
        HttpSession session = req.getSession(false);
        if (session != null && session.getAttribute("user") != null) {
            String user = (String)session.getAttribute("user");
            if (!auth.validMember(user, (Long)session.getAttribute("memberVersion"))) {
                session.invalidate();
                session = null;
            }
        }

        if (!type.getName().startsWith("com.pcwk.ehr.admin.")) return true;
        res.setHeader("Cache-Control", "private, no-store");
        res.setHeader("Referrer-Policy", "no-referrer");
        res.setHeader("X-Frame-Options", "DENY");
        res.setHeader("X-Content-Type-Options", "nosniff");
        res.setHeader("X-Robots-Tag", "noindex, nofollow");
        res.setHeader("Content-Security-Policy",
                "default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; object-src 'none'; frame-ancestors 'none'; base-uri 'none'; form-action 'self'");

        boolean signIn = type == AdminLoginController.class;
        String id = session == null ? null : (String)session.getAttribute(ADMIN);
        Long version = session == null ? null : (Long)session.getAttribute(VERSION);
        boolean loggedIn = auth.validAdmin(id, version);
        if (id != null && !loggedIn) {
            session.invalidate();
            session = null;
        }
        boolean read = "GET".equals(req.getMethod()) || "HEAD".equals(req.getMethod());
        if (!signIn && !loggedIn) {
            if (read) res.sendRedirect(req.getContextPath() + "/admin/login.do");
            else res.sendError(HttpServletResponse.SC_FORBIDDEN);
            return false;
        }
        if (signIn && loggedIn) {
            res.sendRedirect(req.getContextPath() + "/admin/dashboard.do");
            return false;
        }

        if (read && session == null) session = req.getSession(true);
        String expected = session == null ? null : csrf(session);
        if (!read) {
            String supplied = req.getParameter("adminCsrf");
            if (!"POST".equals(req.getMethod()) || expected == null || supplied == null ||
                    !MessageDigest.isEqual(expected.getBytes(StandardCharsets.UTF_8), supplied.getBytes(StandardCharsets.UTF_8))) {
                res.setStatus(HttpServletResponse.SC_FORBIDDEN);
                req.getRequestDispatcher("/WEB-INF/views/admin/expired.jsp").forward(req, res);
                return false;
            }
        }
        req.setAttribute("adminCsrf", expected);
        req.setAttribute("adminName", loggedIn ? id : null);
        return true;
    }
}
