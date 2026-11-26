package mapbot;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

/**
 * Classe di utilità che riconosce le scelte proposte dal client nel suo
 * output e costruisce i corrispondenti pulsanti Telegram (inline keyboard).
 * Ogni scelta associa il valore da inviare al client (callback data del
 * pulsante) all'etichetta mostrata sul pulsante. Le scelte riconosciute sono:
 * <ul>
 * <li>il menu iniziale, con righe come
 * {@code Learn Regression Tree from data [1]};</li>
 * <li>la domanda di un nodo di split in fase di predizione, con righe come
 * {@code 0:motor=A} o {@code 1:pgain>3.5}, nel formato prodotto dal server;</li>
 * <li>la richiesta di ripetere la predizione, con una riga che termina con
 * {@code (y/n)}.</li>
 * </ul>
 */
final class Keyboards {

    /**
     * Callback data del pulsante che, dopo un clic, indica la scelta
     * effettuata e non corrisponde ad alcuna risposta per il client.
     */
    static final String DONE = "-";

    /** Riga di menu: etichetta seguita dal valore tra parentesi quadre. */
    private static final Pattern MENU = Pattern.compile("^(.+?)\\s*\\[(\\d+)\\]$");

    /** Riga della domanda di un nodo di split: valore, due punti, condizione del ramo. */
    private static final Pattern QUERY = Pattern.compile("^(\\d+):(.+)$");

    /** Terminazione della riga con cui il client chiede se ripetere la predizione. */
    private static final String REPEAT = "(y/n)";

    /**
     * Costruttore privato: la classe espone solo metodi statici e non deve
     * essere istanziata.
     */
    private Keyboards() {
    }

    /**
     * Individua le scelte proposte in un blocco di output del client,
     * esaminandolo riga per riga. Se il blocco contiene la domanda di un nodo
     * di split vengono restituiti i rami; altrimenti, se contiene il menu, le
     * voci del menu; altrimenti, se contiene la richiesta di ripetere, le
     * risposte "Sì" ({@code y}) e "No" ({@code n}).
     *
     * @param output blocco di output del client
     * @return mappa che associa a ogni valore da inviare al client la
     *         relativa etichetta, nell'ordine di visualizzazione; vuota se
     *         l'output non propone alcuna scelta
     */
    static Map<String, String> choices(String output) {
        String[] lines = output.strip().split("\\R");

        Map<String, String> query = new LinkedHashMap<>();
        Map<String, String> menu = new LinkedHashMap<>();
        boolean repeat = false;

        for (String raw : lines) {
            String line = raw.strip();
            Matcher m;
            if ((m = QUERY.matcher(line)).matches()) {
                query.put(m.group(1), m.group(2));
            } else if ((m = MENU.matcher(line)).matches()) {
                menu.put(m.group(2), m.group(1));
            } else if (line.endsWith(REPEAT)) {
                repeat = true;
            }
        }

        if (!query.isEmpty()) {
            return query;
        }
        if (!menu.isEmpty()) {
            return menu;
        }
        Map<String, String> yesNo = new LinkedHashMap<>();
        if (repeat) {
            yesNo.put("y", "Sì");
            yesNo.put("n", "No");
        }
        return yesNo;
    }

    /**
     * Costruisce i pulsanti per le scelte indicate, uno per riga: ciascun
     * pulsante mostra l'etichetta e, se premuto, restituisce il valore come
     * callback data.
     *
     * @param choices mappa che associa a ogni valore la relativa etichetta
     * @return tastiera inline con un pulsante per ogni scelta
     */
    static InlineKeyboardMarkup markup(Map<String, String> choices) {
        InlineKeyboardMarkup.InlineKeyboardMarkupBuilder<?, ?> builder = InlineKeyboardMarkup.builder();
        choices.forEach((value, label) -> builder.keyboardRow(new InlineKeyboardRow(button(label, value))));
        return builder.build();
    }

    /**
     * Costruisce il pulsante unico, con callback data {@value #DONE}, che
     * sostituisce i pulsanti di un messaggio dopo un clic, così che nella
     * chat resti traccia della scelta effettuata.
     *
     * @param label etichetta del pulsante premuto
     * @return tastiera inline con il solo pulsante {@code "✓ " + label}
     */
    static InlineKeyboardMarkup chosen(String label) {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(button("✓ " + label, DONE)))
                .build();
    }

    /**
     * Costruisce un singolo pulsante inline.
     *
     * @param label etichetta mostrata sul pulsante
     * @param value callback data restituita da Telegram quando il pulsante viene premuto
     * @return il pulsante
     */
    private static InlineKeyboardButton button(String label, String value) {
        return InlineKeyboardButton.builder().text(label).callbackData(value).build();
    }
}
