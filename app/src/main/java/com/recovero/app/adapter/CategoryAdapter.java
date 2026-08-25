package com.recovero.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.recovero.app.R;
import com.recovero.app.model.Category;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.VH> {

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    private final Context ctx;
    private final List<Category> categories;
    private final OnCategoryClickListener listener;

    public CategoryAdapter(Context ctx, List<Category> categories, OnCategoryClickListener listener) {
        this.ctx = ctx;
        this.categories = categories;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_category, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Category c = categories.get(position);
        holder.title.setText(c.titleRes);
        holder.desc.setText(c.descRes);
        holder.icon.setImageResource(c.iconRes);
        holder.iconBg.setBackgroundColor(c.accentColor);
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCategoryClick(c);
        });
    }

    @Override
    public int getItemCount() { return categories == null ? 0 : categories.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon;
        final View      iconBg;
        final TextView  title;
        final TextView  desc;

        VH(@NonNull View itemView) {
            super(itemView);
            icon   = itemView.findViewById(R.id.category_icon);
            iconBg = itemView.findViewById(R.id.category_icon_bg);
            title  = itemView.findViewById(R.id.category_title);
            desc   = itemView.findViewById(R.id.category_desc);
        }
    }
}
