package com.uzfit.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.uzfit.app.R;
import com.uzfit.app.activities.LogWorkoutActivity;
import com.uzfit.app.adapters.WorkoutRecyclerAdapter;
import com.uzfit.app.data.DatabaseHelper;
import com.uzfit.app.models.WorkoutRecord;

import java.util.List;

/**
 * Dashboard Tab 3: Displays SQLite summary KPIs and saved workouts in a RecyclerView
 * with PopupMenu for viewing details or deleting records.
 */
public class ProgressFragment extends Fragment {

    private DatabaseHelper dbHelper;
    private WorkoutRecyclerAdapter adapter;
    private TextView tvSessions;
    private TextView tvReps;
    private TextView tvCalories;
    private TextView tvRom;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_progress, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        dbHelper = new DatabaseHelper(requireContext());
        tvSessions = view.findViewById(R.id.tv_prog_sessions);
        tvReps = view.findViewById(R.id.tv_prog_reps);
        tvCalories = view.findViewById(R.id.tv_prog_calories);
        tvRom = view.findViewById(R.id.tv_prog_rom);
        tvEmpty = view.findViewById(R.id.tv_empty_workouts);

        RecyclerView rvWorkouts = view.findViewById(R.id.rv_workouts);
        rvWorkouts.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new WorkoutRecyclerAdapter(requireContext(),
                new WorkoutRecyclerAdapter.WorkoutActionListener() {
                    @Override
                    public void onViewDetails(WorkoutRecord record) {
                        showRecordDetails(record);
                    }

                    @Override
                    public void onDeleteRecord(WorkoutRecord record) {
                        confirmDelete(record);
                    }
                });
        rvWorkouts.setAdapter(adapter);

        view.findViewById(R.id.btn_progress_log).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), LogWorkoutActivity.class)));

        refreshData();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    public void refreshData() {
        if (getContext() == null || dbHelper == null || adapter == null) return;
        List<WorkoutRecord> records = dbHelper.getAllWorkouts();
        adapter.setRecords(records);

        tvSessions.setText(String.valueOf(dbHelper.getTotalSessions()));
        tvReps.setText(String.valueOf(dbHelper.getTotalReps()));
        tvCalories.setText(String.valueOf(dbHelper.getTotalCalories()));
        tvRom.setText(dbHelper.getAverageRom() + "°");
        tvEmpty.setVisibility(records.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void showRecordDetails(WorkoutRecord rec) {
        String msg = "Exercise: " + rec.getExerciseName()
                + "\nCategory: " + rec.getCategory()
                + "\nSets x Reps: " + rec.getSets() + " sets / " + rec.getReps() + " total reps"
                + "\nDuration: " + rec.getDurationMin() + " min"
                + "\nEstimated Calories: " + rec.getCalories() + " kcal"
                + "\nAverage ROM: " + rec.getAvgRomDeg() + "°"
                + "\nDate: " + rec.getCreatedAt()
                + (rec.getNotes() != null && !rec.getNotes().isEmpty() ? "\n\nNotes:\n" + rec.getNotes() : "");

        new AlertDialog.Builder(requireContext())
                .setTitle(rec.getTitle())
                .setMessage(msg)
                .setPositiveButton("OK", null)
                .setNegativeButton("Delete", (d, w) -> confirmDelete(rec))
                .show();
    }

    private void confirmDelete(WorkoutRecord rec) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Workout?")
                .setMessage("Remove \"" + rec.getTitle() + "\" from SQLite?")
                .setPositiveButton("Delete", (d, w) -> {
                    dbHelper.deleteWorkout(rec.getId());
                    Toast.makeText(requireContext(), "Workout deleted", Toast.LENGTH_SHORT).show();
                    refreshData();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
