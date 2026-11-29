package mapbot;

import java.util.ArrayList;
import java.util.List;

import org.telegram.telegrambots.meta.api.methods.AnswerCallbackQuery;
import org.telegram.telegrambots.meta.api.methods.commands.SetMyCommands;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.updatingmessages.EditMessageReplyMarkup;
import org.telegram.telegrambots.meta.api.objects.commands.BotCommand;
import org.telegram.telegrambots.meta.api.objects.message.Message;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

/**
 * Classe che modella l'invio di richieste a Telegram da parte del bot:
 * invio di messaggi (eventualmente con pulsanti), modifica dei pulsanti di
 * un messaggio già inviato, conferma della pressione di un pulsante e
 * registrazione del menu dei comandi. Gli errori di Telegram vengono
 * segnalati su standard error senza interrompere il bot.
 */
final class TelegramSender {

    /** Lunghezza massima, in caratteri, di un messaggio Telegram. */
    private static final int MAX_LEN = 4096;

    /** Client usato per inviare le richieste a Telegram. */
    private final TelegramClient telegram;

    /**
     * Costruttore di classe. Inizializza il client usato per inviare le
     * richieste a Telegram.
     *
     * @param telegram client usato per inviare le richieste a Telegram
     */
    TelegramSender(TelegramClient telegram) {
        this.telegram = telegram;
    }

    /**
     * Registra presso Telegram i comandi del bot ({@code /start} e
     * {@code /stop}), mostrati dal pulsante "Menu" della chat. Un eventuale
     * errore viene segnalato su standard error senza interrompere l'avvio,
     * poiché il menu non è necessario al funzionamento del bot.
     */
    void setCommands() {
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
     * Invia un testo nella chat, senza pulsanti.
     *
     * @param chatId identificativo della chat
     * @param text   testo da inviare
     * @see #send(long, String, InlineKeyboardMarkup)
     */
    void send(long chatId, String text) {
        send(chatId, text, null);
    }

    /**
     * Invia un testo nella chat, suddividendolo in più messaggi se supera la
     * lunghezza massima consentita da Telegram ({@link #split(String)}). Le
     * parti vuote vengono scartate, poiché Telegram rifiuta i messaggi vuoti.
     * Gli eventuali pulsanti vengono aggiunti all'ultima parte, che è quella
     * contenente la domanda.
     *
     * @param chatId  identificativo della chat
     * @param text    testo da inviare
     * @param buttons pulsanti da aggiungere all'ultima parte, oppure {@code null}
     * @return identificativo del messaggio con i pulsanti, oppure {@code null}
     *         se non sono stati richiesti pulsanti o se l'invio è fallito
     */
    Integer send(long chatId, String text, InlineKeyboardMarkup buttons) {
        List<String> parts = split(text);
        parts.removeIf(String::isBlank);

        Integer buttonsMessageId = null;
        for (int i = 0; i < parts.size(); i++) {
            boolean isLast = (i == parts.size() - 1);
            boolean withButtons = isLast && buttons != null;

            SendMessage.SendMessageBuilder<?, ?> message = SendMessage.builder()
                    .chatId(chatId)
                    .text(parts.get(i));
            if (withButtons) {
                message.replyMarkup(buttons);
            }

            try {
                Message sent = telegram.execute(message.build());
                if (withButtons && sent != null) {
                    buttonsMessageId = sent.getMessageId();
                }
            } catch (TelegramApiException e) {
                System.err.println("[!] Cannot send the message to Telegram | " + e);
            }
        }
        return buttonsMessageId;
    }

    /**
     * Sostituisce i pulsanti di un messaggio già inviato.
     *
     * @param chatId    identificativo della chat
     * @param messageId identificativo del messaggio; se {@code null} non viene fatto nulla
     * @param buttons   nuovi pulsanti, oppure {@code null} per rimuoverli
     */
    void setButtons(long chatId, Integer messageId, InlineKeyboardMarkup buttons) {
        if (messageId == null) {
            return;
        }
        try {
            telegram.execute(EditMessageReplyMarkup.builder()
                    .chatId(chatId)
                    .messageId(messageId)
                    .replyMarkup(buttons)
                    .build());
        } catch (TelegramApiException e) {
            System.err.println("[!] Cannot edit the message buttons | " + e);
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
    void answer(String queryId, String text) {
        try {
            telegram.execute(AnswerCallbackQuery.builder()
                    .callbackQueryId(queryId)
                    .text(text)
                    .build());
        } catch (TelegramApiException e) {
            System.err.println("[!] Cannot answer the button press | " + e);
        }
    }

    /**
     * Suddivide un testo in parti di al più {@value #MAX_LEN} caratteri,
     * tagliando dopo l'ultimo a capo che rientra nel limite, così da non
     * spezzare le righe. Una singola riga più lunga del limite viene tagliata
     * al limite stesso.
     *
     * @param text testo da suddividere
     * @return parti del testo, nell'ordine originale (lista modificabile)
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
