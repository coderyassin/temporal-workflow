package org.yascode.order_service.activity.payment.interne;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.yascode.order_service.activity.payment.PaymentActivities;
import org.yascode.order_service.model.payment.PaymentRequest;

import java.util.UUID;

@Component
@Slf4j
public class PaymentActivitiesImpl implements PaymentActivities {

    @Override
    public void validate(PaymentRequest request) {
        System.out.println("Validating payment...");
        if (request.getAmount() <= 0) {
            throw new RuntimeException("Invalid amount");
        }
    }

    @Override
    public boolean checkFraud(PaymentRequest request) {
        log.info("Checking fraud...");
        return request.getAmount() > 10000;
    }

    @Override
    public String charge(PaymentRequest request) {
        log.info("Charging payment...");
        return UUID.randomUUID().toString();
    }

    @Override
    public void refund(PaymentRequest request) {
        log.info("Refund executed for order {}", request.getOrderId());
    }

    @Override
    public void notifySuccess(PaymentRequest request) {
        log.info("Notification sent!");
    }
}
