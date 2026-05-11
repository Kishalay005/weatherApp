import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

class LocationInfo implements Serializable {
    String city;
    String country;
    String timezone;
    double lat;
    double lon;
}

class WeatherData implements Serializable {
    String city;
    String country;
    String timezone;
    String condition;
    String description;
    String iconCode;
    double temperature;
    double feelsLike;
    int humidity;
    double windSpeed;
    int pressure;
    int visibility;
    String sunrise;
    String sunset;
    double lat;
    double lon;
}

class ForecastPoint implements Serializable {
    String timeLabel;
    double temperature;
    String condition;
    double rainProbability;
}

class ForecastSummary implements Serializable {
    List<ForecastPoint> hourly = new ArrayList<>();
    List<ForecastPoint> daily = new ArrayList<>();
}
