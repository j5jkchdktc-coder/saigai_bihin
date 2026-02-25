package com.shs.it.bousaisouko;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;


public class itemlistAdapter extends RecyclerView.Adapter<itemlistAdapter.ItemViewHolder> {

    private List<Item> itemList;
    private OnEditClickListener listener; // 編集ボタン用のリスナー

    // 編集ボタンが押された時のためのインターフェース
    public interface OnEditClickListener {
        void onEditClick(Item item);
    }

    public itemlistAdapter(List<Item> itemList, OnEditClickListener listener) {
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
        holder.itemCategory.setText(currentItem.category);

        // 編集ボタンのクリック処理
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
        Button editButton; // 追加

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.itemName);
            itemCount = itemView.findViewById(R.id.itemCount);
            itemCategory = itemView.findViewById(R.id.itemCategoryLabel);
            editButton = itemView.findViewById(R.id.editButton);
        }
    }
}