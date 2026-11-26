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
 * Classe che modella il punto di avvio del bot Telegram. Ricava da riga di
 * comando l'indirizzo del server e il classpath del client, legge il token
 * del bot dal file {@value #DOTENV_FILE} presente nella cartella di lavoro,
 * registra il menu dei comandi e avvia la ricezione dei messaggi da Telegram
 * (long polling), delegandone la gestione a {@link MapBot}.
 * <p>
 * Utilizzo:
 * {@code java -jar mapBot.jar <server-host> <server-port> [client-classpath]}
 * <ul>
 * <li>{@code server-host}: indirizzo del server.</li>
 * <li>{@code server-port}: porta su cui il server è in ascolto (la stessa
 * passata all'avvio del server).</li>
 * <li>{@code client-classpath}: cartella con le classi compilate del client;
 * se omesso vale {@value #DEFAULT_CLIENT_CP}.</li>
 * </ul>
 * Il file {@value #DOTENV_FILE} deve contenere la riga
 * {@code BOT_TOKEN=<token>}.
 */
public final class BotMain {

    /** Nome del file, nella cartella di lavoro, che contiene il token del bot. */
    private static final String DOTENV_FILE = ".env";

    /** Classpath di default del client, relativo alla cartella {@code mapBot}. */
    private static final String DEFAULT_CLIENT_CP = "../mapClient/bin";

    /** Minimo numero di porta accettato (la porta 0 è esclusa). */
    private static final int MIN_PORT = 1;

    /** Massimo numero di porta TCP (16 bit senza segno). */
    private static final int MAX_PORT = 65535;

    /** Messaggio che descrive la sintassi del comando di avvio. */
    private static final String USAGE =
            "Usage: java -jar mapBot.jar <server-host> <server-port> [client-classpath]";

    /**
     * Metodo {@code main} del bot. Verifica gli argomenti da riga di comando
     * (indirizzo e porta del server, classpath opzionale del client),
     * controllando che la porta sia un intero compreso tra {@value #MIN_PORT}
     * e {@value #MAX_PORT}; legge il token dal file {@value #DOTENV_FILE} e
     * verifica che il client sia stato compilato. Se uno dei controlli
     * fallisce stampa un messaggio di errore e termina senza avviare il bot.
     * Altrimenti registra il menu dei comandi, istanzia {@link MapBot}, ne
     * registra la chiusura dei client allo spegnimento della JVM
     * ({@link MapBot#closeAll()}) e avvia la ricezione dei messaggi,
     * restando in attesa finché il processo non viene interrotto.
     *
     * @param args argomenti da riga di comando: {@code args[0]} indirizzo del
     *             server, {@code args[1]} porta del server, {@code args[2]}
     *             (opzionale) classpath del client
     * @throws Exception se la registrazione del bot presso Telegram fallisce
     *                   (ad esempio per un token non valido) o se l'attesa
     *                   del thread principale viene interrotta
     */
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
            // il lavoro avviene nei thread della libreria: il main resta in attesa
            Thread.currentThread().join();
        }
    }

    /**
     * Registra presso Telegram i comandi del bot ({@code /start} e
     * {@code /stop}), mostrati dal pulsante "Menu" della chat. Un eventuale
     * errore viene segnalato su standard error senza interrompere l'avvio,
     * poiché il menu non è necessario al funzionamento del bot.
     *
     * @param telegram client usato per inviare le richieste a Telegram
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
     * Legge un file nel formato {@code CHIAVE=valore}, una coppia per riga.
     * Le righe vuote e quelle che iniziano con {@code #} vengono ignorate;
     * le righe prive di {@code =} vengono segnalate su standard error e
     * saltate; le virgolette (singole o doppie) attorno al valore vengono
     * rimosse. Un errore di lettura viene segnalato su standard error e
     * produce le sole coppie lette fino a quel momento.
     *
     * @param file file da leggere (la sua esistenza è verificata dal chiamante)
     * @return mappa che associa a ogni chiave il relativo valore
     */
    private static Map<String, String> loadDotEnv(Path file) {
        Map<String, String> vars = new HashMap<>();

        try {
            for (String raw : Files.readAllLines(file)) {
                // BOM che alcuni editor Windows inseriscono all'inizio del file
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
