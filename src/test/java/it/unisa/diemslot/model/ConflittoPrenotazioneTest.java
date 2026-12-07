package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per la classe ConflittoPrenotazione (pkg Model).
 *
 * @author giof05
 */
public class ConflittoPrenotazioneTest{

    private LocalDate dataDefault;
    private Prenotazione prenotazioneDefault;

    @BeforeEach
    // inizializza data e prenotazione reale di riferimento prima di ogni test
    public void setUp(){
        dataDefault = LocalDate.of(2026, 12, 10);
        prenotazioneDefault = new Prenotazione(
                UUID.randomUUID(), null,
                "AULA01", "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Matematica",
                dataDefault, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );
    }

    @Test
    // verifica costruttore valido, getter e combinazioni dei flag aula/docente
    public void testCostruttoreValidoEFlag(){
        ConflittoPrenotazione entrambi = new ConflittoPrenotazione(dataDefault, prenotazioneDefault, true, true);
        assertEquals(dataDefault, entrambi.getDataOccorrenza());
        assertSame(prenotazioneDefault, entrambi.getPrenotazioneEsistente());
        assertTrue(entrambi.isConflittoAula());
        assertTrue(entrambi.isConflittoDocente());

        ConflittoPrenotazione soloAula = new ConflittoPrenotazione(dataDefault, prenotazioneDefault, true, false);
        assertTrue(soloAula.isConflittoAula());
        assertFalse(soloAula.isConflittoDocente());

        ConflittoPrenotazione soloDocente = new ConflittoPrenotazione(dataDefault, prenotazioneDefault, false, true);
        assertFalse(soloDocente.isConflittoAula());
        assertTrue(soloDocente.isConflittoDocente());
    }

    @Test
    // verifica che data null, prenotazione null o entrambi i flag false sollevino DiemSlotException
    public void testParametriNonValidi(){
        assertThrows(DiemSlotException.class, () -> new ConflittoPrenotazione(null, prenotazioneDefault, true, false));
        assertThrows(DiemSlotException.class, () -> new ConflittoPrenotazione(dataDefault, null, true, false));
        assertThrows(DiemSlotException.class, () -> new ConflittoPrenotazione(dataDefault, prenotazioneDefault, false, false));
    }

    @Test
    // verifica formattazione di toString() nei tre casi: entrambi occupati, solo aula, solo docente
    public void testToString(){
        ConflittoPrenotazione entrambi = new ConflittoPrenotazione(dataDefault, prenotazioneDefault, true, true);
        assertEquals(
                "2026-12-10 | Aula e Docente occupati (AULA01, 09:00-11:00, Matematica)",
                entrambi.toString()
        );

        ConflittoPrenotazione soloAula = new ConflittoPrenotazione(dataDefault, prenotazioneDefault, true, false);
        assertEquals(
                "2026-12-10 | Aula occupata (AULA01, 09:00-11:00, Matematica)",
                soloAula.toString()
        );

        ConflittoPrenotazione soloDocente = new ConflittoPrenotazione(dataDefault, prenotazioneDefault, false, true);
        assertEquals(
                "2026-12-10 | Docente impegnato (AULA01, 09:00-11:00, Matematica)",
                soloDocente.toString()
        );
    }
}