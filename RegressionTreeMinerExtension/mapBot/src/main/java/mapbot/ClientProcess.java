package mapbot;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.file.Path;
import java.util.function.Consumer;

/**
 * Starts the client console ({@code mapClient.MainTest}) as a separated process and creates a bridge between its own stdin/stdout and the telegram bot.
 */
final class ClientProcess {

    private static final int SILENCE_MS = 200;

    private final String clientClassPath;
    private final String host;
    private final int port;
    private final Consumer<String> onOutput;
    private final Consumer<ClientProcess> onExit;

    private Process process;
    private BufferedWriter stdin;

    /**
     * Prepares the client process without starting it.
     * 
     * @param clientClassPath classpath of compiled client.
     * @param host server host.
     * @param port server port.
     * @param onOutput callback invoked with each output block from the client.
     * @param onExit callback invoked when the client process exits. 
     */
    ClientProcess(String clientClassPath, String host, int port, Consumer<String> onOutput, Consumer<ClientProcess> onExit) {
        this.clientClassPath = clientClassPath;
        this.host = host;
        this.port = port;
        this.onOutput = onOutput;
        this.onExit = onExit;
    }

    /**
     * Starts {@code java -cp <client> mapClient.MainTest host port} and the thread that reads its output.
     * 
     * @throws IOException if the process cannot be started.
     */
    void start() throws IOException {
        // Same JVM that runs the bot, independent from the PATH
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        process = new ProcessBuilder(java, "-cp", clientClassPath, "mapClient.MainTest", host, String.valueOf(port)).redirectErrorStream(true).start();
        stdin = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));

        Thread reader = new Thread(this::readOutput, "client-reader");
        reader.setDaemon(true);
        reader.start();
    }

    /**
     * Reads the stdout from the client line after line and forwards a block when the client stops writing, means that the client is waiting for an input.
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
            // Close stream or thread interrupted: the process is closed.
        }

        onExit.accept(this);
    }

    /**
     * Writes a line on the client's stdin, like it was typed on keyboard.
     * 
     * @param text text to write.
     * 
     * @throws IOException if the client's stdin is not avaible.
     */
    void send(String text) throws IOException {
        stdin.write(text);
        stdin.newLine();
        stdin.flush();
    }

    /**
     * Terminates the client process.
     */
    void close() {
        if (process != null) {
            process.destroy();
        }
    }
}
