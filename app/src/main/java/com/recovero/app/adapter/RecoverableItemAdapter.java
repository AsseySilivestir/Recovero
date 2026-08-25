package com.recovero.app.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.recovero.app.R;
import com.recovero.app.model.RecoverableItem;
import com.recovero.app.util.FormatUtil;

import java.util.ArrayList;
import java.util.List;

public class RecoverableItemAdapter extends RecyclerView.Adapter<RecoverableItemAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    private final Context ctx;
    private final List<RecoverableItem> items = new ArrayList<>();
    private final OnItemClickListener listener;

    public RecoverableItemAdapter(Context ctx, OnItemClickListener listener) {
        this.ctx = ctx;
        this.listener = listener;
    }

    public void setItems(List<RecoverableItem> newItems) {
        items.clear();
        if (newItems != null) items.addAll(newItems);
        notifyDataSetChanged();
    }

    public List<RecoverableItem> getItems() { return items; }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_recoverable, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        RecoverableItem item = items.get(position);
        if (item.getType() == RecoverableItem.Type.SMS) {
            holder.title.setText(item.getDisplayName());
            holder.subtitle.setText(item.getBody());
            holder.meta.setVisibility(View.GONE);
            holder.icon.setImageResource(R.drawable.ic_sms);
        } else {
            holder.title.setText(item.getDisplayName());
            StringBuilder sb = new StringBuilder();
            sb.append(FormatUtil.humanReadableSize(item.getSizeBytes()));
            sb.append("  •  ").append(FormatUtil.formatDate(item.getDateModified()));
            holder.subtitle.setText(sb.toString());
            holder.meta.setText(item.getPath());
            holder.meta.setVisibility(View.VISIBLE);
            switch (item.getType()) {
                case IMAGE:    holder.icon.setImageResource(R.drawable.ic_image); break;
                case DOCUMENT: holder.icon.setImageResource(R.drawable.ic_document); break;
                case APK:      holder.icon.setImageResource(R.drawable.ic_apk); break;
                case VIDEO:    holder.icon.setImageResource(R.drawable.ic_video); break;
                case AUDIO:    holder.icon.setImageResource(R.drawable.ic_audio); break;
                default:       holder.icon.setImageResource(R.drawable.ic_file); break;
            }
        }
        holder.checkBox.setOnCheckedChangeListener(null);
        holder.checkBox.setChecked(item.isSelected());
        holder.checkBox.setOnCheckedChangeListener((v, checked) -> {
            item.setSelected(checked);
            if (listener != null) listener.onItemClick(holder.getBindingAdapterPosition());
        });
        holder.itemView.setOnClickListener(v -> {
            boolean next = !item.isSelected();
            item.setSelected(next);
            holder.checkBox.setChecked(next);
            if (listener != null) listener.onItemClick(holder.getBindingAdapterPosition());
        });
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        final ImageView icon;
        final TextView  title;
        final TextView  subtitle;
        final TextView  meta;
        final CheckBox  checkBox;

        VH(@NonNull View itemView) {
            super(itemView);
            icon     = itemView.findViewById(R.id.icon);
            title    = itemView.findViewById(R.id.title);
            subtitle = itemView.findViewById(R.id.subtitle);
            meta     = itemView.findViewById(R.id.meta);
            checkBox = itemView.findViewById(R.id.checkbox);
        }
    }
}
