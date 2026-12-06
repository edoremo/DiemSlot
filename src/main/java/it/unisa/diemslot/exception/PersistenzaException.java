package it.unisa.diemslot.exception;

public class PersistenzaException extends DiemSlotException{
    private final boolean archivioCorrotto;

    public PersistenzaException(String message, boolean archivioCorrotto, Throwable cause){
        super(message, cause);
        this.archivioCorrotto = archivioCorrotto;
    }

    public boolean isArchivioCorrotto(){
        return archivioCorrotto;
    }
}
