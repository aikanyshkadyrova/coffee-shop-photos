package com.example.demo.config;

import com.example.demo.model.Employee;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Runs BEFORE every request to /staff/** and /admin/**.
 * - nobody logged in          -> go to the login page
 * - /admin and not a Manager  -> go to the staff panel
 */
@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String SESSION_USER = "user";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        Employee user = (Employee) request.getSession().getAttribute(SESSION_USER);
        String path = request.getRequestURI().substring(request.getContextPath().length());

        if (user == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return false; // stop: the controller is not called
        }
        if (path.startsWith("/admin") && !user.isManager()) {
            response.sendRedirect(request.getContextPath() + "/staff");
            return false;
        }
        return true; // allowed
    }
}
