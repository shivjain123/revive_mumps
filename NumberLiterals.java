public class NumberLiterals {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: WRITE 007,!
            System.out.print("7");
            System.out.println();
            // M line 2: WRITE 1.50,!
            System.out.print("1.5");
            System.out.println();
            // M line 3: WRITE 0.5,!
            System.out.print(".5");
            System.out.println();
            // M line 4: WRITE .5,!
            System.out.print(".5");
            System.out.println();
            // M line 5: WRITE -0,!
            System.out.print("0");
            System.out.println();
            // M line 6: WRITE "007",!
            System.out.print("007");
            System.out.println();
            // M line 7: WRITE 007=7,!
            System.out.print(MValue.eq("7", "7"));
            System.out.println();
            // M line 8: WRITE "007"=7,!
            System.out.print(MValue.eq("007", "7"));
            System.out.println();
            // M line 9: SET a(007)="x"
            loc.set(MTree.key("a", "7"), "x");
            // M line 10: WRITE a(7),!
            System.out.print(loc.get(MTree.key("a", "7")));
            System.out.println();
            // M line 11: WRITE 0100000,!
            System.out.print("100000");
            System.out.println();
            // M line 12: WRITE 1000,!
            System.out.print("1000");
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
