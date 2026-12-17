import java.math.BigDecimal;
import java.util.*;
import java.util.regex.Pattern;

public class MTree {
    // a subscript that looks like a canonical number is treated as a number, like in M
    private static final Pattern CANON = Pattern.compile("-?(0|[1-9]\\d*)(\\.\\d*[1-9])?|-?\\.\\d*[1-9]");

    private final TreeMap<String, String> data = new TreeMap<>(MTree::compareKeys);

    public void set(String key, String value) {
        key = resolve(key);
        data.put(key, value);
    }

    public String get(String key) {
        key = resolve(key);
        String v = data.get(key);
        if (v == null) {
            throw new IllegalStateException("<UNDEFINED> " + key);
        }
        return v;
    }

    // $ORDER: the next subscript after the last one in 'key'; "" as the last subscript starts
    // from the beginning, and an empty result means there are no more
    public String order(String key) {
        key = resolve(key);
        List<String> k = parts(key);
        int depth = k.size() - 1;
        if (depth < 1) return "";
        List<String> parent = new ArrayList<>(k.subList(0, depth));
        boolean fromStart = unq(k.get(depth)).isEmpty();
        for (String e : data.tailMap(fromStart ? rebuild(parent) : key, false).keySet()) {
            List<String> ep = parts(e);
            if (!isUnder(ep, parent)) return "";                  // left this variable's subtree: no more subscripts
            if (ep.size() > depth && (fromStart || !isUnder(ep, k))) return unq(ep.get(depth));
        }
        return "";
    }

    // $ORDER(x,-1) or $ORDER(x,1): direction is taken from the sign
    public String orderDir(String key, String dir) {
        return MValue.toNumber(dir).doubleValue() < 0 ? orderBack(key) : order(key);
    }

    // $ORDER(x,-1): the previous subscript before the last one in 'key'; "" as the last subscript starts from the end
    public String orderBack(String key) {
        key = resolve(key);
        List<String> k = parts(key);
        int depth = k.size() - 1;
        if (depth < 1) return "";
        List<String> parent = new ArrayList<>(k.subList(0, depth));
        if (unq(k.get(depth)).isEmpty()) {
            String last = "";
            for (String e : data.tailMap(rebuild(parent), false).keySet()) {
                List<String> ep = parts(e);
                if (!isUnder(ep, parent)) break;
                if (ep.size() > depth) last = unq(ep.get(depth));
            }
            return last;
        }
        for (String e : data.headMap(key, false).descendingKeySet()) {
            List<String> ep = parts(e);
            if (!isUnder(ep, parent)) return "";
            if (ep.size() > depth) return unq(ep.get(depth));
        }
        return "";
    }

    // turn a subscript value into key text: numbers stay bare, everything else gets quotes
    static String q(String v) {
        return CANON.matcher(v).matches() ? v : "\"" + v.replace("\"", "\"\"") + "\"";
    }

    // "^P(1,"x")" -> ["^P", "1", "\"x\""]
    static List<String> parts(String key) {
        List<String> out = new ArrayList<>();
        int p = key.indexOf('(');
        if (p < 0) { out.add(key); return out; }
        out.add(key.substring(0, p));
        String inner = key.substring(p + 1, key.lastIndexOf(')'));
        StringBuilder cur = new StringBuilder();
        boolean inQuote = false;
        for (char c : inner.toCharArray()) {
            if (c == '"') inQuote = !inQuote;
            if (c == ',' && !inQuote) {
                out.add(cur.toString().trim());
                cur.setLength(0);
            } else {
                cur.append(c);
            }
        }
        out.add(cur.toString().trim());
        return out;
    }

    static String unq(String s) {
        if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
            return s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }

    // numbers before text, numbers by value, text by character order
    static int compareSub(String a, String b) {
        String x = unq(a), y = unq(b);
        boolean nx = CANON.matcher(x).matches(), ny = CANON.matcher(y).matches();
        if (nx && ny) return new BigDecimal(x).compareTo(new BigDecimal(y));
        if (nx) return -1;
        if (ny) return 1;
        return x.compareTo(y);
    }

    // name first, then subscript by subscript; a parent sorts before its children
    static int compareKeys(String a, String b) {
        List<String> x = parts(a), y = parts(b);
        int c = x.get(0).compareTo(y.get(0));
        if (c != 0) return c;
        int n = Math.min(x.size(), y.size());
        for (int i = 1; i < n; i++) {
            c = compareSub(x.get(i), y.get(i));
            if (c != 0) return c;
        }
        return Integer.compare(x.size(), y.size());
    }

