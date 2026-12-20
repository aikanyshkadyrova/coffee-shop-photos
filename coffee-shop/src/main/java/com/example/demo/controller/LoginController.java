package com.example.demo.controller;

import com.example.demo.config.AuthInterceptor;
import com.example.demo.exception.ValidationException;
import com.example.demo.model.Employee;
import com.example.demo.service.EmployeeService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Login and logout for employees. The logged-in employee is kept in the HTTP session.
 */
@Controller
public class LoginController {

    private final EmployeeService employeeService;

    public LoginController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping("/login")
    public String loginForm() {
        return "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpServletRequest request, Model model) {
        try {
            Employee employee = employeeService.login(username, password);
            request.changeSessionId(); // new session id after login (protection from session fixation)
            request.getSession().setAttribute(AuthInterceptor.SESSION_USER, employee);
            // Manager -> admin panel, Barista/Cashier -> staff panel
            return employee.isManager() ? "redirect:/admin" : "redirect:/staff";
        } catch (ValidationException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("username", username);
            return "login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate(); // forget the user
        return "redirect:/";
    }
}
