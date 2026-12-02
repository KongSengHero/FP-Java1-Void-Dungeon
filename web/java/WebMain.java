import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import org.teavm.jso.JSBody;

// Browser entry point (built by web/pom.xml, never by run.sh). Same game loop as Main, but the
// screen goes to the xterm.js terminal in web/site/index.html and keys come from WebKeys.
public class WebMain {
    public static void main(String[] args) {
        System.setOut(new PrintStream(new ByteArrayOutputStream() {
            @Override
            public void flush() {
                WebMain.write(toString(StandardCharsets.UTF_8));
                reset();
            }
        }, false, StandardCharsets.UTF_8));
        ui.Term.colors = true; // xterm.js understands colors and Unicode
        ui.Term.ascii = false;
        ui.WebKeys.start();
        Main.run();
        write("\r\n\r\nThanks for playing! Reload the page to play again.");
    }

    @JSBody(params = "text", script = "window.asterion.write(text);")
    private static native void write(String text);
}
