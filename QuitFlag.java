public class QuitFlag {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: WRITE $$f(),!
            System.out.print(L_f(true));
            System.out.println();
            // M line 2: DO f
            L_f(false);
            // M line 3: WRITE $$g(),!
            System.out.print(L_g(true));
            System.out.println();
            // M line 4: WRITE "after",!
            System.out.print("after");
            System.out.println();
            // M line 5: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_f(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 6: QUIT:$QUIT "value"
            if (MValue.truth((_wv ? "1" : "0"))) {
                return "value";
            }
            // M line 7: WRITE "called as DO",!
            System.out.print("called as DO");
            System.out.println();
            // M line 8: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_g(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 9: SET x=1
            loc.set("x", "1");
            return L_h(_wv);   // M falls through to the next label
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_h(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 10: QUIT:$QUIT "from h"
            if (MValue.truth((_wv ? "1" : "0"))) {
                return "from h";
            }
            // M line 11: QUIT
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
