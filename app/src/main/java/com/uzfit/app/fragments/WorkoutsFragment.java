package com.uzfit.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.GridView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.uzfit.app.R;
import com.uzfit.app.activities.ExerciseListActivity;
import com.uzfit.app.activities.LogWorkoutActivity;
import com.uzfit.app.adapters.CategoryGridAdapter;
import com.uzfit.app.adapters.ExerciseListAdapter;
import com.uzfit.app.data.SampleDataProvider;
import com.uzfit.app.data.SessionManager;
import com.uzfit.app.models.Exercise;
import com.uzfit.app.models.WorkoutCategory;

import java.util.List;

/**
 * Dashboard Tab 2: GridView of workout categories and ListView of exercises
 * with ContextMenu (long-press) and PopupMenu (overflow icon).
 */
public class WorkoutsFragment extends Fragment {

    private ExerciseListAdapter exerciseAdapter;
    private TextView tvHeader;
    private SessionManager sessionManager;
    private List<Exercise> currentExercises;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_workouts, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        GridView gvCategories = view.findViewById(R.id.gv_categories);
        ListView lvExercises = view.findViewById(R.id.lv_exercises);
        tvHeader = view.findViewById(R.id.tv_exercises_header);

        List<WorkoutCategory> categories = SampleDataProvider.getCategories();
        CategoryGridAdapter categoryAdapter = new CategoryGridAdapter(requireContext(), categories);
        gvCategories.setAdapter(categoryAdapter);

        currentExercises = SampleDataProvider.getExercises();
        exerciseAdapter = new ExerciseListAdapter(requireContext(), currentExercises,
                new ExerciseListAdapter.ExerciseActionListener() {
                    @Override
                    public void onViewCues(Exercise exercise) {
                        showExerciseDialog(exercise);
                    }

                    @Override
                    public void onLogExercise(Exercise exercise) {
                        openLogWorkout(exercise);
                    }

                    @Override
                    public void onToggleFavorite(Exercise exercise) {
                        toggleFavorite(exercise);
                    }
                });
        lvExercises.setAdapter(exerciseAdapter);

        // Register Context Menu for long-press on ListView rows
        registerForContextMenu(lvExercises);

        gvCategories.setOnItemClickListener((parent, itemView, position, id) -> {
            WorkoutCategory chosen = categories.get(position);
            currentExercises = SampleDataProvider.filterByCategory(chosen.getTitle());
            exerciseAdapter.updateItems(currentExercises);
            tvHeader.setText(chosen.getTitle() + " (" + currentExercises.size() + ")");
        });

        lvExercises.setOnItemClickListener((parent, itemView, position, id) ->
                showExerciseDialog(currentExercises.get(position)));

        view.findViewById(R.id.tv_open_full_library).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ExerciseListActivity.class)));
    }

    @Override
    public void onCreateContextMenu(@NonNull ContextMenu menu, @NonNull View v,
                                    @Nullable ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        requireActivity().getMenuInflater().inflate(R.menu.menu_exercise_context, menu);
        menu.setHeaderTitle("Exercise Options");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!(item.getMenuInfo() instanceof AdapterView.AdapterContextMenuInfo)) {
            return super.onContextItemSelected(item);
        }
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info.position < 0 || info.position >= currentExercises.size()) {
            return super.onContextItemSelected(item);
        }
        Exercise selected = currentExercises.get(info.position);
        int id = item.getItemId();
        if (id == R.id.ctx_view_cues) {
            showExerciseDialog(selected);
            return true;
        } else if (id == R.id.ctx_log_exercise) {
            openLogWorkout(selected);
            return true;
        } else if (id == R.id.ctx_toggle_fav) {
            toggleFavorite(selected);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showExerciseDialog(Exercise ex) {
        String favLabel = sessionManager.isFavoriteExercise(ex.getName()) ? " ★ Favorite" : "";
        String msg = "Category: " + ex.getCategory()
                + "\nTarget Muscles: " + ex.getTargetMuscle()
                + "\nSets/Reps: " + ex.getRecommendedSets()
                + "\nAngle Thresholds: >= " + ex.getExtendedAngleDeg() + "° / <= " + ex.getBottomAngleDeg() + "°"
                + "\n\nForm Cue:\n" + ex.getFormCue();

        new AlertDialog.Builder(requireContext())
                .setTitle(ex.getName() + favLabel)
                .setMessage(msg)
                .setPositiveButton("Log Workout", (d, w) -> openLogWorkout(ex))
                .setNegativeButton("Close", null)
                .show();
    }

    private void openLogWorkout(Exercise ex) {
        Intent intent = new Intent(requireContext(), LogWorkoutActivity.class);
        intent.putExtra("exercise_name", ex.getName());
        intent.putExtra("category", ex.getCategory());
        startActivity(intent);
    }

    private void toggleFavorite(Exercise ex) {
        sessionManager.toggleFavoriteExercise(ex.getName());
        boolean fav = sessionManager.isFavoriteExercise(ex.getName());
        Toast.makeText(requireContext(),
                ex.getName() + (fav ? " added to favorites" : " removed from favorites"),
                Toast.LENGTH_SHORT).show();
    }
}
