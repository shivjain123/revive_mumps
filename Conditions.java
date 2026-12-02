public class Conditions {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET a=5,b=10
            loc.set("a", "5");
            loc.set("b", "10");
            // M line 2: WRITE 2+3*4,!
            System.out.print(MValue.mul(MValue.add("2", "3"), "4"));
            System.out.println();
            // M line 3: WRITE a<b,!
            System.out.print(MValue.lt(loc.get("a"), loc.get("b")));
            System.out.println();
            // M line 4: WRITE a>b,!
            System.out.print(MValue.gt(loc.get("a"), loc.get("b")));
            System.out.println();
            // M line 5: WRITE a'=b,!
            System.out.print(MValue.not(MValue.eq(loc.get("a"), loc.get("b"))));
            System.out.println();
            // M line 6: WRITE 1+1=2,!
            System.out.print(MValue.eq(MValue.add("1", "1"), "2"));
            System.out.println();
            // M line 7: WRITE 5>3>1,!
            System.out.print(MValue.gt(MValue.gt("5", "3"), "1"));
            System.out.println();
            // M line 8: WRITE 7\2," ",7#2," ",-7#3,!
            System.out.print(MValue.idiv("7", "2"));
            System.out.print(" ");
            System.out.print(MValue.mod("7", "2"));
            System.out.print(" ");
            System.out.print(MValue.mod("-7", "3"));
            System.out.println();
            // M line 9: WRITE "ab"_"cd"_a,!
            System.out.print(MValue.concat(MValue.concat("ab", "cd"), loc.get("a")));
            System.out.println();
            // M line 10: WRITE 1/2,!
            System.out.print(MValue.div("1", "2"));
            System.out.println();
            // M line 11: IF a<b,b>9 WRITE "both",!
            MValue.test = MValue.truth(MValue.lt(loc.get("a"), loc.get("b"))) && MValue.truth(MValue.gt(loc.get("b"), "9"));
            if (MValue.test) {
                System.out.print("both");
                System.out.println();
            }
            // M line 12: IF a>b!(b>9) WRITE "or",!
            MValue.test = MValue.truth(MValue.or(MValue.gt(loc.get("a"), loc.get("b")), MValue.gt(loc.get("b"), "9")));
            if (MValue.test) {
                System.out.print("or");
                System.out.println();
            }
            // M line 13: WRITE:a<b "post yes",!
            if (MValue.truth(MValue.lt(loc.get("a"), loc.get("b")))) {
                System.out.print("post yes");
                System.out.println();
            }
            // M line 14: WRITE:a>b "post no",!
            if (MValue.truth(MValue.gt(loc.get("a"), loc.get("b")))) {
                System.out.print("post no");
                System.out.println();
            }
            // M line 15: SET z=0
            loc.set("z", "0");
            // M line 16: SET:a=5 z=1
            if (MValue.truth(MValue.eq(loc.get("a"), "5"))) {
                loc.set("z", "1");
            }
            // M line 17: WRITE z,!
            System.out.print(loc.get("z"));
            System.out.println();
            // M line 18: WRITE '0,'1,!
            System.out.print(MValue.not("0"));
            System.out.print(MValue.not("1"));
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
