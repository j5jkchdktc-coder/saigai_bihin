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

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.firestore.FirebaseFirestore;

public class PasswordFragment extends Fragment {
    public PasswordFragment() {}

    FirebaseFirestore db;

    String resevedPlaceID;
    EditText inputPassword;
    Button submitPassword, backButton;
    String factpass;

    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_password, container, false);
    }
    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();
        inputPassword = view.findViewById(R.id.inputPassword);
        submitPassword = view.findViewById(R.id.submitButton);
        backButton = view.findViewById(R.id.backButton);

        if (getArguments() != null) {
            resevedPlaceID = getArguments().getString("placeID");
        }

        backButton.setOnClickListener(v -> {
            NavHostFragment.findNavController(this).popBackStack();
        });

        submitPassword.setOnClickListener(v -> {
            String password = inputPassword.getText().toString();
            if(password.isEmpty()){
                inputPassword.setError("パスワードを入力してください");
                return;
            }

            db.collection("shelters").document(resevedPlaceID).get().addOnSuccessListener(documentSnapshot -> {
                if(documentSnapshot.exists()){
                    factpass = documentSnapshot.getString("password");

                    if(password.equals(factpass)){
                        Bundle bundle = new Bundle();
                        bundle.putString("placeID", resevedPlaceID);
                        NavHostFragment.findNavController(PasswordFragment.this)
                                .navigate(R.id.action_passwordFragment_to_itemlistflagment, bundle);
                    } else {
                        inputPassword.setError("パスワードが間違っています");
                    }
                } else {
                    // ドキュメントが存在しない場合の処理
                    Log.d("Firestore", "指定されたシェルターが見つかりません");
                }
            });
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
}
