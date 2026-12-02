public class SeveralCommands {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static void L__start() {
        loc.pushFrame();
        try {
            loc.set("a", "1");
            loc.set("b", "2");
            System.out.print("a+b=");
            System.out.print(MValue.add(loc.get("a"), loc.get("b")));
            System.out.println();
            if (loc.get("a").equals("1")) {
                System.out.print("one");
                System.out.print(" yes");
                System.out.println();
            }
            if (loc.get("a").equals("2")) {
                System.out.print("never");
                System.out.println();
            }
            {
                String _step1 = "1";
                String _end1 = "3";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                    System.out.print(loc.get("i"));
                    System.out.print(" ");
                    System.out.print("x ");
                    loc.set("i", MValue.add(loc.get("i"), _step1));
                }
            }
            System.out.println();
            loc.newVar("q");
            loc.set("q", "5");
            return;
        } finally {
            loc.popFrame();
        }
    }

    public static void main(String[] args) {
        L__start();
    }
}
