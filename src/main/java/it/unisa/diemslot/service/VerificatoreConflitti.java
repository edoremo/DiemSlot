package it.unisa.diemslot.service;

import it.unisa.diemslot.exception.DiemSlotException;
import it.unisa.diemslot.model.ConflittoPrenotazione;
import it.unisa.diemslot.model.Prenotazione;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Servizio responsabile della verifica delle sovrapposizioni temporali
 * sulle prenotazioni in archivio per aula e per docente.
 */
public class VerificatoreConflitti {
    
    /**
     * @author karoldemaio
     * @brief Verifica la presenza di conflitti tra prenotazioni candidate ed esistenti.
     *
     * Per ogni prenotazione candidata controlla tutte le prenotazioni già salvate:
     * se due prenotazioni si sovrappongono temporalmente e condividono la stessa aula
     * (confronto case-insensitive sul codice) oppure lo stesso docente (confronto
     * case-insensitive sull'indirizzo e-mail), viene generato e raccolto un oggetto
     * ConflittoPrenotazione.
     *
     * @param esistenti Collezione delle prenotazioni già presenti in archivio.
     * @param candidate Collezione delle nuove prenotazioni da verificare prima dell'inserimento.
     * @return Lista dei conflitti rilevati; restituisce una lista vuota se non vi sono sovrapposizioni.
     * @throws DiemSlotException Se una delle due collezioni è null oppure se candidate contiene un elemento null.
     */
    
    public List<ConflittoPrenotazione> trovaConflitti(Collection<Prenotazione> esistenti,Collection<Prenotazione> candidate) {

        if(esistenti == null || candidate == null){
            throw new DiemSlotException("Le collezioni di prenotazioni non possono essere nulle.");
        }

        List<ConflittoPrenotazione> conflitti = new ArrayList<>();

        for(Prenotazione candidata:candidate){
            if(candidata == null) {
                throw new DiemSlotException("La collezione contiene una prenotazione candidata nulla.");
            }
            for(Prenotazione esistente : esistenti) {
                if(esistente != null && esistente.siSovrapponeA(candidata) ){ 
                    boolean conflittoAula = esistente.getCodiceAula().equalsIgnoreCase(candidata.getCodiceAula());
                    boolean conflittoDocente = esistente.getMailDocente().equalsIgnoreCase(candidata.getMailDocente());

                    if(conflittoAula || conflittoDocente) {
                        conflitti.add(new ConflittoPrenotazione(candidata.getData(), esistente,conflittoAula,conflittoDocente));
                    }
                }
            }
        }
        return conflitti;
    }
}