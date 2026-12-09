package it.unisa.diemslot.service;

import it.unisa.diemslot.exception.ConflittoPrenotazioneException;
import it.unisa.diemslot.exception.DiemSlotException;
import it.unisa.diemslot.model.Aula;
import it.unisa.diemslot.model.Docente;
import it.unisa.diemslot.model.Prenotazione;
import it.unisa.diemslot.model.TipoAttivita;
import it.unisa.diemslot.persistence.FileArchivioRepository;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Test di integrazione per la classe GestoreArchivio (pkg Service).
 *
 * @author giof05, karoldemaio, antoferre917, edoremo
 */
public class GestoreArchivioTest{
    @TempDir
    Path cartellaTemp;

    private Path fileArchivio;
    private FileArchivioRepository repository;
    private Clock clockFisso;
    private GestoreArchivio gestore;

    @BeforeEach
    // inizializza repository su cartella temporanea e orologio fisso al 10/06/2026 ore 12:00
    public void setUp(){
        fileArchivio = cartellaTemp.resolve("archivio.txt");
        repository = new FileArchivioRepository(fileArchivio);
        clockFisso = Clock.fixed(Instant.parse("2026-06-10T10:00:00Z"), ZoneId.of("Europe/Rome"));
        gestore = new GestoreArchivio(repository, clockFisso);
    }

    /**
     * **********************
     * @author giof05 (test ciclo di vita, inizializzazione e Undo)
     * **********************
     */

    @Test
    // verifica validazione costruttore, inizializza() su file valido/corrotto e annullaUltimaOperazione()
    public void testInizializzaEUndo() throws IOException{
        assertThrows(DiemSlotException.class, () -> new GestoreArchivio(null, clockFisso));
        assertThrows(DiemSlotException.class, () -> new GestoreArchivio(repository, null));

        // inizializzazione su file non ancora esistente -> false (nessuna corruzione)
        assertFalse(gestore.inizializza());
        assertFalse(gestore.isUndoDisponibile());
        assertThrows(DiemSlotException.class, () -> gestore.annullaUltimaOperazione());

        // inserimento aula + undo
        gestore.inserisciAula("B", "Aula B", "Edificio E", 1, 95);
        assertTrue(gestore.isUndoDisponibile());
        gestore.annullaUltimaOperazione();
        assertFalse(gestore.isUndoDisponibile());
        assertTrue(gestore.cercaAule(null, null, null).isEmpty());

        // inizializzazione su file corrotto -> true (archivio re-inizializzato vuoto)
        Files.write(fileArchivio, "INTESTAZIONE_ERRATA".getBytes(StandardCharsets.UTF_8));
        assertTrue(gestore.inizializza());
        assertTrue(gestore.cercaAule(null, null, null).isEmpty());
    }

/**
     * **********************
     * @author karoldemaio (test gestione, ricerca e disponibilità aule)
     * **********************
     */

    @Test
    // verifica inserimento, modifica, filtri, disponibilità e blocco rimozione aule con prenotazioni attive
    public void testGestioneERicercaAule(){
        gestore.inserisciAula("B", "Aula B", "Edificio E", 1, 95);
        gestore.inserisciAula("L2", "Lab Informatica", "Stecca 7", 0, 40);

        gestore.modificaAula("B", "Aula Magna B", "Edificio E", 1, 150);
        assertEquals("Aula Magna B", gestore.cercaAule("B", null, 100).get(0).getNome());
        assertEquals("B - Aula Magna B", gestore.getAuleFiltro().get("B"));

        // prenotazione futura su B: B non deve risultare disponibile in quella fascia e non può essere rimossa
        gestore.inserisciDocente("ggialli@unisa.it", "Giulio", "Gialli");
        LocalDate domani = LocalDate.of(2026, 6, 11);
        gestore.inserisciPrenotazione("B", "ggialli@unisa.it", TipoAttivita.LEZIONE, "Fisica",
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0));

        List<Aula> disponibili = gestore.cercaAuleDisponibili(domani, LocalTime.of(10, 0), LocalTime.of(12, 0), 30);
        assertEquals(1, disponibili.size());
        assertEquals("L2", disponibili.get(0).getCodice());

