package com.uzfit.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import com.uzfit.app.R;
import com.uzfit.app.models.Exercise;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom BaseAdapter for ListView displaying exercise image, title, category, description,
 * and a PopupMenu button (Assignment 3).
 */
public class ExerciseListAdapter extends BaseAdapter {

    public interface ExerciseActionListener {
        void onViewCues(Exercise exercise);
        void onLogExercise(Exercise exercise);
        void onToggleFavorite(Exercise exercise);
    }

    private final Context context;
    private final LayoutInflater inflater;
    private final List<Exercise> items = new ArrayList<>();
    private final ExerciseActionListener listener;

    public ExerciseListAdapter(Context context, List<Exercise> initialItems, ExerciseActionListener listener) {
        this.context = context;
        this.inflater = LayoutInflater.from(context);
        this.listener = listener;
        if (initialItems != null) {
            this.items.addAll(initialItems);
        }
    }

    public void updateItems(List<Exercise> newItems) {
        items.clear();
        if (newItems != null) {
            items.addAll(newItems);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Exercise getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_exercise, parent, false);
            holder = new ViewHolder();
            holder.icon = convertView.findViewById(R.id.iv_item_ex_icon);
            holder.title = convertView.findViewById(R.id.tv_item_ex_title);
            holder.meta = convertView.findViewById(R.id.tv_item_ex_meta);
            holder.desc = convertView.findViewById(R.id.tv_item_ex_desc);
            holder.btnMenu = convertView.findViewById(R.id.btn_item_ex_menu);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Exercise ex = getItem(position);
        holder.icon.setImageResource(ex.getIconResId());
        holder.title.setText(ex.getName());
        holder.meta.setText(ex.getCategory() + " • " + ex.getRecommendedSets());
        holder.desc.setText(ex.getDescription());

        holder.btnMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, v);
            popup.getMenuInflater().inflate(R.menu.menu_exercise_context, popup.getMenu());
            popup.setOnMenuItemClickListener(item -> {
                if (listener == null) return false;
                int id = item.getItemId();
                if (id == R.id.ctx_view_cues) {
                    listener.onViewCues(ex);
                    return true;
                } else if (id == R.id.ctx_log_exercise) {
                    listener.onLogExercise(ex);
                    return true;
                } else if (id == R.id.ctx_toggle_fav) {
                    listener.onToggleFavorite(ex);
                    return true;
                }
                return false;
            });
            popup.show();
        });

        return convertView;
    }

    private static class ViewHolder {
        ImageView icon;
        TextView title;
        TextView meta;
        TextView desc;
        ImageButton btnMenu;
    }
}
