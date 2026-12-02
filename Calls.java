public class Calls {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start() {
        loc.pushFrame();
        try {
            // M line 1: SET total=0
            loc.set("total", "0");
            // M line 2: DO addten
            L_addten();
            // M line 3: DO addten
            L_addten();
            // M line 4: WRITE "Total: ",total,!
            System.out.print("Total: ");
            System.out.print(loc.get("total"));
            System.out.println();
            // M line 5: FOR i=1:1:10 IF i>3 QUIT
            {
                String _step1 = "1";
                String _end1 = "10";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                    if (MValue.truth(MValue.gt(loc.get("i"), "3"))) {
                        break;
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step1));
                }
            }
            // M line 6: WRITE "Stopped at ",i,!
            System.out.print("Stopped at ");
            System.out.print(loc.get("i"));
            System.out.println();
            // M line 7: QUIT
            return "";
        } finally {
            loc.popFrame();
        }
    }

    static String L_addten() {
        loc.pushFrame();
        try {
            // M line 9: SET total=total+10
            loc.set("total", MValue.add(loc.get("total"), "10"));
            // M line 10: QUIT
            return "";
        } finally {
            loc.popFrame();
        }
    }

    public static void main(String[] args) {
        L__start();
    }
}
