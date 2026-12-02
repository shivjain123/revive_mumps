public class Functions {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: WRITE "double of 4: ",$$double(4),!
            System.out.print("double of 4: ");
            System.out.print(L_double(true, "4"));
            System.out.println();
            // M line 2: WRITE "sum: ",$$add(2,3)+1,!
            System.out.print("sum: ");
            System.out.print(MValue.add(L_add(true, "2", "3"), "1"));
            System.out.println();
            // M line 3: DO greet("Asha")
            L_greet(false, "Asha");
            // M line 4: DO falls
            L_falls(false);
            // M line 5: SET x=10
            loc.set("x", "10");
            // M line 6: DO shadow(5)
            L_shadow(false, "5");
            // M line 7: WRITE "x still ",x,!
            System.out.print("x still ");
            System.out.print(loc.get("x"));
            System.out.println();
            // M line 8: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_double(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            // M line 9: QUIT n*2
            return MValue.mul(loc.get("n"), "2");
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_add(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("a", _a0);
            loc.bindParam("b", _a1);
            // M line 10: QUIT a+b
            return MValue.add(loc.get("a"), loc.get("b"));
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_greet(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("name", _a0);
            // M line 12: WRITE "hello ",name,!
            System.out.print("hello ");
            System.out.print(loc.get("name"));
            System.out.println();
            // M line 13: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_shadow(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("x", _a0);
            // M line 15: WRITE "inside x ",x,!
            System.out.print("inside x ");
            System.out.print(loc.get("x"));
            System.out.println();
            // M line 16: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_falls(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 18: WRITE "first",!
            System.out.print("first");
            System.out.println();
            return L_second(_wv);   // M falls through to the next label
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_second(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 20: WRITE "second",!
            System.out.print("second");
            System.out.println();
            // M line 21: QUIT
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
