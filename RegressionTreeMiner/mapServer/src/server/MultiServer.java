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
    private int PORT = 8080;

    /**
     * Costruttore di classe. Inizializza la porta di ascolto e avvia il server
     * invocando {@link #run()}. Poiché {@code run()} resta in attesa di
     * connessioni in un ciclo infinito, il costruttore non restituisce il
     * controllo al chiamante finché il server è attivo: termina solo in caso
     * di errore sul {@link ServerSocket}.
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
}
