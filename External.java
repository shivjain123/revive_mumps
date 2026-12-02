public class External {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: WRITE $&posix.time()>1700000000,!
            System.out.print(MValue.gt(Posix.call(loc, "time"), "1700000000"));
            System.out.println();
            // M line 2: SET t=$&posix.time()
            loc.set("t", Posix.call(loc, "time"));
            // M line 3: WRITE t>0,!
            System.out.print(MValue.gt(loc.get("t"), "0"));
            System.out.println();
            // M line 4: SET a=$&posix.time()
            loc.set("a", Posix.call(loc, "time"));
            // M line 5: HANG 1
            Terminal.hang("1");
            // M line 6: SET b=$&posix.time()
            loc.set("b", Posix.call(loc, "time"));
            // M line 7: WRITE b-a>0,!
            System.out.print(MValue.gt(MValue.sub(loc.get("b"), loc.get("a")), "0"));
            System.out.println();
            // M line 8: WRITE 1&1,!
            System.out.print(MValue.and("1", "1"));
            System.out.println();
            // M line 9: DO &posix.nothere(.x,5)
            Posix.call(loc, "nothere", loc.ref("x"), "5");
            // M line 10: WRITE "not reached",!
            System.out.print("not reached");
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
