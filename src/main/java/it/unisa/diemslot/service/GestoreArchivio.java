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