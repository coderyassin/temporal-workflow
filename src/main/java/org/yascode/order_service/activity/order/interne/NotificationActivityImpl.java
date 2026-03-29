package org.yascode.order_service.activity.order.interne;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.yascode.order_service.activity.order.NotificationActivity;

@Component
public class NotificationActivityImpl implements NotificationActivity {

    private static final Logger log = LoggerFactory.getLogger(InventoryActivityImpl.class);

    @Override
    public void sendConfirmation(String customerId, String orderId, String trackingNumber) {
        log.info("Email confirmation → customer {} order {} tracking {}",
                customerId, orderId, trackingNumber);
        // Envoi via SendGrid, SES, etc.
    }

    @Override
    public void sendFailureNotification(String customerId, String orderId, String reason) {
        log.warn("Failure email → customer {} order {} reason: {}",
                customerId, orderId, reason);
    }
}
