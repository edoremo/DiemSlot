package it.unisa.diemslot.exception;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test unitari per la classe PersistenzaException.
 *
 * @author karoldemaio
 */
public class PersistenzaExceptionTest {

    /**
     * Verifica che il costruttore inizializzi correttamente
     * il messaggio, la causa e lo stato dell'archivio quando corrotto.
     */
    @Test
    public void testCostruttoreArchivioCorrotto() {
        String messaggio = "Archivio danneggiato";
        Throwable causa = new RuntimeException("Errore di lettura");

        PersistenzaException exception =
                new PersistenzaException(messaggio, true, causa);

        assertEquals(messaggio, exception.getMessage());
        assertSame(causa, exception.getCause());
        assertTrue(exception.isArchivioCorrotto());
    }

    /**
     * Verifica che l'eccezione gestisca correttamente
     * il caso in cui l'archivio non sia corrotto.
     */
    @Test
    public void testCostruttoreArchivioNonCorrotto() {
        String messaggio = "Errore durante il salvataggio";
        Throwable causa = new RuntimeException("Errore di scrittura");

        PersistenzaException exception =
                new PersistenzaException(messaggio, false, causa);

        assertEquals(messaggio, exception.getMessage());
        assertSame(causa, exception.getCause());
        assertFalse(exception.isArchivioCorrotto());
    }

    /**
     * Verifica il caso limite con messaggio e causa nulli.
     */
    @Test
    public void testCostruttoreConMessaggioECausaNull() {
        PersistenzaException exception = new PersistenzaException(null, true, null);

        assertNull(exception.getMessage());
        assertNull(exception.getCause());
        assertTrue(exception.isArchivioCorrotto());
    }

    /**
     * Verifica che PersistenzaException erediti da DiemSlotException.
     */
    @Test
    public void testEreditarieta() {
        PersistenzaException exception =
                new PersistenzaException("Errore di persistenza", false, null);

        assertTrue(exception instanceof DiemSlotException);
    }
}