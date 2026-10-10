package server;

import data.*;
import tree.RegressionTree;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

/**
 * Classe che gestisce il dialogo con un singolo client su un thread
 * dedicato, estendendo {@link Thread}. Riceve le richieste secondo il
 * protocollo dell'applicazione e le serve invocando i metodi delle classi
 * {@link Data} e {@link RegressionTree}: acquisizione del training set,
 * apprendimento, caricamento da archivio e predizione interattiva.
 */
final class ServerOneClient extends Thread {

    /** Socket associato al client servito da questo thread. */
    private Socket socket;

    /** Stream di output verso il client. */
    private ObjectOutputStream out;

    /** Stream di input dal client. */
    private ObjectInputStream in;

    /**
     * Costruttore di classe. Inizializza il socket e apre gli stream oggetto
     * verso il client, quindi avvia il thread invocando {@code start()}.
     *
     * @param s socket relativo al client da servire
     * @throws IOException se si verifica un errore nell'apertura degli stream
     */
    ServerOneClient(Socket s) throws IOException {
        socket = s;
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        // Metodo che chiama run() e avvia il thread
        start();
    }

    /**
     * Ciclo di servizio del client. Legge dallo stream i codici di richiesta
     * e li smista: {@code 0} acquisizione del training set, {@code 1}
     * apprendimento, {@code 2} caricamento dell'albero
     * da archivio, {@code 3} predizione interattiva. In caso di errore invia
     * al client un messaggio dettagliato e stampa sul server una segnalazione
     * sintetica. Il ciclo termina quando il client chiude la connessione
     * ({@link EOFException}) o in caso di errore di comunicazione
     * ({@link IOException}); in ogni caso il socket viene chiuso al termine.
     */
    @Override
    public void run() {
        try {
            String tableName = "";
            RegressionTree tree = null;
            Data trainingSet = null;

            while (true) {
                try {
                    Object obj = in.readObject();

                    System.out.println("RECEIVED: " + obj);

                    if (obj.equals(0)) {
                        // Starting data acquisition phase!
                        tableName = (String) in.readObject();
                        System.out.println("tablename: " + tableName);

                        try {
                            trainingSet = new Data(tableName);
                        } catch (TrainingDataException e) {
                            out.writeObject("[!] [SERVER] Data acquisition failed on table \"" + tableName + "\" | " + e);
                            System.err.println("[!] Data acquisition failed (client " + socket.getInetAddress() + ":" + socket.getPort() + ") | " + e.getClass().getSimpleName());
                            continue;
                        }

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");

                    } else if (obj.equals(1)) {
                        // Starting learning phase!

                        System.out.println("Starting learning phase!");
                        tree = new RegressionTree(trainingSet);

                        try {
                            tree.salva(tableName + ".dmp");

                        } catch (IOException e) {
                            out.writeObject("[!] [SERVER] Tree saving failed on file \"" + tableName + ".dmp\" | " + e);
                            System.err.println("[!] Tree saving failed (client " + socket.getInetAddress() + ":" + socket.getPort() + ") | " + e.getClass().getSimpleName());
                            continue;
                        }

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");

                        tree.printRules();
                        tree.printTree();

                        out.writeObject(tree.toString());
                        System.out.println("ANSWERING: tree sent");

                    } else if (obj.equals(2)) {
                        // Starting loading phase
                        tableName = (String) in.readObject();

                        try {
                            tree = RegressionTree.carica(tableName + ".dmp");

                        } catch (IOException | ClassNotFoundException e) {
                            out.writeObject("[!] [SERVER] Tree loading failed from file \"" + tableName + ".dmp\" | " + e);
                            System.err.println("[!] Tree loading failed (client " + socket.getInetAddress() + ":" + socket.getPort() + ") | " + e.getClass().getSimpleName());
                            continue;
                        }

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");

                        tree.printRules();
                        tree.printTree();

                        out.writeObject(tree.toString());
                        System.out.println("ANSWERING: tree sent");

                    } else if (obj.equals(3)) {
                        // Starting prediction phase!
                        try {
                            Double predictClass = tree.predictClass(in, out);
                            out.writeObject("OK");
                            out.writeObject(predictClass);
                            System.out.println("ANSWERING: OK -> " + predictClass);

                        } catch (UnknownValueException e) {
                            out.writeObject("[!] [SERVER] Prediction failed on tree \"" + tableName + "\": wrong input | " + e);
                            System.err.println("[!] Wrong input (client " + socket.getInetAddress() + ":" + socket.getPort() + ") | " + e.getClass().getSimpleName());

                        } catch (ClassNotFoundException e) {
                            out.writeObject("[!] [SERVER] Prediction failed on tree \"" + tableName + "\": unreadable answer | " + e);
                            System.err.println("[!] Unreadable answer (client " + socket.getInetAddress() + ":" + socket.getPort() + ") | " + e.getClass().getSimpleName());
                        }
                    }

                } catch (ClassNotFoundException e) {
                    System.err.println("[!] Unrecognized request (client " + socket.getInetAddress() + ":" + socket.getPort() + ") | " + e.getClass().getSimpleName());
                }
            }
        } catch (EOFException e) {
            System.out.println("Client disconnected: " + socket.getInetAddress() + " : " + socket.getPort());

        } catch (IOException e) {
            System.err.println("[!] Communication with client failed (client " + socket.getInetAddress() + ":" + socket.getPort() + ") | " + e.getClass().getSimpleName());

        } finally {
            try {
                socket.close();

            } catch (IOException e) {
                System.err.println("[!] Socket closing failed (client " + socket.getInetAddress() + ":" + socket.getPort() + ") | " + e.getClass().getSimpleName());

            }
        }
    }
}