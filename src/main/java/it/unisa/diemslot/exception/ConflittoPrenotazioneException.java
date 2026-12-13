package it.unisa.diemslot.exception;

/**
 * @author karoldemaio
 */
import it.unisa.diemslot.model.ConflittoPrenotazione;
import java.util.ArrayList;
import java.util.List;

/**
 * Eccezione sollevata quando l'inserimento di una prenotazione singola o ricorrente
 * genera una o più sovrapposizioni temporali su aula o docente.
 */
public class ConflittoPrenotazioneException extends DiemSlotException {

    private final List<ConflittoPrenotazione> conflitti;

    /**
    * Costruisce l'eccezione a partire dall'elenco dei conflitti rilevati.
    *
    * @param conflitti lista non vuota dei conflitti di prenotazione riscontrati
    */
    public ConflittoPrenotazioneException(List<ConflittoPrenotazione> conflitti) {
        super("Rilevati conflitti con prenotazioni esistenti");
        if (conflitti == null || conflitti.isEmpty()) {
            throw new DiemSlotException("La lista dei conflitti non può essere vuota");
        }
        this.conflitti = new ArrayList<>(conflitti);
    }

    /**
 * Restituisce l'elenco dei conflitti che hanno impedito l'inserimento.
 *
 * @return lista immodificabile dei conflitti rilevati
 */
    public List<ConflittoPrenotazione> getConflitti() {
        return new ArrayList<>(conflitti);
    }
}
