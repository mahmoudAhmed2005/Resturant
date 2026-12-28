package com.restorant_springdemo.restorant.service;

import com.restorant_springdemo.restorant.dto.ProductDto;
import org.springframework.data.domain.Page;

import java.util.List;

public interface ProductService {

    // 1. Get All Products With Pagination
    Page<ProductDto> getAllProducts(int page, int size);


    // 2. Get Products By Category With Pagination
    Page<ProductDto> getProductsByCategoryId(
            Long categoryId,
            int page,
            int size
    );


    /*
     تبحث عن المنتجات باستخدام كلمة موجودة
     في اسم المنتج أو وصف المنتج.
    */
    Page<ProductDto> searchProductsByKey(
            String key,
            int page,
            int size
    );


    /*
     تضيف Product واحدة جديدة.
    */
    ProductDto saveProduct(ProductDto productDto);


    /*
     تضيف List من Products.
    */
    List<ProductDto> saveProductList(List<ProductDto> productDtos);


    /*
     تعدّل Product واحدة موجودة.
    */
    ProductDto updateProduct(ProductDto productDto);


    /*
     تعدّل List من Products.
    */
    List<ProductDto> updateProductList(List<ProductDto> productDtos);


    /*
     تحذف Product واحدة باستخدام id.

     الـ Controller هيستقبل id كـ RequestParam.
    */
    void deleteProductById(Long id);


    /*
     تحذف List من Products باستخدام ids.

     الـ Controller هيستقبل الـ ids كـ RequestParam.
    */
    void deleteProductListByIds(List<Long> ids);

}