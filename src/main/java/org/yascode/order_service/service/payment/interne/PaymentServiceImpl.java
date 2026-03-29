package org.yascode.order_service.service.payment.interne;

import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowOptions;
import org.springframework.stereotype.Service;
import org.yascode.order_service.model.payment.PaymentRequest;
import org.yascode.order_service.model.payment.PaymentResult;
import org.yascode.order_service.service.payment.PaymentService;
import org.yascode.order_service.workflow.payment.PaymentWorkflow;

@Service
public class PaymentServiceImpl implements PaymentService {

    private final WorkflowClient workflowClient;

    public PaymentServiceImpl(WorkflowClient workflowClient) {
        this.workflowClient = workflowClient;
    }

    @Override
    public PaymentResult start(PaymentRequest request) {

        PaymentWorkflow workflow = workflowClient.newWorkflowStub(
                PaymentWorkflow.class,
                WorkflowOptions.newBuilder()
                        .setTaskQueue("payment-task-queue")
                        .build()
        );

        return workflow.process(request);
    }
}
