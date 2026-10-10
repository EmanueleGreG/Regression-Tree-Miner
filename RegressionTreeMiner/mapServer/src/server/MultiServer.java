package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

/**
 * Classe che modella il server multi-client. Resta in ascolto su una porta
 * e, ad ogni connessione accettata, delega la gestione del singolo client a
 * un nuovo thread {@link ServerOneClient}.
 */
public final class MultiServer {

    /** Porta su cui il server resta in ascolto. */
    private final int PORT;

    /**
     * Costruisce un nuovo {@code MultiServer} che resterà in ascolto sulla porta
     * specificata
     * 
     * @param port porta su cui il server dovrà mettersi in ascolto per accettare
     *             le connessioni dei client
     */
    public MultiServer(int port) {
        this.PORT = port;
        run();
    }

       /**
     * Istanzia un {@link ServerSocket} sulla porta configurata e resta in
     * attesa di connessioni: per ogni client accettato istanzia un
     * {@link ServerOneClient} che ne gestisce il dialogo su un thread dedicato.
     * Un errore nell'inizializzazione di un singolo client viene segnalato e
     * comporta la chiusura del solo socket relativo, senza interrompere il
     * server. Il server termina solo in caso di errore sul {@link ServerSocket}
     * (ad esempio porta già in uso).
     */
    private void run() {
        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
             System.out.println("Server started on port: " + PORT);

            while (true) {
                Socket client = serverSocket.accept();
                System.out.println("Client connected: " + client.getInetAddress() + " : " + client.getPort());
                try {
                    new ServerOneClient(client);
                } catch (IOException e) {
                    System.err.println("[!] Client connection failed | " + e);
                    try {
                        client.close();
                    } catch (IOException ex) {
                        System.err.println("[!] Socket closing failed | " + ex);
                    }
                }
            }

        } catch (IOException e) {
             System.err.println("[!] Server failed on port " + PORT + " | " + e);

        }
    }

    /**
     * Metodo {@code main} del server. Istanzia il {@link MultiServer} sulla
     * porta 8080 e ne avvia l'esecuzione.
     *
     * @param args argomenti da riga di comando (non utilizzati)
     */
    public static void main(String[] args) {
        new MultiServer(8080);
    }
}
