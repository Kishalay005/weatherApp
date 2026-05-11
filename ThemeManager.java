import java.awt.Color;

public class ThemeManager {
    private boolean darkMode = true;

    public void toggleTheme() {
        darkMode = !darkMode;
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public Color getBackground() {
        return darkMode ? new Color(25, 30, 45) : new Color(245, 249, 255);
    }

    public Color getCardColor() {
        return darkMode ? new Color(35, 42, 62) : new Color(255, 255, 255);
    }

    public Color getTextColor() {
        return darkMode ? new Color(220, 220, 230) : new Color(30, 35, 45);
    }

    public Color getAccentColor() {
        return darkMode ? new Color(75, 160, 255) : new Color(40, 128, 255);
    }

    public Color getSecondaryColor() {
        return darkMode ? new Color(54, 61, 81) : new Color(230, 235, 245);
    }
}
