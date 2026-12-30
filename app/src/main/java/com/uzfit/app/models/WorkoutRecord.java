package com.uzfit.app.models;

/**
 * Represents a saved workout session stored in SQLite.
 */
public class WorkoutRecord {
    private final long id;
    private final String title;
    private final String exerciseName;
    private final String category;
    private final int sets;
    private final int reps;
    private final int durationMin;
    private final int calories;
    private final double avgRomDeg;
    private final String notes;
    private final String createdAt;

    public WorkoutRecord(long id, String title, String exerciseName, String category,
                         int sets, int reps, int durationMin, int calories,
                         double avgRomDeg, String notes, String createdAt) {
        this.id = id;
        this.title = title;
        this.exerciseName = exerciseName;
        this.category = category;
        this.sets = sets;
        this.reps = reps;
        this.durationMin = durationMin;
        this.calories = calories;
        this.avgRomDeg = avgRomDeg;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getExerciseName() { return exerciseName; }
    public String getCategory() { return category; }
    public int getSets() { return sets; }
    public int getReps() { return reps; }
    public int getDurationMin() { return durationMin; }
    public int getCalories() { return calories; }
    public double getAvgRomDeg() { return avgRomDeg; }
    public String getNotes() { return notes; }
    public String getCreatedAt() { return createdAt; }
}
