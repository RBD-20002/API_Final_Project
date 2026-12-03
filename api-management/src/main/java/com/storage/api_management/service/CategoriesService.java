package com.storage.api_management.service;

import com.storage.api_management.dto.CategoryCreateDTO;
import com.storage.api_management.dto.CategoryUpdateDTO;
import com.storage.api_management.entity.Category;
import com.storage.api_management.exception.ResourceNotFoundException;
import com.storage.api_management.exception.UnauthorizedAccessException;
import com.storage.api_management.repository.CategoryRepo;
import com.storage.api_management.repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CategoriesService {

    @Autowired
    private CategoryRepo categoryRepo;

    @Autowired
    private ProductRepo productRepo;

    private String getAuthenticatedUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    public List<Category> getCategoriesByAuthenticatedUser() {
        return categoryRepo.findByIdUser(getAuthenticatedUserId());
    }

    public List<Category> getCategoriesByUser(String idUser) {
        String authUserId = getAuthenticatedUserId();
        if (!authUserId.equals(idUser)) {
            throw new UnauthorizedAccessException("Unauthorized: Cannot access another user's categories");
        }
        return categoryRepo.findByIdUser(authUserId);
    }

    public Category createCategory(CategoryCreateDTO dto) {
        String authUserId = getAuthenticatedUserId();

        Category category = new Category();
        category.setCatName(dto.getCatName());
        category.setCatIconKey(dto.getCatIconKey());
        category.setIdUser(authUserId);

        return categoryRepo.save(category);
    }

    public Category updateCategory(CategoryUpdateDTO dto) {
        Category category = getCategoryById(dto.getIdCategory());
        category.setCatName(dto.getCatName());
        category.setCatIconKey(dto.getCatIconKey());
        return categoryRepo.save(category);
    }

    public Category getCategoryById(String id) {
        String authUserId = getAuthenticatedUserId();
        Category category = categoryRepo.findByIdCategory(id).orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + id));

        if (!category.getIdUser().equals(authUserId)) {
            throw new UnauthorizedAccessException("Unauthorized: You do not own this category");
        }
        return category;
    }

    public void deleteCategory(String id) {
        Category category = getCategoryById(id);
        productRepo.deleteByIdCategoryAndIdUser(category.getIdCategory(), category.getIdUser());
        categoryRepo.delete(category);
    }
}