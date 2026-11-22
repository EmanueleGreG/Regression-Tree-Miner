package mapbot;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.function.Consumer;

final class ClientProcess {

    private static final int SILENCE_MS = 200;

    private final String clientClassPath;
    private final String host;
    private final int port;
    private final Consumer<String> onOutput;
    private final Consumer<ClientProcess> onExit;

    private Process process;
    private BufferedWriter stdin;

    ClientProcess(String clientClassPath, String host, int port, Consumer<String> onOutput, Consumer<ClientProcess> onExit) {
        this.clientClassPath = clientClassPath;
        this.host = host;
        this.port = port;
        this.onOutput = onOutput
        this.onExit = onExit;
    }

    void start() throws IOException {
        process = new ProcessBuilder("java", "-cp", clientClassPath, "mapClient.MainTest", host, String.valueOf(port)).redirectErrorStream(true).start();
        stdin = new BufferedWriter(new OutputStreamWriter(process.getOutputStream()));

        Thread reader = new Thread(this::readOutput, "client-reader");
        reader.setDaemon(true);
        reader.start();
    }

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

    void send(String text) throws IOException {
        stdin.write(text);
        stdin.newLine();
        stdin.flush();
    }

    void close() {
        if (process != null) {
            process.destroy();
        }
    }
}
