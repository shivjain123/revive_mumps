import java.net.ServerSocket;
import java.net.Socket;

// DataBallet's front door: Java listens on a port, and for each browser connection runs DataBallet's own serve code
public class DbServer {
    public static void main(String[] args) throws Exception {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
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
                } catch (java.io.IOException e) {
                    System.err.println("connection problem: " + e);
                }
            }
        }
    }
}