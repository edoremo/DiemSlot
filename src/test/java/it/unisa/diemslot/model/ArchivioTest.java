package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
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
 *
 * @author edoremo & Antoferre917
 */

/**
 * Unit test per la classe Archivio (pkg Model).
 */
public class ArchivioTest{

    private Archivio archivio;
    private Aula aulaDefault;
    private Docente docenteDefault;
    private Prenotazione prenotazioneDefault;

    @BeforeEach
    // inizializza archivio vuoto ed entità di default prima di ogni singolo test
    public void setUp(){
        archivio = new Archivio();
        aulaDefault = new Aula("AS1", "Aula Magna", "Stecca 7", 0, 150);
        docenteDefault = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        prenotazioneDefault = creaPrenotazione(UUID.randomUUID(), aulaDefault, docenteDefault, LocalDate.of(2026, 6, 10), 9, 11);
    }

    private Prenotazione creaPrenotazione(UUID id, Aula aula, Docente docente, LocalDate data, int oraInizio, int oraFine){
        return new Prenotazione(
                id,
                null,
                aula.getCodice(),
                aula.getNome(),
                docente.getMail(),
                docente.getNome(),
                docente.getCognome(),
                TipoAttivita.LEZIONE,
                "Lezione",
                data,
                LocalTime.of(oraInizio, 0),
                LocalTime.of(oraFine, 0)
        );
    }

    @Test
    // verifica che un archivio appena creato sia vuoto e le liste restituite non siano modificabili
    public void testArchivioVuotoEListeImmutabili(){
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());

