package it.unisa.diemslot.model;

/**
 * Enumerazione che rappresenta le possibili tipologie di attività associabili
 * a una prenotazione di un'aula.
 * @author karoldemaio
 */
public enum TipoAttivita { 
    /** lezione ordinaria. */
    LEZIONE,
    /** Prova d'esame o appello. */
    ESAME,
    /** Evento di seminario, conferenza o incontro. */
    SEMINARIO,
    /** Altra tipologia. */
    ALTRO;

    /**
     * Restituisce il riferimento al tipo di attività corrente.
     *
     * @return valore di {@link TipoAttivita}
     */
    public TipoAttivita getEtichetta() {
        return this;
    }
}