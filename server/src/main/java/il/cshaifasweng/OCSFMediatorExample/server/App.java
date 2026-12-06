package il.cshaifasweng.OCSFMediatorExample.server;

import java.io.IOException;

public class App {
    public static void main(String[] args) throws IOException {
        int port = 3000;
        try {
            if (args.length > 1) {
                throw new IllegalArgumentException();
            }
            if (args.length == 1) {
                port = Integer.parseInt(args[0]);
            }
            if (port < 1 || port > 65535) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Usage: java -jar server.jar [port from 1 to 65535]");
            System.exit(1);
        }

        SimpleServer server = new SimpleServer(port);
        server.listen();
        System.out.println("Tic-Tac-Toe server listening on port " + port);
    }
}
