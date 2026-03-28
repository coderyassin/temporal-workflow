package org.yascode.order_service.workflow;

import io.temporal.workflow.QueryMethod;
import io.temporal.workflow.SignalMethod;
import io.temporal.workflow.WorkflowInterface;
import io.temporal.workflow.WorkflowMethod;
import org.yascode.order_service.model.Order;
import org.yascode.order_service.model.OrderStatus;

@WorkflowInterface
public interface OrderWorkflow {

    @WorkflowMethod
    Order processOrder(Order order);

    // Signal : permet d'envoyer un événement externe pendant l'exécution
    @SignalMethod
    void approveManually(String approvedBy);

    // Query : interroge l'état du workflow sans l'interrompre
    @QueryMethod
    OrderStatus getCurrentStatus();
}
