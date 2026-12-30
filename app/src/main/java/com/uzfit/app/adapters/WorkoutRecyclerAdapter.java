package com.uzfit.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.uzfit.app.R;
import com.uzfit.app.models.WorkoutRecord;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter displaying SQLite workout records with PopupMenu actions.
 */
public class WorkoutRecyclerAdapter extends RecyclerView.Adapter<WorkoutRecyclerAdapter.ViewHolder> {

    public interface WorkoutActionListener {
        void onViewDetails(WorkoutRecord record);
        void onDeleteRecord(WorkoutRecord record);
    }

    private final Context context;
    private final List<WorkoutRecord> records = new ArrayList<>();
    private final WorkoutActionListener listener;

    public WorkoutRecyclerAdapter(Context context, WorkoutActionListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void setRecords(List<WorkoutRecord> newRecords) {
        records.clear();
        if (newRecords != null) {
            records.addAll(newRecords);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_workout, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WorkoutRecord rec = records.get(position);
        holder.title.setText(rec.getTitle());
        holder.sub.setText(rec.getExerciseName() + " • " + rec.getCategory());
        holder.stats.setText(rec.getSets() + " sets • " + rec.getReps() + " reps • "
                + rec.getDurationMin() + " min • " + rec.getCalories() + " est. kcal");
        holder.date.setText(rec.getCreatedAt() + " • Avg ROM: " + rec.getAvgRomDeg() + "°");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onViewDetails(rec);
        });

        holder.btnPopup.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, v);
            popup.getMenuInflater().inflate(R.menu.menu_workout_popup, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (listener == null) return false;
                if (item.getItemId() == R.id.pop_view_details) {
                    listener.onViewDetails(rec);
                    return true;
                } else if (item.getItemId() == R.id.pop_delete_record) {
                    listener.onDeleteRecord(rec);
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return records.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView sub;
        final TextView stats;
        final TextView date;
        final ImageButton btnPopup;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tv_workout_title);
            sub = itemView.findViewById(R.id.tv_workout_sub);
            stats = itemView.findViewById(R.id.tv_workout_stats);
            date = itemView.findViewById(R.id.tv_workout_date);
            btnPopup = itemView.findViewById(R.id.btn_workout_popup);
        }
    }
}
