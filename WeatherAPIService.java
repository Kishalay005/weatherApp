import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

public class WeatherAPIService {
    private static final String API_KEY = "ccde4bad021b22669e374fec4ce35899";
    private static final String WEATHER_URL = "https://api.openweathermap.org/data/2.5/weather";
    private static final String ONECALL_URL = "https://api.openweathermap.org/data/2.5/onecall";

    public WeatherData fetchWeatherByCoordinates(double lat, double lon) {
        WeatherData data = new WeatherData();
        if (API_KEY.startsWith("YOUR_")) return data;
        try {
            String current = fetchUrl(WEATHER_URL + "?lat=" + lat + "&lon=" + lon + "&units=metric&appid=" + API_KEY);
            String forecast = fetchUrl(ONECALL_URL + "?lat=" + lat + "&lon=" + lon + "&exclude=minutely,alerts&units=metric&appid=" + API_KEY);
            lastCurrentJson = current;
            lastForecastJson = forecast;
            parseCurrentWeather(current, data);
            ForecastSummary summary = ForecastManager.parseForecast(forecast, data.timezone);
            data.lat = lat;
            data.lon = lon;
            resultForecast = summary;
            return data;
        } catch (IOException e) {
            return data;
        }
    }

    public WeatherData fetchWeatherByCity(String query) {
        WeatherData data = new WeatherData();
        if (API_KEY.startsWith("YOUR_")) return data;
        try {
            String url = WEATHER_URL + "?q=" + encode(query) + "&units=metric&appid=" + API_KEY;
            String current = fetchUrl(url);
            parseCurrentWeather(current, data);
            String forecast = fetchUrl(ONECALL_URL + "?lat=" + data.lat + "&lon=" + data.lon + "&exclude=minutely,alerts&units=metric&appid=" + API_KEY);
            lastCurrentJson = current;
            lastForecastJson = forecast;
            ForecastSummary summary = ForecastManager.parseForecast(forecast, data.timezone);
            resultForecast = summary;
            return data;
        } catch (IOException e) {
            return data;
        }
    }

    public WeatherData fetchWeatherByZip(String zip, String countryCode) {
        WeatherData data = new WeatherData();
        if (API_KEY.startsWith("YOUR_")) return data;
        try {
            String query = zip + "," + (countryCode.isBlank() ? "" : countryCode);
            String url = WEATHER_URL + "?zip=" + encode(query) + "&units=metric&appid=" + API_KEY;
            String current = fetchUrl(url);
            parseCurrentWeather(current, data);
            String forecast = fetchUrl(ONECALL_URL + "?lat=" + data.lat + "&lon=" + data.lon + "&exclude=minutely,alerts&units=metric&appid=" + API_KEY);
            lastCurrentJson = current;
            lastForecastJson = forecast;
            ForecastSummary summary = ForecastManager.parseForecast(forecast, data.timezone);
            resultForecast = summary;
            return data;
        } catch (IOException e) {
            return data;
        }
    }

    public String lastCurrentJson = "";
    public String lastForecastJson = "";
    public ForecastSummary resultForecast;

    public WeatherData parseCurrentWeather(String json) {
        WeatherData data = new WeatherData();
        parseCurrentWeather(json, data);
        return data;
    }

    private void parseCurrentWeather(String json, WeatherData data) {
        data.city = JsonUtils.getString(json, "name");
        data.country = JsonUtils.getString(JsonUtils.getObject(json, "sys"), "country");
        data.timezone = JsonUtils.getString(json, "timezone");
        data.temperature = JsonUtils.getDouble(JsonUtils.getObject(json, "main"), "temp");
        data.feelsLike = JsonUtils.getDouble(JsonUtils.getObject(json, "main"), "feels_like");
        data.humidity = JsonUtils.getInt(JsonUtils.getObject(json, "main"), "humidity");
        data.pressure = JsonUtils.getInt(JsonUtils.getObject(json, "main"), "pressure");
        data.visibility = JsonUtils.getInt(json, "visibility");
        data.windSpeed = JsonUtils.getDouble(JsonUtils.getObject(json, "wind"), "speed");
        data.sunrise = parseDate(JsonUtils.getInt(JsonUtils.getObject(json, "sys"), "sunrise"), data.timezone);
        data.sunset = parseDate(JsonUtils.getInt(JsonUtils.getObject(json, "sys"), "sunset"), data.timezone);
        if (!JsonUtils.getArrayObjects(json, "weather", 1).isEmpty()) {
            String weatherItem = JsonUtils.getArrayObjects(json, "weather", 1).get(0);
            data.condition = JsonUtils.getString(weatherItem, "main");
            data.description = JsonUtils.getString(weatherItem, "description");
            data.iconCode = JsonUtils.getString(weatherItem, "icon");
        }
        data.lat = JsonUtils.getDouble(JsonUtils.getObject(json, "coord"), "lat");
        data.lon = JsonUtils.getDouble(JsonUtils.getObject(json, "coord"), "lon");
    }

    private String fetchUrl(String requestUrl) throws IOException {
        URL url = new URL(requestUrl);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(8000);
        conn.setReadTimeout(8000);
        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder raw = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) raw.append(line);
        reader.close();
        return raw.toString();
    }

    private String parseDate(int epochSeconds, String timezone) {
        if (epochSeconds == 0) return "";
        SimpleDateFormat format = new SimpleDateFormat("hh:mm a");
        if (!timezone.isBlank()) {
            try {
                format.setTimeZone(TimeZone.getTimeZone(timezone));
            } catch (Exception ignored) {
            }
        }
        return format.format(new Date((long) epochSeconds * 1000));
    }

    private String encode(String input) {
        return input.replace(" ", "%20");
    }
}
