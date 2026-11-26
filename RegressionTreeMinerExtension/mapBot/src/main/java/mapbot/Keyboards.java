package mapbot;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.telegram.telegrambots.meta.api.objects.replykeyboard.InlineKeyboardMarkup;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardButton;
import org.telegram.telegrambots.meta.api.objects.replykeyboard.buttons.InlineKeyboardRow;

/**
 * Recognizes the choices offered by the client in its output and builds the
 * corresponding Telegram inline buttons. Each choice maps the value to send to
 * the client (callback data) to the label shown on the button.
 * <ul>
 * <li>Main menu, lines like {@code Learn Regression Tree from data [1]}.</li>
 * <li>Prediction query, lines like {@code 0:motor=A} or {@code 1:pgain>3.5}.</li>
 * <li>Repeat question, a line ending with {@code (y/n)}.</li>
 * </ul>
 */
final class Keyboards {

    /** Callback data of the button that marks an already made choice. */
    static final String DONE = "-";

    /** Menu line: label followed by the value in square brackets. */
    private static final Pattern MENU = Pattern.compile("^(.+?)\\s*\\[(\\d+)\\]$");
    /** Query line of a split node: value, colon, condition. */
    private static final Pattern QUERY = Pattern.compile("^(\\d+):(.+)$");
    private static final String REPEAT = "(y/n)";

    private Keyboards() {
    }

    /**
     * Finds the choices offered in a block of client output.
     *
     * @param output block of client output.
     * @return value to label, in display order; empty if the output offers no choice.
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
     * Builds the buttons for the given choices, one per row.
     *
     * @param choices value to label.
     * @return the inline keyboard.
     */
    static InlineKeyboardMarkup markup(Map<String, String> choices) {
        InlineKeyboardMarkup.InlineKeyboardMarkupBuilder<?, ?> builder = InlineKeyboardMarkup.builder();
        choices.forEach((value, label) -> builder.keyboardRow(new InlineKeyboardRow(button(label, value))));
        return builder.build();
    }

    /**
     * Builds the single inactive button that replaces the keyboard after a
     * choice, so that the chat keeps track of what was selected.
     *
     * @param label label of the chosen button.
     * @return the inline keyboard.
     */
    static InlineKeyboardMarkup chosen(String label) {
        return InlineKeyboardMarkup.builder()
                .keyboardRow(new InlineKeyboardRow(button("✓ " + label, DONE)))
                .build();
    }

    private static InlineKeyboardButton button(String label, String value) {
        return InlineKeyboardButton.builder().text(label).callbackData(value).build();
    }
}
