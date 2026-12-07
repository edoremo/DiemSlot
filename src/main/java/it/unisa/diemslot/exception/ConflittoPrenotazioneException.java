package it.unisa.diemslot.exception;

/**
 * @author karoldemaio
 */
import it.unisa.diemslot.model.ConflittoPrenotazione;
import java.util.ArrayList;
import java.util.List;

public class ConflittoPrenotazioneException extends DiemSlotException {

    private final List<ConflittoPrenotazione> conflitti;

    public ConflittoPrenotazioneException(List<ConflittoPrenotazione> conflitti) {
        super("Rilevati conflitti con prenotazioni esistenti");
        if (conflitti == null || conflitti.isEmpty()) {
            throw new DiemSlotException("La lista dei conflitti non può essere vuota");
        }
        this.conflitti = new ArrayList<>(conflitti);
    }

    public List<ConflittoPrenotazione> getConflitti() {
        return new ArrayList<>(conflitti);
    }
}
