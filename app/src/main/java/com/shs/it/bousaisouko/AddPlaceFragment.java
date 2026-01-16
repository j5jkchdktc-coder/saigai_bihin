package com.shs.it.bousaisouko;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.fragment.app.Fragment;

import com.google.firebase.database.FirebaseDatabase;

public class AddPlaceFragment extends Fragment {
    FirebaseDatabase db;
    public AddPlaceFragment() {}
    EditText addPlaceName;
    Button submitAddPlace;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.addplacefragment, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = FirebaseDatabase.getInstance("https://bousaisouko-default-rtdb.firebaseio.com/");

        addPlaceName = view.findViewById(R.id.addPlaceName);
        submitAddPlace = view.findViewById(R.id.submitPlace);

        if (submitAddPlace != null) {
            android.widget.Toast.makeText(getContext(), "ボタンを認識しました！", android.widget.Toast.LENGTH_SHORT).show();
        } else {
            android.widget.Toast.makeText(getContext(), "エラー：ボタンが見つかりません", android.widget.Toast.LENGTH_LONG).show();
        }

        submitAddPlace.setOnClickListener(v -> {
            String place = addPlaceName.getText().toString().trim();

            if (place.isEmpty()) {
                addPlaceName.setError("名前を入力してください");
                return;
            }

            db.getReference("shelters")
                    .orderByValue()
                    .equalTo(place)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (task.isSuccessful()) {
                            if (task.getResult().exists()) {
                                addPlaceName.setError("この場所は既に登録されています");
                            } else {
                                saveToFirebase(place);
                            }
                        } else {
                            Log.e("Firebase", "検索エラー", task.getException());
                        }
                    });
        });
    }

    private void saveToFirebase(String place) {
        Log.d("Firebase", "保存処理を開始します: " + place);
        db.getReference("shelters").push().setValue(place)
                .addOnSuccessListener(aVoid -> {
                    Log.d("Firebase", "保存成功。戻る処理を実行します。");
                    androidx.navigation.Navigation.findNavController(requireView()).popBackStack();
                })
                .addOnFailureListener(e -> {
                    Log.e("Firebase", "保存失敗: " + e.getMessage());
                });
    }
}
