/**
 * Package che contiene il bot Telegram dell'applicazione, che permette di
 * usare il client da Telegram senza modificarlo. Definisce le entità:
 * <ul>
 * <li>{@link mapbot.BotMain}: punto di avvio del bot, che legge la
 * configurazione e avvia la ricezione dei messaggi.</li>
 * <li>{@link mapbot.MapBot}: bot che riceve gli aggiornamenti da Telegram e
 * li smista alla sessione della chat.</li>
 * <li>{@link mapbot.ChatSession}: sessione di una chat, che raccoglie lo
 * stato della chat e inoltra i messaggi tra l'utente e il client.</li>
 * <li>{@link mapbot.ChoiceKeyboard}: pulsanti delle scelte di una chat e
 * messaggio i cui pulsanti possono ancora essere premuti.</li>
 * <li>{@link mapbot.ClientProcess}: collegamento con un'istanza del client
 * da console, avviata come processo separato.</li>
 * <li>{@link mapbot.ClientListener}: ascoltatore degli eventi del client
 * (output e terminazione), implementato da {@link mapbot.ChatSession}.</li>
 * <li>{@link mapbot.Keyboards}: riconoscimento delle scelte proposte dal
 * client e costruzione dei pulsanti Telegram.</li>
 * <li>{@link mapbot.Choice}: scelta proposta dal client, con il valore da
 * inviargli e l'etichetta del pulsante.</li>
 * <li>{@link mapbot.TelegramSender}: invio delle richieste a Telegram
 * (messaggi, pulsanti, conferme dei clic, menu dei comandi).</li>
 * </ul>
 * Ogni sessione avvia il client del package {@code mapClient}, che si
 * collega al server; il bot non comunica direttamente con il server.
 */
package mapbot;
