package org.yascode.order_service.model.order;

import lombok.*;

import java.util.List;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Order {
    private String orderId;
    private String customerId;
    private List<String> productIds;
    private double totalAmount;
    private OrderStatus status;
    private String trackingNumber;
}