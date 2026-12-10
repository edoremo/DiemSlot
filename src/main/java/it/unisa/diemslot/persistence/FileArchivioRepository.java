package it.unisa.diemslot.persistence;

import it.unisa.diemslot.exception.DiemSlotException;
import it.unisa.diemslot.exception.PersistenzaException;
import it.unisa.diemslot.model.Archivio;
import it.unisa.diemslot.model.Aula;
import it.unisa.diemslot.model.Docente;
import it.unisa.diemslot.model.Prenotazione;
import it.unisa.diemslot.model.TipoAttivita;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Implementazione su file testuale dell'interfaccia {@link ArchivioRepository}.
 * <p>
 * Serializza e deserializza l'intero stato di un {@link Archivio} (aule, docenti e prenotazioni)
 * in formato strutturato delimitato da pipe ({@code |}) con codifica UTF-8 e sequenze di escape
 * per i caratteri speciali. Utilizza scrittura su file temporaneo e sostituzione atomica per
 * evitare corruzioni in caso di interruzione improvvisa, e in caso di file corrotto durante
 * la lettura rinomina automaticamente il file danneggiato aggiungendo un timestamp e solleva
 * {@link PersistenzaException}.
 * </p>
 *
 * @author edoremo & antoferre917
 */
public class FileArchivioRepository implements ArchivioRepository {

    /** Percorso predefinito del file di archivio nella cartella home dell'utente. */
    public static final Path PERCORSO_DEFAULT =
            Path.of(System.getProperty("user.home"), ".diemslot", "archivio.txt");
    /** Intestazione di controllo della prima riga per verificare formato e versione dell'archivio. */
    private static final String INTESTAZIONE = "DIEMSLOT_ARCHIVE_V1";
    /** Formattatore timestamp utilizzato per rinominare i file corrotti senza collisioni. */
    private static final DateTimeFormatter FORMATO_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss_SSS");

    /** Percorso del file gestito da questa istanza del repository. */
    private final Path percorsoFile;

    /**
     * Costruisce un repository utilizzando il percorso predefinito {@link #PERCORSO_DEFAULT}.
     */
    public FileArchivioRepository() {
        this(PERCORSO_DEFAULT);
    }

    /**
     * Costruisce un repository associato allo specifico percorso file indicato.
     *
     * @param percorsoFile percorso del file su cui leggere e salvare l'archivio
     * @throws DiemSlotException se {@code percorsoFile} è {@code null}
     */
    public FileArchivioRepository(Path percorsoFile) {
        if (percorsoFile == null) {
            throw new DiemSlotException("Il percorso del file non può essere nullo.");
        }
        this.percorsoFile = percorsoFile;
    }

