package com.nderitu.ecommerce.service;

import com.nderitu.ecommerce.dto.ProductDTO;

import java.util.List;

public interface CustomerProductService {

    List<ProductDTO> searchProductByTitle(String title);

    List<ProductDTO> getAllProducts();
}
