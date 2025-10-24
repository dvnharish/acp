package com.acp.ecommerce.acp.handlers;

import com.acp.ecommerce.acp.ActionHandler;
import com.acp.ecommerce.acp.ActionResult;
import com.acp.ecommerce.model.OrderStatus;
import com.acp.ecommerce.service.OrderService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
public class UpdateOrderStatusActionHandler implements ActionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(UpdateOrderStatusActionHandler.class);
    
    @Autowired
    private OrderService orderService;
    
    @Override
    public ActionResult execute(Map<String, Object> context) {
        logger.debug("Executing update_order_status action");
        
        try {
            String orderId = (String) context.get("order_id");
            String statusStr = (String) context.get("new_status");
            
            if (orderId == null) {
                return ActionResult.failure("Order ID not found in context", "ORDER_ID_MISSING");
            }
            
            OrderStatus status = statusStr != null ? OrderStatus.valueOf(statusStr) : OrderStatus.CONFIRMED;
            
            orderService.updateOrderStatus(orderId, status);
            
            logger.info("Updated order {} status to {}", orderId, status);
            
            ActionResult result = ActionResult.success("Order status updated successfully");
            result.addData("order_id", orderId);
            result.addData("new_status", status.toString());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error updating order status", e);
            return ActionResult.failure("Internal error updating order status: " + e.getMessage(), 
                                      "ORDER_STATUS_UPDATE_ERROR");
        }
    }
    
    @Override
    public String getActionName() {
        return "update_order_status";
    }
    
    @Override
    public boolean validateContext(Map<String, Object> context) {
        return context.containsKey("order_id") && context.get("order_id") instanceof String;
    }
    
    @Override
    public String getDescription() {
        return "Updates the status of an order in the system";
    }
}