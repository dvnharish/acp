package com.acp.ecommerce.acp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Represents the result of executing an entire ACP protocol intent.
 */
public class ProtocolExecutionResult {
    
    private boolean success;
    private String message;
    private String intentName;
    private List<ActionResult> actionResults = new ArrayList<>();
    private Map<String, Object> finalContext;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private long totalExecutionTimeMs;
    private String failedAction;
    
    // Constructors
    public ProtocolExecutionResult() {
        this.startTime = LocalDateTime.now();
    }
    
    public ProtocolExecutionResult(boolean success, String message) {
        this();
        this.success = success;
        this.message = message;
        this.endTime = LocalDateTime.now();
    }
    
    // Static factory methods
    public static ProtocolExecutionResult success(List<ActionResult> actionResults) {
        ProtocolExecutionResult result = new ProtocolExecutionResult(true, "Protocol executed successfully");
        result.setActionResults(actionResults);
        return result;
    }
    
    public static ProtocolExecutionResult failed(String message) {
        return new ProtocolExecutionResult(false, message);
    }
    
    public static ProtocolExecutionResult failed(String message, String failedAction) {
        ProtocolExecutionResult result = new ProtocolExecutionResult(false, message);
        result.setFailedAction(failedAction);
        return result;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getIntentName() { return intentName; }
    public void setIntentName(String intentName) { this.intentName = intentName; }
    
    public List<ActionResult> getActionResults() { return actionResults; }
    public void setActionResults(List<ActionResult> actionResults) { this.actionResults = actionResults; }
    
    public Map<String, Object> getFinalContext() { return finalContext; }
    public void setFinalContext(Map<String, Object> finalContext) { this.finalContext = finalContext; }
    
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { 
        this.endTime = endTime;
        if (this.startTime != null) {
            this.totalExecutionTimeMs = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }
    
    public long getTotalExecutionTimeMs() { return totalExecutionTimeMs; }
    public void setTotalExecutionTimeMs(long totalExecutionTimeMs) { this.totalExecutionTimeMs = totalExecutionTimeMs; }
    
    public String getFailedAction() { return failedAction; }
    public void setFailedAction(String failedAction) { this.failedAction = failedAction; }
    
    // Helper methods
    public void addActionResult(ActionResult actionResult) {
        this.actionResults.add(actionResult);
    }
    
    public void complete() {
        this.endTime = LocalDateTime.now();
        if (this.startTime != null) {
            this.totalExecutionTimeMs = java.time.Duration.between(startTime, endTime).toMillis();
        }
    }
    
    public int getSuccessfulActionsCount() {
        return (int) actionResults.stream().filter(ActionResult::isSuccess).count();
    }
    
    public int getFailedActionsCount() {
        return (int) actionResults.stream().filter(result -> !result.isSuccess()).count();
    }
}