package org.yascode.order_service.activity.order.interne;

import io.temporal.failure.ApplicationFailure;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.yascode.order_service.activity.order.PaymentActivity;

import java.util.UUID;

@Component
public class PaymentActivityImpl implements PaymentActivity {

    private static final Logger log = LoggerFactory.getLogger(InventoryActivityImpl.class);

    @Override
    public String processPayment(String orderId, double amount) {
        log.info("Processing payment for order {} - amount: {}", orderId, amount);

        // Appel à un service de paiement externe (Stripe, etc.)
        // En cas d'erreur réseau, Temporal retentera automatiquement
        if (amount <= 0) {
            throw ApplicationFailure.newNonRetryableFailure("Invalid amount", "INVALID_AMOUNT");
        }

        // Simule la réponse du processeur de paiement
        return "PAY-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}