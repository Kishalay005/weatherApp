import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.TimeZone;

public class ForecastManager {
    public static ForecastSummary parseForecast(String json, String timezone) {
        ForecastSummary summary = new ForecastSummary();
        if (json == null || json.isBlank()) return summary;
        List<String> hourly = JsonUtils.getArrayObjects(json, "hourly", 8);
        for (String hourJson : hourly) {
            ForecastPoint point = new ForecastPoint();
            int dt = JsonUtils.getInt(hourJson, "dt");
            point.timeLabel = formatTime(dt, timezone);
            point.temperature = JsonUtils.getDouble(hourJson, "temp");
            point.condition = JsonUtils.getString(JsonUtils.getArrayObjects(hourJson, "weather", 1).get(0), "main");
            point.rainProbability = JsonUtils.getDouble(hourJson, "pop") * 100;
            summary.hourly.add(point);
        }
        List<String> daily = JsonUtils.getArrayObjects(json, "daily", 7);
        for (String dayJson : daily) {
            ForecastPoint point = new ForecastPoint();
            int dt = JsonUtils.getInt(dayJson, "dt");
            point.timeLabel = formatDay(dt, timezone);
            point.temperature = JsonUtils.getDouble(JsonUtils.getObject(dayJson, "temp"), "day");
            point.condition = JsonUtils.getString(JsonUtils.getArrayObjects(dayJson, "weather", 1).get(0), "main");
            point.rainProbability = JsonUtils.getDouble(dayJson, "pop") * 100;
            summary.daily.add(point);
        }
        return summary;
    }

    private static String formatTime(int epoch, String timezone) {
        if (epoch == 0) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("hh a");
        if (!timezone.isBlank()) sdf.setTimeZone(TimeZone.getTimeZone(timezone));
        return sdf.format(new Date((long) epoch * 1000));
    }

    private static String formatDay(int epoch, String timezone) {
        if (epoch == 0) return "";
        SimpleDateFormat sdf = new SimpleDateFormat("EEE");
        if (!timezone.isBlank()) sdf.setTimeZone(TimeZone.getTimeZone(timezone));
        return sdf.format(new Date((long) epoch * 1000));
    }
}
