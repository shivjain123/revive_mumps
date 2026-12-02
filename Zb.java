public class Zb {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: USE $P:escape
            Terminal.escape(true);
            // M line 2: READ *a
            loc.set("a", Terminal.readChar(null));
            // M line 3: WRITE a," ",$LENGTH($ZB)," ",$ASCII($EXTRACT($ZB,3)),!
            System.out.print(loc.get("a"));
            System.out.print(" ");
            System.out.print(MValue.length(Terminal.zb()));
            System.out.print(" ");
            System.out.print(MValue.ascii(MValue.extract(Terminal.zb(), "3")));
            System.out.println();
            // M line 4: READ *b
            loc.set("b", Terminal.readChar(null));
            // M line 5: WRITE b," ",$LENGTH($ZB),!
            System.out.print(loc.get("b"));
            System.out.print(" ");
            System.out.print(MValue.length(Terminal.zb()));
            System.out.println();
            // M line 6: READ *c
            loc.set("c", Terminal.readChar(null));
            // M line 7: WRITE c," ",$LENGTH($ZB),!
            System.out.print(loc.get("c"));
            System.out.print(" ");
            System.out.print(MValue.length(Terminal.zb()));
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
