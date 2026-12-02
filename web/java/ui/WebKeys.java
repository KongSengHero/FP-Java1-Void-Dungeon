package ui;

import org.teavm.interop.Async;
import org.teavm.interop.AsyncCallback;
import org.teavm.jso.JSBody;
import org.teavm.jso.JSFunctor;
import org.teavm.jso.JSObject;

// Browser version of InstantKeys: key presses come from the page (web/site/index.html), which
// already turns arrows into w a s d, Enter into '\n' and Esc into 27.
public class WebKeys implements Term.InstantReader {
    public static void start() {
        Term.instantKeys = new WebKeys();
    }

    public char read() {
        return nextKey().charAt(0);
    }

    public void drain() {
        clearKeys();
    }

    @JSFunctor
    interface KeyHandler extends JSObject {
        void key(String key);
    }

    // Pauses the game (without freezing the page) until the page hands over a key.
    @Async
    private static native String nextKey();

    private static void nextKey(AsyncCallback<String> callback) {
        waitKey(callback::complete);
    }

    @JSBody(params = "handler", script = "window.asterion.waitKey(handler);")
    private static native void waitKey(KeyHandler handler);

    @JSBody(script = "window.asterion.clearKeys();")
    private static native void clearKeys();
}
