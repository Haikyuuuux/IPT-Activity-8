package com.example.weatherapp;

import androidx.appcompat.app.AppCompatActivity;
import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.cardview.widget.CardView;
import android.content.Context;
import android.graphics.Color;
import android.util.Log;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.Response;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final String API_KEY = "c1af777907d74a8599363052261404";


    private static final String BASE_URL =
            "https://api.weatherapi.com/v1/current.json?key=%s&q=%s&aqi=no";

    private EditText etCityName;
    private Button btnSearch;
    private ProgressBar progressBar;
    private TextView tvError;

    // Main card views
    private CardView cardWeatherMain, cardStats, cardMinMax;
    private TextView tvCityName, tvCountry, tvDate, tvLocalTime;
    private TextView tvWeatherIcon, tvTemperature, tvFeelsLike, tvCondition;
    private TextView tvMaxTemp, tvMinTemp;

    // Stat views — humidity
    private TextView tvStatIconHumidity, tvStatValueHumidity, tvStatLabelHumidity;
    // Stat views — wind
    private TextView tvStatIconWind, tvStatValueWind, tvStatLabelWind;
    // Stat views — UV
    private TextView tvStatIconUV, tvStatValueUV, tvStatLabelUV;
    // Stat views — visibility
    private TextView tvStatIconVisibility, tvStatValueVisibility, tvStatLabelVisibility;
    // Stat views — pressure
    private TextView tvStatIconPressure, tvStatValuePressure, tvStatLabelPressure;
    // Stat views — precipitation
    private TextView tvStatIconPrecip, tvStatValuePrecip, tvStatLabelPrecip;

    private RequestQueue requestQueue;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        requestQueue = Volley.newRequestQueue(this);

        btnSearch.setOnClickListener(v -> {
            String city = etCityName.getText().toString().trim();
            if (!city.isEmpty()) {
                hideKeyboard();
                fetchWeather(city);
            } else {
                etCityName.setError("Please enter a city name");
            }
        });

        // Also allow pressing Enter/Search on keyboard
        etCityName.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                btnSearch.performClick();
                return true;
            }
            return false;
        });
    }

    private void initViews() {
        etCityName    = findViewById(R.id.etCityName);
        btnSearch     = findViewById(R.id.btnSearch);
        progressBar   = findViewById(R.id.progressBar);
        tvError       = findViewById(R.id.tvError);

        cardWeatherMain = findViewById(R.id.cardWeatherMain);
        cardStats       = findViewById(R.id.cardStats);
        cardMinMax      = findViewById(R.id.cardMinMax);

        tvCityName    = findViewById(R.id.tvCityName);
        tvCountry     = findViewById(R.id.tvCountry);
        tvDate        = findViewById(R.id.tvDate);
        tvLocalTime   = findViewById(R.id.tvLocalTime);
        tvWeatherIcon = findViewById(R.id.tvWeatherIcon);
        tvTemperature = findViewById(R.id.tvTemperature);
        tvFeelsLike   = findViewById(R.id.tvFeelsLike);
        tvCondition   = findViewById(R.id.tvCondition);
        tvMaxTemp     = findViewById(R.id.tvMaxTemp);
        tvMinTemp     = findViewById(R.id.tvMinTemp);

        // Stat item — humidity (include id: statHumidity)
        View statHumidity   = findViewById(R.id.statHumidity);
        tvStatIconHumidity  = statHumidity.findViewById(R.id.tvStatIcon);
        tvStatValueHumidity = statHumidity.findViewById(R.id.tvStatValue);
        tvStatLabelHumidity = statHumidity.findViewById(R.id.tvStatLabel);

        // Stat item — wind
        View statWind   = findViewById(R.id.statWind);
        tvStatIconWind  = statWind.findViewById(R.id.tvStatIcon);
        tvStatValueWind = statWind.findViewById(R.id.tvStatValue);
        tvStatLabelWind = statWind.findViewById(R.id.tvStatLabel);

        // Stat item — UV
        View statUV   = findViewById(R.id.statUV);
        tvStatIconUV  = statUV.findViewById(R.id.tvStatIcon);
        tvStatValueUV = statUV.findViewById(R.id.tvStatValue);
        tvStatLabelUV = statUV.findViewById(R.id.tvStatLabel);

        // Stat item — visibility
        View statVisibility   = findViewById(R.id.statVisibility);
        tvStatIconVisibility  = statVisibility.findViewById(R.id.tvStatIcon);
        tvStatValueVisibility = statVisibility.findViewById(R.id.tvStatValue);
        tvStatLabelVisibility = statVisibility.findViewById(R.id.tvStatLabel);

        // Stat item — pressure
        View statPressure   = findViewById(R.id.statPressure);
        tvStatIconPressure  = statPressure.findViewById(R.id.tvStatIcon);
        tvStatValuePressure = statPressure.findViewById(R.id.tvStatValue);
        tvStatLabelPressure = statPressure.findViewById(R.id.tvStatLabel);

        // Stat item — precipitation
        View statPrecip   = findViewById(R.id.statPrecip);
        tvStatIconPrecip  = statPrecip.findViewById(R.id.tvStatIcon);
        tvStatValuePrecip = statPrecip.findViewById(R.id.tvStatValue);
        tvStatLabelPrecip = statPrecip.findViewById(R.id.tvStatLabel);
    }

    private void fetchWeather(String city) {
        showLoading(true);
        hideError();
        hideWeatherCards();

        String url = String.format(BASE_URL, API_KEY, city.replace(" ", "%20"));

        JsonObjectRequest request = new JsonObjectRequest(
                Request.Method.GET, url, null,
                response -> {
                    showLoading(false);
                    parseAndDisplay(response);
                },
                error -> {
                    showLoading(false);
                    if (error.networkResponse != null && error.networkResponse.statusCode == 400) {
                        showError("City not found. Please check the name and try again.");
                    } else if (error.networkResponse != null && error.networkResponse.statusCode == 403) {
                        showError("Invalid API key. Please update your key in MainActivity.java");
                    } else {
                        showError("Network error. Please check your internet connection.");
                    }
                    Log.e("WeatherApp", "Volley error: " + error.toString());
                }
        );

        requestQueue.add(request);
    }

    private void parseAndDisplay(JSONObject response) {
        try {
            // ── Location ──────────────────────────────────────────────
            JSONObject location = response.getJSONObject("location");
            String cityName  = location.getString("name");
            String country   = location.getString("country");
            String localtime = location.getString("localtime"); // "2024-01-15 14:30"

            // ── Current ───────────────────────────────────────────────
            JSONObject current   = response.getJSONObject("current");
            double tempC         = current.getDouble("temp_c");
            double feelsLikeC    = current.getDouble("feelslike_c");
            double maxTempC      = current.getDouble("temp_c");  // WeatherAPI free tier
            double minTempC      = current.getDouble("temp_c");  // uses forecast for min/max
            int    humidity      = current.getInt("humidity");
            double windKph       = current.getDouble("wind_kph");
            String windDir       = current.getString("wind_dir");
            double uvIndex       = current.getDouble("uv");
            double visibilityKm  = current.getDouble("vis_km");
            double pressureMb    = current.getDouble("pressure_mb");
            double precipMm      = current.getDouble("precip_mm");
            int    isDay         = current.getInt("is_day");

            JSONObject conditionObj = current.getJSONObject("condition");
            String conditionText    = conditionObj.getString("text");
            int    conditionCode    = conditionObj.getInt("code");

            // ── Format date/time ──────────────────────────────────────
            String formattedDate = formatDate(localtime);
            String formattedTime = formatTime(localtime);

            // ── Determine emoji & label ───────────────────────────────
            String weatherEmoji = getWeatherEmoji(conditionCode, isDay);
            String weatherLabel = getWeatherLabel(conditionCode, conditionText);

            // ── Update UI ─────────────────────────────────────────────
            tvCityName.setText(cityName);
            tvCountry.setText("📍 " + country);
            tvDate.setText(formattedDate);
            tvLocalTime.setText("🕐 " + formattedTime + " local");
            tvWeatherIcon.setText(weatherEmoji);
            tvTemperature.setText(String.format(Locale.getDefault(), "%.0f°C", tempC));
            tvFeelsLike.setText(String.format(Locale.getDefault(),
                    "Feels like %.0f°C", feelsLikeC));
            tvCondition.setText("  " + weatherLabel + "  ");

            // Today high = current (free plan doesn't expose daily forecast here)
            tvMaxTemp.setText(String.format(Locale.getDefault(), "%.0f°C", tempC));
            tvMinTemp.setText(String.format(Locale.getDefault(), "%.0f°C", feelsLikeC));

            // ── Stats ─────────────────────────────────────────────────
            tvStatIconHumidity.setText("💧");
            tvStatValueHumidity.setText(humidity + "%");
            tvStatLabelHumidity.setText("HUMIDITY");

            tvStatIconWind.setText("💨");
            tvStatValueWind.setText(String.format(Locale.getDefault(),
                    "%.1f kph", windKph));
            tvStatLabelWind.setText("WIND " + windDir);

            tvStatIconUV.setText("☀️");
            tvStatValueUV.setText(String.format(Locale.getDefault(), "%.0f", uvIndex));
            tvStatLabelUV.setText("UV INDEX — " + getUVLabel(uvIndex));

            tvStatIconVisibility.setText("👁️");
            tvStatValueVisibility.setText(String.format(Locale.getDefault(),
                    "%.0f km", visibilityKm));
            tvStatLabelVisibility.setText("VISIBILITY");

            tvStatIconPressure.setText("🔵");
            tvStatValuePressure.setText(String.format(Locale.getDefault(),
                    "%.0f mb", pressureMb));
            tvStatLabelPressure.setText("PRESSURE");

            tvStatIconPrecip.setText("🌧️");
            tvStatValuePrecip.setText(String.format(Locale.getDefault(),
                    "%.1f mm", precipMm));
            tvStatLabelPrecip.setText("PRECIPITATION");

            // ── Show cards ────────────────────────────────────────────
            showWeatherCards();

        } catch (JSONException e) {
            showError("Error reading weather data. Please try again.");
            Log.e("WeatherApp", "JSON parse error: " + e.getMessage());
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private String getWeatherEmoji(int code, int isDay) {
        // Sunny / Clear
        if (code == 1000) return isDay == 1 ? "☀️" : "🌙";
        // Partly cloudy
        if (code == 1003) return isDay == 1 ? "⛅" : "🌤";
        // Cloudy / Overcast
        if (code == 1006 || code == 1009) return "☁️";
        // Mist / Fog
        if (code >= 1030 && code <= 1135) return "🌫️";
        // Drizzle / Patchy rain
        if (code >= 1150 && code <= 1171) return "🌦️";
        // Rain
        if (code >= 1180 && code <= 1201) return "🌧️";
        // Sleet
        if (code >= 1204 && code <= 1237) return "🌨️";
        // Snow
        if (code >= 1240 && code <= 1282) {
            if (code >= 1273) return "⛈️"; // Thundery
            return "❄️";
        }
        // Thunderstorm
        if (code >= 1087) return "⛈️";
        return "🌤️";
    }

    private String getWeatherLabel(int code, String fallback) {
        if (code == 1000) return "CLEAR / SUNNY";
        if (code == 1003) return "PARTLY CLOUDY";
        if (code == 1006 || code == 1009) return "CLOUDY / OVERCAST";
        if (code >= 1030 && code <= 1135) return "FOGGY / MISTY";
        if (code >= 1150 && code <= 1171) return "LIGHT DRIZZLE";
        if (code >= 1180 && code <= 1201) return "RAINY";
        if (code >= 1204 && code <= 1237) return "SLEET";
        if (code >= 1240 && code <= 1264) return "SNOWY";
        if (code >= 1273 && code <= 1282) return "THUNDERSTORM";
        if (code == 1087)                 return "STORMY";
        // Derive a readable label from API text as fallback
        return fallback.toUpperCase(Locale.ROOT);
    }

    private String getUVLabel(double uv) {
        if (uv <= 2) return "Low";
        if (uv <= 5) return "Moderate";
        if (uv <= 7) return "High";
        if (uv <= 10) return "Very High";
        return "Extreme";
    }

    private String formatDate(String localtime) {
        // Input: "2024-01-15 14:30"
        try {
            SimpleDateFormat input  = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("EEE, MMM d yyyy", Locale.getDefault());
            Date date = input.parse(localtime);
            return date != null ? output.format(date) : localtime.split(" ")[0];
        } catch (ParseException e) {
            return localtime.split(" ")[0];
        }
    }

    private String formatTime(String localtime) {
        // Input: "2024-01-15 14:30"  →  "2:30 PM"
        try {
            SimpleDateFormat input  = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
            SimpleDateFormat output = new SimpleDateFormat("h:mm a", Locale.getDefault());
            Date date = input.parse(localtime);
            return date != null ? output.format(date) : localtime.split(" ")[1];
        } catch (ParseException e) {
            return localtime.contains(" ") ? localtime.split(" ")[1] : localtime;
        }
    }

    // ── UI State helpers ──────────────────────────────────────────────────────

    private void showLoading(boolean show) {
        progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        btnSearch.setEnabled(!show);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
    }

    private void showWeatherCards() {
        cardWeatherMain.setVisibility(View.VISIBLE);
        cardStats.setVisibility(View.VISIBLE);
        cardMinMax.setVisibility(View.VISIBLE);
    }

    private void hideWeatherCards() {
        cardWeatherMain.setVisibility(View.GONE);
        cardStats.setVisibility(View.GONE);
        cardMinMax.setVisibility(View.GONE);
    }

    private void hideKeyboard() {
        InputMethodManager imm =
                (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null && getCurrentFocus() != null) {
            imm.hideSoftInputFromWindow(getCurrentFocus().getWindowToken(), 0);
        }
    }
}
