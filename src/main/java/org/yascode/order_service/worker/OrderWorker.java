package org.yascode.order_service.worker;

import io.temporal.client.WorkflowClient;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.yascode.order_service.activity.interne.InventoryActivityImpl;
import org.yascode.order_service.activity.interne.NotificationActivityImpl;
import org.yascode.order_service.activity.interne.PaymentActivityImpl;
import org.yascode.order_service.activity.interne.ShippingActivityImpl;
import org.yascode.order_service.workflow.interne.OrderWorkflowImpl;

@Component
@RequiredArgsConstructor
@Slf4j
public class OrderWorker {

    private final WorkflowClient workflowClient;
    private final PaymentActivityImpl paymentActivity;
    private final InventoryActivityImpl inventoryActivity;
    private final ShippingActivityImpl shippingActivity;
    private final NotificationActivityImpl notificationActivity;

    @PostConstruct
    public void startWorker() {

        WorkerFactory factory = WorkerFactory.newInstance(workflowClient);

        Worker worker = factory.newWorker("order-task-queue");

        // Workflow
        worker.registerWorkflowImplementationTypes(OrderWorkflowImpl.class);

        // Activities
        worker.registerActivitiesImplementations(
                paymentActivity,
                inventoryActivity,
                shippingActivity,
                notificationActivity
        );

        // ✅ Démarrage correct
        factory.start();

        log.info("Order worker started on queue: order-task-queue");
    }
}
