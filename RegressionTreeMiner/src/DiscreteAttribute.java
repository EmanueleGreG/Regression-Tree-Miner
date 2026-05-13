public class DiscreteAttribute extends Attribute {

    // Array di oggetti String, uno per ciascun valore discreto che l'attributo può
    // assumere
    private String values[];

    // Costruttore della super-classe e avvalora l'array values[] con i valori
    // discreti in input.
    public DiscreteAttribute(String name, int index, String values[]) {
        super(name, index);
        this.values = values;

    }

    // Restituisce la cardinalità dell'array values[]
    public int getNumberOfDistinctValues() {
        return values.length;
    }

    // Restituisce il valore dell'elemento i dell'array values[]
    public String getValue(int index) {
        return values[index];
    }

}
