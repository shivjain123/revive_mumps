import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MValue {
    private static final Pattern LEADING_NUM =
        Pattern.compile("^([+-]*)(\\d+\\.?\\d*|\\.\\d+)");

    // M reads the leading number of a string; no number at all means 0
    public static BigDecimal toNumber(String s) {
        if (s == null) return BigDecimal.ZERO;
        Matcher m = LEADING_NUM.matcher(s);
        if (!m.find()) return BigDecimal.ZERO;
        String digits = m.group(2);
        if (digits.endsWith(".")) digits = digits.substring(0, digits.length() - 1);
        BigDecimal n = new BigDecimal(digits);
        long minuses = m.group(1).chars().filter(c -> c == '-').count();
        return (minuses % 2 == 1) ? n.negate() : n;
    }

    // M's number text: no trailing zeros, no leading zero on fractions (.5 and -.5)
    static String canon(BigDecimal n) {
        String s = n.stripTrailingZeros().toPlainString();
        if (s.startsWith("0.")) return s.substring(1);
        if (s.startsWith("-0.")) return "-" + s.substring(2);
        return s;
    }

    private static String str(String s) { return s == null ? "" : s; }
    private static String bool(boolean b) { return b ? "1" : "0"; }

    private static BigDecimal divisor(String b) {
        BigDecimal d = toNumber(b);
        if (d.signum() == 0) throw new ArithmeticException("<DIVIDE> division by zero");
        return d;
    }

    public static String add(String a, String b) { return canon(toNumber(a).add(toNumber(b))); }
    public static String sub(String a, String b) { return canon(toNumber(a).subtract(toNumber(b))); }
    public static String mul(String a, String b) { return canon(toNumber(a).multiply(toNumber(b))); }

    public static String div(String a, String b) {
        return canon(toNumber(a).divide(divisor(b), MathContext.DECIMAL64));
    }

    // \ integer division (cuts toward zero)
    public static String idiv(String a, String b) {
        return canon(toNumber(a).divideToIntegralValue(divisor(b)));
    }

    // # modulo (the result takes the sign of the divisor)
    public static String mod(String a, String b) {
        BigDecimal x = toNumber(a), y = divisor(b);
        BigDecimal q = x.divide(y, 0, RoundingMode.FLOOR);
        return canon(x.subtract(y.multiply(q)));
    }

    public static String concat(String a, String b) { return str(a) + str(b); }

    // = compares as text, < and > compare as numbers; all give "1" or "0"
    public static String eq(String a, String b) { return bool(str(a).equals(str(b))); }
    public static String lt(String a, String b) { return bool(toNumber(a).compareTo(toNumber(b)) < 0); }
    public static String gt(String a, String b) { return bool(toNumber(a).compareTo(toNumber(b)) > 0); }
    public static String and(String a, String b) { return bool(truth(a) && truth(b)); }
    public static String or(String a, String b) { return bool(truth(a) || truth(b)); }
    public static String not(String a) { return bool(!truth(a)); }

    // an IF or postconditional is true when the value's number is not 0
    public static boolean truth(String s) { return toNumber(s).signum() != 0; }

    public static boolean greaterThan(String a, String b) {
        return toNumber(a).compareTo(toNumber(b)) > 0;
    }

    public static boolean inRange(String v, String step, String end) {
        int dir = toNumber(step).signum();
        int c = toNumber(v).compareTo(toNumber(end));
        return dir >= 0 ? c <= 0 : c >= 0;
    }

    public static String length(String s) { return String.valueOf(str(s).length()); }

    // $LENGTH(s,d): how many pieces s has when split on d (0 for an empty string)
    public static String pieces(String s, String d) {
        s = str(s); d = str(d);
        if (s.isEmpty() || d.isEmpty()) return "0";
        int count = 1, i = 0;
        while ((i = s.indexOf(d, i)) >= 0) { count++; i += d.length(); }
        return String.valueOf(count);
    }

    public static String extract(String s) { return extract(s, "1", "1"); }
    public static String extract(String s, String from) { return extract(s, from, from); }
    public static String extract(String s, String from, String to) {
        s = str(s);
        int f = Math.max(toNumber(from).intValue(), 1);
        int t = Math.min(toNumber(to).intValue(), s.length());
        return f > t ? "" : s.substring(f - 1, t);
    }

    public static String piece(String s, String d) { return piece(s, d, "1", "1"); }
    public static String piece(String s, String d, String from) { return piece(s, d, from, from); }
    public static String piece(String s, String d, String from, String to) {
        s = str(s); d = str(d);
        if (d.isEmpty()) return "";
        java.util.List<String> parts = new java.util.ArrayList<>();
        int i = 0, k;
        while ((k = s.indexOf(d, i)) >= 0) {
            parts.add(s.substring(i, k));
            i = k + d.length();
        }
        parts.add(s.substring(i));
        int f = Math.max(toNumber(from).intValue(), 1);
        int t = Math.min(toNumber(to).intValue(), parts.size());
        return f > t ? "" : String.join(d, parts.subList(f - 1, t));
    }

    public static String ascii(String s) { return ascii(s, "1"); }
    public static String ascii(String s, String n) {
        s = str(s);
        int i = toNumber(n).intValue();
        return (i < 1 || i > s.length()) ? "-1" : String.valueOf((int) s.charAt(i - 1));
    }

    public static String chr(String... codes) {
        StringBuilder sb = new StringBuilder();
        for (String c : codes) {
            int v = toNumber(c).intValue();
            if (v >= 0) sb.append((char) v);
        }
        return sb.toString();
    }

    private static final java.util.Random RNG = new java.util.Random();
    public static String random(String n) {
        int m = toNumber(n).intValue();
        if (m < 1) throw new ArithmeticException("<FNUMARG> $RANDOM needs a positive number");
        return String.valueOf(RNG.nextInt(m));
    }

    public static String selectNone() {
        throw new IllegalStateException("<SELECT> no condition was true");
    }

    // M's $TEST: the result of the last IF that had a condition
    public static boolean test = false;

    // always true, but Java can't tell: a FOR loop with no end that is left only by GOTO still lets the code after it compile
    public static boolean forever() { return true; }

    // $TRANSLATE(s,from,to): each char found in from becomes the char at the same spot in to, or is deleted if to is shorter
    public static String translate(String s, String from) { return translate(s, from, ""); }
    public static String translate(String s, String from, String to) {
        s = str(s); from = str(from); to = str(to);
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < s.length(); k++) {
            char c = s.charAt(k);
            int i = from.indexOf(c);
            if (i < 0) sb.append(c);
            else if (i < to.length()) sb.append(to.charAt(i));
        }
        return sb.toString();
    }

    // $FNUMBER(n,codes[,decimals]): codes are "," commas, "+" plus sign, "-" hide minus, "T" trailing sign, "P" parentheses
    public static String fnumber(String s, String codes) { return fnumberOf(s, codes, -1); }
    public static String fnumber(String s, String codes, String decimals) {
        int d = toNumber(decimals).intValue();
        if (d < 0) throw new IllegalArgumentException("<FNUMARG> $FNUMBER decimals must not be negative");
        return fnumberOf(s, codes, d);
    }

    private static String fnumberOf(String s, String codes, int d) {
        codes = str(codes).toUpperCase();
        for (char c : codes.toCharArray()) {
            if ("+-,TP".indexOf(c) < 0) throw new IllegalArgumentException("<FNUMARG> $FNUMBER: unknown code " + c);
        }
        boolean plus = codes.contains("+"), noMinus = codes.contains("-");
        boolean trail = codes.contains("T"), paren = codes.contains("P");
        if ((paren && trail) || (plus && noMinus)) {
            throw new IllegalArgumentException("<FNUMARG> $FNUMBER: these codes cannot be combined");
        }
        BigDecimal n = toNumber(s);
        if (d >= 0) n = n.setScale(d, RoundingMode.HALF_UP);
        boolean neg = n.signum() < 0;
        String body = d >= 0 ? n.abs().toPlainString() : canon(n.abs());
        if (codes.contains(",")) {
            int dot = body.indexOf('.');
            String ip = dot < 0 ? body : body.substring(0, dot);
            String fp = dot < 0 ? "" : body.substring(dot);
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < ip.length(); i++) {
                if (i > 0 && (ip.length() - i) % 3 == 0) sb.append(',');
                sb.append(ip.charAt(i));
            }
            body = sb + fp;
        }
        if (paren) return neg ? "(" + body + ")" : body + " ";
        String sign = neg ? (noMinus ? "" : "-") : (plus ? "+" : "");
        if (trail) return body + (sign.isEmpty() ? " " : sign);
        return sign + body;
    }

    // $TEXT(label+offset): the source line; +n alone means line n of the routine; "" if there is no such line
    public static String text(String[] src, java.util.Map<String, Integer> lbl, String label, String offset) {
        int n = toNumber(offset).intValue();
        int idx;
        if (label.isEmpty()) {
            idx = n - 1;
        } else {
            Integer b = lbl.get(label);
            if (b == null) return "";
            idx = b + n;
        }
        return idx < 0 || idx >= src.length ? "" : src[idx];
    }

    // $JUSTIFY(s,width): pad with spaces on the left; a longer text is never cut
    public static String justify(String s, String width) {
        s = str(s);
        int w = toNumber(width).intValue();
        return s.length() >= w ? s : " ".repeat(w - s.length()) + s;
    }

    // $JUSTIFY(n,width,decimals): round the number to that many decimals (halves go away from zero), then pad
    public static String justify(String s, String width, String decimals) {
        int d = toNumber(decimals).intValue();
        if (d < 0) throw new IllegalArgumentException("<FNUMARG> $JUSTIFY decimals must not be negative");
        String text = toNumber(s).setScale(d, RoundingMode.HALF_UP).toPlainString();
        return justify(text, width);
    }

    // $FIND(s,sub,start): the position just after the first match at or after start; 0 if there is none
    public static String find(String s, String sub) { return find(s, sub, "1"); }
    public static String find(String s, String sub, String start) {
        s = str(s); sub = str(sub);
        int st = Math.max(toNumber(start).intValue(), 1);
        if (sub.isEmpty()) return String.valueOf(st);
        int i = st - 1 > s.length() ? -1 : s.indexOf(sub, st - 1);
        return i < 0 ? "0" : String.valueOf(i + sub.length() + 1);
    }

    // ** exponent: whole exponents are exact; fractions go through a double
    public static String pow(String a, String b) {
        BigDecimal x = toNumber(a), y = toNumber(b);
        if (y.stripTrailingZeros().scale() <= 0 && y.abs().compareTo(new BigDecimal(1000)) <= 0) {
            int e = y.intValueExact();
            if (e >= 0) return canon(x.pow(e));
            if (x.signum() == 0) throw new ArithmeticException("<DIVIDE> zero to a negative power");
            return canon(BigDecimal.ONE.divide(x.pow(-e), MathContext.DECIMAL64));
        }
        double d = Math.pow(x.doubleValue(), y.doubleValue());
        if (Double.isNaN(d) || Double.isInfinite(d)) {
            throw new ArithmeticException("<ILLEGAL NUMBER> result of ** is not a number");
        }
        return canon(new BigDecimal(d, MathContext.DECIMAL64));
    }
    
    // M pattern match: the whole string must fit the pattern (already turned into a regex)
    public static String matches(String s, String regex) {
        return bool(str(s).matches(regex));
    }

    // $H: days since 31 Dec 1840, a comma, then seconds since midnight
    public static String horolog() {
        java.time.LocalDateTime now = java.time.LocalDateTime.now();
        long days = java.time.temporal.ChronoUnit.DAYS.between(
            java.time.LocalDate.of(1840, 12, 31), now.toLocalDate());
        return days + "," + now.toLocalTime().toSecondOfDay();
    }

    // ]] sorts after: numbers come before text, numbers by value, text by character codes
    private static final Pattern CANON_NUM = Pattern.compile("-?(0|[1-9]\\d*)(\\.\\d*[1-9])?|-?\\.\\d*[1-9]");
    public static String sortsAfter(String a, String b) {
        a = str(a); b = str(b);
        boolean na = CANON_NUM.matcher(a).matches(), nb = CANON_NUM.matcher(b).matches();
        int c;
        if (na && nb) c = new BigDecimal(a).compareTo(new BigDecimal(b));
        else if (na) c = -1;
        else if (nb) c = 1;
        else c = a.compareTo(b);
        return bool(c > 0);
    }

    // SET $EXTRACT(s,from,to)=v: replace characters from..to with v (pad with spaces if s is too short)
    public static String setExtractRange(String s, String from, String to, String v) {
        s = str(s); v = str(v);
        int f = toNumber(from).intValue(), t = toNumber(to).intValue();
        if (f < 1) throw new IllegalArgumentException("<SETEXTRACT> position must be 1 or more");
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < f - 1) sb.append(' ');
        int end = Math.max(Math.min(t, sb.length()), f - 1);
        sb.replace(f - 1, end, v);
        return sb.toString();
    }

    // SET $PIECE(s,d,from,to)=v: replace pieces from..to with v (pad with empty pieces if s has fewer)
    public static String setPieces(String s, String d, String from, String to, String v) {
        s = str(s); d = str(d); v = str(v);
        int f = toNumber(from).intValue(), t = toNumber(to).intValue();
        if (f < 1) throw new IllegalArgumentException("<SETPIECE> position must be 1 or more");
        if (d.isEmpty()) throw new IllegalArgumentException("<SETPIECE> the delimiter must not be empty");
        java.util.List<String> parts = new java.util.ArrayList<>();
        int i = 0, k;
        while ((k = s.indexOf(d, i)) >= 0) {
            parts.add(s.substring(i, k));
            i = k + d.length();
        }
        parts.add(s.substring(i));
        while (parts.size() < f) parts.add("");
        int end = Math.min(Math.max(t, f), parts.size());
        parts.subList(f - 1, end).clear();
        parts.add(f - 1, v);
        return String.join(d, parts);
    }

    // $ECODE: SET $ECODE=text raises that error (an empty text clears it); reading gives the last text
    public static String ecode = "";
    public static void setEcode(String v) {
        ecode = str(v);
        if (!ecode.isEmpty()) throw new IllegalStateException("<ECODE> " + ecode);
    }

    // $ZTRNLNM(name): the environment variable of that name, or ""
    public static String ztrnlnm(String name) {
        String v = System.getenv(str(name));
        return v == null ? "" : v;
    }

    // ] follows: true when the left text sorts after the right text (character codes, left to right)
    public static String follows(String a, String b) { return bool(str(a).compareTo(str(b)) > 0); }

    // SET $PIECE(s,d,n)=v: replace piece n (pad with delimiters if s has fewer pieces)
    public static String setPiece(String s, String d, String pos, String v) {
        s = str(s); d = str(d); v = str(v);
        int p = toNumber(pos).intValue();
        if (p < 1) throw new IllegalArgumentException("<SETPIECE> position must be 1 or more");
        if (d.isEmpty()) throw new IllegalArgumentException("<SETPIECE> the delimiter must not be empty");
        java.util.List<String> parts = new java.util.ArrayList<>();
        int i = 0, k;
        while ((k = s.indexOf(d, i)) >= 0) {
            parts.add(s.substring(i, k));
            i = k + d.length();
        }
        parts.add(s.substring(i));
        while (parts.size() < p) parts.add("");
        parts.set(p - 1, v);
        return String.join(d, parts);
    }

    // [ contains: true when the left text has the right text somewhere inside it
    public static String contains(String a, String b) { return bool(str(a).contains(str(b))); }

    // SET $EXTRACT(s,pos)=v: replace the character at pos with v (pad with spaces if pos is past the end)
    public static String setExtract(String s, String pos, String v) {
        s = str(s);
        v = str(v);
        int p = toNumber(pos).intValue();
        if (p < 1) throw new IllegalArgumentException("<SETEXTRACT> position must be 1 or more");
        StringBuilder sb = new StringBuilder(s);
        while (sb.length() < p - 1) sb.append(' ');
        sb.replace(p - 1, Math.min(p, sb.length()), v);
        return sb.toString();
    }

    // $ZCHAR: single bytes from codes 0 to 255
    public static String zchar(String... codes) {
        StringBuilder sb = new StringBuilder();
        for (String c : codes) {
            int v = toNumber(c).intValue();
            if (v < 0 || v > 255) throw new IllegalArgumentException("<ZCHAR> code must be 0 to 255");
            sb.append((char) v);
        }
        return sb.toString();
    }

    private static final java.util.Map<Integer, String> ERRNO = java.util.Map.ofEntries(
        java.util.Map.entry(1, "Operation not permitted"),
        java.util.Map.entry(2, "No such file or directory"),
        java.util.Map.entry(3, "No such process"),
        java.util.Map.entry(4, "Interrupted system call"),
        java.util.Map.entry(5, "Input/output error"),
        java.util.Map.entry(9, "Bad file descriptor"),
        java.util.Map.entry(11, "Resource temporarily unavailable"),
        java.util.Map.entry(12, "Cannot allocate memory"),
        java.util.Map.entry(13, "Permission denied"),
        java.util.Map.entry(17, "File exists"),
        java.util.Map.entry(18, "Invalid cross-device link"),
        java.util.Map.entry(20, "Not a directory"),
        java.util.Map.entry(21, "Is a directory"),
        java.util.Map.entry(22, "Invalid argument"),
        java.util.Map.entry(24, "Too many open files"),
        java.util.Map.entry(28, "No space left on device"),
        java.util.Map.entry(30, "Read-only file system"),
        java.util.Map.entry(36, "File name too long"),
        java.util.Map.entry(39, "Directory not empty"),
        java.util.Map.entry(40, "Too many levels of symbolic links"));

    // $ZMESSAGE(n): the text for a Linux error number
    public static String zmessage(String n) {
        int e = toNumber(n).intValue();
        if (e == 0) return "Success";
        String s = ERRNO.get(e);
        return s != null ? s : "Unknown error " + e;
    }

    // $ZBITAND: AND two bit strings of the same length (first byte = unused-bit count, kept as is)
    public static String zbitand(String a, String b) {
        a = str(a);
        b = str(b);
        if (a.isEmpty() || a.length() != b.length() || a.charAt(0) != b.charAt(0)) {
            throw new IllegalArgumentException("<ZBITAND> bit strings must have the same length and first byte");
        }
        StringBuilder sb = new StringBuilder();
        sb.append(a.charAt(0));
        for (int i = 1; i < a.length(); i++) sb.append((char) (a.charAt(i) & b.charAt(i)));
        return sb.toString();
    }
}