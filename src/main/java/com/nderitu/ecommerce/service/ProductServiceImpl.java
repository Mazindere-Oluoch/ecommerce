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
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ImageStorageService imageStorageService;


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

        String key = dto.productImgKey();
        if (key != null && (!key.startsWith("products/") || !imageStorageService.exists(key)))
            throw new ResourceNotFoundException("Image not uploaded");
        product.setImageKey(key);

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
                .productImgKey(product.getImageKey()).productImgUrl(imageStorageService.readUrl(product.getImageKey())) // explained below
                .category(product.getCategory().getId())
                .quantity(product.getQuantity())
                .build();
        /*
        * productImgKey is the raw key stored in the DB, like products/abc.jpg. Angular sends it back on edit.
        productImgUrl is a temporary signed link (valid for storage.read-url-ttl, 15 minutes) that Angular puts in
        *  <img [src]>. It's null when the product has no image.
        Presigning is computed locally, so listing 10 products costs no extra network calls.*/
    }


    @Override
    @Transactional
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

        String oldKey = product.getImageKey();
        String newKey = productDto.productImgKey();

        // only act when a new image was uploaded
        if (newKey != null && !newKey.equals(oldKey)) {
            if (!newKey.startsWith("products/") || !imageStorageService.exists(newKey))
                throw new ResourceNotFoundException("Image not uploaded");
            product.setImageKey(newKey);
            deleteAfterCommit(oldKey);   // remove the replaced image
        }

        product.setCategory(category);
        product.setQuantity(productDto.quantity());

        Product updatedProduct = productRepository.save(product);
        log.info("Updated Product of ID: {}", updatedProduct.getId());
        return toDTO(updatedProduct);
    }

    private void deleteAfterCommit(String key) {
        /* NOTE:
        When you replace an image, the old file in the bucket should be deleted.
        If you delete it immediately and the DB save then fails and rolls back, the product still points to a file that's gone.
        afterCommit means "run this only after the DB transaction has succeeded".
        * It only works inside a @Transactional method
        * */
        if (key == null) return;
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                try {
                    imageStorageService.delete(key);
                } catch (Exception e) {
                    log.warn("Failed to delete image {}", key, e); // DB already committed, don't fail the request
                }
            }
        });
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
//        Load the product first so you know its key:
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product does not exist"));
        String key = product.getImageKey();
        productRepository.delete(product);
        deleteAfterCommit(key);
        log.info("Deleted product of ID: {} ", productId);
    }
}