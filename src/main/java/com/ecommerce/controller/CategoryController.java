package com.ecommerce.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.ecommerce.entity.Category;
import com.ecommerce.service.CategoryService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // ─── GET /api/categories ───────────────────────────────────────────────────
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        return ResponseEntity.ok(categoryService.getAllCategories());
    }

    // ─── POST /api/categories?name=Electronics ─────────────────────────────────
    @PostMapping
    public ResponseEntity<?> addCategory(@RequestParam String name) {
        try {
            categoryService.addCategory(name);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(Map.of("message", "Category '" + name + "' created successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── PUT /api/categories/{id}?name=NewName ─────────────────────────────────
    @PutMapping("/{id}")
    public ResponseEntity<?> updateCategory(@PathVariable Long id,
                                            @RequestParam String name) {
        try {
            categoryService.updateCategory(id, name);
            return ResponseEntity.ok(Map.of("message", "Category updated successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // ─── DELETE /api/categories/{id} ──────────────────────────────────────────
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteCategory(@PathVariable Long id) {
        try {
            categoryService.deleteCategory(id);
            return ResponseEntity.ok(Map.of("message", "Category deleted successfully"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
