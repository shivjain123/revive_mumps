public class Arrays {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET i=2
            loc.set("i", "2");
            // M line 2: SET a(1)=10,a(2)=20,a(i+1)=30
            loc.set(MTree.key("a", "1"), "10");
            loc.set(MTree.key("a", "2"), "20");
            loc.set(MTree.key("a", MValue.add(loc.get("i"), "1")), "30");
            // M line 3: WRITE a(1)," ",a(2)," ",a(3),!
            System.out.print(loc.get(MTree.key("a", "1")));
            System.out.print(" ");
            System.out.print(loc.get(MTree.key("a", "2")));
            System.out.print(" ");
            System.out.print(loc.get(MTree.key("a", "3")));
            System.out.println();
            // M line 4: SET b(1,"x")=5
            loc.set(MTree.key("b", "1", "x"), "5");
            // M line 5: SET k="x"
            loc.set("k", "x");
            // M line 6: WRITE b(1,k),!
            System.out.print(loc.get(MTree.key("b", "1", loc.get("k"))));
            System.out.println();
            // M line 7: SET d("1")="same"
            loc.set(MTree.key("d", "1"), "same");
            // M line 8: WRITE d(1),!
            System.out.print(loc.get(MTree.key("d", "1")));
            System.out.println();
            // M line 9: SET ^T(i*5)="ten"
            db.set(MTree.key("^T", MValue.mul(loc.get("i"), "5")), "ten");
            // M line 10: WRITE ^T(10),!
            System.out.print(db.get(MTree.key("^T", "10")));
            System.out.println();
            // M line 11: SET n=a(i)+a(i+1)
            loc.set("n", MValue.add(loc.get(MTree.key("a", loc.get("i"))), loc.get(MTree.key("a", MValue.add(loc.get("i"), "1")))));
            // M line 12: WRITE n,!
            System.out.print(loc.get("n"));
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
