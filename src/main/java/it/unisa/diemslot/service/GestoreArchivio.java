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
- @author edoremo, giof05, antoferre917, karoldemaio
- Classe principale che coordina la logica di DiemSlot.
- <p>
- Gestisce le operazioni CRUD e di ricerca su aule, docenti e prenotazioni (singole e ricorrenti),
- verifica l'assenza di conflitti tramite {@link VerificatoreConflitti}, garantisce la persistenza
- tramite {@link ArchivioRepository} e mantiene uno stato precedente per supportare
- l'annullamento dell'ultima operazione eseguita (Undo).
- </p>
 */


/** 
- **************************************************************************************************
- @author antoferre917 
- **************************************************************************************************
 */

public class GestoreArchivio{
    /** Durata massima consentita per una serie ricorrente (in anni). */
    private static final int MAX_ANNI_RICORRENZA = 1;

    /** Orologio di sistema utilizzato per determinare la data e l'ora correnti. */
    private Clock clk;
    /** Componente di persistenza per il caricamento e il salvataggio dell'archivio. */
    private ArchivioRepository repository;
    /** Stato corrente dell'archivio in memoria e copia di backup dello stato precedente per l'Undo. */
    private Archivio corrente, precedente;
    /** Verificatore utilizzato per rilevare sovrapposizioni tra prenotazioni. */
    private VerificatoreConflitti verificatore;
    
    /**
- Costruisce un nuovo gestore dell'archivio associato al repository e all'orologio indicati.
     *
- @param repository componente di persistenza per leggere e salvare i dati (non nullo)
- @param clk        orologio utilizzato per il riferimento temporale corrente (non nullo)
- @throws DiemSlotException se {@code repository} o {@code clk} sono {@code null}
     */
    public GestoreArchivio(ArchivioRepository repository, Clock clk){
        if(repository==null || clk==null){
            throw new DiemSlotException("Repository e orologio non possono essere nulli.");
        }
        
        this.clk=clk;
        this.repository=repository;
        this.corrente=new Archivio();
        this.precedente=null;
        this.verificatore=new VerificatoreConflitti();
    }
    
    /**
- Inizializza lo stato in memoria caricando i dati dal repository.
- <p>
- Se il file di persistenza risulta corrotto ({@link PersistenzaException#isArchivioCorrotto()}),
- inizializza un archivio vuoto e segnala l'anomalia restituendo {@code true}.
- </p>
     *
- @return {@code false} se il caricamento è avvenuto regolarmente, {@code true} se l'archivio era corrotto ed è stato re-inizializzato vuoto
- @throws PersistenzaException se si verifica un errore di I/O non legato alla corruzione dei dati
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
- Ripristina lo stato dell'archivio precedente all'ultima operazione di modifica effettuata
- e salva lo stato ripristinato sul repository.
     *
- @throws DiemSlotException se non è disponibile alcuna operazione da annullare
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
- Indica se è presente uno stato precedente salvato che consente di eseguire l'Undo.
     *
- @return {@code true} se {@link #annullaUltimaOperazione()} può essere invocato, {@code false} altrimenti
     */
    public boolean isUndoDisponibile(){
        return precedente!=null;
    }
    
/** 
- **************************************************************************************************
- @author giof05 
- **************************************************************************************************
    */
    
    //AULE****************************************************************************************************************************************************************************

    /**
- Crea e registra una nuova aula nell'archivio, salvando la modifica su disco.
     *
- @param codice   codice identificativo univoco dell'aula
- @param nome     nome descrittivo dell'aula
- @param edificio edificio in cui si trova l'aula
- @param piano    piano dell'edificio
- @param capienza numero massimo di posti disponibili
- @throws DiemSlotException se i dati dell'aula non sono validi o esiste già un'aula con lo stesso codice
     */
    public void inserisciAula(String codice, String nome, String edificio, int piano, int capienza) {
        Archivio backup = corrente.copia();
        try{
            Aula nuovaAula = new Aula(codice, nome, edificio, piano, capienza);
            corrente.aggiungiAula(nuovaAula);
            repository.salva(corrente);
            precedente = backup;
        }catch (RuntimeException e){
            corrente = backup;
            throw e;
        }
    }
    
