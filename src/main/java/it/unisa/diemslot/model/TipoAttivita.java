package it.unisa.diemslot.model;

/**
 * Enumerazione che rappresenta le possibili tipologie di attività associabili
 * a una prenotazione di un'aula.
 * @author karoldemaio
 */
public enum TipoAttivita { 
    LEZIONE, ESAME, SEMINARIO, ALTRO;

    /**
     * Restituisce il riferimento al tipo di attività corrente.
     *
     * @return valore di {@link TipoAttivita}
     */
    public TipoAttivita getEtichetta() {
        return this;
    }
}