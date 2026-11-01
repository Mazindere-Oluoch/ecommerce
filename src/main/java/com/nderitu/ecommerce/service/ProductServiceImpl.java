package com.nderitu.ecommerce.service;

import com.nderitu.ecommerce.dto.ProductDTO;
import com.nderitu.ecommerce.entity.Category;
import com.nderitu.ecommerce.entity.Product;
import com.nderitu.ecommerce.exceptions.ConflictException;
import com.nderitu.ecommerce.exceptions.ResourceNotFoundException;
import com.nderitu.ecommerce.repository.CategoryRepository;
import com.nderitu.ecommerce.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;


    @Override
    @Transactional
    public ProductDTO createProduct(ProductDTO productDto) {
        String productName = productDto.productName().trim();
        if (productRepository.existsByProductNameIgnoreCase(productName)) {
            log.warn("Attempted to add an existing product: {}", productName);
            throw new ConflictException("Product '" + productName + "' already exists ");
        }

        Product product = toEntity(productDto);
        Product savedProduct = productRepository.save(product);
        log.info("Created product: {} of ID: {}", savedProduct.getProductName(), savedProduct.getId());
        return toDTO(savedProduct);
    }

    private Product toEntity(ProductDTO dto) {
        Category category = categoryRepository.findById(dto.category()).orElseThrow(
                () -> new ResourceNotFoundException("Category not Found"));

        Product product = new Product();
        product.setProductName(dto.productName().trim());
        product.setPrice(dto.price());
        product.setDescription(dto.description().trim());
        product.setProductImgUrl(dto.productImgUrl() != null ? dto.productImgUrl() : null);
        product.setCategory(category);
        product.setQuantity(dto.quantity());

        return product;
    }

    private ProductDTO toDTO(Product product) {
        return ProductDTO.builder()
                .id(product.getId())
                .productName(product.getProductName())
                .price(product.getPrice())
                .description(product.getDescription())
                .productImgUrl(product.getProductImgUrl())
                .category(product.getCategory().getId())
                .quantity(product.getQuantity())
                .build();
    }


    public ProductDTO editProduct(Long productId, ProductDTO productDto) {
        String productName = productDto.productName().trim();
        if (productRepository.existsByProductNameIgnoreCaseAndIdNot(productName, productId)) {
            log.warn("Attempted to update an existing product: {}", productName);
            throw new ConflictException("Product '" + productName + "' already exists ");
        }

        Product product = productRepository.findById(productId).orElseThrow(
                () -> new ResourceNotFoundException("Product does not exist"));

        Category category = categoryRepository.findById(productDto.category()).orElseThrow(
                () -> new ResourceNotFoundException("Category does not exist"));

        product.setProductName(productDto.productName().trim());
        product.setPrice(productDto.price());
        product.setDescription(productDto.description());
        product.setProductImgUrl(productDto.productImgUrl() != null ? productDto.productImgUrl() : null);
        product.setCategory(category);
        product.setQuantity(productDto.quantity());

        Product updatedProduct = productRepository.save(product);
        log.info("Updated Product of ID: {}", updatedProduct.getId());
        return toDTO(updatedProduct);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ProductDTO> getProducts(String search, Pageable pageable) {
        Page<Product> products;

        if (search == null || search.isBlank()) {
            products = productRepository.findAll(pageable);
        } else {
            products = productRepository.findByProductNameContainingIgnoreCase(search.trim(), pageable);
            log.info("Searching for product: '{}'", search);
        }
        return products.map(this::toDTO); //converts each entity into a DTO & preserves pagination metadata
    }

    @Override
    @Transactional
    public void deleteProduct(Long productId) {
        if (!productRepository.existsById(productId)) {
            throw new ResourceNotFoundException("Product does not exist");
        }
        productRepository.deleteById(productId);
        log.info("Deleted product of ID: {} ", productId);
    }
}