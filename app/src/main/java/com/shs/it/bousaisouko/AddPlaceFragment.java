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

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import android.widget.Toast;

import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class AddPlaceFragment extends Fragment {
    FirebaseFirestore db;
    public AddPlaceFragment() {}
    EditText addPlaceName, inputPassword;
    Button submitAddPlace, backButton;
    String shelterID;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_add_place, container, false);
    }


        @Override
        public void onViewCreated(View view, Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            db = FirebaseFirestore.getInstance();
            addPlaceName = view.findViewById(R.id.addPlaceName);
            submitAddPlace = view.findViewById(R.id.AddsubmitPlace);
            shelterID = "";
            backButton = view.findViewById(R.id.backButton);
            inputPassword = view.findViewById(R.id.inputPassword);

            backButton.setOnClickListener(v -> {
                NavHostFragment.findNavController(this).popBackStack();
            });

            submitAddPlace.setOnClickListener(v -> {
                String place = addPlaceName.getText().toString().trim();
                String password = inputPassword.getText().toString();

                if (place.isEmpty()) {
                    addPlaceName.setError("場所名を入力してください");
                    return;
                }

                if (password.length() != 4) {
                    inputPassword.setError("パスワードは4桁の数字で入力してください");
                    return;
                }

                shelterID = place;

                db.collection("shelters")
                        .document(shelterID)
                        .get()
                        .addOnCompleteListener(task -> {
                            if (task.isSuccessful() && task.getResult().exists()) {
                                addPlaceName.setError("このIDは既に登録されています");
                            } else {
                                Toast.makeText(getContext(), "セーブ中", Toast.LENGTH_SHORT).show();
                                saveToFirestore(place, password);
                            }
                        });
            });

            addPlaceName.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE ||
                        (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {

                    InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    }

                    v.clearFocus();

                    return true;
                }
                return false;
            });
            inputPassword.setOnEditorActionListener((v, actionId, event) -> {
                if (actionId == EditorInfo.IME_ACTION_DONE ||
                        (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {

                    InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
                    if (imm != null) {
                        imm.hideSoftInputFromWindow(v.getWindowToken(), 0);
                    }

                    v.clearFocus();

                    return true;
                }
                return false;
            });

        }

    private void saveToFirestore(String place, String pass) {
        Map<String, Object> data = new HashMap<>();
        data.put("name", place);

        Map<String, Object> emptyData = new HashMap<>();

        db.collection("shelters").document(shelterID)
                .set(emptyData)
                .addOnSuccessListener(aVoid -> {
                    Log.d("Firestore", "空のドキュメントを作成しました");
                });

        Map<String, Object> passwordData = new HashMap<>();
        passwordData.put("password", pass);

        db.collection("shelters")
                .document(shelterID)
                .update(passwordData)
                .addOnSuccessListener(aVoid -> {
                    Log.d("Firestore", "パスワードが正常に保存されました");
                })
                .addOnFailureListener(e -> {
                    Log.w("Firestore", "パスワードの保存に失敗しました", e);
                });
        Toast.makeText(getContext(), "セーブ完了", Toast.LENGTH_SHORT).show();
        NavHostFragment.findNavController(this).popBackStack();
    }
}