package it.unisa.diemslot.ui;

/**
 * Enumerazione che rappresenta le scelte proposte all'utente durante
 * la cancellazione di una prenotazione che fa parte di una serie ricorrente.
 *
 * @author edo
 */
public enum SceltaCancellazioneSerie {
    
    SOLO_OCCORRENZA, /** singola occorrenza selezionata. */
    OCCORRENZA_e_SUCCESSIVE, /** occorrenza selezionata e tutte quelle successive della stessa serie. */
    ANNULLA;  /** Annulla l'operazione di cancellazione lasciando invariata la serie. */
    
    /**
     * Restituisce il riferimento alla scelta corrente di eliminazione.
     *
     * @return valore corrente di {@link SceltaCancellazioneSerie}
     */
    public SceltaCancellazioneSerie getEtichetta(){
        return this;
    }
}