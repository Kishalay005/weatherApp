import javax.swing.JOptionPane;

public class NotificationManager {
    public void showWarning(String message) {
        JOptionPane.showMessageDialog(null, message, "Weather Alert", JOptionPane.WARNING_MESSAGE);
    }

    public void showInfo(String message) {
        JOptionPane.showMessageDialog(null, message, "Weather Update", JOptionPane.INFORMATION_MESSAGE);
    }

    public void processAlerts(WeatherData data, ForecastSummary summary) {
        if (data == null || data.condition == null) return;
        String condition = data.condition.toLowerCase();
        if (condition.contains("storm") || condition.contains("thunder")) {
            showWarning("Storm warning for " + data.city + ". Stay safe and avoid travel.");
        } else if (condition.contains("rain") || condition.contains("shower")) {
            showWarning("Rain is expected in " + data.city + ". Carry an umbrella.");
        }
        if (summary != null) {
            for (ForecastPoint point : summary.daily) {
                if (point.rainProbability > 70 && point.timeLabel.length() > 0) {
                    showInfo("High rain probability on " + point.timeLabel + ": " + (int) point.rainProbability + "%");
                    break;
                }
            }
        }
    }
}
