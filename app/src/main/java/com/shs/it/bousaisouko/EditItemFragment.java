package com.shs.it.bousaisouko;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

public class EditItemFragment extends Fragment {
    public EditItemFragment() {}

    EditText editTextAndShowCount;
    Button increaseCountButton;
    Button decreaseCountButton;
    Button submitEditItemButton;
    TextView Item_Name_display;
    TextView Item_Count_display;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.edititemfragment, container, false);
    }
    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        Item_Name_display = view.findViewById(R.id.Item_Name_TextView);
        Item_Count_display = view.findViewById(R.id.Item_Count_TextView);
        editTextAndShowCount = view.findViewById(R.id.editAndShowCount);
        increaseCountButton = view.findViewById(R.id.CountUpButton);
        decreaseCountButton = view.findViewById(R.id.CountDownButton);
        submitEditItemButton = view.findViewById(R.id.submit);

        if (getArguments() != null) {
            String name = getArguments().getString("itemName");
            int count = getArguments().getInt("itemCount");

            Item_Name_display.setText(name);
            Item_Count_display.setText(String.valueOf(count));
            editTextAndShowCount.setText(String.valueOf(count));

            increaseCountButton.setOnClickListener(v -> {
                int currentCount = Integer.parseInt(editTextAndShowCount.getText().toString());
                currentCount++;
                editTextAndShowCount.setText(String.valueOf(currentCount));
            });
            decreaseCountButton.setOnClickListener(v -> {
                int currentCount = Integer.parseInt(editTextAndShowCount.getText().toString());
                if (currentCount > 0) {
                    currentCount--;
                    editTextAndShowCount.setText(String.valueOf(currentCount));
                }
            });

            // EditItemFragment.java の submitEditItemButton.setOnClickListener 内

            submitEditItemButton.setOnClickListener(v -> {
                int newCount = Integer.parseInt(editTextAndShowCount.getText().toString());
                String itemName = Item_Name_display.getText().toString();
                // 前の画面から placeID も受け取っておく必要があります
                String placeID = getArguments().getString("placeID");

                FirebaseFirestore db = FirebaseFirestore.getInstance();

                // 1. まず現在のドキュメントを取得
                db.collection("shelters").document(placeID).get().addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<Map<String, Object>> itemsArray = (List<Map<String, Object>>) documentSnapshot.get("items");

                        if (itemsArray != null) {
                            for (Map<String, Object> itemMap : itemsArray) {
                                if (itemName.equals(itemMap.get("name"))) {
                                    itemMap.put("count", newCount);
                                    break;
                                }
                            }

                            //Firestoreに保存
                            db.collection("shelters").document(placeID)
                                    .update("items", itemsArray)
                                    .addOnSuccessListener(aVoid -> {
                                        Toast.makeText(getContext(), "更新しました", Toast.LENGTH_SHORT).show();
                                        getParentFragmentManager().popBackStack();
                                    })
                                    .addOnFailureListener(e -> Toast.makeText(getContext(), "更新失敗", Toast.LENGTH_SHORT).show());
                        }
                    }
                });
            });
        }
    }
}
