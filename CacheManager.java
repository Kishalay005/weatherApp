import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CacheManager {
    private final File cacheFile = new File("cache/weather_cache.json");
    private final File favoritesFile = new File("weather_data/favorites.json");

    CacheManager() {
        try {
            cacheFile.getParentFile().mkdirs();
            favoritesFile.getParentFile().mkdirs();
            if (!cacheFile.exists()) cacheFile.createNewFile();
            if (!favoritesFile.exists()) favoritesFile.createNewFile();
        } catch (IOException ignored) {}
    }

    void saveCache(String json) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(cacheFile))) {
            writer.write(json);
        } catch (IOException ignored) {}
    }

    String loadCache() {
        if (!cacheFile.exists()) return "";
        StringBuilder raw = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(cacheFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                raw.append(line).append("\n");
            }
        } catch (IOException ignored) {}
        return raw.toString().trim();
    }

    void saveFavorites(List<String> favorites) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(favoritesFile))) {
            writer.write("[");
            for (int i = 0; i < favorites.size(); i++) {
                writer.write("\"" + favorites.get(i).replace("\"", "\\\"") + "\"");
                if (i < favorites.size() - 1) writer.write(",");
            }
            writer.write("]");
        } catch (IOException ignored) {}
    }

    List<String> loadFavorites() {
        List<String> favorites = new ArrayList<>();
        if (!favoritesFile.exists()) return favorites;
        StringBuilder raw = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new FileReader(favoritesFile))) {
            String line;
            while ((line = reader.readLine()) != null) raw.append(line);
        } catch (IOException ignored) {}
        String json = raw.toString().trim();
        if (json.startsWith("[") && json.endsWith("]")) {
            json = json.substring(1, json.length() - 1);
            String[] parts = json.split(",");
            for (String part : parts) {
                part = part.trim();
                if (part.startsWith("\"") && part.endsWith("\"")) {
                    favorites.add(part.substring(1, part.length() - 1).replace("\\\"", "\""));
                }
            }
        }
        return favorites;
    }
}
