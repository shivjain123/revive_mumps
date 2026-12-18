import java.nio.file.*;
import java.util.*;
import java.util.regex.*;

static final Pattern SET_CMD = Pattern.compile("^(?:SET|S)\\s+(.*)$", Pattern.CASE_INSENSITIVE);
static final Pattern WRITE_CMD = Pattern.compile("^(?:WRITE|W)\\s+(.*)$", Pattern.CASE_INSENSITIVE);
static final Pattern IF_CMD = Pattern.compile("^(?:IF|I)\\s+(.*)$", Pattern.CASE_INSENSITIVE);
static final Pattern FOR_CMD = Pattern.compile(
    "^(?:FOR|F)\\s+([A-Za-z%][A-Za-z0-9]*)=(.*)$", Pattern.CASE_INSENSITIVE);

static final Pattern NUMBER = Pattern.compile("^-?(\\d+\\.?\\d*|\\.\\d+)$");

// wrap text as a Java string literal
static String jq(String s) {
    return "\"" + s.replace("\\", "\\\\").replace("\"", "\\\"") + "\"";
}

// M string "He said ""hi""" or a number -> Java string literal; null if unsupported
static String valueToJava(String v) {
    if (v.length() >= 2 && v.startsWith("\"") && v.endsWith("\"")) {
        return jq(v.substring(1, v.length() - 1).replace("\"\"", "\""));
    }
    if (NUMBER.matcher(v).matches()) return jq(canonNumber(v));
    return null;
}

static final Pattern GLOBAL_REF = Pattern.compile("^\\^[A-Za-z%][A-Za-z0-9]*(?:\\(.*\\))?$");
static final Pattern LOCAL_REF = Pattern.compile("^[A-Za-z%][A-Za-z0-9]*(?:\\(.*\\))?$");

// split "a,b,c" on commas, but not commas inside quotes or parentheses
static List<String> splitArgs(String s) {
    List<String> parts = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    boolean inQuote = false;
    int depth = 0;
    for (char c : s.toCharArray()) {
        if (c == '"') inQuote = !inQuote;
        else if (!inQuote && c == '(') depth++;
        else if (!inQuote && c == ')') depth--;
        if (c == ',' && !inQuote && depth == 0) {
            parts.add(cur.toString());
            cur.setLength(0);
        } else {
            cur.append(c);
        }
    }
    parts.add(cur.toString());
    return parts;
}

// Java statements for one WRITE line; null if something in it isn't supported yet
static List<String> writeToJava(String argText) {
    List<String> out = new ArrayList<>();
    for (String a : splitArgs(argText)) {
        a = a.trim();
        while (a.startsWith("!") || a.startsWith("#")) {      // format controls can be stuck together: !!, !#, !?5
            out.add(a.startsWith("!") ? "MOut.newline();" : "MOut.formFeed();");
            a = a.substring(1).trim();
        }
        if (a.isEmpty()) continue;
        if (a.equalsIgnoreCase("/eof")) {                      // WRITE /EOF: no more input for the command pipe
            out.add("MDev.writeEof();");
            continue;
        }
        if (a.startsWith("?")) {                               // ?n: move to column n
            String n = operandToJava(a.substring(1));
            if (n == null) return null;
            out.add("MOut.tab(" + n + ");");
        } else if (a.startsWith("*")) {                        // *n: the character with code n
            String n = operandToJava(a.substring(1));
            if (n == null) return null;
            out.add("MOut.print(MValue.chr(" + n + "));");
        } else {
            String v = operandToJava(a);
            if (v == null) return null;
            out.add("MOut.print(" + v + ");");
        }
    }
    return out;
}

// index of the first char in 'stops' that is outside quotes and parentheses; -1 if none
static int findOutside(String s, String stops) {
    boolean inQuote = false;
    int depth = 0;
    for (int i = 0; i < s.length(); i++) {
        char c = s.charAt(i);
        if (c == '"') inQuote = !inQuote;
        else if (!inQuote && c == '(') depth++;
        else if (!inQuote && c == ')') depth--;
        else if (!inQuote && depth == 0 && stops.indexOf(c) >= 0) return i;
    }
    return -1;
}

// every binary operator has the same precedence in M: strictly left to right
static String applyOp(String op, String l, String r) {
    return switch (op) {
        case "+" -> "MValue.add(" + l + ", " + r + ")";
        case "-" -> "MValue.sub(" + l + ", " + r + ")";
        case "*" -> "MValue.mul(" + l + ", " + r + ")";
        case "/" -> "MValue.div(" + l + ", " + r + ")";
        case "\\" -> "MValue.idiv(" + l + ", " + r + ")";
        case "#" -> "MValue.mod(" + l + ", " + r + ")";
        case "_" -> "MValue.concat(" + l + ", " + r + ")";
        case "[" -> "MValue.contains(" + l + ", " + r + ")";
        case "]" -> "MValue.follows(" + l + ", " + r + ")";
        case "]]" -> "MValue.sortsAfter(" + l + ", " + r + ")";
        case "']]" -> "MValue.not(MValue.sortsAfter(" + l + ", " + r + "))";
        case "']" -> "MValue.not(MValue.follows(" + l + ", " + r + "))";
        case "'[" -> "MValue.not(MValue.contains(" + l + ", " + r + "))";
        case "**" -> "MValue.pow(" + l + ", " + r + ")";
        case "=" -> "MValue.eq(" + l + ", " + r + ")";
        case "<" -> "MValue.lt(" + l + ", " + r + ")";
        case ">" -> "MValue.gt(" + l + ", " + r + ")";
        case "&" -> "MValue.and(" + l + ", " + r + ")";
        case "!" -> "MValue.or(" + l + ", " + r + ")";
        case "'=" -> "MValue.not(MValue.eq(" + l + ", " + r + "))";
        case "'<" -> "MValue.not(MValue.lt(" + l + ", " + r + "))";
        case "'>" -> "MValue.not(MValue.gt(" + l + ", " + r + "))";
        case "'&" -> "MValue.not(MValue.and(" + l + ", " + r + "))";
        case "'!" -> "MValue.not(MValue.or(" + l + ", " + r + "))";
        default -> null;
    };
}

// a whole M expression -> Java; null if something in it isn't supported yet
static String operandToJava(String a) {
    List<String> terms = new ArrayList<>();
    List<String> ops = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    boolean inQuote = false;
    int depth = 0;
    for (int i = 0; i < a.length(); i++) {
        char c = a.charAt(i);
        if (c == '"') inQuote = !inQuote;
        else if (!inQuote && c == '(') depth++;
        else if (!inQuote && c == ')') depth--;
        if (inQuote || depth != 0 || c == '"' || c == '(' || c == ')') {
            cur.append(c);
            continue;
        }
        // an operator only counts as binary when something stands to its left
        boolean haveLeft = !cur.toString().trim().replaceAll("^['+-]+$", "").isEmpty();
        String op = null;
        int len = 1;
        if (haveLeft) {
            if (c == '\'' && i + 1 < a.length() && "=<>&!?[]".indexOf(a.charAt(i + 1)) >= 0) {
                op = "'" + a.charAt(i + 1);
                len = 2;
            } else if (c == '*' && i + 1 < a.length() && a.charAt(i + 1) == '*') {
                op = "**";
                len = 2;
            } else if ("+-*/\\#_=<>&!?[]".indexOf(c) >= 0 && !(c == '&' && i > 0 && a.charAt(i - 1) == '$')) {
                op = String.valueOf(c);
            }
        }
        if (op != null && op.endsWith("]") && i + len < a.length() && a.charAt(i + len) == ']') { op += "]"; len++; }
        if (op == null) {
            cur.append(c);
            continue;
        }
        terms.add(cur.toString());
        ops.add(op);
        cur.setLength(0);
        i += len - 1;
    }
    terms.add(cur.toString());

    String result = atomToJava(terms.get(0));
    if (result == null) return null;
    for (int i = 0; i < ops.size(); i++) {
        if (ops.get(i).equals("?") || ops.get(i).equals("'?")) {      // pattern match: the right side is a pattern, not an expression
            String re = patternToRegex(terms.get(i + 1));
            if (re == null) return null;
            String m = "MValue.matches(" + result + ", " + jq(re) + ")";
            result = ops.get(i).startsWith("'") ? "MValue.not(" + m + ")" : m;
            continue;
        }
        String next = atomToJava(terms.get(i + 1));
        if (next == null) return null;
        result = applyOp(ops.get(i), result, next);
        if (result == null) return null;
    }
    return result;
}

