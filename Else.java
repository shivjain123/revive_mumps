public class Else {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET x=5
            loc.set("x", "5");
            // M line 2: IF x>3 WRITE "big",!
            MValue.test = MValue.truth(MValue.gt(loc.get("x"), "3"));
            if (MValue.test) {
                System.out.print("big");
                System.out.println();
            }
            // M line 3: ELSE  WRITE "small",!
            if (!MValue.test) {
                System.out.print("small");
                System.out.println();
            }
            // M line 4: IF x>9 WRITE "huge",!
            MValue.test = MValue.truth(MValue.gt(loc.get("x"), "9"));
            if (MValue.test) {
                System.out.print("huge");
                System.out.println();
            }
            // M line 5: ELSE  WRITE "not huge",!
            if (!MValue.test) {
                System.out.print("not huge");
                System.out.println();
            }
            // M line 6: IF x=5 DO
            MValue.test = MValue.truth(MValue.eq(loc.get("x"), "5"));
            if (MValue.test) {
                _blk1: {
                    boolean _tst1 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 7: IF x>100 WRITE "never",!
                        MValue.test = MValue.truth(MValue.gt(loc.get("x"), "100"));
                        if (MValue.test) {
                            System.out.print("never");
                            System.out.println();
                        }
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst1;
                    }
                }
            }
            // M line 8: ELSE  WRITE "else after block",!
            if (!MValue.test) {
                System.out.print("else after block");
                System.out.println();
            }
            // M line 9: DO sub
            L_sub(false);
            // M line 10: ELSE  WRITE "else after call",!
            if (!MValue.test) {
                System.out.print("else after call");
                System.out.println();
            }
            // M line 11: WRITE "done",!
            System.out.print("done");
            System.out.println();
            // M line 12: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_sub(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 14: IF 0 WRITE "no",!
            MValue.test = MValue.truth("0");
            if (MValue.test) {
                System.out.print("no");
                System.out.println();
            }
            // M line 15: QUIT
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
