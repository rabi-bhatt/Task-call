package com.Rabi.taskcall.location;

import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Uses OpenStreetMap's free Nominatim geocoding service — no API key or
 * billing account required (unlike Google Places/Maps). Usage policy:
 * https://operations.osmfoundation.org/policies/nominatim/ — max 1 req/sec,
 * custom User-Agent required, which is set below.
 */
public class GeocodingHelper {

    public interface GeocodeCallback {
        void onResult(String placeName, double latitude, double longitude);
        void onError(String message);
    }

    private static final String USER_AGENT = "TaskCallApp/1.0 (Android; personal use)";
    private static final Handler MAIN_HANDLER = new Handler(Looper.getMainLooper());

    /** Text address/place name -> coordinates */
    public static void searchPlace(String query, GeocodeCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String encoded = URLEncoder.encode(query, "UTF-8");
                String urlStr = "https://nominatim.openstreetmap.org/search?q="
                        + encoded + "&format=json&limit=1";

                String response = httpGet(urlStr);
                JSONArray results = new JSONArray(response);

                if (results.length() == 0) {
                    postError(callback, "No location found for \"" + query + "\"");
                    return;
                }

                JSONObject first = results.getJSONObject(0);
                double lat = first.getDouble("lat");
                double lon = first.getDouble("lon");
                String displayName = first.optString("display_name", query);

                postResult(callback, displayName, lat, lon);
            } catch (Exception e) {
                postError(callback, "Couldn't search that place. Check your connection.");
            }
        });
    }

    /** Coordinates -> human-readable place name (used by "Use current location") */
    public static void reverseGeocode(double latitude, double longitude, GeocodeCallback callback) {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                String urlStr = "https://nominatim.openstreetmap.org/reverse?lat="
                        + latitude + "&lon=" + longitude + "&format=json";

                String response = httpGet(urlStr);
                JSONObject obj = new JSONObject(response);
                String displayName = obj.optString("display_name", "Current location");

                postResult(callback, displayName, latitude, longitude);
            } catch (Exception e) {
                postResult(callback, "Current location", latitude, longitude);
            }
        });
    }

    private static String httpGet(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("User-Agent", USER_AGENT);
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);

        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) sb.append(line);
        } finally {
            conn.disconnect();
        }
        return sb.toString();
    }

    private static void postResult(GeocodeCallback callback, String placeName, double lat, double lon) {
        MAIN_HANDLER.post(() -> callback.onResult(placeName, lat, lon));
    }

    private static void postError(GeocodeCallback callback, String message) {
        MAIN_HANDLER.post(() -> callback.onError(message));
    }
}