    /**
- Aggiorna i dati di un'aula già esistente individuata tramite il suo codice.
     *
- @param codice   codice identificativo dell'aula da modificare
- @param nome     nuovo nome dell'aula
- @param edificio nuovo edificio dell'aula
- @param piano    nuovo piano dell'aula
- @param capienza nuova capienza massima dell'aula
- @throws DiemSlotException se l'aula non esiste in archivio o i nuovi dati non sono validi
     */
    public void modificaAula(String codice, String nome, String edificio, int piano, int capienza){
        Aula esistente=corrente.trovaAula(codice);
        if(esistente==null){
            throw new DiemSlotException("Aula da modificare assente in archivio (" + codice + ").");
        }
        
        Aula aggiornata = esistente.conDati(nome, edificio, piano, capienza);
        Archivio backup = corrente.copia();
        
        try{
            corrente.sostituisciAula(aggiornata);
            repository.salva(corrente);
            precedente = backup;
        }catch(RuntimeException e){
            corrente = backup;
            throw e;
        }
    }  
    
    /**
- Rimuove un'aula dall'archivio se non ha prenotazioni in corso o future.
     *
- @param codice codice identificativo dell'aula da eliminare
- @throws DiemSlotException se l'aula non esiste in archivio o possiede prenotazioni attive/future
     */
    public void rimuoviAula(String codice){
        Aula esistente=corrente.trovaAula(codice);
        if(esistente==null){
            throw new DiemSlotException("Aula da rimuovere assente in archivio (" + codice + ").");
        }
        if(haPrenotazioniAttiveAula(codice)) {
            throw new DiemSlotException("Impossibile rimuovere l'aula " + codice + ": sono presenti prenotazioni attive o future.");
        }
        
        Archivio backup = corrente.copia();
        
        try{
            corrente.rimuoviAula(codice);
            repository.salva(corrente);
            precedente = backup;
        }catch(RuntimeException e){
            corrente = backup;
            throw e;
        }
    }
    
    /**
- Verifica se l'aula identificata da {@code codice} ha almeno una prenotazione
- futura oppure attualmente in corso rispetto all'orologio di sistema.
     *
- @param codice codice dell'aula da verificare
- @return {@code true} se esistono prenotazioni attive o future per l'aula, {@code false} altrimenti
- @throws DiemSlotException se {@code codice} è {@code null} o vuoto
     */
    public boolean haPrenotazioniAttiveAula(String codice){
        if(codice==null || codice.trim().isEmpty()){
            throw new DiemSlotException("Aula inesistente");
        }
        
        String codiceTrim = codice.trim();
        LocalDate oggi = LocalDate.now(clk);
        LocalTime adesso = LocalTime.now(clk);
        
        for(Prenotazione p : corrente.getPrenotazioni()){
            if(p.getCodiceAula().equalsIgnoreCase(codiceTrim)){
                boolean futura = p.getData().isAfter(oggi);
                boolean inCorso = p.getData().isEqual(oggi) && p.getOraFine().isAfter(adesso);
                
                if(futura || inCorso) return true;
            }    
        }
        return false;
    }
    
    /**
- Ricerca le aule presenti in archivio applicando filtri opzionali su codice,
- nome (ricerca parziale case-insensitive) e capienza minima.
     *
- @param codice         sottostringa del codice aula (ignorata se {@code null} o vuota)
- @param nome           sottostringa del nome aula (ignorata se {@code null} o vuota)
- @param capienzaMinima capienza minima richiesta (ignorata se {@code null})
- @return lista delle {@code Aula} che soddisfano tutti i criteri impostati
- @throws DiemSlotException se {@code capienzaMinima} è negativa
     */
    public List<Aula> cercaAule(String codice, String nome, Integer capienzaMinima){ //integer per gestire null
        if(capienzaMinima != null && capienzaMinima < 0){
            throw new DiemSlotException("La capienza minima non può essere negativa.");
        }

        String filtroCodice=(codice == null) ? "" : codice.trim().toLowerCase();
        String filtroNome=(nome == null) ? "" : nome.trim().toLowerCase();

        List<Aula> risultati = new ArrayList<>();
        for(Aula a : corrente.getAule()){
            if(!filtroCodice.isEmpty() && !a.getCodice().toLowerCase().contains(filtroCodice)){
                continue;
            }
            if(!filtroNome.isEmpty() && !a.getNome().toLowerCase().contains(filtroNome)){
                continue;
            }
            if(capienzaMinima != null && a.getCapienza() < capienzaMinima){
                continue;
            }
            risultati.add(a);
        }
        return risultati;
    }
    
