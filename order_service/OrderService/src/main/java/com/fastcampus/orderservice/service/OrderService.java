package com.fastcampus.orderservice.service;

import blackfriday.protobuf.EdaMessage;
import com.fastcampus.orderservice.dto.*;
import com.fastcampus.orderservice.entity.ProductOrder;
import com.fastcampus.orderservice.enums.OrderStatus;
import com.fastcampus.orderservice.feign.CatalogClient;
import com.fastcampus.orderservice.feign.DeliveryClient;
import com.fastcampus.orderservice.feign.PaymentClient;
import com.fastcampus.orderservice.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    @Autowired
    OrderRepository orderRepository;

    @Autowired
    PaymentClient paymentClient;

    @Autowired
    DeliveryClient deliveryClient;

    @Autowired
    CatalogClient catalogClient;

    @Autowired
    private KafkaTemplate<String, byte[]> kafkaTemplate;

    public StartOrderResponseDto startOrder(Long userId, Long productId, Long count) {
        // 상품 조회
        var product = catalogClient.getProduct(productId);

        // 결제 수단 정보 조회
        var paymentMethod = paymentClient.getPaymentMethod(userId);

        // 배송지 정보 조회
        var address = deliveryClient.getAddress(userId);

        // 주문 정보 생성
        var order = new ProductOrder(
                userId,
                productId,
                count,
                OrderStatus.INITIATED,
                null,
                null,
                null
        );
        orderRepository.save(order);

        var startOrderResponseDto = new StartOrderResponseDto();
        startOrderResponseDto.orderId = order.id;
        startOrderResponseDto.paymentMethod = paymentMethod;
        startOrderResponseDto.address = address;

        return startOrderResponseDto;
    }

    public ProductOrder finishOrder(Long orderId, Long paymentMethodId, Long addressId) {
        var order = orderRepository.findById(orderId).orElseThrow();

        // 1. 상품 정보 조회
        var product = catalogClient.getProduct(order.productId);

        // 결제
//        var processPaymentDto = new ProcessPaymentDto();
//        processPaymentDto.orderId = order.id;
//        processPaymentDto.userId= order.userId;
//        processPaymentDto.amountKRW = Long.parseLong(product.get("price").toString()) * order.count;
//        processPaymentDto.paymentMethodId = paymentMethodId;
//
//        var payment = paymentClient.processPayment(processPaymentDto);


        // 2. 결제 요청 (Event 기반)
        var message = EdaMessage.PaymentRequestV1.newBuilder()
                .setOrderId(order.id)
                .setUserId(order.userId)
                .setAmountKRW(Long.parseLong(product.get("price").toString()) * order.count)
                .setPaymentMethodId(paymentMethodId)
                .build();

        kafkaTemplate.send("payment_request", message.toByteArray());

        // 3. 주문 정보 업데이트
        var address = deliveryClient.getAddress(addressId);
        order.orderStatus = OrderStatus.PAYMENT_REQUESTED;
        order.deliveryAddress = address.get("address").toString();

        return orderRepository.save(order);

//        // 3. 배송 요청
//        var address = deliveryClient.getAddress(addressId);
//
//        var processDeliveryDto = new ProcessDeliveryDto();
//        processDeliveryDto.orderId = order.id;
//        processDeliveryDto.productName = product.get("name").toString();
//        processDeliveryDto.productCount = order.count;
//        processDeliveryDto.address = address.get("address").toString();
//
//        var delivery = deliveryClient.processDelivery(processDeliveryDto);
//
//        // 4. 상품 재고 감소
//        var decreaseStockCountDto = new DecreaseStockCountDto();
//        decreaseStockCountDto.decreaseCount = order.count;
//
//        catalogClient.decreaseStockCount(order.productId, decreaseStockCountDto);
    }

    public List<ProductOrder> getUserOrders(Long userId) {
        return orderRepository.findByUserId(userId);
    }

    public ProductOrderDetailDto getOrderDetail(Long orderId) {
        var order = orderRepository.findById(orderId).orElseThrow();

        var paymentRes = paymentClient.getPayment(order.paymentId);
        var deliveryRes = deliveryClient.getDelivery(order.deliveryId);

        var dto = new ProductOrderDetailDto(
                order.id,
                order.userId,
                order.productId,
                order.paymentId,
                order.deliveryId,
                order.orderStatus,
                paymentRes.get("paymentStatus").toString(),
                deliveryRes.get("deliveryStatus").toString()
        );
        return dto;
    }

}