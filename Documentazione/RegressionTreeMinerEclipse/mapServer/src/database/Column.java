package database;

/**
 * Classe che modella una singola colonna dello schema di una tabella della
 * base di dati. Una colonna è caratterizzata dal proprio nome
 * simbolico e da un tipo logico normalizzato ({@code "string"} oppure
 * {@code "number"}) che astrae il tipo SQL effettivo. Gli oggetti di questa
 * classe vengono istanziati dalla classe {@link TableSchema} durante la
 * lettura dei metadati della tabella e sono utilizzati da {@link TableData}
 * per formulare le interrogazioni e per interpretare correttamente i valori
 * letti dal result set.
 */
public class Column {

    /** Nome simbolico della colonna nella tabella. */
    private String name;

    /**
     * Tipo logico della colonna, normalizzato dai tipi SQL nei soli valori
     * {@code "string"} o {@code "number"}.
     */
    private String type;

    /**
     * Costruttore di classe con visibilità di package. Inizializza i valori
     * dei membri {@code name} e {@code type}. La visibilità ristretta fa sì
     * che gli oggetti {@code Column} possano essere creati esclusivamente
     * dalle classi appartenenti al package {@code database} (in particolare
     * da {@link TableSchema}).
     *
     * @param name nome simbolico della colonna
     * @param type tipo logico normalizzato della colonna ({@code "string"} o
     *             {@code "number"})
     */
    protected Column(String name, String type) {
        this.name = name;
        this.type = type;
    }

    /**
     * Restituisce il nome simbolico della colonna.
     *
     * @return valore del membro {@code name}
     */
    public String getColumnName() {
        return name;
    }

    /**
     * Verifica se la colonna è di tipo numerico, ovvero se il suo tipo
     * logico corrisponde alla stringa {@code "number"}.
     *
     * @return {@code true} se la colonna è numerica, {@code false} altrimenti
     */
    public boolean isNumber() {
        return type.equals("number");
    }

    /**
     * Concatena in un oggetto {@code String} il nome e il tipo logico della
     * colonna e restituisce la stringa finale.
     *
     * @return rappresentazione testuale della colonna nel formato
     *         {@code nome:tipo}
     */
    public String toString() {
        return name + ":" + type;
    }

}