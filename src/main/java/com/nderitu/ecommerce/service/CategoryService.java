package com.nderitu.ecommerce.service;

import com.nderitu.ecommerce.dto.CategoryDTO;
import com.nderitu.ecommerce.entity.Category;

import java.util.List;

public interface CategoryService {

    CategoryDTO createCategory(CategoryDTO categoryDto);

    void deleteCategory(Long categoryId);

    CategoryDTO editCategory(Long id, CategoryDTO categoryDTO);

    List<CategoryDTO> getAllCategories();
}
