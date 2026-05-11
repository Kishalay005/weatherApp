import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class LocationDetectionService {
    public LocationInfo detectLocation() {
        LocationInfo result = new LocationInfo();
        try {
            URL url = new URL("http://ip-api.com/json");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setConnectTimeout(7000);
            conn.setReadTimeout(7000);
            conn.setRequestMethod("GET");
            if (conn.getResponseCode() != 200) return result;
            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder raw = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) raw.append(line);
            reader.close();
            String json = raw.toString();
            result.city = JsonUtils.getString(json, "city");
            result.country = JsonUtils.getString(json, "country");
            result.timezone = JsonUtils.getString(json, "timezone");
            result.lat = JsonUtils.getDouble(json, "lat");
            result.lon = JsonUtils.getDouble(json, "lon");
        } catch (IOException e) {
            // return blank on failure
        }
        return result;
    }
}
