package org.yascode.order_service.workflow.payment;

import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import org.yascode.order_service.model.payment.PaymentRequest;
import org.yascode.order_service.model.payment.PaymentResult;

@WorkflowInterface
public interface PaymentWorkflow {

    @WorkflowMethod
    PaymentResult process(PaymentRequest request);
}
