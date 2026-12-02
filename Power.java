public class Power {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: WRITE 2**3,!
            System.out.print(MValue.pow("2", "3"));
            System.out.println();
            // M line 2: WRITE 2**10,!
            System.out.print(MValue.pow("2", "10"));
            System.out.println();
            // M line 3: WRITE 2**-1,!
            System.out.print(MValue.pow("2", "-1"));
            System.out.println();
            // M line 4: WRITE 4**0.5,!
            System.out.print(MValue.pow("4", ".5"));
            System.out.println();
            // M line 5: WRITE 2+3**2,!
            System.out.print(MValue.pow(MValue.add("2", "3"), "2"));
            System.out.println();
            // M line 6: WRITE 2**3**2,!
            System.out.print(MValue.pow(MValue.pow("2", "3"), "2"));
            System.out.println();
            // M line 7: WRITE -2**2,!
            System.out.print(MValue.pow("-2", "2"));
            System.out.println();
            // M line 8: WRITE 0.85**2*100,!
            System.out.print(MValue.mul(MValue.pow(".85", "2"), "100"));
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
