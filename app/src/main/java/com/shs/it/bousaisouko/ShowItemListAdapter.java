package com.shs.it.bousaisouko;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ShowItemListAdapter extends RecyclerView.Adapter<ShowItemListAdapter.ItemViewHolder> {

    private List<ShowItem> itemList;
    private OnItemCheckListener listener;

    public interface OnItemCheckListener {
        void onCheckChange(ShowItem item, boolean isChecked);
    }

    public ShowItemListAdapter(List<ShowItem> itemList) {
        this.itemList = itemList;
    }

    public ShowItemListAdapter(List<ShowItem> itemList, OnItemCheckListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.showitem_list, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        ShowItem currentItem = itemList.get(position);

        holder.itemName.setText(currentItem.name);
        holder.itemCount.setText(String.valueOf(currentItem.count));
        holder.itemCategory.setText(currentItem.category != null ? currentItem.category : "未分類");

        holder.itemCheckBox.setOnCheckedChangeListener(null);
        holder.itemCheckBox.setChecked(currentItem.isChecked);

        holder.itemCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                currentItem.isChecked = isChecked;
                listener.onCheckChange(currentItem, isChecked);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itemList != null ? itemList.size() : 0;
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView itemName;
        TextView itemCount;
        TextView itemCategory;
        CheckBox itemCheckBox;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.itemName);
            itemCount = itemView.findViewById(R.id.itemCount);
            itemCategory = itemView.findViewById(R.id.itemCategory);
            itemCheckBox = itemView.findViewById(R.id.itemCheckBox);
        }
    }
}