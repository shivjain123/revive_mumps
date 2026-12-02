public class DotBlocks {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET total=0
            loc.set("total", "0");
            // M line 2: FOR i=1:1:5 DO
            {
                String _step1 = "1";
                String _end1 = "5";
                loc.set("i", "1");
                while (MValue.inRange(loc.get("i"), _step1, _end1)) {
                    _blk1: {
                        boolean _tst1 = MValue.test;
                        loc.pushFrame();
                        try {
                            // M line 3: IF i=2 QUIT
                            MValue.test = MValue.truth(MValue.eq(loc.get("i"), "2"));
                            if (MValue.test) {
                                break _blk1;
                            }
                            // M line 4: SET total=total+i
                            loc.set("total", MValue.add(loc.get("total"), loc.get("i")));
                        } finally {
                            loc.popFrame();
                            MValue.test = _tst1;
                        }
                    }
                    loc.set("i", MValue.add(loc.get("i"), _step1));
                }
            }
            // M line 5: WRITE "total: ",total,!
            System.out.print("total: ");
            System.out.print(loc.get("total"));
            System.out.println();
            // M line 6: SET n=0
            loc.set("n", "0");
            // M line 7: FOR  SET n=n+1 QUIT:n>3
            while (true) {
                loc.set("n", MValue.add(loc.get("n"), "1"));
                if (MValue.truth(MValue.gt(loc.get("n"), "3"))) {
                    break;
                }
            }
            // M line 8: WRITE "n: ",n,!
            System.out.print("n: ");
            System.out.print(loc.get("n"));
            System.out.println();
            // M line 9: IF total>10 DO
            MValue.test = MValue.truth(MValue.gt(loc.get("total"), "10"));
            if (MValue.test) {
                _blk2: {
                    boolean _tst2 = MValue.test;
                    loc.pushFrame();
                    try {
                        // M line 10: WRITE "big",!
                        System.out.print("big");
                        System.out.println();
                        // M line 11: DO inner
                        L_inner(false);
                    } finally {
                        loc.popFrame();
                        MValue.test = _tst2;
                    }
                }
            }
            // M line 12: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_inner(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 14: WRITE "in inner",!
            System.out.print("in inner");
            System.out.println();
            // M line 15: QUIT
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
