package com.acp.ecommerce.acp;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Registry for managing ACP action handlers.
 * Automatically discovers and registers all ActionHandler implementations.
 */
@Component
public class ActionHandlerRegistry {
    
    private static final Logger logger = LoggerFactory.getLogger(ActionHandlerRegistry.class);
    
    @Autowired(required = false)
    private List<ActionHandler> actionHandlers;
    
    private Map<String, ActionHandler> handlerMap = new HashMap<>();
    
    @PostConstruct
    public void initialize() {
        registerHandlers();
    }
    
    /**
     * Register all discovered action handlers.
     */
    private void registerHandlers() {
        if (actionHandlers == null || actionHandlers.isEmpty()) {
            logger.warn("No action handlers found in the application context");
            return;
        }
        
        logger.info("Registering {} action handlers", actionHandlers.size());
        
        for (ActionHandler handler : actionHandlers) {
            String actionName = handler.getActionName();
            
            if (actionName == null || actionName.trim().isEmpty()) {
                logger.warn("Action handler {} has null or empty action name, skipping", 
                           handler.getClass().getSimpleName());
                continue;
            }
            
            if (handlerMap.containsKey(actionName)) {
                logger.warn("Duplicate handler for action '{}'. Existing: {}, New: {}", 
                           actionName, 
                           handlerMap.get(actionName).getClass().getSimpleName(),
                           handler.getClass().getSimpleName());
            }
            
            handlerMap.put(actionName, handler);
            logger.debug("Registered handler for action '{}': {}", 
                        actionName, handler.getClass().getSimpleName());
        }
        
        logger.info("Successfully registered handlers for actions: {}", handlerMap.keySet());
    }
    
    /**
     * Get a handler for the specified action.
     */
    public ActionHandler getHandler(String actionName) {
        return handlerMap.get(actionName);
    }
    
    /**
     * Check if a handler exists for the specified action.
     */
    public boolean hasHandler(String actionName) {
        return handlerMap.containsKey(actionName);
    }
    
    /**
     * Get all registered action names.
     */
    public Set<String> getRegisteredActions() {
        return handlerMap.keySet();
    }
    
    /**
     * Get the total number of registered handlers.
     */
    public int getHandlerCount() {
        return handlerMap.size();
    }
    
    /**
     * Manually register a handler (useful for testing or dynamic registration).
     */
    public void registerHandler(ActionHandler handler) {
        String actionName = handler.getActionName();
        if (actionName != null && !actionName.trim().isEmpty()) {
            handlerMap.put(actionName, handler);
            logger.info("Manually registered handler for action '{}': {}", 
                       actionName, handler.getClass().getSimpleName());
        } else {
            logger.warn("Cannot register handler with null or empty action name: {}", 
                       handler.getClass().getSimpleName());
        }
    }
    
    /**
     * Unregister a handler for the specified action.
     */
    public void unregisterHandler(String actionName) {
        ActionHandler removed = handlerMap.remove(actionName);
        if (removed != null) {
            logger.info("Unregistered handler for action '{}': {}", 
                       actionName, removed.getClass().getSimpleName());
        }
    }
    
    /**
     * Get information about all registered handlers.
     */
    public Map<String, String> getHandlerInfo() {
        Map<String, String> info = new HashMap<>();
        for (Map.Entry<String, ActionHandler> entry : handlerMap.entrySet()) {
            info.put(entry.getKey(), entry.getValue().getDescription());
        }
        return info;
    }
}