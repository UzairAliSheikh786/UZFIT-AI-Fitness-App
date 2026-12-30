package com.uzfit.app.models;

/**
 * Represents a fitness exercise shown in ListView and Exercise Detail dialogs.
 */
public class Exercise {
    private final int id;
    private final String name;
    private final String category;
    private final String description;
    private final String targetMuscle;
    private final String recommendedSets;
    private final int extendedAngleDeg;
    private final int bottomAngleDeg;
    private final int iconResId;
    private final String formCue;

    public Exercise(int id, String name, String category, String description,
                    String targetMuscle, String recommendedSets,
                    int extendedAngleDeg, int bottomAngleDeg,
                    int iconResId, String formCue) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.targetMuscle = targetMuscle;
        this.recommendedSets = recommendedSets;
        this.extendedAngleDeg = extendedAngleDeg;
        this.bottomAngleDeg = bottomAngleDeg;
        this.iconResId = iconResId;
        this.formCue = formCue;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getCategory() { return category; }
    public String getDescription() { return description; }
    public String getTargetMuscle() { return targetMuscle; }
    public String getRecommendedSets() { return recommendedSets; }
    public int getExtendedAngleDeg() { return extendedAngleDeg; }
    public int getBottomAngleDeg() { return bottomAngleDeg; }
    public int getIconResId() { return iconResId; }
    public String getFormCue() { return formCue; }
}