// one piece of an expression: a number, a string, a variable, (group), 'not or -negative
static String atomToJava(String a) {
    a = a.trim();
    if (a.isEmpty()) return null;
    if (a.startsWith("$&")) return extCallToJava(a.substring(2));
    if (a.equalsIgnoreCase("$Q") || a.equalsIgnoreCase("$QUIT")) return "(_wv ? \"1\" : \"0\")";
    if (a.equalsIgnoreCase("$T") || a.equalsIgnoreCase("$TEST")) return "(MValue.test ? \"1\" : \"0\")";
    if (a.equalsIgnoreCase("$H") || a.equalsIgnoreCase("$HOROLOG")) return "MValue.horolog()";
    if (a.equalsIgnoreCase("$ZB")) return "Terminal.zb()";
    if (a.equalsIgnoreCase("$J") || a.equalsIgnoreCase("$JOB")) return "String.valueOf(ProcessHandle.current().pid())";
    if (a.equalsIgnoreCase("$EC") || a.equalsIgnoreCase("$ECODE")) return "MValue.ecode";
    if (a.equalsIgnoreCase("$IO")) return "MDev.io()";
    if (a.equalsIgnoreCase("$ZEOF")) return "Terminal.zeof()";
    if (a.equalsIgnoreCase("$ZV") || a.equalsIgnoreCase("$ZVERSION")) return "\"GT.M V6.3-000 (m2java)\"";
    if (a.equalsIgnoreCase("$X")) return "String.valueOf(MOut.col)";
    if (a.equalsIgnoreCase("$SY") || a.equalsIgnoreCase("$SYSTEM")) return "\"47\"";
    if (a.startsWith("@") || a.startsWith("^(")) {                          // @name or @name@(subs): the value of the variable whose name is held in name
        String[] ir = refToJava(a);
        return ir == null ? null : ir[0] + ".get(" + ir[1] + ")";
    }
    if (a.equalsIgnoreCase("$P") || a.equalsIgnoreCase("$PRINCIPAL")) return "Terminal.principal()";
    Matcher cm = CALL_EXPR.matcher(a);
    if (cm.matches()) return callToJava(cm.group(1), cm.group(3), cm.group(2), true);
    Matcher fm = FUNC_EXPR.matcher(a);
    if (fm.matches()) return functionToJava(fm.group(1), fm.group(2));
    if (a.startsWith("\"") || NUMBER.matcher(a).matches()) return valueToJava(a);
    if (a.startsWith("'")) {
        String inner = atomToJava(a.substring(1));
        return inner == null ? null : "MValue.not(" + inner + ")";
    }
    if (a.startsWith("-") || a.startsWith("+")) {
        String inner = atomToJava(a.substring(1));
        return inner == null ? null
            : "MValue." + (a.startsWith("-") ? "sub" : "add") + "(\"0\", " + inner + ")";
    }
    if (a.startsWith("(") && a.endsWith(")")) return operandToJava(a.substring(1, a.length() - 1));
    boolean global = GLOBAL_REF.matcher(a).matches();
    boolean local = LOCAL_REF.matcher(a).matches();
    if (global || local) {
        String k = keyToJava(a);
        if (k == null) return null;
        return (global ? "db" : "loc") + ".get(" + k + ")";
    }
    return null;
}

// IF a,b means both must be true; each part is true when its value is not 0
static String conditionToJava(String cond) {
    List<String> checks = new ArrayList<>();
    for (String part : splitArgs(cond)) {
        String e = operandToJava(part);
        if (e == null) return null;
        checks.add("MValue.truth(" + e + ")");
    }
    return String.join(" && ", checks);
}

