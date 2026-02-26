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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddItemFragment extends Fragment {
    public AddItemFragment() {}

    private FirebaseFirestore db;
    private String resevedPlaceID = null;
    private EditText ItemNameInput, ItemCountInput;
    private Button SubmitButton, BackButton, IncreaseButton, DecreaseButton, RecommendedButton;
    private Spinner CategorySpinner;

    private static final Map<String, String[]> RECOMMENDED_ITEMS = new HashMap<>();
    static {
        RECOMMENDED_ITEMS.put("共通", new String[]{"水", "非常食", "懐中電灯", "電池", "携帯トイレ", "ラジオ", "救急セット", "ホイッスル"});
        RECOMMENDED_ITEMS.put("女性", new String[]{"生理用品", "ヘアゴム", "クレンジングシート", "サニタリーショーツ"});
        RECOMMENDED_ITEMS.put("男性", new String[]{"カミソリ", "Tシャツ"});
        RECOMMENDED_ITEMS.put("赤ちゃん", new String[]{"おむつ", "おしりふき", "粉ミルク", "哺乳瓶", "おくるみ"});
        RECOMMENDED_ITEMS.put("高齢者", new String[]{"持病薬", "入れ歯洗浄剤", "補聴器用電池", "大人用おむつ", "介護食"});
        RECOMMENDED_ITEMS.put("ペット", new String[]{"ペットフード", "ペットシーツ", "リード", "ケージ", "薬"});
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_item, container, false);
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
        RecommendedButton = view.findViewById(R.id.RecommendedButton);
        CategorySpinner = view.findViewById(R.id.CategorySpinner);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(requireContext(),
                R.array.categories, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        CategorySpinner.setAdapter(adapter);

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

        RecommendedButton.setOnClickListener(v -> showRecommendedItemsDialog());

        SubmitButton.setOnClickListener(v -> {
            String itemName = ItemNameInput.getText().toString().trim();
            int finalCount = getSafeCount();
            String category = CategorySpinner.getSelectedItem().toString();

            if (itemName.isEmpty()) {
                ItemNameInput.setError("アイテム名を入力してください");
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
                                        ItemNameInput.setError("このアイテムは既に存在します");
                                        SubmitButton.setEnabled(true);
                                        return;
                                    }
                                }
                            }
                            saveItemToFirestore(itemName, finalCount, category);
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

    private void showRecommendedItemsDialog() {
        String category = CategorySpinner.getSelectedItem().toString();
        String[] items = RECOMMENDED_ITEMS.get(category);
        if (items == null) {
            Toast.makeText(getContext(), "このカテゴリーにはおすすめがありません", Toast.LENGTH_SHORT).show();
            return;
        }

        boolean[] checkedItems = new boolean[items.length];
        List<String> selectedItems = new ArrayList<>();

        new AlertDialog.Builder(requireContext())
                .setTitle(category + "のおすすめアイテム")
                .setMultiChoiceItems(items, checkedItems, (dialog, which, isChecked) -> {
                    if (isChecked) {
                        selectedItems.add(items[which]);
                    } else {
                        selectedItems.remove(items[which]);
                    }
                })
                .setPositiveButton("追加", (dialog, which) -> {
                    if (!selectedItems.isEmpty()) {
                        saveMultipleItemsToFirestore(selectedItems, category);
                    }
                })
                .setNegativeButton("キャンセル", null)
                .show();
    }

    private void saveMultipleItemsToFirestore(List<String> itemNames, String category) {
        Object[] newItems = new Object[itemNames.size()];
        for (int i = 0; i < itemNames.size(); i++) {
            newItems[i] = new Item(itemNames.get(i), 1, category);
        }

        db.collection("shelters")
                .document(resevedPlaceID)
                .update("items", FieldValue.arrayUnion(newItems))
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), itemNames.size() + "個のアイテムを追加しました", Toast.LENGTH_SHORT).show();
                    NavHostFragment.findNavController(this).popBackStack();
                })
                .addOnFailureListener(e -> {
                    Log.e("AddItemFragment", "一括保存失敗", e);
                    Toast.makeText(getContext(), "保存に失敗しました", Toast.LENGTH_SHORT).show();
                });
    }

    private void saveItemToFirestore(String name, int count, String category) {
        Item newItem = new Item(name, count, category);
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