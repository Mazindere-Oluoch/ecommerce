package com.nderitu.ecommerce.controller.admin;

import com.nderitu.ecommerce.dto.ProductDTO;
import com.nderitu.ecommerce.dto.UploadUrlRequestDTO;
import com.nderitu.ecommerce.dto.UploadUrlResponseDTO;
import com.nderitu.ecommerce.service.ImageStorageService;
import com.nderitu.ecommerce.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ImageStorageService imageStorage;

    @PostMapping
    public ResponseEntity<ProductDTO> createProduct(
            @Valid
            @RequestBody ProductDTO productDTO) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(productService.createProduct(productDTO));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO> editProduct(
            @PathVariable Long id,
            @Valid
            @RequestBody ProductDTO productDTO) {
        return ResponseEntity.ok(
                productService.editProduct(id, productDTO));
    }

    @GetMapping
    public ResponseEntity<Page<ProductDTO>> getProducts(
            @RequestParam(required = false) String search,
            @PageableDefault(size = 10) Pageable pageable) {
        return ResponseEntity.ok(
                productService.getProducts(search, pageable));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent()
                .build();
    }

    @PostMapping("/image-upload-url")
    public ResponseEntity<UploadUrlResponseDTO> uploadUrl(@Valid
                                                       @RequestBody UploadUrlRequestDTO req) {
        return ResponseEntity.ok(imageStorage.createUploadUrl(req.contentType()));
    }
}