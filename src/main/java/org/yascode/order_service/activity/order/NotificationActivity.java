package org.yascode.order_service.activity.order;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

@ActivityInterface
public interface NotificationActivity {
    @ActivityMethod
    void sendConfirmation(String customerId, String orderId, String trackingNumber);

    @ActivityMethod
    void sendFailureNotification(String customerId, String orderId, String reason);
}