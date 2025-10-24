package com.acp.ecommerce.acp.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ACPProtocol {
    
    private String version;
    private String name;
    private String description;
    private List<Intent> intents = new ArrayList<>();
    private Map<String, ContextDefinition> contexts = new HashMap<>();
    
    // Constructors
    public ACPProtocol() {}
    
    public ACPProtocol(String version, String name) {
        this.version = version;
        this.name = name;
    }
    
    // Getters and Setters
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<Intent> getIntents() { return intents; }
    public void setIntents(List<Intent> intents) { this.intents = intents; }
    
    public Map<String, ContextDefinition> getContexts() { return contexts; }
    public void setContexts(Map<String, ContextDefinition> contexts) { this.contexts = contexts; }
    
    // Helper methods
    public Intent getIntent(String name) {
        return intents.stream()
            .filter(intent -> intent.getName().equals(name))
            .findFirst()
            .orElse(null);
    }
    
    public void addIntent(Intent intent) {
        this.intents.add(intent);
    }
    
    public ContextDefinition getContext(String name) {
        return contexts.get(name);
    }
    
    public void addContext(String name, ContextDefinition context) {
        this.contexts.put(name, context);
    }
}