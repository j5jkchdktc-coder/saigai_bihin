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

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.firestore.FirebaseFirestore;

public class FindPlaceFragment extends Fragment {
    public FindPlaceFragment() {}

    EditText inputPlace;
    Button currectPlace, addPlace;
    FirebaseFirestore db;

    interface OnCheckListener {
        void onResult(boolean exists);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_find_place, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        db = FirebaseFirestore.getInstance();

        inputPlace = view.findViewById(R.id.addPlaceName);
        currectPlace = view.findViewById(R.id.AddsubmitPlace);
        addPlace = view.findViewById(R.id.addPlace);

        currectPlace.setOnClickListener(v -> {
            String placeID = inputPlace.getText().toString().trim();
            if (placeID.isEmpty()) return;

            hideKeyboard(v);

            checkExistence(placeID, exists -> {
                if (exists) {
                    Log.d("FindPlaceFragment", "ID発見: " + placeID);
                    Bundle bundle = new Bundle();
                    bundle.putString("placeID", placeID);

                    NavHostFragment.findNavController(this)
                            .navigate(R.id.action_findPlaceFlagment_to_showitemlistfragment, bundle);
                } else {
                    inputPlace.setError("このIDは登録されていません");
                }
            });
        });

        inputPlace.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE ||
                    (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER)) {
                hideKeyboard(v);
                v.clearFocus();
                return true;
            }
            return false;
        });

        addPlace.setOnClickListener(v -> {
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_findPlace_to_addPlace);
        });
    }

    public void checkExistence(String shelterID, OnCheckListener listener) {
        db.collection("shelters")
                .document(shelterID)
                .get()
                .addOnCompleteListener(task -> {
                    boolean exists = task.isSuccessful() && task.getResult() != null && task.getResult().exists();
                    listener.onResult(exists);
                });
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager) requireContext().getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
        }
    }
}