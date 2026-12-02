public class ZbitZmessage {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: WRITE $LENGTH($$zbit(5,4)),!
            System.out.print(MValue.length(L_zbit(true, "5", "4")));
            System.out.println();
            // M line 2: SET a=$$zbit(12,4),b=$$zbit(10,4)
            loc.set("a", L_zbit(true, "12", "4"));
            loc.set("b", L_zbit(true, "10", "4"));
            // M line 3: WRITE $ASCII($ZBITAND(a,b),5),!
            System.out.print(MValue.ascii(MValue.zbitand(loc.get("a"), loc.get("b")), "5"));
            System.out.println();
            // M line 4: WRITE $ZBITAND(a,b)=$$zbit(8,4),!
            System.out.print(MValue.eq(MValue.zbitand(loc.get("a"), loc.get("b")), L_zbit(true, "8", "4")));
            System.out.println();
            // M line 5: WRITE $ZBITAND(a,a)=a,!
            System.out.print(MValue.eq(MValue.zbitand(loc.get("a"), loc.get("a")), loc.get("a")));
            System.out.println();
            // M line 6: WRITE $ZBITAND(a,$$zbit(3,4))=$$zbit(0,4),!
            System.out.print(MValue.eq(MValue.zbitand(loc.get("a"), L_zbit(true, "3", "4")), L_zbit(true, "0", "4")));
            System.out.println();
            // M line 7: WRITE $ZM(2),!
            System.out.print(MValue.zmessage("2"));
            System.out.println();
            // M line 8: WRITE $ZM(13),!
            System.out.print(MValue.zmessage("13"));
            System.out.println();
            // M line 9: WRITE $ZM(9999),!
            System.out.print(MValue.zmessage("9999"));
            System.out.println();
            // M line 10: WRITE $ZBITAND(a,"xy"),!
            System.out.print(MValue.zbitand(loc.get("a"), "xy"));
            System.out.println();
            // M line 11: WRITE "not reached",!
            System.out.print("not reached");
            System.out.println();
            // M line 12: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_zbit(boolean _wv, String _a0, String _a1) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("n", _a0);
            loc.bindParam("l", _a1);
            // M line 14: NEW i,b
            loc.newVar("i");
            loc.newVar("b");
            // M line 15: FOR i=l:-1:1 SET $ZE(b,i)=$ZCH(n#256),n=n\256
            {
                String _step1 = "-1";
                String _end1 = "1";
                loc.set("i", loc.get("l"));
                while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                    loc.set("b", MValue.setExtract(loc.getOr("b", ""), loc.get("i"), MValue.zchar(MValue.mod(loc.get("n"), "256"))));
                    loc.set("n", MValue.idiv(loc.get("n"), "256"));
                    loc.set("i", MValue.add(loc.get("i"), _step1));
                }
            }
            // M line 16: QUIT $ZCH(0)_b
            return MValue.concat(MValue.zchar("0"), loc.get("b"));
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    public static void main(String[] args) {
        L__start(false);
    }
}
