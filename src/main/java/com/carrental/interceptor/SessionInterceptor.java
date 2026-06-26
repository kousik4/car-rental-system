package com.carrental.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class SessionInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession();

        // 1. Protect Admin Routes
        if (uri.startsWith("/admin") && !uri.equals("/admin/login") && !uri.equals("/admin/login/submit")) {
            if (session.getAttribute("loggedInAdmin") == null) {
                response.sendRedirect("/admin/login?error=Please login first as Admin.");
                return false;
            }
        }

        // 2. Protect Customer Dashboard / Booking / Profile Routes
        if ((uri.startsWith("/customer") || uri.startsWith("/bookings") || uri.startsWith("/profile")) 
            && !uri.startsWith("/login") && !uri.startsWith("/register")) {
            if (session.getAttribute("loggedInUser") == null) {
                response.sendRedirect("/login?error=Please login first.");
                return false;
            }
        }

        return true;
    }
}
