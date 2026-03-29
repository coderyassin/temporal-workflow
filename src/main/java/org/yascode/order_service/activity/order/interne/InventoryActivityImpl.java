package org.yascode.order_service.activity.order.interne;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.yascode.order_service.activity.order.InventoryActivity;

import java.util.List;

@Component
public class InventoryActivityImpl implements InventoryActivity {

    private static final Logger log = LoggerFactory.getLogger(InventoryActivityImpl.class);

    @Override
    public boolean reserveStock(String orderId, List<String> productIds) {
        log.info("Reserving stock for order {}: {}", orderId, productIds);
        // Vérification et réservation en base de données
        // Si le stock est insuffisant → on lève une exception → Temporal retry
        return true;
    }

    @Override
    public void releaseStock(String orderId, List<String> productIds) {
        log.info("Releasing stock for order {} (compensation)", orderId);
        // Libère la réservation si le workflow échoue après cette étape
    }
}