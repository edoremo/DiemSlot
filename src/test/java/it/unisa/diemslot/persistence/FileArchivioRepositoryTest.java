package it.unisa.diemslot.persistence;

import it.unisa.diemslot.exception.DiemSlotException;
import it.unisa.diemslot.exception.PersistenzaException;
import it.unisa.diemslot.model.Archivio;
import it.unisa.diemslot.model.Aula;
import it.unisa.diemslot.model.Docente;
import it.unisa.diemslot.model.Prenotazione;
import it.unisa.diemslot.model.TipoAttivita;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per la classe FileArchivioRepository.
 *
 * @author edoremo & antoferre917
 */
public class FileArchivioRepositoryTest {

    @TempDir
    Path cartellaTemporanea;

    private Path fileArchivio;
    private FileArchivioRepository repository;

    @BeforeEach
    public void setUp() {
        fileArchivio = cartellaTemporanea.resolve("archivio.txt");
        repository = new FileArchivioRepository(fileArchivio);
    }

    @Test
    // verifica percorso nullo e caricamento di un archivio vuoto se il file non esiste
    public void testCostruttoreECaricaFileInesistente() {
        assertThrows(DiemSlotException.class, () -> new FileArchivioRepository(null));

        Archivio archivio = repository.carica();
        assertTrue(archivio.getAule().isEmpty());
        assertTrue(archivio.getDocenti().isEmpty());
        assertTrue(archivio.getPrenotazioni().isEmpty());
    }

    @Test
    // verifica salvataggio e caricamento di aule, docenti, prenotazioni e caratteri speciali (|, \)
    public void testSalvaECaricaCompleto() {
        Archivio originale = new Archivio();
        Aula aula = new Aula("AS1", "Aula | Magna \\ 1", "Stecca 7", 0, 150);
        Docente docente = new Docente("mrossi@unisa.it", "Mario", "Rossi");

        UUID idPren = UUID.randomUUID();
        UUID idSerie = UUID.randomUUID();
        Prenotazione pren = new Prenotazione(
                idPren, idSerie, "AS1", "Aula | Magna \\ 1",
                "mrossi@unisa.it", "Mario", "Rossi",
                TipoAttivita.LEZIONE, "Analisi | Mod \\ A",
                LocalDate.of(2026, 6, 10), LocalTime.of(9, 0), LocalTime.of(11, 0)
        );

        originale.aggiungiAula(aula);
        originale.aggiungiDocente(docente);
        originale.aggiungiPrenotazioni(List.of(pren));

        repository.salva(originale);
        assertTrue(Files.exists(fileArchivio));

        Archivio caricato = repository.carica();
        assertEquals("Aula | Magna \\ 1", caricato.trovaAula("AS1").getNome());
        assertEquals("Mario", caricato.trovaDocente("mrossi@unisa.it").getNome());

        Prenotazione prenCaricata = caricato.trovaPrenotazione(idPren);
        assertNotNull(prenCaricata);
        assertEquals(idSerie, prenCaricata.getIdSerie());
        assertEquals("Analisi | Mod \\ A", prenCaricata.getDenominazione());
    }

    @Test
    // verifica che salva() rifiuti un archivio null
    public void testSalvaArchivioNull() {
        assertThrows(DiemSlotException.class, () -> repository.salva(null));
    }

    @Test
    // verifica che un file corrotto o troncato sollevi PersistenzaException e venga rinominato
    public void testCaricaFileCorrotto() throws IOException {
        Files.write(fileArchivio, "CONTENUTO_NON_VALIDO".getBytes(StandardCharsets.UTF_8));

        PersistenzaException ex = assertThrows(PersistenzaException.class, () -> repository.carica());
        assertTrue(ex.isArchivioCorrotto());
        assertFalse(Files.exists(fileArchivio));

        try (Stream<Path> files = Files.list(cartellaTemporanea)) {
            assertTrue(files.anyMatch(p -> p.getFileName().toString().contains("_corrotto_")));
        }

        // verifica anche file troncato dopo l'intestazione
        Files.write(fileArchivio, "DIEMSLOT_ARCHIVE_V1\nAULE|1\n".getBytes(StandardCharsets.UTF_8));
        PersistenzaException exTroncato = assertThrows(PersistenzaException.class, () -> repository.carica());
        assertTrue(exTroncato.isArchivioCorrotto());
    }
}