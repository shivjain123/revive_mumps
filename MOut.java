import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

// WRITE output with a column counter, so WRITE ?n can pad up to column n
public class MOut {
    public static int col = 0;
    private static PrintStream out = System.out;
    private static boolean net = false;

    // serve one connection: WRITE goes to the browser instead of the screen
    public static void attach(OutputStream s) {
        out = new PrintStream(s, false, StandardCharsets.ISO_8859_1);
        net = true;
        col = 0;
    }

    public static void detach() {
        out.flush();
        out = System.out;
        net = false;
        col = 0;
    }

    public static void print(String s) {
        if (s == null || s.isEmpty()) return;
        if (MDev.active()) { MDev.write(s); return; }
        out.print(s);
        if (net) out.flush();
        int nl = Math.max(s.lastIndexOf('\n'), s.lastIndexOf('\f'));
        col = nl < 0 ? col + s.length() : s.length() - nl - 1;
    }

    public static void newline() {
        if (MDev.active()) { MDev.write("\n"); return; }
        if (net) {
            out.print("\r\n");
            out.flush();
        } else {
            out.println();
        }
        col = 0;
    }

    // WRITE #: a form feed
    public static void formFeed() {
        out.print('\f');
        if (net) out.flush();
        col = 0;
    }

    // WRITE ?n: spaces up to column n (nothing if already there or past it)
    public static void tab(String n) {
        int target = MValue.toNumber(n).intValue();
        if (target > col) print(" ".repeat(target - col));
    }
}