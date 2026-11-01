package com.nderitu.ecommerce.service;

import com.nderitu.ecommerce.dto.CategoryDTO;
import com.nderitu.ecommerce.entity.Category;
import com.nderitu.ecommerce.exceptions.ConflictException;
import com.nderitu.ecommerce.exceptions.ResourceNotFoundException;
import com.nderitu.ecommerce.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public CategoryDTO createCategory(CategoryDTO categoryDto) {
        String categoryName = categoryDto.categoryName().trim();
        if (categoryRepository.existsByCategoryNameIgnoreCase(categoryName)) {
            throw new ConflictException("Category '" + categoryName + "' already exists");
        }

        Category category = toEntity(categoryDto);
        Category savedCategory = categoryRepository.save(category);
        log.info("Created Category: {} of ID: {}", savedCategory.getCategoryName(), savedCategory.getId());
        return toDTO(savedCategory);
    }

    @Override
    @Transactional
    public CategoryDTO editCategory(Long id, CategoryDTO categoryDTO) {
        String categoryName = categoryDTO.categoryName().trim();

        //find that existing Category, then modify it
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category doesn't exist"));

        if (categoryRepository.existsByCategoryNameIgnoreCaseAndIdNot(categoryName, id)) {
            throw new ConflictException("Category '" + categoryName + "' already exists");
        }

        category.setCategoryName(categoryName);
        category.setCategoryDescription(categoryDTO.categoryDescription() != null ? categoryDTO.categoryDescription().trim() : null);

        Category updatedCategory = categoryRepository.save(category);
        log.info("Updated Category of ID: {}", updatedCategory.getId());

        return toDTO(updatedCategory);
    }

    @Override
    @Transactional
    public void deleteCategory(Long categoryId) {
        if (!categoryRepository.existsById(categoryId)) {
            throw new ResourceNotFoundException("Category does not exist");
        }
        categoryRepository.deleteById(categoryId);
        log.info("Deleted category of ID: {}", categoryId);

    }

    @Override
    @Transactional(readOnly = true)
    public List<CategoryDTO> getAllCategories() {
        return categoryRepository.findAll()
                .stream()
                .map(this::toDTO)
                .toList();

    }

    private Category toEntity(CategoryDTO dto) {
        Category category = new Category();

        category.setCategoryName(dto.categoryName().trim());
        category.setCategoryDescription(dto.categoryDescription() != null ? dto.categoryDescription().trim() : null);
        return category;
    }

    private CategoryDTO toDTO(Category category) {
        return new CategoryDTO(
                category.getId(),
                category.getCategoryName(),
                category.getCategoryDescription()
        );
    }
}