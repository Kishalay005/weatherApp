import java.util.ArrayList;
import java.util.List;

public class JsonUtils {
    public static String getString(String json, String key) {
        return getStringFromObject(json, key);
    }

    public static String getStringFromObject(String json, String key) {
        String pattern = "\"" + key + "\"";
        int index = json.indexOf(pattern);
        if (index < 0) return "";
        index = json.indexOf(':', index);
        if (index < 0) return "";
        index++;
        while (index < json.length() && Character.isWhitespace(json.charAt(index))) index++;
        if (index < json.length() && json.charAt(index) == '"') {
            index++;
            StringBuilder sb = new StringBuilder();
            boolean escaped = false;
            while (index < json.length()) {
                char c = json.charAt(index);
                if (escaped) {
                    sb.append(c);
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == '"') {
                    break;
                } else {
                    sb.append(c);
                }
                index++;
            }
            return sb.toString();
        }
        return "";
    }

    public static double getDouble(String json, String key) {
        String value = getRawValue(json, key);
        if (value.isEmpty()) return 0;
        try { return Double.parseDouble(value); } catch (NumberFormatException e) { return 0; }
    }

    public static int getInt(String json, String key) {
        String value = getRawValue(json, key);
        if (value.isEmpty()) return 0;
        try { return Integer.parseInt(value); } catch (NumberFormatException e) { return 0; }
    }

    public static boolean contains(String json, String key) {
        return json.contains("\"" + key + "\"");
    }

    public static String getObject(String json, String key) {
        String pattern = "\"" + key + "\"";
        int index = json.indexOf(pattern);
        if (index < 0) return "";
        index = json.indexOf('{', index);
        if (index < 0) return "";
        int depth = 0;
        StringBuilder sb = new StringBuilder();
        for (int i = index; i < json.length(); i++) {
            char c = json.charAt(i);
            sb.append(c);
            if (c == '{') depth++;
            if (c == '}') {
                depth--;
                if (depth == 0) break;
            }
        }
        return sb.toString();
    }

    public static List<String> getArrayObjects(String json, String key, int maxItems) {
        List<String> items = new ArrayList<>();
        String pattern = "\"" + key + "\"";
        int index = json.indexOf(pattern);
        if (index < 0) return items;
        index = json.indexOf('[', index);
        if (index < 0) return items;
        int depth = 0;
        boolean inside = false;
        StringBuilder current = new StringBuilder();
        boolean inString = false;
        for (int i = index + 1; i < json.length(); i++) {
            char c = json.charAt(i);
            if (c == '"' && json.charAt(i - 1) != '\\') {
                inString = !inString;
            }
            if (!inString) {
                if (c == '{') {
                    depth++;
                    inside = true;
                }
                if (c == '}') {
                    current.append(c);
                    depth--;
                    if (depth == 0) {
                        items.add(current.toString());
                        current.setLength(0);
                        inside = false;
                        if (items.size() >= maxItems) break;
                        continue;
                    }
                }
            }
            if (inside) current.append(c);
            if (!inside && c == ']') break;
        }
        return items;
    }

    private static String getRawValue(String json, String key) {
        String pattern = "\"" + key + "\"";
        int index = json.indexOf(pattern);
        if (index < 0) return "";
        index = json.indexOf(':', index);
        if (index < 0) return "";
        index++;
        StringBuilder sb = new StringBuilder();
        while (index < json.length()) {
            char c = json.charAt(index);
            if (c == ',' || c == '}' || c == ']') break;
            if (!Character.isWhitespace(c)) sb.append(c);
            index++;
        }
        return sb.toString().replace("\"", "").trim();
    }
}
