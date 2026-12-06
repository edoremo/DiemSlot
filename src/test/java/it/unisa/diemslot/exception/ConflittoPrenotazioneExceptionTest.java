
package it.unisa.diemslot.exception;

import it.unisa.diemslot.model.ConflittoPrenotazione;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Test unitari per la classe ConflittoPrenotazioneException.
 *
 * @author
 */
public class ConflittoPrenotazioneExceptionTest {

    /**
     * Verifica che il costruttore inizializzi correttamente
     * l'eccezione quando riceve una lista valida.
     */
    @Test
    public void testCostruttoreListaValida() {
        // Crea una lista contenente un conflitto.
        List<ConflittoPrenotazione> conflitti = new ArrayList<>();
        conflitti.add(new ConflittoPrenotazione());

        // Crea l'eccezione passando la lista.
        ConflittoPrenotazioneException exception =
                new ConflittoPrenotazioneException(conflitti);

        // Verifica che il messaggio dell'eccezione sia corretto.
        assertEquals(
                "Rilevati conflitti con prenotazioni esistenti",
                exception.getMessage()
        );

        // Verifica che la lista contenga un elemento.
        assertEquals(1, exception.getConflitti().size());
    }

    /**
     * Verifica che il costruttore lanci un'eccezione
     * quando riceve una lista null.
     */
    @Test
    public void testCostruttoreListaNull() {
        // Verifica che venga lanciata DiemSlotException.
        DiemSlotException exception = assertThrows(
                DiemSlotException.class,
                () -> new ConflittoPrenotazioneException(null)
        );

        // Verifica il messaggio dell'eccezione.
        assertEquals(
                "La lista dei conflitti non può essere vuota",
                exception.getMessage()
        );
    }

    /**
     * Verifica che il costruttore lanci un'eccezione
     * quando riceve una lista vuota.
     */
    @Test
    public void testCostruttoreListaVuota() {
        // Crea una lista vuota.
        List<ConflittoPrenotazione> conflitti = new ArrayList<>();

        // Verifica che venga lanciata DiemSlotException.
        DiemSlotException exception = assertThrows(
                DiemSlotException.class,
                () -> new ConflittoPrenotazioneException(conflitti)
        );

        // Verifica il messaggio dell'eccezione.
        assertEquals(
                "La lista dei conflitti non può essere vuota",
                exception.getMessage()
        );
    }

    /**
     * Verifica che il getter restituisca una copia
     * della lista interna dei conflitti.
     */
    @Test
    public void testGetConflittiCopiaDifensiva() {
        // Crea una lista con un conflitto.
        List<ConflittoPrenotazione> conflitti = new ArrayList<>();
        conflitti.add(new ConflittoPrenotazione());

        // Crea l'eccezione.
        ConflittoPrenotazioneException exception =
                new ConflittoPrenotazioneException(conflitti);

        // Recupera la lista attraverso il getter.
        List<ConflittoPrenotazione> risultato =
                exception.getConflitti();

        // Modifica la lista restituita.
        risultato.clear();

        // Verifica che la lista interna sia rimasta invariata.
        assertEquals(1, exception.getConflitti().size());
    }

    /**
     * Verifica che le modifiche alla lista originale
     * non modifichino la lista interna dell'eccezione.
     */
    @Test
    public void testCostruttoreCopiaDifensiva() {
        // Crea una lista contenente un conflitto.
        List<ConflittoPrenotazione> conflitti = new ArrayList<>();
        conflitti.add(new ConflittoPrenotazione());

        // Crea l'eccezione.
        ConflittoPrenotazioneException exception =
                new ConflittoPrenotazioneException(conflitti);

        // Svuota la lista originale.
        conflitti.clear();

        // Verifica che l'eccezione conservi il conflitto.
        assertEquals(1, exception.getConflitti().size());
    }
}
