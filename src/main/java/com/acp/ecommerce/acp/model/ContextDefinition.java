package com.acp.ecommerce.acp.model;

import java.util.ArrayList;
import java.util.List;

public class ContextDefinition {
    
    private String name;
    private String description;
    private List<String> requiredFields = new ArrayList<>();
    private List<String> optionalFields = new ArrayList<>();
    private String validationRule;
    
    // Constructors
    public ContextDefinition() {}
    
    public ContextDefinition(String name, String description) {
        this.name = name;
        this.description = description;
    }
    
    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<String> getRequiredFields() { return requiredFields; }
    public void setRequiredFields(List<String> requiredFields) { this.requiredFields = requiredFields; }
    
    public List<String> getOptionalFields() { return optionalFields; }
    public void setOptionalFields(List<String> optionalFields) { this.optionalFields = optionalFields; }
    
    public String getValidationRule() { return validationRule; }
    public void setValidationRule(String validationRule) { this.validationRule = validationRule; }
    
    // Helper methods
    public void addRequiredField(String field) {
        this.requiredFields.add(field);
    }
    
    public void addOptionalField(String field) {
        this.optionalFields.add(field);
    }
    
    public boolean isFieldRequired(String field) {
        return requiredFields.contains(field);
    }
    
    public boolean isFieldOptional(String field) {
        return optionalFields.contains(field);
    }
    
    public boolean isValidField(String field) {
        return requiredFields.contains(field) || optionalFields.contains(field);
    }
}