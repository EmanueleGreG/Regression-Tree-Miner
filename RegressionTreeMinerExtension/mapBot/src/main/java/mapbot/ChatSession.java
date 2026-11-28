package mapbot;

import java.io.IOException;
import java.util.List;

/**
 * Classe che modella la sessione di una chat Telegram, ossia il collegamento
 * tra la chat e un'istanza del client da console ({@link ClientProcess}).
 * Raccoglie tutto lo stato della chat: il client, l'esito della sua
 * connessione al server e il messaggio con i pulsanti ancora attivi. Riceve
 * gli eventi dell'utente (testo scritto e pressione dei pulsanti), inoltrati
 * da {@link MapBot}, e gli eventi del client, di cui è l'ascoltatore
 * ({@link ClientListener}).
 * <p>
 * Gli eventi dell'utente arrivano dal thread del bot, quelli del client dal
 * thread di lettura del client. Il messaggio con i pulsanti attivi, condiviso
 * tra i due thread, è gestito da metodi {@code synchronized}; la scrittura
 * verso il client avviene invece fuori dalla sincronizzazione, così che un
 * client bloccato non possa bloccare anche la lettura del suo output.
 */
final class ChatSession implements ClientListener {

    /**
     * Inizio della riga che il client stampa ({@code System.out.println(socket)})
     * quando la connessione con il server è stabilita.
     */
    private static final String CONNECTED_MARK = "Socket[";

    /**
     * Messaggio della chat i cui pulsanti possono ancora essere premuti.
     *
     * @param messageId identificativo Telegram del messaggio con i pulsanti
     * @param choices   scelte proposte dai pulsanti del messaggio
     */
    private record ActiveKeyboard(int messageId, List<Choice> choices) {

        /**
         * Cerca tra le scelte del messaggio quella con il valore indicato.
         *
         * @param value valore del pulsante premuto (callback data)
         * @return la scelta con quel valore, oppure {@code null} se il
         *         messaggio non ne propone nessuna
         */
        Choice find(String value) {
            for (Choice choice : choices) {
                if (choice.value().equals(value)) {
                    return choice;
                }
            }
            return null;
        }
    }

    /** Identificativo della chat Telegram a cui appartiene la sessione. */
    private final long chatId;

    /** Bot a cui appartiene la sessione, da avvisare quando il client termina. */
    private final MapBot bot;

    /** Oggetto usato per inviare richieste a Telegram. */
    private final TelegramSender sender;

    /** Indirizzo del server, usato nel messaggio di server non raggiungibile. */
    private final String host;

    /** Porta del server, usata nel messaggio di server non raggiungibile. */
    private final int port;

    /** Client della sessione. */
    private final ClientProcess client;

    /**
     * Output del client precedente alla connessione con il server, ossia
     * l'eventuale errore di connessione. Usato solo dal thread di lettura del
     * client.
     */
    private final StringBuilder connectionError = new StringBuilder();

    /**
     * Indica se il client si è connesso al server, cioè se ha stampato la
     * riga {@value #CONNECTED_MARK}. Usato solo dal thread di lettura del client.
     */
    private boolean connected;

    /**
     * Unico messaggio della chat i cui pulsanti possono ancora essere premuti;
     * {@code null} se non ce n'è nessuno. Accessibile solo tramite metodi
     * {@code synchronized}.
     */
    private ActiveKeyboard activeKeyboard;

    /**
     * Costruttore di classe. Inizializza la sessione e prepara il relativo
     * client, di cui la sessione è l'ascoltatore, senza avviarlo.
     *
     * @param chatId   identificativo della chat
     * @param bot      bot a cui appartiene la sessione
     * @param sender   oggetto usato per inviare richieste a Telegram
     * @param clientCp classpath con le classi compilate del client
     * @param host     indirizzo del server
     * @param port     porta del server
     */
    ChatSession(long chatId, MapBot bot, TelegramSender sender, String clientCp, String host, int port) {
        this.chatId = chatId;
        this.bot = bot;
        this.sender = sender;
        this.host = host;
        this.port = port;
        // il client riceve questa sessione come ascoltatore, ma la userà solo dopo start()
        this.client = new ClientProcess(clientCp, host, port, this);
    }

    /**
     * Restituisce l'identificativo della chat a cui appartiene la sessione.
     *
     * @return identificativo della chat
     */
    long chatId() {
        return chatId;
    }

    // ************************************************************************
    // Ciclo di vita: avvio e chiusura del client
    // ************************************************************************

    /**
     * Avvia il client della sessione.
     *
     * @throws IOException se il processo del client non può essere avviato
     */
    void start() throws IOException {
        client.start();
    }

    /**
     * Chiude la sessione: disattiva i pulsanti in attesa e termina il client.
     */
    void close() {
        clearKeyboard();
        client.close();
    }

    // ************************************************************************
    // Eventi dell'utente: testo scritto e pressione dei pulsanti
    // ************************************************************************

    /**
     * Gestisce un testo scritto dall'utente, che è una risposta per il
     * client: i pulsanti in attesa vengono disattivati, poiché l'utente ha
     * risposto scrivendo, e il testo viene inoltrato al client.
     *
     * @param text testo scritto dall'utente
     */
    void onText(String text) {
        clearKeyboard();
        forwardToClient(text);
    }

