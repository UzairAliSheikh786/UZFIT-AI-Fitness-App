package com.uzfit.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.uzfit.app.R;
import com.uzfit.app.adapters.ExerciseListAdapter;
import com.uzfit.app.data.SampleDataProvider;
import com.uzfit.app.data.SessionManager;
import com.uzfit.app.models.Exercise;

import java.util.List;

/**
 * Full-screen Exercise Library demonstrating ListView, Custom Adapter, Spinner filtering,
 * ContextMenu (long-press), and PopupMenu.
 */
public class ExerciseListActivity extends AppCompatActivity {

    private ExerciseListAdapter adapter;
    private List<Exercise> currentList;
    private SessionManager sessionManager;

    private final String[] categories = {"All", "Lower Body", "Push", "Pull", "Core", "Mobility"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_exercise_list);

        sessionManager = new SessionManager(this);
        MaterialToolbar toolbar = findViewById(R.id.toolbar_exercises);
        toolbar.setNavigationOnClickListener(v -> finish());

        Spinner spCategory = findViewById(R.id.sp_exercise_category);
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_dropdown_item, categories);
        spCategory.setAdapter(catAdapter);

        ListView lvExercises = findViewById(R.id.lv_all_exercises);
        currentList = SampleDataProvider.getExercises();
        adapter = new ExerciseListAdapter(this, currentList,
                new ExerciseListAdapter.ExerciseActionListener() {
                    @Override
                    public void onViewCues(Exercise exercise) {
                        showDetails(exercise);
                    }

                    @Override
                    public void onLogExercise(Exercise exercise) {
                        openLogScreen(exercise);
                    }

                    @Override
                    public void onToggleFavorite(Exercise exercise) {
                        toggleFavorite(exercise);
                    }
                });
        lvExercises.setAdapter(adapter);
        registerForContextMenu(lvExercises);

        spCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentList = SampleDataProvider.filterByCategory(categories[position]);
                adapter.updateItems(currentList);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Keep existing list
            }
        });

        lvExercises.setOnItemClickListener((parent, view, position, id) ->
                showDetails(currentList.get(position)));
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        getMenuInflater().inflate(R.menu.menu_exercise_context, menu);
        menu.setHeaderTitle("Exercise Actions");
    }

    @Override
    public boolean onContextItemSelected(@NonNull MenuItem item) {
        if (!(item.getMenuInfo() instanceof AdapterView.AdapterContextMenuInfo)) {
            return super.onContextItemSelected(item);
        }
        AdapterView.AdapterContextMenuInfo info = (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info.position < 0 || info.position >= currentList.size()) {
            return super.onContextItemSelected(item);
        }
        Exercise ex = currentList.get(info.position);
        int id = item.getItemId();
        if (id == R.id.ctx_view_cues) {
            showDetails(ex);
            return true;
        } else if (id == R.id.ctx_log_exercise) {
            openLogScreen(ex);
            return true;
        } else if (id == R.id.ctx_toggle_fav) {
            toggleFavorite(ex);
            return true;
        }
        return super.onContextItemSelected(item);
    }

    private void showDetails(Exercise ex) {
        String fav = sessionManager.isFavoriteExercise(ex.getName()) ? " ★" : "";
        String body = "Category: " + ex.getCategory()
                + "\nTarget Muscles: " + ex.getTargetMuscle()
                + "\nRecommended: " + ex.getRecommendedSets()
                + "\nJoint Angles: >= " + ex.getExtendedAngleDeg() + "° / <= " + ex.getBottomAngleDeg() + "°"
                + "\n\nForm Cue:\n" + ex.getFormCue();

        new AlertDialog.Builder(this)
                .setTitle(ex.getName() + fav)
                .setMessage(body)
                .setPositiveButton("Log Workout", (d, w) -> openLogScreen(ex))
                .setNegativeButton("Close", null)
                .show();
    }

    private void openLogScreen(Exercise ex) {
        Intent intent = new Intent(this, LogWorkoutActivity.class);
        intent.putExtra("exercise_name", ex.getName());
        intent.putExtra("category", ex.getCategory());
        startActivity(intent);
    }

    private void toggleFavorite(Exercise ex) {
        sessionManager.toggleFavoriteExercise(ex.getName());
        boolean fav = sessionManager.isFavoriteExercise(ex.getName());
        Toast.makeText(this,
                ex.getName() + (fav ? " saved to favorites" : " removed from favorites"),
                Toast.LENGTH_SHORT).show();
    }
}
