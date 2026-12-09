package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.util.Objects;
import java.io.Serializable;

/**
 * Rappresenta un docente collegato alla prenotazione di un'aula.
 * La classe è immutabile e serializzabile. L'id di un docente è determinato
 * dal suo indirizzo e-mail istituzionale (confrontato case-insensitive).
 * 
 *
 * @author edoremo
 */

public final class Docente implements Serializable{
    /** Espressione per validare l'indirizzo e-mail (@unisa.it o sottodomini). */
    private static final String EMAIL_REGEX ="^[A-Za-z0-9_+&-]+(?:\\.[A-Za-z0-9_+&-]+)*@(?:[A-Za-z0-9-]+\\.)*unisa\\.it$";
    private final String mail;
    private final String nome;
    private final String cognome;

    /**
     * Costruisce una nuova istanza di Docente validando e normalizzando i dati anagrafici.
     *
     * @param mail    indirizzo e-mail istituzionale (deve appartenere al dominio {unisa.it})
     * @param nome    nome del docente (non nullo e non vuoto)
     * @param cognome cognome del docente (non nullo e non vuoto)
     * @throws DiemSlotException se l'indirizzo e-mail non rispetta il formato oppure se nome o cognome sono nulli o composti da soli spazi
     */
    public Docente(String mail, String nome, String cognome){
        String emailPulita = (mail == null) ? "" : mail.trim().toLowerCase();
        if (!emailPulita.matches(EMAIL_REGEX)) {
            throw new DiemSlotException("Formato e-mail istituzionale non valido (es. xxxx@unisa.it).");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new DiemSlotException("Il nome del docente non può essere vuoto.");
        }
        if (cognome == null || cognome.trim().isEmpty()) {
            throw new DiemSlotException("Il cognome del docente non può essere vuoto.");
        }

        this.mail = emailPulita;
        this.nome = nome.trim();
        this.cognome = cognome.trim();
    }
    
  
    /**
     * Restituisce l'indirizzo e-mail del docente.
     *
     * @return e-mail del docente
     */
    public String getMail(){return this.mail;}

    /**
     * Restituisce il nome del docente.
     *
     * @return nome del docente
     */
    public String getNome(){return this.nome;}

    /**
     * Restituisce il cognome del docente.
     *
     * @return cognome del docente
     */
    public String getCognome(){return this.cognome;}
    
    /**
     * Restituisce una nuova istanza di {Docente} con nome e cognome aggiornati,
     * mantenendo invariato l'indirizzo e-mail originale.
     *
     * @param nome    nuovo nome del docente
     * @param cognome nuovo cognome del docente
     * @return nuova istanza di Docente con i dati aggiornati
     * @throws DiemSlotException se il nuovo nome o il nuovo cognome sono nulli o vuoti
     */
    public Docente conNome(String nome, String cognome){
        return new Docente(this.mail, nome, cognome);
    }
    
    /**
     * Confronta questo docente con un altro oggetto per verificarne l'uguaglianza.
     * Due docenti sono considerati uguali se hanno lo stesso indirizzo e-mail
     * (ignorando la distinzione tra maiuscole e minuscole).
     *
     * @param o oggetto da confrontare con l'istanza corrente
     * @return {@code true} se gli oggetti rappresentano lo stesso docente, {@code false} altrimenti
     */
    @Override
    public boolean equals(Object o){
        if(this == o){return true;}
        
        if(o == null || this.getClass() != o.getClass()){return false;}
        
        Docente castedObj = (Docente) o;
        return this.mail.equalsIgnoreCase(castedObj.mail);
    }
    
    /**
     * Calcola il codice hash del docente basandosi sull'indirizzo e-mail in minuscolo,
     * coerentemente con {@link #equals(Object)}.
     *
     * @return valore hash dell'istanza
     */
    @Override
    public int hashCode(){
        return Objects.hash(mail.toLowerCase());
    }
}