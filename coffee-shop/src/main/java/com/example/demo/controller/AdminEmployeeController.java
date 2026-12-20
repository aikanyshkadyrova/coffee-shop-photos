package com.example.demo.controller;

import com.example.demo.config.AuthInterceptor;
import com.example.demo.exception.ValidationException;
import com.example.demo.model.Employee;
import com.example.demo.service.EmployeeService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * Admin: CRUD for employees.
 */
@Controller
@RequestMapping("/admin/employees")
public class AdminEmployeeController {

    private final EmployeeService employeeService;

    public AdminEmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("employees", employeeService.getAll());
        return "admin/employees";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(new Employee(), model);
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(employeeService.getById(id), model);
    }

    @PostMapping("/save")
    public String save(@ModelAttribute Employee employee, Model model) {
        try {
            employeeService.save(employee);
            return "redirect:/admin/employees";
        } catch (ValidationException e) {
            model.addAttribute("error", e.getMessage());
            return showForm(employee, model);
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id, HttpSession session) {
        Employee currentUser = (Employee) session.getAttribute(AuthInterceptor.SESSION_USER);
        employeeService.delete(id, currentUser.getId());
        return "redirect:/admin/employees";
    }

    private String showForm(Employee employee, Model model) {
        model.addAttribute("employee", employee);
        model.addAttribute("roles", EmployeeService.ROLES);
        return "admin/employee-form";
    }
}
