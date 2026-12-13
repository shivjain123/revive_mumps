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
            case "time" -> {
                return String.valueOf(System.currentTimeMillis() / 1000);
            }
            case "gmtime" -> {
                return brokenDown(loc, args, ZoneOffset.UTC);
            }
            case "localtime" -> {
                return brokenDown(loc, args, ZoneId.systemDefault());
            }
            case "mktime" -> {
                return mktime(args);
            }
            case "strftime" -> {
                return strftime(loc, args);
            }
            case "setenv" -> {
                return setenv(loc, args);
            }
            case "unsetenv" -> {
                ENV.remove(loc.readRef(args[0]));
                return "0";
            }
            case "uname" -> {
                return uname(loc, args);
            }
            case "mkdir" -> {
                return mkdir(loc, args);
            }
            case "rmdir" -> {
                return rmdir(loc, args);
            }
            case "unlink" -> {
                return unlink(loc, args);
            }
            case "stat" -> {
                return stat(loc, args, true);
            }
            case "lstat" -> {
                return stat(loc, args, false);
            }
            case "opendir" -> {
                return opendir(loc, args);
            }
            case "readdir" -> {
                return readdir(loc, args);
            }
            case "closedir" -> {
                return closedir(loc, args);
            }
            case "clockgettime" -> {
                return clock(loc, args, false);
            }
            case "clockgetres" -> {
                return clock(loc, args, true);
            }
            case "chmod", "chown", "lchown", "link", "symlink", "readlink", "umask", "times", "sysinfo",
                 "openlog", "syslog", "getpwnam", "getpwuid", "getgrnam", "getgrgid", "getgrouplist" ->
                throw new IllegalStateException("<EXTCALL> posix." + fn + " is not available here (Windows has no equivalent)");
            default -> throw new IllegalStateException("<EXTCALL> posix." + fn + " is not implemented in this Java version");
        }
    }

    private static final java.util.Map<String, String> ENV = new java.util.HashMap<>();

private static String errText(int e) {
        return switch (e) {
            case 2 -> "No such file or directory";
            case 5 -> "Input/output error";
            case 9 -> "Bad file descriptor";
            case 13 -> "Permission denied";
            case 17 -> "File exists";
            case 20 -> "Not a directory";
            case 21 -> "Is a directory";
            case 39 -> "Directory not empty";
            default -> "error";
        };
}

private static void fail(String fn, int e) {
    throw new IllegalStateException("<EXTCALL> posix." + fn + " failed, errno " + e + ": " + errText(e));
}

// setenv(.name, .value, overwrite): kept in a table inside this program only
private static String setenv(MTree loc, String[] a) {
    if (a.length != 3) throw new IllegalArgumentException("<EXTCALL> setenv needs a name, a value and overwrite");
    String name = loc.readRef(a[0]);
    if (num(a[2]) != 0 || !ENV.containsKey(name)) ENV.put(name, loc.readRef(a[1]));
    return "0";
}

// uname(.sysname,.nodename,.release,.version,.machine)
private static String uname(MTree loc, String[] a) {
    if (a.length != 5) throw new IllegalArgumentException("<EXTCALL> uname needs 5 output variables");
    String host;
    try {
        host = java.net.InetAddress.getLocalHost().getHostName();
    } catch (java.io.IOException e) {
        host = "localhost";
    }
    loc.assignRef(a[0], System.getProperty("os.name"));
    loc.assignRef(a[1], host);
    loc.assignRef(a[2], System.getProperty("os.version"));
    loc.assignRef(a[3], System.getProperty("os.version"));
    loc.assignRef(a[4], System.getProperty("os.arch"));
    return "0";
}

// mkdir(.dir, mode): the mode is ignored here (Windows has no Unix permissions)
private static String mkdir(MTree loc, String[] a) {
    if (a.length != 2) throw new IllegalArgumentException("<EXTCALL> mkdir needs a path and a mode");
    java.nio.file.Path p = java.nio.file.Path.of(loc.readRef(a[0]));
    try {
        java.nio.file.Files.createDirectory(p);
    } catch (java.nio.file.FileAlreadyExistsException e) {
        fail("mkdir", 17);
    } catch (java.nio.file.NoSuchFileException e) {
        fail("mkdir", 2);
    } catch (java.nio.file.AccessDeniedException e) {
        fail("mkdir", 13);
    } catch (java.io.IOException e) {
        fail("mkdir", 5);
    }
    return "0";
}

