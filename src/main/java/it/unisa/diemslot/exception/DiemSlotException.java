package it.unisa.diemslot.exception;
/**
 *
 * @author edoremo
 */


public class DiemSlotException extends RuntimeException{
    /**
    * Costruisce un'eccezione applicativa con il messaggio di errore specificato.
    *
    * @param message descrizione dell'errore
    */
    public DiemSlotException(String message){
        super(message);
    }
    
    /**
    * Costruisce un'eccezione applicativa con messaggio e causa originale.
    *
    * @param message descrizione dell'errore
    * @param cause   eccezione originale che ha causato il problema
    */
    public DiemSlotException(String message, Throwable cause){
        super(message, cause);
    }
}