    /**
     * Carica e ricostruisce l'{@link Archivio} dal file configurato.
     * <p>
     * Se il file non esiste ancora su disco, restituisce un nuovo {@link Archivio} vuoto.
     * Eventuali righe vuote in coda al file vengono ignorate. Se il contenuto non rispetta
     * il formato atteso o contiene dati non validi, il file viene rinominato con suffisso
     * {@code _corrotto_<timestamp>} e viene sollevata un'eccezione {@link PersistenzaException}
     * con flag {@code archivioCorrotto = true}.
     * </p>
     *
     * @return l'istanza di {@link Archivio} caricata dal file, oppure vuota se il file non esiste
     * @throws PersistenzaException se si verifica un errore di I/O ({@code archivioCorrotto = false})
     *                              oppure se il formato/contenuto del file risulta danneggiato ({@code archivioCorrotto = true})
     */
    @Override
    public Archivio carica() {
        if (!Files.exists(percorsoFile)) {
            return new Archivio();
        }

        boolean fileCorrotto = false;
        try (BufferedReader in = Files.newBufferedReader(percorsoFile, StandardCharsets.UTF_8)) {

            if (!INTESTAZIONE.equals(in.readLine())) {
                fileCorrotto = true;
                throw new IllegalArgumentException("Intestazione non valida.");
            }

            Archivio archivio = new Archivio();

            // 1. AULE
            int numAule = leggiContatore(in.readLine(), "AULE");
            for (int i = 0; i < numAule; i++) {
                String[] c = dividiRiga(in.readLine(), "AULA", 6);
                archivio.aggiungiAula(new Aula(
                        unescape(c[1]), unescape(c[2]), unescape(c[3]),
                        Integer.parseInt(c[4]), Integer.parseInt(c[5])));
            }

            // 2. DOCENTI
            int numDocenti = leggiContatore(in.readLine(), "DOCENTI");
            for (int i = 0; i < numDocenti; i++) {
                String[] c = dividiRiga(in.readLine(), "DOCENTE", 4);
                archivio.aggiungiDocente(new Docente(
                        unescape(c[1]), unescape(c[2]), unescape(c[3])));
            }

            // 3. PRENOTAZIONI
            int numPren = leggiContatore(in.readLine(), "PRENOTAZIONI");
            List<Prenotazione> lista = new ArrayList<>();
            for (int i = 0; i < numPren; i++) {
                String[] c = dividiRiga(in.readLine(), "PRENOTAZIONE", 13);
                UUID idSerie = c[2].isEmpty() ? null : UUID.fromString(c[2]);
                lista.add(new Prenotazione(
                        UUID.fromString(c[1]), idSerie,
                        unescape(c[3]), unescape(c[4]),
                        unescape(c[5]), unescape(c[6]), unescape(c[7]),
                        TipoAttivita.valueOf(c[8]), unescape(c[9]),
                        LocalDate.parse(c[10]), LocalTime.parse(c[11]), LocalTime.parse(c[12])));
            }
            archivio.aggiungiPrenotazioni(lista);

            // Ignora eventuali righe vuote finali; segnala corruzione solo se c'è contenuto extra
            String extra;
            while ((extra = in.readLine()) != null) {
                if (!extra.trim().isEmpty()) {
                    throw new IllegalArgumentException("Righe extra in fondo al file.");
                }
            }
            return archivio;

        } catch (IOException e) {
            throw new PersistenzaException("Errore di accesso al file dell'archivio.", false, e);
        } catch (RuntimeException e) {
            fileCorrotto = true;
            throw new PersistenzaException("Il file dell'archivio è corrotto.", true, e);
        } finally {
            // Il try-with-resources ha già chiuso 'in' prima di entrare nel finally: ora posso rinominare
            if (fileCorrotto) {
                rinominaFileCorrotto();
            }
        }
    }

