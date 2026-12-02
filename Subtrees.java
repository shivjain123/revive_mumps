public class Subtrees {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start() {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET a(1)="one",a(1,1)="child",a(2)="two"
            loc.set(MTree.key("a", "1"), "one");
            loc.set(MTree.key("a", "1", "1"), "child");
            loc.set(MTree.key("a", "2"), "two");
            // M line 2: KILL a(1)
            loc.kill(MTree.key("a", "1"));
            // M line 3: WRITE $GET(a(1)),"|",$GET(a(1,1)),"|",a(2),!
            System.out.print(loc.getOr(MTree.key("a", "1"), ""));
            System.out.print("|");
            System.out.print(loc.getOr(MTree.key("a", "1", "1"), ""));
            System.out.print("|");
            System.out.print(loc.get(MTree.key("a", "2")));
            System.out.println();
            // M line 4: SET b(1)="x",b(1,"k")="sub",b(2)="y"
            loc.set(MTree.key("b", "1"), "x");
            loc.set(MTree.key("b", "1", "k"), "sub");
            loc.set(MTree.key("b", "2"), "y");
            // M line 5: MERGE c(5)=b(1)
            loc.merge(MTree.key("c", "5"), MTree.key("b", "1"));
            // M line 6: WRITE c(5),"|",c(5,"k"),!
            System.out.print(loc.get(MTree.key("c", "5")));
            System.out.print("|");
            System.out.print(loc.get(MTree.key("c", "5", "k")));
            System.out.println();
            // M line 7: MERGE c(5)=b(2)
            loc.merge(MTree.key("c", "5"), MTree.key("b", "2"));
            // M line 8: WRITE c(5),"|",c(5,"k"),!
            System.out.print(loc.get(MTree.key("c", "5")));
            System.out.print("|");
            System.out.print(loc.get(MTree.key("c", "5", "k")));
            System.out.println();
            // M line 9: SET n(1,1)="A",n(2,1)="B",n(3,1)="C"
            loc.set(MTree.key("n", "1", "1"), "A");
            loc.set(MTree.key("n", "2", "1"), "B");
            loc.set(MTree.key("n", "3", "1"), "C");
            // M line 10: FOR i=3:-1:2 KILL n(i) MERGE n(i)=n(i-1)
            {
                String _step1 = "-1";
                String _end1 = "2";
                loc.set("i", "3");
                while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                    loc.kill(MTree.key("n", loc.get("i")));
                    loc.merge(MTree.key("n", loc.get("i")), MTree.key("n", MValue.sub(loc.get("i"), "1")));
                    loc.set("i", MValue.add(loc.get("i"), _step1));
                }
            }
            // M line 11: WRITE n(1,1),n(2,1),n(3,1),!
            System.out.print(loc.get(MTree.key("n", "1", "1")));
            System.out.print(loc.get(MTree.key("n", "2", "1")));
            System.out.print(loc.get(MTree.key("n", "3", "1")));
            System.out.println();
            // M line 12: KILL n(1)
            loc.kill(MTree.key("n", "1"));
            // M line 13: MERGE n(2)=n(1)
            loc.merge(MTree.key("n", "2"), MTree.key("n", "1"));
            // M line 14: WRITE n(2,1),!
            System.out.print(loc.get(MTree.key("n", "2", "1")));
            System.out.println();
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    public static void main(String[] args) {
        L__start();
    }
}
