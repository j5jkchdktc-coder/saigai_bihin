package com.shs.it.bousaisouko;

import android.content.Context;
import android.os.Bundle;
import android.util.Log;
import android.view.KeyEvent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EditItemFragment extends Fragment {
    public EditItemFragment() {}

    EditText editTextAndShowCount;
    Button increaseCountButton;
    Button decreaseCountButton;
    Button submitEditItemButton;
    Button delateItemButton;
    TextView Item_Name_display;
    TextView Item_Count_display;
    Spinner CategorySpinner;

    int newCount = 0;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_edit_item, container, false);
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
        delateItemButton = view.findViewById(R.id.delateItemButton);
        CategorySpinner = view.findViewById(R.id.CategorySpinner);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        CategorySpinner.setAdapter(adapter);

        if (getArguments() != null) {
            String name = getArguments().getString("itemName");
            int count = getArguments().getInt("itemCount");
            String category = getArguments().getString("itemCategory");

            Item_Name_display.setText(name);
            Item_Count_display.setText(String.valueOf(count));
            editTextAndShowCount.setText(String.valueOf(count));

            if (category != null) {
                int spinnerPosition = adapter.getPosition(category);
                CategorySpinner.setSelection(spinnerPosition);
            }

            increaseCountButton.setOnClickListener(v -> {
                String input = editTextAndShowCount.getText().toString().trim();
                int currentCount = 0;
                if (!input.isEmpty()) {
                    try {
                        currentCount = Integer.parseInt(input);
                        currentCount++;
                    } catch (NumberFormatException e) {
                        currentCount = Integer.MAX_VALUE;
                    }
                }
                editTextAndShowCount.setText(String.valueOf(currentCount));
            });
            decreaseCountButton.setOnClickListener(v -> {
                String input = editTextAndShowCount.getText().toString().trim();
                int currentCount = 0;
                if (!input.isEmpty()) {
                    try {
                        currentCount = Integer.parseInt(input);
                    } catch (NumberFormatException e) {
                        currentCount = Integer.MAX_VALUE;
                    }
                }
                if (currentCount > 0) {
                    currentCount--;
                }
                editTextAndShowCount.setText(String.valueOf(currentCount));
            });

            delateItemButton.setOnClickListener(v -> {
                String itemName = Item_Name_display.getText().toString();
                String placeID = getArguments().getString("placeID");

                FirebaseFirestore db = FirebaseFirestore.getInstance();

                db.collection("shelters").document(placeID).get().addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        List<Map<String, Object>> itemsArray = (List<Map<String, Object>>) documentSnapshot.get("items");

                        if (itemsArray != null) {
                            boolean removed = itemsArray.removeIf(item -> itemName.equals(item.get("name")));

                            if (removed) {
                                db.collection("shelters").document(placeID)
                                        .update("items", itemsArray)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(getContext(), "削除しました", Toast.LENGTH_SHORT).show();
                                            getParentFragmentManager().popBackStack(); // 前の画面に戻る
                                        })
                                        .addOnFailureListener(e -> Toast.makeText(getContext(), "削除に失敗しました", Toast.LENGTH_SHORT).show());
                            }
                        }
                    }
                }).addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "データベース接続エラー", Toast.LENGTH_SHORT).show();
                });
            });


            submitEditItemButton.setOnClickListener(v -> {
                String input = editTextAndShowCount.getText().toString().trim();
                newCount = 0;
                if (!input.isEmpty()) {
                    try {
                        newCount = Integer.parseInt(input);
                    } catch (NumberFormatException e) {
                        newCount = Integer.MAX_VALUE;
                    }
                }
                String itemName = Item_Name_display.getText().toString();
                String placeID = getArguments().getString("placeID");
                String newCategory = CategorySpinner.getSelectedItem().toString();

                try {
                    FirebaseFirestore db = FirebaseFirestore.getInstance();

                    db.collection("shelters").document(placeID).get().addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            List<Map<String, Object>> itemsArray = (List<Map<String, Object>>) documentSnapshot.get("items");

                            try {
                                for (Map<String, Object> itemMap : itemsArray) {
                                    if (itemName.equals(itemMap.get("name"))) {
                                        itemMap.put("count", newCount);
                                        itemMap.put("category", newCategory);
                                        break;
                                    }
                                }

                                db.collection("shelters").document(placeID)
                                        .update("items", itemsArray)
                                        .addOnSuccessListener(aVoid -> {
                                            Toast.makeText(getContext(), "更新しました", Toast.LENGTH_SHORT).show();
                                            getParentFragmentManager().popBackStack();
                                        })
                                        .addOnFailureListener(e -> Toast.makeText(getContext(), "更新失敗", Toast.LENGTH_SHORT).show());

                            } catch (Exception e) {
                                Toast.makeText(getContext(), "保存の際にリスト構造が無であった可能性があります。", Toast.LENGTH_SHORT).show();
                                throw new RuntimeException(e);
                            }
                        }
                    });
                } catch (Exception e) {
                    Toast.makeText(getContext(), "Firebaseのデータベースを取得できませんでした。", Toast.LENGTH_SHORT).show();
                    throw new RuntimeException(e);
                }
            });
        }
    }
}
