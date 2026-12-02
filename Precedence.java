public class Precedence {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start() {
        loc.pushFrame();
        try {
            // M line 1: SET x=2+3*4
            loc.set("x", MValue.mul(MValue.add("2", "3"), "4"));
            // M line 2: WRITE x,!
            System.out.print(loc.get("x"));
            System.out.println();
            // M line 3: WRITE 10-2-3,!
            System.out.print(MValue.sub(MValue.sub("10", "2"), "3"));
            System.out.println();
            // M line 4: WRITE 7/2,!
            System.out.print(MValue.div("7", "2"));
            System.out.println();
            // M line 5: WRITE "5"+3,!
            System.out.print(MValue.add("5", "3"));
            System.out.println();
            return "";
        } finally {
            loc.popFrame();
        }
    }

    public static void main(String[] args) {
        L__start();
    }
}
