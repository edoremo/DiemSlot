package it.unisa.diemslot.model;

/**
 *
 * @author karoldemaio
 */
public enum TipoAttivita { 
    LEZIONE, ESAME, SEMINARIO, ALTRO;

  
    public TipoAttivita getEtichetta() {
        return this; //sistema diagramma che vuole string
    }
}
