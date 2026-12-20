package com.example.demo.controller;

import com.example.demo.exception.ValidationException;
import com.example.demo.model.MenuItem;
import com.example.demo.service.CategoryService;
import com.example.demo.service.MenuItemService;
import com.example.demo.service.PhotoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

/**
 * Admin: CRUD for menu items.
 */
@Controller
@RequestMapping("/admin/menu-items")
public class AdminMenuItemController {

    private final MenuItemService menuItemService;
    private final CategoryService categoryService;
    private final PhotoService photoService;

    public AdminMenuItemController(MenuItemService menuItemService, CategoryService categoryService,
                                   PhotoService photoService) {
        this.menuItemService = menuItemService;
        this.categoryService = categoryService;
        this.photoService = photoService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("items", menuItemService.getAll());
        return "admin/menu-items";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        return showForm(new MenuItem(), model);
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        return showForm(menuItemService.getById(id), model);
    }

    @PostMapping("/save")
    public String save(@ModelAttribute MenuItem item,
                       @RequestParam(value = "photo", required = false) MultipartFile photo,
                       Model model) {
        try {
            // if a new photo was chosen, save the file and remember its path
            if (photo != null && !photo.isEmpty()) {
                item.setImageUrl(photoService.save(photo));
            }
            menuItemService.save(item);
            return "redirect:/admin/menu-items";
        } catch (ValidationException e) {
            model.addAttribute("error", e.getMessage());
            return showForm(item, model);
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        menuItemService.delete(id);
        return "redirect:/admin/menu-items";
    }

    // the form needs the item and the list of categories for the drop-down
    private String showForm(MenuItem item, Model model) {
        model.addAttribute("item", item);
        model.addAttribute("categories", categoryService.getAll());
        return "admin/menu-item-form";
    }
}
