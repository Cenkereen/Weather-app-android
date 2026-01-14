package com.example.lab8;

import android.Manifest;
import android.app.AlertDialog;
import android.content.pm.PackageManager;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    TextView weather;
    TextView windSpeed;
    TextView temperature;
    TextView humidity;
    ImageView mainIcon;

    ImageView icon1;
    TextView day1;
    TextView deg1;

    ImageView icon2;
    TextView day2;
    TextView deg2;

    ImageView icon3;
    TextView day3;
    TextView deg3;

    ImageView icon4;
    TextView day4;
    TextView deg4;

    Button btn;
    String currentCity = "Istanbul";

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    private FusedLocationProviderClient fusedLocationClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        weather = findViewById(R.id.weather);
        windSpeed = findViewById(R.id.windSpeed);
        temperature = findViewById(R.id.feelsLike);
        humidity = findViewById(R.id.humidity);
        mainIcon = findViewById(R.id.weatherIcon);

        icon1 = findViewById(R.id.icon1);
        day1 = findViewById(R.id.day1);
        deg1 = findViewById(R.id.deg1);

        icon2 = findViewById(R.id.icon2);
        day2 = findViewById(R.id.day2);
        deg2 = findViewById(R.id.deg2);

        icon3 = findViewById(R.id.icon3);
        day3 = findViewById(R.id.day3);
        deg3 = findViewById(R.id.deg3);

        icon4 = findViewById(R.id.icon4);
        day4 = findViewById(R.id.day4);
        deg4 = findViewById(R.id.deg4);

        btn = findViewById(R.id.city);

        btn.setOnClickListener(v -> showCityInputDialog());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        getUserLocation();
    }

    private void getUserLocation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(this, location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();
                        new HTTPAsyncTask().execute("https://api.openweathermap.org/data/2.5/forecast?lat=" + latitude + "&lon=" + longitude + "&appid=6998c2b03731ce4801390a90a4754141");
                    }
                });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getUserLocation();
            }
        }
    }

    private void showCityInputDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Enter City Name");

        final EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        input.setText(currentCity);
        builder.setView(input);

        builder.setPositiveButton("OK", (dialog, which) -> {
            String cityName = input.getText().toString().trim();
            if (!cityName.isEmpty()) {
                currentCity = cityName;
                btn.setText(cityName);
                new HTTPAsyncTask().execute("https://api.openweathermap.org/data/2.5/forecast?q=" + cityName + "&appid=6998c2b03731ce4801390a90a4754141");
            }
        });
        builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

        builder.show();
    }

    private class HTTPAsyncTask extends AsyncTask<String, Void, String> {
        @Override
        protected String doInBackground(String... urls) {
            try {
                return HttpGet(urls[0]);
            } catch (IOException e) {
                return "Unable to retrieve";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            try{
                JsonParser(result);
            }catch (Exception e){
                e.printStackTrace();
            }
        }
    }

    private String HttpGet(String myUrl) throws IOException {
        InputStream inputStream = null;
        String result = "";
        URL url = new URL(myUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.connect();

        inputStream = conn.getInputStream();
        if (inputStream != null)
            result = ConvertInputStreamToString(inputStream);
        else
            result = "Did not exist";

        return result;
    }

    private static String ConvertInputStreamToString(InputStream inputStream) throws IOException {
        BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(inputStream));
        String line;
        String result = "";
        while ((line = bufferedReader.readLine()) != null)
            result += line;

        inputStream.close();
        return result;
    }

    private void JsonParser(String result) throws JSONException {
        JSONObject j = new JSONObject(result);
        JSONArray list = j.getJSONArray("list");

        JSONObject getItem = list.getJSONObject(0);

        String weatherDescription = getItem.getJSONArray("weather").getJSONObject(0).getString("description");
        double windSpeedStr = getItem.getJSONObject("wind").getDouble("speed");

        String temp = getItem.getJSONObject("main").getString("temp");
        String hum = getItem.getJSONObject("main").getString("humidity");

        if (j.has("city")) {
            JSONObject city = j.getJSONObject("city");
            String cityName = city.getString("name");
            currentCity = cityName;
            btn.setText(cityName);
        }

        setWeatherIcon(weatherDescription, mainIcon);

        weather.setText(weatherDescription);
        temperature.setText(String.format("%.1f°C", Double.parseDouble(temp) - 273.15));
        humidity.setText(hum + "%");
        windSpeed.setText(String.format("%.1f m/s", windSpeedStr));

        SimpleDateFormat sdf = new SimpleDateFormat("EEE", Locale.getDefault());

        int[] indices = {8, 16, 24, 32};
        ImageView[] icons = {icon1, icon2, icon3, icon4};
        TextView[] days = {day1, day2, day3, day4};
        TextView[] degrees = {deg1, deg2, deg3, deg4};

        for (int i = 0; i < 4; i++) {
            if (indices[i] < list.length()) {
                JSONObject forecastItem = list.getJSONObject(indices[i]);

                String forecastTemp = forecastItem.getJSONObject("main").getString("temp");
                String forecastDescription = forecastItem.getJSONArray("weather").getJSONObject(0).getString("description");
                long timestamp = forecastItem.getLong("dt");

                Date date = new Date(timestamp * 1000L);
                String dayName = sdf.format(date);
                days[i].setText(dayName);

                degrees[i].setText(String.format("%.0f°", Double.parseDouble(forecastTemp) - 273.15));
                setWeatherIcon(forecastDescription, icons[i]);
            }
        }
    }

    private void setWeatherIcon(String description, ImageView weatherIcon) {
        String desc = description.toLowerCase();
        int iconRes;

        if (desc.equals("clear sky")) {
            iconRes = R.drawable.pic_sunny;
        } else if (desc.equals("few clouds")) {
            iconRes = R.drawable.pic_sun_cloudy;
        } else if (desc.equals("scattered clouds") || desc.equals("broken clouds") || desc.equals("overcast clouds")) {
            iconRes = R.drawable.pic_cloudy;
        } else if (desc.equals("shower rain") || desc.equals("rain") || desc.equals("light rain") ||
                desc.equals("moderate rain") || desc.equals("drizzle") || desc.equals("light intensity drizzle")) {
            iconRes = R.drawable.pic_rainy;
        } else if (desc.equals("thunderstorm") || desc.equals("thunderstorm with light rain") ||
                desc.equals("thunderstorm with heavy rain")) {
            iconRes = R.drawable.pic_thunder;
        } else if (desc.equals("snow") || desc.equals("light snow") || desc.equals("heavy snow")) {
            iconRes = R.drawable.pic_snow;
        } else if (desc.equals("mist") || desc.equals("fog") || desc.equals("haze")) {
            iconRes = R.drawable.pic_misty;
        } else {
            iconRes = R.drawable.pic_sun_cloudy;
        }

        weatherIcon.setImageResource(iconRes);
    }
}