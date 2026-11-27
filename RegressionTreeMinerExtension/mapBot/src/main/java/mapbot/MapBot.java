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
 * Classe che modella il bot Telegram. Associa a ogni chat una sessione,
 * ossia un'istanza del client da console ({@link ClientProcess}) collegata
 * al server, e inoltra i messaggi in entrambe le direzioni: il testo scritto
 * dall'utente viene inviato al client, l'output del client viene inviato
 * nella chat. Quando il client propone una scelta, il bot la presenta come
 * pulsanti cliccabili ({@link Keyboards}). I comandi gestiti sono
 * {@code /start}, che apre una nuova sessione, e {@code /stop}, che chiude
 * quella attiva.
 * <p>
 * Gli aggiornamenti ricevuti da Telegram vengono elaborati uno alla volta,
 * nell'ordine di arrivo, dal thread della superclasse
 * {@link DefaultLongPollingUpdateConsumer}; l'output dei client viene invece
 * consegnato dai rispettivi thread di lettura. Per questo lo stato del bot è
 * memorizzato in strutture dati concorrenti.
 */
final class MapBot extends DefaultLongPollingUpdateConsumer {

    // ************************************************************************
    // PARTE 1 - Struttura e smistamento: stato del bot e ricezione degli aggiornamenti
    // ************************************************************************

    /** Lunghezza massima, in caratteri, di un messaggio Telegram. */
    private static final int MAX_LEN = 4096;

    /**
     * Inizio della riga che il client stampa ({@code System.out.println(socket)})
     * quando la connessione con il server è stabilita.
     */
    private static final String CONNECTED_MARK = "Socket[";

    /**
     * Messaggio di una chat i cui pulsanti possono ancora essere premuti.
     *
     * @param messageId identificativo Telegram del messaggio con i pulsanti
     * @param choices   mappa che associa a ogni valore dei pulsanti la relativa etichetta
     */
    private record ActiveKeyboard(int messageId, Map<String, String> choices) {
    }

    /** Client usato per inviare richieste a Telegram. */
    private final TelegramClient telegram;

    /** Classpath con le classi compilate del client. */
    private final String clientCp;

    /** Indirizzo del server a cui si collegano i client. */
    private final String host;

    /** Porta del server a cui si collegano i client. */
    private final int port;

    /** Sessione attiva ({@link ClientProcess}) di ciascuna chat, indicizzata per identificativo della chat. */
    private final Map<Long, ClientProcess> sessions = new ConcurrentHashMap<>();

    /**
     * Chat senza sessione a cui è già stato indicato come avviarne una: i loro
     * messaggi successivi vengono ignorati fino al prossimo {@code /start}.
     */
    private final Set<Long> noSessionNotified = ConcurrentHashMap.newKeySet();

    /** Per ciascuna chat, l'unico messaggio i cui pulsanti possono ancora essere premuti. */
    private final Map<Long, ActiveKeyboard> keyboards = new ConcurrentHashMap<>();

    /**
     * Costruttore di classe. Inizializza il client Telegram e i parametri
     * con cui verranno avviati i client delle sessioni.
     *
     * @param telegram client usato per inviare richieste a Telegram
     * @param clientCp classpath con le classi compilate del client
     * @param host     indirizzo del server
     * @param port     porta del server
     */
    MapBot(TelegramClient telegram, String clientCp, String host, int port) {
        this.telegram = telegram;
        this.clientCp = clientCp;
        this.host = host;
        this.port = port;
    }

