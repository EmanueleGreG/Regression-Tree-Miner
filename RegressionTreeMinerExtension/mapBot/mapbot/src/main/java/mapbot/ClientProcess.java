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

}
