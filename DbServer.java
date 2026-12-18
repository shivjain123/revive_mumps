import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

// DataBallet's front door: Java listens on a port, and for each browser connection runs DataBallet's own serve code
public class DbServer {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        // the real server starts a separate logging process, which sets this counter at the start
        MStore.db.set(MTree.key("^TMP", "DataBallet", "log", "count"), "0");
        try (ServerSocket ss = new ServerSocket(port)) {
            System.out.println("DataBallet (M code, running as Java) is listening on http://localhost:" + port + "/  (Ctrl+C stops it)");
            while (true) {
                try (Socket s = ss.accept()) {
                    s.setTcpNoDelay(true);
                    Terminal.attach(s);
                    MOut.attach(s.getOutputStream());
                    try {
                        R_databallet.L_serve(false, "0");
                    } catch (RuntimeException e) {
                        System.err.println("request failed: " + e);
                    } finally {
                        MOut.detach();
                        Terminal.detach();
                    }
                } catch (IOException e) {
                    System.err.println("connection problem: " + e);
                }
                drainLog();
            }
        }
    }

    // the logging process's job, done here after each request: queued lines go to the log files
    // (the first letter of a line says which: c = access log, e = extended log)
    static void drainLog() {
        String queue = MTree.key("^TMP", "DataBallet", "log", "msg", "");
        String n;
        while (!(n = MStore.db.order(queue)).isEmpty()) {
            String node = MTree.key("^TMP", "DataBallet", "log", "msg", n);
            String line = MStore.db.get(node);
            MStore.db.kill(node);
            if (line.length() < 2) continue;
            String file = line.charAt(0) == 'c' ? "databallet_access.log" : line.charAt(0) == 'e' ? "databallet_extended.log" : null;
            if (file == null) continue;
            try {
                Files.writeString(Path.of(file), line.substring(1) + "\n", StandardCharsets.ISO_8859_1,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                System.err.println("log: " + e);
            }
        }
    }
}