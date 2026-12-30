package com.uzfit.app.data;

import com.uzfit.app.R;
import com.uzfit.app.models.Exercise;
import com.uzfit.app.models.WorkoutCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides internal sample exercise and category data plus on-device AI Coach advice.
 * Keeps data-source logic separated from UI Activities and Fragments.
 */
public class SampleDataProvider {

    public static List<Exercise> getExercises() {
        List<Exercise> list = new ArrayList<>();
        list.add(new Exercise(
                1,
                "Bodyweight Squat",
                "Lower Body",
                "Compound knee-and-hip movement tracking squat depth, torso lean, and knee symmetry.",
                "Quads, Glutes, Core",
                "3 x 12 reps",
                158, 100,
                R.drawable.ic_ex_squat,
                "Keep weight across mid-foot and lower until hip crease approaches parallel."
        ));
        list.add(new Exercise(
                2,
                "Strict Push-Up",
                "Push",
                "Upper-body pressing pattern evaluating elbow flexion, lockout extension, and plank line.",
                "Chest, Triceps, Shoulders",
                "3 x 10 reps",
                155, 95,
                R.drawable.ic_ex_pushup,
                "Maintain a rigid line from shoulders to ankles and keep elbows tucked at 45 degrees."
        ));
        list.add(new Exercise(
                3,
                "Dumbbell Biceps Curl",
                "Pull",
                "Isolation elbow-flexion lift measuring peak curl angle, full extension, and swing.",
                "Biceps, Forearms",
                "3 x 12 reps",
                150, 55,
                R.drawable.ic_ex_curl,
                "Pin upper arms beside your ribs and lower slowly for 2 seconds per rep."
        ));
        list.add(new Exercise(
                4,
                "Walking Lunge",
                "Lower Body",
                "Unilateral leg builder improving single-leg stability, hip mobility, and balance.",
                "Quads, Glutes, Hamstrings",
                "3 x 10 / leg",
                160, 95,
                R.drawable.ic_ex_squat,
                "Step forward smoothly and keep the front knee aligned over your toes."
        ));
        list.add(new Exercise(
                5,
                "Forearm Plank",
                "Core",
                "Isometric trunk hold supporting spinal alignment and posture endurance.",
                "Core, Obliques, Lower Back",
                "3 x 45 sec",
                180, 170,
                R.drawable.ic_ex_core,
                "Brace your abs, squeeze glutes, and avoid letting hips sag toward the floor."
        ));
        list.add(new Exercise(
                6,
                "Glute Bridge",
                "Mobility",
                "Posterior-chain activation drill strengthening hips and supporting squat mechanics.",
                "Glutes, Hamstrings",
                "3 x 15 reps",
                175, 110,
                R.drawable.ic_ex_mobility,
                "Drive through heels and pause 1 second at full hip extension."
        ));
        list.add(new Exercise(
                7,
                "Overhead Shoulder Press",
                "Push",
                "Vertical pushing strength movement emphasizing rib control and clean lockout.",
                "Deltoids, Triceps, Core",
                "3 x 10 reps",
                165, 90,
                R.drawable.ic_ex_pushup,
                "Keep ribs tucked down and press straight overhead without arching your back."
        ));
        list.add(new Exercise(
                8,
                "Bent-Over Dumbbell Row",
                "Pull",
                "Horizontal pulling exercise building upper-back thickness and shoulder stability.",
                "Lats, Rhomboids, Biceps",
                "3 x 12 reps",
                155, 70,
                R.drawable.ic_ex_curl,
                "Hinge hips back with a flat spine and pull elbows toward your waist."
        ));
        return list;
    }

    public static List<Exercise> filterByCategory(String category) {
        List<Exercise> all = getExercises();
        if (category == null || category.equalsIgnoreCase("All")) {
            return all;
        }
        List<Exercise> filtered = new ArrayList<>();
        for (Exercise ex : all) {
            if (ex.getCategory().equalsIgnoreCase(category)) {
                filtered.add(ex);
            }
        }
        return filtered;
    }

    public static List<WorkoutCategory> getCategories() {
        List<WorkoutCategory> categories = new ArrayList<>();
        categories.add(new WorkoutCategory(1, "Lower Body", "Squats & Lunges", 2, R.drawable.ic_ex_squat));
        categories.add(new WorkoutCategory(2, "Push", "Chest & Shoulders", 2, R.drawable.ic_ex_pushup));
        categories.add(new WorkoutCategory(3, "Pull", "Biceps & Back", 2, R.drawable.ic_ex_curl));
        categories.add(new WorkoutCategory(4, "Core", "Planks & Stability", 1, R.drawable.ic_ex_core));
        categories.add(new WorkoutCategory(5, "Mobility", "Warm-up & Hips", 1, R.drawable.ic_ex_mobility));
        categories.add(new WorkoutCategory(6, "All", "Full Library", 8, R.drawable.ic_cat_all));
        return categories;
    }

    /**
     * Generates on-device rule-based coaching feedback using real SQLite totals.
     */
    public static String generateCoachReply(String question, String goal, int sessions, int totalReps, double avgRom) {
        String q = question.toLowerCase();
        if (q.contains("squat")) {
            return "Squat Form Cue: Stand tall >= 158 deg at lockout and lower cleanly to <= 100 deg knee angle. "
                    + "Keep weight mid-foot, chest proud, and knees tracking over toes. Try 3 x 12 controlled reps.";
        }
        if (q.contains("push")) {
            return "Push-Up Cue: Lock out >= 155 deg at the top and lower to <= 95 deg elbow angle. "
                    + "Hold a straight shoulder-hip-ankle plank and avoid flaring elbows past 45 degrees.";
        }
        if (q.contains("curl") || q.contains("bicep") || q.contains("arm")) {
            return "Biceps Curl Cue: Extend past >= 150 deg at bottom and peak <= 55 deg at top. "
                    + "Keep elbows pinned next to your ribs and take 2 full seconds lowering each rep.";
        }
        if (q.contains("progress") || q.contains("stats") || q.contains("rom")) {
            return "Your SQLite Stats: " + sessions + " sessions logged, " + totalReps + " total reps, "
                    + "and " + avgRom + " deg average ROM. Consistency tip: aim to add 2 reps or hold cleaner depth next session.";
        }
        if (q.contains("diet") || q.contains("protein") || q.contains("water")) {
            return "Recovery Basics: Aim for balanced protein with each meal, hydrate well before training, "
                    + "and prioritize 7-8 hours of sleep so strength adaptations lock in.";
        }
        return "Recommended plan for \"" + goal + "\":\n"
                + "• Bodyweight Squat: 3 x 12 reps\n"
                + "• Strict Push-Up: 3 x 10 reps\n"
                + "• Dumbbell Biceps Curl: 3 x 12 reps\n"
                + "• Forearm Plank: 3 x 45 sec\n"
                + "(On-device coaching engine based on your " + sessions + " saved SQLite sessions.)";
    }
}
