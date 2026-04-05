package com.example.myapiapplication;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class WeatherFragment extends Fragment {

    private static final String ARG_CITY = "city";
    private String city;

    TextView textResult;

    public static WeatherFragment newInstance(String city) {
        WeatherFragment fragment = new WeatherFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CITY, city);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_weather, container, false);
        textResult = view.findViewById(R.id.textResult);

        if (getArguments() != null) {
            city = getArguments().getString(ARG_CITY);
            getWeather(city);
        }

        return view;
    }

    private void getWeather(String cityName) {
        new Thread(() -> {
            try {
                // Замінюємо пробіли для URL
                String geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name="
                        + cityName.replace(" ", "%20");

                URL url = new URL(geoUrl);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(conn.getInputStream())
                );

                StringBuilder geoResult = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    geoResult.append(line);
                }
                reader.close();

                JSONObject geoJson = new JSONObject(geoResult.toString());

                if (!geoJson.has("results") || geoJson.getJSONArray("results").length() == 0) {
                    getActivity().runOnUiThread(() ->
                            textResult.setText("Місто не знайдено")
                    );
                    return;
                }

                JSONObject location = geoJson.getJSONArray("results").getJSONObject(0);
                double lat = location.getDouble("latitude");
                double lon = location.getDouble("longitude");

                // Weather API
                String weatherUrl = "https://api.open-meteo.com/v1/forecast?latitude="
                        + lat + "&longitude=" + lon + "&current_weather=true";

                URL url2 = new URL(weatherUrl);
                HttpURLConnection conn2 = (HttpURLConnection) url2.openConnection();

                BufferedReader reader2 = new BufferedReader(
                        new InputStreamReader(conn2.getInputStream())
                );

                StringBuilder weatherResult = new StringBuilder();
                while ((line = reader2.readLine()) != null) {
                    weatherResult.append(line);
                }
                reader2.close();

                getActivity().runOnUiThread(() ->
                        parseJSON(weatherResult.toString(), cityName)
                );

            } catch (Exception e) {
                e.printStackTrace();
                getActivity().runOnUiThread(() ->
                        textResult.setText("Помилка: " + e.getMessage())
                );
            }
        }).start();
    }

    private void parseJSON(String data, String cityName) {
        try {
            JSONObject json = new JSONObject(data);
            JSONObject current = json.getJSONObject("current_weather");

            double temp = current.getDouble("temperature");
            double wind = current.getDouble("windspeed");

            String result = cityName + "\n\n" +
                    "Температура: " + temp + " °C\n" +
                    "Вітер: " + wind + " km/h";

            textResult.setText(result);

        } catch (Exception e) {
            e.printStackTrace();
            textResult.setText("JSON помилка");
        }
    }
}