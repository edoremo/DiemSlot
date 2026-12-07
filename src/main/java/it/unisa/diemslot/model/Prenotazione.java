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

/*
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
    public UUID getId(){return this.id;}
    public UUID getIdSerie(){return this.idSerie;}
    public String getCodiceAula(){return this.codiceAula;}
    public String getNomeAula(){return this.nomeAula;}
    public String getMailDocente(){return this.mailDocente;}
    public String getNomeDocente(){return this.nomeDocente;}
    public String getCognomeDocente(){return this.cognomeDocente;}
    public TipoAttivita getTipoAttivita(){return this.tipoAttivita;}
    public String getDenominazione(){return this.denominazione;}
    public LocalDate getData(){return this.data;}
    public LocalTime getOraInizio(){return this.oraInizio;}
    public LocalTime getOraFine(){return this.oraFine;}
    
    public boolean siSovrappone(LocalDate data, LocalTime inizio, LocalTime fine){
        if (data == null || inizio == null || fine == null || !this.data.equals(data)) {
            return false;
        }
        return this.oraInizio.isBefore(fine) && inizio.isBefore(this.oraFine); // inizio1 < fine2 e inizio2 < fine1 ? vero, sovrappongono
    }
    
    public boolean siSovrapponeA(Prenotazione altra) {
        if (altra == null) {
            return false;
        }
        return siSovrappone(altra.data, altra.oraInizio, altra.oraFine);
    }
    
    public boolean isAttiva(LocalDate data, LocalTime ora) {
        if (data == null || ora == null || !this.data.equals(data)) {
            return false;
        }
        return !ora.isBefore(this.oraInizio) && ora.isBefore(this.oraFine); //in casi normali da true. Es. lez 15-17 ora:16 -> false(16 é prima di 15) and (16 é prima di 17) VERO, ancora attiva
    }
    
    public boolean appartieneASerie(UUID idSerie){
        if(idSerie == null || this.idSerie == null){
            return false;
        }
        
        return this.idSerie.equals(idSerie);
    }
    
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

    @Override
    public int hashCode(){
        return this.id.hashCode();
    }
    
}
