package com.ecommerce.service;

import com.ecommerce.entity.Category;
import java.util.List;

public interface CategoryService {

    void addCategory(String name);

    void updateCategory(Long id, String name);

    void deleteCategory(Long id);

    List<Category> getAllCategories();
}
