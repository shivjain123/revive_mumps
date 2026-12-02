public class Patterns {
    static MTree db = new MTree();
    static MTree loc = new MTree();

    static String L__start(boolean _wv) {
        boolean _tst = MValue.test;
        loc.pushFrame();
        try {
            // M line 1: SET a="123",b="abc",c="Ab1",p="555-1234",e=""
            loc.set("a", "123");
            loc.set("b", "abc");
            loc.set("c", "Ab1");
            loc.set("p", "555-1234");
            loc.set("e", "");
            // M line 2: WRITE a?1N.N,b?1N.N,!
            System.out.print(MValue.matches(loc.get("a"), "(?s)(?:[0-9]){1}(?:[0-9]){0,}"));
            System.out.print(MValue.matches(loc.get("b"), "(?s)(?:[0-9]){1}(?:[0-9]){0,}"));
            System.out.println();
            // M line 3: WRITE p?3N1"-"4N,!
            System.out.print(MValue.matches(loc.get("p"), "(?s)(?:[0-9]){3}(?:\\Q-\\E){1}(?:[0-9]){4}"));
            System.out.println();
            // M line 4: WRITE c?1U1L1N,c?3AN,!
            System.out.print(MValue.matches(loc.get("c"), "(?s)(?:[A-Z]){1}(?:[a-z]){1}(?:[0-9]){1}"));
            System.out.print(MValue.matches(loc.get("c"), "(?s)(?:[A-Za-z0-9]){3}"));
            System.out.println();
            // M line 5: WRITE e?.E,e?1E,!
            System.out.print(MValue.matches(loc.get("e"), "(?s)(?:.){0,}"));
            System.out.print(MValue.matches(loc.get("e"), "(?s)(?:.){1}"));
            System.out.println();
            // M line 6: WRITE a'?1A.A,!
            System.out.print(MValue.not(MValue.matches(loc.get("a"), "(?s)(?:[A-Za-z]){1}(?:[A-Za-z]){0,}")));
            System.out.println();
            // M line 7: WRITE "x-y"?.A1"-".A,!
            System.out.print(MValue.matches("x-y", "(?s)(?:[A-Za-z]){0,}(?:\\Q-\\E){1}(?:[A-Za-z]){0,}"));
            System.out.println();
            // M line 8: WRITE 1+1?1N,!
            System.out.print(MValue.matches(MValue.add("1", "1"), "(?s)(?:[0-9]){1}"));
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
