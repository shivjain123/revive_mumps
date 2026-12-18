import java.io.IOException;
import java.io.PushbackInputStream;

public class Terminal {
    public static boolean echoOn = true;
    public static boolean escapeOn = false;
    private static PushbackInputStream IN = new PushbackInputStream(System.in, 2);

    public static void echo(boolean on) { echoOn = on; }
    public static void escape(boolean on) { escapeOn = on; }

    public static String delim = null;      // line ending set by USE ...:delim=..., null means Enter (CR, LF or CRLF)
    public static boolean zeof = false;
    private static java.net.Socket sock = null;
    private static PushbackInputStream savedIn = null;

    // READ var#n: up to n characters, fewer if the time runs out
    public static String readN(String count, String timeout) {
        if (MDev.active()) return MDev.readN(count, timeout);
        int n = MValue.toNumber(count).intValue();
        long deadline = deadlineFor(timeout);
        StringBuilder sb = new StringBuilder();
        while (sb.length() < n) {
            int c = nextByte(deadline);
            if (c == -1) break;
            sb.append((char) c);
        }
        if (timeout != null) MValue.test = sb.length() == n;
        return sb.toString();
    }

    public static String zeof() { return zeof ? "1" : "0"; }
    // the second line of ZSHOW "D": who is on the other end (log.m cuts the address out of it)
    public static String zshowDevice2() {
        String r = sock == null ? "127.0.0.1@0" : sock.getInetAddress().getHostAddress() + "@" + sock.getPort();
        return "TOTAL=1 CURRENT=0 REMOTE=" + r;
    }
    public static void delim(String d) { delim = (d == null || d.isEmpty()) ? null : d; }

    // serve one connection: READ comes from the browser instead of the keyboard
    public static void attach(java.net.Socket s) throws IOException {
        sock = s;
        savedIn = IN;
        IN = new PushbackInputStream(s.getInputStream(), 2);
        zeof = false;
        delim = null;
    }

    public static void detach() {
        IN = savedIn;
        sock = null;
        zeof = false;
        delim = null;
    }

    // next byte from the connection: -1 when the time ran out (ZEOF stays 0) or when the browser closed it (ZEOF becomes 1)
    private static int netByte(long deadline) {
        try {
            if (deadline < 0) {
                sock.setSoTimeout(0);
            } else {
                long left = deadline - System.currentTimeMillis();
                if (left <= 0) return -1;
                sock.setSoTimeout((int) Math.min(left, Integer.MAX_VALUE));
            }
            int c = IN.read();
            if (c == -1) zeof = true;
            return c;
        } catch (java.net.SocketTimeoutException e) {
            return -1;
        } catch (IOException e) {
            zeof = true;
            return -1;
        }
    }

    // READ var when a line ending is set: the line ends at that text, which is not part of the value
    private static String readDelimited(String timeout) {
        long deadline = deadlineFor(timeout);
        StringBuilder sb = new StringBuilder();
        boolean finished = false;
        while (true) {
            int c = nextByte(deadline);
            if (c == -1) break;
            sb.append((char) c);
            if (sb.length() >= delim.length() && sb.substring(sb.length() - delim.length()).equals(delim)) {
                sb.setLength(sb.length() - delim.length());
                finished = true;
                break;
            }
        }
        if (timeout != null) MValue.test = finished;
        return sb.toString();
    }

    // M's X and Y start at 0; ANSI rows and columns start at 1
    public static void moveTo(String x, String y) {
        int col = MValue.toNumber(x).intValue() + 1;
        int row = MValue.toNumber(y).intValue() + 1;
        System.out.print("\033[" + row + ";" + col + "H");
    }

    public static void clearScreen() {
        System.out.print("\033[J");
    }

    private static long deadlineFor(String timeout) {
        if (timeout == null) return -1;      // no timeout: wait as long as it takes
        return System.currentTimeMillis() + (long) (MValue.toNumber(timeout).doubleValue() * 1000);
    }

    // the next input byte; -1 at the end of input, or when the deadline passes
    private static int nextByte(long deadline) {
        if (sock != null) return netByte(deadline);
        try {
            if (deadline < 0) return IN.read();
            while (true) {
                if (IN.available() > 0) return IN.read();
                if (System.currentTimeMillis() >= deadline) return -1;
                java.util.concurrent.locks.LockSupport.parkNanos(5_000_000L);
                if (Thread.currentThread().isInterrupted()) {
                    throw new IllegalStateException("<READ> interrupted");
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("<READ> input error: " + e.getMessage());
        }
    }

    public static String zb = "";

    // $ZB: what ended the last READ; for an escape key with ESCAPE on, the whole sequence
    public static String zb() { return zb; }

    // after an ESC byte: collect the rest of an arrow-key style sequence (ESC [ A, ESC O A, ...)
    private static String readEscapeSequence() {
        StringBuilder seq = new StringBuilder("\033");
        int c = nextByte(System.currentTimeMillis() + 50);
        if (c == -1) return seq.toString();
        if (c != '[' && c != 'O') {                // not a sequence: put the byte back
            try {
                IN.unread(c);
            } catch (IOException e) {
                throw new IllegalStateException("<READ> input error: " + e.getMessage());
            }
            return seq.toString();
        }
        seq.append((char) c);
        while (true) {
            c = nextByte(System.currentTimeMillis() + 50);
            if (c == -1) break;
            seq.append((char) c);
            if (c >= 0x40 && c <= 0x7E) break;      // the final byte of the sequence
        }
        return seq.toString();
    }

    // READ *var: the code of one typed character, or -1 when the time ran out
    public static String readChar(String timeout) {
        int c = nextByte(deadlineFor(timeout));
        zb = c < 0 ? "" : String.valueOf((char) c);
        if (c == 27 && escapeOn) zb = readEscapeSequence();
        if (timeout != null) MValue.test = c != -1;
        return String.valueOf(c);
    }

    // READ var: one typed line without its Enter; on timeout, whatever was typed so far
    public static String readLine(String timeout) {
        if (MDev.active()) return MDev.readLine(timeout);
        if (delim != null) return readDelimited(timeout);
        long deadline = deadlineFor(timeout);
        StringBuilder sb = new StringBuilder();
        boolean finished = false;
        while (true) {
            int c = nextByte(deadline);
            if (c == -1) break;
            if (c == '\n') { finished = true; break; }
            if (c == '\r') {                      // Enter may arrive as \r\n
                finished = true;
                try {
                    if (IN.available() > 0) {
                        int d = IN.read();
                        if (d != '\n') IN.unread(d);
                    }
                } catch (IOException e) {
                    throw new IllegalStateException("<READ> input error: " + e.getMessage());
                }
                break;
            }
            sb.append((char) c);
        }
        if (timeout != null) MValue.test = finished;
        return sb.toString();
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

    // $PRINCIPAL: the name of the terminal device
    public static String principal() { return "/dev/tty"; }

    private static int envInt(String name, int dflt) {
        try {
            String v = System.getenv(name);
            return v == null ? dflt : Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return dflt;
        }
    }

    // ZSHOW "D": one line describing the terminal (name, state, WIDTH=, LENG=)
    public static String zshowDevice() {
        return principal() + " OPEN TERMINAL WIDTH=" + envInt("COLUMNS", 80)
            + " LENG=" + envInt("LINES", 24) + " ";
    }
}