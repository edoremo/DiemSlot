package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import java.util.Objects;
import java.io.Serializable;



/**
 *  @author Antoferre917
 * Rappresenta un'aula del dipartimento.
 * Contiene le informazioni identificative e strutturali dell'aula,
 * come codice, nome, edificio, piano e capienza.
 *
 * La classe è immutabile dal punto di vista dei dati:
 * le informazioni vengono impostate tramite il costruttore
 * e gli aggiornamenti avvengono creando una nuova istanza.
 *
 * Implementa Serializable per consentire la serializzazione degli oggetti.
 */
public final class Aula implements Serializable {

    // Codice identificativo univoco dell'aula.
    // Si utilizza un codice per evitare conflitti con aule
    // aventi lo stesso nome in edifici o strutture differenti.
    private String codice;

    // Nome descrittivo dell'aula (es. Aula A).
    private String nome;

    // Edificio in cui si trova l'aula.
    private String edificio;

    // Piano dell'edificio in cui è situata l'aula.
    private int piano;

    // Numero massimo di persone che l'aula può ospitare.
    private int capienza;

    /**
     * Costruisce una nuova aula verificando la validità dei dati.
     *
     * @param codice codice identificativo dell'aula
     * @param nome nome dell'aula
     * @param edificio edificio in cui si trova l'aula
     * @param piano piano in cui è situata l'aula
     * @param capienza numero massimo di persone ospitabili
     * @throws DiemSlotException se il codice, il nome o l'edificio
     * sono nulli o vuoti, oppure se la capienza non è positiva
     */
    public Aula(String codice, String nome, String edificio, int piano, int capienza) {

        // Controlla che il codice non sia nullo o vuoto.
        if (codice == null || codice.trim().isEmpty()) {
            throw new DiemSlotException("Il codice aula non può essere vuoto.");
        }

        // Controlla che il nome non sia nullo o vuoto.
        if (nome == null || nome.trim().isEmpty()) {
            throw new DiemSlotException("Il nome dell'aula non può essere vuoto.");
        }

        // Controlla che l'edificio non sia nullo o vuoto.
        if (edificio == null || edificio.trim().isEmpty()) {
            throw new DiemSlotException("L'edificio dell'aula non può essere vuoto.");
        }

        // La capienza deve essere strettamente maggiore di zero.
        if (capienza <= 0) {
            throw new DiemSlotException("La capienza deve essere maggiore di zero.");
        }

        // Assegna i valori eliminando gli spazi iniziali e finali
        // dalle stringhe ricevute.
        this.codice = codice.trim();
        this.nome = nome.trim();
        this.edificio = edificio.trim();
        this.piano = piano;
        this.capienza = capienza;
    }

    /**
     * Restituisce il codice identificativo dell'aula.
     *
     * @return codice dell'aula
     */
    public String getCodice() {
        return this.codice;
    }

    /**
     * Restituisce il nome dell'aula.
     *
     * @return nome dell'aula
     */
    public String getNome() {
        return this.nome;
    }

    /**
     * Restituisce l'edificio in cui si trova l'aula.
     *
     * @return edificio dell'aula
     */
    public String getEdificio() {
        return this.edificio;
    }

    /**
     * Restituisce il piano in cui si trova l'aula.
     *
     * @return piano dell'aula
     */
    public int getPiano() {
        return this.piano;
    }

    /**
     * Restituisce la capienza massima dell'aula.
     *
     * @return numero massimo di persone ospitabili
     */
    public int getCapienza() {
        return this.capienza;
    }

    /**
     * Crea una nuova istanza di Aula con i dati aggiornati,
     * mantenendo invariato il codice identificativo originale.
     *
     * L'oggetto originale non viene modificato.
     *
     * @param nome nuovo nome dell'aula
     * @param edificio nuovo edificio dell'aula
     * @param piano nuovo piano dell'aula
     * @param capienza nuova capienza dell'aula
     * @return nuova istanza di Aula con i dati aggiornati
     */
    public Aula conDati(String nome, String edificio, int piano, int capienza) {
        return new Aula(this.codice, nome, edificio, piano, capienza);
    }

    /**
     * Verifica se due oggetti Aula sono uguali.
     *
     * Due aule sono considerate uguali se possiedono
     * lo stesso codice identificativo, ignorando la differenza
     * tra lettere maiuscole e minuscole.
     *
     * @param o oggetto da confrontare
     * @return true se i codici identificativi coincidono,
     * false altrimenti
     */
    @Override
    public boolean equals(Object o) {

        // Se i due riferimenti sono identici, gli oggetti sono uguali.
        if (this == o) {
            return true;
        }

        // Se l'oggetto è nullo o appartiene a una classe differente,
        // restituisce false.
        if (o == null || this.getClass() != o.getClass()) {
            return false;
        }

        // Effettua il cast e confronta i codici ignorando
        // la differenza tra maiuscole e minuscole.
        Aula castedObj = (Aula) o;
        return this.codice.equalsIgnoreCase(castedObj.codice);
    }

    /**
     * Restituisce il codice hash dell'aula.
     *
     * Il calcolo viene effettuato sul codice identificativo
     * convertito in minuscolo, mantenendo la coerenza
     * con il metodo equals().
     *
     * @return codice hash dell'aula
     */
    @Override
    public int hashCode() {
        return Objects.hash(codice.toLowerCase());
    }
}

