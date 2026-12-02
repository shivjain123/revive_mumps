public class Loops {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: FOR i=1:1:3 WRITE "Row ",i,!
            {
                String _step1 = "1";
                String _end1 = "3";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                    System.out.print("Row ");
                    System.out.print(loc.get("i"));
                    System.out.println();
                    loc.set("i", MValue.add(loc.get("i"), _step1));
                }
            }
            // M line 2: SET total=0
            loc.set("total", "0");
            // M line 3: FOR n=1:1:4 SET total=total+n
            {
                String _step2 = "1";
                String _end2 = "4";
                loc.set("n", "1");
                while (MValue.inRange(loc.get("n"), _step2, _end2)) {
                    loc.set("total", MValue.add(loc.get("total"), loc.get("n")));
                    loc.set("n", MValue.add(loc.get("n"), _step2));
                }
            }
            // M line 4: WRITE "Total: ",total,!
            System.out.print("Total: ");
            System.out.print(loc.get("total"));
            System.out.println();
            // M line 5: FOR c=3:-1:1 WRITE c," "
            {
                String _step3 = "-1";
                String _end3 = "1";
                loc.set("c", "3");
                while (MValue.inRange(loc.get("c"), _step3, _end3)) {
                    System.out.print(loc.get("c"));
                    System.out.print(" ");
                    loc.set("c", MValue.add(loc.get("c"), _step3));
                }
            }
            // M line 6: WRITE "liftoff",!
            System.out.print("liftoff");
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
