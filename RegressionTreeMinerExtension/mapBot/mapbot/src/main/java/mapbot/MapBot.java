package mapbot;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

final class MapBot implements LongPollingSingleThreadUpdateConsumer {
    private static final int MAX_LEN = 4096;

    private final TelegramClient telegram;
    private final String clientCp;
    private final String host;
    private final int port;

    private final Map<Long, ClientProcess> sessions = new ConcurrentHashMap<>();

    MapBot(TelegramClient telegram, String clientCp, String host, int port) {
        this.telegram = telegram;
        this.clientCp = clientCp;
        this.host = host;
        this.port = port;
    }

    @Override 
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        long chatId = update.getMessage().getText().trim();

        switch (text) {
            case "/start" -> start(chatId);
            case "/stop" -> {
                stop(chatId);
                reply(chatId, "Sessione chiusa. /start per ricominciare");
            }
            default -> forward(chatId, text);
        }

    } 

    private void start(long chatId) {
        stop(chatId);
        ClientProcess client = new ClientProcess(clientCp, host, port,
            output -> reply(chatId, output), 
            self -> {
                if (sessions.remove(chatId, self)) {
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

    private void forward(long chatId, String text) {
        ClientProcess client = sessions.get(chatId);
        if (client == null) {
            reply(chatId, "Nessuna sessione attiva. Usa /start per crearne una");
            return;
        }

        try {
            client.send(text);
        } catch (IOException e) {
            reply(chatId, "[!] Client non raggiungibile | " + e);
        }
    }

    private void stop(long chatId) {
        ClientProcess client = sessions.remove(chatId);
        if (client != null) {
            client.close();
        }
    }

    void closeAll() {
        sessions.values().forEach(ClientProcess::close);
        sessions.clear();
    }

    private void reply(long chatId, String text) {
        for (int i = 0; i < text.length(); i += MAX_LEN) {
            String part = text.substring(i, Math.min(text.length(), i + MAX_LEN));
        
            try {
                telegram.execute(SendMessage.builder().chatId(chatId).text(part).build());
            } catch (TelegramApiException e) {
                System.err.println("[!] Invio a Telegram fallito | " + e);
            }
        }
    }
}
