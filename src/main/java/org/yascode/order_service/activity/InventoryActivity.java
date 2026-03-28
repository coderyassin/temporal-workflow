package org.yascode.order_service.activity;

import io.temporal.activity.ActivityInterface;
import io.temporal.activity.ActivityMethod;

import java.util.List;

@ActivityInterface
public interface InventoryActivity {
    @ActivityMethod
    boolean reserveStock(String orderId, List<String> productIds);

    @ActivityMethod
    void releaseStock(String orderId, List<String> productIds); // compensation
}
