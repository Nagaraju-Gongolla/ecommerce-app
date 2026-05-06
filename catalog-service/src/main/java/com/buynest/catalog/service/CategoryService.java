package com.buynest.catalog.service;

import com.buynest.catalog.entity.Category;
import com.buynest.catalog.repository.CategoryRepository;
import com.buynest.dto.catalog.CategoryRequest;
import com.buynest.dto.catalog.CategoryResponse;
import com.buynest.exception.BadRequestException;
import com.buynest.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Create a new category
     */
    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {
        // Check if category with same name exists
        if (categoryRepository.findByName(request.getName()).isPresent()) {
            throw new BadRequestException("Category already exists: " + request.getName());
        }

        Category parentCategory = null;
        if (request.getParentCategoryId() != null) {
            parentCategory = categoryRepository.findById(UUID.fromString(request.getParentCategoryId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found: " + request.getParentCategoryId()));
        }

        Category category = Category.builder()
                .name(request.getName())
                .description(request.getDescription())
                .parentCategory(parentCategory)
                .imageUrl(request.getImageUrl())
                .isActive(true)
                .build();

        Category savedCategory = categoryRepository.save(category);
        return mapToCategoryResponse(savedCategory);
    }

    /**
     * Get category by ID
     */
    public CategoryResponse getCategoryById(String categoryId) {
        Category category = categoryRepository.findById(UUID.fromString(categoryId))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryId));
        return mapToCategoryResponse(category);
    }

    /**
     * Get category by name
     */
    public CategoryResponse getCategoryByName(String name) {
        Category category = categoryRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + name));
        return mapToCategoryResponse(category);
    }

    /**
     * Get all active categories
     */
    public List<CategoryResponse> getAllActiveCategories() {
        return categoryRepository.findByIsActiveTrue().stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get root categories (categories without parent)
     */
    public List<CategoryResponse> getRootCategories() {
        return categoryRepository.findByParentCategoryIsNullAndIsActiveTrue().stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get subcategories
     */
    public List<CategoryResponse> getSubcategories(String parentCategoryId) {
        return categoryRepository.findByParentCategoryCategoryIdAndIsActiveTrue(UUID.fromString(parentCategoryId)).stream()
                .map(this::mapToCategoryResponse)
                .collect(Collectors.toList());
    }

    /**
     * Update category
     */
    @Transactional
    public CategoryResponse updateCategory(String categoryId, CategoryRequest request) {
        Category category = categoryRepository.findById(UUID.fromString(categoryId))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryId));

        // Check if name is being changed and if it's already taken
        if (!category.getName().equals(request.getName()) && categoryRepository.findByName(request.getName()).isPresent()) {
            throw new BadRequestException("Category already exists: " + request.getName());
        }

        // Update parent category if provided
        if (request.getParentCategoryId() != null) {
            Category parentCategory = categoryRepository.findById(UUID.fromString(request.getParentCategoryId()))
                    .orElseThrow(() -> new ResourceNotFoundException("Parent category not found: " + request.getParentCategoryId()));
            
            // Prevent circular reference
            if (parentCategory.getCategoryId().equals(category.getCategoryId())) {
                throw new BadRequestException("Category cannot be its own parent");
            }
            
            category.setParentCategory(parentCategory);
        }

        category.setName(request.getName());
        category.setDescription(request.getDescription());
        category.setImageUrl(request.getImageUrl());

        Category updatedCategory = categoryRepository.save(category);
        return mapToCategoryResponse(updatedCategory);
    }

    /**
     * Deactivate category
     */
    @Transactional
    public void deactivateCategory(String categoryId) {
        Category category = categoryRepository.findById(UUID.fromString(categoryId))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryId));
        
        // Deactivate all subcategories
        List<Category> subcategories = categoryRepository.findByParentCategoryCategoryId(UUID.fromString(categoryId));
        subcategories.forEach(sub -> {
            sub.setActive(false);
            categoryRepository.save(sub);
        });
        
        category.setActive(false);
        categoryRepository.save(category);
    }

    /**
     * Activate category
     */
    @Transactional
    public void activateCategory(String categoryId) {
        Category category = categoryRepository.findById(UUID.fromString(categoryId))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryId));
        category.setActive(true);
        categoryRepository.save(category);
    }

    /**
     * Delete category
     */
    @Transactional
    public void deleteCategory(String categoryId) {
        Category category = categoryRepository.findById(UUID.fromString(categoryId))
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryId));
        
        // Check if category has subcategories
        List<Category> subcategories = categoryRepository.findByParentCategoryCategoryId(UUID.fromString(categoryId));
        if (!subcategories.isEmpty()) {
            throw new BadRequestException("Cannot delete category with subcategories. Delete subcategories first.");
        }
        
        categoryRepository.delete(category);
    }

    /**
     * Check if category exists
     */
    public boolean categoryExists(String categoryId) {
        return categoryRepository.existsById(UUID.fromString(categoryId));
    }

    // Helper method for mapping entity to DTO
    private CategoryResponse mapToCategoryResponse(Category category) {
        CategoryResponse.CategoryResponseBuilder builder = CategoryResponse.builder()
                .categoryId(category.getCategoryId().toString())
                .name(category.getName())
                .description(category.getDescription())
                .imageUrl(category.getImageUrl())
                .isActive(category.isActive())
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt());

        if (category.getParentCategory() != null) {
            builder.parentCategoryId(category.getParentCategory().getCategoryId().toString());
            builder.parentCategoryName(category.getParentCategory().getName());
        }

        return builder.build();
    }
}
