package org.yascode.order_service.controller;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.yascode.order_service.activity.order.interne.InventoryActivityImpl;
import org.yascode.order_service.model.order.Order;
import org.yascode.order_service.model.order.OrderStatus;
import org.yascode.order_service.workflow.order.OrderWorkflow;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/orders")
@RequiredArgsConstructor
public class OrderController {

    private static final Logger log = LoggerFactory.getLogger(InventoryActivityImpl.class);

    private final WorkflowClient workflowClient;

    // ── POST /orders → démarre le workflow ──────────────────────────────────
    @PostMapping
    public ResponseEntity<Map<String, String>> createOrder(@RequestBody Order order) {
        order.setOrderId(UUID.randomUUID().toString());
        order.setStatus(OrderStatus.CREATED);

        WorkflowOptions options = WorkflowOptions.newBuilder()
                .setTaskQueue("order-task-queue")
                .setWorkflowId("order-" + order.getOrderId())
                .setWorkflowExecutionTimeout(Duration.ofDays(1)) // durée max du workflow
                .build();

        OrderWorkflow workflow = workflowClient.newWorkflowStub(OrderWorkflow.class, options);

        // Démarrage ASYNCHRONE (ne bloque pas le thread HTTP)
        WorkflowClient.start(workflow::processOrder, order);

        return ResponseEntity.accepted().body(Map.of(
                "orderId", order.getOrderId(),
                "message", "Order workflow started",
                "workflowId", "order-" + order.getOrderId()
        ));
    }

    // ── GET /orders/{id}/status → interroge l'état en cours ────────────────
    @GetMapping("/{orderId}/status")
    public ResponseEntity<Map<String, String>> getStatus(@PathVariable String orderId) {
        OrderWorkflow workflow = workflowClient.newWorkflowStub(
                OrderWorkflow.class, "order-" + orderId
        );

        OrderStatus status = workflow.getCurrentStatus(); // Query Temporal

        return ResponseEntity.ok(Map.of(
                "orderId", orderId,
                "status", status.name()
        ));
    }

    // ── POST /orders/{id}/approve → envoie un signal au workflow ────────────
    @PostMapping("/{orderId}/approve")
    public ResponseEntity<Void> approveOrder(
            @PathVariable String orderId,
            @RequestParam String approvedBy) {

        OrderWorkflow workflow = workflowClient.newWorkflowStub(
                OrderWorkflow.class, "order-" + orderId
        );

        workflow.approveManually(approvedBy); // Signal Temporal

        return ResponseEntity.ok().build();
    }
}
