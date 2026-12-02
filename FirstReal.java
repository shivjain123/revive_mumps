public class FirstReal {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start() {
        loc.pushFrame();
        try {
            // M line 1: SET name="Asha"
            loc.set("name", "Asha");
            // M line 2: SET age=34
            loc.set("age", "34");
            // M line 3: SET ^PATIENT(2,"name")=name
            db.set(MTree.key("^PATIENT", "2", "name"), loc.get("name"));
            // M line 4: WRITE "Hello, ",name,!
            System.out.print("Hello, ");
            System.out.print(loc.get("name"));
            System.out.println();
            // M line 5: IF age>30 WRITE "Over 30",!
            if (MValue.truth(MValue.gt(loc.get("age"), "30"))) {
                System.out.print("Over 30");
                System.out.println();
            }
            // M line 6: WRITE age+1,!
            System.out.print(MValue.add(loc.get("age"), "1"));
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
