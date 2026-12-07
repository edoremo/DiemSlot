package it.unisa.diemslot.service;

import it.unisa.diemslot.persistence.ArchivioRepository;
import it.unisa.diemslot.model.Archivio;
import it.unisa.diemslot.exception.*;
import it.unisa.diemslot.model.*;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.UUID;

/**
 * @author edoremo, giof05, antoferre917, karoldemaio
 * Classe principale che coordina la logica di DiemSlot.
 * <p>
 * Gestisce le operazioni CRUD e di ricerca su aule, docenti e prenotazioni (singole e ricorrenti),
 * verifica l'assenza di conflitti tramite {@link VerificatoreConflitti}, garantisce la persistenza
 * tramite {@link ArchivioRepository} e mantiene uno stato precedente per supportare
 * l'annullamento dell'ultima operazione eseguita (Undo).
 * </p>
 */


/** 
 * **************************************************************************************************
 * @author antoferre917 
 * **************************************************************************************************
 */

public class GestoreArchivio{
    /** Orologio di sistema utilizzato per determinare la data e l'ora correnti. */
    private Clock clk;
    /** Componente di persistenza per il caricamento e il salvataggio dell'archivio. */
    private ArchivioRepository repository;
    /** Stato corrente dell'archivio in memoria e copia di backup dello stato precedente per l'Undo. */
    private Archivio corrente, precedente;
    /** Verificatore utilizzato per rilevare sovrapposizioni tra prenotazioni. */
    private VerificatoreConflitti verificatore;
    
    /**
     * Costruisce un nuovo gestore dell'archivio associato al repository e all'orologio indicati.
     *
     * @param repository componente di persistenza per leggere e salvare i dati (non nullo)
     * @param clk        orologio utilizzato per il riferimento temporale corrente (non nullo)
     * @throws DiemSlotException se {@code repository} o {@code clk} sono {@code null}
     */
    public GestoreArchivio(ArchivioRepository repository, Clock clk){
        if(repository==null || clk==null){
            throw new DiemSlotException("");
        }
        
        this.clk=clk;
        this.repository=repository;
        this.corrente=new Archivio();
        this.precedente=null;
        this.verificatore=new VerificatoreConflitti();
    }
    
    /**
     * Inizializza lo stato in memoria caricando i dati dal repository.
     * <p>
     * Se il file di persistenza risulta corrotto ({@link PersistenzaException#isArchivioCorrotto()}),
     * inizializza un archivio vuoto e segnala l'anomalia restituendo {@code true}.
     * </p>
     *
     * @return {@code false} se il caricamento è avvenuto regolarmente, {@code true} se l'archivio era corrotto ed è stato re-inizializzato vuoto
     * @throws PersistenzaException se si verifica un errore di I/O non legato alla corruzione dei dati
     */
    public boolean inizializza(){
        try{
            this.corrente = repository.carica();
            this.precedente = null;
            return false; // ok
        }catch(PersistenzaException e){
            if (e.isArchivioCorrotto()) {
                this.corrente = new Archivio();
                this.precedente = null;
                return true; // Archivio corrotto
            }
        throw e; 
        }
    }
    
    /**
     * Ripristina lo stato dell'archivio precedente all'ultima operazione di modifica effettuata
     * e salva lo stato ripristinato sul repository.
     *
     * @throws DiemSlotException se non è disponibile alcuna operazione da annullare
     */
    public void annullaUltimaOperazione(){
        if(precedente == null){
            throw new DiemSlotException("Nessuna operazione da annullare!");
        }
        
        Archivio tmp = corrente; // Tengo da parte lo stato attuale in caso di errore di salvataggio
        try{
            corrente = precedente;
            repository.salva(corrente);
            precedente = null;
        }catch (RuntimeException e){
            corrente = tmp; // Ripristino se il salvataggio su disco fallisce
            throw e;
        }
    }
    
    /**
     * Indica se è presente uno stato precedente salvato che consente di eseguire l'Undo.
     *
     * @return {@code true} se {@link #annullaUltimaOperazione()} può essere invocato, {@code false} altrimenti
     */
    public boolean isUndoDisponibile(){
        return precedente!=null;
    }
    



////////GIOVANNI
    


    /** 
    * **************************************************************************************************
    * @author edoremo 
    * **************************************************************************************************
    */
    //DOCENTI********************************************************************************************************************************************************************   

    /**
     * Crea e registra un nuovo docente nell'archivio, salvando la modifica su disco.
     *
     * @param mail    indirizzo e-mail istituzionale del docente
     * @param nome    nome del docente
     * @param cognome cognome del docente
     * @throws DiemSlotException se i dati del docente non sono validi o l'e-mail è già registrata
     */
    public void inserisciDocente(String mail, String nome, String cognome) {
        Archivio backup = corrente.copia();
        try{
            Docente nuovoDocente = new Docente(mail, nome, cognome);
            corrente.aggiungiDocente(nuovoDocente);
            repository.salva(corrente);
            precedente = backup;
        }catch (RuntimeException e){
            corrente = backup;
            throw e;
        }
    }
    
