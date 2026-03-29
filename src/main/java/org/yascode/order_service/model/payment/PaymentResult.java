package org.yascode.order_service.model.payment;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentResult {
    private boolean success;
    private String message;

    public static PaymentResult success(String txId) {
        return new PaymentResult(true, txId);
    }

    public static PaymentResult failed(String msg) {
        return new PaymentResult(false, msg);
    }
}
