package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class MultiServer {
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
