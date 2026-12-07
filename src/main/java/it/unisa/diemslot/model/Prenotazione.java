/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.util.UUID;
import java.time.LocalDate;
import java.time.LocalTime;
import java.io.Serializable;

/**
 * Rappresenta una prenotazione di un'aula effettuata da un docente per una certa attività.
 * <p>
 * La classe è immutabile e serializzabile. Può rappresentare sia una prenotazione singola
 * ({idSerie == null}) sia una singola occorrenza appartenente a una serie ricorrente
 * identificata da {idSerie}. L'ordinamento naturale ({Comparable}) avviene per
 * data, ora di inizio, ora di fine e codice dell'aula.L'uguaglianza ({equals(Object)})
 * è determinata dall'{id}.
 * </p>
 *
 * @author giof05
 */
public class Prenotazione implements Comparable<Prenotazione>, Serializable{
    private UUID id;
    private UUID idSerie;
    private String codiceAula;
    private String nomeAula;
    private String mailDocente;
    private String nomeDocente;
    private String cognomeDocente;
    private TipoAttivita tipoAttivita;
    private String denominazione;
    private LocalDate data;
    private LocalTime oraInizio;
    private LocalTime oraFine;
    
    /**
     * Costruisce una nuova istanza di {Prenotazione} validando e normalizzando
     * tutti i parametri obbligatori.
     *
     * @param id             identificativo univoco della prenotazione (non nullo)
     * @param idSerie        identificativo della serie ricorrente, oppure {@code null} per prenotazione singola
     * @param codiceAula     codice dell'aula prenotata (non nullo e non vuoto)
     * @param nomeAula       nome dell'aula prenotata (non nullo e non vuoto)
     * @param mailDocente    indirizzo e-mail del docente (non nullo e non vuoto)
     * @param nomeDocente    nome del docente (non nullo e non vuoto)
     * @param cognomeDocente cognome del docente (non nullo e non vuoto)
     * @param tipoAttivita   tipologia dell'attività (non nulla)
     * @param denominazione  descrizione dell'attività (non nulla e non vuota)
     * @param data           data della prenotazione (non nulla)
     * @param oraInizio      orario di inizio (non nullo e strettamente precedente a {@code oraFine})
     * @param oraFine        orario di fine (non nullo)
     * @throws DiemSlotException se uno dei parametri obbligatori è nullo/vuoto oppure se {@code oraInizio} non precede {@code oraFine}
     */
    public Prenotazione(UUID id, UUID idSerie, String codiceAula, String nomeAula, String mailDocente, String nomeDocente, String cognomeDocente,TipoAttivita tipoAttivita, String denominazione,LocalDate data, LocalTime oraInizio, LocalTime oraFine){
        if (id == null) {
            throw new DiemSlotException("L'ID della prenotazione non può essere nullo.");
        }
        if (codiceAula == null || codiceAula.trim().isEmpty()) {
            throw new DiemSlotException("Il codice dell'aula è obbligatorio.");
        }
        if (nomeAula == null || nomeAula.trim().isEmpty()) {
            throw new DiemSlotException("Il nome dell'aula è obbligatorio.");
        }
        if (mailDocente == null || mailDocente.trim().isEmpty()) {
            throw new DiemSlotException("La mail del docente è obbligatoria.");
        }
        if (nomeDocente == null || nomeDocente.trim().isEmpty()) {
            throw new DiemSlotException("Il nome del docente è obbligatorio.");
        }
        if (cognomeDocente == null || cognomeDocente.trim().isEmpty()) {
            throw new DiemSlotException("Il cognome del docente è obbligatorio.");
        }
        if (tipoAttivita == null) {
            throw new DiemSlotException("Il tipo di attività è obbligatorio.");
        }
        if (denominazione == null || denominazione.trim().isEmpty()) {
            throw new DiemSlotException("La denominazione dell'attività non può essere vuota.");
        }
        if (data == null) {
            throw new DiemSlotException("La data della prenotazione è obbligatoria.");
        }
        if (oraInizio == null || oraFine == null) {
            throw new DiemSlotException("Gli orari di inizio e fine sono obbligatori.");
        }
        if (!oraInizio.isBefore(oraFine)) {
            throw new DiemSlotException("L'orario di inizio deve essere precedente all'orario di fine.");
        }

        this.id = id;
        this.idSerie = idSerie; // può essere null per prenotazioni singole
        this.codiceAula = codiceAula.trim();
        this.nomeAula = nomeAula.trim();
        this.mailDocente = mailDocente.trim();
        this.nomeDocente = nomeDocente.trim();
        this.cognomeDocente = cognomeDocente.trim();
        this.tipoAttivita = tipoAttivita;
        this.denominazione = denominazione.trim();
        this.data = data;
        this.oraInizio = oraInizio;
        this.oraFine = oraFine;
    }
    
    //GETTER

    /**
     * Restituisce l'identificativo univoco della prenotazione.
     *
     * @return UUID della prenotazione
     */
    public UUID getId(){return this.id;}

    /**
     * Restituisce l'identificativo della serie ricorrente associata, se presente.
     *
     * @return UUID della serie oppure {@code null} se la prenotazione è singola
     */
    public UUID getIdSerie(){return this.idSerie;}

    /**
     * Restituisce il codice identificativo dell'aula prenotata.
     *
     * @return codice dell'aula
     */
    public String getCodiceAula(){return this.codiceAula;}

    /**
     * Restituisce il nome descrittivo dell'aula prenotata.
     *
     * @return nome dell'aula
     */
    public String getNomeAula(){return this.nomeAula;}

