/**
     * **********************
     * @author karoldemaio (test gestione, ricerca e disponibilità aule)
     * **********************
     */

    @Test
    // verifica inserimento, modifica, filtri, disponibilità e blocco rimozione aule con prenotazioni attive
    public void testGestioneERicercaAule(){
        gestore.inserisciAula("B", "Aula B", "Edificio E", 1, 95);
        gestore.inserisciAula("L2", "Lab Informatica", "Stecca 7", 0, 40);

        gestore.modificaAula("B", "Aula Magna B", "Edificio E", 1, 150);
        assertEquals("Aula Magna B", gestore.cercaAule("B", null, 100).get(0).getNome());
        assertEquals("B - Aula Magna B", gestore.getAuleFiltro().get("B"));

        // prenotazione futura su B: B non deve risultare disponibile in quella fascia e non può essere rimossa
        gestore.inserisciDocente("ggialli@unisa.it", "Giulio", "Gialli");
        LocalDate domani = LocalDate.of(2026, 6, 11);
        gestore.inserisciPrenotazione("B", "ggialli@unisa.it", TipoAttivita.LEZIONE, "Fisica",
                domani, LocalTime.of(9, 0), LocalTime.of(11, 0));

        List<Aula> disponibili = gestore.cercaAuleDisponibili(domani, LocalTime.of(10, 0), LocalTime.of(12, 0), 30);
        assertEquals(1, disponibili.size());
        assertEquals("L2", disponibili.get(0).getCodice());

        assertTrue(gestore.haPrenotazioniAttiveAula("B"));
        assertThrows(DiemSlotException.class, () -> gestore.rimuoviAula("B"));

        // L2 è libera e può essere rimossa
        gestore.rimuoviAula("L2");
        assertEquals(1, gestore.cercaAule(null, null, null).size());
    }