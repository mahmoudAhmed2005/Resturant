package com.restorant_springdemo.restorant.controller;

import com.restorant_springdemo.restorant.dto.ProductDto;
import com.restorant_springdemo.restorant.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.data.domain.Page;

import java.util.List;

@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/products")
public class ProductController {

    private ProductService productService;

    @Autowired
    public ProductController(ProductService productService) {
        this.productService = productService;
    }


    // 1. Get All Products With Pagination

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping
    public Page<ProductDto> getAllProducts(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        return productService.getAllProducts(page, size);
    }


    // 2. Get Products By Category With Pagination

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/category")
    public Page<ProductDto> getProductsByCategoryId(
            @RequestParam Long categoryId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        return productService.getProductsByCategoryId(
                categoryId, page, size
        );
    }


    // 3. Search Products With Pagination

    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    @GetMapping("/search")
    public Page<ProductDto> searchProductsByKey(
            @RequestParam String key,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        return productService.searchProductsByKey(
                key, page, size
        );
    }


    // 4. Save Product

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ProductDto saveProduct(
            @Valid @RequestBody ProductDto productDto) {

        return productService.saveProduct(productDto);
    }


    // 5. Save Product List

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/list")
    public List<ProductDto> saveProductList(
            @RequestBody List<@Valid ProductDto> productDtos) {

        return productService.saveProductList(productDtos);
    }


    // 6. Update Product

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping
    public ProductDto updateProduct(
            @Valid @RequestBody ProductDto productDto) {

        return productService.updateProduct(productDto);
    }


    // 7. Update Product List

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/list")
    public List<ProductDto> updateProductList(
            @RequestBody List<@Valid ProductDto> productDtos) {

        return productService.updateProductList(productDtos);
    }


    // 8. Delete Product By Id

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping
    public void deleteProductById(@RequestParam Long id) {

        productService.deleteProductById(id);
    }


    // 9. Delete Product List By Ids

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/list")
    public void deleteProductListByIds(
            @RequestParam List<Long> ids) {

        productService.deleteProductListByIds(ids);
    }

}