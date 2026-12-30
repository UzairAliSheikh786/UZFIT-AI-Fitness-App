package com.uzfit.app.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.uzfit.app.R;
import com.uzfit.app.activities.AiCoachActivity;
import com.uzfit.app.activities.ApiDemoActivity;
import com.uzfit.app.activities.BiomechanicsActivity;
import com.uzfit.app.activities.DashboardActivity;
import com.uzfit.app.activities.ExerciseListActivity;
import com.uzfit.app.activities.ProfileActivity;
import com.uzfit.app.activities.WebViewActivity;
import com.uzfit.app.data.DatabaseHelper;
import com.uzfit.app.data.SessionManager;

/**
 * Dashboard Tab 1: Overview with real SQLite KPIs and 6 GridLayout action cards.
 */
public class OverviewFragment extends Fragment {

    private TextView tvGreeting;
    private TextView tvGoal;
    private TextView tvSessions;
    private TextView tvReps;
    private TextView tvCalories;

    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_overview, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        sessionManager = new SessionManager(requireContext());
        dbHelper = new DatabaseHelper(requireContext());

        tvGreeting = view.findViewById(R.id.tv_overview_greeting);
        tvGoal = view.findViewById(R.id.tv_overview_goal);
        tvSessions = view.findViewById(R.id.tv_kpi_sessions);
        tvReps = view.findViewById(R.id.tv_kpi_reps);
        tvCalories = view.findViewById(R.id.tv_kpi_calories);

        // Wire all 6 dashboard cards to real actions
        view.findViewById(R.id.card_workout_plans).setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).selectTab(1);
            }
        });
        view.findViewById(R.id.card_ai_coach).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AiCoachActivity.class)));
        view.findViewById(R.id.card_progress).setOnClickListener(v -> {
            if (getActivity() instanceof DashboardActivity) {
                ((DashboardActivity) getActivity()).selectTab(2);
            }
        });
        view.findViewById(R.id.card_exercises).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ExerciseListActivity.class)));
        view.findViewById(R.id.card_biomechanics).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), BiomechanicsActivity.class)));
        view.findViewById(R.id.card_profile).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ProfileActivity.class)));

        // Quick integration buttons
        view.findViewById(R.id.card_open_api).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), ApiDemoActivity.class)));
        view.findViewById(R.id.card_open_web).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), WebViewActivity.class)));

        refreshData();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshData();
    }

    public void refreshData() {
        if (getContext() == null || tvGreeting == null) return;
        String name = sessionManager.getUserName();
        tvGreeting.setText("Welcome, " + name);
        tvGoal.setText("Goal: " + sessionManager.getPrimaryGoal());
        tvSessions.setText(String.valueOf(dbHelper.getTotalSessions()));
        tvReps.setText(String.valueOf(dbHelper.getTotalReps()));
        tvCalories.setText(String.valueOf(dbHelper.getTotalCalories()));
    }
}
