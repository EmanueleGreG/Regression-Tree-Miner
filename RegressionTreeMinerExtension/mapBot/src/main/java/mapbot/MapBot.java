package mapbot;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;

import org.telegram.telegrambots.longpolling.util.DefaultLongPollingUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;


/**
 * Bot telegram: associates each chat to a client process ({@link ClientProcess})
 * and forwards the messages to both direction. When the client offers a choice,
 * the bot shows it as inline buttons (see {@link Keyboards}).
 */
final class MapBot extends DefaultLongPollingUpdateConsumer {
    /** Max lenght of Telegram messages.  */
    private static final int MAX_LEN = 4096;
    /** Printed by the client ({@code System.out.println(socket)}) once connected to the server. */
    private static final String CONNECTED_MARK = "Socket[";

    /**
     * Message of a chat whose buttons are still active.
     *
     * @param messageId Telegram id of the message carrying the buttons.
     * @param choices value to label of its buttons.
     */
    private record ActiveKeyboard(int messageId, Map<String, String> choices) {
    }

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
    /** For each chat, the only message whose buttons can still be pressed. */
    private final Map<Long, ActiveKeyboard> keyboards = new ConcurrentHashMap<>();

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
        if (update.hasCallbackQuery()) {
            onButton(update.getCallbackQuery());
            return;
        }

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
            default -> {
                // typed answer: the pending buttons are no longer valid
                clearKeyboard(chatId);
                forward(chatId, text);
            }
        }

    }

    /**
     * Handles the press of an inline button. Only the buttons of the latest
     * message with choices are valid: the choice is marked on the message and
     * its value is forwarded to the client, as if the user had typed it.
     *
     * @param query the button press.
     */
    private void onButton(CallbackQuery query) {
        if (query.getMessage() == null) {
            answer(query.getId(), null);
            return;
        }

        long chatId = query.getMessage().getChatId();
        Integer messageId = query.getMessage().getMessageId();
        String value = query.getData();
        ActiveKeyboard active = keyboards.get(chatId);

        boolean onActive = active != null && messageId != null && active.messageId() == messageId;
        if (!onActive || !active.choices().containsKey(value)) {
            answer(query.getId(), "Pulsante non più valido");
            // buttons left on an old message are removed; the active ones are kept
            if (!onActive && !Keyboards.DONE.equals(value)) {
                setButtons(chatId, messageId, null);
            }
            return;
        }

        keyboards.remove(chatId, active);
        answer(query.getId(), null);
        setButtons(chatId, messageId, Keyboards.chosen(active.choices().get(value)));
        forward(chatId, value);
    }

    /**
     * Starts a new client process for the chat.
     *
     * @param chatId Telegram user's chatId.
     */
    private void start(long chatId) {
        stop(chatId);
        noSessionNotified.remove(chatId);

        // Until the client prints its socket it is not connected to the server:
        // its output (the connection error) is kept, and replaced by a clear
        // message if the client exits without connecting.
        // Both callbacks run on the same reader thread of the client.
        AtomicBoolean connected = new AtomicBoolean(false);
        StringBuilder connectionError = new StringBuilder();

        ClientProcess client = new ClientProcess(clientCp, host, port,
            output -> {
                if (!connected.get()) {
                    if (!output.contains(CONNECTED_MARK)) {
                        connectionError.append(output);
                        return;
                    }
                    connected.set(true);
                }
                reply(chatId, output);
            },
            self -> {
                if (sessions.remove(chatId, self)) {
                    clearKeyboard(chatId);
                    noSessionNotified.add(chatId);
                    reply(chatId, connected.get()
                            ? "Sessione terminata. /start per ricominciarla"
                            : unreachableMessage(connectionError.toString()));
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
     * Builds the message shown when the client could not connect to the server.
     *
     * @param clientOutput what the client printed (e.g. {@code java.net.ConnectException: Connection refused}).
     * @return the message for the user.
     */
    private String unreachableMessage(String clientOutput) {
        String reason = clientOutput.strip();
        int colon = reason.indexOf(": ");
        if (colon >= 0) {
            reason = reason.substring(colon + 2);
        }
        return "[!] Server non raggiungibile su " + host + ":" + port
                + (reason.isEmpty() ? "" : " (" + reason + ")") + ".\n"
                + "Avvia il server, poi usa /start per riprovare.";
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
     * Terminates the client process of the chat and disables its buttons.
     *
     * @param chatId Telegram user's chatId.
     */
    private void stop(long chatId) {
        clearKeyboard(chatId);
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
     * Blank parts are skipped because Telegram rejects empty messages. If the
     * text offers choices, the buttons are attached to its last part and
     * become the only active ones of the chat.
     *
     * @param chatId Telegram user's chatId.
     * @param text Telegram user's text.
     */
    private void reply(long chatId, String text) {
        List<String> parts = new ArrayList<>(split(text));
        parts.removeIf(String::isBlank);

        Map<String, String> choices = Keyboards.choices(text);

        for (int i = 0; i < parts.size(); i++) {
            boolean withButtons = !choices.isEmpty() && i == parts.size() - 1;
            SendMessage.SendMessageBuilder<?, ?> message = SendMessage.builder().chatId(chatId).text(parts.get(i));
            if (withButtons) {
                message.replyMarkup(Keyboards.markup(choices));
            }

            try {
                Message sent = telegram.execute(message.build());
                if (withButtons && sent != null) {
                    ActiveKeyboard previous = keyboards.put(chatId, new ActiveKeyboard(sent.getMessageId(), choices));
                    if (previous != null) {
                        setButtons(chatId, previous.messageId(), null);
                    }
                }
            } catch (TelegramApiException e) {
                System.err.println("[!] Invio a Telegram fallito | " + e);
            }
        }
    }

    /**
     * Removes the active buttons of the chat, if any.
     *
     * @param chatId Telegram user's chatId.
     */
    private void clearKeyboard(long chatId) {
        ActiveKeyboard active = keyboards.remove(chatId);
        if (active != null) {
            setButtons(chatId, active.messageId(), null);
        }
    }

    /**
     * Replaces the buttons of a message already sent.
     *
     * @param chatId Telegram user's chatId.
     * @param messageId id of the message.
     * @param buttons new buttons, or {@code null} to remove them.
     */
    private void setButtons(long chatId, Integer messageId, InlineKeyboardMarkup buttons) {
        if (messageId == null) {
            return;
        }
        try {
            telegram.execute(EditMessageReplyMarkup.builder()
                    .chatId(chatId).messageId(messageId).replyMarkup(buttons).build());
        } catch (TelegramApiException e) {
            System.err.println("[!] Modifica dei pulsanti fallita | " + e);
        }
    }

    /**
     * Acknowledges a button press, so that Telegram stops showing it as loading.
     *
     * @param queryId id of the button press.
     * @param text short notice shown to the user, or {@code null}.
     */
    private void answer(String queryId, String text) {
        try {
            telegram.execute(AnswerCallbackQuery.builder().callbackQueryId(queryId).text(text).build());
        } catch (TelegramApiException e) {
            System.err.println("[!] Risposta al pulsante fallita | " + e);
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
