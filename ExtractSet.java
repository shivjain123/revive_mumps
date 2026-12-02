public class ExtractSet {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET s="abcde"
            loc.set("s", "abcde");
            // M line 2: SET $EXTRACT(s,2)="X"
            loc.set("s", MValue.setExtract(loc.getOr("s", ""), "2", "X"));
            // M line 3: WRITE s,!
            System.out.print(loc.get("s"));
            System.out.println();
            // M line 4: SET $E(s,7)="Z"
            loc.set("s", MValue.setExtract(loc.getOr("s", ""), "7", "Z"));
            // M line 5: WRITE s,"|",$LENGTH(s),!
            System.out.print(loc.get("s"));
            System.out.print("|");
            System.out.print(MValue.length(loc.get("s")));
            System.out.println();
            // M line 6: SET $E(s,1)=""
            loc.set("s", MValue.setExtract(loc.getOr("s", ""), "1", ""));
            // M line 7: WRITE s,!
            System.out.print(loc.get("s"));
            System.out.println();
            // M line 8: SET m=493
            loc.set("m", "493");
            // M line 9: SET o="    "
            loc.set("o", "    ");
            // M line 10: FOR i=1:1:4 SET $E(o,5-i)=m#8,m=m\8
            {
                String _step1 = "1";
                String _end1 = "4";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                    loc.set("o", MValue.setExtract(loc.getOr("o", ""), MValue.sub("5", loc.get("i")), MValue.mod(loc.get("m"), "8")));
                    loc.set("m", MValue.idiv(loc.get("m"), "8"));
                    loc.set("i", MValue.add(loc.get("i"), _step1));
                }
            }
            // M line 11: WRITE o,!
            System.out.print(loc.get("o"));
            System.out.println();
            // M line 12: SET b=""
            loc.set("b", "");
            // M line 13: SET n=258
            loc.set("n", "258");
            // M line 14: FOR i=2:-1:1 SET $ZE(b,i)=$ZCH(n#256),n=n\256
            {
                String _step2 = "-1";
                String _end2 = "1";
                loc.set("i", "2");
                while (MValue.inRange(loc.get("i"), _step2, _end2)) {
                    loc.set("b", MValue.setExtract(loc.getOr("b", ""), loc.get("i"), MValue.zchar(MValue.mod(loc.get("n"), "256"))));
                    loc.set("n", MValue.idiv(loc.get("n"), "256"));
                    loc.set("i", MValue.add(loc.get("i"), _step2));
                }
            }
            // M line 15: WRITE $LENGTH(b)," ",$ASCII(b,1)," ",$ASCII(b,2),!
            System.out.print(MValue.length(loc.get("b")));
            System.out.print(" ");
            System.out.print(MValue.ascii(loc.get("b"), "1"));
            System.out.print(" ");
            System.out.print(MValue.ascii(loc.get("b"), "2"));
            System.out.println();
            // M line 16: WRITE $ASCII($ZCH(0)_"x"),!
            System.out.print(MValue.ascii(MValue.concat(MValue.zchar("0"), "x")));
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