// Java statements for one M command; null if not supported yet
static List<String> translateCommand(String line) {
    Matcher s = SET_CMD.matcher(line);
    if (QUIT_CMD.matcher(line).matches()) return List.of("if (true) " + (quitStack.isEmpty() ? "return \"\";" : quitStack.peek()));
    if (line.matches("(?i)^(?:DO|D)$")) {            // DO with no label: run the dot block below
        if (pending == null) return null;
        List<Src> kids = pending;
        pending = null;
        int n = ++blockCount;
        quitStack.push("break _blk" + n + ";");
        List<String> inner = translateLines(kids);
        quitStack.pop();
        List<String> out = new ArrayList<>();
        out.add("_blk" + n + ": {");
        out.add("    boolean _tst" + n + " = MValue.test;"); out.add("    loc.pushFrame();");
        out.add("    try {");
        for (String st : inner) out.add("        " + st);
        out.add("    } finally {");
        out.add("        loc.popFrame();"); out.add("        MValue.test = _tst" + n + ";");
        out.add("    }");
        out.add("}");
        return out;
    }
    Matcher dc = DO_CMD.matcher(line);
    if (dc.matches()) {
        List<String> out = new ArrayList<>();
        for (String item : splitArgs(dc.group(1))) {
            if (item.trim().startsWith("&")) {            // DO &posix.name(args): a call into native code
                String ec = extCallToJava(item.trim().substring(1));
                if (ec == null) return null;
                out.add(ec + ";");
                continue;
            }
            String doItem = item.trim(), doCond = null;
            int dcol = findOutside(doItem, ":");
            if (dcol >= 0) {
                doCond = conditionToJava(doItem.substring(dcol + 1));
                if (doCond == null) return null;
                doItem = doItem.substring(0, dcol);
            }
            if (doItem.startsWith("^")) {                     // DO ^routine: run the routine from its first line
                String rn = doItem.substring(1);
                if (!rn.matches("[A-Za-z%][A-Za-z0-9]*") || !routineExists(rn)) return null;
                String callStart = rcls(rn) + ".L__start(false);";
                out.add(doCond == null ? callStart : "if (" + doCond + ") { " + callStart + " }");
                continue;
            }
            if (doItem.startsWith("@")) {                     // DO @expr: the text of expr is a label name, looked up while the program runs
                String dn = operandToJava(doItem.substring(1));
                if (dn == null) return null;
                out.add(doCond == null ? "_do(" + dn + ");" : "if (" + doCond + ") { _do(" + dn + "); }");
                continue;
            }
            Matcher im = DO_ITEM.matcher(doItem);
            if (!im.matches()) return null;
            String call = callToJava(im.group(1), im.group(3), im.group(2), false);
            if (call == null) return null;
            out.add(doCond == null ? call + ";" : "if (" + doCond + ") { " + call + "; }");
        }
        return out;
    }
    Matcher gm = Pattern.compile("^(?:GOTO|G)\\s+(.+)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (gm.matches()) {                               // GOTO a:cond,b:cond,c: the first target whose condition is true; none true means carry on
        for (String q : quitStack) {
            if (q.startsWith("break _blk")) {
                System.err.println("  note: GOTO inside a dot block is not translated yet");
                return null;
            }
        }
        List<String> out = new ArrayList<>();
        for (String item : splitArgs(gm.group(1))) {
            item = item.trim();
            String cond = null;
            int c = findOutside(item, ":");
            if (c >= 0) {
                cond = conditionToJava(item.substring(c + 1));
                if (cond == null) return null;
                item = item.substring(0, c).trim();
            }
            Matcher tm = Pattern.compile("^([A-Za-z%][A-Za-z0-9]*|[0-9]+)(?:\\^([A-Za-z%][A-Za-z0-9]*))?$").matcher(item);
            if (item.startsWith("^")) {                       // GOTO ^routine: run that routine from its first line
                String grn = item.substring(1);
                if (!grn.matches("[A-Za-z%][A-Za-z0-9]*") || !routineExists(grn)) return null;
                String gj = "return " + rcls(grn) + ".L__start(_wv);";
                if (cond == null) {
                    out.add("if (true) " + gj);
                    break;
                }
                out.add("if (" + cond + ") { " + gj + " }");
                continue;
            }
            if (!tm.matches()) return null;
            String label = tm.group(1), routine = tm.group(2);
            List<String> ps = routine == null ? labelParams.get(label) : routineLabels(routine).get(label);
            if (ps == null) return null;
            String keep = String.join(", ", Collections.nCopies(ps.size(), "MTree.KEEP"));
            String jump = "return " + (routine == null ? "" : rcls(routine) + ".") + methodName(label)
                + "(_wv" + (keep.isEmpty() ? "" : ", " + keep) + ");";
            if (cond == null) {
                out.add("if (true) " + jump);
                break;
            }
            out.add("if (" + cond + ") { " + jump + " }");
        }
        return out;
    }
    Matcher qv = QUIT_VAL.matcher(line);
    if (qv.matches()) {
        if (!quitStack.isEmpty()) {
            System.err.println("  note: QUIT with a value inside a FOR loop or dot block is an error in GT.M (QUITARGUSE), so it is not translated");
            return null;
        }    
        String e = operandToJava(qv.group(1));
        return e == null ? null : List.of("if (true) return " + e + ";");
    }
    if (s.matches()) return setToJava(s.group(1));
    Matcher w = WRITE_CMD.matcher(line);
    if (w.matches()) return writeToJava(w.group(1));
    Matcher f = IF_CMD.matcher(line);
    if (f.matches()) {
        String rest = f.group(1).trim();
            if (findOutside(rest, " ") < 0) {             // IF with nothing after the condition: only sets $TEST
                String only = conditionToJava(rest);
                return only == null ? null : List.of("MValue.test = " + only + ";");
            }
        int sp = findOutside(rest, " ");
        if (sp < 0) return null;
        String cond = conditionToJava(rest.substring(0, sp));
        List<String> body = translateLine(rest.substring(sp).trim());
        if (cond == null || body == null) return null;
        List<String> out = new ArrayList<>();
        out.add("MValue.test = " + cond + ";"); out.add("if (MValue.test) {");
        for (String b : body) out.add("    " + b);
        out.add("}");
        return out;
    }
    Matcher fr = FOR_CMD.matcher(line);
    if (fr.matches()) {
        String rest = fr.group(2).trim();
        int sp = findOutside(rest, " ");
        if (sp < 0) return null;
        List<String> spec = splitOn(rest.substring(0, sp), ':');
        if (spec.size() == 1) {                       // FOR x=v1,v2,v3: run the body once per value
            List<String> vals = new ArrayList<>();
            for (String item : splitArgs(rest.substring(0, sp))) {
                if (splitOn(item, ':').size() != 1) return null;   // a mix with start:step:end: not supported yet
                String e = operandToJava(item);
                if (e == null) return null;
                vals.add(e);
            }
            quitStack.push("break;");
            List<String> body = translateLine(rest.substring(sp).trim());
            quitStack.pop();
            if (body == null) return null;
            int n = ++loopCount;
            String v = jq(fr.group(1));
            List<String> out = new ArrayList<>();
            out.add("for (String _val" + n + " : new String[] { " + String.join(", ", vals) + " }) {");
            out.add("    loc.set(" + v + ", _val" + n + ");");
            for (String b : body) out.add("    " + b);
            out.add("}");
            return out;
        }
        if (spec.size() == 2) {
            String start2 = operandToJava(spec.get(0));
            String step2 = operandToJava(spec.get(1));
            quitStack.push("break;");
            List<String> body2 = translateLine(rest.substring(sp).trim());
            quitStack.pop();
            if (start2 == null || step2 == null || body2 == null) return null;
            int n2 = ++loopCount;
            String v2 = jq(fr.group(1));
            List<String> out2 = new ArrayList<>();
            out2.add("{");
            out2.add("    String _step" + n2 + " = " + step2 + ";");
            out2.add("    loc.set(" + v2 + ", " + start2 + ");");
            out2.add("    while (MValue.forever()) {");
            for (String b : body2) out2.add("        " + b);
            out2.add("        loc.set(" + v2 + ", MValue.add(loc.get(" + v2 + "), _step" + n2 + "));");
            out2.add("    }");
            out2.add("}");
            return out2;
        }
        if (spec.size() != 3) return null;   // only start:step:end for now
        String start = operandToJava(spec.get(0));
        String step = operandToJava(spec.get(1));
        String end = operandToJava(spec.get(2));
        quitStack.push("break;");
        List<String> body = translateLine(rest.substring(sp).trim());
        quitStack.pop();
        if (start == null || step == null || end == null || body == null) return null;
        int n = ++loopCount;
        String v = jq(fr.group(1));
        List<String> out = new ArrayList<>();
        out.add("{");
        out.add("    String _step" + n + " = " + step + ";");
        out.add("    String _end" + n + " = " + end + ";");
        out.add("    loc.set(" + v + ", " + start + ");");
        out.add("    while (MValue.inRange(loc.get(" + v + "), _step" + n + ", _end" + n + ")) {");
        for (String b : body) out.add("        " + b);
        out.add("        loc.set(" + v + ", MValue.add(loc.get(" + v + "), _step" + n + "));");
        out.add("    }");
        out.add("}");
        return out;
    }
    Matcher el = Pattern.compile("^(?:ELSE|E)\\s+(.*)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (el.matches()) {                               // ELSE: the rest of the line runs only when $TEST is false
        List<String> body = translateLine(el.group(1).trim());
        if (body == null) return null;
        List<String> out = new ArrayList<>();
        out.add("if (!MValue.test) {");
        for (String b : body) out.add("    " + b);
        out.add("}");
        return out;
    }
    if (line.matches("(?i)^(?:KILL|K)$")) return List.of("loc.killAll();");
    Matcher kl = Pattern.compile("^(?:KILL|K)\\s+(.*)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (kl.matches()) {                               // KILL name or name(subs): removes it and everything under it
        List<String> out = new ArrayList<>();
        for (String ref : splitArgs(kl.group(1))) {
            if (ref.trim().startsWith("@")) {             // KILL @name: the name is worked out while the program runs
                String[] kr = refToJava(ref);
                if (kr == null) return null;
                out.add(kr[0] + ".kill(" + kr[1] + ");");
                continue;
            }
            ref = ref.trim();
            String store = storeFor(ref);
            String key = store == null ? null : keyToJava(ref);
            if (key == null) return null;             // KILL (a,b) and other forms: not supported yet
            out.add(store + ".kill(" + key + ");");
        }
        return out;
    }
    Matcher mg = Pattern.compile("^(?:MERGE|M)\\s+(.*)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (mg.matches()) {                               // MERGE dest=source: copy a variable and everything under it
        List<String> out = new ArrayList<>();
        for (String arg : splitArgs(mg.group(1))) {
            int eq = findOutside(arg, "=");
            if (eq < 0) return null;
            String dst = arg.substring(0, eq).trim();
            String src = arg.substring(eq + 1).trim();
            String[] dr = refToJava(dst), sr = refToJava(src);
            String dstStore = dr == null ? null : dr[0], srcStore = sr == null ? null : sr[0];
            if (dstStore == null || srcStore == null) return null;   // same store on both sides, for now
            String dk = dr[1], sk = sr[1];
            if (dk == null || sk == null) return null;
            out.add(dstStore.equals(srcStore) ? dstStore + ".merge(" + dk + ", " + sk + ");" : dstStore + ".mergeFrom(" + srcStore + ", " + dk + ", " + sk + ");");
        }
        return out;
    }
    Matcher us = Pattern.compile("^(?:USE|U)\\s+(.*)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (us.matches()) {                           // USE $PRINCIPAL:params, the terminal only for now
        String arg = us.group(1).trim();
        if (!arg.toUpperCase().startsWith("$P")) {        // USE on a device held in a variable or $IO: only the line-ending settings are known so far
            int dcol = findOutside(arg, ":");
            if (dcol < 0) {                                   // USE name: make that device the current one
                String ue = operandToJava(arg);
                return ue == null ? null : List.of("MDev.use(" + ue + ");");
            }
            String dparams = arg.substring(dcol + 1).trim();
            if (dparams.startsWith("(") && dparams.endsWith(")")) dparams = dparams.substring(1, dparams.length() - 1);
            List<String> dout = new ArrayList<>();
            for (String dp : splitOn(dparams, ':')) {
                String dpt = dp.trim();
                String dname = dpt.contains("=") ? dpt.substring(0, dpt.indexOf('=')).trim().toLowerCase() : dpt.toLowerCase();
                if (dname.equals("nodelim")) {
                    dout.add("Terminal.delim(null);");
                } else if (dname.equals("delim")) {
                    String de = operandToJava(dpt.substring(dpt.indexOf('=') + 1));
                    if (de == null) return null;
                    dout.add("Terminal.delim(" + de + ");");
                } else if (!Set.of("nowrap", "wrap", "znoff", "zdelay", "zbfsize", "zibfsize").contains(dname)) {
                    return null;
                }
            }
            return dout;
        }
        int colon = findOutside(arg, ":");
        if (colon < 0) return null;
        String dev = arg.substring(0, colon).trim();
        if (!dev.equalsIgnoreCase("$P") && !dev.equalsIgnoreCase("$PRINCIPAL")) return null;
        String params = arg.substring(colon + 1).trim();
        switch (params.toLowerCase()) {
            case "echo" -> {
                return List.of("Terminal.echo(true);");
            }
            case "noecho" -> {
                return List.of("Terminal.echo(false);");
            }
            case "escape" -> {
                return List.of("Terminal.escape(true);");
            }
            case "noescape" -> {
                return List.of("Terminal.escape(false);");
            }
            case "clearscreen" -> {
                return List.of("Terminal.clearScreen();");
            }
        }
        if (params.startsWith("(") && params.endsWith(")")) {          // (x=column:y=row)
            String x = null, y = null;
            for (String p : splitOn(params.substring(1, params.length() - 1), ':')) {
                int eq = p.indexOf('=');
                if (eq < 0) return null;
                String name = p.substring(0, eq).trim().toLowerCase();
                String e = operandToJava(p.substring(eq + 1));
                if (e == null) return null;
                switch (name) {
                    case "x" -> x = e;
                    case "y" -> y = e;
                    default -> {
                        return null;
                    }
                }
            }
            if (x == null || y == null) return null;
            return List.of("Terminal.moveTo(" + x + ", " + y + ");");
        }
        return null;
    }
    Matcher rd = Pattern.compile("^(?:READ|R)\\s+(.*)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (rd.matches()) {                               // READ: prompts, *var (one character code) or var (a line), optional :timeout
        List<String> out = new ArrayList<>();
        for (String item : splitArgs(rd.group(1))) {
            item = item.trim();
            if (item.equals("!")) { out.add("MOut.newline();"); continue; }
            if (item.startsWith("\"")) {              // a prompt to print before reading
                String v = operandToJava(item);
                if (v == null) return null;
                out.add("MOut.print(" + v + ");");
                continue;
            }
            boolean oneChar = item.startsWith("*");
            if (oneChar) item = item.substring(1).trim();
            int colon = findOutside(item, ":");
            String target = (colon < 0 ? item : item.substring(0, colon)).trim();
            String rcnt = null;
            int rhash = findOutside(target, "#");
            if (rhash >= 0) {                                 // READ var#n: read n characters
                rcnt = operandToJava(target.substring(rhash + 1));
                if (rcnt == null) return null;
                target = target.substring(0, rhash).trim();
            }
            String t = "null";
            if (colon >= 0) {
                t = operandToJava(item.substring(colon + 1));
                if (t == null) return null;
            }
            String store = storeFor(target);
            String key = store == null ? null : keyToJava(target);
            if (key == null) return null;
            out.add(store + ".set(" + key + ", Terminal." + (rcnt != null ? "readN(" + rcnt + ", " : oneChar ? "readChar(" : "readLine(") + t + "));");
        }
        return out;
    }
    Matcher hg = Pattern.compile("^(?:HANG|H)\\s+(.+)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (hg.matches()) {                               // HANG seconds
        List<String> out = new ArrayList<>();
        for (String item : splitArgs(hg.group(1))) {
            String e = operandToJava(item);
            if (e == null) return null;
            out.add("Terminal.hang(" + e + ");");
        }
        return out;
    }
    Matcher zs = Pattern.compile("^(?:ZSHOW|ZSH)\\s+(.*)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (zs.matches()) {                               // ZSHOW "D":name, device info into name("D",1)
        List<String> out = new ArrayList<>();
        for (String arg : splitArgs(zs.group(1))) {
            List<String> parts = splitOn(arg, ':');
            if (parts.size() != 2) return null;
            String code = parts.get(0).trim();
            String target = parts.get(1).trim();
            if (!code.equalsIgnoreCase("\"D\"")) return null;                 // only the device section for now
            if (!target.matches("\\^?[A-Za-z%][A-Za-z0-9]*")) return null;   // a plain name, no subscripts
            String store = storeFor(target);
            out.add(store + ".kill(MTree.key(" + jq(target) + ", \"D\"));");
            out.add(store + ".set(MTree.key(" + jq(target) + ", \"D\", \"1\"), Terminal.zshowDevice());");
            out.add(store + ".set(MTree.key(" + jq(target) + ", \"D\", \"2\"), Terminal.zshowDevice2());");
        }
        return out;
    }
    if (line.matches("(?i)^(?:TSTART|TS|TCOMMIT|TC|TROLLBACK|TRO)(\\s.*)?$")) return List.of("// transactions: not kept yet, so TSTART and TCOMMIT do nothing");
    Matcher nw = NEW_CMD.matcher(line);
    if (nw.matches()) {
        List<String> out = new ArrayList<>();
        for (String name : splitArgs(nw.group(1))) {
            name = name.trim();
            if (!name.matches("[A-Za-z%][A-Za-z0-9]*")) return null;   // other NEW forms: not supported yet
            out.add("loc.newVar(" + jq(name) + ");");
        }
        return out;
    }
    Matcher xm = Pattern.compile("^(?:XECUTE|X)\\s+(.+)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (xm.matches()) {                               // XECUTE text: the text is translated and run while the program runs
        List<String> xout = new ArrayList<>();
        for (String xitem : splitArgs(xm.group(1))) {
            String xi = xitem.trim(), xc = null;
            int xcol = findOutside(xi, ":");
            if (xcol >= 0) {
                xc = conditionToJava(xi.substring(xcol + 1));
                if (xc == null) return null;
                xi = xi.substring(0, xcol);
            }
            String xv = operandToJava(xi);
            if (xv != null) xv = xv + ", " + curClass + ".class";
            if (xv == null) return null;
            xout.add(xc == null ? "MXec.run(" + xv + ");" : "if (" + xc + ") { MXec.run(" + xv + "); }");
        }
        return xout;
    }
    Matcher opm = Pattern.compile("^(?:OPEN|O)\\s+(.*)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (opm.matches()) {                              // OPEN name:(params):timeout:"PIPE": a file, or a command pipe that Java answers
        List<String> oout = new ArrayList<>();
        for (String oarg : splitArgs(opm.group(1))) {
            List<String> oparts = splitOn(oarg.trim(), ':');
            String devExpr = operandToJava(oparts.get(0));
            if (devExpr == null || oparts.size() < 2) return null;
            String oparams = oparts.get(1).trim();
            if (oparams.startsWith("(") && oparams.endsWith(")")) oparams = oparams.substring(1, oparams.length() - 1);
            String ocommand = null;
            boolean ofixed = false;
            for (String op1 : splitOn(oparams, ':')) {
                String pt = op1.trim();
                String ptl = pt.toLowerCase();
                if (ptl.startsWith("command=")) {
                    ocommand = operandToJava(pt.substring(8));
                    if (ocommand == null) return null;
                } else if (ptl.equals("fixed")) {
                    ofixed = true;
                } else if (!Set.of("wrap", "nowrap", "readonly", "nofixed").contains(ptl) && !ptl.startsWith("chset=") && !ptl.startsWith("exception=")) {
                    return null;
                }
            }
            oout.add(ocommand == null ? "MDev.openFile(" + devExpr + ", " + ofixed + ");" : "MDev.openPipe(" + devExpr + ", " + ocommand + ", " + ofixed + ");");
        }
        return oout;
    }
    Matcher clm = Pattern.compile("^(?:CLOSE|C)\\s+(.*)$", Pattern.CASE_INSENSITIVE).matcher(line);
    if (clm.matches()) {                              // CLOSE name: ends that device
        List<String> cout = new ArrayList<>();
        for (String carg : splitArgs(clm.group(1))) {
            if (findOutside(carg, ":") >= 0) return null;       // CLOSE name:(params) is not supported yet
            String ce = operandToJava(carg);
            if (ce == null) return null;
            cout.add("MDev.close(" + ce + ");");
        }
        return cout;
    }
    Matcher ff = FOR_FOREVER.matcher(line);
    if (ff.matches()) {                               // FOR with no arguments: loop until a QUIT
        quitStack.push("break;");
        List<String> body = translateLine(ff.group(1).trim());
        quitStack.pop();
        if (body == null) return null;
        List<String> out = new ArrayList<>();
        out.add("while (MValue.forever()) {");
        for (String b : body) out.add("    " + b);
        out.add("}");
        return out;
    }
    return null;
}