    /**
     * Restituisce l'indirizzo e-mail del docente titolare della prenotazione.
     *
     * @return e-mail del docente
     */
    public String getMailDocente(){return this.mailDocente;}

    /**
     * Restituisce il nome del docente titolare della prenotazione.
     *
     * @return nome del docente
     */
    public String getNomeDocente(){return this.nomeDocente;}

    /**
     * Restituisce il cognome del docente titolare della prenotazione.
     *
     * @return cognome del docente
     */
    public String getCognomeDocente(){return this.cognomeDocente;}

    /**
     * Restituisce la tipologia di attività associata alla prenotazione.
     *
     * @return valore di {@link TipoAttivita}
     */
    public TipoAttivita getTipoAttivita(){return this.tipoAttivita;}

    /**
     * Restituisce la denominazione o descrizione dell'attività.
     *
     * @return denominazione dell'attività
     */
    public String getDenominazione(){return this.denominazione;}

    /**
     * Restituisce la data della prenotazione.
     *
     * @return data della prenotazione
     */
    public LocalDate getData(){return this.data;}

    /**
     * Restituisce l'orario di inizio della prenotazione.
     *
     * @return orario di inizio
     */
    public LocalTime getOraInizio(){return this.oraInizio;}

    /**
     * Restituisce l'orario di fine della prenotazione.
     *
     * @return orario di fine
     */
    public LocalTime getOraFine(){return this.oraFine;}
    
     /**
     * Verifica se l'intervallo temporale della prenotazione si sovrappone
     * a una specifica data e fascia oraria. Intervalli consecutivi (es. 09:00-11:00
     * e 11:00-13:00) non sono considerati sovrapposti.
     *
     * @param data   data da verificare
     * @param inizio orario di inizio dell'intervallo da verificare
     * @param fine   orario di fine dell'intervallo da verificare
     * @return {@code true} se la data coincide e le fasce orarie si intersecano, {@code false} altrimenti
     */
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine){
        if (data == null || inizio == null || fine == null || !this.data.equals(data)) {
            return false;
        }
        return this.oraInizio.isBefore(fine) && inizio.isBefore(this.oraFine); // inizio1 < fine2 e inizio2 < fine1 ? vero, sovrappongono
    }
    
    /**
     * Verifica se questa prenotazione si sovrappone temporalmente a un'altra prenotazione.
     *
     * @param altra l'altra istanza di {@link Prenotazione} da confrontare
     * @return {@code true} se {@code altra} non è {@code null} e gli intervalli si sovrappongono, {@code false} altrimenti
     */
    public boolean siSovrapponeA(Prenotazione altra) {
        if (altra == null) {
            return false;
        }
        return siSovrappone(altra.data, altra.oraInizio, altra.oraFine);
    }
    
    /**
     * Verifica se la prenotazione risulta in corso in una determinata data e ora.
     * L'intervallo considerato attivo è semi-aperto {@code [oraInizio, oraFine)}.
     *
     * @param data data da controllare
     * @param ora  orario da controllare
     * @return {@code true} se la prenotazione è attiva nell'istante indicato, {@code false} altrimenti
     */
    public boolean isAttiva(LocalDate data, LocalTime ora) {
        if (data == null || ora == null || !this.data.equals(data)) {
            return false;
        }
        return !ora.isBefore(this.oraInizio) && ora.isBefore(this.oraFine); //in casi normali da true. Es. lez 15-17 ora:16 -> false(16 é prima di 15) and (16 é prima di 17) VERO, ancora attiva
    }
    
    /**
     * Verifica se la prenotazione appartiene alla serie ricorrente identificata da {@code idSerie}.
     *
     * @param idSerie identificativo della serie da verificare
     * @return {@code true} se la prenotazione fa parte della serie specificata, {@code false} altrimenti
     */
    public boolean appartieneASerie(UUID idSerie){
        if(idSerie == null || this.idSerie == null){
            return false;
        }
        
        return this.idSerie.equals(idSerie);
    }
    
    /**
     * Confronta questa prenotazione con un'altra secondo l'ordine cronologico e spaziale:
     * data, ora di inizio, ora di fine e codice aula (case-insensitive).
     *
     * @param altra prenotazione da confrontare
     * @return valore negativo, zero o positivo se questa prenotazione precede, coincide o segue {@code altra}
     * @throws NullPointerException se {@code altra} è {@code null}
     */
    @Override
    public int compareTo(Prenotazione altra) {
        if (altra == null) {
            throw new NullPointerException("Impossibile confrontare con una prenotazione null");
        }
        int cmp = this.data.compareTo(altra.data);
        if (cmp != 0) return cmp;

        cmp = this.oraInizio.compareTo(altra.oraInizio);
        if (cmp != 0) return cmp;

        cmp = this.oraFine.compareTo(altra.oraFine);
        if (cmp != 0) return cmp;

        return this.codiceAula.compareToIgnoreCase(altra.codiceAula);
    }
    
    /**
     * Verifica l'uguaglianza tra due prenotazioni confrontando il loro identificativo univoco {@code id}.
     *
     * @param o oggetto da confrontare
     * @return {@code true} se gli oggetti sono della stessa classe e hanno lo stesso {@code id}, {@code false} altrimenti
     */
    @Override
    public boolean equals(Object o){
        if(this == o){
            return true;
        }
        if(o == null || this.getClass()!= o.getClass()){
            return false;
        }
        Prenotazione altra=(Prenotazione) o;
        return this.id.equals(altra.id);
    }

    /**
     * Restituisce il codice hash della prenotazione calcolato sul suo identificativo univoco {@code id}.
     *
     * @return codice hash dell'istanza
     */
    @Override
    public int hashCode(){
        return this.id.hashCode();
    }
    
}