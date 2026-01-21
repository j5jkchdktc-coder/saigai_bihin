package com.shs.it.bousaisouko;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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
    private List<Item> itemList = new ArrayList<>();
    private RecyclerView recyclerView;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.itemlistflagment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new itemlistAdapter(itemList, item -> {
            Toast.makeText(getContext(), item.name + "を編集します", Toast.LENGTH_SHORT).show();

            // ここで編集用フラグメントへ遷移する処理などを書く
            // Bundle bundle = new Bundle();
            // bundle.putString("itemName", item.name);
            // NavHostFragment.findNavController(this).navigate(R.id.action_to_edit, bundle);
        });
        recyclerView.setAdapter(adapter);
        recyclerView.setAdapter(adapter);

        // 2. BundleからIDを受け取る
        if (getArguments() != null) {
            resevedPlaceID = getArguments().getString("placeID");
            Log.d("ItemListFragment", "受け取ったID: " + resevedPlaceID);
        }

        // 3. Firestoreからデータを取得
        if (resevedPlaceID != null) {
            fetchItemsFromFirestore(resevedPlaceID);
        } else {
            Toast.makeText(getContext(), "IDが正しく渡されませんでした", Toast.LENGTH_SHORT).show();
        }
    }

    private void fetchItemsFromFirestore(String shelterID) {
        db.collection("shelters")
                .document(shelterID)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        DocumentSnapshot document = task.getResult();
                        if (document.exists()) {
                            itemList.clear();

                            // 1. "items" という名前のリスト(配列)を取得
                            List<Map<String, Object>> itemsArray =
                                    (List<Map<String, Object>>) document.get("items");

                            if (itemsArray != null) {
                                // 2. リスト内の各要素（Map）をItemオブジェクトに変換
                                for (Map<String, Object> itemMap : itemsArray) {
                                    String name = (String) itemMap.get("name");
                                    Long countLong = (Long) itemMap.get("count");
                                    int count = (countLong != null) ? countLong.intValue() : 0;

                                    itemList.add(new Item(name, count));
                                }
                            }

                            // アダプターに更新を通知
                            adapter.notifyDataSetChanged();
                        }
                    } else {
                        Toast.makeText(getContext(), "取得に失敗しました", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}