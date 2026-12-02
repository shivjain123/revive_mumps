import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;

public class Posix {
    private static final String[] DAYS = {
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday" };
    private static final String[] MONTHS = {
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December" };

    // $&posix.name(args): call a POSIX function; arguments passed with a dot arrive as references
    public static String call(MTree loc, String fn, String... args) {
        switch (fn) {
            case "time":
                return String.valueOf(System.currentTimeMillis() / 1000);
            case "gmtime":
                return brokenDown(loc, args, ZoneOffset.UTC);
            case "localtime":
                return brokenDown(loc, args, ZoneId.systemDefault());
            case "mktime":
                return mktime(args);
            case "strftime":
                return strftime(loc, args);
            default:
                throw new IllegalStateException("<EXTCALL> posix." + fn + " is not implemented in this Java version");
        }
    }

    private static long num(String s) { return MValue.toNumber(s).longValue(); }

    // gmtime/localtime(t, .sec,.min,.hour,.mday,.mon,.year,.wday,.yday,.isdst): fill in C's "struct tm"
    private static String brokenDown(MTree loc, String[] a, ZoneId zone) {
        if (a.length != 10) {
            throw new IllegalArgumentException("<EXTCALL> gmtime/localtime need a time and 9 output variables");
        }
        ZonedDateTime z = Instant.ofEpochSecond(num(a[0])).atZone(zone);
        loc.assignRef(a[1], String.valueOf(z.getSecond()));
        loc.assignRef(a[2], String.valueOf(z.getMinute()));
        loc.assignRef(a[3], String.valueOf(z.getHour()));
        loc.assignRef(a[4], String.valueOf(z.getDayOfMonth()));
        loc.assignRef(a[5], String.valueOf(z.getMonthValue() - 1));
        loc.assignRef(a[6], String.valueOf(z.getYear() - 1900));
        loc.assignRef(a[7], String.valueOf(z.getDayOfWeek().getValue() % 7));
        loc.assignRef(a[8], String.valueOf(z.getDayOfYear() - 1));
        loc.assignRef(a[9], zone.getRules().isDaylightSavings(z.toInstant()) ? "1" : "0");
        return "0";
    }

    // mktime(sec,min,hour,mday,mon,year,wday,yday,isdst): the fields as seconds, in the local time zone
    private static String mktime(String[] a) {
        if (a.length != 9) throw new IllegalArgumentException("<EXTCALL> mktime needs 9 time fields");
        LocalDateTime t = LocalDateTime.of((int) num(a[5]) + 1900, 1, 1, 0, 0, 0)
            .plusMonths(num(a[4])).plusDays(num(a[3]) - 1)
            .plusHours(num(a[2])).plusMinutes(num(a[1])).plusSeconds(num(a[0]));
        return String.valueOf(t.atZone(ZoneId.systemDefault()).toEpochSecond());
    }

    // strftime(.fmt, sec,min,hour,mday,mon,year,wday,yday,isdst, .out): the format letters listed above
    private static String strftime(MTree loc, String[] a) {
        if (a.length != 11) {
            throw new IllegalArgumentException("<EXTCALL> strftime needs a format, 9 time fields and an output variable");
        }
        String fmt = loc.readRef(a[0]);
        int sec = (int) num(a[1]), min = (int) num(a[2]), hour = (int) num(a[3]), mday = (int) num(a[4]);
        int mon = (int) num(a[5]), year = (int) num(a[6]) + 1900, wday = (int) num(a[7]), yday = (int) num(a[8]);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < fmt.length(); i++) {
            char c = fmt.charAt(i);
            if (c != '%') {
                sb.append(c);
                continue;
            }
            if (++i >= fmt.length()) throw new IllegalArgumentException("<EXTCALL> strftime: the format ends with a lone %");
            sb.append(field(fmt.charAt(i), sec, min, hour, mday, mon, year, wday, yday));
        }
        loc.assignRef(a[10], sb.toString());
        return "0";
    }

    private static String field(char f, int sec, int min, int hour, int mday, int mon, int year, int wday, int yday) {
        switch (f) {
            case 'Y': return String.valueOf(year);
            case 'y': return pad(year % 100, 2, '0');
            case 'm': return pad(mon + 1, 2, '0');
            case 'd': return pad(mday, 2, '0');
            case 'e': return pad(mday, 2, ' ');
            case 'H': return pad(hour, 2, '0');
            case 'I': return pad(hour % 12 == 0 ? 12 : hour % 12, 2, '0');
            case 'M': return pad(min, 2, '0');
            case 'S': return pad(sec, 2, '0');
            case 'j': return pad(yday + 1, 3, '0');
            case 'a': return name(DAYS, wday).substring(0, 3);
            case 'A': return name(DAYS, wday);
            case 'b': return name(MONTHS, mon).substring(0, 3);
            case 'B': return name(MONTHS, mon);
            case 'p': return hour < 12 ? "AM" : "PM";
            case 'u': return String.valueOf(wday == 0 ? 7 : wday);
            case 'w': return String.valueOf(wday);
            case 'F': return year + "-" + pad(mon + 1, 2, '0') + "-" + pad(mday, 2, '0');
            case 'T': return pad(hour, 2, '0') + ":" + pad(min, 2, '0') + ":" + pad(sec, 2, '0');
            case 'D': return pad(mon + 1, 2, '0') + "/" + pad(mday, 2, '0') + "/" + pad(year % 100, 2, '0');
            case 'R': return pad(hour, 2, '0') + ":" + pad(min, 2, '0');
            case 'n': return "\n";
            case 't': return "\t";
            case '%': return "%";
            default:
                throw new IllegalArgumentException("<EXTCALL> strftime: %" + f + " is not supported in this Java version");
        }
    }

    private static String pad(int n, int width, char fill) {
        StringBuilder sb = new StringBuilder(String.valueOf(n));
        while (sb.length() < width) sb.insert(0, fill);
        return sb.toString();
    }

    private static String name(String[] names, int i) {
        if (i < 0 || i >= names.length) {
            throw new IllegalArgumentException("<EXTCALL> strftime: a weekday or month field is out of range");
        }
        return names[i];
    }
}