package it.unisa.diemslot.ui;

import it.unisa.diemslot.exception.ConflittoPrenotazioneException;
import it.unisa.diemslot.exception.DiemSlotException;
import it.unisa.diemslot.model.Aula;
import it.unisa.diemslot.model.Docente;
import it.unisa.diemslot.model.Prenotazione;
import it.unisa.diemslot.model.TipoAttivita;
import it.unisa.diemslot.service.GestoreArchivio;
import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controller principale di DIEMSlot ({@code MainView.fxml}).
 * <p>
 * Gestisce la navigazione tra le viste (Oggi, Prenotazioni attive, Storico, Docenti e Aule),
 * la configurazione delle tabelle e dei filtri, l'inserimento/modifica/eliminazione delle entità
 * e le chiamate delle operazioni sul {@link GestoreArchivio}.
 * </p>
 *
 * @author antoferre917, karoldemaio, edoremo, giof05
 */
public class MainController{

    /**
     * ******************************************************************
     * @author edoremo (setup controller, tabelle, listener e aggiornamento dati)
     * ******************************************************************
     */

    /** Modalità di visualizzazione attive per la vista delle prenotazioni. enum interna */
    private enum ModalitaPrenotazioni{
        /** Mostra le sole prenotazioni della data odierna. */
        OGGI,
        /** Mostra tutte le prenotazioni attive (non ancora concluse). */
        ATTIVE,
        /** Mostra l'intero archivio storico delle prenotazioni. */
        STORICO
    }

    /**
     * Voce tipizzata per i {@link ComboBox} di filtro e selezione:
     * conserva la chiave reale separata dall'etichetta mostrata a video,
     * evitando errori su codici contenenti {@code " - "}.
     */
    private static final class VoceFiltro{
        private final String chiave;
        private final String etichetta;

        private VoceFiltro(String chiave, String etichetta){
            this.chiave = chiave;
            this.etichetta = etichetta;
        }

        public String getChiave(){
            return chiave;
        }

        @Override
        public String toString(){
            return etichetta;
        }

        @Override
        public boolean equals(Object o){
            if(this == o) return true;
            if(!(o instanceof VoceFiltro)) return false;
            VoceFiltro that = (VoceFiltro) o;
            return chiave.equalsIgnoreCase(that.chiave);
        }

        @Override
        public int hashCode(){
            return chiave.toLowerCase().hashCode();
        }
    }

    private GestoreArchivio gestore;
    /** Modalità corrente selezionata nella sezione prenotazioni. */
    private ModalitaPrenotazioni modalitaCorrente = ModalitaPrenotazioni.OGGI;
    /** Formattatore per la visualizzazione delle date in tabella. */
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Formattatore per la visualizzazione degli orari in tabella. */
    private static final DateTimeFormatter FMT_ORA = DateTimeFormatter.ofPattern("HH:mm");
    /** Formattatore rigoroso per il parsing degli orari inseriti dall'utente (es. 9:30 o 09:30, rifiuta 24:00). */
    private static final DateTimeFormatter FMT_ORA_INPUT =
            DateTimeFormatter.ofPattern("H:mm").withResolverStyle(ResolverStyle.STRICT);

    // --- SIDEBAR ---
    @FXML private Button btnNavOggi;
    @FXML private Button btnNavAttive;
    @FXML private Button btnNavStorico;
    @FXML private Button btnNavDocenti;
    @FXML private Button btnNavAule;
    @FXML private Button btnUndo;
    @FXML private Button btnEsci;

    // --- PANNELLI PRINCIPALI ---
    @FXML private HBox panePrenotazioni;
    @FXML private HBox paneDocenti;
    @FXML private HBox paneAule;

    // --- PRENOTAZIONI ---
    @FXML private Label lblTitoloPrenotazioni;
    @FXML private Button btnAggiungiPren;
    @FXML private Button btnRimuoviPren;
    @FXML private HBox boxFiltriPrenotazioni;
    @FXML private ComboBox<VoceFiltro> cmbFiltroAula;
    @FXML private ComboBox<VoceFiltro> cmbFiltroDocente;
    @FXML private DatePicker dpFiltroData;
    @FXML private TableView<Prenotazione> tblPrenotazioni;
    @FXML private TableColumn<Prenotazione, String> colPrenAula;
    @FXML private TableColumn<Prenotazione, String> colPrenDocente;
    @FXML private TableColumn<Prenotazione, String> colPrenTipo;
    @FXML private TableColumn<Prenotazione, String> colPrenAttivita;
    @FXML private TableColumn<Prenotazione, String> colPrenData;
    @FXML private TableColumn<Prenotazione, String> colPrenInizio;
    @FXML private TableColumn<Prenotazione, String> colPrenFine;

