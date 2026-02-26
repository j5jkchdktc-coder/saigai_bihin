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

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShowItemListFragment extends Fragment {

    private String resevedPlaceID = null;
    private FirebaseFirestore db;
    private ShowItemListAdapter adapter;
    private List<ShowItem> fullItemList = new ArrayList<>();
    private List<ShowItem> itemList = new ArrayList<>();
    private RecyclerView recyclerView;
    private ChipGroup categoryChipGroup;

    private Button toEditPassword, backButton;

    public ShowItemListFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_show_item_list, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        toEditPassword = view.findViewById(R.id.ToEditPasswardButton);
        backButton = view.findViewById(R.id.button_back);
        recyclerView = view.findViewById(R.id.recyclerView);
        categoryChipGroup = view.findViewById(R.id.categoryChipGroup);

        setupFilterChips();

        if (getArguments() != null) {
            resevedPlaceID = getArguments().getString("placeID");
        }


        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));


        adapter = new ShowItemListAdapter(itemList);
        recyclerView.setAdapter(adapter);

        recyclerView.setAdapter(adapter);

        if (resevedPlaceID != null) {
            fetchItemsFromFirestore(resevedPlaceID);
        } else {
            Log.e("DEBUG", "placeIDが渡されていません");
            Toast.makeText(getContext(), "IDエラー", Toast.LENGTH_SHORT).show();
        }


        backButton.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).popBackStack();
        });

        toEditPassword.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("placeID", resevedPlaceID);

            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_showitemlistfragment_to_passwordFragment, bundle);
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
            // style manually since we can't easily apply style to dynamic chips without a layout inflater
            chip.setPadding(24, 24, 24, 24);
            categoryChipGroup.addView(chip);
        }
    }

    private void filterItems(String category) {
        itemList.clear();
        if ("すべて".equals(category)) {
            itemList.addAll(fullItemList);
        } else {
            for (ShowItem item : fullItemList) {
                if (category.equals(item.itemcategory)) {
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
                    if (!isAdded()) return;

                    if (!task.isSuccessful()) {
                        Log.e("DEBUG", "通信エラー", task.getException());
                        return;
                    }

                    DocumentSnapshot document = task.getResult();
                    if (document != null && document.exists()) {
                        fullItemList.clear();
                        List<Map<String, Object>> itemsArray = (List<Map<String, Object>>) document.get("items");

                        if (itemsArray != null) {
                            for (Map<String, Object> itemMap : itemsArray) {
                                String name = (String) itemMap.get("name");
                                Long countLong = (Long) itemMap.get("count");
                                String category = (String) itemMap.get("category");
                                int count = (countLong != null) ? countLong.intValue() : 0;

                                // ShowItem クラスのリストに追加
                                fullItemList.add(new ShowItem(name, count, category));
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
                    }
                });
    }
}