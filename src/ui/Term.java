package ui;

import player.Hero;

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

    // Reads single key presses without Enter. Set by InstantKeys.start(); null = use Enter.
    static InstantReader instantKeys = null;

    // What InstantKeys has to offer: read one key, and forget keys pressed earlier.
    interface InstantReader {
        char read();
        void drain();
    }
    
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
            try {
                Class.forName("ui.InstantKeys").getMethod("start").invoke(null); // only works if InstantKeys.java exists
            } catch (Exception e) {
                // no InstantKeys file: keep asking for Enter
            }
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
        if (instantKeys != null) return instantKeys.read();
        return typedKey();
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
        if (instantKeys != null) instantKeys.drain();
    }

    // Reads a key in "type the key, then press Enter" mode.
    static char typedKey() {
        while (pending.isEmpty()) {
            if (!IN.hasNextLine()) System.exit(0);
            String line = IN.nextLine().toLowerCase().replace(" ", "");
            if (line.isEmpty()) pending.add(ENTER); // Enter on an empty line counts as the Enter key
            for (char c : line.toCharArray()) pending.add(c);
        }
        return pending.poll();
    }
}
