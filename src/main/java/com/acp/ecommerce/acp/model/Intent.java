package com.acp.ecommerce.acp.model;

import java.util.ArrayList;
import java.util.List;

public class Intent {
    
    private String name;
    private String description;
    private List<String> triggers = new ArrayList<>();
    private List<String> conditions = new ArrayList<>();
    private List<String> actions = new ArrayList<>();
    private int priority = 0;
    private boolean enabled = true;
    
    // Constructors
    public Intent() {}
    
    public Intent(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<String> getTriggers() { return triggers; }
    public void setTriggers(List<String> triggers) { this.triggers = triggers; }
    
    public List<String> getConditions() { return conditions; }
    public void setConditions(List<String> conditions) { this.conditions = conditions; }
    
    public List<String> getActions() { return actions; }
    public void setActions(List<String> actions) { this.actions = actions; }
    
    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }
    
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    
    // Helper methods
    public void addTrigger(String trigger) {
        this.triggers.add(trigger);
    }
    
    public void addCondition(String condition) {
        this.conditions.add(condition);
    }
    
    public void addAction(String action) {
        this.actions.add(action);
    }
    
    public boolean hasTrigger(String trigger) {
        return triggers.contains(trigger);
    }
    
    public boolean hasCondition(String condition) {
        return conditions.contains(condition);
    }
    
    public boolean hasAction(String action) {
        return actions.contains(action);
    }
}