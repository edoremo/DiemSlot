package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.util.Objects;
import java.io.Serializable;

/**
 *
 * @author Antoferre917
 */
public final class Aula implements Serializable{
    private String codice; //lavorando sul dipartimento, il nome aula (Es. pt014, A, ...) sarebbe potuto essere l'id. Si é scelto di lavorare cosi per evitare conflitti in caso di espansione dell'app con classi con stesso nome 
    private String nome;
    private String edificio;
    private int piano;
    private int capienza;
    
    public Aula(String codice, String nome, String edificio, int piano, int capienza){
        if (codice == null || codice.trim().isEmpty()) {
            throw new DiemSlotException("Il codice aula non può essere vuoto.");
        }
        if (nome == null || nome.trim().isEmpty()) {
            throw new DiemSlotException("Il nome dell'aula non può essere vuoto.");
        }
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new DiemSlotException("L'edificio dell'aula non può essere vuoto.");
        }
        if (capienza <= 0) {
            throw new DiemSlotException("La capienza deve essere maggiore di zero.");
        }
        
        this.codice = codice.trim();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano; 
        this.capienza = capienza;
    }
    
    public String getCodice(){return this.codice;}
    public String getNome(){return this.nome;}
    public String getEdificio(){return this.edificio;}
    public int getPiano(){return this.piano;}
    public int getCapienza(){return this.capienza;}
    
    public Aula conDati(String nome, String edificio, int piano, int capienza) {
        return new Aula(this.codice, nome, edificio, piano, capienza);
    }
    
    @Override
    public boolean equals(Object o){
        if(this == o){return true;}
        if(o == null || this.getClass() != o.getClass()){return false;}
    
        Aula castedObj = (Aula) o;
        return this.codice.equalsIgnoreCase(castedObj.codice);
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(codice.toLowerCase());
    }
}
