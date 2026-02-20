package com.ecommerce.service;

public interface CategoryService {
	public void addCategory(String name);
	public void updateCategory(Long id, String name);
	public void deleteCategory(Long id);

}
