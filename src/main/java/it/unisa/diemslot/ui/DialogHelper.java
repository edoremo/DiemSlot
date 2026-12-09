package it.unisa.diemslot.ui;

import it.unisa.diemslot.exception.ConflittoPrenotazioneException;
import it.unisa.diemslot.model.ConflittoPrenotazione;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextArea;

import java.util.Optional;

/**
 * @author karoldemaio & edoremo
 * Classe di utilità per la visualizzazione di finestre di alert JavaFX
 * (informazioni, errori, conflitti di prenotazione e richieste di conferma).
 */
public final class DialogHelper{

    /**
     * Costruttore privato per impedire l'istanziazione della classe dall'esterno.
     */
    private DialogHelper(){
        // Classe utility non istanziabile
    }

    /**
     * Mostra una finestra di dialogo con titolo e messaggio.
     *
     * @param titolo    titolo della finestra di dialogo
     * @param messaggio testo da visualizzare
     */
    public static void mostraInfo(String titolo, String messaggio){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * Mostra una finestra di dialogo di errore con titolo e messaggio.
     *
     * @param titolo    titolo della finestra di dialogo
     * @param messaggio descrizione dell'errore da visualizzare
     */
    public static void mostraErrore(String titolo, String messaggio){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);
        alert.showAndWait();
    }

    /**
     * Mostra una finestra di avviso contenente l'elenco dettagliato e scorribile
     * di tutti i conflitti di prenotazione rilevati.
     *
     * @param ex eccezione {@link ConflittoPrenotazioneException} contenente la lista dei conflitti
     */
    public static void mostraConflitti(ConflittoPrenotazioneException ex){
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Conflitto di prenotazione");
        alert.setHeaderText("Impossibile completare la prenotazione a causa dei seguenti conflitti:");

        StringBuilder sb = new StringBuilder();
        for(ConflittoPrenotazione c : ex.getConflitti()){
            sb.append("• ").append(c.toString()).append("\n");
        }

        // Usiamo una TextArea prefissata così se i conflitti sono tanti (es. serie) c'è lo scroll
        TextArea area = new TextArea(sb.toString());
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefWidth(460);
        area.setPrefHeight(180);

        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

     /**
      * @author edoremo
     * Mostra una finestra di conferma con pulsanti "Sì" e "No" e attende la risposta dell'utente.
     *
     * @param titolo    titolo della finestra di dialogo
     * @param messaggio domanda o messaggio di conferma da mostrare
     * @return {@code true} se l'utente seleziona "Sì", {@code false} altrimenti
     */
    public static boolean conferma(String titolo, String messaggio){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(titolo);
        alert.setHeaderText(null);
        alert.setContentText(messaggio);

        ButtonType btnSi = new ButtonType("Sì", ButtonBar.ButtonData.YES);
        ButtonType btnNo = new ButtonType("No", ButtonBar.ButtonData.NO);
        alert.getButtonTypes().setAll(btnSi, btnNo);

        Optional<ButtonType> scelta = alert.showAndWait();
        return scelta.isPresent() && scelta.get() == btnSi;
    }

    /**
     * Mostra una finestra di dialogo per scegliere la modalità di eliminazione
     * di una prenotazione appartenente a una serie ricorrente (usa classe enum).
     *
     * @return valore di {@link SceltaCancellazioneSerie} corrispondente all'opzione selezionata dall'utente
     */
    public static SceltaCancellazioneSerie chiediCancellazioneSerie(){
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Elimina prenotazione ricorrente");
        alert.setHeaderText("Questa prenotazione fa parte di una serie ricorrente.");
        alert.setContentText("Cosa vuoi eliminare?");

        ButtonType btnSingola = new ButtonType("Solo questa occorrenza");
        ButtonType btnSerie = new ButtonType("Questa e tutte le successive");
        ButtonType btnAnnulla = new ButtonType("Annulla", ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(btnSingola, btnSerie, btnAnnulla);

        Optional<ButtonType> scelta = alert.showAndWait();
        if(scelta.isPresent())
            if(scelta.get() == btnSingola)
                return SceltaCancellazioneSerie.SOLO_OCCORRENZA; 
            
            else if(scelta.get() == btnSerie)
                return SceltaCancellazioneSerie.OCCORRENZA_e_SUCCESSIVE; 
                
        return SceltaCancellazioneSerie.ANNULLA;
    }
}


