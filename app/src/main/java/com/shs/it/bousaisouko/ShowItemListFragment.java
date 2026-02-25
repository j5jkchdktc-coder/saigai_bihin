package com.shs.it.bousaisouko;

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
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ShowItemListFragment extends Fragment {

    private String resevedPlaceID = null;
    private FirebaseFirestore db;
    private ShowItemListAdapter adapter;
    private List<ShowItem> itemList = new ArrayList<>();
    private RecyclerView recyclerView;

    private Button toEditPassword, backButton;

    public ShowItemListFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.showitemlistfragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        toEditPassword = view.findViewById(R.id.ToEditPasswardButton);
        backButton = view.findViewById(R.id.button_back);
        recyclerView = view.findViewById(R.id.recyclerView);

        if (getArguments() != null) {
            resevedPlaceID = getArguments().getString("placeID");
        }


        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));


        adapter = new ShowItemListAdapter(itemList, new ShowItemListAdapter.OnItemCheckListener() {
            @Override
            public void onCheckChange(ShowItem item, boolean isChecked) {
                updateItemCheckState(item, isChecked);
            }
        });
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
    }

    private void fetchItemsFromFirestore(String shelterID) {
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
                        itemList.clear();
                        List<Map<String, Object>> itemsArray = (List<Map<String, Object>>) document.get("items");

                        if (itemsArray != null) {
                            for (Map<String, Object> itemMap : itemsArray) {
                                String name = (String) itemMap.get("name");
                                Long countLong = (Long) itemMap.get("count");
                                int count = (countLong != null) ? countLong.intValue() : 0;
                                String category = (String) itemMap.get("category");
                                Boolean checked = (Boolean) itemMap.get("isChecked");

                                ShowItem showItem = new ShowItem(name, count);
                                showItem.category = category != null ? category : "未分類";
                                showItem.isChecked = checked != null ? checked : false;
                                itemList.add(showItem);
                            }
                        }
                        adapter.notifyDataSetChanged();
                    }
                });
    }

    private void updateItemCheckState(ShowItem item, boolean isChecked) {
        // We need to update Firestore. Since it's an array, we'll update the whole list.
        // This is not very efficient for large lists but works for this scope.
        // First we convert ShowItem list back to something Firestore likes or just update the field.
        db.collection("shelters").document(resevedPlaceID)
                .update("items", itemList)
                .addOnFailureListener(e -> Log.e("DEBUG", "Update failed", e));
    }
}