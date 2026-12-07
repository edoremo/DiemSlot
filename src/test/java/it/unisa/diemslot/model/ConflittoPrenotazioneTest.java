
package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/**
 * @author giof05
 *
 * Test unitari per la classe ConflittoPrenotazione.
 */
public class ConflittoPrenotazioneTest {

    /**
     * Verifica che il costruttore inizializzi correttamente
     * tutti gli attributi della classe.
     */
    @Test
    public void testCostruttoreValido() {
        // Crea una data valida.
        LocalDate data = LocalDate.of(2026, 12, 10);

        // Crea un mock della prenotazione.
        Prenotazione prenotazione = mock(Prenotazione.class);

        // Crea un conflitto relativo sia all'aula che al docente.
        ConflittoPrenotazione conflitto =
                new ConflittoPrenotazione(data, prenotazione, true, true);

        // Verifica che la data sia stata impostata correttamente.
        assertEquals(data, conflitto.getDataOccorrenza());

        // Verifica che la prenotazione sia quella specificata.
        assertSame(prenotazione, conflitto.getPrenotazioneEsistente());

        // Verifica che il conflitto riguardi l'aula.
        assertTrue(conflitto.isConflittoAula());

        // Verifica che il conflitto riguardi il docente.
        assertTrue(conflitto.isConflittoDocente());
    }

    /**
     * Verifica che venga lanciata un'eccezione
     * quando la data dell'occorrenza è null.
     */
    @Test
    public void testDataNull() {
        // Crea un mock della prenotazione.
        Prenotazione prenotazione = mock(Prenotazione.class);

        // Verifica che venga lanciata DiemSlotException.
        DiemSlotException exception = assertThrows(
                DiemSlotException.class,
                () -> new ConflittoPrenotazione(
                        null, prenotazione, true, false)
        );

        // Verifica il messaggio dell'eccezione.
        assertEquals(
                "La data dell'occorrenza non può essere nulla.",
                exception.getMessage()
        );
    }

    /**
     * Verifica che venga lanciata un'eccezione
     * quando la prenotazione esistente è null.
     */
    @Test
    public void testPrenotazioneNull() {
        // Crea una data valida.
        LocalDate data = LocalDate.of(2026, 12, 10);

        // Verifica che venga lanciata DiemSlotException.
        DiemSlotException exception = assertThrows(
                DiemSlotException.class,
                () -> new ConflittoPrenotazione(
                        data, null, true, false)
        );

        // Verifica il messaggio dell'eccezione.
        assertEquals(
                "La prenotazione esistente non può essere nulla.",
                exception.getMessage()
        );
    }

    /**
     * Verifica che venga lanciata un'eccezione
     * quando non è presente nessun tipo di conflitto.
     */
    @Test
    public void testNessunConflitto() {
        // Crea una data valida.
        LocalDate data = LocalDate.of(2026, 12, 10);

        // Crea un mock della prenotazione.
        Prenotazione prenotazione = mock(Prenotazione.class);

        // Verifica che venga lanciata DiemSlotException.
        DiemSlotException exception = assertThrows(
                DiemSlotException.class,
                () -> new ConflittoPrenotazione(
                        data, prenotazione, false, false)
        );

        // Verifica il messaggio dell'eccezione.
        assertEquals(
                "Un conflitto deve riguardare almeno l'aula o il docente.",
                exception.getMessage()
        );
    }

    /**
     * Verifica che il metodo isConflittoAula()
     * restituisca il valore corretto.
     */
    @Test
    public void testIsConflittoAula() {
        // Crea un mock della prenotazione.
        Prenotazione prenotazione = mock(Prenotazione.class);

        // Crea un conflitto relativo all'aula.
        ConflittoPrenotazione conflitto =
                new ConflittoPrenotazione(
                        LocalDate.now(), prenotazione, true, false);

        // Verifica che il conflitto riguardi l'aula.
        assertTrue(conflitto.isConflittoAula());

        // Verifica che il conflitto non riguardi il docente.
        assertFalse(conflitto.isConflittoDocente());
    }

