package com.shs.it.bousaisouko;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;


public class FindPlaceFragment extends Fragment {
    public FindPlaceFragment() {}

    EditText inputPlace;
    Button currectPlace, addPlace;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.findplaceflagment, container, false);
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        inputPlace = view.findViewById(R.id.addPlaceName);
        currectPlace = view.findViewById(R.id.submitPlace);
        addPlace = view.findViewById(R.id.addPlace);

        currectPlace.setOnClickListener(v -> {;
            String place = inputPlace.getText().toString();
            Log.d("FindPlaceFlagment", "Input place: " + place);
        });

        addPlace.setOnClickListener(v -> {
            NavHostFragment.findNavController(this)
                    .navigate(R.id.action_findPlace_to_addPlace);
        });
    }
}
