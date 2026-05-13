public abstract class Attribute {

    // Nome simbolico dell'attributo
    private String name;

    // Identificativo numerico dell'attributo
    private int index;

    //Costruttore di classe. Inizializza i valori dei membri name, index
    protected Attribute(String name, int index) {
        this.name = name;
        this.index = index;
    }

    // Restituisce il valore nel membro name
    public String getName() {
        return name;
    }

    // Restituisce il valore nel membro index
    public int getIndex() {
        return index;
    }

}
