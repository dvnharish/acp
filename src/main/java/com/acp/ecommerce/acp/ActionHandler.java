package com.acp.ecommerce.acp;

import java.util.Map;

/**
 * Interface for handling ACP protocol actions.
 * Each action in the protocol should have a corresponding implementation of this interface.
 */
public interface ActionHandler {
    
    /**
     * Execute the action with the given context.
     * 
     * @param context The execution context containing variables and state
     * @return The result of the action execution
     */
    ActionResult execute(Map<String, Object> context);
    
    /**
     * Get the name of the action this handler processes.
     * 
     * @return The action name
     */
    String getActionName();
    
    /**
     * Validate that the context contains all required parameters for this action.
     * 
     * @param context The execution context
     * @return true if the context is valid for this action
     */
    boolean validateContext(Map<String, Object> context);
    
    /**
     * Get a description of what this action does.
     * 
     * @return Action description
     */
    String getDescription();
}