    /**
- Restituisce una mappa ordinata delle aule registrate utile per popolare componenti di filtro dell'interfaccia.
     *
- @return mappa con chiave il codice aula e valore la stringa formattata {@code "<codice> - <nome>"}
     */
    public Map<String, String> getAuleFiltro(){
        Map<String, String> mappa = new LinkedHashMap<>();
        for(Aula a : corrente.getAule()){
            mappa.put(a.getCodice(), a.getCodice() + " - " + a.getNome());
        }
        return mappa;
    }

    /**
- Restituisce una mappa ordinata comprensiva sia delle aule attive in anagrafica sia di eventuali
- aule presenti solo nello storico delle prenotazioni.
     *
- @return mappa con chiave il codice aula e valore la descrizione formattata
     */
    public Map<String, String> getAuleFiltroCompleto(){
        Map<String, String> mappa = getAuleFiltro();
        for(Prenotazione p : corrente.getPrenotazioni()){
            mappa.putIfAbsent(p.getCodiceAula(), p.getCodiceAula() + " - " + p.getNomeAula() + " (storico)");
        }
        return mappa;
    }
    
    /**
- Ricerca tutte le aule libere (prive di prenotazioni sovrapposte) nella data e fascia oraria indicate,
- con capienza almeno pari a {@code capMinima} se specificata.
     *
- @param data      data da verificare (non nulla)
- @param oraInizio orario di inizio dell'intervallo (non nullo e precedente a {@code oraFine})
- @param oraFine   orario di fine dell'intervallo (non nullo)
- @param capMinima capienza minima richiesta, oppure {@code null} se non vincolante
- @return lista delle {@code Aula} disponibili nell'intervallo richiesto
- @throws DiemSlotException se data/orari sono nulli, se {@code oraInizio} non precede {@code oraFine},
-                           o se {@code capMinima} è minore o uguale a zero
     */
    public List<Aula> cercaAuleDisponibili(LocalDate data, LocalTime oraInizio, LocalTime oraFine, Integer capMinima){
        if(data==null){
            throw new DiemSlotException("La data non può essere nulla");
        }
        if(oraInizio==null || oraFine==null){
            throw new DiemSlotException("Ora di inizio e fine NON possono essere nulli");
        }
        if(capMinima!=null && capMinima<=0){
            throw new DiemSlotException("La capienza minima deve essere positiva");
        }
        if(!oraInizio.isBefore(oraFine)){
            throw new DiemSlotException("L'ora di inizio non puó essere successiva all'ora di fine");
        }
        
        List<Aula> risultati = new ArrayList<>();
        
        loop:
        for(Aula a: corrente.getAule()){
            if(capMinima != null && a.getCapienza() < capMinima) continue;
            
            for(Prenotazione p: corrente.getPrenotazioni()){
                if(p.getCodiceAula().equalsIgnoreCase(a.getCodice()) && p.siSovrappone(data, oraInizio, oraFine)) continue loop;
            }
            risultati.add(a);
        }
        return risultati;
    }

    /** 
- **************************************************************************************************
- @author edoremo 
- **************************************************************************************************
    */
    //DOCENTI********************************************************************************************************************************************************************   

