package com.buynest.catalog.repository;

import com.buynest.catalog.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CategoryRepository extends JpaRepository<Category, UUID> {
    
    Optional<Category> findByName(String name);
    
    boolean existsByName(String name);
    
    List<Category> findByIsActiveTrue();
    
    List<Category> findByParentCategoryIsNullAndIsActiveTrue();
    
    List<Category> findByParentCategoryCategoryIdAndIsActiveTrue(UUID parentCategoryId);
    
    List<Category> findByParentCategoryCategoryId(UUID parentCategoryId);
    
    @Query("SELECT c FROM Category c WHERE c.isActive = true ORDER BY c.name")
    List<Category> findAllActiveCategories();
    
    @Query("SELECT c FROM Category c WHERE c.parentCategory IS NULL ORDER BY c.name")
    List<Category> findRootCategories();
    
    @Query("SELECT c FROM Category c WHERE c.parentCategory.id = :parentId ORDER BY c.name")
    List<Category> findByParentCategoryId(UUID parentId);
}
