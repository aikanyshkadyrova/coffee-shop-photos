package com.example.demo.controller;

import com.example.demo.exception.ValidationException;
import com.example.demo.model.Order;
import com.example.demo.service.CategoryService;
import com.example.demo.service.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Customer UI (client flow): see the menu, place an order, track and cancel it.
 */
@Controller
public class CustomerController {

    private final CategoryService categoryService;
    private final OrderService orderService;

    public CustomerController(CategoryService categoryService, OrderService orderService) {
        this.categoryService = categoryService;
        this.orderService = orderService;
    }

    // Home page: menu grouped by categories + order form
    @GetMapping("/")
    public String menu(Model model) {
        model.addAttribute("categories", categoryService.getMenu());
        return "index";
    }

    // The order form sends fields: customerName, phone and qty_<itemId> for every item
    @PostMapping("/order")
    public String placeOrder(@RequestParam String customerName,
                             @RequestParam String phone,
                             @RequestParam Map<String, String> params,
                             Model model) {
        try {
            Map<Long, Integer> quantities = readQuantities(params);
            Long orderId = orderService.placeOrder(customerName, phone, quantities);
            return "redirect:/order/" + orderId + "?phone=" + encode(phone.trim());
        } catch (ValidationException e) {
            // show the menu again with the error message and the entered data
            model.addAttribute("error", e.getMessage());
            model.addAttribute("customerName", customerName);
            model.addAttribute("phone", phone);
            model.addAttribute("categories", categoryService.getMenu());
            return "index";
        }
    }

    // Order details (opened after ordering or from the tracking page)
    @GetMapping("/order/{id}")
    public String showOrder(@PathVariable Long id, @RequestParam String phone, Model model) {
        Order order = orderService.getOrderForCustomer(id, phone);
        model.addAttribute("order", order);
        return "order";
    }

    @PostMapping("/order/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, @RequestParam String phone) {
        orderService.cancelByCustomer(id, phone);
        return "redirect:/order/" + id + "?phone=" + encode(phone.trim());
    }

    // Tracking page: the customer enters order number and phone
    @GetMapping("/track")
    public String trackForm() {
        return "track";
    }

    @GetMapping("/track/find")
    public String findOrder(@RequestParam Long orderId, @RequestParam String phone) {
        return "redirect:/order/" + orderId + "?phone=" + encode(phone.trim());
    }

    /** Reads all "qty_<id>" fields into a map: item id -> quantity. */
    private Map<Long, Integer> readQuantities(Map<String, String> params) {
        Map<Long, Integer> quantities = new LinkedHashMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getKey().startsWith("qty_")) {
                Long itemId = Long.parseLong(entry.getKey().substring(4));
                String value = entry.getValue().trim();
                try {
                    quantities.put(itemId, value.isEmpty() ? 0 : Integer.parseInt(value));
                } catch (NumberFormatException e) {
                    throw new ValidationException("Quantity must be a whole number.");
                }
            }
        }
        return quantities;
    }

    // "+" in a phone number must be encoded in the URL, otherwise it becomes a space
    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