// the _do method of a generated class: DO @expr looks the label name up here while the program runs
static String dispatcherSource(List<String> names) {
    StringBuilder cases = new StringBuilder();
    for (String nm : names) {
        if (nm.equals("_start")) continue;
        int np = labelParams.getOrDefault(nm, List.of()).size();
        cases.append("            case ").append(jq(nm)).append(" -> ").append(methodName(nm)).append("(false").append(", null".repeat(np)).append(");\n");
    }
    if (cases.length() == 0) return "    static String _do(String _n) { throw new IllegalStateException(" + jq("<LABEL> DO @: this routine has no labels") + "); }\n\n";
    return "    static String _do(String _n) {\n        return switch (_n.trim()) {\n" + cases
        + "            default -> throw new IllegalStateException(\"<LABEL> DO @: no label named \" + _n + \" in this routine\");\n        };\n    }\n\n";
}

// source of a class that runs one XECUTE text; null if the text is not supported yet (called by MXec while the program runs)
public static String xecuteSource(String cls, String text) {
    quitStack.clear();
    pending = null;
    List<String> st = translateLine(text);
    if (st == null) return null;
    StringBuilder sb = new StringBuilder();
    sb.append("public class ").append(cls).append(" {\n");
    sb.append("    static MTree db = MStore.db;\n    static MTree loc = MStore.loc;\n");
    sb.append("    static String _do(String _n) { throw new IllegalStateException(\"<LABEL> DO @ inside XECUTE is not supported yet\"); }\n");
    sb.append("    public static String run() {\n        boolean _wv = false;\n        loc.pushFrame();\n        try {\n");
    for (String s : st) sb.append("            ").append(s).append("\n");
    sb.append("            return \"\";\n        } finally {\n            loc.popFrame();\n        }\n    }\n}\n");
    return sb.toString();
}

static String curClass = "";          // the class being generated (XECUTE call sites name it)
static String ownerPrefix = "";       // while translating XECUTE text: the class whose labels the text may call

// like xecuteSource, but the text may also call labels of the routine that runs it (npar: its labels and their parameter counts)
public static String xecuteSourceFor(String cls, String text, String owner, Map<String, Integer> npar) {
    Map<String, List<String>> saved = labelParams;
    labelParams = new HashMap<>();
    for (Map.Entry<String, Integer> e : npar.entrySet()) labelParams.put(e.getKey(), Collections.nCopies(e.getValue(), "p"));
    ownerPrefix = owner.isEmpty() ? "" : owner + ".";
    try {
        return xecuteSource(cls, text);
    } finally {
        labelParams = saved;
        ownerPrefix = "";
    }
}
static int loopCount = 0;
static boolean lenient = false;
static final Map<String, String> NATIVE_PACKAGES = Map.of("posix", "Posix", "zwr", "MZwr", "mz", "MZ");
static Set<String> neededRoutines = new TreeSet<>();
static Map<String, Integer> labelLine = new LinkedHashMap<>();

// split on one separator char, but not inside quotes or parentheses
static List<String> splitOn(String s, char sep) {
    List<String> parts = new ArrayList<>();
    StringBuilder cur = new StringBuilder();
    boolean inQuote = false;
    int depth = 0;
    for (char c : s.toCharArray()) {
        if (c == '"') inQuote = !inQuote;
        else if (!inQuote && c == '(') depth++;
        else if (!inQuote && c == ')') depth--;
        if (c == sep && !inQuote && depth == 0) {
            parts.add(cur.toString());
            cur.setLength(0);
        } else {
            cur.append(c);
        }
    }
    parts.add(cur.toString());
    return parts;
}

// remove an M comment (a ; outside quotes) from the end of a line
static String stripComment(String line) {
    boolean inQuote = false;
    for (int i = 0; i < line.length(); i++) {
        char c = line.charAt(i);
        if (c == '"') inQuote = !inQuote;
        else if (c == ';' && !inQuote) return line.substring(0, i);
    }
    return line;
}

// which store holds this name: db for ^globals, loc for locals, null if unsupported
static String storeFor(String name) {
    if (GLOBAL_REF.matcher(name).matches()) return "db";
    if (LOCAL_REF.matcher(name).matches()) return "loc";
    return null;
}

