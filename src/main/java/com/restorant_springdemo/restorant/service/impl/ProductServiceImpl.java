package com.restorant_springdemo.restorant.service.impl;

import com.restorant_springdemo.restorant.dto.ProductDto;
import com.restorant_springdemo.restorant.exception.SystemException;
import com.restorant_springdemo.restorant.mapper.ProductMapper;
import com.restorant_springdemo.restorant.model.Category;
import com.restorant_springdemo.restorant.model.Product;
import com.restorant_springdemo.restorant.repo.CategoryRepo;
import com.restorant_springdemo.restorant.repo.ProductRepo;
import com.restorant_springdemo.restorant.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service
public class ProductServiceImpl implements ProductService {

    private ProductMapper productMapper;
    private ProductRepo productRepo;
    private CategoryRepo categoryRepo;

    @Autowired
    public ProductServiceImpl(ProductMapper productMapper,
                              ProductRepo productRepo,
                              CategoryRepo categoryRepo) {

        this.productMapper = productMapper;
        this.productRepo = productRepo;
        this.categoryRepo = categoryRepo;
    }


    // 1. Get All Products With Pagination

    @Override
    public Page<ProductDto> getAllProducts(int page, int size) {

        Pageable pageable = createPageable(page, size);

        Page<Product> products =
                productRepo.findAllByOrderByIdAsc(pageable);

        return products.map(productMapper::toDto);
    }


    // 2. Get Products By Category With Pagination

    @Override
    public Page<ProductDto> getProductsByCategoryId(
            Long categoryId, int page, int size) {

        if (Objects.isNull(categoryId)) {
            throw new SystemException("category.id.notNull");
        }

        if (!categoryRepo.existsById(categoryId)) {
            throw new SystemException("category.notFound");
        }

        Pageable pageable = createPageable(page, size);

        Page<Product> products =
                productRepo.findAllByCategory_IdOrderByIdAsc(
                        categoryId,
                        pageable
                );

        if (products.getTotalElements() == 0) {
            throw new SystemException("product.notFound");
        }

        return products.map(productMapper::toDto);
    }


    // 3. Search Products With Pagination

    @Override
    public Page<ProductDto> searchProductsByKey(
            String key, int page, int size) {

        if (Objects.isNull(key) || key.isBlank()) {
            throw new SystemException("product.searchKey.notBlank");
        }

        String searchKey = key.trim();

        Pageable pageable = createPageable(page, size);

        Page<Product> products =
                productRepo.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrderByIdAsc(
                        searchKey,
                        searchKey,
                        pageable
                );

        if (products.getTotalElements() == 0) {
            throw new SystemException("product.notFound");
        }

        return products.map(productMapper::toDto);
    }


    // 4. Save Product

    @Override
    public ProductDto saveProduct(ProductDto productDto) {

        if (Objects.nonNull(productDto.getId())) {
            throw new SystemException("product.id.mustBeNull");
        }

        if (productRepo.existsByNameIgnoreCase(productDto.getName())) {
            throw new SystemException("product.name.exists");
        }

        if (Objects.isNull(productDto.getCategoryId())) {
            throw new SystemException("category.id.notNull");
        }

        Category category = categoryRepo.findById(productDto.getCategoryId())
                .orElseThrow(() ->
                        new SystemException("category.notFound")
                );

        Product product = productMapper.toEntity(productDto);

        product.setCategory(category);

        Product savedProduct = productRepo.save(product);

        return toDto(savedProduct);
    }


    // 5. Save Product List

    @Override
    @Transactional
    public List<ProductDto> saveProductList(List<ProductDto> productDtos) {

        if (Objects.isNull(productDtos) || productDtos.isEmpty()) {
            throw new SystemException("product.list.notEmpty");
        }

        List<ProductDto> savedProducts = new ArrayList<>();

        for (ProductDto productDto : productDtos) {

            ProductDto savedProduct = saveProduct(productDto);

            savedProducts.add(savedProduct);
        }

        return savedProducts;
    }


    // 6. Update Product

    @Override
    @Transactional
    public ProductDto updateProduct(ProductDto productDto) {

        if (Objects.isNull(productDto.getId())) {
            throw new SystemException("product.id.notNull");
        }

        Product product = productRepo.findById(productDto.getId())
                .orElseThrow(() ->
                        new SystemException("product.notFound")
                );

        if (productRepo.existsByNameIgnoreCaseAndIdNot(
                productDto.getName(),
                productDto.getId())) {

            throw new SystemException("product.name.exists");
        }

        if (Objects.isNull(productDto.getCategoryId())) {
            throw new SystemException("category.id.notNull");
        }

        Category category = categoryRepo.findById(productDto.getCategoryId())
                .orElseThrow(() ->
                        new SystemException("category.notFound")
                );

        product.setName(productDto.getName());
        product.setImage_path(productDto.getImagePath());
        product.setDescription(productDto.getDescription());
        product.setPrice(productDto.getPrice());
        product.setCategory(category);

        Product updatedProduct = productRepo.save(product);

        return toDto(updatedProduct);
    }


    // 7. Update Product List

    @Override
    @Transactional
    public List<ProductDto> updateProductList(List<ProductDto> productDtos) {

        if (Objects.isNull(productDtos) || productDtos.isEmpty()) {
            throw new SystemException("product.list.notEmpty");
        }

        List<ProductDto> updatedProducts = new ArrayList<>();

        for (ProductDto productDto : productDtos) {

            ProductDto updatedProduct = updateProduct(productDto);

            updatedProducts.add(updatedProduct);
        }

        return updatedProducts;
    }


    // 8. Delete Product By Id

    @Override
    public void deleteProductById(Long id) {

        if (Objects.isNull(id)) {
            throw new SystemException("product.id.notNull");
        }

        Product product = productRepo.findById(id)
                .orElseThrow(() ->
                        new SystemException("product.notFound")
                );

        /*
         حذف Product لا يحذف Category؛
         لأننا لم نستخدم Cascade Remove.
        */

        productRepo.delete(product);
    }


    // 9. Delete Product List By Ids

    @Override
    @Transactional
    public void deleteProductListByIds(List<Long> ids) {

        if (Objects.isNull(ids) || ids.isEmpty()) {
            throw new SystemException("product.ids.notEmpty");
        }

        for (Long id : ids) {

            deleteProductById(id);
        }
    }


    // 10. Convert Product To DTO

    public ProductDto toDto(Product product) {

        return productMapper.toDto(product);
    }


    // 11. Create Pageable

    private Pageable createPageable(int page, int size) {

        if (page < 1) {
            throw new SystemException("pagination.page.invalid");
        }

        if (size < 1 || size > 100) {
            throw new SystemException("pagination.size.invalid");
        }

        return PageRequest.of(page - 1, size);
    }

}