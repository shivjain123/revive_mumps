import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPOutputStream;

// OPEN, USE and CLOSE for files and command pipes. Windows has no md5sum, du, stat, file or gzip, so Java answers those commands itself
public class MDev {
    static class Dev {
        String name;
        String command;                 // a pipe: the command text; null for a file
        boolean fixed;                  // fixed-size reads instead of lines
        boolean zeof = false;
        StringBuilder written = new StringBuilder();
        String data = null;             // what can be read, filled on the first read
        int pos = 0;
    }

    static final Map<String, Dev> devices = new HashMap<>();
    static Dev cur = null;              // null: the principal device (the keyboard, or the browser connection)
    static boolean principalZeof = false;
    static final int RECORD = 8192;

    public static boolean active() { return cur != null; }

    public static String io() { return cur == null ? Terminal.principal() : cur.name; }

    private static void saveZeof() {
        if (cur == null) principalZeof = Terminal.zeof;
        else cur.zeof = Terminal.zeof;
    }

    private static void loadZeof() {
        Terminal.zeof = cur == null ? principalZeof : cur.zeof;
    }

    public static void openFile(String name, boolean fixed) {
        Dev d = new Dev();
        d.name = name;
        d.fixed = fixed;
        devices.put(name, d);
    }

    public static void openPipe(String name, String command, boolean fixed) {
        Dev d = new Dev();
        d.name = name;
        d.command = command;
        d.fixed = fixed;
        devices.put(name, d);
    }

    public static void use(String name) {
        saveZeof();
        if (name == null || name.isEmpty() || name.equals(Terminal.principal())) {
            cur = null;
        } else {
            Dev d = devices.get(name);
            if (d == null) throw new IllegalStateException("<DEVNOTOPEN> device is not open: " + name);
            cur = d;
        }
        loadZeof();
    }

    public static void close(String name) {
        Dev d = devices.remove(name);
        if (d != null && d == cur) {
            cur = null;
            loadZeof();
        }
    }

    public static void write(String s) {
        cur.written.append(s);
    }

    public static void writeEof() {
        // nothing to do: the command runs when its answer is first read
    }

    public static String readLine(String timeout) {
        Dev d = cur;
        String s = fill(d);
        if (d.pos >= s.length()) return atEnd(timeout);
        String r;
        if (d.fixed) {
            int e = Math.min(s.length(), d.pos + RECORD);
            r = s.substring(d.pos, e);
            d.pos = e;
        } else {
            int nl = s.indexOf('\n', d.pos);
            if (nl < 0) {
                r = s.substring(d.pos);
                d.pos = s.length();
            } else {
                r = s.substring(d.pos, nl);
                d.pos = nl + 1;
            }
        }
        if (timeout != null) MValue.test = true;
        return r;
    }

    public static String readN(String count, String timeout) {
        Dev d = cur;
        String s = fill(d);
        int n = MValue.toNumber(count).intValue();
        if (d.pos >= s.length()) return atEnd(timeout);
        int e = Math.min(s.length(), d.pos + n);
        String r = s.substring(d.pos, e);
        d.pos = e;
        if (timeout != null) MValue.test = true;
        return r;
    }

    private static String atEnd(String timeout) {
        Terminal.zeof = true;
        if (timeout != null) MValue.test = false;
        return "";
    }

    private static String fill(Dev d) {
        if (d.data == null) d.data = d.command == null ? readFile(d.name) : run(d);
        return d.data;
    }

    private static String readFile(String name) {
        try {
            return new String(Files.readAllBytes(Path.of(name)), StandardCharsets.ISO_8859_1);
        } catch (IOException e) {
            throw new IllegalStateException("<FILENOTFOUND> cannot read " + name + ": " + e.getMessage());
        }
    }

    // the commands DataBallet runs through pipes, answered here without a shell
    private static String run(Dev d) {
        String c = d.command.trim();
        try {
            if (c.startsWith("md5sum ")) return md5(c.substring(7).trim(), d);
            if (c.startsWith("du -b ")) {
                String f = c.substring(6).trim();
                return Files.size(Path.of(f)) + "\t" + f;
            }
            if (c.startsWith("stat -c %y ")) {
                FileTime t = Files.getLastModifiedTime(Path.of(c.substring(11).trim()));
                LocalDateTime ldt = LocalDateTime.ofInstant(t.toInstant(), ZoneOffset.UTC);
                return ldt.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSSSSSSSS")) + " +0000";
            }
            if (c.startsWith("file ")) {
                int k = c.indexOf("--special-files ");
                return mime(k < 0 ? c.substring(c.lastIndexOf(' ') + 1) : c.substring(k + 16).trim());
            }
            if (c.equals("gzip -f") || c.equals("gzip")) {        // compress what was written to the pipe
                ByteArrayOutputStream gbo = new ByteArrayOutputStream();
                try (GZIPOutputStream gz = new GZIPOutputStream(gbo)) {
                    gz.write(d.written.toString().getBytes(StandardCharsets.ISO_8859_1));
                }
                return new String(gbo.toByteArray(), StandardCharsets.ISO_8859_1);
            }
            if (c.startsWith("gzip -c ")) {
                byte[] raw = Files.readAllBytes(Path.of(c.substring(8).trim()));
                ByteArrayOutputStream bo = new ByteArrayOutputStream();
                try (GZIPOutputStream gz = new GZIPOutputStream(bo)) {
                    gz.write(raw);
                }
                return new String(bo.toByteArray(), StandardCharsets.ISO_8859_1);
            }
        } catch (IOException e) {
            throw new IllegalStateException("<PIPE> " + c + ": " + e.getMessage());
        }
        throw new IllegalStateException("<PIPE> this command is not supported here yet: " + c);
    }

    private static String md5(String f, Dev d) throws IOException {
        byte[] bytes = f.equals("-") ? d.written.toString().getBytes(StandardCharsets.ISO_8859_1) : Files.readAllBytes(Path.of(f));
        try {
            byte[] h = MessageDigest.getInstance("MD5").digest(bytes);
            StringBuilder sb = new StringBuilder();
            for (byte b : h) sb.append(String.format("%02x", b));
            return sb + "  " + f;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("<PIPE> no MD5 here");
        }
    }

    private static String mime(String f) {
        String n = f.toLowerCase();
        int dot = n.lastIndexOf('.');
        String ext = dot < 0 ? "" : n.substring(dot + 1);
        return switch (ext) {
            case "html", "htm" -> "text/html";
            case "css" -> "text/css";
            case "js" -> "text/javascript";
            case "json" -> "application/json";
            case "xml" -> "text/xml";
            case "txt", "m" -> "text/plain";
            case "png" -> "image/png";
            case "jpg", "jpeg" -> "image/jpeg";
            case "gif" -> "image/gif";
            case "svg" -> "image/svg+xml";
            case "ico" -> "image/x-icon";
            case "pdf" -> "application/pdf";
            default -> "application/octet-stream";
        };
    }
}