// rmdir(.dir): only an empty directory
private static String rmdir(MTree loc, String[] a) {
    if (a.length != 1) throw new IllegalArgumentException("<EXTCALL> rmdir needs a path");
    java.nio.file.Path p = java.nio.file.Path.of(loc.readRef(a[0]));
    if (!java.nio.file.Files.isDirectory(p, java.nio.file.LinkOption.NOFOLLOW_LINKS)) {
        fail("rmdir", java.nio.file.Files.exists(p, java.nio.file.LinkOption.NOFOLLOW_LINKS) ? 20 : 2);
    }
    try {
        java.nio.file.Files.delete(p);
    } catch (java.nio.file.DirectoryNotEmptyException e) {
        fail("rmdir", 39);
    } catch (java.nio.file.NoSuchFileException e) {
        fail("rmdir", 2);
    } catch (java.nio.file.AccessDeniedException e) {
        fail("rmdir", 13);
    } catch (java.io.IOException e) {
        fail("rmdir", 5);
    }
    return "0";
}

// unlink(.path): a file, not a directory
private static String unlink(MTree loc, String[] a) {
    if (a.length != 1) throw new IllegalArgumentException("<EXTCALL> unlink needs a path");
    java.nio.file.Path p = java.nio.file.Path.of(loc.readRef(a[0]));
    if (java.nio.file.Files.isDirectory(p, java.nio.file.LinkOption.NOFOLLOW_LINKS)) fail("unlink", 21);
    try {
        java.nio.file.Files.delete(p);
    } catch (java.nio.file.NoSuchFileException e) {
        fail("unlink", 2);
    } catch (java.nio.file.AccessDeniedException e) {
        fail("unlink", 13);
    } catch (java.io.IOException e) {
        fail("unlink", 5);
    }
    return "0";
}

private static final java.util.Map<Long, java.util.List<String>> DIRS = new java.util.HashMap<>();
private static long nextDir = 1;

// stat/lstat(.path, 13 outputs): returns the errno instead of throwing
private static String stat(MTree loc, String[] a, boolean follow) {
    String fn = follow ? "stat" : "lstat";
    if (a.length != 14) throw new IllegalArgumentException("<EXTCALL> " + fn + " needs a path and 13 output variables");
    java.nio.file.Path p = java.nio.file.Path.of(loc.readRef(a[0]));
    java.nio.file.LinkOption[] opt = follow ? new java.nio.file.LinkOption[0]
        : new java.nio.file.LinkOption[] { java.nio.file.LinkOption.NOFOLLOW_LINKS };
    if (!java.nio.file.Files.exists(p, opt)) return "2";
    try {
        java.nio.file.attribute.BasicFileAttributes at =
            java.nio.file.Files.readAttributes(p, java.nio.file.attribute.BasicFileAttributes.class, opt);
        long size = at.size();
        long mode;
        if (at.isSymbolicLink()) mode = 0120777;
        else if (at.isDirectory()) mode = 0040755;
        else mode = 0100000 | (java.nio.file.Files.isWritable(p) ? 0644 : 0444);
        String[] vals = { "0", "0", String.valueOf(mode), "1", "0", "0", "0", String.valueOf(size), "4096",
            String.valueOf((size + 511) / 512), String.valueOf(at.lastAccessTime().toMillis() / 1000),
            String.valueOf(at.lastModifiedTime().toMillis() / 1000), String.valueOf(at.creationTime().toMillis() / 1000) };
        for (int i = 0; i < vals.length; i++) loc.assignRef(a[i + 1], vals[i]);
        return "0";
    } catch (java.io.IOException e) {
        return "5";
    }
}

// opendir(.path, .dir): reads the whole listing now and hands back a handle number
private static String opendir(MTree loc, String[] a) {
    if (a.length != 2) throw new IllegalArgumentException("<EXTCALL> opendir needs a path and an output variable");
    java.nio.file.Path p = java.nio.file.Path.of(loc.readRef(a[0]));
    if (!java.nio.file.Files.exists(p)) fail("opendir", 2);
    if (!java.nio.file.Files.isDirectory(p)) fail("opendir", 20);
    java.util.List<String> names = new java.util.ArrayList<>();
    names.add(".");
    names.add("..");
    try (java.util.stream.Stream<java.nio.file.Path> s = java.nio.file.Files.list(p)) {
        s.forEach(x -> names.add(x.getFileName().toString()));
    } catch (java.io.IOException e) {
        fail("opendir", 13);
    }
    long id = nextDir++;
    DIRS.put(id, names);
    loc.assignRef(a[1], String.valueOf(id));
    return "0";
}

