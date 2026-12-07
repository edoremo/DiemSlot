package it.unisa.diemslot.service;

import it.unisa.diemslot.exception.DiemSlotException;
import it.unisa.diemslot.model.ConflittoPrenotazione;
import it.unisa.diemslot.model.Prenotazione;
import it.unisa.diemslot.model.TipoAttivita;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per la classe VerificatoreConflitti (pkg Service).
 *
 * @author karoldemaio
 */
public class VerificatoreConflittiTest {

    private VerificatoreConflitti verificatore;
    private LocalDate dataDefault;
    private Prenotazione esistente;

    @BeforeEach
    // inizializza il verificatore e una prenotazione di riferimento (AULA01, mrossi@unisa.it, 09:00-11:00)
    public void setUp() {
        verificatore = new VerificatoreConflitti();
        dataDefault = LocalDate.of(2026, 12, 10);
        esistente = creaPrenotazione("AULA01", "mrossi@unisa.it", dataDefault, 9, 11);
    }

    private Prenotazione creaPrenotazione(String codiceAula, String mailDocente, LocalDate data, int inizio, int fine) {
        return new Prenotazione(
                UUID.randomUUID(), null,
                codiceAula, "Aula Test",
                mailDocente, "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Analisi",
                data, LocalTime.of(inizio, 0), LocalTime.of(fine, 0)
        );
    }

    @Test
    // verifica gestione collezioni/elementi null e collezioni vuote
    public void testParametriNonValidiECollezioniVuote() {
        assertThrows(DiemSlotException.class, () -> verificatore.trovaConflitti(null, List.of(esistente)));
        assertThrows(DiemSlotException.class, () -> verificatore.trovaConflitti(List.of(esistente), null));
        assertThrows(DiemSlotException.class, () -> verificatore.trovaConflitti(List.of(esistente), Arrays.asList(esistente, null)));

        // collezioni vuote o elementi null in esistenti non generano errori né conflitti
        assertTrue(verificatore.trovaConflitti(Collections.emptyList(), List.of(esistente)).isEmpty());
        assertTrue(verificatore.trovaConflitti(List.of(esistente), Collections.emptyList()).isEmpty());
        assertTrue(verificatore.trovaConflitti(Arrays.asList((Prenotazione) null), List.of(esistente)).isEmpty());
    }

    @Test
    // verifica casi senza conflitto: fascia adiacente, giorno diverso, oppure stessa fascia con aula e docente diversi
    public void testNessunConflitto() {
        Prenotazione adiacente = creaPrenotazione("AULA01", "mrossi@unisa.it", dataDefault, 11, 13);
        Prenotazione giornoDiverso = creaPrenotazione("AULA01", "mrossi@unisa.it", dataDefault.plusDays(1), 9, 11);
        Prenotazione aulaEDocenteDiversi = creaPrenotazione("AULA02", "lverdi@unisa.it", dataDefault, 10, 12);

        List<ConflittoPrenotazione> conflitti = verificatore.trovaConflitti(
                List.of(esistente),
                List.of(adiacente, giornoDiverso, aulaEDocenteDiversi)
        );

        assertTrue(conflitti.isEmpty());
    }

    @Test
    // verifica conflitto solo aula, solo docente e combinato (con confronto case-insensitive)
    public void testConflittiSingoliECombinatiCaseInsensitive() {
        // 1. Solo conflitto aula (codice in minuscolo, docente diverso)
        Prenotazione soloAula = creaPrenotazione("aula01", "lverdi@unisa.it", dataDefault, 10, 12);
        List<ConflittoPrenotazione> resAula = verificatore.trovaConflitti(List.of(esistente), List.of(soloAula));
        assertEquals(1, resAula.size());
        assertTrue(resAula.get(0).isConflittoAula());
        assertFalse(resAula.get(0).isConflittoDocente());
        assertSame(esistente, resAula.get(0).getPrenotazioneEsistente());

        // 2. Solo conflitto docente (aula diversa, email in maiuscolo)
        Prenotazione soloDocente = creaPrenotazione("AULA02", "MROSSI@UNISA.IT", dataDefault, 10, 12);
        List<ConflittoPrenotazione> resDocente = verificatore.trovaConflitti(List.of(esistente), List.of(soloDocente));
        assertEquals(1, resDocente.size());
        assertFalse(resDocente.get(0).isConflittoAula());
        assertTrue(resDocente.get(0).isConflittoDocente());

        // 3. Conflitto sia su aula sia su docente
        Prenotazione entrambi = creaPrenotazione("aula01", "MROSSI@UNISA.IT", dataDefault, 9, 10);
        List<ConflittoPrenotazione> resEntrambi = verificatore.trovaConflitti(List.of(esistente), List.of(entrambi));
        assertEquals(1, resEntrambi.size());
        assertTrue(resEntrambi.get(0).isConflittoAula());
        assertTrue(resEntrambi.get(0).isConflittoDocente());
    }

    @Test
    // verifica rilevamento di più conflitti su una lista di prenotazioni candidate (es. serie ricorrente)
    public void testConflittiMultipliSuSerieCandidate() {
        LocalDate settimana2 = dataDefault.plusWeeks(1);
        LocalDate settimana3 = dataDefault.plusWeeks(2);

        Prenotazione esistenteSettimana3 = creaPrenotazione("AULA02", "mrossi@unisa.it", settimana3, 9, 11);

        List<Prenotazione> candidate = List.of(
                creaPrenotazione("AULA01", "lverdi@unisa.it", dataDefault, 10, 12), // conflitto aula
                creaPrenotazione("AULA01", "lverdi@unisa.it", settimana2, 10, 12),  // libera
                creaPrenotazione("AULA01", "mrossi@unisa.it", settimana3, 10, 12)   // conflitto docente
        );

        List<ConflittoPrenotazione> conflitti = verificatore.trovaConflitti(
                List.of(esistente, esistenteSettimana3),
                candidate
        );

        assertEquals(2, conflitti.size());
        assertEquals(dataDefault, conflitti.get(0).getDataOccorrenza());
        assertEquals(settimana3, conflitti.get(1).getDataOccorrenza());
    }
}
