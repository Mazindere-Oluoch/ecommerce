package com.nderitu.ecommerce.controller.customer;

//@RestController
//@RequestMapping("/api/customer")
//@RequiredArgsConstructor
//
//public class CartController {
////    injecting the cart service
//
//    private final CartService cartService;
//
////    adding end point
//
//    @PostMapping("/cart")
//    public ResponseEntity<?> addProductToCart(@RequestBody AddProductInCartDto addProductInCartDto) {
//        return cartService.addProductToCart(addProductInCartDto);
//
//    }
//
//    @GetMapping("/cart/{userId}")
//    public ResponseEntity<?> getCartByUserId(@PathVariable Long userId) {
//        OrderDto orderDto = cartService.getCartByUserId(userId);
//        return ResponseEntity.status(HttpStatus.OK).body(orderDto);
//
//    }
//
//    @GetMapping("/coupon/{userId}/{code}")
//    public ResponseEntity<?> applyCoupon (@PathVariable Long userId, @PathVariable String code){
//        try {
//            OrderDto orderDto = cartService.applyCoupon(userId, code);
//            return ResponseEntity.ok(orderDto);
//        } catch (ValidationException ex){
//            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
//        }
//    }
//
//    @PostMapping("/addition")
//    public ResponseEntity<OrderDto> increaseProductQuantity(@RequestBody AddProductInCartDto addProductInCartDto) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.increaseProductQuantity(addProductInCartDto));
//
//    }
//
//    @PostMapping("/deduction")
//    public ResponseEntity<OrderDto> decreaseProductQuantity(@RequestBody AddProductInCartDto addProductInCartDto) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.decreaseProductQuantity(addProductInCartDto));
//
//    }
//
//    @PostMapping("/placeOrder")
//    public ResponseEntity<OrderDto> placeOrder(@RequestBody PlaceOrderDto placeOrderDto) {
//        return ResponseEntity.status(HttpStatus.CREATED).body(cartService.placeOrder(placeOrderDto));
//
//    }
//
//    @GetMapping("/myOrders/{userId}")
//    public ResponseEntity<List<OrderDto>> getMyPlacedOrders(@PathVariable Long userId){
//      return ResponseEntity.ok(cartService.getMyPlacedOrders(userId));
//    }
//}
