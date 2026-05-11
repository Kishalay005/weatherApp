import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class WeatherUI extends JFrame {
    private final LocationDetectionService locationService = new LocationDetectionService();
    private final WeatherAPIService apiService = new WeatherAPIService();
    private final CacheManager cacheManager = new CacheManager();
    private final ThemeManager themeManager = new ThemeManager();
    private final VoiceAssistant voiceAssistant = new VoiceAssistant();
    private final NotificationManager notificationManager = new NotificationManager();
    private WeatherData currentWeather;
    private ForecastSummary currentForecast;
    private List<String> favorites = new ArrayList<>();

    private JTextField searchField;
    private JComboBox<String> searchTypeCombo;
    private JComboBox<String> languageCombo;
    private JLabel locationLabel;
    private JLabel tempLabel;
    private JLabel conditionLabel;
    private JLabel humidityLabel;
    private JLabel windLabel;
    private JLabel pressureLabel;
    private JLabel visibilityLabel;
    private JLabel feelsLikeLabel;
    private JLabel sunriseLabel;
    private JLabel sunsetLabel;
    private JLabel iconLabel;
    private JPanel forecastPanel;
    private JPanel hourlyPanel;
    private JPanel chartPanel;
    private JList<String> favoritesList;
    private DefaultListModel<String> favoritesListModel;
    private JButton themeButton;
    private JButton favoriteButton;
    private JButton speakButton;
    private JButton cacheButton;
    private JButton refreshButton;

    public WeatherUI() {
        setTitle("Weather Forecast Application");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1000, 700));
        favorites = cacheManager.loadFavorites();
    }

    public void showApp() {
        buildUI();
        loadCachedData();
        autoDetectLocation();
        setVisible(true);
    }

    private void buildUI() {
        JPanel container = new JPanel(new BorderLayout(10, 10));
        container.setBorder(new EmptyBorder(12, 12, 12, 12));
        container.setBackground(themeManager.getBackground());
        setContentPane(container);

        container.add(buildTopBar(), BorderLayout.NORTH);
        container.add(buildCenterPane(), BorderLayout.CENTER);
        container.add(buildBottomPanel(), BorderLayout.SOUTH);
    }

    private JPanel buildTopBar() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(themeManager.getBackground());

        searchField = new JTextField();
        searchField.setPreferredSize(new Dimension(320, 35));

        searchTypeCombo = new JComboBox<>(new String[]{"City", "Country", "ZIP"});
        searchTypeCombo.setPreferredSize(new Dimension(120, 35));

        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> onSearch());

        speakButton = new JButton("Voice Search");
        speakButton.addActionListener(e -> onVoiceSearch());

        themeButton = new JButton("Toggle Theme");
        themeButton.addActionListener(e -> {
            themeManager.toggleTheme();
            refreshTheme();
        });

        languageCombo = new JComboBox<>(new String[]{"English", "Hindi"});
        languageCombo.setPreferredSize(new Dimension(110, 35));

        refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> refreshWeather());

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        leftGroup.setBackground(themeManager.getBackground());
        leftGroup.add(searchField);
        leftGroup.add(searchTypeCombo);
        leftGroup.add(searchButton);
        leftGroup.add(speakButton);
        leftGroup.add(refreshButton);

        JPanel rightGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        rightGroup.setBackground(themeManager.getBackground());
        rightGroup.add(languageCombo);
        rightGroup.add(themeButton);

        panel.add(leftGroup, BorderLayout.WEST);
        panel.add(rightGroup, BorderLayout.EAST);
        return panel;
    }

    private JSplitPane buildCenterPane() {
        JPanel leftPanel = buildSidebarPanel();
        JPanel rightPanel = buildDashboardPanel();
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, leftPanel, rightPanel);
        splitPane.setDividerLocation(260);
        splitPane.setBackground(themeManager.getBackground());
        splitPane.setBorder(null);
        return splitPane;
    }

    private JPanel buildSidebarPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(themeManager.getSecondaryColor());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel title = new JLabel("Favorites");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(themeManager.getTextColor());

        favoritesListModel = new DefaultListModel<>();
        for (String favorite : favorites) favoritesListModel.addElement(favorite);
        favoritesList = new JList<>(favoritesListModel);
        favoritesList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        favoritesList.setBackground(themeManager.getCardColor());
        favoritesList.setForeground(themeManager.getTextColor());
        favoritesList.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && favoritesList.getSelectedValue() != null) {
                searchField.setText(favoritesList.getSelectedValue());
                searchTypeCombo.setSelectedItem("City");
                onSearch();
            }
        });
        JScrollPane favoriteScroll = new JScrollPane(favoritesList);
        favoriteScroll.setBorder(BorderFactory.createLineBorder(themeManager.getAccentColor(), 1));

        favoriteButton = new JButton("Save City");
        favoriteButton.addActionListener(e -> saveFavorite());

        JButton cacheButton = new JButton("Cache Now");
        cacheButton.addActionListener(e -> cacheCurrentData());

        JPanel buttonPanel = new JPanel(new GridLayout(2, 1, 8, 8));
        buttonPanel.setBackground(themeManager.getSecondaryColor());
        buttonPanel.add(favoriteButton);
        buttonPanel.add(cacheButton);

        panel.add(title, BorderLayout.NORTH);
        panel.add(favoriteScroll, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel buildDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(themeManager.getBackground());

        panel.add(buildCurrentWeatherPanel(), BorderLayout.NORTH);
        panel.add(buildForecastPanel(), BorderLayout.CENTER);
        panel.add(buildAnalyticsPanel(), BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildCurrentWeatherPanel() {
        JPanel card = new JPanel(new BorderLayout(20, 20));
        card.setBorder(new EmptyBorder(16, 16, 16, 16));
        card.setBackground(themeManager.getCardColor());

        JPanel left = new JPanel(new GridLayout(0, 1, 10, 10));
        left.setOpaque(false);

        locationLabel = new JLabel("Loading location...");
        locationLabel.setFont(new Font("Segoe UI", Font.BOLD, 26));
        locationLabel.setForeground(themeManager.getTextColor());

        tempLabel = new JLabel("--°C");
        tempLabel.setFont(new Font("Segoe UI", Font.BOLD, 62));
        tempLabel.setForeground(themeManager.getAccentColor());

        conditionLabel = new JLabel("--");
        conditionLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        conditionLabel.setForeground(themeManager.getTextColor());

        left.add(locationLabel);
        left.add(tempLabel);
        left.add(conditionLabel);

        JPanel stats = new JPanel(new GridLayout(3, 2, 10, 10));
        stats.setOpaque(false);

        humidityLabel = createStatLabel("Humidity", "--%");
        windLabel = createStatLabel("Wind", "-- km/h");
        pressureLabel = createStatLabel("Pressure", "-- hPa");
        visibilityLabel = createStatLabel("Visibility", "-- m");
        feelsLikeLabel = createStatLabel("Feels Like", "--°C");
        sunriseLabel = createStatLabel("Sunrise", "--");
        sunsetLabel = createStatLabel("Sunset", "--");

        stats.add(humidityLabel);
        stats.add(windLabel);
        stats.add(pressureLabel);
        stats.add(visibilityLabel);
        stats.add(feelsLikeLabel);
        stats.add(sunriseLabel);

        iconLabel = new JLabel("☀", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 100));
        iconLabel.setForeground(themeManager.getAccentColor());

        card.add(left, BorderLayout.WEST);
        card.add(iconLabel, BorderLayout.CENTER);
        card.add(stats, BorderLayout.EAST);
        return card;
    }

    private JLabel createStatLabel(String title, String value) {
        JLabel label = new JLabel("<html><b>" + title + "</b><br>" + value + "</html>");
        label.setForeground(themeManager.getTextColor());
        label.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return label;
    }

    private JPanel buildForecastPanel() {
        JPanel forecastContainer = new JPanel(new BorderLayout(10, 10));
        forecastContainer.setBackground(themeManager.getBackground());

        JLabel heading = new JLabel("7-Day Forecast");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 20));
        heading.setForeground(themeManager.getTextColor());

        forecastPanel = new JPanel(new GridLayout(1, 7, 10, 10));
        forecastPanel.setOpaque(false);

        hourlyPanel = new JPanel(new GridLayout(1, 8, 10, 10));
        hourlyPanel.setOpaque(false);

        forecastContainer.add(heading, BorderLayout.NORTH);
        forecastContainer.add(forecastPanel, BorderLayout.CENTER);
        forecastContainer.add(hourlyPanel, BorderLayout.SOUTH);
        return forecastContainer;
    }

    private JPanel buildAnalyticsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(themeManager.getSecondaryColor());
        panel.setBorder(new EmptyBorder(12, 12, 12, 12));

        JLabel title = new JLabel("Temperature Trends");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(themeManager.getTextColor());

        chartPanel = new TemperatureChartPanel();
        chartPanel.setPreferredSize(new Dimension(0, 220));
        chartPanel.setBackground(themeManager.getBackground());

        panel.add(title, BorderLayout.NORTH);
        panel.add(chartPanel, BorderLayout.CENTER);
        return panel;
    }

    private void refreshTheme() {
        getContentPane().setBackground(themeManager.getBackground());
        repaint();
        revalidate();
    }

    private void autoDetectLocation() {
        SwingUtilities.invokeLater(() -> {
            LocationInfo location = locationService.detectLocation();
            if (location.city != null && !location.city.isBlank()) {
                searchField.setText(location.city);
                searchTypeCombo.setSelectedItem("City");
                fetchWeatherByCoordinates(location.lat, location.lon);
            } else {
                loadCachedData();
            }
        });
    }

    private void onSearch() {
        String query = searchField.getText().trim();
        if (query.isBlank()) {
            JOptionPane.showMessageDialog(this, "Please enter a city, country or ZIP code.", "Input Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String mode = (String) searchTypeCombo.getSelectedItem();
        if (mode.equals("ZIP")) {
            searchByZip(query);
        } else {
            fetchWeatherByCity(query);
        }
    }

    private void onVoiceSearch() {
        String spoken = voiceAssistant.listen();
        if (spoken.isBlank()) {
            JOptionPane.showMessageDialog(this, "Voice search not available.", "Voice Search", JOptionPane.WARNING_MESSAGE);
            return;
        }
        searchField.setText(spoken);
        searchTypeCombo.setSelectedItem("City");
        onSearch();
    }

    private void refreshWeather() {
        if (currentWeather == null) {
            JOptionPane.showMessageDialog(this, "No weather data to refresh.", "Refresh", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        fetchWeatherByCoordinates(currentWeather.lat, currentWeather.lon);
    }

    private void fetchWeatherByCoordinates(double lat, double lon) {
        try {
            WeatherData data = apiService.fetchWeatherByCoordinates(lat, lon);
            ForecastSummary forecast = apiService.resultForecast;
            if (data.city == null || data.city.isBlank()) {
                JOptionPane.showMessageDialog(this, "Weather service not available. Check your API key.", "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            currentWeather = data;
            currentForecast = forecast;
            updateDisplay();
            notificationManager.processAlerts(data, forecast);
            cacheCurrentData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unable to fetch weather data.", "Error", JOptionPane.ERROR_MESSAGE);
            loadCachedData();
        }
    }

    private void fetchWeatherByCity(String city) {
        try {
            WeatherData data = apiService.fetchWeatherByCity(city);
            ForecastSummary forecast = apiService.resultForecast;
            if (data.city == null || data.city.isBlank()) {
                JOptionPane.showMessageDialog(this, "City not found or API key missing.", "Search Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            currentWeather = data;
            currentForecast = forecast;
            updateDisplay();
            notificationManager.processAlerts(data, forecast);
            cacheCurrentData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unable to fetch weather data.", "Error", JOptionPane.ERROR_MESSAGE);
            loadCachedData();
        }
    }

    private void searchByZip(String zip) {
        try {
            WeatherData data = apiService.fetchWeatherByZip(zip, "");
            ForecastSummary forecast = apiService.resultForecast;
            if (data.city == null || data.city.isBlank()) {
                JOptionPane.showMessageDialog(this, "ZIP code not found or API key missing.", "Search Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            currentWeather = data;
            currentForecast = forecast;
            updateDisplay();
            notificationManager.processAlerts(data, forecast);
            cacheCurrentData();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Unable to fetch weather data.", "Error", JOptionPane.ERROR_MESSAGE);
            loadCachedData();
        }
    }

    private void loadCachedData() {
        String raw = cacheManager.loadCache();
        if (raw == null || raw.isBlank()) return;
        String[] parts = raw.split("\n\n--FORECAST--\n\n");
        if (parts.length != 2) return;
        try {
            currentWeather = apiService.parseCurrentWeather(parts[0]);
            currentForecast = ForecastManager.parseForecast(parts[1], currentWeather.timezone);
            updateDisplay();
        } catch (Exception ignored) {
        }
    }

    private void cacheCurrentData() {
        if (currentWeather == null || currentForecast == null) return;
        String cached = apiService.lastCurrentJson + "\n\n--FORECAST--\n\n" + apiService.lastForecastJson;
        cacheManager.saveCache(cached);
    }

    private void saveFavorite() {
        if (currentWeather == null || currentWeather.city == null || currentWeather.city.isBlank()) {
            JOptionPane.showMessageDialog(this, "Search a city first.", "Favorites", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!favorites.contains(currentWeather.city)) {
            favorites.add(currentWeather.city);
            favoritesListModel.addElement(currentWeather.city);
            cacheManager.saveFavorites(favorites);
        }
    }

    private void updateDisplay() {
        if (currentWeather == null) return;
        locationLabel.setText(currentWeather.city + ", " + currentWeather.country);
        tempLabel.setText(String.format("%.0f°C", currentWeather.temperature));
        conditionLabel.setText(currentWeather.description);
        humidityLabel.setText(formatLabel("Humidity", currentWeather.humidity + "%"));
        windLabel.setText(formatLabel("Wind", String.format("%.1f km/h", currentWeather.windSpeed)));
        pressureLabel.setText(formatLabel("Pressure", currentWeather.pressure + " hPa"));
        visibilityLabel.setText(formatLabel("Visibility", currentWeather.visibility + " m"));
        feelsLikeLabel.setText(formatLabel("Feels Like", String.format("%.0f°C", currentWeather.feelsLike)));
        sunriseLabel.setText(formatLabel("Sunrise", currentWeather.sunrise));
        sunsetLabel.setText(formatLabel("Sunset", currentWeather.sunset));
        iconLabel.setText(getIconForCondition(currentWeather.condition));
        populateForecastCards();
        chartPanel.repaint();
    }

    private String formatLabel(String title, String value) {
        return String.format("<html><b>%s</b><br>%s</html>", title, value);
    }

    private void populateForecastCards() {
        forecastPanel.removeAll();
        hourlyPanel.removeAll();
        if (currentForecast != null) {
            for (ForecastPoint point : currentForecast.daily) {
                forecastPanel.add(createForecastCard(point));
            }
            for (ForecastPoint point : currentForecast.hourly) {
                hourlyPanel.add(createHourlyCard(point));
            }
        }
        forecastPanel.revalidate();
        forecastPanel.repaint();
        hourlyPanel.revalidate();
        hourlyPanel.repaint();
    }

    private JPanel createForecastCard(ForecastPoint point) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(themeManager.getCardColor());
        card.setBorder(BorderFactory.createLineBorder(themeManager.getAccentColor(), 1));
        JLabel day = new JLabel(point.timeLabel, SwingConstants.CENTER);
        day.setForeground(themeManager.getTextColor());
        JLabel icon = new JLabel(getIconForCondition(point.condition), SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        icon.setForeground(themeManager.getAccentColor());
        JLabel temp = new JLabel(String.format("%.0f°C", point.temperature), SwingConstants.CENTER);
        temp.setForeground(themeManager.getTextColor());
        JLabel pop = new JLabel(String.format("Rain: %.0f%%", point.rainProbability), SwingConstants.CENTER);
        pop.setForeground(themeManager.getSecondaryColor());
        card.add(day, BorderLayout.NORTH);
        card.add(icon, BorderLayout.CENTER);
        card.add(temp, BorderLayout.SOUTH);
        card.add(pop, BorderLayout.PAGE_END);
        return card;
    }

    private JPanel createHourlyCard(ForecastPoint point) {
        JPanel card = new JPanel(new BorderLayout(4, 4));
        card.setBackground(themeManager.getSecondaryColor());
        card.setBorder(BorderFactory.createLineBorder(themeManager.getAccentColor().darker(), 1));
        JLabel hour = new JLabel(point.timeLabel, SwingConstants.CENTER);
        hour.setForeground(themeManager.getTextColor());
        JLabel icon = new JLabel(getIconForCondition(point.condition), SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));
        JLabel temp = new JLabel(String.format("%.0f°C", point.temperature), SwingConstants.CENTER);
        temp.setForeground(themeManager.getTextColor());
        card.add(hour, BorderLayout.NORTH);
        card.add(icon, BorderLayout.CENTER);
        card.add(temp, BorderLayout.SOUTH);
        return card;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(themeManager.getBackground());
        JLabel label = new JLabel("Weather App by Java Swing | Use API key in WeatherAPIService.java");
        label.setForeground(themeManager.getTextColor());
        panel.add(label, BorderLayout.WEST);
        return panel;
    }

    private String getIconForCondition(String condition) {
        if (condition == null) return "☁";
        String lower = condition.toLowerCase();
        if (lower.contains("sun") || lower.contains("clear")) return "☀";
        if (lower.contains("cloud")) return "☁";
        if (lower.contains("rain")) return "☔";
        if (lower.contains("snow")) return "❄";
        if (lower.contains("storm") || lower.contains("thunder")) return "⚡";
        if (lower.contains("mist") || lower.contains("fog") || lower.contains("haze")) return "🌫";
        return "☁";
    }

    private void createCacheFolders() {
        new File("weather_data").mkdirs();
        new File("cache").mkdirs();
    }

    private class TemperatureChartPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            setBackground(themeManager.getBackground());
            if (currentForecast == null || currentForecast.daily.isEmpty()) return;
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth() - 40;
            int height = getHeight() - 40;
            int x0 = 30;
            int y0 = getHeight() - 30;
            g2.setColor(themeManager.getSecondaryColor());
            g2.fillRect(0, 0, getWidth(), getHeight());
            int points = currentForecast.daily.size();
            double maxTemp = currentForecast.daily.stream().mapToDouble(p -> p.temperature).max().orElse(30);
            double minTemp = currentForecast.daily.stream().mapToDouble(p -> p.temperature).min().orElse(0);
            double range = Math.max(10, maxTemp - minTemp);
            int step = width / Math.max(1, points - 1);
            int[] xs = new int[points];
            int[] ys = new int[points];
            for (int i = 0; i < points; i++) {
                xs[i] = x0 + i * step;
                ys[i] = y0 - (int) ((currentForecast.daily.get(i).temperature - minTemp) / range * (height - 20));
            }
            g2.setColor(themeManager.getAccentColor());
            for (int i = 0; i < points - 1; i++) {
                g2.drawLine(xs[i], ys[i], xs[i + 1], ys[i + 1]);
            }
            for (int i = 0; i < points; i++) {
                g2.fillOval(xs[i] - 4, ys[i] - 4, 8, 8);
                g2.drawString(String.format("%.0f°", currentForecast.daily.get(i).temperature), xs[i] - 12, ys[i] - 10);
            }
        }
    }
}
