package com.shs.it.bousaisouko;

import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class itemlistflagment extends Fragment {
    public itemlistflagment() {}

    private String resevedPlaceID = null;
    private FirebaseFirestore db;
    private itemlistAdapter adapter;
    private List<Item> fullItemList = new ArrayList<>();
    private List<Item> itemList = new ArrayList<>();
    private RecyclerView recyclerView;
    private ChipGroup categoryChipGroup;
    Button addButton,backButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_item_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        addButton = view.findViewById(R.id.AddItemButton);
        backButton = view.findViewById(R.id.button_back);
        categoryChipGroup = view.findViewById(R.id.categoryChipGroup);

        setupFilterChips();

        if (getArguments() != null) {
            resevedPlaceID = getArguments().getString("placeID");
            Log.d("ItemListFragment", "受け取ったID: " + resevedPlaceID);
        }

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new itemlistAdapter(itemList, item -> {
            Bundle bundle = new Bundle();
            bundle.putString("itemName", item.name);
            bundle.putInt("itemCount", item.count);
            bundle.putString("itemCategory", item.category);
            bundle.putString("placeID", resevedPlaceID);

            try {
                androidx.navigation.fragment.NavHostFragment.findNavController(this)
                        .navigate(R.id.action_itemlistflagment_to_edititemfragment, bundle);
            } catch (Exception e) {
                Log.e("itemlistflagment", "ナビゲーションエラー: " + e.getMessage());
                Toast.makeText(getContext(), "ナビゲーションエラーが発生しました", Toast.LENGTH_SHORT).show();
            }
        });

        // Firestoreからデータを取得
        if (resevedPlaceID != null) {
            fetchItemsFromFirestore(resevedPlaceID);
        } else {
            Log.e("DEBUG", "placeIDが送られてきていません");
            Toast.makeText(getContext(), "IDが正しく渡されませんでした", Toast.LENGTH_SHORT).show();
        }

        backButton.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).popBackStack();
        });

        addButton.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("placeID", resevedPlaceID);

            try {
                androidx.navigation.fragment.NavHostFragment.findNavController(this)
                        .navigate(R.id.action_itemlistflagment_to_additemfragment, bundle);
            } catch (Exception e) {
                Log.e("itemlistflagment", "ナビゲーションエラー: " + e.getMessage());
                Toast.makeText(getContext(), "ナビゲーションエラーが発生しました", Toast.LENGTH_SHORT).show();
            }
        });

        categoryChipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (!checkedIds.isEmpty()) {
                int checkedId = checkedIds.get(0);
                Chip chip = group.findViewById(checkedId);
                if (chip != null) {
                    filterItems(chip.getText().toString());
                }
            }
        });
    }

    private void setupFilterChips() {
        String[] categories = getResources().getStringArray(R.array.categories);
        for (String category : categories) {
            Chip chip = new Chip(requireContext());
            chip.setText(category);
            chip.setCheckable(true);
            chip.setClickable(true);
            chip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
            chip.setPadding(24, 24, 24, 24);
            categoryChipGroup.addView(chip);
        }
    }

    private void filterItems(String category) {
        itemList.clear();
        if ("すべて".equals(category)) {
            itemList.addAll(fullItemList);
        } else {
            for (Item item : fullItemList) {
                if (category.equals(item.category)) {
                    itemList.add(item);
                }
            }
        }
        adapter.notifyDataSetChanged();
    }

    private void fetchItemsFromFirestore(String shelterID) {
        Log.d("DEBUG", "Firestoreから取得開始 ID: " + shelterID);

        db.collection("shelters")
                .document(shelterID)
                .get()
                .addOnCompleteListener(task -> {
                    if (!task.isSuccessful()) {
                        Log.e("DEBUG", "Firestore通信エラー:", task.getException());
                        Toast.makeText(getContext(), "通信に失敗しました", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    DocumentSnapshot document = task.getResult();

                    if (document == null || !document.exists()) {
                        Log.d("DEBUG", "指定されたシェルター(ID:" + shelterID + ")が存在しません");
                        Toast.makeText(getContext(), "避難所データが見つかりません", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    fullItemList.clear();
                    List<Map<String, Object>> itemsArray = (List<Map<String, Object>>) document.get("items");

                    if (itemsArray == null || itemsArray.isEmpty()) {
                        Log.d("DEBUG", "items配列が空、または存在しません");
                        Toast.makeText(getContext(), "登録されているアイテムはありません", Toast.LENGTH_SHORT).show();
                    } else {
                        Log.d("DEBUG", "取得成功: " + itemsArray.size() + "件のアイテムがあります");

                        for (Map<String, Object> itemMap : itemsArray) {
                            String name = (String) itemMap.get("name");
                            Long countLong = (Long) itemMap.get("count");
                            String category = (String) itemMap.get("category");
                            int count = (countLong != null) ? countLong.intValue() : 0;
                            fullItemList.add(new Item(name, count, category));
                        }
                    }

                    // 現在選択されているフィルタを適用
                    int checkedId = categoryChipGroup.getCheckedChipId();
                    if (checkedId != -1) {
                        Chip chip = categoryChipGroup.findViewById(checkedId);
                        if (chip != null) {
                            filterItems(chip.getText().toString());
                        } else {
                            filterItems("すべて");
                        }
                    } else {
                        filterItems("すべて");
                    }
                    recyclerView.setAdapter(adapter);
                });
    }
}