import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            WeatherUI ui = new WeatherUI();
            ui.showApp();
        });
    }
}