    /**
- Crea e registra un nuovo docente nell'archivio, salvando la modifica su disco.
     *
- @param mail    indirizzo e-mail istituzionale del docente
- @param nome    nome del docente
- @param cognome cognome del docente
- @throws DiemSlotException se i dati del docente non sono validi o l'e-mail è già registrata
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
- Aggiorna nome e cognome di un docente già presente in archivio individuandolo tramite e-mail.
     *
- @param mail    indirizzo e-mail istituzionale del docente da modificare
- @param nome    nuovo nome del docente
- @param cognome nuovo cognome del docente
- @throws DiemSlotException se il docente non esiste in archivio o i nuovi dati anagrafici non sono validi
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
- Rimuove un docente dall'archivio se non ha prenotazioni in corso o future.
     *
- @param mail indirizzo e-mail istituzionale del docente da eliminare
- @throws DiemSlotException se il docente non esiste in archivio o possiede prenotazioni attive/future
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
- Ricerca i docenti presenti in archivio tramite parola chiave (case-insensitive)
- confrontata con e-mail, nome e cognome.
     *
- @param key testo da cercare (se {@code null} o vuoto restituisce tutti i docenti)
- @return lista dei {@code Docente} corrispondenti al criterio di ricerca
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
- Restituisce una mappa ordinata dei docenti registrati utile per popolare componenti di filtro dell'interfaccia.
     *
- @return mappa con chiave l'e-mail del docente e valore la stringa formattata {@code "<mail> - <nome> <cognome>"}
     */
    public Map<String, String> getDocentiFiltro(){
        Map<String, String> mappa = new LinkedHashMap<>();
        for(Docente d : corrente.getDocenti()){
            mappa.put(d.getMail(), d.getMail() + " - " + d.getNome() + " " + d.getCognome());
        }
        return mappa;
    }

    /**
- Restituisce una mappa ordinata comprensiva sia dei docenti attivi in anagrafica sia di eventuali
- docenti presenti solo nello storico delle prenotazioni.
     *
- @return mappa con chiave l'e-mail del docente e valore la descrizione formattata
     */
    public Map<String, String> getDocentiFiltroCompleto(){
        Map<String, String> mappa = getDocentiFiltro();
        for(Prenotazione p : corrente.getPrenotazioni()){
            mappa.putIfAbsent(p.getMailDocente(), p.getMailDocente() + " - " + p.getNomeDocente() + " " + p.getCognomeDocente() + " (storico)");
        }
        return mappa;
    }
    
    /**
- Verifica se il docente identificato da {@code mail} ha almeno una prenotazione
- futura oppure attualmente in corso rispetto all'orologio di sistema.
     *
- @param mail indirizzo e-mail del docente da verificare
- @return {@code true} se esistono prenotazioni attive o future per il docente, {@code false} altrimenti
- @throws DiemSlotException se {@code mail} è {@code null} o vuoto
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
    /** 
- **********************************
- @author karoldemaio 
- **********************************
    */
    //PRENOTAZIONI********************************************************   

    /**
- Inserisce una nuova prenotazione singola verificando l'esistenza di aula e docente
- e l'assenza di conflitti temporali con le prenotazioni già registrate.
     *
- @param codiceAula    codice dell'aula da prenotare
- @param emailDocente  indirizzo e-mail del docente richiedente
- @param tipo          tipologia di attività
- @param denominazione descrizione dell'attività
- @param data          data della prenotazione
- @param inizio        orario di inizio
- @param fine          orario di fine
- @throws DiemSlotException            se aula o docente non esistono o i parametri non sono validi
- @throws ConflittoPrenotazioneException se l'aula o il docente risultano già impegnati nella fascia oraria indicata
     */
    public void inserisciPrenotazione(String codiceAula, String emailDocente, TipoAttivita tipo, String denominazione, LocalDate data, LocalTime inizio, LocalTime fine){
        validaDataOraFutura(data, inizio);

        Aula aula = corrente.trovaAula(codiceAula);
        if(aula == null) throw new DiemSlotException("Aula non trovata: " + codiceAula);
    
        Docente docente = corrente.trovaDocente(emailDocente);
        if(docente == null) throw new DiemSlotException("Docente non trovato: " + emailDocente);
    
        Prenotazione candidata = new Prenotazione(UUID.randomUUID(), null, aula.getCodice(), aula.getNome(), docente.getMail(), docente.getNome(), docente.getCognome(),tipo, denominazione, data, inizio, fine);

        List<ConflittoPrenotazione> conflitti = verificatore.trovaConflitti(corrente.getPrenotazioni(), List.of(candidata));
        if(!conflitti.isEmpty()) {
            throw new ConflittoPrenotazioneException(conflitti);
        }   

        Archivio backup = corrente.copia();
        try {
            corrente.aggiungiPrenotazioni(List.of(candidata));
            repository.salva(corrente);
            precedente = backup;
        } catch (RuntimeException e) {
            corrente = backup;
            throw e;
        }
    }
    
