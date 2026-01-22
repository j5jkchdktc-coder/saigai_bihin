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
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;
import java.util.Map;

public class AddItemFragment extends Fragment {
    public AddItemFragment() {}

    private FirebaseFirestore db;
    private String resevedPlaceID = null;
    private EditText ItemNameInput, ItemCountInput;
    private Button SubmitButton, BackButton, IncreaseButton, DecreaseButton;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.additemfragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseFirestore.getInstance();

        if (getArguments() != null) {
            resevedPlaceID = getArguments().getString("placeID");
        }

        if (resevedPlaceID == null) {
            Toast.makeText(getContext(), "エラー: 場所IDが見つかりません", Toast.LENGTH_SHORT).show();
            NavHostFragment.findNavController(this).popBackStack();
            return;
        }

        ItemNameInput = view.findViewById(R.id.InputItemName);
        ItemCountInput = view.findViewById(R.id.editAndShowCount);
        IncreaseButton = view.findViewById(R.id.CountUpButton);
        DecreaseButton = view.findViewById(R.id.CountDownButton);
        SubmitButton = view.findViewById(R.id.SubmitButton);
        BackButton = view.findViewById(R.id.BackButton);

        IncreaseButton.setOnClickListener(v -> {
            int count = getSafeCount();
            ItemCountInput.setText(String.valueOf(count + 1));
        });

        DecreaseButton.setOnClickListener(v -> {
            int count = getSafeCount();
            if (count > 0) {
                ItemCountInput.setText(String.valueOf(count - 1));
            }
        });

        BackButton.setOnClickListener(v -> NavHostFragment.findNavController(this).popBackStack());

        SubmitButton.setOnClickListener(v -> {
            String itemName = ItemNameInput.getText().toString().trim();
            int finalCount = getSafeCount();

            if (itemName.isEmpty()) {
                Toast.makeText(getContext(), "アイテム名を入力してください", Toast.LENGTH_SHORT).show();
                return;
            }

            SubmitButton.setEnabled(false);

            db.collection("shelters").document(resevedPlaceID)
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            List<Map<String, Object>> itemsArray = (List<Map<String, Object>>) documentSnapshot.get("items");
                            if (itemsArray != null) {
                                for (Map<String, Object> itemMap : itemsArray) {
                                    String existingName = (String) itemMap.get("name");
                                    if (itemName.equalsIgnoreCase(existingName)) {
                                        Toast.makeText(getContext(), "エラー: 同じ名前のアイテムが既にあります", Toast.LENGTH_SHORT).show();
                                        SubmitButton.setEnabled(true);
                                        return;
                                    }
                                }
                            }
                            saveItemToFirestore(itemName, finalCount);
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e("AddItemFragment", "チェック失敗", e);
                        SubmitButton.setEnabled(true);
                    });
        });

        setupEditorAction(ItemNameInput);
        setupEditorAction(ItemCountInput);
    }

    private int getSafeCount() {
        String input = ItemCountInput.getText().toString().trim();
        try {
            return input.isEmpty() ? 0 : Integer.parseInt(input);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private void setupEditorAction(EditText editText) {
        editText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                if (imm != null) imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                v.clearFocus();
                return true;
            }
            return false;
        });
    }

    private void saveItemToFirestore(String name, int count) {
        Item newItem = new Item(name, count);
        db.collection("shelters")
                .document(resevedPlaceID)
                .update("items", FieldValue.arrayUnion(newItem))
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "アイテムを追加しました", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(this).popBackStack();
                })
                .addOnFailureListener(e -> {
                    Log.e("AddItemFragment", "保存失敗", e);
                    Toast.makeText(getContext(), "保存に失敗しました", Toast.LENGTH_SHORT).show();
                    SubmitButton.setEnabled(true);
                });
    }
}