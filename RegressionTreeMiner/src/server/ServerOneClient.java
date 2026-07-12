package server;

import data.*;
import tree.RegressionTree;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.net.Socket;

/**
 * Classe che gestisce il dialogo con un singolo client su un thread
 * dedicato, estendendo {@link Thread}. Riceve le richieste secondo il
 * protocollo dell'applicazione e le serve invocando i metodi delle classi
 * {@link Data} e {@link RegressionTree}: acquisizione del training set,
 * apprendimento, caricamento da archivio e predizione interattiva.
 */
public class ServerOneClient extends Thread {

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
    public ServerOneClient(Socket s) throws IOException {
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
            while(true) {
                try {
                    /**
                     * 0: Acquisition
                     * 1: Learn
                     * 2: Load
                     * 3: Prediction
                     */

                    // 0 -> 1 -> 3
                    // 2 -> 3
                    Object obj = in.readObject();
    
                    if (obj == null || obj.equals("END") ) {
                        break;
                    }
                    System.out.println("RECEIVED: " + obj);

                    if (obj.equals(0)) {
                        //Starting data acquisition phase!
                        tableName = (String)in.readObject();
                        System.out.println("tablename: " + tableName);

                        try {
                            trainingSet = new Data(tableName);
                        } catch (TrainingDataException e) {
                            System.out.println(e.toString());
                            out.writeObject(e.getMessage());
                            System.out.println("ANSWERING (error): " + e.getMessage());
                            continue;
                        }

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");

                    } else if (obj.equals(1)) {
                        //Starting learning phase!

                        System.out.println("Starting learning phase!");
                        tree = new RegressionTree(trainingSet);

                        try {
                            tree.salva(tableName + ".dmp");
                        } catch (IOException e) {
                            System.out.println(e.toString());
                        }

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");
                        out.writeObject(rulesToString(tree));
                        System.out.println("ANSWERING: rules sent");

                    } else if (obj.equals(2)) {
                        //Starting loading phase

                        tableName = (String) in.readObject();

                        try {
                            tree = RegressionTree.carica(tableName + ".dmp");
                        } catch (IOException | ClassNotFoundException e) {
                            System.err.println(e);
                            //return;
                        } 

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");
                        out.writeObject(rulesToString(tree));
                        System.out.println("ANSWERING: rules sent");

                    } else if (obj.equals(3)) {
                        //Starting prediction phase!
                        try {
                            Double predictClass = tree.predictClass(in, out);
                            out.writeObject("OK");
                            out.writeObject(predictClass);
                            System.out.println("ANSWERING: OK -> " + predictClass);
                        } catch (UnknownValueException e) {
                            out.writeObject(e.getMessage());
                            System.out.println("ANSWERING (error): " + e.getMessage());
                        }
                    }

                } catch(ClassNotFoundException e) {
                    System.out.println("Error: " + e);
                }
            }

            System.out.println("Closing...");

        } catch(IOException e) {
            System.err.println("IO Exception" + e);
        } finally {
            try {
                socket.close();
            } catch(IOException e) {
                System.err.println("Socket not closed" + e);
            }
        }
    }

    /**
     * Cattura in una stringa l'output prodotto da {@code tree.printRules()},
     * reindirizzando temporaneamente {@code System.out}. Consente di inviare
     * le regole al client senza modificare la classe RegressionTree.
     */
    private String rulesToString(RegressionTree tree) {
        java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
        java.io.PrintStream oldOut = System.out;
        System.setOut(new java.io.PrintStream(baos));
        try {
            tree.printRules();
        } finally {
            System.setOut(oldOut);
        }
        return baos.toString();
    }
}