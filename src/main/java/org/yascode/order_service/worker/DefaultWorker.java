package org.yascode.order_service.worker;

import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.yascode.order_service.activity.order.interne.InventoryActivityImpl;
import org.yascode.order_service.activity.order.interne.NotificationActivityImpl;
import org.yascode.order_service.activity.order.interne.PaymentActivityImpl;
import org.yascode.order_service.activity.order.interne.ShippingActivityImpl;
import org.yascode.order_service.activity.payment.PaymentActivities;
import org.yascode.order_service.workflow.order.interne.OrderWorkflowImpl;
import org.yascode.order_service.workflow.payment.interne.PaymentWorkflowImpl;

@Component
@RequiredArgsConstructor
@Slf4j
public class DefaultWorker {

    private final WorkerFactory workerFactory;
    private final PaymentActivityImpl paymentActivity;
    private final InventoryActivityImpl inventoryActivity;
    private final ShippingActivityImpl shippingActivity;
    private final NotificationActivityImpl notificationActivity;
    private final PaymentActivities paymentActivities;

    @PostConstruct
    public void startWorkers() {

        Worker orderWorker = workerFactory.newWorker("order-task-queue");

        // Workflow
        orderWorker.registerWorkflowImplementationTypes(OrderWorkflowImpl.class);

        // Activities
        orderWorker .registerActivitiesImplementations(
                paymentActivity,
                inventoryActivity,
                shippingActivity,
                notificationActivity
        );

        // Workflow
        Worker paymentWorker = workerFactory.newWorker("payment-task-queue");
        paymentWorker.registerWorkflowImplementationTypes(PaymentWorkflowImpl.class);

        paymentWorker.registerActivitiesImplementations(
                paymentActivities
        );

        // ✅ Démarrage correct
        workerFactory.start();

        log.info("Order worker started on queue: order-task-queue");
    }
}