    // --- FORM PER NUOVA PRENOTAZIONE ---
    @FXML private VBox boxNuovaPrenotazione;
    @FXML private ComboBox<VoceFiltro> cmbPrenAula;
    @FXML private ComboBox<VoceFiltro> cmbPrenDocente;
    @FXML private ComboBox<TipoAttivita> cmbPrenTipo;
    @FXML private TextField txtPrenDenominazione;
    @FXML private DatePicker dpPrenData;
    @FXML private TextField txtPrenInizio;
    @FXML private TextField txtPrenFine;
    @FXML private CheckBox chkPrenRicorrente;
    @FXML private DatePicker dpPrenDataFineSerie;

    // --- DOCENTI ---
    @FXML private TextField txtCercaDocente;
    @FXML private Button btnRimuoviDoc;
    @FXML private TableView<Docente> tblDocenti;
    @FXML private TableColumn<Docente, String> colDocEmail;
    @FXML private TableColumn<Docente, String> colDocNome;
    @FXML private TableColumn<Docente, String> colDocCognome;
    @FXML private TextField txtDocEmail;
    @FXML private TextField txtDocNome;
    @FXML private TextField txtDocCognome;

    // --- AULE ---
    @FXML private TextField txtCercaAulaCodice;
    @FXML private TextField txtCercaAulaNome;
    @FXML private TextField txtCapienzaMin;
    @FXML private Button btnRimuoviAula;
    @FXML private DatePicker dpDispData;
    @FXML private TextField txtDispInizio;
    @FXML private TextField txtDispFine;
    @FXML private TableView<Aula> tblAule;
    @FXML private TableColumn<Aula, String> colAulaCodice;
    @FXML private TableColumn<Aula, String> colAulaNome;
    @FXML private TableColumn<Aula, String> colAulaEdificio;
    @FXML private TableColumn<Aula, Integer> colAulaPiano;
    @FXML private TableColumn<Aula, Integer> colAulaCapienza;
    @FXML private TextField txtAulaCodice;
    @FXML private TextField txtAulaNome;
    @FXML private TextField txtAulaEdificio;
    @FXML private TextField txtAulaPiano;
    @FXML private TextField txtAulaCapienza;

    /**
     * Metodo di inizializzazione invocato automaticamente da JavaFX al caricamento dell'FXML.
     */
    @FXML
    public void initialize(){
        configuraTabelle();
        configuraEffettiHover();
        configuraSelezioneTabelle();
        avviaOrologio();
        cmbPrenTipo.setItems(FXCollections.observableArrayList(TipoAttivita.values()));
    }

    /**
     * Associa il {@link GestoreArchivio} al controller, popola i componenti grafici
     * e imposta la vista iniziale su "Oggi".
     *
     * @param gestore istanza del gestore dell'archivio
     */
    public void setGestore(GestoreArchivio gestore) {
        this.gestore = gestore;
        aggiornaTutto();
        onMostraOggi();
    }

