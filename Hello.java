public class Hello {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start() {
        loc.pushFrame();
        try {
            // M line 1: SET ^PATIENT(1,"name")="Asha"
            db.set(MTree.key("^PATIENT", "1", "name"), "Asha");
            // M line 2: SET ^PATIENT(1,"age")=34
            db.set(MTree.key("^PATIENT", "1", "age"), "34");
            // M line 3: WRITE "Name: ",^PATIENT(1,"name"),!
            System.out.print("Name: ");
            System.out.print(db.get(MTree.key("^PATIENT", "1", "name")));
            System.out.println();
            // M line 4: IF ^PATIENT(1,"age")>30 WRITE "Over 30",!
            if (MValue.truth(MValue.gt(db.get(MTree.key("^PATIENT", "1", "age")), "30"))) {
                System.out.print("Over 30");
                System.out.println();
            }
            return "";
        } finally {
            loc.popFrame();
        }
    }

    public static void main(String[] args) {
        L__start();
    }
}