    /**
- Inserisce in blocco una serie ricorrente a cadenza settimanale tra {@code dataInizio} e {@code dataFine}
- (inclusi), condividendo lo stesso {@code idSerie}. Se anche una sola occorrenza presenta conflitti,
- nessuna prenotazione della serie viene inserita.
     *
- @param codiceAula    codice dell'aula da prenotare
- @param emailDocente  indirizzo e-mail del docente richiedente
- @param tipo          tipologia di attività
- @param denominazione descrizione dell'attività
- @param dataInizio    data della prima occorrenza della serie
- @param dataFine      data limite entro cui generare le occorrenze settimanali
- @param inizio        orario di inizio di ciascuna occorrenza
- @param fine          orario di fine di ciascuna occorrenza
- @throws DiemSlotException            se l'intervallo di date non è valido, aula/docente non esistono o i dati sono errati
- @throws ConflittoPrenotazioneException se almeno un'occorrenza della serie genera conflitti su aula o docente
     */
    public void inserisciPrenotazioneRicorrente(String codiceAula, String emailDocente, TipoAttivita tipo,String denominazione, LocalDate dataInizio, LocalDate dataFine,LocalTime inizio, LocalTime fine){
        if (dataInizio == null || dataFine == null || dataFine.isBefore(dataInizio)) throw new DiemSlotException("Intervallo date della serie non valido.");
        if (dataFine.isAfter(dataInizio.plusYears(MAX_ANNI_RICORRENZA))) throw new DiemSlotException("La serie ricorrente non può superare " + MAX_ANNI_RICORRENZA + " anno di durata.");
        validaDataOraFutura(dataInizio, inizio);
        
        Aula aula = corrente.trovaAula(codiceAula);
        if(aula == null) throw new DiemSlotException("Aula non trovata: " + codiceAula);
    
        Docente docente = corrente.trovaDocente(emailDocente);
        if(docente == null) throw new DiemSlotException("Docente non trovato: " + emailDocente);
    
        UUID idSerie = UUID.randomUUID();
        List<Prenotazione> candidate = new ArrayList<>();
        
        for(LocalDate d = dataInizio; !d.isAfter(dataFine); d = d.plusWeeks(1)){
            candidate.add(new Prenotazione(UUID.randomUUID(), idSerie,aula.getCodice(), aula.getNome(),docente.getMail(), docente.getNome(), docente.getCognome(),tipo, denominazione, d, inizio, fine));
        }

        List<ConflittoPrenotazione> conflitti = verificatore.trovaConflitti(corrente.getPrenotazioni(), candidate);
            if(!conflitti.isEmpty()) {
                throw new ConflittoPrenotazioneException(conflitti);
            }  

        Archivio backup = corrente.copia();
        try {
            corrente.aggiungiPrenotazioni(candidate);
            repository.salva(corrente);
            precedente = backup;
        } catch (RuntimeException e) {
            corrente = backup;
            throw e;
        }
    }
    
