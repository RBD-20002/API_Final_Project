package com.storage.api_management.service;

import com.storage.api_management.dto.ProductCreateDTO;
import com.storage.api_management.dto.ProductUpdateDTO;
import com.storage.api_management.entity.Category;
import com.storage.api_management.entity.Product;
import com.storage.api_management.exception.ResourceNotFoundException;
import com.storage.api_management.exception.UnauthorizedAccessException;
import com.storage.api_management.repository.CategoryRepo;
import com.storage.api_management.repository.ProductRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductsService {

    @Autowired
    private ProductRepo productRepo;

    @Autowired
    private CategoryRepo categoryRepo;

    private String getAuthenticatedUserId() {
        return SecurityContextHolder.getContext().getAuthentication().getName();
    }

    private void validateCategoryOwnership(String idCategory, String authUserId) {
        Category category = categoryRepo.findByIdCategory(idCategory).orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + idCategory));

        if (!category.getIdUser().equals(authUserId)) {
            throw new UnauthorizedAccessException("Unauthorized: Category does not belong to user");
        }
    }

    public List<Product> getAllProductsByAuthenticatedUser() {
        return productRepo.findByIdUser(getAuthenticatedUserId());
    }

    public List<Product> getAllProductByUser(String idUser) {
        String authUserId = getAuthenticatedUserId();
        if (!authUserId.equals(idUser)) {
            throw new UnauthorizedAccessException("Unauthorized: Cannot access another user's products");
        }
        return productRepo.findByIdUser(authUserId);
    }

    public List<Product> getProductsByCategoryAndAuthenticatedUser(String idCategory) {
        String authUserId = getAuthenticatedUserId();
        validateCategoryOwnership(idCategory, authUserId);
        return productRepo.findByIdCategoryAndIdUser(idCategory, authUserId);
    }

    public List<Product> getProductsByCategoryAndUser(String idCategory, String idUser) {
        String authUserId = getAuthenticatedUserId();
        if (!authUserId.equals(idUser)) {
            throw new UnauthorizedAccessException("Unauthorized: Cannot access another user's products");
        }
        validateCategoryOwnership(idCategory, authUserId);
        return productRepo.findByIdCategoryAndIdUser(idCategory, authUserId);
    }

    public Product createProduct(ProductCreateDTO dto) {
        String authUserId = getAuthenticatedUserId();
        validateCategoryOwnership(dto.getIdCategory(), authUserId);

        Product product = new Product();
        product.setProName(dto.getProName());
        product.setProAmount(dto.getProAmount());
        product.setProPrice(dto.getProPrice());
        product.setProMarketName(dto.getProMarketName());
        product.setProStatus(dto.getProStatus());
        product.setImageUrl(dto.getImageUrl());
        product.setIdCategory(dto.getIdCategory());
        product.setIdUser(authUserId);
        product.setDynamicAttributes(dto.getDynamicAttributes());

        return productRepo.save(product);
    }

    public Product updateProduct(ProductUpdateDTO dto) {
        String authUserId = getAuthenticatedUserId();
        Product product = productRepo.findById(dto.getIdProduct())
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with ID: " + dto.getIdProduct()));

        if (!product.getIdUser().equals(authUserId)) {
            throw new UnauthorizedAccessException("Unauthorized: You do not own this product");
        }

        validateCategoryOwnership(dto.getIdCategory(), authUserId);

        product.setProName(dto.getProName());
        product.setProAmount(dto.getProAmount());
        product.setProPrice(dto.getProPrice());
        product.setProMarketName(dto.getProMarketName());
        product.setProStatus(dto.getProStatus());
        if (dto.getImageUrl() != null) {
            product.setImageUrl(dto.getImageUrl());
        }
        product.setIdCategory(dto.getIdCategory());
        product.setDynamicAttributes(dto.getDynamicAttributes());

        return productRepo.save(product);
    }

    public boolean deleteProduct(String id) {
        String authUserId = getAuthenticatedUserId();
        Product product = productRepo.findById(id).orElse(null);

        if (product == null) {
            return false;
        }
        if (!product.getIdUser().equals(authUserId)) {
            throw new UnauthorizedAccessException("Unauthorized: You do not own this product");
        }

        productRepo.deleteById(id);
        return true;
    }
}