    /**
     * Verifica che il metodo isConflittoDocente()
     * restituisca il valore corretto.
     */
    @Test
    public void testIsConflittoDocente() {
        // Crea un mock della prenotazione.
        Prenotazione prenotazione = mock(Prenotazione.class);

        // Crea un conflitto relativo al docente.
        ConflittoPrenotazione conflitto =
                new ConflittoPrenotazione(
                        LocalDate.now(), prenotazione, false, true);

        // Verifica che il conflitto non riguardi l'aula.
        assertFalse(conflitto.isConflittoAula());

        // Verifica che il conflitto riguardi il docente.
        assertTrue(conflitto.isConflittoDocente());
    }

    /**
     * Verifica il funzionamento del metodo toString()
     * quando il conflitto riguarda sia aula che docente.
     */
    @Test
    public void testToStringEntrambiConflitti() {
        // Crea una prenotazione simulata.
        Prenotazione prenotazione = mock(Prenotazione.class);

        // Definisce i valori restituiti dai metodi della prenotazione.
        when(prenotazione.getCodiceAula()).thenReturn("AULA01");
        when(prenotazione.getOraInizio()).thenReturn("09:00");
        when(prenotazione.getOraFine()).thenReturn("11:00");
        when(prenotazione.getDenominazione()).thenReturn("Matematica");

        // Crea il conflitto.
        ConflittoPrenotazione conflitto =
                new ConflittoPrenotazione(
                        LocalDate.of(2026, 12, 10),
                        prenotazione, true, true);

        // Verifica la rappresentazione testuale.
        assertEquals(
                "2026-12-10 | Aula e Docente occupati (AULA01, 09:00-11:00, Matematica)",
                conflitto.toString()
        );
    }

    /**
     * Verifica il funzionamento del metodo toString()
     * quando il conflitto riguarda solamente l'aula.
     */
    @Test
    public void testToStringConflittoAula() {
        // Crea una prenotazione simulata.
        Prenotazione prenotazione = mock(Prenotazione.class);

        // Definisce i valori restituiti dai metodi della prenotazione.
        when(prenotazione.getCodiceAula()).thenReturn("AULA01");
        when(prenotazione.getOraInizio()).thenReturn("09:00");
        when(prenotazione.getOraFine()).thenReturn("11:00");
        when(prenotazione.getDenominazione()).thenReturn("Matematica");

        // Crea il conflitto relativo solamente all'aula.
        ConflittoPrenotazione conflitto =
                new ConflittoPrenotazione(
                        LocalDate.of(2026, 12, 10),
                        prenotazione, true, false);

        // Verifica la rappresentazione testuale.
        assertEquals(
                "2026-12-10 | Aula occupata (AULA01, 09:00-11:00, Matematica)",
                conflitto.toString()
        );
    }

    /**
     * Verifica il funzionamento del metodo toString()
     * quando il conflitto riguarda solamente il docente.
     */
    @Test
    public void testToStringConflittoDocente() {
        // Crea una prenotazione simulata.
        Prenotazione prenotazione = mock(Prenotazione.class);

        // Definisce i valori restituiti dai metodi della prenotazione.
        when(prenotazione.getCodiceAula()).thenReturn("AULA01");
        when(prenotazione.getOraInizio()).thenReturn("09:00");
        when(prenotazione.getOraFine()).thenReturn("11:00");
        when(prenotazione.getDenominazione()).thenReturn("Matematica");

        // Crea il conflitto relativo solamente al docente.
        ConflittoPrenotazione conflitto =
                new ConflittoPrenotazione(
                        LocalDate.of(2026, 12, 10),
                        prenotazione, false, true);

        // Verifica la rappresentazione testuale.
        assertEquals(
                "2026-12-10 | Docente impegnato (AULA01, 09:00-11:00, Matematica)",
                conflitto.toString()
        );
    }
}
