
package it.unisa.diemslot.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la classe PersistenzaException.
 */
public class PersistenzaExceptionTest {

    /**
     * Verifica che il costruttore inizializzi correttamente
     * il messaggio, la causa e lo stato dell'archivio.
     */
    @Test
    public void testCostruttoreArchivioCorrotto() {
        // Definisce il messaggio dell'eccezione.
        String messaggio = "Archivio danneggiato";

        // Crea la causa originale dell'errore.
        Throwable causa = new RuntimeException("Errore di lettura");

        // Crea l'eccezione indicando che l'archivio è corrotto.
        PersistenzaException exception =
                new PersistenzaException(messaggio, true, causa);

        // Verifica che il messaggio sia corretto.
        assertEquals(messaggio, exception.getMessage());

        // Verifica che la causa sia quella specificata.
        assertSame(causa, exception.getCause());

        // Verifica che l'archivio risulti corrotto.
        assertTrue(exception.isArchivioCorrotto());
    }

    /**
     * Verifica che l'eccezione gestisca correttamente
     * il caso in cui l'archivio non sia corrotto.
     */
    @Test
    public void testCostruttoreArchivioNonCorrotto() {
        // Definisce il messaggio dell'eccezione.
        String messaggio = "Errore durante il salvataggio";

        // Crea la causa originale dell'errore.
        Throwable causa = new RuntimeException("Errore di scrittura");

        // Crea l'eccezione indicando che l'archivio non è corrotto.
        PersistenzaException exception =
                new PersistenzaException(messaggio, false, causa);

        // Verifica che il messaggio sia corretto.
        assertEquals(messaggio, exception.getMessage());

        // Verifica che la causa sia quella specificata.
        assertSame(causa, exception.getCause());

        // Verifica che l'archivio non risulti corrotto.
        assertFalse(exception.isArchivioCorrotto());
    }

    /**
     * Verifica che PersistenzaException erediti da DiemSlotException.
     */
    @Test
    public void testEreditarieta() {
        // Crea una nuova istanza dell'eccezione.
        PersistenzaException exception =
                new PersistenzaException("Errore di persistenza", false, null);

        // Verifica che sia un'istanza di DiemSlotException.
        assertTrue(exception instanceof DiemSlotException);
    }

    /**
     * Verifica che il getter restituisca il valore
     * booleano impostato durante la creazione dell'eccezione.
     */
    @Test
    public void testIsArchivioCorrotto() {
        // Crea un'eccezione con archivio corrotto.
        PersistenzaException exception =
                new PersistenzaException("Archivio corrotto", true, null);

        // Verifica il valore restituito dal getter.
        assertEquals(true, exception.isArchivioCorrotto());
    }
}
