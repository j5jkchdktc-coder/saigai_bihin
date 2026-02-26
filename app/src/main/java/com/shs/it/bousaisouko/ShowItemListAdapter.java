package com.shs.it.bousaisouko;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class ShowItemListAdapter extends RecyclerView.Adapter<ShowItemListAdapter.ItemViewHolder> {

    private List<ShowItem> itemList;

    public ShowItemListAdapter(List<ShowItem> itemList) {
        this.itemList = itemList;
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

        holder.itemName.setText(currentItem.itemname);
        holder.itemCount.setText(String.valueOf(currentItem.itemcount));
        holder.itemCategory.setText(currentItem.itemcategory);
    }

    @Override
    public int getItemCount() {
        return itemList != null ? itemList.size() : 0;
    }

    static class ItemViewHolder extends RecyclerView.ViewHolder {
        TextView itemName;
        TextView itemCount;
        TextView itemCategory;

        public ItemViewHolder(@NonNull View itemView) {
            super(itemView);
            itemName = itemView.findViewById(R.id.itemName);
            itemCount = itemView.findViewById(R.id.itemCount);
            itemCategory = itemView.findViewById(R.id.itemCategoryLabel);
        }
    }
}