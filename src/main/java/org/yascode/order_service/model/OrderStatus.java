package org.yascode.order_service.model;

public enum OrderStatus {
    CREATED,
    PAYMENT_PROCESSING,
    PAYMENT_CONFIRMED,
    INVENTORY_RESERVED,
    SHIPPED,
    DELIVERED,
    FAILED,
    COMPENSATED   // ← état après rollback (saga)
}
