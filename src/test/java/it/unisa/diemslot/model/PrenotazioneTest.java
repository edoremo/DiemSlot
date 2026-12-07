package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per la classe Prenotazione (pkg Model).
 *
 * @author giof05
 */
public class PrenotazioneTest{

    private Prenotazione prenotazioneDefault;
    private final LocalDate dataDefault = LocalDate.of(2026, 12, 10);

    @BeforeEach
    // inizializza una prenotazione standard dalle 09:00 alle 11:00 prima di ogni test
    public void setUp(){
        prenotazioneDefault = creaPrenotazione(UUID.randomUUID(), null, "AULA01", dataDefault, 9, 11);
    }

    private Prenotazione creaPrenotazione(UUID id, UUID idSerie, String codiceAula, LocalDate data, int inizio, int fine){
        return new Prenotazione(
                id, idSerie, codiceAula, "Aula Informatica",
                "docente@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Programmazione",
                data, LocalTime.of(inizio, 0), LocalTime.of(fine, 0)
        );
    }

    @Test
    // verifica costruttore valido, getter e rimozione spazi superflui (trim)
    public void testCostruttoreValidoETrim(){
        Prenotazione p = new Prenotazione(
                UUID.randomUUID(), null, " AULA01 ", " Aula Informatica ",
                " docente@unisa.it ", " Mario ", " Rossi ",
                TipoAttivita.LEZIONE, " Programmazione ",
                dataDefault, LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        assertNotNull(p.getId());
        assertNull(p.getIdSerie());
        assertEquals("AULA01", p.getCodiceAula());
        assertEquals("Aula Informatica", p.getNomeAula());
        assertEquals("docente@unisa.it", p.getMailDocente());
        assertEquals("Mario", p.getNomeDocente());
        assertEquals("Rossi", p.getCognomeDocente());
        assertEquals(TipoAttivita.LEZIONE, p.getTipoAttivita());
        assertEquals("Programmazione", p.getDenominazione());
        assertEquals(dataDefault, p.getData());
        assertEquals(LocalTime.of(9, 0), p.getOraInizio());
        assertEquals(LocalTime.of(11, 0), p.getOraFine());
    }

    @Test
    // verifica che tutti i campi obbligatori nulli o vuoti sollevino DiemSlotException
    public void testParametriObbligatoriNonValidi(){
        UUID id = UUID.randomUUID();
        LocalTime inizio = LocalTime.of(9, 0);
        LocalTime fine = LocalTime.of(11, 0);

        // id, tipoAttivita o data null
        assertThrows(DiemSlotException.class, () -> new Prenotazione(null, null, "AULA01", "Aula", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", "Mario", "Rossi", null, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", null, inizio, fine));

        // stringhe obbligatorie nulle o di soli spazi
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, null, "Aula", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, " ", "Aula", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", null, "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", " ", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", null, "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", " ", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", null, "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", " ", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", "Mario", null, TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", "Mario", " ", TipoAttivita.LEZIONE, "Prog", dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, null, dataDefault, inizio, fine));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, " ", dataDefault, inizio, fine));
    }

    @Test
    // verifica orari nulli, uguali o invertiti (casi limite)
    public void testOrariNonValidi(){
        UUID id = UUID.randomUUID();
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, null, LocalTime.of(11, 0)));
        assertThrows(DiemSlotException.class, () -> new Prenotazione(id, null, "AULA01", "Aula", "d@unisa.it", "Mario", "Rossi", TipoAttivita.LEZIONE, "Prog", dataDefault, LocalTime.of(9, 0), null));
        assertThrows(DiemSlotException.class, () -> creaPrenotazione(id, null, "AULA01", dataDefault, 9, 9)); // inizio == fine
        assertThrows(DiemSlotException.class, () -> creaPrenotazione(id, null, "AULA01", dataDefault, 11, 9)); // inizio > fine
    }

    @Test
    // verifica sovrapposizione oraria parziale, interna, adiacente (nessun conflitto), data diversa e null
    public void testSiSovrapponeESiSovrapponeA(){
        // sovrapposizioni reali
        assertTrue(prenotazioneDefault.siSovrappone(dataDefault, LocalTime.of(10, 0), LocalTime.of(12, 0)));
        assertTrue(prenotazioneDefault.siSovrappone(dataDefault, LocalTime.of(9, 30), LocalTime.of(10, 30)));

        // prenotazioni consecutive (11:00 - 12:00) o data diversa -> nessun conflitto
        assertFalse(prenotazioneDefault.siSovrappone(dataDefault, LocalTime.of(11, 0), LocalTime.of(12, 0)));
        assertFalse(prenotazioneDefault.siSovrappone(dataDefault.plusDays(1), LocalTime.of(10, 0), LocalTime.of(12, 0)));

        // parametri nulli
        assertFalse(prenotazioneDefault.siSovrappone(null, LocalTime.of(9, 0), LocalTime.of(11, 0)));
        assertFalse(prenotazioneDefault.siSovrappone(dataDefault, null, LocalTime.of(11, 0)));
        assertFalse(prenotazioneDefault.siSovrappone(dataDefault, LocalTime.of(9, 0), null));

        // confronto diretto tra oggetti Prenotazione
        Prenotazione sovrapposta = creaPrenotazione(UUID.randomUUID(), null, "AULA02", dataDefault, 10, 12);
        assertTrue(prenotazioneDefault.siSovrapponeA(sovrapposta));
        assertFalse(prenotazioneDefault.siSovrapponeA(null));
    }

    @Test
    // verifica stato attivo nell'intervallo [oraInizio, oraFine) e casi limite ai bordi
    public void testIsAttiva(){
        assertTrue(prenotazioneDefault.isAttiva(dataDefault, LocalTime.of(9, 0))); // bordo inizio incluso
        assertTrue(prenotazioneDefault.isAttiva(dataDefault, LocalTime.of(10, 0))); // interno
        assertFalse(prenotazioneDefault.isAttiva(dataDefault, LocalTime.of(11, 0))); // bordo fine escluso
        assertFalse(prenotazioneDefault.isAttiva(dataDefault, LocalTime.of(8, 59))); // prima dell'inizio
        assertFalse(prenotazioneDefault.isAttiva(dataDefault.plusDays(1), LocalTime.of(10, 0))); // data diversa
        assertFalse(prenotazioneDefault.isAttiva(null, LocalTime.of(10, 0)));
        assertFalse(prenotazioneDefault.isAttiva(dataDefault, null));
    }

    @Test
    // verifica appartenenza a una serie ricorrente e gestione null/ID diverso
    public void testAppartieneASerie(){
        UUID idSerie = UUID.randomUUID();
        Prenotazione ricorrente = creaPrenotazione(UUID.randomUUID(), idSerie, "AULA01", dataDefault, 9, 11);

        assertTrue(ricorrente.appartieneASerie(idSerie));
        assertFalse(ricorrente.appartieneASerie(UUID.randomUUID()));
        assertFalse(ricorrente.appartieneASerie(null));
        assertFalse(prenotazioneDefault.appartieneASerie(idSerie)); // prenotazione singola (idSerie == null)
    }

    @Test
    // verifica ordinamento naturale: data -> oraInizio -> oraFine -> codiceAula (case-insensitive)
    public void testCompareTo(){
        Prenotazione dopoData = creaPrenotazione(UUID.randomUUID(), null, "AULA01", dataDefault.plusDays(1), 9, 11);
        Prenotazione dopoInizio = creaPrenotazione(UUID.randomUUID(), null, "AULA01", dataDefault, 10, 12);
        Prenotazione dopoFine = creaPrenotazione(UUID.randomUUID(), null, "AULA01", dataDefault, 9, 12);
        Prenotazione dopoAula = creaPrenotazione(UUID.randomUUID(), null, "aula02", dataDefault, 9, 11);

        assertTrue(prenotazioneDefault.compareTo(dopoData) < 0);
        assertTrue(dopoData.compareTo(prenotazioneDefault) > 0);
        assertTrue(prenotazioneDefault.compareTo(dopoInizio) < 0);
        assertTrue(prenotazioneDefault.compareTo(dopoFine) < 0);
        assertTrue(prenotazioneDefault.compareTo(dopoAula) < 0);
        assertThrows(NullPointerException.class, () -> prenotazioneDefault.compareTo(null));
    }

    @Test
    // verifica uguaglianza e hashCode basati esclusivamente sull'UUID
    public void testEqualsEHashCode(){
        UUID idCondiviso = UUID.randomUUID();
        Prenotazione p1 = creaPrenotazione(idCondiviso, null, "AULA01", dataDefault, 9, 11);
        Prenotazione p2 = creaPrenotazione(idCondiviso, null, "AULA02", dataDefault.plusDays(1), 10, 12);
        Prenotazione diversa = creaPrenotazione(UUID.randomUUID(), null, "AULA01", dataDefault, 9, 11);

        assertEquals(p1, p1);
        assertEquals(p1, p2);
        assertEquals(p1.hashCode(), p2.hashCode());
        assertNotEquals(p1, diversa);
        assertNotEquals(p1, null);
        assertNotEquals(p1, "Prenotazione");
    }
}
