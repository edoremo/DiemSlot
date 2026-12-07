package it.unisa.diemslot.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * @author karoldemaio
 * Test unitari per l'enum TipoAttivita.
 */
public class TipoAttivitaTest {

    /**
     * Verifica che siano presenti tutti i valori previsti
     * nell'enum TipoAttivita.
     */
    @Test
    public void testValoriEnum() {
        // Recupera tutti i valori definiti nell'enum.
        TipoAttivita[] valori = TipoAttivita.values();

        // Verifica che il numero dei valori sia corretto.
        assertEquals(4, valori.length);

        // Verifica che siano presenti tutti i valori previsti.
        assertArrayEquals(
                new TipoAttivita[]{
                    TipoAttivita.LEZIONE,
                    TipoAttivita.ESAME,
                    TipoAttivita.SEMINARIO,
                    TipoAttivita.ALTRO
                },
                valori
        );
    }

    /**
     * Verifica che il metodo getEtichetta()
     * restituisca correttamente il valore LEZIONE.
     */
    @Test
    public void testGetEtichettaLezione() {
        // Verifica che l'etichetta corrisponda al valore LEZIONE.
        assertEquals(TipoAttivita.LEZIONE,
                TipoAttivita.LEZIONE.getEtichetta());
    }

    /**
     * Verifica che il metodo getEtichetta()
     * restituisca correttamente il valore ESAME.
     */
    @Test
    public void testGetEtichettaEsame() {
        // Verifica che l'etichetta corrisponda al valore ESAME.
        assertEquals(TipoAttivita.ESAME,
                TipoAttivita.ESAME.getEtichetta());
    }

    /**
     * Verifica che il metodo getEtichetta()
     * restituisca correttamente il valore SEMINARIO.
     */
    @Test
    public void testGetEtichettaSeminario() {
        // Verifica che l'etichetta corrisponda al valore SEMINARIO.
        assertEquals(TipoAttivita.SEMINARIO,
                TipoAttivita.SEMINARIO.getEtichetta());
    }

    /**
     * Verifica che il metodo getEtichetta()
     * restituisca correttamente il valore ALTRO.
     */
    @Test
    public void testGetEtichettaAltro() {
        // Verifica che l'etichetta corrisponda al valore ALTRO.
        assertEquals(TipoAttivita.ALTRO,
                TipoAttivita.ALTRO.getEtichetta());
    }

    /**
     * Verifica che il metodo valueOf()
     * restituisca il valore corretto a partire dal nome.
     */
    @Test
    public void testValueOf() {
        // Verifica la conversione delle stringhe nei rispettivi valori.
        assertEquals(TipoAttivita.LEZIONE,
                TipoAttivita.valueOf("LEZIONE"));

        assertEquals(TipoAttivita.ESAME,
                TipoAttivita.valueOf("ESAME"));

        assertEquals(TipoAttivita.SEMINARIO,
                TipoAttivita.valueOf("SEMINARIO"));

        assertEquals(TipoAttivita.ALTRO,
                TipoAttivita.valueOf("ALTRO"));
    }
}