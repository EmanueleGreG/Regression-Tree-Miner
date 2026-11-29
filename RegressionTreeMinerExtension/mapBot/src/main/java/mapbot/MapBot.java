package mapbot;

import java.io.IOException;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.telegram.telegrambots.longpolling.util.DefaultLongPollingUpdateConsumer;
import org.telegram.telegrambots.meta.api.objects.CallbackQuery;
import org.telegram.telegrambots.meta.api.objects.Update;


/**
 * Classe che modella il bot Telegram. Riceve gli aggiornamenti da Telegram
 * e associa a ogni chat una sessione ({@link ChatSession}), alla quale
 * inoltra il testo scritto dall'utente e la pressione dei pulsanti. I
 * comandi gestiti sono {@code /start}, che apre una nuova sessione, e
 * {@code /stop}, che chiude quella attiva. L'invio delle richieste a
 * Telegram è delegato a {@link TelegramSender}.
 * <p>
 * Gli aggiornamenti ricevuti da Telegram vengono elaborati uno alla volta,
 * nell'ordine di arrivo, dal thread della superclasse
 * {@link DefaultLongPollingUpdateConsumer}; le sessioni vengono invece
 * chiuse anche dai thread di lettura dei client, quando un client termina
 * ({@link #sessionEnded(ChatSession)}). Per questo le sessioni sono
 * memorizzate in strutture dati concorrenti.
 */
final class MapBot extends DefaultLongPollingUpdateConsumer {

    // ************************************************************************
    // PARTE 1 - Struttura e smistamento: stato del bot e ricezione degli aggiornamenti
    // ************************************************************************

    /** Oggetto usato per inviare richieste a Telegram. */
    private final TelegramSender sender;

    /** Classpath con le classi compilate del client. */
    private final String clientCp;

    /** Indirizzo del server a cui si collegano i client. */
    private final String host;

    /** Porta del server a cui si collegano i client. */
    private final int port;

    /** Sessione attiva di ciascuna chat, indicizzata per identificativo della chat. */
    private final Map<Long, ChatSession> sessions = new ConcurrentHashMap<>();

    /**
     * Chat senza sessione a cui è già stato indicato come avviarne una: i loro
     * messaggi successivi vengono ignorati fino al prossimo {@code /start}.
     */
    private final Set<Long> noSessionNotified = ConcurrentHashMap.newKeySet();

    /**
     * Costruttore di classe. Inizializza l'oggetto per l'invio a Telegram e
     * i parametri con cui verranno avviati i client delle sessioni.
     *
     * @param sender   oggetto usato per inviare richieste a Telegram
     * @param clientCp classpath con le classi compilate del client
     * @param host     indirizzo del server
     * @param port     porta del server
     */
    MapBot(TelegramSender sender, String clientCp, String host, int port) {
        this.sender = sender;
        this.clientCp = clientCp;
        this.host = host;
        this.port = port;
    }

    /**
     * Elabora un aggiornamento ricevuto da Telegram. La pressione di un
     * pulsante viene gestita da {@link #onButton(CallbackQuery)}; i messaggi
     * non testuali vengono ignorati. Il testo {@code /start} apre una nuova
     * sessione, {@code /stop} chiude quella attiva; qualsiasi altro testo è
     * una risposta per il client e viene inoltrato alla sessione della chat
     * ({@link #forward(long, String)}).
     *
     * @param update aggiornamento ricevuto da Telegram
     */
    @Override
    public void consume(Update update) { //prende tutto da telegram
        if (update.hasCallbackQuery()) { //Se bottone, non proseguire
            onButton(update.getCallbackQuery());
            return;
        }

        //Se altri tipi di messaggio, non proseguire
        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return;
        }

        long chatId = update.getMessage().getChatId();
        String text = update.getMessage().getText().trim();

