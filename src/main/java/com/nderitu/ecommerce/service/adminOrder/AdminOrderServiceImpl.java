package com.nderitu.ecommerce.service.adminOrder;

//@Service
//@RequiredArgsConstructor
// public class AdminOrderServiceImpl implements AdminOrderService{
//    private final OrderRepository orderRepository;
//
//    public List<OrderDto> getAllPlacedOrders() {
////        a variable of list of orders
//        List<Order> orderList = orderRepository.
//                findAllByOrderStatusIn(List.of(OrderStatus.PLACED,
//                        OrderStatus.SHIPPED,
//                        OrderStatus.DELIVERED));  //not getting pending orders
//
//        return orderList.stream().map(Order::getOrderDto).collect(Collectors.toList());
//    }
//
//    //    API to create action button in orders
//        public OrderDto changeOrderStatus(Long orderId, String status){
//            Optional<Order> optionalOrder=orderRepository.findById(orderId);
//            if(optionalOrder.isPresent()){
//                Order order=optionalOrder.get();
//
//                if(Objects.equals(status, "Shipped")){
//                    order.setOrderStatus(OrderStatus.SHIPPED);
//
//                }else if(Objects.equals(status, "Delivered")) {
//                    order.setOrderStatus(OrderStatus.DELIVERED);
//                }
//
//                return orderRepository.save(order).getOrderDto();
//            }
//            return null;
//
//        }
//    }

