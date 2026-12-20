package com.example.demo.controller;

import com.example.demo.model.OrderStatus;
import com.example.demo.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Staff panel (Barista, Cashier): see active orders and move them to the next status.
 * Staff cannot change the menu, categories or employees.
 */
@Controller
@RequestMapping("/staff")
public class StaffController {

    private final OrderService orderService;

    public StaffController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public String activeOrders(Model model) {
        model.addAttribute("orders", orderService.getActive());
        return "staff/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String changeStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        orderService.changeStatus(id, status);
        return "redirect:/staff";
    }
}
