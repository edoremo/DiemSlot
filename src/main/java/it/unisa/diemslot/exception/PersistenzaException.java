package it.unisa.diemslot.exception;

/**
 * @author karoldemaio
 */

public class PersistenzaException extends DiemSlotException{
    private final boolean archivioCorrotto;

    /**
    * Costruisce un'eccezione di persistenza specificando se l'archivio risulta corrotto.
     *
    * @param message          descrizione dell'errore di I/O o formato
    * @param archivioCorrotto {@code true} se il file di archivio è danneggiato o illeggibile
    * @param cause            eccezione originale
    */
    public PersistenzaException(String message, boolean archivioCorrotto, Throwable cause){
        super(message, cause);
        this.archivioCorrotto = archivioCorrotto;
    }
    
    /**
    * Indica se l'errore è dovuto alla corruzione del file di archivio.
    *
    * @return {@code true} se l'archivio è corrotto, {@code false} altrimenti
    */
    public boolean isArchivioCorrotto(){
        return archivioCorrotto;
    }
}
