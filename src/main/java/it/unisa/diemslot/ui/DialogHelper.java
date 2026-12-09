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



