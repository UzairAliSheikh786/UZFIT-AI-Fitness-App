package com.uzfit.app.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.uzfit.app.R;
import com.uzfit.app.models.ApiItem;

import java.util.ArrayList;
import java.util.List;

/**
 * Custom adapter for displaying parsed REST API JSON items in a ListView.
 */
public class ApiDataAdapter extends BaseAdapter {

    private final LayoutInflater inflater;
    private final List<ApiItem> items = new ArrayList<>();

    public ApiDataAdapter(Context context) {
        this.inflater = LayoutInflater.from(context);
    }

    public void setItems(List<ApiItem> newItems) {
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
    public ApiItem getItem(int position) {
        return items.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_api, parent, false);
            holder = new ViewHolder();
            holder.title = convertView.findViewById(R.id.tv_api_item_title);
            holder.threshold = convertView.findViewById(R.id.tv_api_item_threshold);
            holder.meta = convertView.findViewById(R.id.tv_api_item_meta);
            holder.desc = convertView.findViewById(R.id.tv_api_item_desc);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ApiItem item = getItem(position);
        holder.title.setText(item.getTitle());
        holder.threshold.setText(item.getThresholds());
        holder.meta.setText(item.getCategory() + " • " + item.getJoint());
        holder.desc.setText(item.getDescription());
        return convertView;
    }

    private static class ViewHolder {
        TextView title;
        TextView threshold;
        TextView meta;
        TextView desc;
    }
}
