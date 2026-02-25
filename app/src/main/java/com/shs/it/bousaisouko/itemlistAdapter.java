package com.shs.it.bousaisouko;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class itemlistAdapter extends RecyclerView.Adapter<itemlistAdapter.ItemViewHolder> {

    private List<Item> itemList;
    private OnItemActionListener listener;

    public interface OnItemActionListener {
        void onEditClick(Item item);
        void onCheckChange(Item item, boolean isChecked);
    }

    public itemlistAdapter(List<Item> itemList, OnItemActionListener listener) {
        this.itemList = itemList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_list, parent, false);
        return new ItemViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        Item currentItem = itemList.get(position);

        holder.itemName.setText(currentItem.name);
        holder.itemCount.setText(String.valueOf(currentItem.count));
        holder.itemCategory.setText(currentItem.category != null ? currentItem.category : "未分類");

        // Remove listener before setting state to avoid triggering it
        holder.itemCheckBox.setOnCheckedChangeListener(null);
        holder.itemCheckBox.setChecked(currentItem.isChecked);

        holder.itemCheckBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (listener != null) {
                currentItem.isChecked = isChecked;
                listener.onCheckChange(currentItem, isChecked);
            }
        });

        holder.editButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onEditClick(currentItem);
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
        Button editButton;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.itemName);
            itemCount = itemView.findViewById(R.id.itemCount);
            itemCategory = itemView.findViewById(R.id.itemCategory);
            itemCheckBox = itemView.findViewById(R.id.itemCheckBox);
            editButton = itemView.findViewById(R.id.editButton);
        }
    }
}