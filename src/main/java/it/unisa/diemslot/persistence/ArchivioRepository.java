package it.unisa.diemslot.persistence;
import it.unisa.diemslot.model.Archivio;

/**
 * Interfaccia che definisce il contratto per la persistenza dell'{@link Archivio}.
 * Astrae le operazioni di caricamento e salvataggio dei dati
 * (aule, docenti e prenotazioni) dal supporto di memorizzazione.
 *
 * @author edoremo
 */
public interface ArchivioRepository{
    /**
     * Carica e ricostruisce l'istanza dell'{@link Archivio} dal supporto di persistenza.
     *
     * @return l'istanza di {@link Archivio} caricata oppure un archivio vuoto se non ancora presente
     */
    Archivio carica();

    /**
     * Salva lo stato corrente dell'{@link Archivio}.
     *
     * @param archivio l'istanza di {@link Archivio} da memorizzare
     */
    void salva(Archivio archivio);     
}