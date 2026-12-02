public class ForLists {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: FOR x="a","b","c" WRITE x," "
            for (String _val1 : new String[] { "a", "b", "c" }) {
                loc.set("x", _val1);
                System.out.print(loc.get("x"));
                System.out.print(" ");
            }
            // M line 2: WRITE !
            System.out.println();
            // M line 3: FOR n=3,7,11 WRITE n," "
            for (String _val2 : new String[] { "3", "7", "11" }) {
                loc.set("n", _val2);
                System.out.print(loc.get("n"));
                System.out.print(" ");
            }
            // M line 4: WRITE !
            System.out.println();
            // M line 5: FOR w="stop","go","never" WRITE w," " QUIT:w="go"
            for (String _val3 : new String[] { "stop", "go", "never" }) {
                loc.set("w", _val3);
                System.out.print(loc.get("w"));
                System.out.print(" ");
                if (MValue.truth(MValue.eq(loc.get("w"), "go"))) {
                    break;
                }
            }
            // M line 6: WRITE !
            System.out.println();
            // M line 7: WRITE x,!
            System.out.print(loc.get("x"));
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