// SET a=1,b=2 and SET (a,b)=0 ; null if anything in it isn't supported yet
static List<String> setToJava(String argText) {
    List<String> out = new ArrayList<>();
    for (String arg : splitArgs(argText)) {
        if (arg.trim().startsWith("@") && findOutside(arg, "=") < 0) {     // SET @text: the text is a whole name=value, run while the program runs
            String sx = operandToJava(arg.trim().substring(1));
            if (sx == null) return null;
            out.add("MXec.run(\"S \" + " + sx + ");");
            continue;
        }
        arg = arg.trim();
        int eq = findOutside(arg, "=");
        if (eq < 0) return null;
        String lhs = arg.substring(0, eq).trim();
        String val = operandToJava(arg.substring(eq + 1));
        if (val == null) return null;
        Matcher ex = Pattern.compile("^\\$(?:E|EXTRACT|ZE|ZEXTRACT)\\((.*)\\)$", Pattern.CASE_INSENSITIVE).matcher(lhs);
        if (ex.matches()) {                       // SET $EXTRACT(var,pos)=value: replace that one character
            List<String> ea = splitArgs(ex.group(1));
            if (ea.size() == 3) {                     // SET $EXTRACT(var,from,to)=value: replace that stretch
                String r3 = ea.get(0).trim();
                String s3 = storeFor(r3);
                String k3 = s3 == null ? null : keyToJava(r3);
                String f3 = operandToJava(ea.get(1)), t3 = operandToJava(ea.get(2));
                if (k3 == null || f3 == null || t3 == null) return null;
                out.add(s3 + ".set(" + k3 + ", MValue.setExtractRange(" + s3 + ".getOr(" + k3 + ", \"\"), " + f3 + ", " + t3 + ", " + val + "));");
                continue;
            }
            if (ea.size() != 2) return null;      // the from,to form: not supported yet
            String ref = ea.get(0).trim();
            String xs = storeFor(ref);
            String xk = xs == null ? null : keyToJava(ref);
            String xp = operandToJava(ea.get(1));
            if (xk == null || xp == null) return null;
            out.add(xs + ".set(" + xk + ", MValue.setExtract(" + xs + ".getOr(" + xk + ", \"\"), " + xp + ", " + val + "));");
            continue;
        }
        Matcher px = Pattern.compile("^\\$(?:P|PIECE|ZP|ZPIECE)\\((.*)\\)$", Pattern.CASE_INSENSITIVE).matcher(lhs);
        if (px.matches()) {                       // SET $PIECE(var,delim,n)=value: replace that one piece
            List<String> pa = splitArgs(px.group(1));
            if (pa.size() == 4) {                     // SET $PIECE(var,delim,from,to)=value: replace those pieces
                String r4 = pa.get(0).trim();
                String s4 = storeFor(r4);
                String k4 = s4 == null ? null : keyToJava(r4);
                String d4 = operandToJava(pa.get(1)), f4 = operandToJava(pa.get(2)), t4 = operandToJava(pa.get(3));
                if (k4 == null || d4 == null || f4 == null || t4 == null) return null;
                out.add(s4 + ".set(" + k4 + ", MValue.setPieces(" + s4 + ".getOr(" + k4 + ", \"\"), " + d4 + ", " + f4 + ", " + t4 + ", " + val + "));");
                continue;
            }
            if (pa.size() != 3) return null;      // the from,to form: not supported yet
            String ref = pa.get(0).trim();
            String pst = storeFor(ref);
            String pk = pst == null ? null : keyToJava(ref);
            String pd = operandToJava(pa.get(1));
            String pn = operandToJava(pa.get(2));
            if (pk == null || pd == null || pn == null) return null;
            out.add(pst + ".set(" + pk + ", MValue.setPiece(" + pst + ".getOr(" + pk + ", \"\"), " + pd + ", " + pn + ", " + val + "));");
            continue;
        }
        if (lhs.equalsIgnoreCase("$X")) {           // SET $X=n: tell the output where the cursor is
            out.add("MOut.col = MValue.toNumber(" + val + ").intValue();");
            continue;
        }
        if (lhs.equalsIgnoreCase("$ZTRAP") || lhs.equalsIgnoreCase("$ETRAP")) {      // error traps are not run yet: an error ends the request with its own message
            out.add("// SET $ZTRAP ignored: errors end the request with their message");
            continue;
        }
        if (lhs.equalsIgnoreCase("$ECODE") || lhs.equalsIgnoreCase("$EC")) {      // SET $ECODE=text: raises that error (empty text clears it)
            out.add("MValue.setEcode(" + val + ");");
            continue;
        }
        List<String> targets = (lhs.startsWith("(") && lhs.endsWith(")"))
            ? splitArgs(lhs.substring(1, lhs.length() - 1))
            : List.of(lhs);
        List<String> sets = new ArrayList<>();
        for (String t0 : targets) {
            String t = t0.trim();
            String[] rf = refToJava(t);
            String store = rf == null ? null : rf[0];
            String key = rf == null ? null : rf[1];
            if (key == null) return null;
            sets.add(store + ".set(" + key + ", " + (targets.size() == 1 ? val : "_v") + ");");
        }
        if (targets.size() == 1) {
            out.addAll(sets);
        } else {
            out.add("{");
            out.add("    String _v = " + val + ";");
            for (String s : sets) out.add("    " + s);
            out.add("}");
        }
    }
    return out;
}

static final Pattern DO_CMD = Pattern.compile("^(?:DO|D)\\s+(.+)$", Pattern.CASE_INSENSITIVE);
static final Pattern QUIT_CMD = Pattern.compile("^(?:QUIT|Q)$", Pattern.CASE_INSENSITIVE);
static final Pattern NEW_CMD = Pattern.compile("^(?:NEW|N)\\s+(.*)$", Pattern.CASE_INSENSITIVE);
static Map<String, List<String>> labelParams = new HashMap<>();
static Deque<String> quitStack = new ArrayDeque<>();

static String methodName(String label) {
    return "L_" + label.replace("%", "_pct");
}

// split the first command off a line: [that command, the rest of the line]
static String[] splitFirstCommand(String line) {
    line = line.trim();
    String name = line.split("[ :]", 2)[0].toUpperCase();
    if (name.equals("I") || name.equals("IF") || name.equals("F") || name.equals("FOR") || name.equals("E") || name.equals("ELSE")) {
        return new String[] { line, "" };        // IF and FOR cover the rest of the line
    }
    int sp = findOutside(line, " ");
    if (sp < 0) return new String[] { line, "" };
    if (line.startsWith("  ", sp)) {              // two spaces: this command has no arguments
        return new String[] { line.substring(0, sp), line.substring(sp).trim() };
    }
    int end = findOutside(line.substring(sp + 1), " ");
    if (end < 0) return new String[] { line, "" };
    end += sp + 1;
    return new String[] { line.substring(0, end), line.substring(end).trim() };
}

// translate a whole line of commands; null if any command isn't supported yet
static List<String> translateLine(String line) {
    List<String> out = new ArrayList<>();
    String rest = line.trim();
    while (!rest.isEmpty()) {
        String[] p = splitFirstCommand(rest);
        List<String> st = translateWithPostcond(p[0]);
        if (st == null) return null;
        out.addAll(st);
        rest = p[1];
    }
    return out;
}

static final Pattern POSTCOND = Pattern.compile("^([A-Za-z]+):");

// command:condition args -> run the command only when the condition is true
static List<String> translateWithPostcond(String cmd) {
    Matcher m = POSTCOND.matcher(cmd);
    if (!m.find()) return translateCommand(cmd);
    String after = cmd.substring(m.end());
    int sp = findOutside(after, " ");
    String cond = sp < 0 ? after : after.substring(0, sp);
    String args = sp < 0 ? "" : after.substring(sp).trim();
    String c = conditionToJava(cond);
    if (c == null) return null;
    List<String> inner = translateCommand(args.isEmpty() ? m.group(1) : m.group(1) + " " + args);
    if (inner == null) return null;
    List<String> out = new ArrayList<>();
    out.add("if (" + c + ") {");
    for (String s : inner) out.add("    " + s);
    out.add("}");
    return out;
}

record Src(int no, int level, String text, boolean label) {}

static final Pattern FOR_FOREVER = Pattern.compile("^(?:FOR|F)\\s{2}(.*)$", Pattern.CASE_INSENSITIVE);
static List<Src> pending = null;      // the dot-block lines under the line being translated
static int total = 0, errors = 0, blockCount = 0;

// a line's dot level (each leading . is one DO level) and its text without comments
static Src parseSrc(int no, String raw) {
    String t = stripComment(raw).trim();
    int level = 0;
    while (t.startsWith(".")) {
        level++;
        t = t.substring(1).trim();
    }
    return new Src(no, level, t, false);
}

static List<String> translateOne(Src s, List<Src> kids) {
    total++;
    List<String> out = new ArrayList<>();
    // a backslash followed by u would be read by Java as a unicode escape, even inside a comment
    out.add("// M line " + s.no() + ": " + s.text().replace("\\u", "\\ u"));
    pending = kids.isEmpty() ? null : kids;
    List<String> st = translateLine(s.text());
    boolean blockUnused = pending != null;
    pending = null;
    if (st != null && blockUnused) st = null;     // dot lines under a line that has no DO
    if (st == null) {
        System.err.println("Line " + s.no() + ": not supported yet: " + s.text());
        errors++;
        out.add("// NOT SUPPORTED YET");
        if (lenient) out.add("if (true) throw new IllegalStateException(" + jq("<NOTTRANSLATED> M line " + s.no() + ": " + s.text()) + ");");
    } else {
        out.addAll(st);
    }
    if (blockUnused) translateLines(kids);        // still check its lines, so none hide
    return out;
}

// a group of lines at the same dot level; deeper lines belong to the line above them
static List<String> translateLines(List<Src> lines) {
    List<String> out = new ArrayList<>();
    int i = 0;
    while (i < lines.size()) {
        Src s = lines.get(i++);
        List<Src> kids = new ArrayList<>();
        while (i < lines.size() && lines.get(i).level() > s.level()) kids.add(lines.get(i++));
        out.addAll(translateOne(s, kids));
    }
    return out;
}

static final Pattern DO_ITEM = Pattern.compile("^([A-Za-z%][A-Za-z0-9]*|[0-9]+)(?:\\^([A-Za-z%][A-Za-z0-9]*))?(?:\\((.*)\\))?$");
static final Pattern CALL_EXPR = Pattern.compile("^\\$\\$([A-Za-z%][A-Za-z0-9]*)(?:\\^([A-Za-z%][A-Za-z0-9]*))?(?:\\((.*)\\))?$");
static final Pattern QUIT_VAL = Pattern.compile("^(?:QUIT|Q)\\s+(.+)$", Pattern.CASE_INSENSITIVE);
static final Pattern LABEL_LINE = Pattern.compile(
    "^([A-Za-z%][A-Za-z0-9]*|[0-9]+)(?:\\(([^)]*)\\))?(?:\\s+(.*))?$");

// the names in a label's (a,b,c); null if something odd is in there
static List<String> parseParams(String s) {
    List<String> out = new ArrayList<>();
    if (s == null || s.isBlank()) return out;
    for (String p : s.split(",")) {
        p = p.trim();
        if (!p.matches("[A-Za-z%][A-Za-z0-9]*")) return null;
        out.add(p);
    }
    return out;
}

// Java call for label(args); missing arguments become null; null result if unsupported
static String callToJava(String label, String argText, String routine, boolean wantValue) {
    List<String> params = routine == null ? labelParams.get(label) : routineLabels(routine).get(label);
    if (params == null) {
    if (routine != null) System.err.println(" label " + label + " not found in routine " + routine + ".m");
    return null;
    }
    List<String> args = new ArrayList<>();
    if (argText != null && !argText.trim().isEmpty()) {
        for (String a : splitArgs(argText)) {
            if (a.trim().isEmpty()) { args.add("null"); continue; }
            String t = a.trim();
            if (t.startsWith(".") && t.length() > 1 && !Character.isDigit(t.charAt(1))) {   // .name: pass by reference
                String target = t.substring(1).trim();
                if (!LOCAL_REF.matcher(target).matches()) return null;
                String k = keyToJava(target);
                if (k == null) return null;
                args.add("loc.ref(" + k + ")");
                continue;
            }
            String e = operandToJava(a);
            if (e == null) return null;       // includes .name (pass by reference)
            args.add(e);
        }
    }
    if (args.size() > params.size()) return null;
    while (args.size() < params.size()) args.add("null");
    return (routine == null ? ownerPrefix : rcls(routine) + ".") + methodName(label) + "(" + wantValue + (args.isEmpty() ? "" : ", " + String.join(", ", args)) + ")";
}

