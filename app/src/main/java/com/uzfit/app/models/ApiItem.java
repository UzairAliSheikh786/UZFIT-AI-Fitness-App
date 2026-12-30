package com.uzfit.app.models;

/**
 * Represents a parsed JSON item fetched from the REST API or demo fallback.
 */
public class ApiItem {
    private final String title;
    private final String category;
    private final String joint;
    private final String description;
    private final String thresholds;

    public ApiItem(String title, String category, String joint, String description, String thresholds) {
        this.title = title;
        this.category = category;
        this.joint = joint;
        this.description = description;
        this.thresholds = thresholds;
    }

    public String getTitle() { return title; }
    public String getCategory() { return category; }
    public String getJoint() { return joint; }
    public String getDescription() { return description; }
    public String getThresholds() { return thresholds; }
}
