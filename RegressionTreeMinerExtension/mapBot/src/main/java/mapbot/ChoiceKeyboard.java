package mapbot;

import java.util.List;

/**
 * Classe che modella i pulsanti delle scelte di una chat Telegram. Invia i
 * messaggi con i pulsanti delle scelte proposte dal client e tiene traccia
 * dell'unico messaggio i cui pulsanti possono ancora essere premuti (il
 * messaggio attivo): mostrando nuove scelte, i pulsanti del messaggio attivo
 * precedente vengono rimossi; premendo un pulsante valido, la scelta viene
 * segnata sul messaggio e il messaggio smette di essere attivo.
 * <p>
 * I metodi vengono invocati sia dal thread del bot (testo scritto e
 * pressione dei pulsanti) sia dal thread di lettura del client (nuovo
 * output e terminazione): per questo il messaggio attivo è gestito da
 * metodi {@code synchronized}.
 */
final class ChoiceKeyboard {

    /**
     * Messaggio della chat i cui pulsanti possono ancora essere premuti.
     *
     * @param messageId identificativo Telegram del messaggio con i pulsanti
     * @param choices   scelte proposte dai pulsanti del messaggio
     */
    private record ActiveMessage(int messageId, List<Choice> choices) {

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

    /** Identificativo della chat Telegram in cui vengono mostrati i pulsanti. */
    private final long chatId;

    /** Oggetto usato per inviare richieste a Telegram. */
    private final TelegramSender sender;

    /**
     * Unico messaggio della chat i cui pulsanti possono ancora essere premuti;
     * {@code null} se non ce n'è nessuno. Accessibile solo tramite metodi
     * {@code synchronized}.
     */
    private ActiveMessage active;

    /**
     * Costruttore di classe. Inizializza i pulsanti di una chat, senza alcun
     * messaggio attivo.
     *
     * @param chatId identificativo della chat
     * @param sender oggetto usato per inviare richieste a Telegram
     */
    ChoiceKeyboard(long chatId, TelegramSender sender) {
        this.chatId = chatId;
        this.sender = sender;
    }

    /**
     * Invia nella chat un testo con i pulsanti delle scelte indicate
     * ({@link Keyboards#markup(List)}). Il messaggio inviato diventa l'unico
     * con i pulsanti attivi: quelli del messaggio attivo precedente vengono
     * rimossi. Se l'invio fallisce, il messaggio attivo resta invariato.
     *
     * @param text    testo da inviare
     * @param choices scelte da mostrare come pulsanti
     */
    synchronized void show(String text, List<Choice> choices) {
        Integer messageId = sender.send(chatId, text, Keyboards.markup(choices));
        if (messageId == null) {
            return;
        }

        ActiveMessage previous = active;
        active = new ActiveMessage(messageId, choices);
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
     * @return scelta effettuata, oppure {@code null} se il pulsante non è valido
     */
    synchronized Choice accept(String queryId, Integer messageId, String value) {
        boolean onActive = active != null && messageId != null
                && active.messageId() == messageId;
        Choice choice = null;
        if (onActive) {
            choice = active.find(value);
        }
        if (choice == null) {
            sender.answer(queryId, "Pulsante non più valido");
            // i pulsanti di un messaggio vecchio vengono rimossi, quelli attivi restano
            if (!onActive && !Keyboards.DONE.equals(value)) {
                sender.setButtons(chatId, messageId, null);
            }
            return null;
        }

        active = null;
        sender.answer(queryId, null);
        sender.setButtons(chatId, messageId, Keyboards.chosen(choice.label()));
        return choice;
    }

    /**
     * Rimuove i pulsanti del messaggio attivo, se presente.
     */
    synchronized void clear() {
        ActiveMessage previous = active;
        active = null;
        if (previous != null) {
            sender.setButtons(chatId, previous.messageId(), null);
        }
    }
}
