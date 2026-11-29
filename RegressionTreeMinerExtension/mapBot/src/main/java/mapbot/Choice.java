package mapbot;

/**
 * Record che modella una scelta proposta dal client, mostrata nella chat
 * come pulsante Telegram.
 *
 * @param value valore da inviare al client quando la scelta viene effettuata
 *              (callback data del pulsante)
 * @param label etichetta mostrata sul pulsante
 */
record Choice(String value, String label) {
}
