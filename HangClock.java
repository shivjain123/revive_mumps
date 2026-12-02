public class HangClock {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: WRITE $P($H,",",1)>67000,!
            System.out.print(MValue.gt(MValue.piece(MValue.horolog(), ",", "1"), "67000"));
            System.out.println();
            // M line 2: WRITE $P($H,",",2)'<0,!
            System.out.print(MValue.not(MValue.lt(MValue.piece(MValue.horolog(), ",", "2"), "0")));
            System.out.println();
            // M line 3: SET a=$P($H,",",2)
            loc.set("a", MValue.piece(MValue.horolog(), ",", "2"));
            // M line 4: HANG 1
            Terminal.hang("1");
            // M line 5: SET b=$P($H,",",2)
            loc.set("b", MValue.piece(MValue.horolog(), ",", "2"));
            // M line 6: WRITE b>a,!
            System.out.print(MValue.gt(loc.get("b"), loc.get("a")));
            System.out.println();
            // M line 7: IF 1
            MValue.test = MValue.truth("1");
            // M line 8: WRITE $TEST,!
            System.out.print((MValue.test ? "1" : "0"));
            System.out.println();
            // M line 9: IF 0
            MValue.test = MValue.truth("0");
            // M line 10: WRITE $T,!
            System.out.print((MValue.test ? "1" : "0"));
            System.out.println();
            // M line 11: HANG 0
            Terminal.hang("0");
            // M line 12: WRITE "ok",!
            System.out.print("ok");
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