        assertThrows(UnsupportedOperationException.class, () -> {archivio.getAule().add(aulaDefault);});
        assertThrows(UnsupportedOperationException.class, () -> {archivio.getDocenti().add(docenteDefault);});
        assertThrows(UnsupportedOperationException.class, () -> {archivio.getPrenotazioni().add(prenotazioneDefault);});
    }

    @Test
    // verifica aggiunta, ricerca case-insensitive con spazi e gestione duplicati/null per le aule
    public void testGestioneAule(){
        archivio.aggiungiAula(aulaDefault);
        assertEquals(aulaDefault, archivio.trovaAula("AS1"));
        assertEquals(aulaDefault, archivio.trovaAula("  as1  ")); // ricerca case-insensitive e con spazi
        assertNull(archivio.trovaAula("INESISTENTE"));
        assertNull(archivio.trovaAula(null));
        assertNull(archivio.trovaAula("   "));

        // aggiunta null o duplicata (anche in minuscolo) deve sollevare eccezione
        Aula duplicata = new Aula("as1", "Altro Nome", "Altro Edificio", 1, 80);
        assertThrows(DiemSlotException.class, () -> {archivio.aggiungiAula(null);});
        assertThrows(DiemSlotException.class, () -> {archivio.aggiungiAula(duplicata);});

        // sostituzione valida e casi limite (aula inesistente / null)
        Aula aggiornata = new Aula("as1", "Aula Nuova", "Stecca 7", 0, 200);
        archivio.sostituisciAula(aggiornata);
        assertEquals("Aula Nuova", archivio.trovaAula("AS1").getNome());
        assertThrows(DiemSlotException.class, () -> {archivio.sostituisciAula(null);});
        assertThrows(DiemSlotException.class, () -> {
            archivio.sostituisciAula(new Aula("LAB1", "Lab", "Edificio F", 1, 40));
        });

        // rimozione valida e casi limite (già rimossa / null / vuota)
        archivio.rimuoviAula("  as1 ");
        assertNull(archivio.trovaAula("AS1"));
        assertThrows(DiemSlotException.class, () -> {archivio.rimuoviAula("AS1");});
        assertThrows(DiemSlotException.class, () -> {archivio.rimuoviAula(null);});
        assertThrows(DiemSlotException.class, () -> {archivio.rimuoviAula("   ");});
    }

    @Test
    // verifica aggiunta, ricerca case-insensitive con spazi e gestione duplicati/null per i docenti
    public void testGestioneDocenti(){
        archivio.aggiungiDocente(docenteDefault);
        assertEquals(docenteDefault, archivio.trovaDocente("mrossi@unisa.it"));
        assertEquals(docenteDefault, archivio.trovaDocente("  MROSSI@UNISA.IT  ")); // case-insensitive e spazi
        assertNull(archivio.trovaDocente("altro@unisa.it"));
        assertNull(archivio.trovaDocente(null));
        assertNull(archivio.trovaDocente("   "));

        // aggiunta null o duplicata (anche in maiuscolo) deve sollevare eccezione
        Docente duplicato = new Docente("MROSSI@UNISA.IT", "Marco", "Rossi");
        assertThrows(DiemSlotException.class, () -> {archivio.aggiungiDocente(null);});
        assertThrows(DiemSlotException.class, () -> {archivio.aggiungiDocente(duplicato);});

        // sostituzione valida e casi limite
        Docente aggiornato = new Docente("MROSSI@UNISA.IT", "Mario Alberto", "Rossi");
        archivio.sostituisciDocente(aggiornato);
        assertEquals("Mario Alberto", archivio.trovaDocente("mrossi@unisa.it").getNome());
        assertThrows(DiemSlotException.class, () -> {archivio.sostituisciDocente(null);});
        assertThrows(DiemSlotException.class, () -> {
            archivio.sostituisciDocente(new Docente("lverdi@unisa.it", "Luigi", "Verdi"));
        });

        // rimozione valida e casi limite
        archivio.rimuoviDocente("  MROSSI@UNISA.IT ");
        assertNull(archivio.trovaDocente("mrossi@unisa.it"));
        assertThrows(DiemSlotException.class, () -> {archivio.rimuoviDocente("mrossi@unisa.it");});
        assertThrows(DiemSlotException.class, () -> {archivio.rimuoviDocente(null);});
        assertThrows(DiemSlotException.class, () -> {archivio.rimuoviDocente("");});
    }

    @Test
    // verifica ordinamento cronologico, ricerca per UUID e rimozione selettiva delle prenotazioni
    public void testGestionePrenotazioni(){
        Prenotazione pTardi = creaPrenotazione(UUID.randomUUID(), aulaDefault, docenteDefault, LocalDate.of(2026, 6, 15), 14, 16);

        // inserite in ordine inverso: getPrenotazioni() deve restituirle ordinate
        archivio.aggiungiPrenotazioni(List.of(pTardi, prenotazioneDefault));
        assertEquals(2, archivio.getPrenotazioni().size());
        assertEquals(prenotazioneDefault.getId(), archivio.getPrenotazioni().get(0).getId());
        assertEquals(pTardi.getId(), archivio.getPrenotazioni().get(1).getId());

        // ricerca per UUID
        assertEquals(prenotazioneDefault, archivio.trovaPrenotazione(prenotazioneDefault.getId()));
        assertNull(archivio.trovaPrenotazione(UUID.randomUUID()));
        assertNull(archivio.trovaPrenotazione(null));

        // rimozione di una prenotazione + un UUID inesistente (non deve dare errore)
        archivio.rimuoviPrenotazioni(List.of(prenotazioneDefault.getId(), UUID.randomUUID()));
        assertEquals(1, archivio.getPrenotazioni().size());
        assertEquals(pTardi.getId(), archivio.getPrenotazioni().get(0).getId());

        assertThrows(DiemSlotException.class, () -> {archivio.rimuoviPrenotazioni(null);});
    }

    @Test
    // verifica l'atomicità: se un elemento della collezione è null o duplicato, nulla viene inserito
    public void testAggiungiPrenotazioniAtomicita(){
        Prenotazione pDuplicata = creaPrenotazione(prenotazioneDefault.getId(), aulaDefault, docenteDefault, LocalDate.of(2026, 6, 12), 10, 12);

        // collezione con elemento null -> nessuna prenotazione salvata
        assertThrows(DiemSlotException.class, () -> {
            archivio.aggiungiPrenotazioni(Arrays.asList(prenotazioneDefault, null));
        });
        assertTrue(archivio.getPrenotazioni().isEmpty());

        // collezione con UUID duplicato -> nessuna prenotazione salvata
        assertThrows(DiemSlotException.class, () -> {
            archivio.aggiungiPrenotazioni(List.of(prenotazioneDefault, pDuplicata));
        });
        assertTrue(archivio.getPrenotazioni().isEmpty());

        assertThrows(DiemSlotException.class, () -> {archivio.aggiungiPrenotazioni(null);});
        archivio.aggiungiPrenotazioni(Collections.emptyList()); // lista vuota non dà errore
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    // verifica che copia() crei uno snapshot indipendente dalle modifiche successive sull'originale
    public void testCopiaIsolamentoDelloStato(){
        archivio.aggiungiAula(aulaDefault);
        archivio.aggiungiDocente(docenteDefault);
        archivio.aggiungiPrenotazioni(List.of(prenotazioneDefault));

        Archivio snapshot = archivio.copia();

        // modifico l'originale dopo aver fatto la copia
        archivio.rimuoviAula("AS1");
        archivio.rimuoviDocente("mrossi@unisa.it");
        archivio.rimuoviPrenotazioni(List.of(prenotazioneDefault.getId()));

        // lo snapshot deve conservare intatti i dati precedenti
        assertNotNull(snapshot.trovaAula("AS1"));
        assertNotNull(snapshot.trovaDocente("mrossi@unisa.it"));
        assertNotNull(snapshot.trovaPrenotazione(prenotazioneDefault.getId()));
    }
}