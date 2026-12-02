public class Screen {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: USE $P:noecho
            Terminal.echo(false);
            // M line 2: USE $P:(x=5:y=2)
            Terminal.moveTo("5", "2");
            // M line 3: WRITE "AB"
            System.out.print("AB");
            // M line 4: USE $P:clearscreen
            Terminal.clearScreen();
            // M line 5: SET c=1
            loc.set("c", "1");
            // M line 6: USE:c $P:escape
            if (MValue.truth(loc.get("c"))) {
                Terminal.escape(true);
            }
            // M line 7: USE $PRINCIPAL:echo
            Terminal.echo(true);
            // M line 8: WRITE "done",!
            System.out.print("done");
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