    /**
     * Aggiorna nome e cognome di un docente già presente in archivio individuandolo tramite e-mail.
     *
     * @param mail    indirizzo e-mail istituzionale del docente da modificare
     * @param nome    nuovo nome del docente
     * @param cognome nuovo cognome del docente
     * @throws DiemSlotException se il docente non esiste in archivio o i nuovi dati anagrafici non sono validi
     */
    public void modificaDocente(String mail, String nome, String cognome){
        Docente esistente=corrente.trovaDocente(mail);
        if(esistente==null){
            throw new DiemSlotException("Docente da modificare assente in archivio (" + mail + ").");
        }
        
        Docente aggiornato = esistente.conNome(nome, cognome);
        Archivio backup = corrente.copia();
        
        try{
            corrente.sostituisciDocente(aggiornato);
            repository.salva(corrente);
            precedente = backup;
        }catch(RuntimeException e){
            corrente = backup;
            throw e;
        }
    }  
    
    /**
     * Rimuove un docente dall'archivio se non ha prenotazioni in corso o future.
     *
     * @param mail indirizzo e-mail istituzionale del docente da eliminare
     * @throws DiemSlotException se il docente non esiste in archivio o possiede prenotazioni attive/future
     */
    public void rimuoviDocente(String mail){
        Docente esistente=corrente.trovaDocente(mail);
        if(esistente==null){
            throw new DiemSlotException("Docente da rimuovere assente in archivio (" + mail + ").");
        }
        if(haPrenotazioniAttiveDocente(mail)) {
            throw new DiemSlotException("Impossibile rimuovere il docente " + mail + ": sono presenti prenotazioni attive o future.");
        }
        
        Archivio backup = corrente.copia();
        
        try{
            corrente.rimuoviDocente(mail);
            repository.salva(corrente);
            precedente = backup;
        }catch(RuntimeException e){
            corrente = backup;
            throw e;
        }
    }
    
    /**
     * Ricerca i docenti presenti in archivio tramite parola chiave (case-insensitive)
     * confrontata con e-mail, nome e cognome.
     *
     * @param key testo da cercare (se {@code null} o vuoto restituisce tutti i docenti)
     * @return lista dei {@link Docente} corrispondenti al criterio di ricerca
     */
    public List<Docente> cercaDocenti(String key){
        String filtro=(key == null) ? "" : key.trim().toLowerCase();

        List<Docente> risultati = new ArrayList<>();
        for(Docente d : corrente.getDocenti()){
            if(!filtro.isEmpty() && !d.getMail().toLowerCase().contains(filtro) && !d.getNome().toLowerCase().contains(filtro) && !d.getCognome().toLowerCase().contains(filtro)){
                continue;
            }
            risultati.add(d);
        }
        return risultati;
    }

    /**
     * Restituisce una mappa ordinata dei docenti registrati utile per popolare componenti di filtro dell'interfaccia.
     *
     * @return mappa con chiave l'e-mail del docente e valore la stringa formattata {@code "<mail> - <nome> <cognome>"}
     */
    public Map<String, String> getDocentiFiltro(){
        Map<String, String> mappa = new LinkedHashMap<>();
        for(Docente d : corrente.getDocenti()){
            mappa.put(d.getMail(), d.getMail() + " - " + d.getNome() + " " + d.getCognome());
        }
        return mappa;
    }
    
    /**
     * Verifica se il docente identificato da {@code mail} ha almeno una prenotazione
     * futura oppure attualmente in corso rispetto all'orologio di sistema.
     *
     * @param mail indirizzo e-mail del docente da verificare
     * @return {@code true} se esistono prenotazioni attive o future per il docente, {@code false} altrimenti
     * @throws DiemSlotException se {@code mail} è {@code null} o vuoto
     */
    public boolean haPrenotazioniAttiveDocente(String mail){
        if(mail==null || mail.trim().isEmpty()){
            throw new DiemSlotException("Docente inesistente");
        }
        
        String mailTrim = mail.trim();
        LocalDate oggi = LocalDate.now(clk);
        LocalTime adesso = LocalTime.now(clk);
        
        for(Prenotazione p : corrente.getPrenotazioni()){
            if(p.getMailDocente().equalsIgnoreCase(mailTrim)){
                boolean futura = p.getData().isAfter(oggi);
                boolean inCorso = p.getData().isEqual(oggi) && p.getOraFine().isAfter(adesso);
                
                if(futura || inCorso) return true;
            }    
        }
        return false;
    }
    
