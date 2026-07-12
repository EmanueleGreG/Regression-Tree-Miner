package database;

/**
 * Eccezione controllata (checked) sollevata quando un'interrogazione alla
 * base di dati restituisce un result set vuoto, ovvero quando la tabella
 * interrogata non contiene alcuna tupla. Viene sollevata dalla classe
 * {@link TableData} e gestita dal codice chiamante.
 */
public class EmptySetException extends Exception{

    public EmptySetException(){
        super();
    }
    

    public EmptySetException(String message){
        super(message);
    }
}
