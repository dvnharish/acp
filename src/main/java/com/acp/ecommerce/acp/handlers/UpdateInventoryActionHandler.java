package com.acp.ecommerce.acp.handlers;

import com.acp.ecommerce.acp.ActionHandler;
import com.acp.ecommerce.acp.ActionResult;
import com.acp.ecommerce.dto.Cart;
import com.acp.ecommerce.dto.CartItem;
import com.acp.ecommerce.model.Product;
import com.acp.ecommerce.repository.ProductRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

@Component
public class UpdateInventoryActionHandler implements ActionHandler {
    
    private static final Logger logger = LoggerFactory.getLogger(UpdateInventoryActionHandler.class);
    
    @Autowired
    private ProductRepository productRepository;
    
    @Override
    public ActionResult execute(Map<String, Object> context) {
        logger.debug("Executing update_inventory action");
        
        try {
            Cart cart = (Cart) context.get("cart");
            
            if (cart == null) {
                return ActionResult.failure("Cart not found in context", "CART_MISSING");
            }
            
            int updatedProducts = 0;
            
            for (CartItem item : cart.getItems()) {
                Optional<Product> productOpt = productRepository.findById(item.getProductId());
                
                if (productOpt.isPresent()) {
                    Product product = productOpt.get();
                    int newStock = product.getStockQuantity() - item.getQuantity();
                    
                    if (newStock >= 0) {
                        product.setStockQuantity(newStock);
                        productRepository.save(product);
                        updatedProducts++;
                        
                        logger.info("Updated inventory for product {} - New stock: {}", 
                                   product.getName(), newStock);
                    } else {
                        logger.warn("Insufficient stock for product {} - Available: {}, Requested: {}", 
                                   product.getName(), product.getStockQuantity(), item.getQuantity());
                    }
                }
            }
            
            ActionResult result = ActionResult.success("Inventory updated successfully");
            result.addData("products_updated", updatedProducts);
            result.addData("total_items", cart.getItems().size());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error updating inventory", e);
            return ActionResult.failure("Internal error updating inventory: " + e.getMessage(), 
                                      "INVENTORY_UPDATE_ERROR");
        }
    }
    
    @Override
    public String getActionName() {
        return "update_inventory";
    }
    
    @Override
    public boolean validateContext(Map<String, Object> context) {
        return context.containsKey("cart") && context.get("cart") instanceof Cart;
    }
    
    @Override
    public String getDescription() {
        return "Updates product inventory levels after successful order completion";
    }
}