    /**
     * Salva su file lo stato completo dell'{@link Archivio} passato come parametro,
     * scrivendo prima su un file temporaneo nella stessa cartella e sostituendo
     * poi il file definitivo in modo atomico.
     *
     * @param archivio l'istanza di {@link Archivio} da serializzare su disco
     * @throws DiemSlotException    se {@code archivio} è {@code null}
     * @throws PersistenzaException se si verifica un errore di scrittura su file
     */
    @Override
    public void salva(Archivio archivio) {
        if (archivio == null) {
            throw new DiemSlotException("Impossibile salvare un archivio nullo.");
        }

        List<Aula> aule = archivio.getAule();
        List<Docente> docenti = archivio.getDocenti();
        List<Prenotazione> prenotazioni = archivio.getPrenotazioni();

        Path parent = percorsoFile.toAbsolutePath().getParent();
        Path tempFile = null;

        try {
            if (parent != null) {
                Files.createDirectories(parent);
            }
            tempFile = Files.createTempFile(parent, "diemslot_", ".tmp");

            try (BufferedWriter out = Files.newBufferedWriter(tempFile, StandardCharsets.UTF_8)) {
                scriviRiga(out, INTESTAZIONE);

                scriviRiga(out, "AULE|" + aule.size());
                for (Aula a : aule) {
                    scriviRiga(out, "AULA|" + escape(a.getCodice()) + "|" + escape(a.getNome()) + "|"
                            + escape(a.getEdificio()) + "|" + a.getPiano() + "|" + a.getCapienza());
                }

                scriviRiga(out, "DOCENTI|" + docenti.size());
                for (Docente d : docenti) {
                    scriviRiga(out, "DOCENTE|" + escape(d.getMail()) + "|" + escape(d.getNome()) + "|"
                            + escape(d.getCognome()));
                }

                scriviRiga(out, "PRENOTAZIONI|" + prenotazioni.size());
                for (Prenotazione p : prenotazioni) {
                    String idSerie = (p.getIdSerie() == null) ? "" : p.getIdSerie().toString();
                    scriviRiga(out, "PRENOTAZIONE|" + p.getId() + "|" + idSerie + "|"
                            + escape(p.getCodiceAula()) + "|" + escape(p.getNomeAula()) + "|"
                            + escape(p.getMailDocente()) + "|" + escape(p.getNomeDocente()) + "|"
                            + escape(p.getCognomeDocente()) + "|" + p.getTipoAttivita().name() + "|"
                            + escape(p.getDenominazione()) + "|" + p.getData() + "|"
                            + p.getOraInizio() + "|" + p.getOraFine());
                }
                out.flush();
            }

            try {
                Files.move(tempFile, percorsoFile,
                        StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(tempFile, percorsoFile, StandardCopyOption.REPLACE_EXISTING);
            }

        } catch (IOException e) {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Ignorato: priorità all'errore principale di salvataggio
                }
            }
            throw new PersistenzaException("Errore durante il salvataggio dell'archivio.", false, e);
        }
    }

    // --- METODI DI SUPPORTO ---

    /**
     * Scrive una singola riga sul writer seguita dal separatore di linea di sistema.
     *
     * @param out  writer di destinazione
     * @param riga testo da scrivere
     * @throws IOException se si verifica un errore durante la scrittura
     */
    private void scriviRiga(BufferedWriter out, String riga) throws IOException {
        out.write(riga);
        out.newLine();
    }

    /**
     * Rinomina il file dell'archivio corrotto aggiungendo il suffisso {@code _corrotto_<timestamp>}
     * nella stessa cartella, evitando sovrascritture.
     */
    private void rinominaFileCorrotto() {
        try {
            String ts = LocalDateTime.now().format(FORMATO_TS);
            Path target = percorsoFile.resolveSibling(
                    percorsoFile.getFileName().toString() + "_corrotto_" + ts);
            Files.move(percorsoFile, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException ignored) {
            // Se il file non è spostabile per lock di sistema, non sovrascriviamo nulla
        }
    }

    /**
     * Legge e valida una riga di intestazione sezione nel formato {@code SEZIONE|contatore}.
     *
     * @param riga    riga letta dal file
     * @param sezione nome atteso della sezione (es. {@code "AULE"}, {@code "DOCENTI"}, {@code "PRENOTAZIONI"})
     * @return numero di record dichiarati nella sezione
     * @throws IllegalArgumentException se la riga è mancante, malformata o il contatore non è un intero valido
     */
    private int leggiContatore(String riga, String sezione) {
        String[] c = dividiRiga(riga, sezione, 2);
        return Integer.parseInt(c[1]);
    }

    /**
     * Suddivide una riga delimitatata da pipe ({@code |}) verificando il prefisso atteso
     * e il numero esatto di campi.
     *
     * @param riga         riga da analizzare
     * @param prefisso     prefisso atteso nel primo campo
     * @param campiAttesi  numero totale di campi attesi
     * @return array contenente i campi estratti dalla riga
     * @throws IllegalArgumentException se {@code riga} è {@code null}, ha un numero errato di campi
     *                                  o non inizia con {@code prefisso}
     */
    private String[] dividiRiga(String riga, String prefisso, int campiAttesi) {
        if (riga == null) {
            throw new IllegalArgumentException("Riga mancante per " + prefisso);
        }
        String[] campi = riga.split("\\|", -1);
        if (campi.length != campiAttesi || !prefisso.equals(campi[0])) {
            throw new IllegalArgumentException("Formato riga non valido: " + riga);
        }
        return campi;
    }

    /**
     * Codifica i caratteri speciali ({@code \}, {@code |}, {@code \r}, {@code \n})
     * per evitare conflitti con il delimitatore di campo e di riga nel file testuale.
     *
     * @param s stringa originale da codificare
     * @return stringa con caratteri speciali codificati, oppure stringa vuota se {@code s} è {@code null}
     */
    private String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\")
                .replace("|", "\\p")
                .replace("\r", "\\r")
                .replace("\n", "\\n");
    }

    /**
     * Decodifica le sequenze di escape prodotte da {@link #escape(String)} ripristinando
     * i caratteri originali.
     *
     * @param s stringa codificata letta dal file
     * @return stringa decodificata originale
     * @throws IllegalArgumentException se viene rilevata una sequenza di escape incompleta o non riconosciuta
     */
    private String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char ch = s.charAt(i);
            if (ch == '\\') {
                if (i + 1 >= s.length()) {
                    throw new IllegalArgumentException("Escape incompleto.");
                }
                char next = s.charAt(++i);
                if (next == '\\') sb.append('\\');
                else if (next == 'p') sb.append('|');
                else if (next == 'r') sb.append('\r');
                else if (next == 'n') sb.append('\n');
                else throw new IllegalArgumentException("Escape sconosciuto: \\" + next);
            } else {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}