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

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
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
 * @author antoferre917, karoldemaio, edoremo, giof05, 
 */
public class MainController{

    /**
     * ******************************************************************
     * @author edoremo (setup controller, tabelle, listener e aggiornamento dati)
     * ******************************************************************
     */

    /** Modalità di visualizzazione attive per la vista delle prenotazioni. enum interna */
    private enum ModalitaPrenotazioni{
        OGGI, ATTIVE, STORICO
    }

    private GestoreArchivio gestore;
    /** Modalità corrente selezionata nella sezione prenotazioni. */
    private ModalitaPrenotazioni modalitaCorrente = ModalitaPrenotazioni.OGGI;
    /** Formattatore per la visualizzazione delle date in tabella. */
    private static final DateTimeFormatter FMT_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    /** Formattatore per la visualizzazione e il parsing degli orari. */
    private static final DateTimeFormatter FMT_ORA = DateTimeFormatter.ofPattern("HH:mm");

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
    @FXML private ComboBox<String> cmbFiltroAula;
    @FXML private ComboBox<String> cmbFiltroDocente;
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
    @FXML private ComboBox<String> cmbPrenAula;
    @FXML private ComboBox<String> cmbPrenDocente;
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
     * Metodo di inizializzazione invocato automaticamente da JavaFX al caricamento dell'FXML
     */
    @FXML
    public void initialize(){
        configuraTabelle();
        configuraEffettiHover();
        configuraSelezioneTabelle();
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
     * Aggiorna gli elenchi selezionabili nei {@link ComboBox} di filtro e inserimento per aule e docenti.
     */
    private void aggiornaTendineAuleEDocenti(){
        Map<String, String> auleMap = gestore.getAuleFiltro();
        List<String> vociAule = auleMap.values().stream().collect(Collectors.toList());
        cmbFiltroAula.setItems(FXCollections.observableArrayList(vociAule));
        cmbPrenAula.setItems(FXCollections.observableArrayList(vociAule));

        Map<String, String> docMap = gestore.getDocentiFiltro();
        List<String> vociDoc = docMap.values().stream().collect(Collectors.toList());
        cmbFiltroDocente.setItems(FXCollections.observableArrayList(vociDoc));
        cmbPrenDocente.setItems(FXCollections.observableArrayList(vociDoc));
    }

    /**
     * Estrae la chiave identificativa (codice aula o e-mail docente) da una voce formattata
     * {@code "<chiave> - <descrizione>"} selezionata in un {@link ComboBox}.
     *
     * @param selezione stringa selezionata nella tendina
     * @return chiave estratta oppure {@code null} se la selezione non è valida
     */
    private String estraiChiaveDaCombo(String selezione) {
        if(selezione == null || !selezione.contains(" - ")) return null;
        return selezione.substring(0, selezione.indexOf(" - ")).trim();
    }