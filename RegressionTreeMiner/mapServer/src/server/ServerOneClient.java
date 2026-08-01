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
public final class ServerOneClient extends Thread {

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
    protected ServerOneClient(Socket s) throws IOException {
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
     * da archivio, {@code 3} predizione interattiva. Al termine (richiesta
     * {@code "END"} o {@code null}) chiude il socket.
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

                    if (obj == null || obj.equals("END")) {
                        break;
                    }

                    System.out.println("RECEIVED: " + obj);

                    if (obj.equals(0)) {
                        // Starting data acquisition phase!
                        tableName = (String) in.readObject();
                        System.out.println("tablename: " + tableName);

                        try {
                            trainingSet = new Data(tableName);
                        } catch (TrainingDataException e) {
                            System.err.println("Data acquisition failed");
                            System.err.println("ANSWERING (error): " + e.toString());
                            out.writeObject("\n[!] DATA ACQUISITION FAILED\n" + e.toString());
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
                            System.err.println("Tree saving failed");
                            System.err.println("ANSWERING (error): " + e.toString());
                            out.writeObject("\n[!] TREE SAVING FAILED\n" + e.toString());
                            continue;
                        }

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");

                        out.writeObject(tree.rulesToString());
                        System.out.println("ANSWERING: rules sent");

                        out.writeObject(tree.treeToString());
                        System.out.println("ANSWERING: tree sent");

                    } else if (obj.equals(2)) {
                        // Starting loading phase
                        tableName = (String) in.readObject();

                        try {
                            tree = RegressionTree.carica(tableName + ".dmp");

                        } catch (IOException | ClassNotFoundException e) {
                            System.err.println("Tree loading failed");
                            System.err.println("ANSWERING (error): " + e.toString());
                            out.writeObject("\n[!] TREE LOADING FAILED\n" + e.toString());
                            continue;

                        }

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");

                        out.writeObject(tree.rulesToString());
                        System.out.println("ANSWERING: rules sent");

                        out.writeObject(tree.treeToString());
                        System.out.println("ANSWERING: tree sent");

                    } else if (obj.equals(3)) {
                        // Starting prediction phase!
                        try {
                            Double predictClass = tree.predictClass(in, out);
                            out.writeObject("OK");
                            out.writeObject(predictClass);
                            System.out.println("ANSWERING: OK -> " + predictClass);

                        } catch (UnknownValueException | ClassNotFoundException e) {
                            out.writeObject("\n[!] WRONG INPUT\n" + e.toString());
                            System.err.println("ANSWERING (error): " + e.toString());

                        }
                    }

                } catch (ClassNotFoundException e) {
                    System.err.println("Unrecognized command from client: " + e.toString());

                }
            }
        } catch (EOFException e) {
            System.out.println("Client disconnected.");

        } catch (IOException e) {
            System.err.println("Communication error with client: " + e.toString());

        } finally {
            try {
                socket.close();

            } catch (IOException e) {
                System.err.println("Socket not closed" + e);

            }
        }
    }
}