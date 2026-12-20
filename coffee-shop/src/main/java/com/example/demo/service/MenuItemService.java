package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.exception.ValidationException;
import com.example.demo.model.MenuItem;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.MenuItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for menu items.
 */
@Service
public class MenuItemService {

    private static final int MAX_PRICE = 1000;

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;

    public MenuItemService(MenuItemRepository menuItemRepository, CategoryRepository categoryRepository) {
        this.menuItemRepository = menuItemRepository;
        this.categoryRepository = categoryRepository;
    }

    public List<MenuItem> getAll() {
        return menuItemRepository.findAll();
    }

    public MenuItem getById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Menu item with id " + id + " not found"));
    }

    /** Creates a new item (id == null) or updates an existing one. */
    public void save(MenuItem item) {
        validate(item);
        if (item.getId() == null) {
            menuItemRepository.insert(item);
        } else {
            getById(item.getId());
            menuItemRepository.update(item);
        }
    }

    public void delete(Long id) {
        getById(id);
        // Business rule: an item that is already in orders cannot be deleted (order history must stay)
        if (menuItemRepository.countInOrders(id) > 0) {
            throw new ValidationException("This item is used in orders. Mark it as unavailable instead of deleting.");
        }
        menuItemRepository.deleteById(id);
    }

    private void validate(MenuItem item) {
        if (item.getName() == null || item.getName().isBlank()) {
            throw new ValidationException("Item name is required.");
        }
        item.setName(item.getName().trim());
        if (item.getPrice() <= 0) {
            throw new ValidationException("Price must be greater than 0.");
        }
        if (item.getPrice() > MAX_PRICE) {
            throw new ValidationException("Price must not be more than " + MAX_PRICE + ".");
        }
        if (item.getCategoryId() == null || categoryRepository.findById(item.getCategoryId()).isEmpty()) {
            throw new ValidationException("Please choose an existing category.");
        }
    }
}
