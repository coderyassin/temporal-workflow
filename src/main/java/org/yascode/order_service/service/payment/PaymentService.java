package org.yascode.order_service.service.payment;

import org.yascode.order_service.model.payment.PaymentRequest;
import org.yascode.order_service.model.payment.PaymentResult;

public interface PaymentService {

    PaymentResult start(PaymentRequest request);
}
