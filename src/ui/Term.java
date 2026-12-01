package ui;

import player.Hero;

import java.io.*;
import java.nio.charset.Charset;
import java.util.*;

// Everything about the console: colors, drawing a screen and reading key presses.
public class Term {
    public static final String RED = "91", GREEN = "92", YELLOW = "93", BLUE = "94", MAGENTA = "95", CYAN = "96", WHITE = "97", GRAY = "90", BROWN = "33", ORANGE = "38;5;208";
    public static final char ENTER = '\n', ESC = 27;
    
    public static boolean colors = true;
    public static boolean ascii = false;
    
    private static final StringBuilder frame = new StringBuilder();
    private static final ArrayDeque<Character> pending = new ArrayDeque<Character>();
    private static final Scanner IN = new Scanner(System.in);
    private static boolean instant = false;
    private static BufferedReader keyReader;
    
    // Chooses colors and key reading mode from the command-line options and the console.
    public static void setup(boolean plain, boolean enterMode) {
        colors = !plain && System.getenv("NO_COLOR") == null;
        try {
            String encoding = System.getProperty("stdout.encoding", System.getProperty("sun.stdout.encoding"));
            Charset out = encoding == null ? Charset.defaultCharset() : Charset.forName(encoding);
            ascii = plain || !out.newEncoder().canEncode('█');
        }
        catch (Exception e) { ascii = true; }
        boolean windows = System.getProperty("os.name").startsWith("Windows");
        if (colors && windows) {
            try { new ProcessBuilder("cmd", "/c", "").inheritIO().start().waitFor(); }
            catch (Exception e) { colors = false; }
        }
        if (!enterMode) {
            System.out.print("Starting...");
            instant = windows ? startWindowsKeys() : startUnixKeys();
        }
    }
    
    // Starts a new screen (the text is shown when key() or pause() is called).
    public static void clearAll() {
        frame.setLength(0);
        frame.append(colors ? "\033[2J\033[3J\033[H" : "\n" + rule(40) + "\n\n");
    }

    // Adds one line to the screen being built.
    public static void println(String line) {
        frame.append(line).append('\n');
    }
    
    // Adds an empty line.
    public static void println() { println(""); }

    // Prints everything built so far in one go.
    private static void show() {
        if (frame.length() == 0) return;
        System.out.print(frame);
        System.out.flush();
        frame.setLength(0);
    }

    // Wraps the text in a color code (does nothing in plain mode).
    public static String paint(String color, String text) {
        return colors ? "\033[" + color + "m" + text + "\033[0m" : text;
    }

    // Makes the text gray.
    public static String dim(String text) {
        return paint(GRAY, text);
    }

    // The color used for each hero.
    public static String heroColor(Hero h) {
        if (h == Hero.WARRIOR) return RED;
        if (h == Hero.MAGE) return CYAN;
        return YELLOW;
    }


    // Draws a bar like [#####-----] filled according to value / max.
    public static String bar(int value, int max, int width, String color) {
        int filled = max == 0 ? 0 : (int) ((long) width * value / max);
        if (value > 0 && filled == 0) filled = 1;
        return paint(color, (ascii ? "#" : "■").repeat(filled)) + dim((ascii ? "#" : "■").repeat(width - filled));
    }

    // Grays the text out when the condition is false (for options the player cannot use right now).
    public static String dimUnless(boolean usable, String text) {
        return usable ? text : dim(text);
    }

    // Items shown per page in the inventory and potion lists.
    public static final int PAGE_SIZE = 8;

    // The page after pressing n (next) or b (back); the same page for any other key.
    public static int turnPage(char key, int page, int pages) {
        if (key == 'n' && page + 1 < pages) return page + 1;
        if (key == 'b' && page > 0) return page - 1;
        return page;
    }

    // The three help lines about paging, shown under inventory and potion lists.
    public static void printPageKeys() {
        println(dim("n: next page"));
        println(dim("b: last page"));
        println(dim("q: close"));
    }

    // True for the keys that close a list or screen.
    public static boolean isClose(char key) {
        return key == 'q' || key == ESC || key == ENTER;
    }

    // A horizontal line of the given width.
    public static String rule(int width) {
        return (ascii ? "-" : "─").repeat(width);
    }


    // Waits for one key press and returns it.
    public static char key() {
        show();
        try {
            if (!instant) return typedKey();
            if (keyReader != null) {
                String s = keyReader.readLine();
                if (s == null) {
                    instant = false;
                    return typedKey();
                }
                return windowsKey(s.trim());
            }
            int c = System.in.read();
            if (c < 0) System.exit(0);
            if (c == ESC && System.in.available() >= 2) {
                System.in.read();
                int dir = "ABCD".indexOf(System.in.read());
                return dir < 0 ? 0 : "wsda".charAt(dir);
            }
            return c == '\r' ? ENTER : Character.toLowerCase((char) c);
        } catch (IOException e) {
            System.exit(0);
            return 0;
        }
    }

    // Shows a message and waits for any key.
    public static void pause(String message) {
        println(dim("" + message));
        drain();
        key();
        drain();
    }

    // Throws away key presses typed earlier so they do not trigger actions.
    public static void drain() {
        pending.clear();
        try {
            if (keyReader != null) while (keyReader.ready()) keyReader.readLine();
            else if (instant) while (System.in.available() > 0) System.in.read();
        } catch (IOException e) {
        }
    }

    // Reads a key in "type the key, then press Enter" mode.
    private static char typedKey() {
        while (pending.isEmpty()) {
            if (!IN.hasNextLine()) System.exit(0);
            for (char c : IN.nextLine().toLowerCase().toCharArray()) if (c != ' ') pending.add(c);
            pending.add(ENTER);
        }
        return pending.poll();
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


    // Tries to start the Windows instant key reader (PowerShell).
    private static boolean startWindowsKeys() {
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
            if (reader.ready() && "READY".equals(reader.readLine())) {
                keyReader = reader;
                return true;
            }
            helper.destroyForcibly();
        } catch (Exception e) {
        }
        return false;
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
            return c == '\r' ? ENTER : Character.toLowerCase((char) c);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