    /**
     * Configura le cellValueFactory per le colonne delle tabelle Prenotazioni, Docenti e Aule.
     */
    private void configuraTabelle(){
        // Tabella Prenotazioni
        colPrenAula.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodiceAula() + " (" + c.getValue().getNomeAula() + ")"));
        colPrenDocente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCognomeDocente() + " " + c.getValue().getNomeDocente()));
        colPrenTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipoAttivita().toString()));
        colPrenAttivita.setCellValueFactory(new PropertyValueFactory<>("denominazione"));
        colPrenData.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getData().format(FMT_DATA)));
        colPrenInizio.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOraInizio().format(FMT_ORA)));
        colPrenFine.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOraFine().format(FMT_ORA)));

        // Tabella Docenti
        colDocEmail.setCellValueFactory(new PropertyValueFactory<>("mail"));
        colDocNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colDocCognome.setCellValueFactory(new PropertyValueFactory<>("cognome"));

        // Tabella Aule
        colAulaCodice.setCellValueFactory(new PropertyValueFactory<>("codice"));
        colAulaNome.setCellValueFactory(new PropertyValueFactory<>("nome"));
        colAulaEdificio.setCellValueFactory(new PropertyValueFactory<>("edificio"));
        colAulaPiano.setCellValueFactory(new PropertyValueFactory<>("piano"));
        colAulaCapienza.setCellValueFactory(new PropertyValueFactory<>("capienza"));
    }

    /**
     * Applica il cambio di colore al passaggio del mouse sui pulsanti icona di aggiunta e rimozione.
     */
    private void configuraEffettiHover(){
        applicaHoverIcona(btnAggiungiPren, "#008000"); // +  verde
        applicaHoverIcona(btnRimuoviPren, "#AC193D");  // -  rosso
        applicaHoverIcona(btnRimuoviDoc, "#AC193D");
        applicaHoverIcona(btnRimuoviAula, "#AC193D");
    }

    /**
     * Associa i listener {@code onMouseEntered} e {@code onMouseExited} a un pulsante icona.
     *
     * @param btn         pulsante da configurare
     * @param coloreHover codice colore esadecimale da applicare al passaggio del mouse
     */
    private void applicaHoverIcona(Button btn, String coloreHover){
        if (btn == null) return;
        String base = btn.getStyle();
        btn.setOnMouseEntered(e -> btn.setStyle(base.replace("#222222", coloreHover)));
        btn.setOnMouseExited(e -> btn.setStyle(base));
    }

    /**
     * Collega la selezione delle righe nelle tabelle Docenti e Aule ai rispettivi moduli di modifica,
     * bloccando la modifica dei campi chiave (e-mail e codice aula).
     */
    private void configuraSelezioneTabelle() {
        tblDocenti.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if(sel != null){
                txtDocEmail.setText(sel.getMail());
                txtDocEmail.setEditable(false);
                txtDocNome.setText(sel.getNome());
                txtDocCognome.setText(sel.getCognome());
            }
        });

        tblAule.getSelectionModel().selectedItemProperty().addListener((obs, oldV, sel) -> {
            if(sel != null){
                txtAulaCodice.setText(sel.getCodice());
                txtAulaCodice.setEditable(false);
                txtAulaNome.setText(sel.getNome());
                txtAulaEdificio.setText(sel.getEdificio());
                txtAulaPiano.setText(String.valueOf(sel.getPiano()));
                txtAulaCapienza.setText(String.valueOf(sel.getCapienza()));
            }
        });
    }

    /**
     * Sincronizza lo stato dell'interfaccia grafica con lo stato corrente dell'archivio
     * (pulsante Undo, menu a tendina e tabelle).
     */
    private void aggiornaTutto(){
        if (gestore == null) return;

        btnUndo.setDisable(!gestore.isUndoDisponibile());
        aggiornaTendineAuleEDocenti();
        ricaricaTabellaPrenotazioni();
        onCercaDocenti();
        onCercaAule();
    }

    /**
     * Aggiorna gli elenchi selezionabili nei {@link ComboBox} di filtro e inserimento per aule e docenti,
     * preservando le eventuali selezioni già impostate dall'utente.
     */
    private void aggiornaTendineAuleEDocenti(){
        VoceFiltro selFiltroAula = cmbFiltroAula.getValue();
        VoceFiltro selPrenAula = cmbPrenAula.getValue();
        VoceFiltro selFiltroDoc = cmbFiltroDocente.getValue();
        VoceFiltro selPrenDoc = cmbPrenDocente.getValue();

        List<VoceFiltro> auleAttive = toVociFiltro(gestore.getAuleFiltro());
        List<VoceFiltro> auleTutte = toVociFiltro(gestore.getAuleFiltroCompleto());
        cmbFiltroAula.setItems(FXCollections.observableArrayList(auleTutte));
        cmbPrenAula.setItems(FXCollections.observableArrayList(auleAttive));

        if(selFiltroAula != null && auleTutte.contains(selFiltroAula)){
            cmbFiltroAula.setValue(selFiltroAula);
        }
        if(selPrenAula != null && auleAttive.contains(selPrenAula)){
            cmbPrenAula.setValue(selPrenAula);
        }

        List<VoceFiltro> docAttivi = toVociFiltro(gestore.getDocentiFiltro());
        List<VoceFiltro> docTutti = toVociFiltro(gestore.getDocentiFiltroCompleto());
        cmbFiltroDocente.setItems(FXCollections.observableArrayList(docTutti));
        cmbPrenDocente.setItems(FXCollections.observableArrayList(docAttivi));

        if(selFiltroDoc != null && docTutti.contains(selFiltroDoc)){
            cmbFiltroDocente.setValue(selFiltroDoc);
        }
        if(selPrenDoc != null && docAttivi.contains(selPrenDoc)){
            cmbPrenDocente.setValue(selPrenDoc);
        }
    }

    /**
     * Converte una mappa chiave-descrizione in una lista di {@link VoceFiltro}.
     *
     * @param mappa mappa ordinata chiave -> descrizione
     * @return lista di voci tipizzate per i {@link ComboBox}
     */
    private List<VoceFiltro> toVociFiltro(Map<String, String> mappa){
        return mappa.entrySet().stream()
                .map(e -> new VoceFiltro(e.getKey(), e.getValue()))
                .collect(Collectors.toList());
    }

    /**
     * **********************
     * @author giof05 (visualizzazione, filtri, inserimento ed eliminazione prenotazioni)
     * **********************
     */

    // ***** GESTIONE PRENOTAZIONI 

    /**
     * Ricarica la tabella delle prenotazioni in base alla modalità corrente
     * ({@code OGGI}, {@code ATTIVE} o {@code STORICO}) e ai filtri impostati.
     */
    private void ricaricaTabellaPrenotazioni() {
        if(gestore == null) return;

        if(modalitaCorrente == ModalitaPrenotazioni.OGGI){
            List<Prenotazione> oggi = gestore.elencaPrenotazioni(null, null, LocalDate.now());
            tblPrenotazioni.setItems(FXCollections.observableArrayList(oggi));
            return;
        }

        VoceFiltro aulaSel = cmbFiltroAula.getValue();
        VoceFiltro docSel = cmbFiltroDocente.getValue();
        String codAula = (aulaSel == null) ? null : aulaSel.getChiave();
        String mailDoc = (docSel == null) ? null : docSel.getChiave();
        LocalDate dataFiltro = dpFiltroData.getValue();

        List<Prenotazione> lista = gestore.elencaPrenotazioni(codAula, mailDoc, dataFiltro);

        if (modalitaCorrente == ModalitaPrenotazioni.ATTIVE){
            LocalDate oggi = LocalDate.now();
            LocalTime ora = LocalTime.now();
            lista = lista.stream().filter(p -> p.getData().isAfter(oggi) || (p.getData().isEqual(oggi) && p.getOraFine().isAfter(ora))).collect(Collectors.toList());
        }

        tblPrenotazioni.setItems(FXCollections.observableArrayList(lista));
    }

    /**
     * Applica i filtri selezionati (aula, docente, data) alla tabella delle prenotazioni.
     */
    @FXML
    private void onApplicaFiltriPrenotazioni(){
        ricaricaTabellaPrenotazioni();
    }

    /**
     * Azzera tutti i filtri delle prenotazioni e ricarica l'elenco completo della vista.
     */
    @FXML
    private void onResetFiltriPrenotazioni(){
        cmbFiltroAula.setValue(null);
        cmbFiltroDocente.setValue(null);
        dpFiltroData.setValue(null);

        ricaricaTabellaPrenotazioni();
    }

    /**
     * Apre il pannello laterale per l'inserimento di una nuova prenotazione,
     * preapplicando la data attuale se ci si trova nella vista "Oggi".
     */
    @FXML
    private void onApriFormPrenotazione(){
        if(modalitaCorrente == ModalitaPrenotazioni.OGGI && dpPrenData.getValue() == null) {
            dpPrenData.setValue(LocalDate.now());
        }
        boxNuovaPrenotazione.setVisible(true);
        boxNuovaPrenotazione.setManaged(true);
    }

    /**
     * Chiude il pannello laterale di inserimento prenotazione.
     */
    @FXML
    private void onChiudiFormPrenotazione(){
        boxNuovaPrenotazione.setVisible(false);
        boxNuovaPrenotazione.setManaged(false);
    }

    /**
     * Abilita o disabilita il selettore della data di fine serie in base allo stato
     * della casella di ricorrenza settimanale.
     */
    @FXML
    private void onToggleRicorrente(){
        dpPrenDataFineSerie.setDisable(!chkPrenRicorrente.isSelected());
    }

    /**
     * Legge i dati inseriti nel modulo, valida gli orari e registra una prenotazione singola
     * o una serie ricorrente, gestendo eventuali conflitti o errori di validazione.
     */
    @FXML
    private void onSalvaPrenotazione(){
        try{
            VoceFiltro aulaSel = cmbPrenAula.getValue();
            VoceFiltro docSel = cmbPrenDocente.getValue();
            String codiceAula = (aulaSel == null) ? null : aulaSel.getChiave();
            String mailDoc = (docSel == null) ? null : docSel.getChiave();
            TipoAttivita tipo = cmbPrenTipo.getValue();
            String denominazione = txtPrenDenominazione.getText();
            LocalDate data = dpPrenData.getValue();
            LocalTime inizio = parseOra(txtPrenInizio.getText(), "inizio");
            LocalTime fine = parseOra(txtPrenFine.getText(), "fine");

            if(chkPrenRicorrente.isSelected()) 
                gestore.inserisciPrenotazioneRicorrente(codiceAula, mailDoc, tipo, denominazione, data, dpPrenDataFineSerie.getValue(), inizio, fine);
            
            else 
                gestore.inserisciPrenotazione(codiceAula, mailDoc, tipo, denominazione, data, inizio, fine);
            

            txtPrenDenominazione.clear();
            chkPrenRicorrente.setSelected(false);
            dpPrenDataFineSerie.setDisable(true);
            dpPrenDataFineSerie.setValue(null);
            onChiudiFormPrenotazione();
            aggiornaTutto();
            DialogHelper.mostraInfo("Prenotazione confermata", "La prenotazione è stata registrata correttamente.");
        } 
        catch (ConflittoPrenotazioneException ex){
            DialogHelper.mostraConflitti(ex);
        } 
        catch (DiemSlotException ex) {
            DialogHelper.mostraErrore("Errore prenotazione", ex.getMessage());
        }
    }

    /**
     * Elimina la prenotazione selezionata in tabella, chiedendo conferma o la modalità
     * di cancellazione (singola occorrenza o da occorrenza in poi) in caso di serie ricorrente.
     */
    @FXML
    private void onRimuoviPrenotazione() {
        Prenotazione selezionata = tblPrenotazioni.getSelectionModel().getSelectedItem();
        if (selezionata == null) {
            DialogHelper.mostraErrore("Nessuna selezione", "Seleziona prima una prenotazione dalla tabella.");
            return;
        }

        try{
            if(selezionata.getIdSerie() != null){
                SceltaCancellazioneSerie scelta = DialogHelper.chiediCancellazioneSerie();

                if(scelta == SceltaCancellazioneSerie.SOLO_OCCORRENZA){
                    gestore.cancellaPrenotazione(selezionata.getId());
                } 
                else if (scelta == SceltaCancellazioneSerie.OCCORRENZA_e_SUCCESSIVE){
                    gestore.cancellaSerieDa(selezionata.getId());
                } 
                else{
                    return;
                }
            }
            
            else{
                if(!DialogHelper.conferma("Conferma eliminazione", "Vuoi eliminare la prenotazione selezionata?")) {
                    return;
                }
                gestore.cancellaPrenotazione(selezionata.getId());
            }
            aggiornaTutto();
        } 
        catch (DiemSlotException ex){
            DialogHelper.mostraErrore("Errore eliminazione", ex.getMessage());
        }
    }
    /**
     * **********************
     * @author karoldemaio (navigazione sidebar, transizioni e Undo/uscita)
     * **********************
     */

    // ==================== NAVIGAZIONE SIDEBAR & ANIMAZIONE  ====================

    /**
     * Evidenzia il pulsante attivo nella barra di navigazione laterale (colore sfumato).
     *
     * @param attivo pulsante della sezione corrente
     */
    private void attivaVoceMenu(Button attivo){
        String stileInattivo = "-fx-background-color: transparent; -fx-background-radius: 0; -fx-text-fill: #E2D9F3; -fx-font-family: 'Segoe UI'; -fx-font-size: 15px; -fx-cursor: hand;";
        String stileAttivo = "-fx-background-color: #4617B4; -fx-background-radius: 0; -fx-text-fill: #FFFFFF; -fx-font-family: 'Segoe UI'; -fx-font-size: 15px; -fx-cursor: hand;";

        for(Button b : List.of(btnNavOggi, btnNavAttive, btnNavStorico, btnNavDocenti, btnNavAule)){
            b.setStyle(b == attivo ? stileAttivo : stileInattivo);
        }
    }

    /**
     * Rende visibile il pannello selezionato nascondendo gli altri e applica
     * una transizione animata.
     *
     * @param target nodo da visualizzare nell'area centrale
     */
    private void mostraPannello(Node target){
        for(Node n : List.of(panePrenotazioni, paneDocenti, paneAule)){
            boolean vis = (n == target);
            n.setVisible(vis);
            n.setManaged(vis);
        }

        target.setOpacity(0);
        target.setTranslateX(22);

        FadeTransition fade = new FadeTransition(Duration.millis(200), target);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);

        TranslateTransition slide = new TranslateTransition(Duration.millis(200), target);
        slide.setFromX(22);
        slide.setToX(0);

        new ParallelTransition(fade, slide).play();
    }

    /**
     * Attiva la vista delle prenotazioni odierne nascondendo la barra dei filtri avanzati.
     */
    @FXML
    private void onMostraOggi(){
        modalitaCorrente = ModalitaPrenotazioni.OGGI;
        lblTitoloPrenotazioni.setText("Oggi");
        boxFiltriPrenotazioni.setVisible(false);
        boxFiltriPrenotazioni.setManaged(false);

        attivaVoceMenu(btnNavOggi);
        mostraPannello(panePrenotazioni);
        ricaricaTabellaPrenotazioni();
    }

    /**
     * Attiva la vista delle prenotazioni attive (in corso o future) abilitando i filtri.
     */
    @FXML
    private void onMostraAttive(){
        modalitaCorrente = ModalitaPrenotazioni.ATTIVE;
        lblTitoloPrenotazioni.setText("Prenotazioni attive");
        boxFiltriPrenotazioni.setVisible(true);
        boxFiltriPrenotazioni.setManaged(true);

        attivaVoceMenu(btnNavAttive);
        mostraPannello(panePrenotazioni);
        ricaricaTabellaPrenotazioni();
    }

    /**
     * Attiva la vista dello storico completo delle prenotazioni abilitando i filtri.
     */
    @FXML
    private void onMostraStorico(){
        modalitaCorrente = ModalitaPrenotazioni.STORICO;
        lblTitoloPrenotazioni.setText("Storico");
        boxFiltriPrenotazioni.setVisible(true);
        boxFiltriPrenotazioni.setManaged(true);

        attivaVoceMenu(btnNavStorico);
        mostraPannello(panePrenotazioni);
        ricaricaTabellaPrenotazioni();
    }

    /**
     * Passa alla sezione di gestione dei docenti e aggiorna la tabella.
     */
    @FXML
    private void onMostraDocenti(){
        attivaVoceMenu(btnNavDocenti);
        mostraPannello(paneDocenti);
        onCercaDocenti();
    }

    /**
     * Passa alla sezione di gestione e verifica disponibilità delle aule.
     */
    @FXML
    private void onMostraAule(){
        attivaVoceMenu(btnNavAule);
        mostraPannello(paneAule);
        onCercaAule();
    }

    /**
     * Annulla l'ultima operazione di modifica effettuata sull'archivio (Undo)
     * e aggiorna tutte le viste.
     */
    @FXML
    private void onAnnullaModifica(){
        try{
            gestore.annullaUltimaOperazione();
            aggiornaTutto();
            DialogHelper.mostraInfo("Operazione annullata", "È stato ripristinato lo stato precedente.");
        }
        catch (DiemSlotException e){
            DialogHelper.mostraErrore("Annulla", e.getMessage());
        }
    }

    /**
     * Termina l'app.
     */
    @FXML
    private void onEsci(){
        Platform.exit();
    }
    
    @FXML private Label lblOrologio;
    @FXML private Label lblDataSistema;
    
    /**
     * Sincronizza le etichette di ora e data nella sidebar con l'orologio di sistema,
     * aggiornandole automaticamente ogni secondo.
     */
    private void avviaOrologio() {
        if (lblOrologio == null || lblDataSistema == null) return;

        Runnable aggiorna = () -> {
            ZonedDateTime adesso = ZonedDateTime.now(ZoneId.systemDefault());
            lblOrologio.setText(adesso.format(FMT_ORA));
            lblDataSistema.setText(adesso.format(FMT_DATA));
        };

        aggiorna.run(); // Imposta subito l'ora reale all'apertura della finestra

        Timeline timeline = new Timeline(new KeyFrame(Duration.seconds(1), e -> aggiorna.run()));
        timeline.setCycleCount(Animation.INDEFINITE);
        timeline.play();
    }

    /**
     * ****************************************************************************
     * @author antoferre917: gestione docenti, aule, disponibilità e parsing orari
     * ****************************************************************************
     */

    // GESTIONE DOCENTI

    /**
     * Filtra la tabella dei docenti in base alla chiave digitata.
     */
    @FXML
    private void onCercaDocenti(){
        if (gestore == null) return;

        tblDocenti.setItems(FXCollections.observableArrayList(gestore.cercaDocenti(txtCercaDocente.getText())));
    }

    /**
     * Inserisce un nuovo docente in archivio utilizzando i dati inseriti nella scheda.
     */
    @FXML
    private void onInserisciDocente(){
        try{
            gestore.inserisciDocente(txtDocEmail.getText(), txtDocNome.getText(), txtDocCognome.getText());
            onPulisciFormDocente();
            aggiornaTutto();
            DialogHelper.mostraInfo("Docente aggiunto", "Il docente è stato inserito in archivio.");
        } 
        catch (DiemSlotException e){
            DialogHelper.mostraErrore("Errore inserimento docente", e.getMessage());
        }
    }

    /**
     * Aggiorna nome e cognome del docente selezionato nella scheda.
     */
    @FXML
    private void onModificaDocente(){
        try{
            gestore.modificaDocente(txtDocEmail.getText(), txtDocNome.getText(), txtDocCognome.getText());
            onPulisciFormDocente();
            aggiornaTutto();
            DialogHelper.mostraInfo("Docente aggiornato", "I dati del docente sono stati modificati correttamente.");
        } catch (DiemSlotException e) {
            DialogHelper.mostraErrore("Errore modifica docente!", e.getMessage());
        }
    }

    /**
     * Rimuove il docente selezionato dalla tabella previa conferma dell'utente.
     */
    @FXML
    private void onEliminaDocente(){
        Docente sel = tblDocenti.getSelectionModel().getSelectedItem();
        if (sel == null) {
            DialogHelper.mostraErrore("X Nessuna selezione", "Seleziona un docente dalla tabella.");
            return;
        }
        if (!DialogHelper.conferma("Conferma eliminazione", "Vuoi rimuovere il docente " + sel.getMail() + "?")) {
            return;
        }
        try {
            gestore.rimuoviDocente(sel.getMail());
            onPulisciFormDocente();
            aggiornaTutto();
        } catch (DiemSlotException e){
            DialogHelper.mostraErrore("Impossibile eliminare", e.getMessage());
        }
    }

    /**
     * Azzera la selezione della tabella docenti e ripulisce i campi del modulo.
     */
    @FXML
    private void onPulisciFormDocente(){
        tblDocenti.getSelectionModel().clearSelection();
        txtDocEmail.clear();
        txtDocEmail.setEditable(true);
        txtDocNome.clear();
        txtDocCognome.clear();
    }

    // ==================== GESTIONE AULE ====================

    /**
     * Filtra dinamicamente la tabella delle aule per codice, nome e capienza minima.
     */
    @FXML
    private void onCercaAule(){
        if(gestore == null) return;
        try{
            Integer capMin = null;
            String capTxt = txtCapienzaMin.getText();

            if (capTxt != null && !capTxt.trim().isEmpty()) 
                capMin = Integer.parseInt(capTxt.trim());
            
            tblAule.setItems(FXCollections.observableArrayList(
                    gestore.cercaAule(txtCercaAulaCodice.getText(), txtCercaAulaNome.getText(), capMin)));
        } catch (NumberFormatException e){
            DialogHelper.mostraErrore("Capienza non valida", "Inserisci un numero intero per la capienza minima.");
        } catch (DiemSlotException e){
            DialogHelper.mostraErrore("Filtro aule non valido", e.getMessage());
        }
    }

    /**
     * Mostra nella tabella delle aule solo quelle libere nella data,
     * fascia oraria e capienza minima inserite.
     */
    @FXML
    private void onCercaAuleDisponibili(){
        try{
            LocalDate data = dpDispData.getValue();
            LocalTime inizio = parseOra(txtDispInizio.getText(), "inizio");
            LocalTime fine = parseOra(txtDispFine.getText(), "fine");

            Integer capMin = null;
            String capTxt = txtCapienzaMin.getText();
            if (capTxt != null && !capTxt.trim().isEmpty()) 
                capMin = Integer.parseInt(capTxt.trim());
            

            List<Aula> libere = gestore.cercaAuleDisponibili(data, inizio, fine, capMin);
            tblAule.setItems(FXCollections.observableArrayList(libere));

        }catch (NumberFormatException ex) {
            DialogHelper.mostraErrore("Capienza non valida", "Inserisci un numero intero per la capienza minima.");
        
        }catch (DiemSlotException ex) {
            DialogHelper.mostraErrore("Verifica disponibilità", ex.getMessage());
        }
    }

    /**
     * Inserisce una nuova aula in archivio validando i valori di piano e capienza.
     */
    @FXML
    private void onInserisciAula(){
        try{
            int piano = Integer.parseInt(txtAulaPiano.getText().trim());
            int capienza = Integer.parseInt(txtAulaCapienza.getText().trim());
            gestore.inserisciAula(txtAulaCodice.getText(), txtAulaNome.getText(), txtAulaEdificio.getText(), piano, capienza);
            onPulisciFormAula();
            aggiornaTutto();
            DialogHelper.mostraInfo("Aula aggiunta", "L'aula è stata inserita in archivio.");
        }catch (NumberFormatException e) {
            DialogHelper.mostraErrore("Valore numerico non valido", "Piano e capienza devono essere numeri interi.");
        }catch (DiemSlotException e) {
            DialogHelper.mostraErrore("Errore inserimento aula", e.getMessage());
        }
    }

    /**
     * Aggiorna i dati dell'aula selezionata validando i valori numerici di piano e capienza.
     */
    @FXML
    private void onModificaAula(){
        try{
            int piano = Integer.parseInt(txtAulaPiano.getText().trim());
            int capienza = Integer.parseInt(txtAulaCapienza.getText().trim());
            gestore.modificaAula(txtAulaCodice.getText(), txtAulaNome.getText(), txtAulaEdificio.getText(), piano, capienza);
            onPulisciFormAula();
            aggiornaTutto();
            DialogHelper.mostraInfo("Aula aggiornata", "I dati dell'aula sono stati modificati.");
        }catch (NumberFormatException e) {
            DialogHelper.mostraErrore("Valore numerico non valido", "Piano e capienza devono essere numeri interi.");
        }catch (DiemSlotException e) {
            DialogHelper.mostraErrore("Errore modifica aula", e.getMessage());
        }
    }

    /**
     * Rimuove l'aula selezionata dalla tabella previa conferma dell'utente.
     */
    @FXML
    private void onEliminaAula(){
        Aula sel = tblAule.getSelectionModel().getSelectedItem();
        if(sel == null) {
            DialogHelper.mostraErrore("Nessuna selezione", "Seleziona un'aula dalla tabella.");
            return;
        }
        if(!DialogHelper.conferma("Conferma eliminazione", "Vuoi rimuovere l'aula " + sel.getCodice() + "?")) {
            return;
        }
        try{
            gestore.rimuoviAula(sel.getCodice());
            onPulisciFormAula();
            aggiornaTutto();
        }
        catch (DiemSlotException ex) {
            DialogHelper.mostraErrore("Impossibile eliminare", ex.getMessage());
        }
    }

    /**
     * Azzera la selezione della tabella aule e ripulisce tutti i campi della scheda riabilitando il codice.
     */
    @FXML
    private void onPulisciFormAula(){
        tblAule.getSelectionModel().clearSelection();
        txtAulaCodice.clear();
        txtAulaCodice.setEditable(true);
        txtAulaNome.clear();
        txtAulaEdificio.clear();
        txtAulaPiano.clear();
        txtAulaCapienza.clear();
    }

    /**
     * Converte una stringa in formato {@code H:mm} o {@code HH:mm} in un oggetto {@link LocalTime}
     * con controllo rigoroso ({@link ResolverStyle#STRICT}), rifiutando valori fuori intervallo come {@code 24:00}.
     *
     * @param testo     stringa inserita dall'utente
     * @param etichetta descrizione del campo ("inizio" o "fine") usata nei messaggi d'errore
     * @return oggetto {@link LocalTime} corrispondente
     * @throws DiemSlotException se la stringa è vuota, malformata o fuori dall'intervallo {@code 00:00 - 23:59}
     */
    private LocalTime parseOra(String testo, String etichetta){
        if(testo == null || testo.trim().isEmpty()) {
            throw new DiemSlotException("Inserisci l'ora di " + etichetta + " (formato HH:mm - es. 09:30).");
        }
        String trimmed = testo.trim();
        if(!trimmed.matches("^\\d{1,2}:[0-5]\\d$")){
            throw new DiemSlotException("Formato ora di " + etichetta + " non valido (usa HH:mm, es. 09:30).");
        }
        try{
            return LocalTime.parse(trimmed, FMT_ORA_INPUT);
        }catch (DateTimeParseException ex) {
            throw new DiemSlotException("Ora di " + etichetta + " fuori intervallo (ammesso 00:00 - 23:59).");
        }
    }
}