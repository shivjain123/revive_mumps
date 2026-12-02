public class Builtins {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET s="hello world"
            loc.set("s", "hello world");
            // M line 2: WRITE $LENGTH(s),!
            System.out.print(MValue.length(loc.get("s")));
            System.out.println();
            // M line 3: WRITE $EXTRACT(s,1,5),"|",$EXTRACT(s,7),"|",$E(s),!
            System.out.print(MValue.extract(loc.get("s"), "1", "5"));
            System.out.print("|");
            System.out.print(MValue.extract(loc.get("s"), "7"));
            System.out.print("|");
            System.out.print(MValue.extract(loc.get("s")));
            System.out.println();
            // M line 4: WRITE $PIECE("a,b,c",",",2),"|",$P("a,b,c",",",2,3),!
            System.out.print(MValue.piece("a,b,c", ",", "2"));
            System.out.print("|");
            System.out.print(MValue.piece("a,b,c", ",", "2", "3"));
            System.out.println();
            // M line 5: WRITE $LENGTH("a,b,c",","),!
            System.out.print(MValue.pieces("a,b,c", ","));
            System.out.println();
            // M line 6: WRITE $GET(nothing),"|",$G(nothing,"default"),!
            System.out.print(loc.getOr("nothing", ""));
            System.out.print("|");
            System.out.print(loc.getOr("nothing", "default"));
            System.out.println();
            // M line 7: SET x=5
            loc.set("x", "5");
            // M line 8: WRITE $GET(x),!
            System.out.print(loc.getOr("x", ""));
            System.out.println();
            // M line 9: WRITE $SELECT(x>9:"big",x>3:"medium",1:"small"),!
            System.out.print((MValue.truth(MValue.gt(loc.get("x"), "9")) ? "big" : MValue.truth(MValue.gt(loc.get("x"), "3")) ? "medium" : MValue.truth("1") ? "small" : MValue.selectNone()));
            System.out.println();
            // M line 10: WRITE $ASCII("A"),"|",$CHAR(72,105),!
            System.out.print(MValue.ascii("A"));
            System.out.print("|");
            System.out.print(MValue.chr("72", "105"));
            System.out.println();
            // M line 11: SET t(1)="a",t(5)="b",t("z")="c"
            loc.set(MTree.key("t", "1"), "a");
            loc.set(MTree.key("t", "5"), "b");
            loc.set(MTree.key("t", "z"), "c");
            // M line 12: SET k=""
            loc.set("k", "");
            // M line 13: FOR  SET k=$ORDER(t(k)) QUIT:k=""  WRITE k," "
            while (true) {
                loc.set("k", loc.order(MTree.key("t", loc.get("k"))));
                if (MValue.truth(MValue.eq(loc.get("k"), ""))) {
                    break;
                }
                System.out.print(loc.get("k"));
                System.out.print(" ");
            }
            // M line 14: WRITE !
            System.out.println();
            // M line 15: WRITE $LENGTH(""),!
            System.out.print(MValue.length(""));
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