// Java expression for a variable's key text; null if a subscript isn't supported yet
static String keyToJava(String ref) {
    int p = ref.indexOf('(');
    if (p < 0) return jq(ref);
    String name = ref.substring(0, p);
    String inner = ref.substring(p + 1, ref.lastIndexOf(')'));
    List<String> subs = new ArrayList<>();
    for (String s : splitArgs(inner)) {
        String e = operandToJava(s);
        if (e == null) return null;
        subs.add(e);
    }
    return "MTree.key(" + jq(name) + ", " + String.join(", ", subs) + ")";
}

static final Set<String> COMMAND_WORDS = Set.of(
    "S", "SET", "W", "WRITE", "D", "DO", "I", "IF", "F", "FOR", "Q", "QUIT", "N", "NEW",
    "K", "KILL", "M", "MERGE", "R", "READ", "U", "USE", "O", "OPEN", "C", "CLOSE",
    "H", "HALT", "HANG", "G", "GOTO", "X", "XECUTE", "L", "LOCK");

static final Pattern FUNC_EXPR = Pattern.compile("^\\$([A-Za-z]+)\\((.*)\\)$");

// $SELECT(c1:v1,c2:v2,...): only the value after the first true condition is evaluated
static String selectToJava(List<String> raw) {
    StringBuilder sb = new StringBuilder();
    for (String r : raw) {
        List<String> cv = splitOn(r, ':');
        if (cv.size() != 2) return null;
        String c = operandToJava(cv.get(0));
        String v = operandToJava(cv.get(1));
        if (c == null || v == null) return null;
        sb.append("MValue.truth(").append(c).append(") ? ").append(v).append(" : ");
    }
    return "(" + sb + "MValue.selectNone())";
}

// $NAME(args) -> Java; null if the function (or its argument form) isn't supported yet
static String functionToJava(String name, String argText) {
    List<String> raw = splitArgs(argText);
    String fn = name.toUpperCase();
    fn = switch (fn) { case "ZL", "ZLENGTH" -> "L"; case "ZE", "ZEXTRACT" -> "E"; case "ZP", "ZPIECE" -> "P"; case "ZTR", "ZTRANSLATE" -> "TR"; case "ZF", "ZFIND" -> "F"; case "ZA", "ZASCII" -> "A"; default -> fn; };
    if (fn.equals("S") || fn.equals("SELECT")) return selectToJava(raw);

    if (!raw.isEmpty() && (raw.get(0).trim().startsWith("@") || raw.get(0).trim().startsWith("^("))) {       // the variable is given by name: $ORDER(@x@(s)), $DATA(@x), ...
        String[] r = refToJava(raw.get(0));
        if (r == null) return null;
        switch (fn) {
            case "G", "GET" -> {
                if (raw.size() == 1) return r[0] + ".getOr(" + r[1] + ", \"\")";
                String d = raw.size() == 2 ? operandToJava(raw.get(1)) : null;
                return d == null ? null : r[0] + ".getOr(" + r[1] + ", " + d + ")";
            }
            case "O", "ORDER" -> {
                if (raw.size() == 2) { String dir = operandToJava(raw.get(1)); return dir == null ? null : r[0] + ".orderDir(" + r[1] + ", " + dir + ")"; } return raw.size() == 1 ? r[0] + ".order(" + r[1] + ")" : null;
            }
            case "D", "DATA" -> {
                return raw.size() == 1 ? r[0] + ".dataStatus(" + r[1] + ")" : null;
            }
            case "Q", "QUERY" -> {
                return raw.size() == 1 ? r[0] + ".query(" + r[1] + ")" : null;
            }
            case "N", "NEXT" -> {
                return raw.size() == 1 ? r[0] + ".next(" + r[1] + ")" : null;
            }
            case "NA", "NAME" -> {
                if (raw.size() == 1) return r[0] + ".nameOf(" + r[1] + ")";
                String c = raw.size() == 2 ? operandToJava(raw.get(1)) : null;
                return c == null ? null : r[0] + ".nameOf(" + r[1] + ", " + c + ")";
            }
            default -> { }
        }
    }

    if (fn.equals("T") || fn.equals("TEXT")) {
        if (raw.size() != 1) return null;
        Matcher tm = Pattern.compile("^([A-Za-z%][A-Za-z0-9]*)?(?:\\+([^\\^]+))?(?:\\^([A-Za-z%][A-Za-z0-9]*))?$").matcher(raw.get(0).trim());
        if (!tm.matches() || (tm.group(1) == null && tm.group(2) == null)) return null;
        String off = tm.group(2) == null ? "\"0\"" : operandToJava(tm.group(2));
        if (off == null) return null;
        String cls = tm.group(3) == null ? "" : rcls(tm.group(3)) + ".";
        return "MValue.text(" + cls + "_SRC, " + cls + "_LBL, " + jq(tm.group(1) == null ? "" : tm.group(1)) + ", " + off + ")";
    }

    if (fn.equals("NA") || fn.equals("NAME")) {
        if (raw.size() != 1 && raw.size() != 2) return null;
        String ref = raw.get(0).trim();
        boolean global = GLOBAL_REF.matcher(ref).matches();
        if (!global && !LOCAL_REF.matcher(ref).matches()) return null;
        String key = keyToJava(ref);
        if (key == null) return null;
        String store = global ? "db" : "loc";
        if (raw.size() == 1) return store + ".nameOf(" + key + ")";
        String cnt = operandToJava(raw.get(1));
        return cnt == null ? null : store + ".nameOf(" + key + ", " + cnt + ")";
    }

    if (fn.equals("N") || fn.equals("NEXT")) {
        if (raw.size() != 1) return null;
        String ref = raw.get(0).trim();
        boolean global = GLOBAL_REF.matcher(ref).matches();
        if (!global && !LOCAL_REF.matcher(ref).matches()) return null;
        String key = keyToJava(ref);
        return key == null ? null : (global ? "db" : "loc") + ".next(" + key + ")";
    }

    if (fn.equals("Q") || fn.equals("QUERY")) {
        if (raw.size() != 1) return null;
        String ref = raw.get(0).trim();
        boolean global = GLOBAL_REF.matcher(ref).matches();
        if (!global && !LOCAL_REF.matcher(ref).matches()) return null;
        String key = keyToJava(ref);
        return key == null ? null : (global ? "db" : "loc") + ".query(" + key + ")";
    }

    if (fn.equals("D") || fn.equals("DATA")) {
        if (raw.size() != 1) return null;
        String ref = raw.get(0).trim();
        boolean global = GLOBAL_REF.matcher(ref).matches();
        if (!global && !LOCAL_REF.matcher(ref).matches()) return null;
        String key = keyToJava(ref);
        return key == null ? null : (global ? "db" : "loc") + ".dataStatus(" + key + ")";
    }

    if (fn.equals("G") || fn.equals("GET") || fn.equals("O") || fn.equals("ORDER")) {
        String ref = raw.get(0).trim();
        boolean global = GLOBAL_REF.matcher(ref).matches();
        if (!global && !LOCAL_REF.matcher(ref).matches()) return null;
        String key = keyToJava(ref);
        if (key == null) return null;
        String store = global ? "db" : "loc";
        if (fn.startsWith("O")) { if (raw.size() == 2) { String dir = operandToJava(raw.get(1)); return dir == null ? null : store + ".orderDir(" + key + ", " + dir + ")"; } return raw.size() == 1 ? store + ".order(" + key + ")" : null; }
        if (raw.size() == 1) return store + ".getOr(" + key + ", \"\")";
        if (raw.size() == 2) {
            String d = operandToJava(raw.get(1));
            return d == null ? null : store + ".getOr(" + key + ", " + d + ")";
        }
        return null;
    }

    List<String> a = new ArrayList<>();
    for (String r : raw) {
        String e = operandToJava(r);
        if (e == null) return null;
        a.add(e);
    }
    String j = String.join(", ", a);
    int n = a.size();
    return switch (fn) {
        case "L", "LENGTH" -> n == 1 ? "MValue.length(" + j + ")" : n == 2 ? "MValue.pieces(" + j + ")" : null;
        case "E", "EXTRACT" -> n >= 1 && n <= 3 ? "MValue.extract(" + j + ")" : null;
        case "P", "PIECE" -> n >= 2 && n <= 4 ? "MValue.piece(" + j + ")" : null;
        case "A", "ASCII" -> n >= 1 && n <= 2 ? "MValue.ascii(" + j + ")" : null;
        case "C", "CHAR" -> n >= 1 ? "MValue.chr(" + j + ")" : null;
        case "ZCH", "ZCHAR" -> n >= 1 ? "MValue.zchar(" + j + ")" : null;
        case "ZM", "ZMESSAGE" -> n == 1 ? "MValue.zmessage(" + j + ")" : null;
        case "QL", "QLENGTH" -> n == 1 ? "MName.ql(" + j + ")" : null;
        case "QS", "QSUBSCRIPT" -> n == 2 ? "MName.qs(" + j + ")" : null;
        case "ZD", "ZDATE" -> n >= 1 && n <= 2 ? "MZ.zdate(" + j + ")" : null;
        case "ZPARSE" -> n >= 1 && n <= 2 ? "MZ.zparse(" + j + ")" : null;
        case "ZSEARCH" -> n == 1 ? "MZ.zsearch(" + j + ")" : null;
        case "ZBITAND" -> n == 2 ? "MValue.zbitand(" + j + ")" : null;
        case "ZTRNLNM" -> n >= 1 ? "MValue.ztrnlnm(" + a.get(0) + ")" : null;
        case "TR", "TRANSLATE" -> n == 2 || n == 3 ? "MValue.translate(" + j + ")" : null;
        case "F", "FIND" -> n == 2 || n == 3 ? "MValue.find(" + j + ")" : null;
        case "J", "JUSTIFY" -> n == 2 || n == 3 ? "MValue.justify(" + j + ")" : null;
        case "FN", "FNUMBER" -> n == 2 || n == 3 ? "MValue.fnumber(" + j + ")" : null;
        case "R", "RANDOM" -> n == 1 ? "MValue.random(" + j + ")" : null;
        default -> null;
    };
}

