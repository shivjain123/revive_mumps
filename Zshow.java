public class Zshow {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: ZSHOW "D":x
            loc.kill(MTree.key("x", "D"));
            loc.set(MTree.key("x", "D", "1"), Terminal.zshowDevice());
            // M line 2: SET i=""
            loc.set("i", "");
            // M line 3: FOR  SET i=$ORDER(x("D",i)) QUIT:i=""  DO:(x("D",i)["OPEN")
            while (true) {
                loc.set("i", loc.order(MTree.key("x", "D", loc.get("i"))));
                if (MValue.truth(MValue.eq(loc.get("i"), ""))) {
                    break;
                }
                if (MValue.truth(MValue.contains(loc.get(MTree.key("x", "D", loc.get("i"))), "OPEN"))) {
                    _blk1: {
                        boolean _tst1 = MValue.test;
                        loc.pushFrame();
                        try {
                            // M line 4: WRITE "found ",$PIECE($PIECE(x("D",i),"WIDTH=",2)," ",1),"x",$PIECE($PIECE(x("D",i),"LENG=",2)," ",1),!
                            System.out.print("found ");
                            System.out.print(MValue.piece(MValue.piece(loc.get(MTree.key("x", "D", loc.get("i"))), "WIDTH=", "2"), " ", "1"));
                            System.out.print("x");
                            System.out.print(MValue.piece(MValue.piece(loc.get(MTree.key("x", "D", loc.get("i"))), "LENG=", "2"), " ", "1"));
                            System.out.println();
                        } finally {
                            loc.popFrame();
                            MValue.test = _tst1;
                        }
                    }
                }
            }
            // M line 5: WRITE "ab"["b"," ","ab"["z"," ","ab"'["z"," ","ab"[""
            System.out.print(MValue.contains("ab", "b"));
            System.out.print(" ");
            System.out.print(MValue.contains("ab", "z"));
            System.out.print(" ");
            System.out.print(MValue.not(MValue.contains("ab", "z")));
            System.out.print(" ");
            System.out.print(MValue.contains("ab", ""));
            // M line 6: WRITE !,$PRINCIPAL,!
            System.out.println();
            System.out.print(Terminal.principal());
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
