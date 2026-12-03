package com.storage.api_management.controller;

import com.storage.api_management.dto.ProductCreateDTO;
import com.storage.api_management.dto.ProductUpdateDTO;
import com.storage.api_management.entity.Product;
import com.storage.api_management.service.ProductsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductsService productsService;

    @GetMapping("/user/{idUser}")
    public List<Product> allProductByUser(@PathVariable String idUser) {
        return productsService.getAllProductByUser(idUser);
    }

    @GetMapping("/category/{idCategory}/user/{idUser}")
    public List<Product> allProductByCategoriesAndUser(@PathVariable String idCategory, @PathVariable String idUser){
        return productsService.getProductsByCategoryAndUser(idCategory, idUser);
    }

    @PostMapping
    public Product createProduct(@RequestBody ProductCreateDTO dto){
        return productsService.createProduct(dto);
    }

    @PutMapping
    public Product updateProduct(@RequestBody ProductUpdateDTO dto) {
        return productsService.updateProduct(dto);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable String id){
        if(productsService.deleteProduct(id)){
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping
    public List<Product> getMyProducts() {
        return productsService.getAllProductsByAuthenticatedUser();
    }

    @GetMapping("/category/{idCategory}")
    public List<Product> getMyProductsByCategory(@PathVariable String idCategory) {
        return productsService.getProductsByCategoryAndAuthenticatedUser(idCategory);
    }
}