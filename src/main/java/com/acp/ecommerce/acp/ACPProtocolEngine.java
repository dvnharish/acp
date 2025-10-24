package com.acp.ecommerce.acp;

import com.acp.ecommerce.acp.model.ACPProtocol;
import com.acp.ecommerce.acp.model.Intent;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Core engine for executing ACP (Agentic Commerce Protocol) protocols.
 * Loads protocol definitions from YAML files and orchestrates action execution.
 */
@Component
public class ACPProtocolEngine {
    
    private static final Logger logger = LoggerFactory.getLogger(ACPProtocolEngine.class);
    
    @Value("${acp.protocol.file:classpath:acp/acp_protocol.yaml}")
    private String protocolFile;
    
    @Autowired
    private ResourceLoader resourceLoader;
    
    @Autowired
    private ActionHandlerRegistry actionHandlerRegistry;
    
    private ACPProtocol protocol;
    private ObjectMapper yamlMapper;
    
    @PostConstruct
    public void initialize() {
        this.yamlMapper = new ObjectMapper(new YAMLFactory());
        loadProtocol();
    }
    
    /**
     * Execute an intent with the given context.
     */
    public ProtocolExecutionResult executeIntent(String intentName, Map<String, Object> context) {
        logger.info("Executing intent: {} with context keys: {}", intentName, context.keySet());
        
        ProtocolExecutionResult result = new ProtocolExecutionResult();
        result.setIntentName(intentName);
        result.setStartTime(LocalDateTime.now());
        
        try {
            // Find the intent
            Intent intent = protocol.getIntent(intentName);
            if (intent == null) {
                String message = "Intent not found: " + intentName;
                logger.error(message);
                return ProtocolExecutionResult.failed(message);
            }
            
            if (!intent.isEnabled()) {
                String message = "Intent is disabled: " + intentName;
                logger.warn(message);
                return ProtocolExecutionResult.failed(message);
            }
            
            logger.debug("Found intent: {} with {} actions", intent.getName(), intent.getActions().size());
            
            // Validate conditions
            if (!validateConditions(intent.getConditions(), context)) {
                String message = "Conditions not met for intent: " + intentName;
                logger.warn(message);
                return ProtocolExecutionResult.failed(message);
            }
            
            // Execute actions sequentially
            List<ActionResult> actionResults = new ArrayList<>();
            Map<String, Object> executionContext = new HashMap<>(context);
            
            for (String actionName : intent.getActions()) {
                logger.debug("Executing action: {}", actionName);
                
                ActionHandler handler = actionHandlerRegistry.getHandler(actionName);
                if (handler == null) {
                    String message = "No handler found for action: " + actionName;
                    logger.error(message);
                    result.setFailedAction(actionName);
                    return ProtocolExecutionResult.failed(message, actionName);
                }
                
                // Validate context for this action
                if (!handler.validateContext(executionContext)) {
                    String message = "Invalid context for action: " + actionName;
                    logger.error(message);
                    result.setFailedAction(actionName);
                    return ProtocolExecutionResult.failed(message, actionName);
                }
                
                // Execute the action
                long startTime = System.currentTimeMillis();
                ActionResult actionResult = handler.execute(executionContext);
                long endTime = System.currentTimeMillis();
                
                actionResult.setExecutionDurationMs(endTime - startTime);
                actionResults.add(actionResult);
                
                logger.debug("Action {} completed in {}ms with success: {}", 
                           actionName, actionResult.getExecutionDurationMs(), actionResult.isSuccess());
                
                if (!actionResult.isSuccess()) {
                    String message = "Action failed: " + actionName + " - " + actionResult.getMessage();
                    logger.error(message);
                    result.setActionResults(actionResults);
                    result.setFailedAction(actionName);
                    return ProtocolExecutionResult.failed(message, actionName);
                }
                
                // Merge action result data back into context
                if (actionResult.getData() != null) {
                    executionContext.putAll(actionResult.getData());
                }
            }
            
            // All actions completed successfully
            result.setSuccess(true);
            result.setMessage("Intent executed successfully");
            result.setActionResults(actionResults);
            result.setFinalContext(executionContext);
            
            logger.info("Intent {} executed successfully with {} actions in {}ms", 
                       intentName, actionResults.size(), result.getTotalExecutionTimeMs());
            
            return result;
            
        } catch (Exception e) {
            logger.error("Error executing intent: " + intentName, e);
            return ProtocolExecutionResult.failed("Internal error: " + e.getMessage());
        } finally {
            result.complete();
        }
    }
    
