package com.example.demo.service;

import com.example.demo.exception.NotFoundException;
import com.example.demo.exception.ValidationException;
import com.example.demo.model.Category;
import com.example.demo.model.MenuItem;
import com.example.demo.repository.CategoryRepository;
import com.example.demo.repository.MenuItemRepository;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Business logic for categories.
 */
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final MenuItemRepository menuItemRepository;

    // Constructor Injection: Spring passes both repositories
    public CategoryService(CategoryRepository categoryRepository, MenuItemRepository menuItemRepository) {
        this.categoryRepository = categoryRepository;
        this.menuItemRepository = menuItemRepository;
    }

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    public Category getById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Category with id " + id + " not found"));
    }

    /** Categories with their available items — used for the customer menu page (1:N). */
    public List<Category> getMenu() {
        List<Category> categories = categoryRepository.findAll();
        List<MenuItem> available = menuItemRepository.findAvailable();
        for (Category category : categories) {
            for (MenuItem item : available) {
                if (item.getCategoryId().equals(category.getId())) {
                    category.getItems().add(item);
                }
            }
        }
        // show only categories that have something to order
        categories.removeIf(c -> c.getItems().isEmpty());
        return categories;
    }

    /** Creates a new category (id == null) or updates an existing one. */
    public void save(Category category) {
        validate(category);
        if (category.getId() == null) {
            categoryRepository.insert(category);
        } else {
            getById(category.getId()); // check that it exists
            categoryRepository.update(category);
        }
    }

    public void delete(Long id) {
        getById(id);
        // Business rule: a category with menu items cannot be deleted
        if (categoryRepository.countMenuItems(id) > 0) {
            throw new ValidationException("This category still has menu items. Move or delete them first.");
        }
        categoryRepository.deleteById(id);
    }

    private void validate(Category category) {
        if (category.getName() == null || category.getName().isBlank()) {
            throw new ValidationException("Category name is required.");
        }
        category.setName(category.getName().trim());
        if (category.getName().length() > 50) {
            throw new ValidationException("Category name must be at most 50 characters.");
        }
        if (categoryRepository.existsByName(category.getName(), category.getId())) {
            throw new ValidationException("Category '" + category.getName() + "' already exists.");
        }
    }
}