    /**
- Restituisce l'elenco ordinato delle prenotazioni filtrato opzionalmente per aula, docente e/o data.
     *
- @param codiceAula   codice esatto dell'aula (case-insensitive, ignorato se {@code null} o vuoto)
- @param emailDocente e-mail esatta del docente (case-insensitive, ignorata se {@code null} o vuoto)
- @param data         data specifica della prenotazione (ignorata se {@code null})
- @return lista delle {@link Prenotazione} che soddisfano tutti i filtri specificati
     */
    public List<Prenotazione> elencaPrenotazioni(String codiceAula, String emailDocente, LocalDate data) {
        String filtroAula = (codiceAula == null) ? "" : codiceAula.trim();
        String filtroDocente = (emailDocente == null) ? "" : emailDocente.trim();

        List<Prenotazione> risultati = new ArrayList<>();
        for (Prenotazione p : corrente.getPrenotazioni()) {
            if(!filtroAula.isEmpty() && !p.getCodiceAula().equalsIgnoreCase(filtroAula)) continue;
            if(!filtroDocente.isEmpty() && !p.getMailDocente().equalsIgnoreCase(filtroDocente))  continue;
            if(data != null && !p.getData().isEqual(data)) continue;
        
            risultati.add(p);
        }
        return risultati;
    }
    
    /**
- Elimina dall'archivio la singola prenotazione identificata da {@code id}.
     *
- @param id identificativo UUID della prenotazione da cancellare
- @throws DiemSlotException se non esiste alcuna prenotazione con l'identificativo specificato
     */
    public void cancellaPrenotazione(UUID id){
        Prenotazione esistente=corrente.trovaPrenotazione(id);
        
        if(esistente==null) throw new DiemSlotException("La prenotazione da eliminare non esiste");
        
        Archivio backup = corrente.copia();
        try {
            corrente.rimuoviPrenotazioni(List.of(id));
            repository.salva(corrente);
            precedente = backup;
        } catch (RuntimeException e) {
            corrente = backup;
            throw e;
        }
    }
    
    /**
- Elimina la prenotazione identificata da {@code id} e, se appartiene a una serie ricorrente,
- cancella tutte le occorrenze della stessa serie a partire dalla data della prenotazione selezionata
- (inclusa), lasciando intatte eventuali occorrenze precedenti.
     *
- @param id identificativo UUID della prenotazione da cui avviare la cancellazione
- @throws DiemSlotException se la prenotazione specificata non esiste in archivio
     */
    public void cancellaSerieDa(UUID id){
        Prenotazione esistente=corrente.trovaPrenotazione(id);
        if(esistente==null) throw new DiemSlotException("La/e prenotazione/i da eliminare non esiste/ono");
        
        List<UUID> daRimuovere = new ArrayList<>();
        
        // prenotazione singola
        if(esistente.getIdSerie()==null){
            daRimuovere.add(id);
        }
        
        //serie
        else{
            for(Prenotazione p: corrente.getPrenotazioni()){
                if(p.appartieneASerie(esistente.getIdSerie()) && !p.getData().isBefore(esistente.getData())){
                    daRimuovere.add(p.getId());
                }
            }
        }
        Archivio backup = corrente.copia();
        try {
            corrente.rimuoviPrenotazioni(daRimuovere);
            repository.salva(corrente);
            precedente = backup;
        } catch (RuntimeException e) {
            corrente = backup;
            throw e;
        }
    }

    /**
    - Verifica che la data e l'orario di inizio della prenotazione non siano nel passato
    - rispetto all'orologio {@link #clk} ({@code RD-13}).
    *
        - @param data   data della prenotazione
        - @param inizio - ora di inizio della prenotazione
        - @throws DiemSlotException se data o ora di inizio sono nulle o precedenti all'momento corrente
    */
    private void validaDataOraFutura(LocalDate data, LocalTime inizio){
        if(data == null || inizio == null)
            throw new DiemSlotException("Data e ora di inizio sono obbligatorie.");
        
        LocalDate oggi = LocalDate.now(clk);
        LocalTime adesso = LocalTime.now(clk);
        if(data.isBefore(oggi) || (data.isEqual(oggi) && inizio.isBefore(adesso)))
            throw new DiemSlotException("Non è possibile inserire prenotazioni nel passato.");
        
    }
}