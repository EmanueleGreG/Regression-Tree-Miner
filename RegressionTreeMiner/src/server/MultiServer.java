package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Classe che modella il server multi-client. Resta in ascolto su una porta
 * e, ad ogni connessione accettata, delega la gestione del singolo client a
 * un nuovo thread {@link ServerOneClient}.
 */

public class MultiServer {

    /** Porta su cui il server resta in ascolto. */
    private int PORT = 8080;

    public MultiServer(int port) {
        this.PORT = port;
    }

    private void run() {
        try {
            ServerSocket serverSocket = new ServerSocket(PORT);
            System.out.println("Server avviato sulla porta: " + PORT);

            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("Client connesso: " + client.getInetAddress());
                ServerOneClient serverOneClient = new ServerOneClient(client);

            }

            // serverSocket.close();
        } catch (IOException e) {
            System.err.println("Error: " + e);

        }
    }

    public static void main(String[] args) {
        MultiServer s = new MultiServer(8080);
        s.run();
    }
}
