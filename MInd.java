// runtime support for @name and @name@(subscripts): the variable whose name is held in text
public class MInd {
    // ^name lives in the globals, anything else in the locals
    public static MTree store(String name) {
        return name.startsWith("^") ? MStore.db : MStore.loc;
    }

    // key text for a name given as text, with extra subscripts added on the end
    public static String key(String name, String... subs) {
        if (name == null || name.isEmpty()) {
            throw new IllegalStateException("<INDEXTRA> an empty name was used with @");
        }
        java.util.List<String> p = MTree.parts(name);
        for (String s : subs) p.add(MTree.q(s));
        return MTree.rebuild(p);
    }
    
    // the key for a name held as text whose subscripts are expressions: ^DPT(DA,22,X) looks up DA and X now
    public static String keyEval(String text, String... extra) {
        text = text.trim();
        int p = text.indexOf('(');
        String name = p < 0 ? text : text.substring(0, p);
        if (name.isEmpty()) throw new IllegalStateException("<INDEXTRA> an empty name was used with @");
        java.util.List<String> subs = new java.util.ArrayList<>();
        if (p >= 0) {
            if (!text.endsWith(")")) throw new IllegalStateException("<INDEXTRA> bad name text: " + text);
            for (String s : splitTop(text.substring(p + 1, text.length() - 1))) subs.add(evalSub(s.trim()));
        }
        subs.addAll(java.util.Arrays.asList(extra));
        return subs.isEmpty() ? name : MTree.key(name, subs.toArray(String[]::new));
    }

    // a quoted text, a number, +something, or a local variable (with subscripts); anything else is a clean error
    private static String evalSub(String s) {
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) return s.substring(1, s.length() - 1).replace("\"\"", "\"");
        if (s.matches("-?(\\d+\\.?\\d*|\\.\\d+)")) return MValue.canon(MValue.toNumber(s));
        if (s.startsWith("+")) return MValue.canon(MValue.toNumber(evalSub(s.substring(1))));
        if (s.matches("[A-Za-z%][A-Za-z0-9]*(\\(.*\\))?")) return MStore.loc.get(keyEval(s));
        throw new IllegalStateException("<INDEXTRA> cannot work out the subscript: " + s);
    }

    // split on commas that are outside quotes and parentheses
    private static java.util.List<String> splitTop(String s) {
        java.util.List<String> out = new java.util.ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inq = false;
        int depth = 0;
        for (char c : s.toCharArray()) {
            if (c == '"') inq = !inq;
            else if (!inq && c == '(') depth++;
            else if (!inq && c == ')') depth--;
            if (c == ',' && !inq && depth == 0) {
                out.add(cur.toString());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString());
        return out;
    }
}