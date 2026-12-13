// WRITE output with a column counter, so WRITE ?n can pad up to column n
public class MOut {
    public static int col = 0;

    public static void print(String s) {
        if (s == null || s.isEmpty()) return;
        System.out.print(s);
        int nl = Math.max(s.lastIndexOf('\n'), s.lastIndexOf('\f'));
        col = nl < 0 ? col + s.length() : s.length() - nl - 1;
    }

    public static void newline() {
        System.out.println();
        col = 0;
    }

    // WRITE #: a form feed
    public static void formFeed() {
        System.out.print('\f');
        col = 0;
    }

    // WRITE ?n: spaces up to column n (nothing if already there or past it)
    public static void tab(String n) {
        int target = MValue.toNumber(n).intValue();
        if (target > col) print(" ".repeat(target - col));
    }
}