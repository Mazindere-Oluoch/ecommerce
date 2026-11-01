package com.nderitu.ecommerce.service;

import com.nderitu.ecommerce.dto.ProductDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;


public interface ProductService {

    ProductDTO createProduct(ProductDTO productDto);

    ProductDTO editProduct(Long productId, ProductDTO productDto);

    Page<ProductDTO> getProducts(String search, Pageable pageable);

    void deleteProduct(Long id);


}
