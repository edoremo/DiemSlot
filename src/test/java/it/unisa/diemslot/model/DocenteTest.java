package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test per la classe {@link Docente}.
 */
public class DocenteTest {
    @Test
    public void testCostruttoreValidoETrim(){
        Docente docente = new Docente("  mrossi@unisa.it  ", "  Mario  ", "  Rossi  ");

        assertEquals("mrossi@unisa.it", docente.getMail());
        assertEquals("Mario", docente.getNome());
        assertEquals("Rossi", docente.getCognome());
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
        assertThrows(DiemSlotException.class, () -> {new Docente(null, "Mario", "Rossi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("   ", "Mario", "Rossi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("mrossi@gmail.com", "Mario", "Rossi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("mrossi@unisa.com", "Mario", "Rossi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("@unisa.it", "Mario", "Rossi");});
    }

    @Test
    // nome mal formattato o nullo/vuoto deve sollevare eccezione
    public void testCostruttoreNomeNonValido() {
        assertThrows(DiemSlotException.class, () -> {new Docente("mrossi@unisa.it", null, "Rossi");});
        assertThrows(DiemSlotException.class, () -> {new Docente("mrossi@unisa.it", "   ", "Rossi");});
    }

    @Test
     // cognome mal formattato o nullo/vuoto deve sollevare eccezione
    public void testCostruttoreCognomeNonValido() {
        assertThrows(DiemSlotException.class, () -> {new Docente("mrossi@unisa.it", "Mario", null);});
        assertThrows(DiemSlotException.class, () -> {new Docente("mrossi@unisa.it", "Mario", "");});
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

        assertEquals(d1, d1); // verifica di riflessibilitá, un oggetto deve essere uguale a se stesso
        assertEquals(d1, d2); //corrispondenza case-insensitive. Due oggetti con la stessa mail sono considerati lo stesso docente
        assertEquals(d1.hashCode(), d2.hashCode()); //coerenza hashcode, la equals dá true, la hashcode di conseguenza true
        assertNotEquals(d1, d3); //verifica disuguaglianza
        assertNotEquals(d1, null); //confronto deve restituire false secondo la equals, no eccezione Null
        assertNotEquals(d1, "mrossi@unisa.it"); //confronto deve restituire false secondo la equals, no eccezione Cast
    }
}