package com.example.demo.controller;

import com.example.demo.model.OrderStatus;
import com.example.demo.service.EmployeeService;
import com.example.demo.service.MenuItemService;
import com.example.demo.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Admin panel home page (dashboard with statistics).
 */
@Controller
public class AdminController {

    private final OrderService orderService;
    private final MenuItemService menuItemService;
    private final EmployeeService employeeService;

    public AdminController(OrderService orderService, MenuItemService menuItemService,
                           EmployeeService employeeService) {
        this.orderService = orderService;
        this.menuItemService = menuItemService;
        this.employeeService = employeeService;
    }

    @GetMapping("/admin")
    public String dashboard(Model model) {
        model.addAttribute("totalOrders", orderService.countAll());
        model.addAttribute("newOrders", orderService.countByStatus(OrderStatus.NEW));
        model.addAttribute("preparingOrders", orderService.countByStatus(OrderStatus.PREPARING));
        model.addAttribute("readyOrders", orderService.countByStatus(OrderStatus.READY));
        model.addAttribute("revenue", orderService.totalRevenue());
        model.addAttribute("popularItems", orderService.popularItems());
        model.addAttribute("menuItemCount", menuItemService.getAll().size());
        model.addAttribute("employeeCount", employeeService.getAll().size());
        return "admin/dashboard";
    }
}