    /**
     * Gestisce la pressione di un pulsante. Se il pulsante è valido
     * ({@link #acceptChoice(String, Integer, String)}), il suo valore viene
     * inoltrato al client, come se l'utente lo avesse scritto.
     *
     * @param queryId   identificativo della pressione del pulsante
     * @param messageId identificativo del messaggio a cui appartiene il pulsante
     * @param value     valore del pulsante premuto (callback data)
     */
    void onButton(String queryId, Integer messageId, String value) {
        String accepted = acceptChoice(queryId, messageId, value);
        if (accepted != null) {
            forwardToClient(accepted);
        }
    }

    // ************************************************************************
    // Eventi del client (ClientListener): output e terminazione
    // ************************************************************************

    /**
     * Gestisce un blocco di output del client. Finché il client non stampa la
     * riga {@value #CONNECTED_MARK}, il suo output (l'eventuale errore di
     * connessione) non viene inviato ma conservato; dopo la connessione ogni
     * blocco viene inviato nella chat ({@link #reply(String)}).
     *
     * @param output blocco di output del client
     */
    @Override
    public void onOutput(String output) {
        if (!connected) {
            if (!output.contains(CONNECTED_MARK)) {
                connectionError.append(output);
                return;
            }
            connected = true;
        }
        reply(output);  //rispondi a telegram
    }

    /**
     * Gestisce la terminazione del client. Se la sessione è ancora quella
     * corrente della chat ({@link MapBot#sessionEnded(ChatSession)}), i
     * pulsanti in attesa vengono disattivati e l'utente riceve l'avviso di
     * sessione terminata oppure, se il client non si è mai connesso, il
     * messaggio di server non raggiungibile ({@link #unreachableMessage(String)}).
     */
    @Override
    public void onExit() {
        // solo se è ancora la sessione corrente (non sostituita da /start o chiusa da /stop)
        if (!bot.sessionEnded(this)) {
            return;
        }

        clearKeyboard();
        if (connected) {
            sender.send(chatId, "Sessione terminata. /start per ricominciarla");
        } else {
            sender.send(chatId, unreachableMessage(connectionError.toString()));
        }
    }

    // ************************************************************************
    // Messaggi e pulsanti: invio nella chat e messaggio attivo
    // ************************************************************************

    /**
     * Inoltra un testo al client. Se il client non è più raggiungibile,
     * l'utente viene avvisato.
     *
     * @param text testo da inoltrare al client
     */
    private void forwardToClient(String text) {
        try {
            client.send(text);
        } catch (IOException e) {
            sender.send(chatId, "[!] Client non raggiungibile | " + e);
        }
    }

    /**
     * Invia nella chat un blocco di output del client. Se il testo propone
     * delle scelte ({@link Keyboards#choices(String)}), viene inviato con i
     * pulsanti corrispondenti ({@link #showChoices(String, List)}).
     *
     * @param text testo da inviare
     */
    private void reply(String text) {
        List<Choice> choices = Keyboards.choices(text);
        if (choices.isEmpty()) {
            sender.send(chatId, text);
            return;
        }
        showChoices(text, choices);
    }

    /**
     * Invia un testo con i pulsanti delle scelte indicate. Il messaggio
     * inviato diventa l'unico con i pulsanti attivi: quelli del messaggio
     * attivo precedente vengono rimossi.
     *
     * @param text    testo da inviare
     * @param choices scelte da mostrare come pulsanti
     */
    private synchronized void showChoices(String text, List<Choice> choices) {
        Integer messageId = sender.send(chatId, text, Keyboards.markup(choices));
        if (messageId == null) {
            return;
        }

        ActiveKeyboard previous = activeKeyboard;
        activeKeyboard = new ActiveKeyboard(messageId, choices);
        if (previous != null) {
            sender.setButtons(chatId, previous.messageId(), null);
        }
    }

    /**
     * Verifica la pressione di un pulsante e conferma a Telegram di averla
     * ricevuta. Sono validi solo i pulsanti del messaggio attivo: in tal caso
     * la scelta viene segnata sul messaggio ({@link Keyboards#chosen(String)})
     * e il messaggio smette di essere attivo. La pressione di un pulsante non
     * valido viene segnalata all'utente e, se il messaggio non è quello
     * attivo, i suoi pulsanti vengono rimossi.
     *
     * @param queryId   identificativo della pressione del pulsante
     * @param messageId identificativo del messaggio a cui appartiene il pulsante
     * @param value     valore del pulsante premuto (callback data)
     * @return valore da inoltrare al client, oppure {@code null} se il
     *         pulsante non è valido
     */
    private synchronized String acceptChoice(String queryId, Integer messageId, String value) {
        boolean onActive = activeKeyboard != null && messageId != null
                && activeKeyboard.messageId() == messageId;
        Choice choice = null;
        if (onActive) {
            choice = activeKeyboard.find(value);
        }
        if (choice == null) {
            sender.answer(queryId, "Pulsante non più valido");
            // i pulsanti di un messaggio vecchio vengono rimossi, quelli attivi restano
            if (!onActive && !Keyboards.DONE.equals(value)) {
                sender.setButtons(chatId, messageId, null);
            }
            return null;
        }

        activeKeyboard = null;
        sender.answer(queryId, null);
        sender.setButtons(chatId, messageId, Keyboards.chosen(choice.label()));
        return choice.value();
    }

    /**
     * Rimuove i pulsanti del messaggio attivo, se presente.
     */
    private synchronized void clearKeyboard() {
        ActiveKeyboard active = activeKeyboard;
        activeKeyboard = null;
        if (active != null) {
            sender.setButtons(chatId, active.messageId(), null);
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
}
