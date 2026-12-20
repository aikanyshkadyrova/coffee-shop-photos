package com.example.demo.config;

import com.example.demo.model.Employee;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

/**
 * Adds "currentUser" (the logged-in employee or null) to the model of every page,
 * so the menu can show the user's name and the Logout link.
 */
@ControllerAdvice
public class CurrentUserAdvice {

    @ModelAttribute("currentUser")
    public Employee currentUser(HttpSession session) {
        return (Employee) session.getAttribute(AuthInterceptor.SESSION_USER);
    }
}
