public class Reads {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: READ *a
            loc.set("a", Terminal.readChar(null));
            // M line 2: READ *b
            loc.set("b", Terminal.readChar(null));
            // M line 3: WRITE a," ",b,!
            System.out.print(loc.get("a"));
            System.out.print(" ");
            System.out.print(loc.get("b"));
            System.out.println();
            // M line 4: READ s:1
            loc.set("s", Terminal.readLine("1"));
            // M line 5: WRITE "line=[",s,"]",!
            System.out.print("line=[");
            System.out.print(loc.get("s"));
            System.out.print("]");
            System.out.println();
            // M line 6: READ *c:0
            loc.set("c", Terminal.readChar("0"));
            // M line 7: WRITE c," ",$TEST,!
            System.out.print(loc.get("c"));
            System.out.print(" ");
            System.out.print((MValue.test ? "1" : "0"));
            System.out.println();
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    public static void main(String[] args) {
        L__start(false);
    }
}
