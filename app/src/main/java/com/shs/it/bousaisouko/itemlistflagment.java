package com.shs.it.bousaisouko;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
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

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class itemlistflagment extends Fragment {
    public itemlistflagment() {}

    private String resevedPlaceID = null;
    private FirebaseFirestore db;
    private itemlistAdapter adapter;
    private List<Item> itemList = new ArrayList<>();
    private RecyclerView recyclerView;
    Button addButton, backButton, quickAddButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.itemlistflagment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        addButton = view.findViewById(R.id.AddItemButton);
        backButton = view.findViewById(R.id.button_back);
        quickAddButton = view.findViewById(R.id.QuickAddButton);
        recyclerView = view.findViewById(R.id.recyclerView);

        if (getArguments() != null) {
            resevedPlaceID = getArguments().getString("placeID");
        }

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new itemlistAdapter(itemList, new itemlistAdapter.OnItemActionListener() {
            @Override
            public void onEditClick(Item item) {
                Bundle bundle = new Bundle();
                bundle.putString("itemName", item.name);
                bundle.putInt("itemCount", item.count);
                bundle.putString("placeID", resevedPlaceID);

                try {
                    NavHostFragment.findNavController(itemlistflagment.this)
                            .navigate(R.id.action_itemlistflagment_to_edititemfragment, bundle);
                } catch (Exception e) {
                    Log.e("itemlistflagment", "ナビゲーションエラー: " + e.getMessage());
                }
            }

            @Override
            public void onCheckChange(Item item, boolean isChecked) {
                updateItemCheckState(item, isChecked);
            }
        });
        recyclerView.setAdapter(adapter);

        if (resevedPlaceID != null) {
            fetchItemsFromFirestore(resevedPlaceID);
        } else {
            Toast.makeText(getContext(), "IDが正しく渡されませんでした", Toast.LENGTH_SHORT).show();
        }

        backButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        addButton.setOnClickListener(v -> {
            Bundle bundle = new Bundle();
            bundle.putString("placeID", resevedPlaceID);
            NavHostFragment.findNavController(this).navigate(R.id.action_itemlistflagment_to_additemfragment, bundle);
        });

        quickAddButton.setOnClickListener(v -> showQuickAddDialog());
    }

    private void fetchItemsFromFirestore(String shelterID) {
        db.collection("shelters").document(shelterID).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                DocumentSnapshot document = task.getResult();
                if (document.exists()) {
                    itemList.clear();
                    List<Map<String, Object>> itemsArray = (List<Map<String, Object>>) document.get("items");
                    if (itemsArray != null) {
                        for (Map<String, Object> itemMap : itemsArray) {
                            String name = (String) itemMap.get("name");
                            Long countLong = (Long) itemMap.get("count");
                            int count = (countLong != null) ? countLong.intValue() : 0;
                            String category = (String) itemMap.get("category");
                            Boolean checked = (Boolean) itemMap.get("isChecked");

                            Item item = new Item(name, count, category != null ? category : "未分類");
                            item.isChecked = checked != null ? checked : false;
                            itemList.add(item);
                        }
                    }
                    adapter.notifyDataSetChanged();
                }
            }
        });
    }

    private void updateItemCheckState(Item item, boolean isChecked) {
        // Firestore内の配列を更新するのは少し面倒だが、一旦全削除して入れ直すか、
        // インデックスがわからないので、現在のリストを丸ごと更新するのが確実
        db.collection("shelters").document(resevedPlaceID)
                .update("items", itemList) // itemList内のオブジェクトがisChecked更新済みであることを前提
                .addOnFailureListener(e -> Log.e("DEBUG", "Update failed", e));
    }

    private void showQuickAddDialog() {
        String[] options = {"全員共通", "男性向け", "女性向け", "高齢者向け", "乳幼児向け", "ペット向け"};
        boolean[] checkedItems = new boolean[options.length];

        new AlertDialog.Builder(getContext())
                .setTitle("追加したいカテゴリを選択してください")
                .setMultiChoiceItems(options, checkedItems, (dialog, which, isChecked) -> checkedItems[which] = isChecked)
                .setPositiveButton("追加", (dialog, which) -> {
                    List<Item> presets = new ArrayList<>();
                    if (checkedItems[0]) addEssentialPresets(presets);
                    if (checkedItems[1]) addMenPresets(presets);
                    if (checkedItems[2]) addWomenPresets(presets);
                    if (checkedItems[3]) addElderlyPresets(presets);
                    if (checkedItems[4]) addBabyPresets(presets);
                    if (checkedItems[5]) addPetPresets(presets);

                    savePresetsToFirestore(presets);
                })
                .setNegativeButton("キャンセル", null)
                .show();
    }

    private void addEssentialPresets(List<Item> list) {
        list.add(new Item("飲料水(3日分)", 9, "全員共通"));
        list.add(new Item("非常食(3日分)", 9, "全員共通"));
        list.add(new Item("懐中電灯", 1, "全員共通"));
        list.add(new Item("携帯ラジオ", 1, "全員共通"));
        list.add(new Item("予備電池", 4, "全員共通"));
        list.add(new Item("救急用品セット", 1, "全員共通"));
        list.add(new Item("モバイルバッテリー", 1, "全員共通"));
        list.add(new Item("マスク", 10, "全員共通"));
        list.add(new Item("軍手", 1, "全員共通"));
    }

    private void addMenPresets(List<Item> list) {
        list.add(new Item("カミソリ", 1, "男性向け"));
        list.add(new Item("簡易トイレ(多め)", 10, "男性向け"));
    }

    private void addWomenPresets(List<Item> list) {
        list.add(new Item("生理用品", 20, "女性向け"));
        list.add(new Item("サニタリーショーツ", 2, "女性向け"));
        list.add(new Item("おりものシート", 10, "女性向け"));
        list.add(new Item("鏡・手鏡", 1, "女性向け"));
        list.add(new Item("髪ゴム", 2, "女性向け"));
    }

    private void addElderlyPresets(List<Item> list) {
        list.add(new Item("持病の薬(1週間分)", 1, "高齢者向け"));
        list.add(new Item("お薬手帳コピー", 1, "高齢者向け"));
        list.add(new Item("入れ歯洗浄剤", 1, "高齢者向け"));
        list.add(new Item("老眼鏡", 1, "高齢者向け"));
        list.add(new Item("補聴器予備電池", 1, "高齢者向け"));
    }

    private void addBabyPresets(List<Item> list) {
        list.add(new Item("紙おむつ", 30, "乳幼児向け"));
        list.add(new Item("おしりふき", 1, "乳幼児向け"));
        list.add(new Item("粉ミルク・液体ミルク", 1, "乳幼児向け"));
        list.add(new Item("離乳食", 10, "乳幼児向け"));
        list.add(new Item("哺乳瓶", 1, "乳幼児向け"));
        list.add(new Item("抱っこ紐", 1, "乳幼児向け"));
    }

    private void addPetPresets(List<Item> list) {
        list.add(new Item("ペットフード(7日分)", 1, "ペット向け"));
        list.add(new Item("ペット用飲料水", 1, "ペット向け"));
        list.add(new Item("リード・首輪", 1, "ペット向け"));
        list.add(new Item("ペットシーツ", 10, "ペット向け"));
        list.add(new Item("常備薬(ペット用)", 1, "ペット向け"));
    }

    private void savePresetsToFirestore(List<Item> presets) {
        if (presets.isEmpty()) return;

        db.collection("shelters").document(resevedPlaceID)
                .update("items", FieldValue.arrayUnion(presets.toArray()))
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "おすすめアイテムを追加しました", Toast.LENGTH_SHORT).show();
                    fetchItemsFromFirestore(resevedPlaceID);
                })
                .addOnFailureListener(e -> Toast.makeText(getContext(), "追加に失敗しました", Toast.LENGTH_SHORT).show());
    }
}