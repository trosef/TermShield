package com.termshield.web;

import com.termshield.dao.XmlUserDao;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

public class AuthServlet extends HttpServlet {
    private static final String REMEMBER_COOKIE = "termshield_remember_user";
    private XmlUserDao users;

    @Override public void init() throws ServletException {
        try {
            users = new XmlUserDao(getServletContext());
        } catch (Exception e) {
            throw new ServletException("Unable to initialize user store", e);
        }
    }

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/logout".equals(request.getServletPath())) {
            logout(request, response);
            return;
        }
        if (request.getSession(false) != null && request.getSession(false).getAttribute("user") != null) {
            redirect(response, request, "/");
            return;
        }
        request.setAttribute("rememberedUsername", readRememberedUsername(request));
        request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        if ("/logout".equals(request.getServletPath())) {
            logout(request, response);
            return;
        }
        String username = trim(request.getParameter("username"));
        String password = request.getParameter("password");
        boolean registering = "register".equals(request.getParameter("mode"));
        String error = validateCredentials(username, password);
        try {
            if (error == null && registering && !users.register(username, password)) {
                error = "That username is already registered.";
            }
            if (error == null && !registering && !users.authenticate(username, password)) {
                error = "Invalid username or password.";
            }
        } catch (Exception e) {
            throw new ServletException("Unable to access user store", e);
        }
        if (error != null) {
            request.setAttribute("loginError", error);
            request.setAttribute("rememberedUsername", username);
            request.getRequestDispatcher("/WEB-INF/views/login.jsp").forward(request, response);
            return;
        }

        HttpSession session = request.getSession(true);
        session.setAttribute("user", username);
        if ("on".equals(request.getParameter("rememberMe"))) {
            Cookie cookie = new Cookie(REMEMBER_COOKIE, username);
            cookie.setMaxAge(60 * 60 * 24 * 7);
            cookie.setHttpOnly(true);
            cookie.setPath(cookiePath(request));
            response.addCookie(cookie);
        }
        redirect(response, request, "/");
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        HttpSession session = request.getSession(false);
        if (session != null) session.invalidate();
        if ("true".equals(request.getParameter("clearRemember"))) {
            Cookie cookie = new Cookie(REMEMBER_COOKIE, "");
            cookie.setMaxAge(0);
            cookie.setHttpOnly(true);
            cookie.setPath(cookiePath(request));
            response.addCookie(cookie);
        }
        redirect(response, request, "/login");
    }

    private String validateCredentials(String username, String password) {
        if (!username.matches("[A-Za-z0-9_.-]{3,40}")) return "Use 3-40 letters, numbers, dots, hyphens, or underscores for your username.";
        if (password == null || password.length() < 6 || password.length() > 72) return "Password must be 6-72 characters.";
        return null;
    }

    private String readRememberedUsername(HttpServletRequest request) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) return "";
        for (Cookie cookie : cookies) if (REMEMBER_COOKIE.equals(cookie.getName())) return cookie.getValue();
        return "";
    }

    private String cookiePath(HttpServletRequest request) {
        return request.getContextPath().isEmpty() ? "/" : request.getContextPath();
    }

    private void redirect(HttpServletResponse response, HttpServletRequest request, String path) throws IOException {
        response.sendRedirect(response.encodeRedirectURL(request.getContextPath() + path));
    }

    private String trim(String value) { return value == null ? "" : value.trim(); }
}
