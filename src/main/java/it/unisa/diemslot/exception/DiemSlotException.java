package it.unisa.diemslot.exception;

public class DiemSlotException extends RuntimeException{
    public DiemSlotException(String message){
        super(message);
    }
    
    public DiemSlotException(String message, Throwable cause){
        super(message, cause);
    }
}
