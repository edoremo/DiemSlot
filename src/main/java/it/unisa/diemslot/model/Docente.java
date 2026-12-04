package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.util.Objects;
import java.io.Serializable;

/**
 *
 * @author edoremo
 */

public final class Docente implements Serializable {
    private static final String EMAIL_REGEX ="^[A-Za-z0-9_+&-]+(?:\\.[A-Za-z0-9_+&-]+)*@(?:[A-Za-z0-9-]+\\.)*unisa\\.it$";
    private final String mail;
    private final String nome;
    private final String cognome;

    public Docente(String mail, String nome, String cognome) {
        String emailPulita = (mail == null) ? "" : mail.trim();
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
    
  
    public String getMail(){return this.mail;}
    public String getNome(){return this.nome;}
    public String getCognome(){return this.cognome;}
    
    public Docente conNome(String nome, String cognome){
        return new Docente(this.mail, nome, cognome);
    }
    
    @Override
    public boolean equals(Object o){
        if(this == o){return true;}
        
        if(o == null || this.getClass() != o.getClass()){return false;}
        
        Docente castedObj = (Docente) o;
        return this.mail.equalsIgnoreCase(castedObj.mail);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(mail.toLowerCase());
    }
}
