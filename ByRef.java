public class ByRef {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET a="start"
            loc.set("a", "start");
            // M line 2: DO change(.a)
            L_change(false, loc.ref("a"));
            // M line 3: WRITE a,!
            System.out.print(loc.get("a"));
            System.out.println();
            // M line 4: DO keep(a)
            L_keep(false, loc.get("a"));
            // M line 5: WRITE a,!
            System.out.print(loc.get("a"));
            System.out.println();
            // M line 6: SET t(1)="x",t(2)="y"
            loc.set(MTree.key("t", "1"), "x");
            loc.set(MTree.key("t", "2"), "y");
            // M line 7: DO fill(.t)
            L_fill(false, loc.ref("t"));
            // M line 8: WRITE $GET(t(1)),t(2),t(3),!
            System.out.print(loc.getOr(MTree.key("t", "1"), ""));
            System.out.print(loc.get(MTree.key("t", "2")));
            System.out.print(loc.get(MTree.key("t", "3")));
            System.out.println();
            // M line 9: SET n(5)="five"
            loc.set(MTree.key("n", "5"), "five");
            // M line 10: SET d=n(5)
            loc.set("d", loc.get(MTree.key("n", "5")));
            // M line 11: DO deep(.d)
            L_deep(false, loc.ref("d"));
            // M line 12: SET n(5)=d,n(5,"k")=d("k")
            loc.set(MTree.key("n", "5"), loc.get("d"));
            loc.set(MTree.key("n", "5", "k"), loc.get(MTree.key("d", "k")));
            // M line 13: WRITE n(5),"|",n(5,"k"),!
            System.out.print(loc.get(MTree.key("n", "5")));
            System.out.print("|");
            System.out.print(loc.get(MTree.key("n", "5", "k")));
            System.out.println();
            // M line 14: DO twice(.a)
            L_twice(false, loc.ref("a"));
            // M line 15: WRITE a,!
            System.out.print(loc.get("a"));
            System.out.println();
            // M line 16: QUIT
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_change(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("v", _a0);
            // M line 17: SET v="changed" QUIT
            loc.set("v", "changed");
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_keep(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("v", _a0);
            // M line 18: SET v="lost" QUIT
            loc.set("v", "lost");
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_fill(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("arr", _a0);
            // M line 19: SET arr(3)="z" KILL arr(1) QUIT
            loc.set(MTree.key("arr", "3"), "z");
            loc.kill(MTree.key("arr", "1"));
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_deep(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("r", _a0);
            // M line 20: SET r="deeper",r("k")="kid" QUIT
            loc.set("r", "deeper");
            loc.set(MTree.key("r", "k"), "kid");
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_bang(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("v", _a0);
            // M line 21: SET v=v_"!" QUIT
            loc.set("v", MValue.concat(loc.get("v"), "!"));
            return "";
        } finally {
            loc.popFrame();
            MValue.test = _tst;
        }
    }

    static String L_twice(boolean _wv, String _a0) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            loc.bindParam("p", _a0);
            // M line 22: DO bang(.p) DO bang(.p) QUIT
            L_bang(false, loc.ref("p"));
            L_bang(false, loc.ref("p"));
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
