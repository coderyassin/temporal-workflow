package org.yascode.order_service.workflow.payment.interne;

import io.temporal.activity.ActivityOptions;
import io.temporal.common.RetryOptions;
import io.temporal.workflow.Async;
import io.temporal.workflow.Saga;
import io.temporal.workflow.Workflow;
import org.yascode.order_service.activity.payment.PaymentActivities;
import org.yascode.order_service.model.payment.PaymentRequest;
import org.yascode.order_service.model.payment.PaymentResult;
import org.yascode.order_service.workflow.payment.PaymentWorkflow;

import java.time.Duration;

public class PaymentWorkflowImpl implements PaymentWorkflow {

    private final PaymentActivities activities =
            Workflow.newActivityStub(
                    PaymentActivities.class,
                    ActivityOptions.newBuilder()
                            .setStartToCloseTimeout(Duration.ofSeconds(10))
                            .setRetryOptions(
                                    RetryOptions.newBuilder()
                                            .setMaximumAttempts(3)
                                            .build()
                            )
                            .build()
            );

    @Override
    public PaymentResult process(PaymentRequest request) {

        Saga saga = new Saga(new Saga.Options.Builder().build());

        try {
            // 1. Validation
            activities.validate(request);

            // 2. Fraud check
            boolean fraud = activities.checkFraud(request);
            if (fraud) {
                return PaymentResult.failed("Fraud detected");
            }

            // 3. Charge
            String txId = activities.charge(request);

            // Compensation
            saga.addCompensation(() -> activities.refund(request));

            // 4. Notification async
            Async.procedure(() -> activities.notifySuccess(request));

            return PaymentResult.success(txId);

        } catch (Exception e) {

            // Rollback automatique
            saga.compensate();

            return PaymentResult.failed("Error: " + e.getMessage());
        }
    }
}
