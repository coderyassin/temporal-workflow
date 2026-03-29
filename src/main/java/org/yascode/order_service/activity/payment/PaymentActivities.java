package org.yascode.order_service.activity.payment;

import io.temporal.activity.ActivityInterface;
import org.yascode.order_service.model.payment.PaymentRequest;

@ActivityInterface
public interface PaymentActivities {

    void validate(PaymentRequest request);

    boolean checkFraud(PaymentRequest request);

    String charge(PaymentRequest request);

    void refund(PaymentRequest request);

    void notifySuccess(PaymentRequest request);
}