    /**
     * Validate that all conditions are met for the given context.
     */
    private boolean validateConditions(List<String> conditions, Map<String, Object> context) {
        if (conditions == null || conditions.isEmpty()) {
            return true; // No conditions to validate
        }
        
        for (String condition : conditions) {
            if (!evaluateCondition(condition, context)) {
                logger.debug("Condition failed: {}", condition);
                return false;
            }
        }
        
        return true;
    }
    
    /**
     * Evaluate a single condition against the context.
     * This is a simplified implementation - in a real system, you'd want a more sophisticated condition evaluator.
     */
    private boolean evaluateCondition(String condition, Map<String, Object> context) {
        switch (condition) {
            case "cart_not_empty":
                return context.containsKey("cart") && context.get("cart") != null;
            case "valid_shipping_address":
                return context.containsKey("shipping_address") && context.get("shipping_address") != null;
            case "payment_session_exists":
                return context.containsKey("payment_session_id") && context.get("payment_session_id") != null;
            default:
                logger.warn("Unknown condition: {}", condition);
                return true; // Default to true for unknown conditions
        }
    }
    
    /**
     * Load the protocol from the configured YAML file.
     */
    public void loadProtocol() {
        try {
            logger.info("Loading ACP protocol from: {}", protocolFile);
            
            Resource resource = resourceLoader.getResource(protocolFile);
            if (!resource.exists()) {
                logger.error("Protocol file not found: {}", protocolFile);
                throw new RuntimeException("Protocol file not found: " + protocolFile);
            }
            
            try (InputStream inputStream = resource.getInputStream()) {
                this.protocol = yamlMapper.readValue(inputStream, ACPProtocol.class);
                
                logger.info("Successfully loaded protocol: {} v{} with {} intents", 
                           protocol.getName(), protocol.getVersion(), protocol.getIntents().size());
                
                // Log loaded intents for debugging
                for (Intent intent : protocol.getIntents()) {
                    logger.debug("Loaded intent: {} with {} actions", 
                               intent.getName(), intent.getActions().size());
                }
            }
            
        } catch (IOException e) {
            logger.error("Failed to load protocol from: " + protocolFile, e);
            throw new RuntimeException("Failed to load ACP protocol", e);
        }
    }
    
    /**
     * Reload the protocol from the file system.
     */
    public void reloadProtocol() {
        logger.info("Reloading ACP protocol");
        loadProtocol();
    }
    
    /**
     * Get the currently loaded protocol.
     */
    public ACPProtocol getProtocol() {
        return protocol;
    }
    
    /**
     * Validate the protocol structure and configuration.
     */
    public List<String> validateProtocol() {
        List<String> errors = new ArrayList<>();
        
        if (protocol == null) {
            errors.add("Protocol is not loaded");
            return errors;
        }
        
        if (protocol.getName() == null || protocol.getName().trim().isEmpty()) {
            errors.add("Protocol name is required");
        }
        
        if (protocol.getVersion() == null || protocol.getVersion().trim().isEmpty()) {
            errors.add("Protocol version is required");
        }
        
        if (protocol.getIntents().isEmpty()) {
            errors.add("Protocol must have at least one intent");
        }
        
        // Validate each intent
        for (Intent intent : protocol.getIntents()) {
            if (intent.getName() == null || intent.getName().trim().isEmpty()) {
                errors.add("Intent name is required");
                continue;
            }
            
            if (intent.getActions().isEmpty()) {
                errors.add("Intent '" + intent.getName() + "' must have at least one action");
            }
            
            // Validate that all actions have handlers
            for (String actionName : intent.getActions()) {
                if (!actionHandlerRegistry.hasHandler(actionName)) {
                    errors.add("No handler found for action '" + actionName + "' in intent '" + intent.getName() + "'");
                }
            }
        }
        
        return errors;
    }
}