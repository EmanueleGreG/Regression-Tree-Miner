package mapbot;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.telegram.telegrambots.longpolling.util.DefaultLongPollingUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;


/**
 * Bot telegram: associates each chat to a client process ({@link ClientProcess})
 * and forwards the messages to both direction.
 */
final class MapBot extends DefaultLongPollingUpdateConsumer {
    /** Max lenght of Telegram messages.  */
    private static final int MAX_LEN = 4096;

    private final TelegramClient telegram;
    private final String clientCp;
    private final String host;
    private final int port;
    /** One session ({@link ClientProcess}) for each chat. */
    private final Map<Long, ClientProcess> sessions = new ConcurrentHashMap<>();
    /**
     * Chats without a session that have already been told how to start one:
     * further messages are ignored until the next /start.
     */
    private final Set<Long> noSessionNotified = ConcurrentHashMap.newKeySet();

    /**
     * Constructor.
     * 
     * @param telegram client used to send messages to Telegram.
     * @param clientCp client classpath.
     * @param host server host.
     * @param port server port.
     */
    MapBot(TelegramClient telegram, String clientCp, String host, int port) {
        this.telegram = telegram;
        this.clientCp = clientCp;
        this.host = host;
        this.port = port;
    }

    /**    (non-Javadoc)
     * 
     * @see org.telegram.telegrambots.longpolling.util.DefaultLongPollingUpdateConsumer#consume(org.telegram.telegrambots.meta.api.objects.Update)
     */
    @Override 
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        Long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText().trim();

        switch (text) {
            case "/start" -> start(chatId);
            case "/stop" -> {
                stop(chatId);
                noSessionNotified.add(chatId);
                reply(chatId, "Sessione chiusa. /start per ricominciare");
            }
            default -> forward(chatId, text);
        }

    } 

    /**
     * Starts a new client process for the chat.
     * 
     * @param chatId Telegram user's chatId.
     */
    private void start(long chatId) {
        stop(chatId);
        noSessionNotified.remove(chatId);
        ClientProcess client = new ClientProcess(clientCp, host, port,
            output -> reply(chatId, output),
            self -> {
                if (sessions.remove(chatId, self)) {
                    noSessionNotified.add(chatId);
                    reply(chatId, "Sessione terminata. /start per ricominciarla");
                }
            });
        
        sessions.put(chatId, client);

        try {
            client.start();
        } catch (IOException e) {
            sessions.remove(chatId, client);
            reply(chatId, "[!] Impossibile avviare il client | " + e);
        }
    }

    /**
     * Forwards user's text to the stdin of the chat client. Without an active
     * session, the user is told how to start one only once, until the next /start.
     *
     * @param chatId Telegram user's chatId.
     * @param text Telegram user's text.
     */
    private void forward(long chatId, String text) {
        ClientProcess client = sessions.get(chatId);
        if (client == null) {
            if (noSessionNotified.add(chatId)) {
                reply(chatId, "Nessuna sessione attiva. Usa /start per crearne una");
            }
            return;
        }

        try {
            client.send(text);
        } catch (IOException e) {
            reply(chatId, "[!] Client non raggiungibile | " + e);
        }
    }

    /**
     * Terminates the client process of the chat.
     * 
     * @param chatId Telegram user's chatId.
     */
    private void stop(long chatId) {
        ClientProcess client = sessions.remove(chatId);
        if (client != null) {
            client.close();
        }
    }

    /**
     * Terminates all client processes.
     */
    void closeAll() {
        sessions.values().forEach(ClientProcess::close);
        sessions.clear();
    }

    /**
     * Sends a text to the chat, slicing it if it exceeds Telegram's limit.
     * Blank parts are skipped because Telegram rejects empty messages.
     *
     * @param chatId Telegram user's chatId.
     * @param text Telegram user's text.
     */
    private void reply(long chatId, String text) {
        for (String part : split(text)) {
            if (part.isBlank()) {
                continue;
            }

            try {
                telegram.execute(SendMessage.builder().chatId(chatId).text(part).build());
            } catch (TelegramApiException e) {
                System.err.println("[!] Invio a Telegram fallito | " + e);
            }
        }
    }

    /**
     * Splits a text in parts of at most {@link #MAX_LEN} characters, cutting
     * after the last newline that fits, so that lines are not broken. A single
     * line longer than {@link #MAX_LEN} is cut at the limit.
     *
     * @param text text to split.
     * @return the parts, in order.
     */
    private static List<String> split(String text) {
        List<String> parts = new ArrayList<>();
        int start = 0;

        while (text.length() - start > MAX_LEN) {
            int cut = text.lastIndexOf('\n', start + MAX_LEN - 1);
            if (cut < start) {
                cut = start + MAX_LEN - 1;
            }
            parts.add(text.substring(start, cut + 1));
            start = cut + 1;
        }
        parts.add(text.substring(start));

        return parts;
    }
}
