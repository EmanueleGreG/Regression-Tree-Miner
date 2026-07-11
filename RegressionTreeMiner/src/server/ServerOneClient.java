package server;

import data.*;
import tree.RegressionTree;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStreamWriter;
import java.net.Socket;

public class ServerOneClient extends Thread {
    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    public ServerOneClient(Socket s) throws IOException {
        socket = s;
        out = new ObjectOutputStream(socket.getOutputStream());
        out.flush();
        in = new ObjectInputStream(socket.getInputStream());

        // Metodo che chiama run() e avvia il thread
        start();
    }

    @Override
    public void run() {
        try {
            String tableName = "";
            RegressionTree tree = null;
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
                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");

                    } else if (obj.equals(1)) {
                        //Starting learning phase!

                        Data trainingSet = null;
                        try {
                            trainingSet = new Data(tableName);
                        } catch (TrainingDataException e) {
                            System.out.println(e.toString());
                            //return;
                        }

                        System.out.println("Starting learning phase!");
                        tree = new RegressionTree(trainingSet);

                        try {
                            tree.salva(tableName + ".dmp");

                        } catch (IOException e) {
                            System.out.println(e.toString());
                        }

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");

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

                    } else if (obj.equals(3)) {
                        //Starting prediction phase!

                        out.writeObject("OK");
                        System.out.println("ANSWERING: OK");
                        

                        try {
                            Double predictClass = tree.predictClass();
                            System.out.println(predictClass);
                            out.writeObject(predictClass);

                        } catch (UnknownValueException e) {
                            System.out.println(e);

                        }

                        /*  out.writeObject("QUERY");
                            System.out.println("ANSWERING: QUERY");
                         */
                    }

                    out.writeObject("OK");
                    System.out.println("ANSWERING: OK");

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
}
