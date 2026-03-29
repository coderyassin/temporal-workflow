package org.yascode.order_service.activity.order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface PaymentActivity {
    @ActivityMethod
    String processPayment(String orderId, double amount);
}
