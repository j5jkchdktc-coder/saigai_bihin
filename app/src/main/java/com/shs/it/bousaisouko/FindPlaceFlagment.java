package com.shs.it.bousaisouko;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.fragment.app.Fragment;



public class FindPlaceFlagment extends Fragment {
    public FindPlaceFlagment() {}

    EditText inputPlace;
    Button currectPlace;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.findplaceflagment, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        inputPlace = view.findViewById(R.id.inputPlace);
        currectPlace = view.findViewById(R.id.correctPlace);

        currectPlace.setOnClickListener(v -> {;
            String place = inputPlace.getText().toString();
            Log.d("FindPlaceFlagment", "Input place: " + place);
        });
    }
}
