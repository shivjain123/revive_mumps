public class Scope {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET x=1
            loc.set("x", "1");
            // M line 2: DO inner
            L_inner(false);
            // M line 3: WRITE "x after: ",x,!
            System.out.print("x after: ");
            System.out.print(loc.get("x"));
            System.out.println();
            // M line 4: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_inner(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 6: NEW x
            loc.newVar("x");
            // M line 7: SET x=99
            loc.set("x", "99");
            // M line 8: WRITE "x inside: ",x,!
            System.out.print("x inside: ");
            System.out.print(loc.get("x"));
            System.out.println();
            // M line 9: QUIT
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
