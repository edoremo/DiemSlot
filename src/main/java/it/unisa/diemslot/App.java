package it.unisa.diemslot;

import it.unisa.diemslot.exception.PersistenzaException;
import it.unisa.diemslot.persistence.ArchivioRepository;
import it.unisa.diemslot.persistence.FileArchivioRepository;
import it.unisa.diemslot.service.GestoreArchivio;
import it.unisa.diemslot.ui.DialogHelper;
import it.unisa.diemslot.ui.MainController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import java.time.Clock;

/**
 * Classe principale di avvio dell'applicazione JavaFX DIEMSlot.
 * <p>
 * Inizializza la repository di persistenza e il {@link GestoreArchivio}, verifica
 * l'integrità dell'archivio su disco, carica l'interfaccia grafica principale
 * ({@code MainView.fxml}) e mostra la finestra dell'applicazione.
 * </p>
 *
 * @author antoferre917
 */
public class App extends Application{

    /**
     * Inizializza i servizi applicativi e configura lo {@link Stage} di JavaFX.
     *
     * @param stage finestra primaria JavaFX
     * @throws Exception se si verifica un errore durante il caricamento della vista FXML o l'avvio dell'interfaccia
     */
    @Override
    public void start(Stage stage) throws Exception{
        ArchivioRepository repo = new FileArchivioRepository();
        GestoreArchivio gestore = new GestoreArchivio(repo, Clock.systemDefaultZone());

        try{
            boolean corrotto = gestore.inizializza();
            if(corrotto)
                DialogHelper.mostraErrore("Archivio corrotto","Il file dell'archivio risultava danneggiato ed è stato rinominato. Ho avviato un nuovo archivio vuoto.");
            
        }catch (PersistenzaException e) {
            DialogHelper.mostraErrore("Errore di accesso all'archivio", e.getMessage());
            Platform.exit();
            return;
        }

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/MainView.fxml"));
        Parent root = loader.load();

        MainController controller = loader.getController();
        controller.setGestore(gestore);

        Scene scene = new Scene(root);
        stage.setTitle("DIEMSlot - Prenotazione Aule");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Punto di ingresso principale dell'applicazione.
     *
     * @param args argomenti da riga di comando
     */
    public static void main(String[] args) {
        launch(args);
    }
}