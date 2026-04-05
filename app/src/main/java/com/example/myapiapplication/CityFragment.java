package com.example.myapiapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class CityFragment extends Fragment {

    EditText editCity;
    Button buttonGetWeather;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_city, container, false);

        editCity = view.findViewById(R.id.editCity);
        buttonGetWeather = view.findViewById(R.id.buttonGetWeather);

        buttonGetWeather.setOnClickListener(v -> {
            String city = editCity.getText().toString().trim();
            if (!city.isEmpty()) {
                WeatherFragment fragment = WeatherFragment.newInstance(city);
                ((MainActivity) getActivity()).openFragment(fragment);
            }
        });

        return view;
    }
}