// readdir(.dir, .name): the next name, or "" at the end
private static String readdir(MTree loc, String[] a) {
    if (a.length != 2) throw new IllegalArgumentException("<EXTCALL> readdir needs a directory and an output variable");
    java.util.List<String> names = DIRS.get(num(loc.readRef(a[0])));
    if (names == null) {
        fail("readdir", 9);
        return "0";
    }
    loc.assignRef(a[1], names.isEmpty() ? "" : names.remove(0));
    return "0";
}

// closedir(.dir)
private static String closedir(MTree loc, String[] a) {
    if (a.length != 1) throw new IllegalArgumentException("<EXTCALL> closedir needs a directory");
    if (DIRS.remove(num(loc.readRef(a[0]))) == null) fail("closedir", 9);
    return "0";
}

// clockgettime / clockgetres(.clkid, .sec, .nsec)
private static String clock(MTree loc, String[] a, boolean resolution) {
    String fn = resolution ? "clockgetres" : "clockgettime";
    if (a.length != 3) throw new IllegalArgumentException("<EXTCALL> " + fn + " needs a clock name and 2 output variables");
    String id = loc.readRef(a[0]).toUpperCase();
    long[] t = switch (id) {
        case "REALTIME" -> {
            java.time.Instant now = java.time.Instant.now();
            yield resolution ? new long[] { 0, 100 } : new long[] { now.getEpochSecond(), now.getNano() };
        }
        case "MONOTONIC", "MONOTONIC_RAW" -> {
            long n = System.nanoTime();
            yield resolution ? new long[] { 0, 100 } : new long[] { n / 1_000_000_000L, n % 1_000_000_000L };
        }
        case "PROCESS_CPUTIME_ID" -> {
            java.time.Duration d = ProcessHandle.current().info().totalCpuDuration().orElse(java.time.Duration.ZERO);
            yield resolution ? new long[] { 0, 100 } : new long[] { d.getSeconds(), d.getNano() };
        }
        case "THREAD_CPUTIME_ID" -> {
            long n = java.lang.management.ManagementFactory.getThreadMXBean().getCurrentThreadCpuTime();
            yield resolution ? new long[] { 0, 100 } : new long[] { n / 1_000_000_000L, n % 1_000_000_000L };
        }
        default -> throw new IllegalArgumentException("<EXTCALL> " + fn + ": unknown clock " + id);
    };
    loc.assignRef(a[1], String.valueOf(t[0]));
    loc.assignRef(a[2], String.valueOf(t[1]));
    return "0";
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
            case 'Y' -> {
                return String.valueOf(year);
            }
            case 'y' -> {
                return pad(year % 100, 2, '0');
            }
            case 'm' -> {
                return pad(mon + 1, 2, '0');
            }
            case 'd' -> {
                return pad(mday, 2, '0');
            }
            case 'e' -> {
                return pad(mday, 2, ' ');
            }
            case 'H' -> {
                return pad(hour, 2, '0');
            }
            case 'I' -> {
                return pad(hour % 12 == 0 ? 12 : hour % 12, 2, '0');
            }
            case 'M' -> {
                return pad(min, 2, '0');
            }
            case 'S' -> {
                return pad(sec, 2, '0');
            }
            case 'j' -> {
                return pad(yday + 1, 3, '0');
            }
            case 'a' -> {
                return name(DAYS, wday).substring(0, 3);
            }
            case 'A' -> {
                return name(DAYS, wday);
            }
            case 'b' -> {
                return name(MONTHS, mon).substring(0, 3);
            }
            case 'B' -> {
                return name(MONTHS, mon);
            }
            case 'p' -> {
                return hour < 12 ? "AM" : "PM";
            }
            case 'u' -> {
                return String.valueOf(wday == 0 ? 7 : wday);
            }
            case 'w' -> {
                return String.valueOf(wday);
            }
            case 'F' -> {
                return year + "-" + pad(mon + 1, 2, '0') + "-" + pad(mday, 2, '0');
            }
            case 'T' -> {
                return pad(hour, 2, '0') + ":" + pad(min, 2, '0') + ":" + pad(sec, 2, '0');
            }
            case 'D' -> {
                return pad(mon + 1, 2, '0') + "/" + pad(mday, 2, '0') + "/" + pad(year % 100, 2, '0');
            }
            case 'R' -> {
                return pad(hour, 2, '0') + ":" + pad(min, 2, '0');
            }
            case 'n' -> {
                return "\n";
            }
            case 't' -> {
                return "\t";
            }
            case '%' -> {
                return "%";
            }
            default -> throw new IllegalArgumentException("<EXTCALL> strftime: %" + f + " is not supported in this Java version");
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