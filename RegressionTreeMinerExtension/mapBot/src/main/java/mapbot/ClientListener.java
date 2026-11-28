package mapbot;

/**
 * Interfaccia che modella un ascoltatore degli eventi di un client avviato
 * da {@link ClientProcess}. Definisce i metodi invocati quando il client
 * produce un blocco di output e quando il suo processo termina. Entrambi i
 * metodi vengono invocati dal thread di lettura dell'output del client.
 */
interface ClientListener {

    /**
     * Invocato con ciascun blocco di output del client, quando il client ha
     * smesso di scrivere ed è presumibilmente in attesa di input.
     *
     * @param output blocco di output del client
     */
    void onOutput(String output);

    /**
     * Invocato una sola volta, quando il processo del client termina, sia per
     * conclusione spontanea sia per chiusura richiesta dal bot.
     */
    void onExit();
}
