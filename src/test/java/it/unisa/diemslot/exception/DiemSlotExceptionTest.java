
package it.unisa.diemslot.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author edoremo
 * Unit test per la classe DiemSlotException.
 *
 * @author
 */
public class DiemSlotExceptionTest {

    /**
     * Verifica il corretto funzionamento del costruttore
     * che riceve solamente il messaggio.
     */
    @Test
    public void testCostruttoreConMessaggio() {
        // Definisce il messaggio dell'eccezione.
        String messaggio = "Errore durante l'operazione";

        // Crea una nuova eccezione con il messaggio specificato.
        DiemSlotException exception = new DiemSlotException(messaggio);

        // Verifica che il messaggio sia stato impostato correttamente.
        assertEquals(messaggio, exception.getMessage());

        // Verifica che non sia presente una causa associata.
        assertNull(exception.getCause());
    }

    /**
     * Verifica il corretto funzionamento del costruttore
     * che riceve un messaggio e una causa.
     */
    @Test
    public void testCostruttoreConMessaggioECausa() {
        // Definisce il messaggio dell'eccezione.
        String messaggio = "Errore durante il salvataggio";

        // Crea un'eccezione che rappresenta la causa originale.
        Throwable causa = new IllegalArgumentException("Parametro non valido");

        // Crea una nuova eccezione con messaggio e causa.
        DiemSlotException exception = new DiemSlotException(messaggio, causa);

        // Verifica che il messaggio sia corretto.
        assertEquals(messaggio, exception.getMessage());

        // Verifica che la causa associata sia quella specificata.
        assertSame(causa, exception.getCause());
    }

    /**
     * Verifica che DiemSlotException erediti da RuntimeException.
     */
    @Test
    public void testEreditarieta() {
        // Crea una nuova istanza dell'eccezione.
        DiemSlotException exception = new DiemSlotException("Errore generico");

        // Verifica che l'eccezione sia un'istanza di RuntimeException.
        assertTrue(exception instanceof RuntimeException);
    }
}
