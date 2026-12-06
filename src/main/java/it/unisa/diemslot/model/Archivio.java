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
 * @author Antoferre917 - Costruttori, getter, lettura e ricerca
 */
public class Archivio implements Serializable{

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
    private Archivio(Map<String, Aula> aule, Map<String, Docente> docenti,List<Prenotazione> prenotazioni){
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
    private static String normalizzaChiave(String chiave){
        return chiave.trim().toLowerCase();
    }

    // --- LETTURA ---

    /**
     * Restituisce l'elenco delle aule presenti nell'archivio.
     *
     * @return lista non modificabile delle aule
     */
    public List<Aula> getAule(){
        return Collections.unmodifiableList(new ArrayList<>(aule.values()));
    }

    /**
     * Restituisce l'elenco dei docenti presenti nell'archivio.
     *
     * @return lista non modificabile dei docenti
     */
    public List<Docente> getDocenti(){
        return Collections.unmodifiableList(new ArrayList<>(docenti.values()));
    }

    /**
     * Restituisce tutte le prenotazioni ordinate secondo l'ordinamento naturale.
     *
     * @return lista ordinata e non modificabile delle prenotazioni
     */
    public List<Prenotazione> getPrenotazioni(){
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
    public Aula trovaAula(String codice){
        if (codice == null || codice.trim().isEmpty()){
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
    public Docente trovaDocente(String email){
        if (email == null || email.trim().isEmpty()){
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
    public Prenotazione trovaPrenotazione(UUID id){
        if (id == null) {
            return null;
        }

        // Scorre la lista fino a trovare la prenotazione con l'ID richiesto.
        Iterator<Prenotazione> it = prenotazioni.iterator();
        while (it.hasNext()){
            Prenotazione p = it.next();
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }
    
    
    
    /**
    * @author edoremo - gestione aule, docenti e prenotazioni (aggiunta, sostituzione, rimozione)
    */
    
    // --- GESTIONE AULE ---

    public void aggiungiAula(Aula aula){
        if (aula == null){
            throw new DiemSlotException("L'aula da aggiungere non può essere nulla.");
        }
        String chiave = normalizzaChiave(aula.getCodice());
        if(aule.containsKey(chiave)){
            throw new DiemSlotException("Esiste già un'aula con codice: " + aula.getCodice());
        }
        aule.put(chiave, aula);
    }

    public void sostituisciAula(Aula aula){
        if(aula == null){
            throw new DiemSlotException("L'aula da aggiornare non può essere nulla.");
        }
         
        String chiave = normalizzaChiave(aula.getCodice());
        
        if(!aule.containsKey(chiave)){
            throw new DiemSlotException("Nessuna aula trovata con codice: " + aula.getCodice());
        }
        
        aule.put(chiave, aula);
    }

    public void rimuoviAula(String codice){
        if(codice == null || codice.trim().isEmpty()){
            throw new DiemSlotException("Il codice dell'aula da rimuovere è obbligatorio.");
        }
        String chiave = normalizzaChiave(codice);
        if(aule.remove(chiave) == null){
            throw new DiemSlotException("Nessuna aula trovata con codice: " + codice);
        }
    }

    // --- GESTIONE DOCENTI ---

    public void aggiungiDocente(Docente docente){
        if (docente == null) {
            throw new DiemSlotException("Il docente da aggiungere non può essere nullo.");
        }
        
        String chiave = normalizzaChiave(docente.getMail());
        if(docenti.containsKey(chiave)){
            throw new DiemSlotException("Esiste già un docente con e-mail: " + docente.getMail());
        }
        docenti.put(chiave,docente);
    }

    public void sostituisciDocente(Docente docente){
        if(docente == null) {
            throw new DiemSlotException("Il docente da aggiornare non può essere nullo.");
        }
        String chiave = normalizzaChiave(docente.getMail());
        if(!docenti.containsKey(chiave)){
            throw new DiemSlotException("Nessun docente trovato con e-mail: " + docente.getMail());
        }
        docenti.put(chiave, docente);
    }

    public void rimuoviDocente(String email){
        if(email == null || email.trim().isEmpty()) {
            throw new DiemSlotException("L'e-mail del docente da rimuovere è obbligatoria.");
        }
        String chiave = normalizzaChiave(email);
        if(docenti.remove(chiave) == null){
            throw new DiemSlotException("Nessun docente trovato con e-mail: " + email);
        }
    }

    // --- GESTIONE PRENOTAZIONI ---

    public void aggiungiPrenotazioni(Collection<Prenotazione> nuove){
        if (nuove == null) {
            throw new DiemSlotException("La collezione di prenotazioni non può essere nulla.");
        }
        Set<UUID> idEsistenti = prenotazioni.stream().map(Prenotazione::getId).collect(Collectors.toSet());

        List<Prenotazione> daInserire = new ArrayList<>();
        for (Prenotazione p : nuove) {
            if(p == null){
                throw new DiemSlotException("La collezione contiene una prenotazione nulla.");
            }
            if(!idEsistenti.add(p.getId())){
                throw new DiemSlotException("Esiste già una prenotazione con id: " +p.getId());
            }
            daInserire.add(p);
        }
        prenotazioni.addAll(daInserire);
    }

    public void rimuoviPrenotazioni(Collection<UUID> ids){
        if(ids == null){
            throw new DiemSlotException("La collezione di identificativi non può essere nulla.");
        }

        Iterator<Prenotazione> it = prenotazioni.iterator();
        while(it.hasNext()){
            Prenotazione p = it.next();
            if(ids.contains(p.getId())){
                it.remove(); // rimuove in sicurezza l'elemento corrente dalla lista
            }
        }
    }

    // --- COPIA ---
    public Archivio copia(){
        return new Archivio(this.aule, this.docenti, this.prenotazioni);
    }
}

    
    

