/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diemslot.model;

/**
 *
 * @author giof05
 */

import it.unisa.diemslot.exception.DiemSlotException;
import java.time.LocalDate;

/**
 * Rappresenta il dettaglio di una sovrapposizione rilevata tra una
 * prenotazione candidata e una prenotazione già presente in archivio.
 */
public final class ConflittoPrenotazione {
    private final LocalDate dataOccorrenza;
    private final Prenotazione prenotazioneEsistente;
    private final boolean conflittoAula;
    private final boolean conflittoDocente;

    /**
    * Costruisce un oggetto che descrive una sovrapposizione rilevata.
    *
    * @param dataOccorrenza        data dell'occorrenza candidata in conflitto
    * @param prenotazioneEsistente prenotazione già registrata che genera il conflitto
    * @param conflittoAula         {@code true} se il conflitto riguarda la stessa aula
    * @param conflittoDocente      {@code true} se il conflitto riguarda lo stesso docente
    */
    public ConflittoPrenotazione(LocalDate dataOccorrenza, Prenotazione prenotazioneEsistente,boolean conflittoAula, boolean conflittoDocente){
        if(dataOccorrenza == null){
            throw new DiemSlotException("La data dell'occorrenza non può essere nulla.");
        }
        if(prenotazioneEsistente == null){
            throw new DiemSlotException("La prenotazione esistente non può essere nulla.");
        }
        if(!conflittoAula && !conflittoDocente){
            throw new DiemSlotException("Un conflitto deve riguardare almeno l'aula o il docente.");
        }
        this.dataOccorrenza = dataOccorrenza;
        this.prenotazioneEsistente = prenotazioneEsistente;
        this.conflittoAula = conflittoAula;
        this.conflittoDocente = conflittoDocente;
    }

    /**
 * Restituisce la data dell'occorrenza candidata su cui si è verificato il conflitto.
 *
 * @return data dell'occorrenza in conflitto
 */
    public LocalDate getDataOccorrenza(){
        return dataOccorrenza;
    }
  /**
     * @brief Restituisce la prenotazione già esistente in conflitto.
     * @return Prenotazione esistente.
     */
    public Prenotazione getPrenotazioneEsistente(){
        return prenotazioneEsistente;
    }
    /**
     * @brief Indica se esiste un conflitto sull'aula.
     * @return True se l'aula è già occupata, false altrimenti.
     */
    public boolean isConflittoAula(){
        return conflittoAula;
    }
    /**
     * @brief Indica se esiste un conflitto sul docente.
     * @return True se il docente è già impegnato, false altrimenti.
     */
    public boolean isConflittoDocente(){
        return conflittoDocente;
    }
    
    /**
    * Restituisce una descrizione testuale leggibile del conflitto rilevato.
    *
    * @return stringa formattata con i dettagli del conflitto
    */
    @Override
    public String toString(){
        String motivo;
        
    if(conflittoAula && conflittoDocente)
        motivo = "Aula e Docente occupati";
    
        else if (conflittoAula) 
            motivo = "Aula occupata";
        
    else
    motivo = "Docente impegnato";
    
    return dataOccorrenza + " | " + motivo + " ("+ prenotazioneEsistente.getCodiceAula() + ", "+ prenotazioneEsistente.getOraInizio() + "-" + prenotazioneEsistente.getOraFine() + ", "+ prenotazioneEsistente.getDenominazione() + ")";
}
}
