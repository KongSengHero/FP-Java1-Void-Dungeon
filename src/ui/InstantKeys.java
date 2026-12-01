package ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

// Made with AI. Optional: reads single key presses right away, so the player never presses Enter.
// Delete this file and the game still works: it asks for Enter after each input instead.
// Windows uses a small PowerShell helper; Mac and Linux switch the terminal with stty.
public class InstantKeys implements Term.InstantReader {
    private final BufferedReader windowsReader; // null on Mac and Linux

    private InstantKeys(BufferedReader windowsReader) {
        this.windowsReader = windowsReader;
    }

    // Called by Term.setup when this file exists. Turns instant keys on if the console allows it.
    public static void start() {
        if (System.getProperty("os.name").startsWith("Windows")) {
            BufferedReader reader = startWindowsKeys();
            if (reader != null) Term.instantKeys = new InstantKeys(reader);
        } else if (startUnixKeys()) {
            Term.instantKeys = new InstantKeys(null);
        }
    }

    // Waits for one key press and returns it (arrow keys become w a s d).
    public char read() {
        try {
            if (windowsReader != null) {
                String s = windowsReader.readLine();
                if (s == null) { // the helper stopped: fall back to Enter mode
                    Term.instantKeys = null;
                    return Term.typedKey();
                }
                return windowsKey(s.trim());
            }
            int c = System.in.read();
            if (c < 0) System.exit(0);
            if (c == Term.ESC && System.in.available() >= 2) {
                System.in.read();
                int dir = "ABCD".indexOf(System.in.read());
                return dir < 0 ? 0 : "wsda".charAt(dir);
            }
            return c == '\r' ? Term.ENTER : Character.toLowerCase((char) c);
        } catch (IOException e) {
            System.exit(0);
            return 0;
        }
    }

    // Throws away key presses made earlier so they do not trigger actions.
    public void drain() {
        try {
            if (windowsReader != null) while (windowsReader.ready()) windowsReader.readLine();
            else while (System.in.available() > 0) System.in.read();
        } catch (IOException e) {
        }
    }

    // Tries to switch the Mac/Linux terminal to instant key mode.
    private static boolean startUnixKeys() {
        String saved = shell("stty -g < /dev/tty");
        if (saved == null || shell("stty -icanon -echo min 1 < /dev/tty") == null) return false;
        Runtime.getRuntime().addShutdownHook(new Thread(() -> shell("stty " + saved + " < /dev/tty")));
        return true;
    }

    // Runs a shell command and returns its output.
    private static String shell(String command) {
        try {
            Process p = new ProcessBuilder("sh", "-c", command).redirectErrorStream(true).start();
            String out = new String(p.getInputStream().readAllBytes()).trim();
            return p.waitFor() == 0 ? out : null;
        } catch (Exception e) {
            return null;
        }
    }

    // Tries to start the Windows instant key reader (PowerShell). Returns its output, or null.
    private static BufferedReader startWindowsKeys() {
        String script = "$p=" + ProcessHandle.current().pid() + ";"
                + "if([Console]::IsInputRedirected){[Console]::Out.WriteLine('NOKEYS');exit};"
                + "[Console]::Out.WriteLine('READY');$n=0;"
                + "while($true){if([Console]::KeyAvailable){$k=[Console]::ReadKey($true);"
                + "if([int]$k.KeyChar -ne 0){[Console]::Out.WriteLine([int]$k.KeyChar)}else{[Console]::Out.WriteLine($k.Key.ToString())}}"
                + "else{Start-Sleep -Milliseconds 15;$n++;if($n%100 -eq 0 -and -not(Get-Process -Id $p -ErrorAction SilentlyContinue)){exit}}}";
        try {
            Process helper = new ProcessBuilder("powershell", "-NoLogo", "-NoProfile", "-Command", script)
                    .redirectInput(ProcessBuilder.Redirect.INHERIT).redirectError(ProcessBuilder.Redirect.DISCARD).start();
            Runtime.getRuntime().addShutdownHook(new Thread(helper::destroyForcibly));
            BufferedReader reader = new BufferedReader(new InputStreamReader(helper.getInputStream()));
            for (int i = 0; i < 400 && !reader.ready() && helper.isAlive(); i++) Thread.sleep(25);
            if (reader.ready() && "READY".equals(reader.readLine())) return reader;
            helper.destroyForcibly();
        } catch (Exception e) {
        }
        return null;
    }

    // Converts the text sent by the Windows key reader into a key character.
    private static char windowsKey(String s) {
        switch (s) {
            case "UpArrow": return 'w';
            case "DownArrow": return 's';
            case "RightArrow": return 'd';
            case "LeftArrow": return 'a';
        }
        try {
            int c = Integer.parseInt(s);
            return c == '\r' ? Term.ENTER : Character.toLowerCase((char) c);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
