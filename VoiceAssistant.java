import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

public class VoiceAssistant {
    public void speak(String text) {
        if (text == null || text.isBlank()) return;
        String cleaned = text.replace("\"", "'");
        try {
            String command = "powershell -NoProfile -Command \"Add-Type -AssemblyName System.Speech;"
                    + " $s = New-Object System.Speech.Synthesis.SpeechSynthesizer;"
                    + " $s.Speak('" + cleaned + "')\"";
            Runtime.getRuntime().exec(command);
        } catch (IOException ignored) {
        }
    }

    public String listen() {
        try {
            String command = "powershell -NoProfile -Command \"Add-Type -AssemblyName System.Speech;"
                    + " $r = New-Object System.Speech.Recognition.SpeechRecognitionEngine;"
                    + " $r.LoadGrammar([System.Speech.Recognition.DictationGrammar]::new());"
                    + " $r.SetInputToDefaultAudioDevice();"
                    + " $result = $r.Recognize();"
                    + " if ($result -ne $null) { $result.Text }\"";
            Process process = Runtime.getRuntime().exec(command);
            BufferedReader reader = new BufferedReader(new InputStreamReader(process.getInputStream()));
            String line = reader.readLine();
            reader.close();
            return line == null ? "" : line;
        } catch (IOException ignored) {
            return "";
        }
    }
}
