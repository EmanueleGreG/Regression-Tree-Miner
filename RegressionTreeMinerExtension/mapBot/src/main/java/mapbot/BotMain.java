package mapbot;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

/**
 * Entry point of the Telegram bot. Reads the server address from the command
 * line, the bot token from the {@value #DOTENV_FILE} file in the working
 * directory, and starts the long polling application.
 * <p>
 * Usage: {@code java -jar mapBot.jar <server-host> <server-port> [client-classpath]}
 * <ul>
 * <li>{@code server-host}: host of the server.</li>
 * <li>{@code server-port}: port the server is listening on (the same passed to the server).</li>
 * <li>{@code client-classpath} (default {@value #DEFAULT_CLIENT_CP}): directory with the compiled client classes.</li>
 * </ul>
 * The {@value #DOTENV_FILE} file must contain {@code BOT_TOKEN=<token>}.
 */
public final class BotMain {

    private static final String DOTENV_FILE = ".env";
    private static final String DEFAULT_CLIENT_CP = "../mapClient/bin";
    private static final int MIN_PORT = 1;
    private static final int MAX_PORT = 65535;
    private static final String USAGE =
            "Usage: java -jar mapBot.jar <server-host> <server-port> [client-classpath]";

    public static void main(String[] args) throws Exception {
        if (args.length < 2 || args.length > 3) {
            System.err.println(USAGE);
            return;
        }

        String host = args[0];
        String clientCp = (args.length == 3) ? args[2] : DEFAULT_CLIENT_CP;

        int port;
        try {
            port = Integer.parseInt(args[1]);
            if (port < MIN_PORT || port > MAX_PORT) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            System.err.println("[!] Invalid server port: " + args[1]
                    + " (expected " + MIN_PORT + "-" + MAX_PORT + ")");
            return;
        }

        Path dotEnvFile = Path.of(DOTENV_FILE);
        if (!Files.isRegularFile(dotEnvFile)) {
            System.err.println("[!] " + dotEnvFile.toAbsolutePath() + " not found");
            return;
        }
        String token = loadDotEnv(dotEnvFile).get("BOT_TOKEN");
        if (token == null || token.isBlank()) {
            System.err.println("[!] BOT_TOKEN is not set in " + DOTENV_FILE);
            return;
        }

        Path clientMain = Path.of(clientCp, "mapClient", "MainTest.class");
        if (!Files.isRegularFile(clientMain)) {
            System.err.println("[!] Compiled client not found: " + clientMain.toAbsolutePath()
                    + " (compile mapClient or pass its classpath as third argument)");
            return;
        }

        OkHttpTelegramClient telegram = new OkHttpTelegramClient(token);
        setCommands(telegram);

        MapBot bot = new MapBot(telegram, clientCp, host, port);
        Runtime.getRuntime().addShutdownHook(new Thread(bot::closeAll));

        try (TelegramBotsLongPollingApplication app = new TelegramBotsLongPollingApplication()) {
            app.registerBot(token, bot);
            System.out.println("Bot started (server " + host + ":" + port + ", client " + clientCp + ")");
            Thread.currentThread().join();
        }
    }

    /**
     * Registers the bot commands, shown by Telegram in the "Menu" button of
     * the chat. A failure is reported but does not stop the bot.
     *
     * @param telegram client used to send requests to Telegram.
     */
    private static void setCommands(TelegramClient telegram) {
        try {
            telegram.execute(SetMyCommands.builder()
                    .command(new BotCommand("start", "Avvia una nuova sessione"))
                    .command(new BotCommand("stop", "Chiude la sessione attiva"))
                    .build());
        } catch (TelegramApiException e) {
            System.err.println("[!] Cannot set the bot commands menu | " + e);
        }
    }

    /**
     * Reads a {@code KEY=value} file. Blank lines and lines starting with
     * {@code #} are ignored; quotes around the value are removed.
     *
     * @param file file to read (its existence is checked by the caller).
     * @return the variables found in the file.
     */
    private static Map<String, String> loadDotEnv(Path file) {
        Map<String, String> vars = new HashMap<>();

        try {
            for (String raw : Files.readAllLines(file)) {
                // BOM that some Windows editors add at the start of the file
                String line = raw.replace("﻿", "").strip();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }

                int eq = line.indexOf('=');
                if (eq <= 0) {
                    System.err.println("[!] Ignored line in " + file + ": " + line);
                    continue;
                }

                String key = line.substring(0, eq).strip();
                String value = line.substring(eq + 1).strip();
                if (value.length() >= 2
                        && (value.startsWith("\"") && value.endsWith("\"")
                         || value.startsWith("'") && value.endsWith("'"))) {
                    value = value.substring(1, value.length() - 1);
                }
                vars.put(key, value);
            }
        } catch (IOException e) {
            System.err.println("[!] Cannot read " + file + " | " + e);
        }

        return vars;
    }
}
