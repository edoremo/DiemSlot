package it.unisa.diemslot.persistence;
import it.unisa.diemslot.model.Archivio;

/**
 *
 * @author edoremo
 */
public interface ArchivioRepository{
    Archivio carica();
    void salva(Archivio archivio);     
}
