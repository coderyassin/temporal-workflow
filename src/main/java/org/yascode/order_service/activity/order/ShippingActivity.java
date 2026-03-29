package org.yascode.order_service.activity.order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface ShippingActivity {
    @ActivityMethod
    String createShipment(String orderId, String customerId);
}