        switch (text) {
            case "/start" -> start(chatId);
            case "/stop" -> {
                stop(chatId);
                noSessionNotified.add(chatId);
                sender.send(chatId, "Sessione chiusa. /start per ricominciare");
            }
            default -> forward(chatId, text);
        }

    }

    /**
     * Gestisce la pressione di un pulsante, inoltrandola alla sessione della
     * chat ({@link ChatSession#onButton(String, Integer, String)}). Se la chat
     * non ha una sessione attiva, il pulsante non è più valido: la pressione
     * viene segnalata all'utente e i pulsanti del messaggio vengono rimossi,
     * tranne quello che indica una scelta già effettuata ({@link Keyboards#DONE}).
     *
     * @param query pressione del pulsante ricevuta da Telegram
     */
    private void onButton(CallbackQuery query) {
        if (query.getMessage() == null) {
            sender.answer(query.getId(), null);
            return;
        }

        long chatId = query.getMessage().getChatId();
        Integer messageId = query.getMessage().getMessageId();
        String value = query.getData();

        ChatSession session = sessions.get(chatId);
        if (session == null) {
            sender.answer(query.getId(), "Pulsante non più valido");
            if (!Keyboards.DONE.equals(value)) {
                sender.setButtons(chatId, messageId, null);
            }
            return;
        }

        session.onButton(query.getId(), messageId, value);
    }

    // ************************************************************************
    // PARTE 2 - Sessioni: apertura, inoltro dei messaggi e chiusura
    // ************************************************************************

    /**
     * Apre una nuova sessione per la chat, chiudendo l'eventuale sessione
     * precedente, e ne avvia il client. Se il client non può essere avviato,
     * la sessione viene scartata e l'utente viene avvisato.
     *
     * @param chatId identificativo della chat
     */
    private void start(long chatId) {
        stop(chatId);       //chiude la sessione precedente
        noSessionNotified.remove(chatId);

        ChatSession session = new ChatSession(chatId, this, sender, clientCp, host, port);
        // registrata prima dell'avvio, così che sia già presente se il client termina subito
        sessions.put(chatId, session);

        try {
            session.start();
        } catch (IOException e) {
            sessions.remove(chatId, session);
            sender.send(chatId, "[!] Impossibile avviare il client | " + e);
        }
    }

    /**
     * Inoltra un testo alla sessione della chat ({@link ChatSession#onText(String)}).
     * Se la chat non ha una sessione attiva, all'utente viene indicato come
     * avviarne una solo la prima volta, fino al successivo {@code /start}.
     *
     * @param chatId identificativo della chat
     * @param text   testo da inoltrare
     */
    private void forward(long chatId, String text) {
        ChatSession session = sessions.get(chatId);
        if (session == null) {
            if (noSessionNotified.add(chatId)) {
                sender.send(chatId, "Nessuna sessione attiva. Usa /start per crearne una");
            }
            return;
        }
        session.onText(text);
    }

    /**
     * Chiude la sessione della chat, se presente. La sessione viene rimossa
     * prima della chiusura, così che la terminazione del suo client non venga
     * segnalata all'utente come fine della sessione.
     *
     * @param chatId identificativo della chat
     */
    private void stop(long chatId) {
        ChatSession session = sessions.remove(chatId);
        if (session != null) {
            session.close();
        }
    }

    /**
     * Chiude tutte le sessioni ({@link ChatSession#close()}). Viene invocato
     * allo spegnimento del bot, così che nessun client resti in esecuzione e
     * nessun pulsante resti attivo nelle chat.
     */
    void closeAll() {
        sessions.values().forEach(ChatSession::close);
        sessions.clear();
    }

    /**
     * Registra la terminazione del client di una sessione. La sessione viene
     * rimossa solo se è ancora quella corrente della chat, cioè se non è stata
     * sostituita da un nuovo {@code /start} né chiusa da {@code /stop}; in tal
     * caso la chat viene segnata come già avvisata, poiché la sessione
     * comunicherà all'utente come ricominciare. Invocato da
     * {@link ChatSession#onExit()} sul thread di lettura del client.
     *
     * @param session sessione il cui client è terminato
     * @return {@code true} se la sessione era quella corrente ed è stata
     *         rimossa, {@code false} altrimenti
     */
    boolean sessionEnded(ChatSession session) {
        boolean wasCurrent = sessions.remove(session.chatId(), session);
        if (wasCurrent) {
            noSessionNotified.add(session.chatId());
        }
        return wasCurrent;
    }
}
