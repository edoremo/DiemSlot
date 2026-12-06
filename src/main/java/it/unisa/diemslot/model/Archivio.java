
package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Iterator;
import java.io.Serializable;

/**
 * Classe che gestisce l'archivio delle aule, dei docenti e delle prenotazioni.
 * Permette di memorizzare, consultare e ricercare gli elementi presenti nell'archivio.
 *
 * @author Antoferre917
 */
public class Archivio implements Serializable {

    // Mappe utilizzate per associare ogni aula e docente alla propria chiave identificativa.
    private final Map<String, Aula> aule;
    private final Map<String, Docente> docenti;

    // Lista contenente tutte le prenotazioni registrate.
    private final List<Prenotazione> prenotazioni;

    /**
     * Costruisce un archivio vuoto inizializzando le strutture dati.
     */
    public Archivio() {
        this.aule = new LinkedHashMap<>();
        this.docenti = new LinkedHashMap<>();
        this.prenotazioni = new ArrayList<>();
    }

    /**
     * Costruttore privato utilizzato per creare una copia dell'archivio.
     * Le strutture dati vengono copiate per evitare di condividere le stesse collezioni.
     *
     * @param aule mappa delle aule
     * @param docenti mappa dei docenti
     * @param prenotazioni lista delle prenotazioni
     */
    private Archivio(Map<String, Aula> aule, Map<String, Docente> docenti,
                     List<Prenotazione> prenotazioni) {
        this.aule = new LinkedHashMap<>(aule);
        this.docenti = new LinkedHashMap<>(docenti);
        this.prenotazioni = new ArrayList<>(prenotazioni);
    }

    /**
     * Normalizza una chiave eliminando gli spazi iniziali e finali
     * e convertendo tutti i caratteri in minuscolo.
     *
     * @param chiave chiave da normalizzare
     * @return chiave normalizzata
     */
    private static String normalizzaChiave(String chiave) {
        return chiave.trim().toLowerCase();
    }

    // --- LETTURA ---

    /**
     * Restituisce l'elenco delle aule presenti nell'archivio.
     *
     * @return lista non modificabile delle aule
     */
    public List<Aula> getAule() {
        return Collections.unmodifiableList(new ArrayList<>(aule.values()));
    }

    /**
     * Restituisce l'elenco dei docenti presenti nell'archivio.
     *
     * @return lista non modificabile dei docenti
     */
    public List<Docente> getDocenti() {
        return Collections.unmodifiableList(new ArrayList<>(docenti.values()));
    }

    /**
     * Restituisce tutte le prenotazioni ordinate secondo l'ordinamento naturale.
     *
     * @return lista ordinata e non modificabile delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioni() {
        List<Prenotazione> ordinate = new ArrayList<>(prenotazioni);
        Collections.sort(ordinate);
        return Collections.unmodifiableList(ordinate);
    }

    /**
     * Cerca un'aula nell'archivio utilizzando il suo codice identificativo.
     *
     * @param codice codice dell'aula da cercare
     * @return aula trovata oppure null se il codice non è valido o l'aula non esiste
     */
    public Aula trovaAula(String codice) {
        if (codice == null || codice.trim().isEmpty()) {
            return null;
        }
        return aule.get(normalizzaChiave(codice));
    }

    /**
     * Cerca un docente nell'archivio utilizzando il suo indirizzo email.
     *
     * @param email indirizzo email del docente
     * @return docente trovato oppure null se l'email non è valida o il docente non esiste
     */
    public Docente trovaDocente(String email) {
        if (email == null || email.trim().isEmpty()) {
            return null;
        }
        return docenti.get(normalizzaChiave(email));
    }

    /**
     * Cerca una prenotazione attraverso il suo identificativo univoco.
     *
     * @param id identificativo UUID della prenotazione
     * @return prenotazione trovata oppure null se l'identificativo non è valido
     *         o non esiste una prenotazione corrispondente
     */
    public Prenotazione trovaPrenotazione(UUID id) {
        if (id == null) {
            return null;
        }

        // Scorre la lista fino a trovare la prenotazione con l'ID richiesto.
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()) {
            Prenotazione p = it.next();
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }
}
