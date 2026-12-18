import java.nio.file.*;
import java.time.LocalDate;
import java.util.regex.*;

// $ZDATE, $ZPARSE and $ZSEARCH, the GT.M functions DataBallet uses for dates and file names
public class MZ {
    static final String[] DAYS = { "MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN" };
    static final String[] MONS = { "JAN", "FEB", "MAR", "APR", "MAY", "JUN", "JUL", "AUG", "SEP", "OCT", "NOV", "DEC" };
    static final String[] MONTHS = { "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE", "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER" };
    static final Pattern CODES = Pattern.compile("YEAR|YY|MONTH|MON|MM|DAY|DD|24|12|60|SS|AM|PM");

    public static String zdate(String h) {
        return zdate(h, "DD-MON-YEAR");
    }

    // h is "days,seconds" ($HOROLOG) or just days; day 47117 is 1 Jan 1970
    public static String zdate(String h, String fmt) {
        String[] hp = h.trim().split(",", 2);
        long days;
        long secs = 0;
        try {
            days = Long.parseLong(hp[0].trim().split("\\.")[0]);
            if (hp.length > 1 && !hp[1].isBlank()) secs = Long.parseLong(hp[1].trim().split("\\.")[0]);
        } catch (NumberFormatException e) {
            throw new IllegalStateException("<ZDATE> not a $HOROLOG value: " + h);
        }
        LocalDate d = LocalDate.of(1970, 1, 1).plusDays(days - 47117);
        long hh = secs / 3600, mm = secs / 60 % 60, ss = secs % 60;
        Matcher m = CODES.matcher(fmt);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String r = switch (m.group()) {
                case "YEAR" -> String.format("%04d", d.getYear());
                case "YY" -> String.format("%02d", d.getYear() % 100);
                case "MONTH" -> MONTHS[d.getMonthValue() - 1];
                case "MON" -> MONS[d.getMonthValue() - 1];
                case "MM" -> String.format("%02d", d.getMonthValue());
                case "DAY" -> DAYS[d.getDayOfWeek().getValue() - 1];
                case "DD" -> String.format("%02d", d.getDayOfMonth());
                case "24" -> String.format("%02d", hh);
                case "12" -> String.format("%02d", hh % 12 == 0 ? 12 : hh % 12);
                case "60" -> String.format("%02d", mm);
                case "SS" -> String.format("%02d", ss);
                default -> hh < 12 ? "AM" : "PM";
            };
            m.appendReplacement(sb, Matcher.quoteReplacement(r));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    public static String zparse(String file) {
        return zparse(file, "");
    }

    // type: "" (the full path), DIRECTORY, NAME, TYPE (the extension with its dot)
    public static String zparse(String file, String type) {
        String full;
        try {
            full = Path.of(file).toAbsolutePath().normalize().toString().replace('\\', '/');
        } catch (InvalidPathException e) {
            throw new IllegalStateException("<ZPARSE> not a valid file name: " + file);
        }
        if (file.replace('\\', '/').endsWith("/") && !full.endsWith("/") && Files.isDirectory(Path.of(full))) full += "/";
        int slash = full.lastIndexOf('/');
        String dir = full.substring(0, slash + 1);
        String base = full.substring(slash + 1);
        int dot = base.lastIndexOf('.');
        return switch (type.toUpperCase()) {
            case "" -> full;
            case "DIRECTORY" -> dir;
            case "NAME" -> dot > 0 ? base.substring(0, dot) : base;
            case "TYPE" -> dot > 0 ? base.substring(dot) : "";
            case "DEVICE", "NODE" -> "";
            default -> throw new IllegalStateException("<ZPARSE> this part is not supported yet: " + type);
        };
    }

    // the functions the %H helper routine calls: $$CDN^%H (MM/DD/YYYY to a $HOROLOG day) and $$CTN^%H (HH:MM:SS to seconds)
    public static String call(MTree loc, String name, String... a) {
        return switch (name.toLowerCase()) {
            case "cdn" -> cdn(a[0]);
            case "ctn" -> ctn(a[0]);
            case "cdate" -> cdate(a[0]);
            default -> throw new IllegalStateException("<ZCALL> mz." + name + " is not known");
        };
    }

    public static String cdn(String d) {
        String[] p = d.trim().split("/");
        try {
            LocalDate x = LocalDate.of(Integer.parseInt(p[2]), Integer.parseInt(p[0]), Integer.parseInt(p[1]));
            return String.valueOf(java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(1970, 1, 1), x) + 47117);
        } catch (RuntimeException e) {
            throw new IllegalStateException("<CDN> not a MM/DD/YYYY date: " + d);
        }
    }

    // $$FUNC^%DATE: DD/MON/YYYY (the month as a name or a number) to a $HOROLOG day
    public static String cdate(String d) {
        String[] p = d.trim().split("/");
        try {
            int m = 0;
            for (int i = 0; i < 12; i++) if (MONS[i].equalsIgnoreCase(p[1].trim())) m = i + 1;
            if (m == 0) m = Integer.parseInt(p[1].trim());
            LocalDate x = LocalDate.of(Integer.parseInt(p[2].trim()), m, Integer.parseInt(p[0].trim()));
            return String.valueOf(java.time.temporal.ChronoUnit.DAYS.between(LocalDate.of(1970, 1, 1), x) + 47117);
        } catch (RuntimeException e) {
            throw new IllegalStateException("<DATE> not a DD/MON/YYYY date: " + d);
        }
    }

    public static String ctn(String t) {
        String[] p = t.trim().split(":");
        try {
            return String.valueOf(Integer.parseInt(p[0]) * 3600 + Integer.parseInt(p[1]) * 60 + Integer.parseInt(p[2]));
        } catch (RuntimeException e) {
            throw new IllegalStateException("<CTN> not a HH:MM:SS time: " + t);
        }
    }

    // the full path if the file exists, otherwise ""
    public static String zsearch(String file) {
        if (file == null || file.isEmpty()) return "";
        try {
            Path p = Path.of(file).toAbsolutePath().normalize();
            return Files.exists(p) ? p.toString().replace('\\', '/') : "";
        } catch (InvalidPathException e) {
            return "";
        }
    }
}