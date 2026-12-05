package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 *
 * @author edoremo
 */

/**
 * Unit test per la classe Docente (pkg Model).
 */
public class DocenteTest{
    @Test
    //verifica che il trimming abbia effetto desiderato -> spazi non intaccano il valore della stringa: " ciao  " == "ciao"
    public void testCostruttoreValidoETrim(){
        Docente docente = new Docente("  lrusso@unisa.it ", "  Luca  ", "Russo  ");

        assertEquals("lrusso@unisa.it", docente.getMail());
        assertEquals("Luca", docente.getNome());
        assertEquals("Russo", docente.getCognome());
    }

    @Test
    // controllo regex mail (validitá dei punti non confusi con sottodominio)
    public void testCostruttoreEmailConSottodominioEPuntoValida(){
        Docente d1 = new Docente("mario.rossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("m.rossi@docenti.unisa.it", "Mario", "Rossi");
       
        assertEquals("mario.rossi@unisa.it", d1.getMail());
        assertEquals("m.rossi@docenti.unisa.it", d2.getMail());
    }

    @Test
    // mail mal formattata o nulla/vuota deve sollevare eccezione
    public void testCostruttoreEmailNonValida(){
        assertThrows(DiemSlotException.class, () -> {new Docente(null, "Marco", "Verdi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("   ", "Marco", "Verdi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("mverdi@gmail.com", "Marco", "Verdi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("mverdi@unisa.com", "Marco", "Verdi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("@unisa.it", "Marco", "Verdi");});
    }

    @Test
    // nome mal formattato o nullo/vuoto deve sollevare eccezione
    public void testCostruttoreNomeNonValido() {
        assertThrows(DiemSlotException.class, () -> {new Docente("mgialli@unisa.it", null, "Gialli");});
        assertThrows(DiemSlotException.class, () -> {new Docente("mgialli@unisa.it", "   ", "Gialli");});
    }

    @Test
     // cognome mal formattato o nullo/vuoto deve sollevare eccezione
    public void testCostruttoreCognomeNonValido() {
        assertThrows(DiemSlotException.class, () -> {new Docente("srossi@unisa.it", "Simone", null);});
        assertThrows(DiemSlotException.class, () -> {new Docente("srossi@unisa.it", "Simone", "");});
    }

    @Test
    //verifica che in caso di aggiornamento dati anagrafici docente (nome, cognome), la chiave (mail) resti intoccata
    public void testConNomeMantieneMail(){
        Docente originale = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        Docente aggiornato = originale.conNome("Luigi", "Verdi");

        assertEquals("mrossi@unisa.it", aggiornato.getMail());
        assertEquals("Luigi", aggiornato.getNome());
        assertEquals("Verdi", aggiornato.getCognome());

        // Verifica che l'istanza originale non é stata alterata
        assertEquals("Mario", originale.getNome());
        assertEquals("Rossi", originale.getCognome());
    }

    @Test
    public void testEqualsEHashCodeCaseInsensitive(){
        Docente d1 = new Docente("mrossi@unisa.it", "Mario", "Rossi");
        Docente d2 = new Docente("MROSSI@UNISA.IT", "Altro", "Cognome");
        Docente d3 = new Docente("lverdi@unisa.it", "Mario", "Rossi");

        assertEquals(d1, d1); // verifica di riflessibilitá, oggetto x deve essere uguale a se stesso
        assertEquals(d1, d2); //corrispondenza case-insensitive. Due oggetti con la stessa mail sono considerati lo stesso docente
        assertEquals(d1.hashCode(), d2.hashCode()); //coerenza hashcode, se la equals dá true, la hashcode di conseguenza true
        assertNotEquals(d1, d3); //verifica disuguaglianza
        assertNotEquals(d1, null); //confronto deve restituire false secondo la equals, no eccezione Null
        assertNotEquals(d1, "mrossi@unisa.it"); //confronto deve restituire false secondo la equals, no eccezione Cast
    }
}