// M pattern like 3N1"-"4N -> Java regex; null if the pattern isn't supported yet
static String patternToRegex(String p) {
    p = p.trim();
    if (p.isEmpty()) return null;
    StringBuilder re = new StringBuilder("(?s)");
    int i = 0;
    while (i < p.length()) {
        // repeat count: n, n.m, n., .m or .
        int j = i;
        while (j < p.length() && Character.isDigit(p.charAt(j))) j++;
        String lo = p.substring(i, j);
        String quant;
        if (j < p.length() && p.charAt(j) == '.') {
            int k = ++j;
            while (k < p.length() && Character.isDigit(p.charAt(k))) k++;
            String hi = p.substring(j, k);
            quant = "{" + (lo.isEmpty() ? "0" : lo) + "," + hi + "}";
            j = k;
        } else if (lo.isEmpty()) {
            return null;
        } else {
            quant = "{" + lo + "}";
        }
        // what repeats: a quoted string, or one or more pattern letters
        String atom;
        if (j < p.length() && p.charAt(j) == '(') {                    // alternatives: 1(1"(",1"[") means one of these patterns
            int close = j, depth = 0;
            boolean inq = false;
            for (; close < p.length(); close++) {
                char ch = p.charAt(close);
                if (ch == '"') inq = !inq;
                else if (!inq && ch == '(') depth++;
                else if (!inq && ch == ')' && --depth == 0) break;
            }
            if (close >= p.length()) return null;
            List<String> alts = new ArrayList<>();
            for (String alt : splitArgs(p.substring(j + 1, close))) {
                String r = patternToRegex(alt);
                if (r == null) return null;
                alts.add(r.substring(4));                      // drop the leading (?s)
            }
            atom = "(?:" + String.join("|", alts) + ")";
            j = close + 1;
        } else if (j < p.length() && p.charAt(j) == '"') {
            StringBuilder lit = new StringBuilder();
            int k = j + 1;
            while (true) {
                if (k >= p.length()) return null;
                if (p.charAt(k) == '"') {
                    if (k + 1 < p.length() && p.charAt(k + 1) == '"') { lit.append('"'); k += 2; continue; }
                    break;
                }
                lit.append(p.charAt(k++));
            }
            atom = Pattern.quote(lit.toString());
            j = k + 1;
        } else {
            StringBuilder cls = new StringBuilder();
            boolean any = false;
            int k = j;
            while (k < p.length() && "ACELNPU".indexOf(Character.toUpperCase(p.charAt(k))) >= 0) {
                switch (Character.toUpperCase(p.charAt(k))) {
                    case 'A' -> cls.append("A-Za-z");
                    case 'C' -> cls.append("\\x00-\\x1F\\x7F");
                    case 'E' -> any = true;
                    case 'L' -> cls.append("a-z");
                    case 'N' -> cls.append("0-9");
                    case 'P' -> cls.append(" -/:-@\\[-`{-~");
                    default -> cls.append("A-Z");
                }
                k++;
            }
            if (k == j) return null;      // groups like (1N,1A) and other codes: not supported yet
            atom = any ? "." : "[" + cls + "]";
            j = k;
        }
        re.append("(?:").append(atom).append(")").append(quant);
        i = j;
    }
    return re.toString();
}

// HANG: wait this many seconds (fractions allowed)
public static void hang(String seconds) {
    long ms = (long) (MValue.toNumber(seconds).doubleValue() * 1000);
    if (ms <= 0) return;
    System.out.flush();
    try {
        Thread.sleep(ms);
    } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
        throw new IllegalStateException("<HANG> interrupted");
    }
}

// posix.name(args) -> Java call into Posix.java; null if the package or an argument isn't supported yet
static String extCallToJava(String call) {
    Matcher m = Pattern.compile("^([A-Za-z][A-Za-z0-9]*)\\.([A-Za-z][A-Za-z0-9]*)\\((.*)\\)$").matcher(call.trim());
    String pkgClass = m.matches() ? NATIVE_PACKAGES.get(m.group(1).toLowerCase()) : null;
    if (pkgClass == null) return null;
    List<String> args = new ArrayList<>();
    if (!m.group(3).trim().isEmpty()) {
        for (String a : splitArgs(m.group(3))) {
            String t = a.trim();
            if (t.isEmpty()) { args.add("\"\""); continue; }
            if (t.startsWith(".") && t.length() > 1 && !Character.isDigit(t.charAt(1))) {   // .name: by reference
                String target = t.substring(1).trim();
                if (!LOCAL_REF.matcher(target).matches()) return null;
                String k = keyToJava(target);
                if (k == null) return null;
                args.add("loc.ref(" + k + ")");
                continue;
            }
            String e = operandToJava(t);
            if (e == null) return null;
            args.add(e);
        }
    }
    return pkgClass + ".call(loc, " + jq(m.group(2)) + (args.isEmpty() ? "" : ", " + String.join(", ", args)) + ")";
}

// an M number literal is read as a number, so 007 is 7, 1.50 is 1.5 and 0.5 is .5
static String canonNumber(String v) {
    java.math.BigDecimal n = new java.math.BigDecimal(v);
    if (n.signum() == 0) return "0";
    String s = n.stripTrailingZeros().toPlainString();
    if (s.startsWith("0.")) return s.substring(1);
    if (s.startsWith("-0.")) return "-" + s.substring(2);
    return s;
}


static Path inputDir = Path.of(".");
static Map<String, Map<String, List<String>>> routineCache = new HashMap<>();

// the labels (and their parameter names) of routine.m, read from the input file's folder
static Map<String, List<String>> routineLabels(String routine) {
    neededRoutines.add(routine);
    return routineCache.computeIfAbsent(routine, r -> {
        Map<String, List<String>> found = new HashMap<>();
        Path f = routineFile(r);
        if (!Files.exists(f)) {
            System.err.println("  routine file not found: " + f);
            return found;
        }
        try {
            for (String raw : Files.readAllLines(f)) {
                if (raw.isEmpty() || Character.isWhitespace(raw.charAt(0)) || raw.charAt(0) == ';') continue;
                Matcher lm = LABEL_LINE.matcher(stripComment(raw).trim());
                if (!lm.matches()) continue;
                List<String> ps = parseParams(lm.group(2));
                if (ps != null) found.put(lm.group(1), ps);
            }
        } catch (java.io.IOException e) {
            System.err.println("  cannot read " + f);
        }
        return found;
    });
}

static final Pattern INDIRECT = Pattern.compile("^@([A-Za-z%][A-Za-z0-9]*)(?:@\\((.*)\\))?$");

// a variable reference -> {store expression, key expression}; plain names, and @name or @name@(subs); null if unsupported
static String[] refToJava(String ref) {
    ref = ref.trim();
    if (ref.startsWith("^(") && ref.endsWith(")")) {           // naked reference ^(subs): the last global used, minus its last subscript, plus these subscripts
        StringBuilder ns = new StringBuilder();
        for (String s : splitArgs(ref.substring(2, ref.length() - 1))) {
            String e = operandToJava(s);
            if (e == null) return null;
            if (ns.length() > 0) ns.append(", ");
            ns.append(e);
        }
        return new String[] { "db", "db.naked(" + ns + ")" };
    }
    if (ref.startsWith("@$$")) {                       // @$$func(args) or @$$func(args)@(subs): the name comes from a function call
        int open = ref.indexOf('(');
        if (open < 0) return null;
        int depth = 0, close = -1;
        boolean inq = false;
        for (int k = open; k < ref.length(); k++) {
            char ch = ref.charAt(k);
            if (ch == '"') inq = !inq;
            else if (!inq && ch == '(') depth++;
            else if (!inq && ch == ')' && --depth == 0) { close = k; break; }
        }
        if (close < 0) return null;
        String fnExpr = operandToJava(ref.substring(1, close + 1));
        if (fnExpr == null) return null;
        String rest = ref.substring(close + 1);
        StringBuilder fsubs = new StringBuilder();
        if (!rest.isEmpty()) {
            if (!rest.startsWith("@(") || !rest.endsWith(")")) return null;
            for (String s : splitArgs(rest.substring(2, rest.length() - 1))) {
                String e = operandToJava(s);
                if (e == null) return null;
                fsubs.append(", ").append(e);
            }
        }
        return new String[] { "MInd.store(" + fnExpr + ")", "MInd.key(" + fnExpr + fsubs + ")" };
    }
    if (ref.startsWith("@(")) {                        // @(expr): the text of expr names the variable; its subscripts are worked out as the program runs
        int depth = 0, close = -1;
        boolean inq = false;
        for (int k = 1; k < ref.length(); k++) {
            char ch = ref.charAt(k);
            if (ch == '"') inq = !inq;
            else if (!inq && ch == '(') depth++;
            else if (!inq && ch == ')' && --depth == 0) { close = k; break; }
        }
        if (close < 0) return null;
        String ex = operandToJava(ref.substring(2, close));
        if (ex == null) return null;
        String rest = ref.substring(close + 1);
        StringBuilder rsubs = new StringBuilder();
        if (!rest.isEmpty()) {
            if (!rest.startsWith("@(") || !rest.endsWith(")")) return null;
            for (String s : splitArgs(rest.substring(2, rest.length() - 1))) {
                String e = operandToJava(s);
                if (e == null) return null;
                rsubs.append(", ").append(e);
            }
        }
        return new String[] { "MInd.store(" + ex + ")", "MInd.keyEval(" + ex + rsubs + ")" };
    }
    Matcher nm = Pattern.compile("^@([A-Za-z%][A-Za-z0-9]*\\(.*?\\))(?:@\\((.*)\\))?$").matcher(ref);
    if (nm.matches()) {                                // @name(subs) or @name(subs)@(subs): the name is held in a subscripted variable
        String nameExpr2 = operandToJava(nm.group(1));
        if (nameExpr2 == null) return null;
        StringBuilder subs2 = new StringBuilder();
        if (nm.group(2) != null) {
            for (String s : splitArgs(nm.group(2))) {
                String e = operandToJava(s);
                if (e == null) return null;
                subs2.append(", ").append(e);
            }
        }
        return new String[] { "MInd.store(" + nameExpr2 + ")", "MInd.key(" + nameExpr2 + subs2 + ")" };
    }
    Matcher im = INDIRECT.matcher(ref);
    if (im.matches()) {
        String nameExpr = operandToJava(im.group(1));
        if (nameExpr == null) return null;
        StringBuilder subs = new StringBuilder();
        if (im.group(2) != null) {
            for (String s : splitArgs(im.group(2))) {
                String e = operandToJava(s);
                if (e == null) return null;
                subs.append(", ").append(e);
            }
        }
        return new String[] { "MInd.store(" + nameExpr + ")", "MInd.key(" + nameExpr + subs + ")" };
    }
    String store = storeFor(ref);
    String key = store == null ? null : keyToJava(ref);
    return key == null ? null : new String[] { store, key };
}

