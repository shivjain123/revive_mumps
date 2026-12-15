import java.io.BufferedReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

// loads a ZWR export (lines like ^DPT(1,0)="text") into the global store; called from M as $&zwr.load(file)
public class MZwr {
    public static int skipped = 0;

    public static String call(MTree loc, String fn, String... args) {
        try {
            return switch (fn) {
                case "load" -> {
                    if (args.length != 1) throw new IllegalArgumentException("<EXTCALL> zwr.load needs a file name");
                    yield String.valueOf(load(args[0]));
                }
                case "skipped" -> String.valueOf(skipped);
                default -> throw new IllegalStateException("<EXTCALL> zwr." + fn + " is not implemented");
            };
        } catch (java.io.IOException e) {
            throw new IllegalStateException("<EXTCALL> zwr." + fn + " failed: " + e.getMessage());
        }
    }

    // returns how many values were loaded; lines that are not plain values (or have odd subscripts) are counted in skipped
    public static int load(String file) throws java.io.IOException {
        int n = 0;
        skipped = 0;
        try (BufferedReader r = Files.newBufferedReader(Path.of(file), StandardCharsets.ISO_8859_1)) {
            String line;
            while ((line = r.readLine()) != null) {
                if (!line.startsWith("^")) continue;          // the two header lines
                int eq = nameEnd(line);
                String value = null;
                if (eq >= 0) {
                    try {
                        value = parseValue(line.substring(eq + 1));
                    } catch (NumberFormatException e) {
                        value = null;
                    }
                }
                if (value == null) {
                    skipped++;
                    continue;
                }
                MStore.db.set(MTree.rebuild(MTree.parts(line.substring(0, eq))), value);
                n++;
            }
        }
        return n;
    }

    // index of the = that ends the variable name, or -1
    private static int nameEnd(String s) {
        int i = 0;
        while (i < s.length() && s.charAt(i) != '(' && s.charAt(i) != '=') i++;
        if (i >= s.length()) return -1;
        if (s.charAt(i) == '=') return i;
        int depth = 0;
        boolean inq = false;
        for (; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '"') inq = !inq;
            else if (!inq && c == '(') depth++;
            else if (!inq && c == ')' && --depth == 0) return i + 1 < s.length() && s.charAt(i + 1) == '=' ? i + 1 : -1;
        }
        return -1;
    }

    // "text", a number, or pieces joined with _ such as "a"_$C(10)_"b"; null if it is something else
    private static String parseValue(String v) {
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < v.length()) {
            char c = v.charAt(i);
            if (c == '"') {
                i++;
                while (true) {
                    if (i >= v.length()) return null;
                    char d = v.charAt(i++);
                    if (d != '"') {
                        out.append(d);
                    } else if (i < v.length() && v.charAt(i) == '"') {
                        out.append('"');
                        i++;
                    } else {
                        break;
                    }
                }
            } else if (v.startsWith("$C(", i) || v.startsWith("$ZCH(", i)) {
                int open = v.indexOf('(', i), close = v.indexOf(')', open);
                if (close < 0) return null;
                for (String code : v.substring(open + 1, close).split(",")) out.append((char) Integer.parseInt(code.trim()));
                i = close + 1;
            } else {
                int j = v.indexOf('_', i);
                if (j < 0) j = v.length();
                String num = v.substring(i, j);
                if (!num.matches("-?(\\d+\\.?\\d*|\\.\\d+)")) return null;
                out.append(num);
                i = j;
            }
            if (i < v.length()) {
                if (v.charAt(i) != '_') return null;
                i++;
            }
        }
        return out.toString();
    }
}