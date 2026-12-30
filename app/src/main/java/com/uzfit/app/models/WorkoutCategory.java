package com.uzfit.app.models;

/**
 * Represents a workout category card displayed in GridView.
 */
public class WorkoutCategory {
    private final int id;
    private final String title;
    private final String subtitle;
    private final int exerciseCount;
    private final int iconResId;

    public WorkoutCategory(int id, String title, String subtitle, int exerciseCount, int iconResId) {
        this.id = id;
        this.title = title;
        this.subtitle = subtitle;
        this.exerciseCount = exerciseCount;
        this.iconResId = iconResId;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getSubtitle() { return subtitle; }
    public int getExerciseCount() { return exerciseCount; }
    public int getIconResId() { return iconResId; }
}