        assertTrue(gestore.haPrenotazioniAttiveAula("B"));
        assertThrows(DiemSlotException.class, () -> gestore.rimuoviAula("B"));

        // L2 è libera e può essere rimossa
        gestore.rimuoviAula("L2");
        assertEquals(1, gestore.cercaAule(null, null, null).size());
    }
    /**
     * ******************************************************************
     * @author antoferre917 (test gestione e ricerca docenti)
     * ******************************************************************
     */

    @Test
    // verifica inserimento, modifica, ricerca e blocco rimozione docenti con prenotazioni attive
    public void testGestioneERicercaDocenti(){
        gestore.inserisciDocente("ggialli@unisa.it", "Giulio", "Gialli");
        gestore.inserisciDocente("eneri@unisa.it", "Elena", "Neri");

        gestore.modificaDocente("ggialli@unisa.it", "Giulio Cesare", "Gialli");
        List<Docente> trovati = gestore.cercaDocenti("cesare");
        assertEquals(1, trovati.size());
        assertEquals("Giulio Cesare", trovati.get(0).getNome());
        assertEquals("ggialli@unisa.it - Giulio Cesare Gialli", gestore.getDocentiFiltro().get("ggialli@unisa.it"));

        // prenotazione attiva su Giulio Gialli -> rimozione bloccata
        gestore.inserisciAula("B", "Aula B", "Edificio E", 1, 95);
        gestore.inserisciPrenotazione("B", "ggialli@unisa.it", TipoAttivita.SEMINARIO, "Seminario AI",LocalDate.of(2026, 6, 12), LocalTime.of(15, 0), LocalTime.of(17, 0));

        assertTrue(gestore.haPrenotazioniAttiveDocente("ggialli@unisa.it"));
        assertThrows(DiemSlotException.class, () -> gestore.rimuoviDocente("ggialli@unisa.it"));

        // Elena Neri non ha prenotazioni -> rimozione consentita
        gestore.rimuoviDocente("eneri@unisa.it");
        assertEquals(1, gestore.cercaDocenti(null).size());
    }
    
    /**
     * ******************************************************************
     * @author edoremo (test prenotazioni singole, ricorrenti e cancellazioni)
     * ******************************************************************
     */

    @Test
    // verifica prenotazioni singole, conflitti, serie ricorrenti e cancellazione singola o da data
    public void testPrenotazioniSingoleRicorrentiECancellazione(){
        gestore.inserisciAula("B", "Aula B", "Edificio E", 1, 95);
        gestore.inserisciDocente("ggialli@unisa.it", "Giulio", "Gialli");

        LocalDate inizioSerie = LocalDate.of(2026, 6, 15);
        LocalDate fineSerie = LocalDate.of(2026, 6, 29); // 3 occorrenze settimanali: 15, 22, 29 giugno

        gestore.inserisciPrenotazioneRicorrente("B", "ggialli@unisa.it", TipoAttivita.LEZIONE,
                "Algoritmi", inizioSerie, fineSerie, LocalTime.of(9, 0), LocalTime.of(11, 0));

        List<Prenotazione> serie = gestore.elencaPrenotazioni("B", "ggialli@unisa.it", null);
        assertEquals(3, serie.size());

        // tentativo di inserimento in conflitto con la prima lezione della serie
        assertThrows(ConflittoPrenotazioneException.class, () ->
                gestore.inserisciPrenotazione("B", "ggialli@unisa.it", TipoAttivita.ESAME,
                        "Appello", inizioSerie, LocalTime.of(10, 0), LocalTime.of(12, 0))
        );

        // cancellaSerieDa sulla seconda occorrenza (22 giugno): restano solo quella del 15 giugno
        gestore.cancellaSerieDa(serie.get(1).getId());
        List<Prenotazione> rimaste = gestore.elencaPrenotazioni("B", null, null);
        assertEquals(1, rimaste.size());
        assertEquals(inizioSerie, rimaste.get(0).getData());

        // cancellazione della singola prenotazione rimasta
        gestore.cancellaPrenotazione(rimaste.get(0).getId());
        assertTrue(gestore.elencaPrenotazioni(null, null, null).isEmpty());
        assertThrows(DiemSlotException.class, () -> gestore.cancellaPrenotazione(rimaste.get(0).getId()));
    }
}

