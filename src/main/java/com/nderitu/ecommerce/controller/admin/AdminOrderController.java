package com.nderitu.ecommerce.controller.admin;

//@RestController
//@RequestMapping("/api/admin")
//@RequiredArgsConstructor
//
//public class AdminOrderController {
////    object for admin service
//    private final AdminOrderService adminOrderService;
//
////    endpoint for get all placed orders
//    @GetMapping("/placedOrders")
//    public ResponseEntity<List<OrderDto>> getAllPlacedOrders(){
//        return ResponseEntity.ok(adminOrderService.getAllPlacedOrders());
//    }
//
//    @GetMapping("/order/{orderId}/{status}")
//    public ResponseEntity<?> changeOrderStatus(@PathVariable Long orderId, @PathVariable String status) {
//        OrderDto orderDto = adminOrderService.changeOrderStatus(orderId, status);
//        if (orderDto == null)
//            return new ResponseEntity<>("Something went wrong!,orderDto is null", HttpStatus.BAD_REQUEST);
//        return ResponseEntity.status(HttpStatus.OK).body(orderDto);
//        }
//
//    }








