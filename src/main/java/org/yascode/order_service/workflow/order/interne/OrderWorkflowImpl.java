package org.yascode.order_service.workflow.order.interne;

import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.failure.ApplicationFailure;
import io.temporal.workflow.Workflow;
import lombok.extern.slf4j.Slf4j;
import org.yascode.order_service.activity.order.InventoryActivity;
import org.yascode.order_service.activity.order.NotificationActivity;
import org.yascode.order_service.activity.order.PaymentActivity;
import org.yascode.order_service.activity.order.ShippingActivity;
import org.yascode.order_service.model.order.Order;
import org.yascode.order_service.model.order.OrderStatus;
import org.yascode.order_service.workflow.order.OrderWorkflow;

import java.time.Duration;

/**
 * Orchestrates the complete order processing workflow.
 *
 * <p>The workflow executes the following activities in sequence:</p>
 * <pre>
 * OrderWorkflow
 * ├── PaymentActivity
 * ├── InventoryActivity
 * ├── ShippingActivity
 * └── NotificationActivity
 * </pre>
 *
 * @author Yassin MELLOUKI
 * @since 28/03/2026
 * @version 1.0
 */
@Slf4j
public class OrderWorkflowImpl implements OrderWorkflow {

    // ─── Options de retry pour les activités ───────────────────────────────
    private static final RetryOptions RETRY_OPTIONS = RetryOptions.newBuilder()
            .setMaximumAttempts(3)
            .setInitialInterval(Duration.ofSeconds(2))
            .setMaximumInterval(Duration.ofSeconds(30))
            .setBackoffCoefficient(2.0)  // 2s → 4s → 8s (exponential backoff)
            .setDoNotRetry(ApplicationFailure.class.getName()) // pas de retry sur erreurs métier
            .build();

    private static final ActivityOptions ACTIVITY_OPTIONS = ActivityOptions.newBuilder()
            .setStartToCloseTimeout(Duration.ofSeconds(30))   // timeout par activité
            .setScheduleToCloseTimeout(Duration.ofMinutes(5)) // timeout total
            .setRetryOptions(RETRY_OPTIONS)
            .build();

    // ─── Proxies d'activités (Temporal les injecte) ────────────────────────
    private final PaymentActivity    paymentActivity    = Workflow.newActivityStub(PaymentActivity.class,    ACTIVITY_OPTIONS);
    private final InventoryActivity inventoryActivity  = Workflow.newActivityStub(InventoryActivity.class,  ACTIVITY_OPTIONS);
    private final ShippingActivity shippingActivity   = Workflow.newActivityStub(ShippingActivity.class,   ACTIVITY_OPTIONS);
    private final NotificationActivity notificationActivity = Workflow.newActivityStub(NotificationActivity.class, ACTIVITY_OPTIONS);

    // ─── État interne persisté par Temporal ────────────────────────────────
    private OrderStatus currentStatus = OrderStatus.CREATED;
    private boolean manuallyApproved = false;

    // ─── Signal handler : reçoit un signal externe ──────────────────────────
    @Override
    public void approveManually(String approvedBy) {
        log.info("Manual approval received from: {}", approvedBy);
        this.manuallyApproved = true;
    }

    // ─── Query handler : lit l'état sans modifier le workflow ──────────────
    @Override
    public OrderStatus getCurrentStatus() {
        return this.currentStatus;
    }

    // ─── Méthode principale du workflow ─────────────────────────────────────
    @Override
    public Order processOrder(Order order) {
        log.info("Starting order workflow: {}", order.getOrderId());

        String paymentId = null;
        boolean stockReserved = false;

        try {
            // ── Étape 1 : Paiement ──────────────────────────────────────────
            currentStatus = OrderStatus.PAYMENT_PROCESSING;

            // Pour les grosses commandes, attendre une approbation manuelle
            if (order.getTotalAmount() > 10_000) {
                Workflow.await(Duration.ofHours(24), () -> manuallyApproved);
                if (!manuallyApproved) {
                    throw ApplicationFailure.newNonRetryableFailure(
                            "Manual approval timeout",
                            "APPROVAL_TIMEOUT"
                    );
                }
            }

            paymentId = paymentActivity.processPayment(order.getOrderId(), order.getTotalAmount());
            currentStatus = OrderStatus.PAYMENT_CONFIRMED;
            log.info("Payment confirmed: {}", paymentId);

            // ── Étape 2 : Réservation du stock ──────────────────────────────
            stockReserved = inventoryActivity.reserveStock(order.getOrderId(), order.getProductIds());
            currentStatus = OrderStatus.INVENTORY_RESERVED;

            // ── Étape 3 : Expédition ────────────────────────────────────────
            String trackingNumber = shippingActivity.createShipment(
                    order.getOrderId(), order.getCustomerId()
            );
            order.setTrackingNumber(trackingNumber);
            currentStatus = OrderStatus.SHIPPED;

            // ── Étape 4 : Notification succès ───────────────────────────────
            notificationActivity.sendConfirmation(
                    order.getCustomerId(), order.getOrderId(), trackingNumber
            );

            order.setStatus(OrderStatus.SHIPPED);
            return order;

        } catch (Exception e) {
            // ── Compensation (Saga pattern) ─────────────────────────────────
            log.error("Workflow failed for order {}: {}", order.getOrderId(), e.getMessage());

            if (stockReserved) {
                // Libérer le stock si déjà réservé
                inventoryActivity.releaseStock(order.getOrderId(), order.getProductIds());
            }

            // Notifier le client de l'échec
            notificationActivity.sendFailureNotification(
                    order.getCustomerId(), order.getOrderId(), e.getMessage()
            );

            currentStatus = OrderStatus.COMPENSATED;
            order.setStatus(OrderStatus.FAILED);
            return order;
        }
    }
}