
package it.unisa.diemslot.model;

import it.unisa.diemslot.exception.DiemSlotException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * @author Antoferre917
 * Unit test per la classe Aula.
 */
public class AulaTest {

    @Test
    // Verifica che il costruttore assegni correttamente
    // tutti gli attributi e che i getter restituiscano i valori corretti.
    public void testCostruttoreValido() {
        Aula aula = new Aula("PT014", "Aula A", "E1", 0, 100);

        assertEquals("PT014", aula.getCodice());
        assertEquals("Aula A", aula.getNome());
        assertEquals("E1", aula.getEdificio());
        assertEquals(0, aula.getPiano());
        assertEquals(100, aula.getCapienza());
    }

    @Test
    // Verifica che il codice dell'aula non possa essere nullo,
    // vuoto oppure composto solamente da spazi.
    public void testCodiceNonValido() {
        assertThrows(DiemSlotException.class, () ->
            new Aula("", "Aula A", "E1", 0, 100));

        assertThrows(DiemSlotException.class, () ->
            new Aula(null, "Aula A", "E1", 0, 100));

        assertThrows(DiemSlotException.class, () ->
            new Aula("   ", "Aula A", "E1", 0, 100));
    }

    @Test
    // Verifica che il nome dell'aula non possa essere nullo,
    // vuoto oppure composto solamente da spazi.
    public void testNomeNonValido() {
        assertThrows(DiemSlotException.class, () ->
            new Aula("PT014", "", "E1", 0, 100));

        assertThrows(DiemSlotException.class, () ->
            new Aula("PT014", null, "E1", 0, 100));

        assertThrows(DiemSlotException.class, () ->
            new Aula("PT014", "   ", "E1", 0, 100));
    }

    @Test
    // Verifica che l'edificio non possa essere nullo,
    // vuoto oppure composto solamente da spazi.
    public void testEdificioNonValido() {
        assertThrows(DiemSlotException.class, () ->
            new Aula("PT014", "Aula A", "", 0, 100));

        assertThrows(DiemSlotException.class, () ->
            new Aula("PT014", "Aula A", null, 0, 100));

        assertThrows(DiemSlotException.class, () ->
            new Aula("PT014", "Aula A", "   ", 0, 100));
    }

    @Test
    // Verifica che la capienza dell'aula sia sempre
    // maggiore di zero.
    public void testCapienzaNonValida() {
        assertThrows(DiemSlotException.class, () ->
            new Aula("PT014", "Aula A", "E1", 0, 0));

        assertThrows(DiemSlotException.class, () ->
            new Aula("PT014", "Aula A", "E1", 0, -10));
    }

    @Test
    // Verifica che il costruttore elimini gli spazi
    // iniziali e finali da codice, nome ed edificio.
    public void testTrim() {
        Aula aula = new Aula(" PT014 ", " Aula A ", " E1 ", 0, 100);

        assertEquals("PT014", aula.getCodice());
        assertEquals("Aula A", aula.getNome());
        assertEquals("E1", aula.getEdificio());
    }

    @Test
    // Verifica che due aule con lo stesso codice
    // siano considerate uguali anche se cambia
    // la combinazione di lettere maiuscole e minuscole.
    public void testEqualsCaseInsensitive() {
        Aula aula1 = new Aula("PT014", "Aula A", "E1", 0, 100);
        Aula aula2 = new Aula("pt014", "Aula B", "E2", 1, 80);
        Aula aula3 = new Aula("PT015", "Aula C", "E1", 0, 80);

        assertEquals(aula1, aula1); // Verifica la riflessività.
        assertEquals(aula1, aula2); // Stesso codice, quindi stessa aula.
        assertNotEquals(aula1, aula3); // Codici differenti.
        assertNotEquals(aula1, null); // Confronto con null.
        assertNotEquals(aula1, "PT014"); // Confronto con un tipo diverso.
    }

    @Test
    // Verifica che oggetti considerati uguali
    // abbiano necessariamente lo stesso hashCode.
    public void testHashCode() {
        Aula aula1 = new Aula("PT014", "Aula A", "E1", 0, 100);
        Aula aula2 = new Aula("pt014", "Aula B", "E2", 1, 80);

        assertEquals(aula1.hashCode(), aula2.hashCode());
    }

    @Test
    // Verifica che il metodo conDati() permetta di creare
    // una nuova aula mantenendo invariato il codice originale.
    public void testConDatiMantieneCodice() {
        Aula originale = new Aula("PT014", "Aula A", "E1", 0, 100);

        Aula aggiornata = originale.conDati("Aula B", "E2", 1, 80);

        assertEquals("PT014", aggiornata.getCodice());
        assertEquals("Aula B", aggiornata.getNome());
        assertEquals("E2", aggiornata.getEdificio());
        assertEquals(1, aggiornata.getPiano());
        assertEquals(80, aggiornata.getCapienza());

        // Verifica che l'oggetto originale non sia stato modificato.
        assertEquals("Aula A", originale.getNome());
        assertEquals("E1", originale.getEdificio());
        assertEquals(0, originale.getPiano());
        assertEquals(100, originale.getCapienza());
    }
}

