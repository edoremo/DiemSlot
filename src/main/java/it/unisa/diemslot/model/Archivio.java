
package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.Iterator;
import java.io.Serializable;
/**
 * @author Antoferre917
 * Unit test per la classe Aula.
 */
public class Archivio implements Serializable{
    private final Map<String, Aula> aule;
    private final Map<String, Docente> docenti;
    private final List<Prenotazione> prenotazioni;

    public Archivio() {
        this.aule = new LinkedHashMap<>();
        this.docenti = new LinkedHashMap<>();
        this.prenotazioni = new ArrayList<>();
    }

    private Archivio(Map<String, Aula> aule, Map<String, Docente> docenti, List<Prenotazione> prenotazioni){
        this.aule = new LinkedHashMap<>(aule);
        this.docenti = new LinkedHashMap<>(docenti);
        this.prenotazioni = new ArrayList<>(prenotazioni);
    } //costruttore di servizio, serve alla copia

    private static String normalizzaChiave(String chiave){
        return chiave.trim().toLowerCase();
    }

    // --- LETTURA ---

    public List<Aula> getAule(){return Collections.unmodifiableList(new ArrayList<>(aule.values()));} //copia di protezione
    public List<Docente> getDocenti(){return Collections.unmodifiableList(new ArrayList<>(docenti.values()));}
    public List<Prenotazione> getPrenotazioni() {
        List<Prenotazione> ordinate = new ArrayList<>(prenotazioni);
        Collections.sort(ordinate);
        return Collections.unmodifiableList(ordinate);
    }
    
    public Aula trovaAula(String codice){
        if (codice == null || codice.trim().isEmpty()){
            return null;
        }
        return aule.get(normalizzaChiave(codice));
    }

    public Docente trovaDocente(String email){
        if (email == null || email.trim().isEmpty()){
            return null;
        }
        return docenti.get(normalizzaChiave(email));
    }

    public Prenotazione trovaPrenotazione(UUID id){
        if(id == null) {
            return null;
        }

        Iterator<Prenotazione> it = prenotazioni.iterator();
        while(it.hasNext()){
            Prenotazione p = it.next();
            if(p.getId().equals(id)){
                return p;
            }
        }
        return null;
}