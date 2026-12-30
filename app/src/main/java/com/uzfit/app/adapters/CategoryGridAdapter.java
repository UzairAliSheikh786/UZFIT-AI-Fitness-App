package com.uzfit.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.uzfit.app.R;
import com.uzfit.app.models.WorkoutCategory;

import java.util.List;

/**
 * Custom BaseAdapter for GridView displaying workout category cards (Assignment 3).
 */
public class CategoryGridAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<WorkoutCategory> items;

    public CategoryGridAdapter(Context context, List<WorkoutCategory> items) {
        this.inflater = LayoutInflater.from(context);
        this.items = items;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public WorkoutCategory getItem(int position) {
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
            convertView = inflater.inflate(R.layout.item_category, parent, false);
            holder = new ViewHolder();
            holder.icon = convertView.findViewById(R.id.iv_cat_icon);
            holder.title = convertView.findViewById(R.id.tv_cat_title);
            holder.count = convertView.findViewById(R.id.tv_cat_count);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        WorkoutCategory cat = getItem(position);
        holder.icon.setImageResource(cat.getIconResId());
        holder.title.setText(cat.getTitle());
        holder.count.setText(cat.getExerciseCount() + " moves");
        return convertView;
    }

    private static class ViewHolder {
        ImageView icon;
        TextView title;
        TextView count;
    }
}
