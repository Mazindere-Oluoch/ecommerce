package com.nderitu.ecommerce.service;

//@Service
//@RequiredArgsConstructor
//
////creating a dashboard page for customers to search and view all products by name
//public class CustomerProductServiceImpl implements CustomerProductService {
//
//    private final ProductRepository productRepository;
//    private final FAQRepository faqRepository;
//    private final ReviewRepository reviewRepository;
//
//
//    public List<ProductDto> getAllProducts(){
//        List<Product> products = productRepository.findAll();
//        return products.stream().map(Product::getDto).collect(Collectors.toList());
////         the stmnt above maps list of product into product dto
//    }
//
//    //    method for getting a product by name/searching
//    public List<ProductDto> searchProductByTitle(String name){
//        List<Product> products = productRepository.findAllByNameContaining(name);
//        return products.stream().map(Product::getDto).collect(Collectors.toList());
//
//    }
//
//    public ProductDetailDto getProductDetailById(Long productId) {
//        Optional<Product> optionalProduct = productRepository.findById(productId);
//        if (optionalProduct.isPresent()) {
//
//
//        }
//
//        return null;
//    }
//}
