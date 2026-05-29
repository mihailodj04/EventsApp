package mihailo.djurdjevic.eventsApp;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;

public class ApiClient {

    // Za Android emulator se lokalni računar vidi kao 10.0.2.2
    private static final String BASE_URL = "http://10.0.2.2:3000";

    private static final int CONNECT_TIMEOUT = 15000;
    private static final int READ_TIMEOUT = 15000;

    public static JSONObject getJsonObject(String endpoint) throws Exception {
        String response = sendRequest("GET", endpoint, null);

        if (response == null || response.isEmpty()) {
            return null;
        }

        return new JSONObject(response);
    }

    public static JSONArray getJsonArray(String endpoint) throws Exception {
        String response = sendRequest("GET", endpoint, null);

        if (response == null || response.isEmpty()) {
            return new JSONArray();
        }

        return new JSONArray(response);
    }

    public static JSONObject postJson(String endpoint, JSONObject body) throws Exception {
        String response = sendRequest("POST", endpoint, body);

        if (response == null || response.isEmpty()) {
            return null;
        }

        return new JSONObject(response);
    }

    public static JSONObject putJson(String endpoint, JSONObject body) throws Exception {
        String response = sendRequest("PUT", endpoint, body);

        if (response == null || response.isEmpty()) {
            return null;
        }

        return new JSONObject(response);
    }

    private static String sendRequest(String method, String endpoint, JSONObject body) throws Exception {
        HttpURLConnection connection = null;
        BufferedReader reader = null;

        try {
            URL url = new URL(BASE_URL + endpoint);

            connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod(method);
            connection.setConnectTimeout(CONNECT_TIMEOUT);
            connection.setReadTimeout(READ_TIMEOUT);
            connection.setRequestProperty("Accept", "application/json");
            connection.setRequestProperty("Content-Type", "application/json; charset=UTF-8");

            if (body != null) {
                connection.setDoOutput(true);

                OutputStream outputStream = connection.getOutputStream();
                BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(outputStream, "UTF-8"));

                writer.write(body.toString());
                writer.flush();
                writer.close();
                outputStream.close();
            }

            int responseCode = connection.getResponseCode();

            InputStream inputStream;

            if (responseCode >= 200 && responseCode < 300) {
                inputStream = connection.getInputStream();
            } else {
                inputStream = connection.getErrorStream();
            }

            if (inputStream == null) {
                throw new IOException("Server response is empty. Code: " + responseCode);
            }

            reader = new BufferedReader(new InputStreamReader(inputStream));
            StringBuilder responseBuilder = new StringBuilder();

            String line;

            while ((line = reader.readLine()) != null) {
                responseBuilder.append(line);
            }

            String response = responseBuilder.toString();

            if (responseCode >= 200 && responseCode < 300) {
                return response;
            } else {
                throw new IOException(response);
            }

        } finally {
            if (reader != null) {
                reader.close();
            }

            if (connection != null) {
                connection.disconnect();
            }
        }
    }
}