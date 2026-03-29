package org.yascode.order_service.activity.order.interne;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.yascode.order_service.activity.order.ShippingActivity;

import java.util.UUID;

@Component
public class ShippingActivityImpl implements ShippingActivity {

    private static final Logger log = LoggerFactory.getLogger(InventoryActivityImpl.class);

    @Override
    public String createShipment(String orderId, String customerId) {
        log.info("Creating shipment for order {} customer {}", orderId, customerId);
        return "TRACK-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
    }
}
