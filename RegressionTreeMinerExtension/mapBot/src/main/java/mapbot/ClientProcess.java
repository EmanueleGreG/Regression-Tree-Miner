package mapbot;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Classe che modella il collegamento tra il bot e un'istanza del client da
 * console ({@code mapClient.MainTest}). Avvia il client come processo
 * separato e fa da ponte con i suoi flussi standard: il testo ricevuto dal
 * bot viene scritto sullo standard input del client, come se fosse digitato
 * da tastiera, mentre lo standard output del client viene raccolto in
 * blocchi e consegnato al bot tramite una callback. In questo modo il client
 * viene usato senza alcuna modifica.
 */
final class ClientProcess {

    /**
     * Millisecondi di silenzio dopo i quali un blocco di output si considera
     * completo: il client ha smesso di scrivere ed è in attesa di input.
     */
    private static final int SILENCE_MS = 200;

    /** Classpath con le classi compilate del client. */
    private final String clientClassPath;

    /** Indirizzo del server, passato al client come primo argomento. */
    private final String host;

    /** Porta del server, passata al client come secondo argomento. */
    private final int port;

    /** Callback invocata con ciascun blocco di output del client. */
    private final Consumer<String> onOutput;

    /** Callback invocata, con questa istanza, quando il processo del client termina. */
    private final Consumer<ClientProcess> onExit;

    /** Processo del client; {@code null} finché non viene invocato {@link #start()}. */
    private Process process;

    /** Flusso verso lo standard input del client. */
    private BufferedWriter stdin;

    /**
     * Costruttore di classe. Inizializza i parametri del client da avviare
     * e le callback, senza avviare il processo.
     *
     * @param clientClassPath classpath con le classi compilate del client
     * @param host            indirizzo del server
     * @param port            porta del server
     * @param onOutput        callback invocata con ciascun blocco di output del client
     * @param onExit          callback invocata quando il processo del client termina
     */
    ClientProcess(String clientClassPath, String host, int port, Consumer<String> onOutput, Consumer<ClientProcess> onExit) {
        this.clientClassPath = clientClassPath;
        this.host = host;
        this.port = port;
        this.onOutput = onOutput;
        this.onExit = onExit;
    }

    /**
     * Avvia il processo {@code java -cp <clientClassPath> mapClient.MainTest
     * <host> <port>}, usando lo stesso eseguibile {@code java} che esegue il
     * bot, e unisce lo standard error del client al suo standard output.
     * Avvia quindi un thread daemon che legge l'output del client
     * ({@link #readOutput()}).
     *
     * @throws IOException se il processo del client non può essere avviato
     */
    void start() throws IOException {
        // stessa JVM che esegue il bot, indipendentemente dal PATH
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        process = new ProcessBuilder(java, "-cp", clientClassPath, "mapClient.MainTest", host, String.valueOf(port)).redirectErrorStream(true).start();
        stdin = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));

        Thread reader = new Thread(this::readOutput, "client-reader");
        reader.setDaemon(true);
        reader.start();
    }

    /**
     * Legge l'output del client riga per riga e lo accumula in un blocco.
     * Quando non ci sono altre righe disponibili attende
     * {@value #SILENCE_MS} ms: se nel frattempo il client non ha scritto
     * altro, il blocco viene considerato completo (il client è in attesa di
     * input) e viene consegnato a {@code onOutput}. Alla terminazione del
     * processo consegna l'eventuale blocco residuo e invoca {@code onExit}.
     */
    private void readOutput() {
        try (BufferedReader out = new BufferedReader(new InputStreamReader(process.getInputStream()))) {
            StringBuilder block = new StringBuilder();
            String line;

            while((line = out.readLine()) != null) {
                block.append(line).append('\n');

                if (!out.ready()) {
                    Thread.sleep(SILENCE_MS);

                    if (!out.ready()) {
                        onOutput.accept(block.toString());
                        block.setLength(0);
                    }
                }
            }

            if (!block.isEmpty()) {
                onOutput.accept(block.toString());
            }
        } catch (IOException | InterruptedException e) {
            // flusso chiuso o thread interrotto: il processo è terminato
        }

        onExit.accept(this);
    }

    /**
     * Scrive una riga sullo standard input del client, come se fosse
     * digitata da tastiera e confermata con Invio.
     *
     * @param text testo da inviare al client
     * @throws IOException se lo standard input del client non è più
     *                     disponibile (ad esempio perché il processo è terminato)
     */
    void send(String text) throws IOException {
        stdin.write(text);
        stdin.newLine();
        stdin.flush();
    }

    /**
     * Termina il processo del client, se è stato avviato. La terminazione
     * chiude anche la connessione del client con il server.
     */
    void close() {
        if (process != null) {
            process.destroy();
        }
    }
}
