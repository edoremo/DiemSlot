package it.unisa.diemslot.ui;

/**
 * Enumerazione che rappresenta le scelte proposte all'utente durante
 * la cancellazione di una prenotazione che fa parte di una serie ricorrente.
 *
 * @author edo
 */
public enum SceltaCancellazioneSerie{
     /** singola occorrenza selezionata. */
    SOLO_OCCORRENZA,
    /** occorrenza selezionata e tutte quelle successive della stessa serie. */
    OCCORRENZA_e_SUCCESSIVE, 
    /** Annulla l'operazione di cancellazione lasciando invariata la serie. */
    ANNULLA;  
    
    /**
     * Restituisce il riferimento alla scelta corrente di eliminazione.
     *
     * @return valore corrente di {@link SceltaCancellazioneSerie}
     */
    public SceltaCancellazioneSerie getEtichetta(){
        return this;
    }
}