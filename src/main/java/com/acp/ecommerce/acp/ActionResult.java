package com.acp.ecommerce.acp;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Represents the result of executing an ACP action.
 */
public class ActionResult {
    
    private boolean success;
    private String message;
    private String errorCode;
    private Map<String, Object> data = new HashMap<>();
    private LocalDateTime executionTime;
    private long executionDurationMs;
    
    // Constructors
    public ActionResult() {
        this.executionTime = LocalDateTime.now();
    }
    
    public ActionResult(boolean success, String message) {
        this();
        this.success = success;
        this.message = message;
    }
    
    // Static factory methods
    public static ActionResult success(String message) {
        return new ActionResult(true, message);
    }
    
    public static ActionResult success(String message, Map<String, Object> data) {
        ActionResult result = new ActionResult(true, message);
        result.setData(data);
        return result;
    }
    
    public static ActionResult failure(String message) {
        return new ActionResult(false, message);
    }
    
    public static ActionResult failure(String message, String errorCode) {
        ActionResult result = new ActionResult(false, message);
        result.setErrorCode(errorCode);
        return result;
    }
    
    // Getters and Setters
    public boolean isSuccess() { return success; }
    public void setSuccess(boolean success) { this.success = success; }
    
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
    
    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }
    
    public Map<String, Object> getData() { return data; }
    public void setData(Map<String, Object> data) { this.data = data; }
    
    public LocalDateTime getExecutionTime() { return executionTime; }
    public void setExecutionTime(LocalDateTime executionTime) { this.executionTime = executionTime; }
    
    public long getExecutionDurationMs() { return executionDurationMs; }
    public void setExecutionDurationMs(long executionDurationMs) { this.executionDurationMs = executionDurationMs; }
    
    // Helper methods
    public void addData(String key, Object value) {
        this.data.put(key, value);
    }
    
    public Object getData(String key) {
        return this.data.get(key);
    }
    
    public boolean hasData(String key) {
        return this.data.containsKey(key);
    }
}