    private final Deque<Map<String, Map<String, String>>> frames = new ArrayDeque<>();

    public void pushFrame() {
        frames.push(new HashMap<>());
        aliasFrames.push(new HashMap<>());
    }

    // NEW name: hide the variable and all its subscripts until this frame ends
    public void newVar(String name) {
        if (!aliasFrames.isEmpty() && aliasFrames.peek().put(name, "") == null) aliases++;   // NEW hides a reference parameter of the same name in outer routines
        if (frames.isEmpty()) throw new IllegalStateException("<NEW> outside any frame");
        Map<String, Map<String, String>> top = frames.peek();
        Map<String, String> mine = ownedBy(name);
        if (!top.containsKey(name)) top.put(name, mine);   // remember the outer value only the first time
        data.keySet().removeAll(mine.keySet());
    }

    public void popFrame() {
        Map<String, Map<String, String>> top = frames.pop();
        aliases -= aliasFrames.pop().size();
        for (Map.Entry<String, Map<String, String>> e : top.entrySet()) {
            data.keySet().removeAll(ownedBy(e.getKey()).keySet());
            data.putAll(e.getValue());
        }
    }

    private Map<String, String> ownedBy(String name) {
        Map<String, String> out = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : data.entrySet()) {
            if (parts(e.getKey()).get(0).equals(name)) out.put(e.getKey(), e.getValue());
        }
        return out;
    }

    // builds key text at runtime: key("e", "1", "x") -> e(1,"x"); numbers stay bare, text gets quotes
    public static String key(String name, String... subs) {
        StringBuilder sb = new StringBuilder(name).append('(');
        for (int i = 0; i < subs.length; i++) {
            if (i > 0) sb.append(',');
            sb.append(q(subs[i]));
        }
        return sb.append(')').toString();
    }
    
    // $DATA: 0 nothing, 1 value only, 10 children only, 11 value and children
    public String dataStatus(String key) {
        key = resolve(key);
        String next = data.higherKey(key);
        boolean hasKids = next != null && isUnder(parts(next), parts(key));
        boolean hasValue = data.containsKey(key);
        return hasValue ? (hasKids ? "11" : "1") : (hasKids ? "10" : "0");
    }

    // $QUERY: the full name of the next node after 'key' in the same variable, or "" at the end
    public String query(String key) {
        key = resolve(key);
        String name = parts(key).get(0);
        String next = data.higherKey(key);
        return next != null && parts(next).get(0).equals(name) ? next : "";
    }

    // $NEXT (old style $ORDER): -1 as the last subscript starts from the beginning, and -1 comes back at the end
    public String next(String key) {
        List<String> p = parts(key);
        if (p.size() > 1 && p.get(p.size() - 1).equals("-1")) {
            p.set(p.size() - 1, "\"\"");
            key = rebuild(p);
        }
        String r = order(key);
        return r.isEmpty() ? "-1" : r;
    }

    // $NAME: the canonical name, optionally cut to the first n subscripts
    public String nameOf(String key) {
        return rebuild(parts(key));
    }

    public String nameOf(String key, String n) {
        List<String> p = parts(key);
        int want = MValue.toNumber(n).intValue();
        if (want < 0 || want > p.size() - 1) {
            throw new IllegalArgumentException("<FNUMARG> $NAME: " + want + " is not a valid subscript count for " + rebuild(p));
        }
        return rebuild(p.subList(0, want + 1));
    }

    // $GET: the value, or a default when it was never set
    public String getOr(String key, String dflt) {
        key = resolve(key);
        String v = data.get(key);
        return v == null ? dflt : v;
    }

    // KILL: remove this variable and everything stored under it
    public void kill(String key) {
        key = resolve(key);
        List<String> k = parts(key);
        data.keySet().removeIf(e -> isUnder(parts(e), k));
    }

    // KILL with no arguments: remove every local variable
    public void killAll() {
        data.clear();
    }

    // MERGE between stores (for example ^global=local): copy src's variable and everything under it onto destKey here
    public void mergeFrom(MTree src, String destKey, String srcKey) {
        destKey = resolve(destKey);
        srcKey = src.resolve(srcKey);
        List<String> d = parts(destKey), s = parts(srcKey);
        Map<String, String> copies = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : src.data.entrySet()) {
            List<String> ep = parts(e.getKey());
            if (!isUnder(ep, s)) continue;
            List<String> np = new ArrayList<>(d);
            np.addAll(ep.subList(s.size(), ep.size()));
            copies.put(rebuild(np), e.getValue());
        }
        data.putAll(copies);
    }

    // MERGE dest=source: copy the source and everything under it onto dest (dest is not cleared first)
    public void merge(String destKey, String srcKey) {
        destKey = resolve(destKey);
        srcKey = resolve(srcKey);
        List<String> d = parts(destKey), s = parts(srcKey);
        Map<String, String> copies = new LinkedHashMap<>();
        for (Map.Entry<String, String> e : data.entrySet()) {
            List<String> ep = parts(e.getKey());
            if (!isUnder(ep, s)) continue;
            List<String> np = new ArrayList<>(d);
            np.addAll(ep.subList(s.size(), ep.size()));
            copies.put(rebuild(np), e.getValue());
        }
        data.putAll(copies);
    }

    // true when 'e' is the node 'k' itself or somewhere under it
    static boolean isUnder(List<String> e, List<String> k) {
        if (!e.get(0).equals(k.get(0)) || e.size() < k.size()) return false;
        for (int i = 1; i < k.size(); i++) {
            if (compareSub(e.get(i), k.get(i)) != 0) return false;
        }
        return true;
    }

    static String rebuild(List<String> p) {
        if (p.size() == 1) return p.get(0);
        return p.get(0) + "(" + String.join(",", p.subList(1, p.size())) + ")";
    }

    private final Deque<Map<String, String>> aliasFrames = new ArrayDeque<>();
    private int aliases = 0;
    public static final String REF = "\u0001REF:";

    // a name that is a nickname for a caller's variable: reads and writes go to that variable
    private String lastGlobal = null;

    // naked reference ^(subs): the last global reference without its last subscript, plus these subscripts
    public String naked(String... subs) {
        if (lastGlobal == null) throw new IllegalStateException("<NAKED> a naked reference was used before any global reference");
        List<String> p = parts(lastGlobal);
        if (p.size() < 2) throw new IllegalStateException("<NAKED> the last global reference had no subscripts");
        List<String> np = new ArrayList<>(p.subList(0, p.size() - 1));
        for (String s : subs) np.add(q(s));
        return rebuild(np);
    }

    private String resolve(String key) {
        if (key.startsWith("^")) lastGlobal = key;
        if (aliases == 0) return key;
        List<String> p = parts(key);
        for (Map<String, String> f : aliasFrames) {          // innermost frame first
            String target = f.get(p.get(0));
            if (target != null && target.isEmpty()) return key;      // this name was NEWed in a nearer routine: it is its own variable
            if (target != null) {
                List<String> np = new ArrayList<>(parts(target));
                np.addAll(p.subList(1, p.size()));
                return rebuild(np);
            }
        }
        return key;
    }

    // the argument for a by-reference call (.name): it points at the variable as it is named right now
    public String ref(String key) {
        return REF + resolve(key);
    }

    // bind a routine's parameter: a reference to the caller's variable, a plain value, or undefined
    public static final String KEEP = "\u0001KEEP";

    public void bindParam(String name, String arg) {
        if (KEEP.equals(arg)) return;   // GOTO into a label with a formal list: the variables stay as they are
        if (arg != null && arg.startsWith(REF)) {
            aliasFrames.peek().put(name, arg.substring(REF.length()));
            aliases++;
            return;
        }
        newVar(name);
        if (arg != null) set(name, arg);
    }

    // native calls: store a value into a variable that was passed by reference (.name)
    public void assignRef(String arg, String value) {
        if (arg == null || !arg.startsWith(REF)) {
            throw new IllegalArgumentException("<EXTCALL> an output argument must be passed with a dot (.name)");
        }
        data.put(arg.substring(REF.length()), value);
    }

    // native calls: read the value of a variable that was passed by reference (.name)
    public String readRef(String arg) {
        if (arg == null || !arg.startsWith(REF)) {
            throw new IllegalArgumentException("<EXTCALL> this argument must be passed with a dot (.name)");
        }
        String key = arg.substring(REF.length());
        String v = data.get(key);
        if (v == null) throw new IllegalStateException("<UNDEFINED> " + key);
        return v;
    }
}