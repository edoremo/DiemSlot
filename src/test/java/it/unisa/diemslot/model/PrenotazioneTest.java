
package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author giof05
 * 
 * Test unitari per la classe Prenotazione.
 */
public class PrenotazioneTest {

    // Crea una prenotazione valida da utilizzare nei test.
    private Prenotazione creaPrenotazione() {
        return new Prenotazione(
                UUID.randomUUID(),
                null,
                "AULA01",
                "Aula Informatica",
                "docente@unisa.it",
                "Mario",
                "Rossi",
                TipoAttivita.LEZIONE,
                "Programmazione",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0),
                LocalTime.of(11, 0)
        );
    }

    /**
     * Verifica che il costruttore crei correttamente
     * una prenotazione con tutti i parametri validi.
     */
    @Test
    public void testCostruttoreValido() {
        // Crea una prenotazione valida.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica che la prenotazione sia stata creata.
        assertNotNull(prenotazione);

        // Verifica che l'ID sia presente.
        assertNotNull(prenotazione.getId());

        // Verifica che il codice dell'aula sia corretto.
        assertEquals("AULA01", prenotazione.getCodiceAula());

        // Verifica che il nome dell'aula sia corretto.
        assertEquals("Aula Informatica", prenotazione.getNomeAula());

        // Verifica i dati del docente.
        assertEquals("docente@unisa.it", prenotazione.getMailDocente());
        assertEquals("Mario", prenotazione.getNomeDocente());
        assertEquals("Rossi", prenotazione.getCognomeDocente());

        // Verifica il tipo e la denominazione dell'attività.
        assertEquals(TipoAttivita.LEZIONE, prenotazione.getTipoAttivita());
        assertEquals("Programmazione", prenotazione.getDenominazione());

        // Verifica la data e gli orari della prenotazione.
        assertEquals(LocalDate.of(2026, 12, 10), prenotazione.getData());
        assertEquals(LocalTime.of(9, 0), prenotazione.getOraInizio());
        assertEquals(LocalTime.of(11, 0), prenotazione.getOraFine());

        // Verifica che l'ID della serie possa essere null.
        assertNull(prenotazione.getIdSerie());
    }

    /**
     * Verifica che venga lanciata un'eccezione
     * quando l'ID della prenotazione è null.
     */
    @Test
    public void testIdNull() {
        // Verifica che venga lanciata DiemSlotException.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(null, null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );
    }

    /**
     * Verifica che il costruttore rifiuti
     * un codice aula nullo o vuoto.
     */
    @Test
    public void testCodiceAulaNonValido() {
        // Verifica il caso del codice aula null.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, null,
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );

        // Verifica il caso del codice aula vuoto.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, " ",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );
    }

    /**
     * Verifica che il costruttore rifiuti
     * un nome aula nullo o vuoto.
     */
    @Test
    public void testNomeAulaNonValido() {
        // Verifica il caso del nome aula null.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        null, "docente@unisa.it", "Mario",
                        "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );

        // Verifica il caso del nome aula vuoto.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        " ", "docente@unisa.it", "Mario",
                        "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );
    }

    /**
     * Verifica che il costruttore rifiuti
     * una mail del docente nulla o vuota.
     */
    @Test
    public void testMailDocenteNonValida() {
        // Verifica il caso della mail null.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", null, "Mario",
                        "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );

        // Verifica il caso della mail vuota.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", " ", "Mario",
                        "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );
    }

    /**
     * Verifica che il costruttore rifiuti
     * nome e cognome del docente nulli.
     */
    @Test
    public void testDatiDocenteNonValidi() {
        // Verifica il caso del nome docente null.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        null, "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );

        // Verifica il caso del cognome docente null.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", null, TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );
    }

    /**
     * Verifica che il costruttore rifiuti
     * un tipo di attività nullo.
     */
    @Test
    public void testTipoAttivitaNull() {
        // Verifica che venga lanciata DiemSlotException.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", null,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );
    }

    /**
     * Verifica che il costruttore rifiuti
     * una denominazione nulla o vuota.
     */
    @Test
    public void testDenominazioneNonValida() {
        // Verifica il caso della denominazione null.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        null, LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );

        // Verifica il caso della denominazione vuota.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        " ", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );
    }

    /**
     * Verifica che il costruttore rifiuti
     * una data nulla.
     */
    @Test
    public void testDataNull() {
        // Verifica che venga lanciata DiemSlotException.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", null,
                        LocalTime.of(9, 0), LocalTime.of(11, 0))
        );
    }

    /**
     * Verifica che il costruttore rifiuti
     * gli orari nulli.
     */
    @Test
    public void testOrariNulli() {
        // Verifica il caso dell'orario di inizio null.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        null, LocalTime.of(11, 0))
        );

        // Verifica il caso dell'orario di fine null.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), null)
        );
    }

    /**
     * Verifica che l'orario di inizio sia precedente
     * all'orario di fine.
     */
    @Test
    public void testOrariNonValidi() {
        // Verifica il caso in cui gli orari siano uguali.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(9, 0), LocalTime.of(9, 0))
        );

        // Verifica il caso in cui l'inizio sia successivo alla fine.
        assertThrows(DiemSlotException.class, () ->
                new Prenotazione(UUID.randomUUID(), null, "AULA01",
                        "Aula Informatica", "docente@unisa.it",
                        "Mario", "Rossi", TipoAttivita.LEZIONE,
                        "Programmazione", LocalDate.now(),
                        LocalTime.of(11, 0), LocalTime.of(9, 0))
        );
    }

    /**
     * Verifica che gli attributi di tipo String
     * vengano eliminati dagli spazi iniziali e finali.
     */
    @Test
    public void testRimozioneSpazi() {
        // Crea una prenotazione con spazi superflui.
        Prenotazione prenotazione = new Prenotazione(
                UUID.randomUUID(), null,
                " AULA01 ", " Aula Informatica ",
                " docente@unisa.it ", " Mario ",
                " Rossi ", TipoAttivita.LEZIONE,
                " Programmazione ", LocalDate.now(),
                LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Verifica che gli spazi siano stati rimossi.
        assertEquals("AULA01", prenotazione.getCodiceAula());
        assertEquals("Aula Informatica", prenotazione.getNomeAula());
        assertEquals("docente@unisa.it", prenotazione.getMailDocente());
        assertEquals("Mario", prenotazione.getNomeDocente());
        assertEquals("Rossi", prenotazione.getCognomeDocente());
        assertEquals("Programmazione", prenotazione.getDenominazione());
    }

    /**
     * Verifica che siSovrappone() riconosca
     * due prenotazioni con orari sovrapposti.
     */
    @Test
    public void testSiSovrappone() {
        // Crea una prenotazione dalle 09:00 alle 11:00.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica una sovrapposizione dalle 10:00 alle 12:00.
        assertTrue(prenotazione.siSovrappone(
                LocalDate.of(2026, 12, 10),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        ));

        // Verifica una sovrapposizione contenuta nell'intervallo.
        assertTrue(prenotazione.siSovrappone(
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 30),
                LocalTime.of(10, 30)
        ));
    }

    /**
     * Verifica che due prenotazioni consecutive
     * senza sovrapposizione vengano considerate distinte.
     */
    @Test
    public void testSiSovrapponeSenzaConflitto() {
        // Crea una prenotazione dalle 09:00 alle 11:00.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica che una prenotazione dalle 11:00 alle 12:00
        // non venga considerata sovrapposta.
        assertFalse(prenotazione.siSovrappone(
                LocalDate.of(2026, 12, 10),
                LocalTime.of(11, 0),
                LocalTime.of(12, 0)
        ));
    }

    /**
     * Verifica che siSovrappone() restituisca false
     * con una data o parametri nulli.
     */
    @Test
    public void testSiSovrapponeParametriNulli() {
        // Crea una prenotazione valida.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica il caso della data null.
        assertFalse(prenotazione.siSovrappone(
                null, LocalTime.of(9, 0), LocalTime.of(11, 0)));

        // Verifica il caso dell'orario di inizio null.
        assertFalse(prenotazione.siSovrappone(
                LocalDate.of(2026, 12, 10), null, LocalTime.of(11, 0)));

        // Verifica il caso dell'orario di fine null.
        assertFalse(prenotazione.siSovrappone(
                LocalDate.of(2026, 12, 10), LocalTime.of(9, 0), null));
    }

    /**
     * Verifica che siSovrappone() restituisca false
     * quando le date delle prenotazioni sono diverse.
     */
    @Test
    public void testSiSovrapponeDataDiversa() {
        // Crea una prenotazione valida.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica che non ci sia sovrapposizione in un altro giorno.
        assertFalse(prenotazione.siSovrappone(
                LocalDate.of(2026, 12, 11),
                LocalTime.of(10, 0),
                LocalTime.of(12, 0)
        ));
    }

    /**
     * Verifica il funzionamento di siSovrapponeA()
     * con una prenotazione sovrapposta.
     */
    @Test
    public void testSiSovrapponeA() {
        // Crea la prenotazione iniziale.
        Prenotazione prenotazione = creaPrenotazione();

        // Crea una seconda prenotazione con orari sovrapposti.
        Prenotazione altra = new Prenotazione(
                UUID.randomUUID(), null,
                "AULA02", "Aula Due",
                "altro@unisa.it", "Luigi", "Verdi",
                TipoAttivita.ESAME, "Esame",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(10, 0), LocalTime.of(12, 0)
        );

        // Verifica che le due prenotazioni si sovrappongano.
        assertTrue(prenotazione.siSovrapponeA(altra));
    }

    /**
     * Verifica che siSovrapponeA() restituisca false
     * quando riceve null.
     */
    @Test
    public void testSiSovrapponeANull() {
        // Crea una prenotazione valida.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica che una prenotazione null non si sovrapponga.
        assertFalse(prenotazione.siSovrapponeA(null));
    }

    /**
     * Verifica che isAttiva() restituisca true
     * quando l'orario corrente rientra nell'intervallo.
     */
    @Test
    public void testIsAttiva() {
        // Crea una prenotazione dalle 09:00 alle 11:00.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica che alle 10:00 la prenotazione sia attiva.
        assertTrue(prenotazione.isAttiva(
                LocalDate.of(2026, 12, 10),
                LocalTime.of(10, 0)
        ));
    }

    /**
     * Verifica che isAttiva() restituisca false
     * quando l'orario corrente è fuori dall'intervallo.
     */
    @Test
    public void testIsAttivaFuoriOrario() {
        // Crea una prenotazione valida.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica che prima dell'inizio non sia attiva.
        assertFalse(prenotazione.isAttiva(
                LocalDate.of(2026, 12, 10),
                LocalTime.of(8, 0)
        ));

        // Verifica che all'orario di fine non sia più attiva.
        assertFalse(prenotazione.isAttiva(
                LocalDate.of(2026, 12, 10),
                LocalTime.of(11, 0)
        ));
    }

    /**
     * Verifica che isAttiva() restituisca false
     * quando riceve parametri nulli o una data diversa.
     */
    @Test
    public void testIsAttivaParametriNonValidi() {
        // Crea una prenotazione valida.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica il caso della data null.
        assertFalse(prenotazione.isAttiva(null, LocalTime.of(10, 0)));

        // Verifica il caso dell'orario null.
        assertFalse(prenotazione.isAttiva(
                LocalDate.of(2026, 12, 10), null));

        // Verifica il caso di una data diversa.
        assertFalse(prenotazione.isAttiva(
                LocalDate.of(2026, 12, 11), LocalTime.of(10, 0)));
    }

    /**
     * Verifica che appartieneASerie() riconosca
     * una prenotazione appartenente alla serie indicata.
     */
    @Test
    public void testAppartieneASerie() {
        // Crea un identificativo per la serie.
        UUID idSerie = UUID.randomUUID();

        // Crea una prenotazione appartenente alla serie.
        Prenotazione prenotazione = new Prenotazione(
                UUID.randomUUID(), idSerie,
                "AULA01", "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Verifica che la prenotazione appartenga alla serie.
        assertTrue(prenotazione.appartieneASerie(idSerie));
    }

    /**
     * Verifica che appartieneASerie() restituisca false
     * quando l'identificativo è null o diverso.
     */
    @Test
    public void testAppartieneASerieNonValida() {
        // Crea una prenotazione appartenente a una serie.
        UUID idSerie = UUID.randomUUID();

        Prenotazione prenotazione = new Prenotazione(
                UUID.randomUUID(), idSerie,
                "AULA01", "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Verifica il caso dell'identificativo null.
        assertFalse(prenotazione.appartieneASerie(null));

        // Verifica il caso di un identificativo diverso.
        assertFalse(prenotazione.appartieneASerie(UUID.randomUUID()));
    }

    /**
     * Verifica che compareTo() ordini le prenotazioni
     * in base alla data.
     */
    @Test
    public void testCompareToData() {
        // Crea due prenotazioni in date differenti.
        Prenotazione prima = creaPrenotazione();

        Prenotazione seconda = new Prenotazione(
                UUID.randomUUID(), null,
                "AULA01", "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 11),
                LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Verifica che la prima prenotazione venga prima della seconda.
        assertTrue(prima.compareTo(seconda) < 0);

        // Verifica il confronto inverso.
        assertTrue(seconda.compareTo(prima) > 0);
    }

    /**
     * Verifica che compareTo() ordini le prenotazioni
     * in base all'orario di inizio quando la data coincide.
     */
    @Test
    public void testCompareToOraInizio() {
        // Crea due prenotazioni nella stessa data.
        Prenotazione prima = creaPrenotazione();

        Prenotazione seconda = new Prenotazione(
                UUID.randomUUID(), null,
                "AULA01", "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(10, 0), LocalTime.of(12, 0)
        );

        // Verifica l'ordinamento in base all'ora di inizio.
        assertTrue(prima.compareTo(seconda) < 0);
    }

    /**
     * Verifica che compareTo() consideri l'orario di fine
     * quando data e ora di inizio coincidono.
     */
    @Test
    public void testCompareToOraFine() {
        // Crea due prenotazioni con stessa data e inizio.
        Prenotazione prima = creaPrenotazione();

        Prenotazione seconda = new Prenotazione(
                UUID.randomUUID(), null,
                "AULA01", "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0), LocalTime.of(12, 0)
        );

        // Verifica l'ordinamento in base all'ora di fine.
        assertTrue(prima.compareTo(seconda) < 0);
    }

    /**
     * Verifica che compareTo() utilizzi il codice aula
     * quando data e orari coincidono.
     */
    @Test
    public void testCompareToCodiceAula() {
        // Crea due prenotazioni con data e orari uguali.
        Prenotazione prima = creaPrenotazione();

        Prenotazione seconda = new Prenotazione(
                UUID.randomUUID(), null,
                "AULA02", "Aula Due",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        // Verifica che AULA01 venga prima di AULA02.
        assertTrue(prima.compareTo(seconda) < 0);
    }

    /**
     * Verifica che compareTo() lanci una NullPointerException
     * quando riceve una prenotazione null.
     */
    @Test
    public void testCompareToNull() {
        // Crea una prenotazione valida.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica che il confronto con null generi un'eccezione.
        assertThrows(NullPointerException.class, () ->
                prenotazione.compareTo(null)
        );
    }

    /**
     * Verifica che equals() restituisca true
     * quando due prenotazioni hanno lo stesso ID.
     */
    @Test
    public void testEqualsStessoId() {
        // Crea un identificativo condiviso.
        UUID id = UUID.randomUUID();

        // Crea due prenotazioni con lo stesso ID.
        Prenotazione prima = new Prenotazione(
                id, null, "AULA01", "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        Prenotazione seconda = new Prenotazione(
                id, null, "AULA02", "Aula Due",
                "altro@unisa.it", "Luigi", "Verdi",
                TipoAttivita.ESAME, "Esame",
                LocalDate.of(2026, 12, 11),
                LocalTime.of(10, 0), LocalTime.of(12, 0)
        );

        // Verifica che le due prenotazioni siano considerate uguali.
        assertEquals(prima, seconda);
    }

    /**
     * Verifica che equals() restituisca false
     * quando gli ID delle prenotazioni sono differenti.
     */
    @Test
    public void testEqualsIdDiversi() {
        // Crea due prenotazioni con ID differenti.
        Prenotazione prima = creaPrenotazione();
        Prenotazione seconda = creaPrenotazione();

        // Verifica che le prenotazioni siano differenti.
        assertNotEquals(prima, seconda);
    }

    /**
     * Verifica che equals() restituisca true
     * quando viene confrontata una prenotazione con se stessa.
     */
    @Test
    public void testEqualsStessoOggetto() {
        // Crea una prenotazione.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica che l'oggetto sia uguale a se stesso.
        assertEquals(prenotazione, prenotazione);
    }

    /**
     * Verifica che equals() restituisca false
     * quando viene confrontata con null o con un altro tipo di oggetto.
     */
    @Test
    public void testEqualsNullEOggettoDiverso() {
        // Crea una prenotazione.
        Prenotazione prenotazione = creaPrenotazione();

        // Verifica il confronto con null.
        assertNotEquals(null, prenotazione);

        // Verifica il confronto con un oggetto di tipo differente.
        assertNotEquals("Prenotazione", prenotazione);
    }

    /**
     * Verifica che hashCode() restituisca lo stesso valore
     * per due prenotazioni con lo stesso ID.
     */
    @Test
    public void testHashCode() {
        // Crea un ID condiviso.
        UUID id = UUID.randomUUID();

        // Crea due prenotazioni con lo stesso ID.
        Prenotazione prima = new Prenotazione(
                id, null, "AULA01", "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        Prenotazione seconda = new Prenotazione(
                id, null, "AULA02", "Aula Due",
                "altro@unisa.it", "Luigi", "Verdi",
                TipoAttivita.ESAME, "Esame",
                LocalDate.of(2026, 12, 11),
                LocalTime.of(10, 0), LocalTime.of(12, 0)
        );

        // Verifica che gli hash code siano uguali.
        assertEquals(prima.hashCode(), seconda.hashCode());
    }
}