static boolean routineExists(String r) {
    Path f = routineFile(r);
    if (Files.exists(f)) { neededRoutines.add(r); return true; }
    System.err.println("  routine file not found: " + f);
    return false;
}

// %ZTLOAD is stored in ZTLOAD.m; its class is R__pctZTLOAD (the % can't be in a Java name)
static Path routineFile(String r) {
    Path f = inputDir.resolve(r + ".m");
    if (ROUTINE_FILES.containsKey(r)) f = inputDir.resolve(ROUTINE_FILES.get(r) + ".m");
    else if (!Files.exists(f) && r.startsWith("%")) f = inputDir.resolve(r.substring(1) + ".m");
    return f;
}

static final Map<String, String> ROUTINE_FILES = Map.of("%DT", "DIDT", "%DTC", "DIDTC", "%ZOSV", "ZOSVGUX", "%ZISH", "ZISHGUX", "%DATE", "PCTDATE");

static String rcls(String r) {
    return "R_" + r.replace("%", "_pct");
}

void main(String[] args) throws Exception {
    if (args.length < 2) {
        System.err.println("Usage: java Translator.java <input.m> <Output.java>");
        return;
    }
    lenient = args.length > 2 && args[2].equals("--lenient");
    inputDir = Path.of(args[0]).toAbsolutePath().getParent(); List<String> lines = Files.readAllLines(Path.of(args[0]));
    String cls = Path.of(args[1]).getFileName().toString().replace(".java", "");
    curClass = cls;

    // a line starting in column 1 is a label: name, optional (params), optional code after it
    List<Src> recs = new ArrayList<>();
    for (int i = 0; i < lines.size(); i++) {
        String raw = lines.get(i);
        Src s = parseSrc(i + 1, raw);
        if (s.text().isEmpty()) continue;
        boolean colOne = s.level() == 0 && !Character.isWhitespace(raw.charAt(0));
        Matcher lm = LABEL_LINE.matcher(s.text());
        boolean dotted = colOne && lm.matches() && lm.group(3) != null && lm.group(3).trim().startsWith(".");
        if (dotted) {                                 // a label in front of dot lines (XXE ..S x=1): the line stays in its block, the label is not a method of its own
            recs.add(parseSrc(s.no(), lm.group(3)));
            continue;
        }
        List<String> ps = (colOne && lm.matches()) ? parseParams(lm.group(2)) : null;
        if (ps != null) {
            labelParams.put(lm.group(1), ps); labelLine.putIfAbsent(lm.group(1), i);
            if (lm.group(2) == null && lm.group(3) != null && !lm.group(3).isBlank()
                    && COMMAND_WORDS.contains(lm.group(1).toUpperCase())) {
                System.err.println("Line " + (i + 1) + ": warning: \"" + lm.group(1)
                    + "\" starts in column 1, so M reads it as a label, not a command."
                    + " Commands need a leading space.");
            }
            recs.add(new Src(s.no(), 0, lm.group(1), true));
            String code = lm.group(3);
            if (code != null && !code.isBlank()) recs.add(new Src(s.no(), 0, code.trim(), false));
        } else {
            recs.add(new Src(s.no(), s.level(), s.text(), false));
        }
    }

    LinkedHashMap<String, List<String>> methods = new LinkedHashMap<>();
    String current = "_start";
    methods.put(current, new ArrayList<>());
    int idx = 0;
    while (idx < recs.size()) {
        Src s = recs.get(idx++);
        if (s.label()) {
            boolean hasCode = idx < recs.size() && recs.get(idx).no() == s.no();
            if (!hasCode) total++;
            current = s.text();
            methods.put(current, new ArrayList<>());
            continue;
        }
        List<Src> kids = new ArrayList<>();
        while (idx < recs.size() && recs.get(idx).level() > s.level()) kids.add(recs.get(idx++));
        for (String st : translateOne(s, kids)) methods.get(current).add("        " + st);
    }

    StringBuilder review = new StringBuilder();
    for (Map.Entry<String, List<String>> e : methods.entrySet()) {
        review.append("// ---- method ").append(methodName(e.getKey())).append("\n");
        for (String st : e.getValue()) review.append(st).append("\n");
    }
    Path reviewFile = Path.of(args[1] + ".review.txt");
    Files.writeString(reviewFile, review.toString());

    if (errors > 0 && !lenient) {
        System.err.println((total - errors) + " of " + total + " lines translated, "
            + errors + " not supported, so no program was written.");
        System.err.println("Translated lines are in " + reviewFile);
        return;
    }

    StringBuilder out = new StringBuilder();
    out.append("public class ").append(cls).append(" {\n");
    out.append("    static MTree db = MStore.db;\n");
    out.append("    static MTree loc = MStore.loc;\n\n");
    out.append("    static final String[] _SRC = {\n");
    for (String l : lines) out.append("        ").append(jq(l)).append(",\n");
    out.append("    };\n");
    out.append("    static final java.util.Map<String, Integer> _LBL = new java.util.HashMap<>();\n");
    out.append("    static {\n");
    for (Map.Entry<String, Integer> e : labelLine.entrySet())
        out.append("        _LBL.put(").append(jq(e.getKey())).append(", ").append(e.getValue()).append(");\n");
    out.append("    }\n\n");
    out.append("    static final java.util.Map<String, Integer> _NPAR = new java.util.HashMap<>();\n");
    out.append("    static {\n");
    for (Map.Entry<String, List<String>> e : labelParams.entrySet())
        out.append("        _NPAR.put(").append(jq(e.getKey())).append(", ").append(e.getValue().size()).append(");\n");
    out.append("    }\n\n");
    List<String> names = new ArrayList<>(methods.keySet());
    for (int k = 0; k < names.size(); k++) {
        String nm = names.get(k);
        List<String> ps = labelParams.getOrDefault(nm, List.of());
        List<String> b = methods.get(nm);
        StringBuilder sig = new StringBuilder("boolean _wv");
        for (int j = 0; j < ps.size(); j++) sig.append(", ").append("String _a").append(j);
        out.append("    static String ").append(methodName(nm)).append("(").append(sig).append(") {\n");
        out.append("        boolean _tst = MValue.test;\n        loc.pushFrame();\n");
        out.append("        try {\n");
        for (int j = 0; j < ps.size(); j++) {
            out.append("            loc.bindParam(").append(jq(ps.get(j))).append(", _a").append(j).append(");\n");
        }
        for (String st : b) out.append("    ").append(st).append("\n");
        boolean quits = !b.isEmpty() && b.get(b.size() - 1).trim().startsWith("return ");
        if (!quits) {
            if (k + 1 < names.size()) {
                String nx = names.get(k + 1);
                String nulls = String.join(", ", Collections.nCopies(
                    labelParams.getOrDefault(nx, List.of()).size(), "null"));
                out.append("            return ").append(methodName(nx)).append("(_wv").append(nulls.isEmpty() ? "" : ", " + nulls)
                   .append(");   // M falls through to the next label\n");
            } else {
                out.append("            return \"\";\n");
            }
        }
        out.append("        } finally {\n");
        out.append("            loc.popFrame();\n            MValue.test = _tst;\n");
        out.append("        }\n");
        out.append("    }\n\n");
    }
    out.append(dispatcherSource(names));
    out.append("    public static void main(String[] args) {\n");
    out.append("        ").append(methodName("_start")).append("(false);\n");
    out.append("    }\n}\n");
    Files.writeString(Path.of(args[1]), out.toString());
    Path outDir = Path.of(args[1]).toAbsolutePath().getParent();
    for (String r : new ArrayList<>(neededRoutines)) {         // a stand-in class for every routine we call but have not translated
        String rc = rcls(r);
        Path stub = outDir.resolve(rc + ".java");
        if (rc.equals(cls) || Files.exists(stub) || !Files.exists(routineFile(r))) continue;
        StringBuilder sb = new StringBuilder("// stand-in: routine " + r + " has not been translated yet\npublic class " + rc + " {\n");
        sb.append("    static String _gone() { throw new IllegalStateException(").append(jq("<NOTTRANSLATED> routine " + r + " has not been translated yet")).append("); }\n");
        sb.append("    static String L__start(boolean _wv) { return _gone(); }\n");
        for (Map.Entry<String, List<String>> e : routineLabels(r).entrySet()) {
            StringBuilder sig = new StringBuilder("boolean _wv");
            for (int j = 0; j < e.getValue().size(); j++) sig.append(", String _a").append(j);
            sb.append("    static String ").append(methodName(e.getKey())).append("(").append(sig).append(") { return _gone(); }\n");
        }
        sb.append("}\n");
        Files.writeString(stub, sb.toString());
    }
    System.out.println("Wrote " + args[1] + " (" + total + " lines)");
}