    /**
     * Elabora un aggiornamento ricevuto da Telegram. La pressione di un
     * pulsante viene gestita da {@link #onButton(CallbackQuery)}; i messaggi
     * non testuali vengono ignorati. Il testo {@code /start} apre una nuova
     * sessione, {@code /stop} chiude quella attiva; qualsiasi altro testo è
     * una risposta per il client: i pulsanti in attesa vengono disattivati,
     * poiché l'utente ha risposto scrivendo, e il testo viene inoltrato.
     *
     * @param update aggiornamento ricevuto da Telegram
     */
    @Override
    public void consume(Update update) { //prende tutto da telegram
        if (update.hasCallbackQuery()) { //Se bottone, non proseguire
            onButton(update.getCallbackQuery()); 
            return;
        }

        if (!update.hasMessage() || !update.getMessage().hasText()) { //Se altri tipi di messaggio, non proseguire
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
                // risposta scritta: i pulsanti in attesa non sono più validi
                clearKeyboard(chatId);
                forward(chatId, text);
            }
        }

    }

    // ************************************************************************
    // PARTE 2 - Sessioni: apertura, inoltro dei messaggi e chiusura dei client
    // ************************************************************************

    /**
     * Apre una nuova sessione per la chat, chiudendo l'eventuale sessione
     * precedente, e avvia il relativo client. Finché il client non stampa la
     * riga {@value #CONNECTED_MARK}, il suo output (l'eventuale errore di
     * connessione) non viene inoltrato ma conservato: se il client termina
     * senza essersi connesso, l'utente riceve un messaggio che segnala il
     * server non raggiungibile ({@link #unreachableMessage(String)});
     * altrimenti, alla terminazione del client, riceve l'avviso di sessione
     * terminata.
     *
     * @param chatId identificativo della chat
     */
    private void start(long chatId) {
        stop(chatId);       //chiude la sessione precedente
        noSessionNotified.remove(chatId);

        // Entrambe le callback sono eseguite dallo stesso thread di lettura del client.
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
                reply(chatId, output);  //rispondi a telegram
            },
            self -> {
                // solo se è ancora la sessione corrente (non sostituita da /start o chiusa da /stop)
                if (sessions.remove(chatId, self)) {
                    clearKeyboard(chatId);
                    noSessionNotified.add(chatId);
                    if (connected.get()) {
                        reply(chatId, "Sessione terminata. /start per ricominciarla");
                    } else {
                        reply(chatId, unreachableMessage(connectionError.toString()));
                    }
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
     * Costruisce il messaggio mostrato quando il client non è riuscito a
     * connettersi al server. Il motivo viene ricavato dall'errore stampato
     * dal client, prendendo la parte successiva ai due punti.
     *
     * @param clientOutput output del client prima della terminazione (ad
     *                     esempio {@code java.net.ConnectException: Connection refused})
     * @return messaggio per l'utente, con indirizzo e porta del server e il motivo dell'errore
     */
    private String unreachableMessage(String clientOutput) {
        String reason = clientOutput.strip();
        int colon = reason.indexOf(": ");
        if (colon >= 0) {
            reason = reason.substring(colon + 2);
        }
        String message = "[!] Server non raggiungibile su " + host + ":" + port;
        if (!reason.isEmpty()) {
            message += " (" + reason + ")";
        }
        return message + ".\nAvvia il server, poi usa /start per riprovare.";
    }

    /**
     * Inoltra un testo allo standard input del client della chat. Se la chat
     * non ha una sessione attiva, all'utente viene indicato come avviarne una
     * solo la prima volta, fino al successivo {@code /start}.
     *
     * @param chatId identificativo della chat
     * @param text   testo da inoltrare al client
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
     * Chiude la sessione della chat, se presente: disattiva i pulsanti in
     * attesa e termina il relativo client.
     *
     * @param chatId identificativo della chat
     */
    private void stop(long chatId) {
        clearKeyboard(chatId);
        ClientProcess client = sessions.remove(chatId);
        if (client != null) {
            client.close();
        }
    }

    /**
     * Termina i client di tutte le sessioni. Viene invocato allo spegnimento
     * del bot, così che nessun client resti in esecuzione.
     */
    void closeAll() {
        sessions.values().forEach(ClientProcess::close);
        sessions.clear();
    }

    // ************************************************************************
    // PARTE 3 - Messaggi e pulsanti: invio su Telegram e gestione dei clic
    // ************************************************************************

    /**
     * Gestisce la pressione di un pulsante. Sono validi solo i pulsanti del
     * messaggio attivo della chat: in tal caso la scelta viene segnata sul
     * messaggio ({@link Keyboards#chosen(String)}) e il valore viene
     * inoltrato al client, come se l'utente lo avesse scritto. La pressione
     * di un pulsante non valido viene segnalata all'utente e, se il messaggio
     * non è quello attivo, i suoi pulsanti vengono rimossi.
     *
     * @param query pressione del pulsante ricevuta da Telegram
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
            // i pulsanti di un messaggio vecchio vengono rimossi, quelli attivi restano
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
     * Invia un testo nella chat, suddividendolo in più messaggi se supera la
     * lunghezza massima consentita da Telegram ({@link #split(String)}). Le
     * parti vuote vengono scartate, poiché Telegram rifiuta i messaggi vuoti.
     * Se il testo propone delle scelte ({@link Keyboards#choices(String)}), i
     * pulsanti vengono aggiunti all'ultima parte e diventano gli unici attivi
     * della chat: quelli del messaggio attivo precedente vengono rimossi.
     *
     * @param chatId identificativo della chat
     * @param text   testo da inviare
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
     * Rimuove i pulsanti del messaggio attivo della chat, se presente.
     *
     * @param chatId identificativo della chat
     */
    private void clearKeyboard(long chatId) {
        ActiveKeyboard active = keyboards.remove(chatId);
        if (active != null) {
            setButtons(chatId, active.messageId(), null);
        }
    }

    /**
     * Sostituisce i pulsanti di un messaggio già inviato. Un eventuale errore
     * di Telegram viene segnalato su standard error.
     *
     * @param chatId    identificativo della chat
     * @param messageId identificativo del messaggio; se {@code null} non viene fatto nulla
     * @param buttons   nuovi pulsanti, oppure {@code null} per rimuoverli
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
     * Conferma a Telegram la ricezione della pressione di un pulsante, così
     * che il pulsante smetta di apparire in caricamento, mostrando
     * eventualmente un breve avviso all'utente.
     *
     * @param queryId identificativo della pressione del pulsante
     * @param text    avviso da mostrare all'utente, oppure {@code null}
     */
    private void answer(String queryId, String text) {
        try {
            telegram.execute(AnswerCallbackQuery.builder().callbackQueryId(queryId).text(text).build());
        } catch (TelegramApiException e) {
            System.err.println("[!] Risposta al pulsante fallita | " + e);
        }
    }

    /**
     * Suddivide un testo in parti di al più {@value #MAX_LEN} caratteri,
     * tagliando dopo l'ultimo a capo che rientra nel limite, così da non
     * spezzare le righe. Una singola riga più lunga del limite viene tagliata
     * al limite stesso.
     *
     * @param text testo da suddividere
     * @return parti del testo, nell'ordine originale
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
