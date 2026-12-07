/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package it.unisa.diemslot.model;

/**
 *
 * @author gioja
 */

import it.unisa.diemslot.exception.DiemSlotException;
import java.time.LocalDate;

public final class ConflittoPrenotazione {
    private final LocalDate dataOccorrenza;
    private final Prenotazione prenotazioneEsistente;
    private final boolean conflittoAula;
    private final boolean conflittoDocente;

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

    public LocalDate getDataOccorrenza(){
        return dataOccorrenza;
    }

