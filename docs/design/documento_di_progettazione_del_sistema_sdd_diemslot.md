# DIEMSlot — Documento di Progettazione del Sistema (SDD)

| Metadati Documento | Dettagli |
| :--- | :--- |
| **Progetto** | DIEMSlot — Sistema di Gestione e Prenotazione di Aule Universitarie |
| **Corso** | Ingegneria del Software — DIEM, Università degli Studi di Salerno |
| **Versione** | 1.0 |
| **Stato** | Definitivo |
| **Riferimento SRS** | DIEMSlot — Documento di Specifica dei Requisiti (v1.4) |

---

## Indice

1. [Architettura del sistema](#1-architettura-del-sistema)
   - [1.1 Stile architetturale e decomposizione in package](#11-stile-architetturale-e-decomposizione-in-package)
   - [1.2 Diagramma dei Package](#12-diagramma-dei-package)
   - [1.3 Attributi di Qualità, tattiche architetturali e compromessi (Trade-off)](#13-attributi-di-qualità-tattiche-architetturali-e-compromessi-trade-off)
2. [Modello statico](#2-modello-statico)
   - [2.1 Diagrammi delle Classi](#21-diagrammi-delle-classi)
   - [2.2 Specifica delle classi e Design by Contract (DbC)](#22-specifca-delle-classi-e-design-by-contract-dbc)
   - [2.3 Analisi di Coesione, Accoppiamento e Principi di Progettazione](#23-analisi-di-coesione-accoppiamento-e-principi-di-progettazione)
3. [Modello dinamico](#3-modello-dinamico)
   - [3.1 Diagrammi di Sequenza](#31-diagrammi-di-sequenza)
   - [3.2 Diagramma delle Attività con Partizioni (Swimlanes)](#32-diagramma-delle-attività-con-partizioni-swimlanes)
   - [3.3 Diagrammi di Macchina a Stati](#33-diagrammi-di-macchina-a-stati)
4. [Verifica di consistenza e Matrice di tracciabilità completa](#4-verifica-di-consistenza-e-matrice-di-tracciabilità-completa)
   - [4.1 Verifica di consistenza tra viste statiche, dinamiche e architetturali](#41-verifica-di-consistenza-tra-viste-statiche-dinamiche-e-architetturali)
   - [4.2 Matrice di tracciabilità (SRS – Design – Test)](#42-matrice-di-tracciabilità-srs--design--test)

---

## 1. Architettura del sistema

### 1.1 Stile architetturale e decomposizione in package

Per **DIEMSlot** è stata adottata un'architettura **a strati (Layered Architecture)** combinata con il pattern **Model-View-Controller (MVC)** per lo strato di presentazione desktop realizzato in JavaFX (`VIN-01`, `VIN-02`).

Il sistema è scomposto in quattro package principali sotto la radice `it.unisa.diemslot`, organizzati secondo un grafo delle dipendenze **rigorosamente aciclico** e unidirezionale dall'alto verso il basso:

| Package | Strato Architetturale | Responsabilità e Contratti Esposti | Dipendenze |
| :--- | :--- | :--- | :--- |
| **`it.unisa.diemslot.ui`** | Presentazione (View & Controller MVC) | Gestisce le schermate JavaFX (viste FXML e Controller), la navigazione ad accesso diretto tra le 4 aree funzionali (`IU-01`), i selettori controllati (`IU-06`), il comando globale di Undo (`IU-07`) e la presentazione di tabelle e finestre di dialogo (`IU-02`…`IU-05`). Non contiene regole di business né logica di I/O. | `service`, `model` |
| **`it.unisa.diemslot.service`** | Logica Applicativa e di Dominio (Service / Facade) | Espone tramite `GestoreArchivio` l'API applicativa completa per la gestione di aule, docenti, disponibilità, prenotazioni singole e ricorrenti, verifica atomica delle sovrapposizioni (`UC-16`) e annullamento a singolo livello (`RF-ARC-01`, `RF-ARC-02`). Delega la validazione formale a `ValidatoreDati` e coordina la persistenza automatica (`RF-PER-02`). | `model`, `persistence` *(solo interfaccia `ArchivioRepository`)* |
| **`it.unisa.diemslot.persistence`** | Persistenza (Data Access / Repository) | Definisce il contratto `ArchivioRepository` e l'implementazione concreta `JsonFileArchivioRepository` su file locale con codifica **UTF-8** (`VIN-05`, `RNF-01`). Gestisce la scrittura atomica su disco, l'inizializzazione su file assente e la rinomina di sicurezza in caso di file corrotto (`A10`, `RNF-02`). | `model` |
| **`it.unisa.diemslot.model`** | Dominio (Domain Model & Eccezioni) | Incapsula le entità fondamentali (`Aula`, `Docente`, `Prenotazione`), l'enumerazione `TipoAttivita`, gli oggetti valore immutabili (`ConflittoPrenotazione`, `ArchivioSnapshot`, `ArchivioDati`, `EsitoCaricamento`) e la gerarchia delle eccezioni di dominio. Non dipende da alcun altro package applicativo né da librerie grafiche. | *Nessuna (solo librerie standard Java)* |

> **Nota sulla vista di distribuzione (Deployment):** Poiché DIEMSlot è un'applicazione desktop stand-alone monoutente con memorizzazione permanente esclusivamente su file locale (Sezioni `1.1`, `1.6` e vincolo `VIN-05` del SRS), l'intero artefatto eseguibile compilato tramite Apache Maven (`VIN-03`) risiede ed è eseguito all'interno di un singolo nodo host dotato di **JRE 17 o superiore** (`RNF-06`), senza comunicazione di rete né DBMS esterni.

---

### 1.2 Diagramma dei Package

Il diagramma seguente illustra la ripartizione logica in package, le principali classi e interfacce contenute e le dipendenze dirette tra i moduli (le frecce tratteggiate `A -.-> B` indicano che il package `A` utilizza elementi pubblici definiti in `B`):

```mermaid
flowchart TB
    subgraph Root ["it.unisa.diemslot"]
        direction TB

        subgraph UI ["it.unisa.diemslot.ui"]
            DIEMSlotApp["DIEMSlotApp"]
            MainController["MainController"]
            AuleController["AuleController"]
            DocentiController["DocentiController"]
            DisponibilitaController["DisponibilitaController"]
            PrenotazioniController["PrenotazioniController"]
            AlertHelper["AlertHelper"]
        end

        subgraph Service ["it.unisa.diemslot.service"]
            GestoreArchivio["GestoreArchivio"]
            ValidatoreDati["ValidatoreDati"]
        end

        subgraph Persistence ["it.unisa.diemslot.persistence"]
            ArchivioRepository["«interface»<br/>ArchivioRepository"]
            JsonFileArchivioRepository["JsonFileArchivioRepository"]
        end

        subgraph Model ["it.unisa.diemslot.model"]
            Aula["Aula"]
            Docente["Docente"]
            Prenotazione["Prenotazione"]
            TipoAttivita["«enumeration»<br/>TipoAttivita"]
            ConflittoPrenotazione["ConflittoPrenotazione"]
            ArchivioSnapshot["ArchivioSnapshot"]
            ArchivioDati["ArchivioDati"]
            EsitoCaricamento["EsitoCaricamento"]
            Eccezioni["Gerarchia Eccezioni<br/>(DIEMSlotException, ...)"]
        end
    end

    JavaFX[["Libreria Esterna: JavaFX"]]
    Jackson[["Libreria Esterna: Jackson (JSON UTF-8)"]]

    UI -.->|"invoca operazioni applicative"| Service
    UI -.->|"legge entità e DTO"| Model
    UI -.->|"rendering grafico"| JavaFX

    Service -.->|"dipende dall'astrazione (DIP)"| Persistence
    Service -.->|"manipola entità ed eccezioni"| Model

    Persistence -.->|"serializza/deserializza DTO"| Model
    Persistence -.->|"parsing/writing UTF-8"| Jackson
```

---

### 1.3 Attributi di Qualità, tattiche architetturali e compromessi (Trade-off)

Le scelte architetturali documentate sopra sono direttamente motivate dagli **Attributi di Qualità (QA)** derivati dai Requisiti Non Funzionali (`RNF-01`…`RNF-06`) e dai Vincoli di Progetto (`VIN-01`…`VIN-07`):

| Attributo di Qualità | Requisiti Correlati | Tattiche Architetturali Adottate | Compromessi (Trade-off) |
| :--- | :--- | :--- | :--- |
| **Manutenibilità e Modularità** | `RNF-03`, `VIN-02` | **Isolamento degli strati e Inversione delle Dipendenze (DIP):** separazione netta tra `ui` (JavaFX) e gli strati `model`, `service`, `persistence`. L'accesso allo storage avviene esclusivamente tramite l'interfaccia `ArchivioRepository`. | Maggiore numero di classi e passaggi di adattamento tra entità di dominio e controlli JavaFX (`TableView`), compensato dalla possibilità di sostituire l'interfaccia grafica o il formato di persistenza senza alterare la logica di dominio. |
| **Testabilità** | `RNF-04`, `VIN-03`, `VIN-04` | **Disaccoppiamento dalla GUI e Dependency Injection:** `GestoreArchivio` riceve `ArchivioRepository` tramite costruttore e utilizza esclusivamente tipi standard `java.time.*` e `java.util.*`, consentendo l'esecuzione dell'intera suite JUnit tramite `mvn test` senza avviare il toolkit JavaFX. | Necessità di astrarre l'accesso all'archivio tramite repository fittizi (*stub/mock*) nei test unitari di `GestoreArchivio`, evitando qualsiasi chiamata a componenti grafici nei metodi di servizio. |
| **Prestazioni** | `RNF-05` | **Indicizzazione in memoria:** `GestoreArchivio` affianca alle collezioni principali delle mappe di accesso rapido: `aulePerCodice` ($O(1)$), `docentiPerEmail` ($O(1)$) e `prenotazioniPerData` (`Map<LocalDate, List<Prenotazione>>`). La ricerca delle disponibilità (`UC-09`) e il controllo conflitti (`UC-16`) ispezionano solo le prenotazioni della specifica data anziché l'intero storico. | Leggero incremento dell'occupazione di memoria RAM dovuto al mantenimento degli indici secondari e alla loro sincronizzazione in fase di scrittura, trascurabile per $20.000$ prenotazioni ($< 15\text{ MB}$) ma decisivo per garantire tempi di risposta $< 5\text{ ms}$ (ben al di sotto del limite di $1\text{ s}$ imposto da `RNF-05`). |
| **Affidabilità e Tolleranza ai Guasti** | `RNF-01`, `RNF-02`, `A05`, `A10` | **Scrittura atomica su file e Memento Snapshot:** `JsonFileArchivioRepository` scrive prima su un file temporaneo in UTF-8 e poi esegue uno spostamento atomico (`Files.move` con `ATOMIC_MOVE`). In caso di file corrotto all'avvio, rinomina il file originale con suffisso `_corrotto_<timestamp>` senza sovrascriverlo (`A10`). Prima di ogni mutazione, `GestoreArchivio` crea un `ArchivioSnapshot` immutabile per l'Undo atomico (`A05`). | Costo computazionale della copia difensiva dello stato prima di ogni mutazione (richiesto dall'Undo a singolo livello), mitigato dal fatto che le modifiche sono operazioni interattive avviate manualmente dall'operatore. |
| **Portabilità** | `RNF-06`, `VIN-01`, `VIN-03` | **Astrazione dei percorsi e codifica esplicita:** uso esclusivo di `java.nio.file.Path` e `StandardCharsets.UTF_8` in tutte le operazioni di I/O, evitando separatori di percorso dipendenti dal sistema operativo o encoding di default della piattaforma (Windows, Linux, macOS). | Nessun compromesso negativo significativo; richiede unicamente la gestione uniforme delle dipendenze multi-piattaforma JavaFX nel `pom.xml` Maven. |

---

## 2. Modello statico

### 2.1 Diagrammi delle Classi

Il modello statico adotta una **prospettiva implementativa** completa, specificando visibilità (`+` public, `-` private, `#` protected, `~` package), tipi degli attributi, parametri con direzione (`in` implicita in Java) e tipi di ritorno dei metodi, modificatori (`$` per `static` sottolineato in Mermaid, `<<abstract>>`, `<<interface>>`, `<<enumeration>>`) e relazioni strutturali con navigabilità, ruoli e molteplicità. In conformità alle regole sintattiche UML, le relazioni rappresentate tramite frecce di associazione, aggregazione o composizione non sono duplicate come attributi interni ai riquadri delle classi.

Per garantire la massima leggibilità, il diagramma è suddiviso in due viste complementari:
1. **Diagramma delle Classi del Dominio ed Eccezioni** (`it.unisa.diemslot.model`);
2. **Diagramma delle Classi di Servizio, Persistenza e Controllori UI** (`service`, `persistence`, `ui`).

#### 2.1.1 Diagramma delle Classi — Package `model`

```mermaid
classDiagram
    direction TB

    class Aula {
        -codice : String
        -nome : String
        -edificio : String
        -piano : int
        -capienza : int
        +Aula(codice : String, nome : String, edificio : String, piano : int, capienza : int)
        +getCodice() : String
        +getNome() : String
        +setNome(nome : String) : void
        +getEdificio() : String
        +setEdificio(edificio : String) : void
        +getPiano() : int
        +setPiano(piano : int) : void
        +getCapienza() : int
        +setCapienza(capienza : int) : void
        +equals(o : Object) : boolean
        +hashCode() : int
    }

    class Docente {
        -email : String
        -nome : String
        -cognome : String
        +Docente(email : String, nome : String, cognome : String)
        +getEmail() : String
        +getNome() : String
        +setNome(nome : String) : void
        +getCognome() : String
        +setCognome(cognome : String) : void
        +compareTo(altro : Docente) : int
        +equals(o : Object) : boolean
        +hashCode() : int
    }

    class TipoAttivita {
        <<enumeration>>
        LEZIONE
        ESAME
        SEMINARIO
        ALTRO
        -etichetta : String
        +getEtichetta() : String
    }

    class Prenotazione {
        -id : UUID
        -codiceAula : String
        -nomeAula : String
        -emailDocente : String
        -nomeDocente : String
        -cognomeDocente : String
        -denominazione : String
        -data : LocalDate
        -oraInizio : LocalTime
        -oraFine : LocalTime
        -idSerie : UUID
        +Prenotazione(id : UUID, aula : Aula, docente : Docente, tipoAttivita : TipoAttivita, denominazione : String, data : LocalDate, oraInizio : LocalTime, oraFine : LocalTime, idSerie : UUID)
        +getId() : UUID
        +getCodiceAula() : String
        +getNomeAula() : String
        +getEmailDocente() : String
        +getNomeDocente() : String
        +getCognomeDocente() : String
        +getTipoAttivita() : TipoAttivita
        +getDenominazione() : String
        +getData() : LocalDate
        +getOraInizio() : LocalTime
        +getOraFine() : LocalTime
        +getIdSerie() : UUID
        +isRicorrente() : boolean
        +isAttiva(riferimento : LocalDateTime) : boolean
        +siSovrapponeA(altra : Prenotazione) : boolean
        +riguardaStessaAulaODocente(altra : Prenotazione) : boolean
        +aggiornaSnapshotAnagrafica(aula : Aula, docente : Docente) : void
        +compareTo(altra : Prenotazione) : int
        +equals(o : Object) : boolean
        +hashCode() : int
    }

    class ConflittoPrenotazione {
        -dataOccorrenza : LocalDate
        -conflittoAula : boolean
        -conflittoDocente : boolean
        +ConflittoPrenotazione(dataOccorrenza : LocalDate, prenotazioneEsistente : Prenotazione, conflittoAula : boolean, conflittoDocente : boolean)
        +getDataOccorrenza() : LocalDate
        +getPrenotazioneEsistente() : Prenotazione
        +isConflittoAula() : boolean
        +isConflittoDocente() : boolean
    }

    class ArchivioSnapshot {
        +ArchivioSnapshot(aule : Collection~Aula~, docenti : Collection~Docente~, prenotazioni : Collection~Prenotazione~)
        +getAule() : List~Aula~
        +getDocenti() : List~Docente~
        +getPrenotazioni() : List~Prenotazione~
    }

    class ArchivioDati {
        +ArchivioDati(aule : List~Aula~, docenti : List~Docente~, prenotazioni : List~Prenotazione~)
        +getAule() : List~Aula~
        +getDocenti() : List~Docente~
        +getPrenotazioni() : List~Prenotazione~
    }

    class EsitoCaricamento {
        -fileCorrottoRinominato : boolean
        -percorsoBackupCorrotto : String
        +EsitoCaricamento(dati : ArchivioDati, fileCorrottoRinominato : boolean, percorsoBackupCorrotto : String)
        +getDati() : ArchivioDati
        +isFileCorrottoRinominato() : boolean
        +getPercorsoBackupCorrotto() : String
    }

    class DIEMSlotException {
        <<abstract>>
        +DIEMSlotException(messaggio : String)
        +DIEMSlotException(messaggio : String, causa : Throwable)
    }

    class DatiNonValidiException {
        +DatiNonValidiException(messaggio : String)
    }

    class EntitaDuplicataException {
        +EntitaDuplicataException(messaggio : String)
    }

    class EntitaNonTrovataException {
        +EntitaNonTrovataException(messaggio : String)
    }

    class EntitaConPrenotazioniAttiveException {
        +EntitaConPrenotazioniAttiveException(messaggio : String)
    }

    class ConflittoPrenotazioneException {
        +ConflittoPrenotazioneException(conflitti : List~ConflittoPrenotazione~)
        +getConflitti() : List~ConflittoPrenotazione~
    }

    class PersistenzaException {
        +PersistenzaException(messaggio : String, causa : Throwable)
    }

    Prenotazione "0..*" --> "1" TipoAttivita : -tipoAttivita
    Prenotazione ..> Aula : acquisisce snapshot
    Prenotazione ..> Docente : acquisisce snapshot
    ConflittoPrenotazione "0..*" --> "1" Prenotazione : -prenotazioneEsistente
    ArchivioSnapshot "1" *-- "0..*" Aula : -aule
    ArchivioSnapshot "1" *-- "0..*" Docente : -docenti
    ArchivioSnapshot "1" *-- "0..*" Prenotazione : -prenotazioni
    ArchivioDati "1" o-- "0..*" Aula : -aule
    ArchivioDati "1" o-- "0..*" Docente : -docenti
    ArchivioDati "1" o-- "0..*" Prenotazione : -prenotazioni
    EsitoCaricamento "1" *-- "1" ArchivioDati : -dati

    DIEMSlotException <|-- DatiNonValidiException
    DIEMSlotException <|-- EntitaDuplicataException
    DIEMSlotException <|-- EntitaNonTrovataException
    DIEMSlotException <|-- EntitaConPrenotazioniAttiveException
    DIEMSlotException <|-- ConflittoPrenotazioneException
    DIEMSlotException <|-- PersistenzaException
    ConflittoPrenotazioneException "1" *-- "1..*" ConflittoPrenotazione : -conflitti
```

#### 2.1.2 Diagramma delle Classi — Package `service`, `persistence` e `ui`

```mermaid
classDiagram
    direction TB

    class ArchivioRepository {
        <<interface>>
        +carica() EsitoCaricamento
        +salva(dati : ArchivioDati) void
    }

    class JsonFileArchivioRepository {
        -percorsoFile : Path
        -objectMapper : ObjectMapper
        +JsonFileArchivioRepository(percorsoFile : Path)
        +carica() EsitoCaricamento
        +salva(dati : ArchivioDati) void
        -rinominaFileCorrotto() String
    }

    class ValidatoreDati {
        +ORA_MINIMA : LocalTime$
        +ORA_MASSIMA : LocalTime$
        +normalizzaTesto(valore : String)$ String
        +validaAula(codice : String, nome : String, edificio : String, piano : int, capienza : int)$ void
        +validaModificaAula(nome : String, edificio : String, piano : int, capienza : int)$ void
        +validaDocente(email : String, nome : String, cognome : String)$ void
        +validaModificaDocente(nome : String, cognome : String)$ void
        +validaCapienzaMinima(capienzaMinima : Integer)$ void
        +validaIntervalloOrario(oraInizio : LocalTime, oraFine : LocalTime)$ void
        +validaPrenotazione(tipoAttivita : TipoAttivita, denominazione : String, data : LocalDate, oraInizio : LocalTime, oraFine : LocalTime, adesso : LocalDateTime)$ void
        +validaRicorrenza(dataInizio : LocalDate, dataFineRicorrenza : LocalDate)$ void
    }

    class GestoreArchivio {
        -aulePerCodice : Map~String, Aula~
        -docentiPerEmail : Map~String, Docente~
        -prenotazioniPerId : Map~UUID, Prenotazione~
        -prenotazioniPerData : Map~LocalDate, List~Prenotazione~~
        +GestoreArchivio(repository : ArchivioRepository)
        +inizializzaDaRepository() EsitoCaricamento
        +inserisciAula(codice : String, nome : String, edificio : String, piano : int, capienza : int) Aula
        +modificaAula(codice : String, nuovoNome : String, nuovoEdificio : String, nuovoPiano : int, nuovaCapienza : int) Aula
        +rimuoviAula(codice : String) void
        +getTutteLeAule() List~Aula~
        +cercaAule(filtroCodice : String, filtroNome : String, capienzaMinima : Integer) List~Aula~
        +inserisciDocente(email : String, nome : String, cognome : String) Docente
        +modificaDocente(email : String, nuovoNome : String, nuovoCognome : String) Docente
        +rimuoviDocente(email : String) void
        +getTuttiIDocenti() List~Docente~
        +cercaDocenti(chiaveRicerca : String) List~Docente~
        +cercaAuleDisponibili(data : LocalDate, oraInizio : LocalTime, oraFine : LocalTime, capienzaMinima : Integer) List~Aula~
        +inserisciPrenotazioneSingola(codiceAula : String, emailDocente : String, tipoAttivita : TipoAttivita, denominazione : String, data : LocalDate, oraInizio : LocalTime, oraFine : LocalTime) Prenotazione
        +inserisciPrenotazioneRicorrente(codiceAula : String, emailDocente : String, tipoAttivita : TipoAttivita, denominazione : String, dataInizio : LocalDate, dataFineRicorrenza : LocalDate, oraInizio : LocalTime, oraFine : LocalTime) List~Prenotazione~
        +verificaSovrapposizioni(candidate : List~Prenotazione~) List~ConflittoPrenotazione~
        +getTutteLePrenotazioni() List~Prenotazione~
        +filtraPrenotazioni(codiceAula : String, emailDocente : String, data : LocalDate) List~Prenotazione~
        +getCodiciAuleStoricheEAttive() List~String~
        +getEmailDocentiStoriciEAttivi() List~String~
        +cancellaPrenotazioneSingola(idPrenotazione : UUID) void
        +cancellaSoloOccorrenzaSerie(idPrenotazione : UUID) void
        +cancellaOccorrenzaESuccessiveSerie(idPrenotazione : UUID) void
        +puoAnnullare() boolean
        +annullaUltimaOperazione() void
        -generaOccorrenzeSettimanali(aula : Aula, docente : Docente, tipoAttivita : TipoAttivita, denominazione : String, dataInizio : LocalDate, dataFineRicorrenza : LocalDate, oraInizio : LocalTime, oraFine : LocalTime) List~Prenotazione~
        -creaSnapshotCorrente() ArchivioSnapshot
        -aggiungiOccorrenzeAgliIndici(prenotazioni : List~Prenotazione~) void
        -rimuoviDaIndiceAule(codice : String) void
        -rimuoviSingolaOccorrenzaDaIndici(idPrenotazione : UUID) void
        -rimuoviOccorrenzaESuccessiveDaIndici(idSerie : UUID, dataPartenza : LocalDate) void
        -persistiStatoCorrente() void
        -ricostruisciIndici(dati : ArchivioDati) void
    }

    class DIEMSlotApp {
        +start(primaryStage : Stage) void
        +main(args : String[])$ void
    }

    class MainController {
        -btnUndo : Button
        +inizializza(gestoreArchivio : GestoreArchivio) void
        +mostraSezionePrenotazioni() void
        +mostraSezioneDisponibilita() void
        +mostraSezioneAule() void
        +mostraSezioneDocenti() void
        +gestisciUndo() void
        +aggiornaStatoUndo() void
        -aggiornaVistaCorrente() void
    }

    class AuleController {
        +inizializza(gestoreArchivio : GestoreArchivio, mainController : MainController) void
        +gestisciInserimentoAula() void
        +gestisciModificaAula() void
        +gestisciCancellazioneAula() void
        +applicaFiltriAule() void
        -aggiornaTabellaAule() void
    }

    class DocentiController {
        +inizializza(gestoreArchivio : GestoreArchivio, mainController : MainController) void
        +gestisciInserimentoDocente() void
        +gestisciModificaDocente() void
        +gestisciCancellazioneDocente() void
        +applicaFiltroDocenti() void
        -aggiornaTabellaDocenti() void
    }

    class DisponibilitaController {
        +inizializza(gestoreArchivio : GestoreArchivio, mainController : MainController) void
        +eseguiRicercaDisponibilita() void
        +avviaPrenotazioneDaAulaLibera() void
        -popolaTabellaAuleLibere(aule : List~Aula~) void
    }

    class PrenotazioniController {
        +inizializza(gestoreArchivio : GestoreArchivio, mainController : MainController) void
        +gestisciInserimentoPrenotazione() void
        +gestisciCancellazionePrenotazione() void
        +applicaFiltriPrenotazioni() void
        -aggiornaTabellaPrenotazioni() void
    }

    class AlertHelper {
        +mostraErroreValidazione(titolo : String, dettaglio : String)$ void
        +mostraErroreConflitti(conflitti : List~ConflittoPrenotazione~)$ void
        +mostraAvvisoFileCorrotto(percorsoBackup : String)$ void
        +richiediConferma(titolo : String, messaggio : String)$ boolean
        +richiediSceltaCancellazioneSerie()$ Optional~Boolean~
    }

    ArchivioRepository <|.. JsonFileArchivioRepository
    GestoreArchivio "1" --> "1" ArchivioRepository : -repository
    GestoreArchivio "1" *-- "0..1" ArchivioSnapshot : -ultimoSnapshot
    GestoreArchivio ..> ValidatoreDati : delega validazione
    DIEMSlotApp "1" --> "1" GestoreArchivio : -gestoreArchivio
    DIEMSlotApp ..> JsonFileArchivioRepository : istanzia
    DIEMSlotApp ..> MainController : avvia
    MainController "1" --> "1" GestoreArchivio : -gestoreArchivio
    MainController "1" *-- "1" AuleController : -auleController
    MainController "1" *-- "1" DocentiController : -docentiController
    MainController "1" *-- "1" DisponibilitaController : -disponibilitaController
    MainController "1" *-- "1" PrenotazioniController : -prenotazioniController
    AuleController "1" --> "1" GestoreArchivio : -gestoreArchivio
    AuleController "1" --> "1" MainController : -mainController
    DocentiController "1" --> "1" GestoreArchivio : -gestoreArchivio
    DocentiController "1" --> "1" MainController : -mainController
    DisponibilitaController "1" --> "1" GestoreArchivio : -gestoreArchivio
    DisponibilitaController "1" --> "1" MainController : -mainController
    PrenotazioniController "1" --> "1" GestoreArchivio : -gestoreArchivio
    PrenotazioniController "1" --> "1" MainController : -mainController
    AuleController ..> AlertHelper
    DocentiController ..> AlertHelper
    DisponibilitaController ..> AlertHelper
    PrenotazioniController ..> AlertHelper
```

---

### 2.2 Specifica delle classi e Design by Contract (DbC)

Di seguito sono documentate le responsabilità, gli attributi incapsulati e i contratti formali (**Precondizioni**, **Postcondizioni**, **Invarianti di classe**) delle classi principali. I contratti specificano i vincoli semantici di dominio (`RD-*`, `A01`…`A10`), evitando di ripetere le informazioni già dichiarate dalle firme dei metodi.

#### 2.2.1 Package `it.unisa.diemslot.model`

* **Classe `Aula`**
  * **Responsabilità:** Rappresenta un'aula universitaria del dipartimento con i relativi dati identificativi e strutturali, garantendo l'immutabilità del codice dopo la creazione (`A01`).
  * **Attributi incapsulati (`private`):** `codice` (`final String`), `nome` (`String`), `edificio` (`String`), `piano` (`int`), `capienza` (`int`).
  * **Invarianti di classe:**
    * `codice != null && !codice.trim().isEmpty()` (`RD-01`).
    * `nome != null && !nome.trim().isEmpty()` (`RD-03`).
    * `edificio != null && !edificio.trim().isEmpty()` (`RD-03`).
    * $\text{capienza} > 0$ (`RD-04`).
    * `codice` resta invariato durante l'intero ciclo di vita dell'istanza (`A01`).
  * **Contratti dei metodi principali:**
    * `Aula(codice, nome, edificio, piano, capienza)`:
      * *Precondizioni:* `codice`, `nome`, `edificio` non nulli e non composti da soli spazi; $\text{capienza} > 0$ (`RD-01`, `RD-03`, `RD-04`).
      * *Postcondizioni:* Crea un'istanza valida con i campi testuali normalizzati tramite trimming; lancia `DatiNonValidiException` se le precondizioni sono violate.
    * `setNome(nome)`, `setEdificio(edificio)`, `setCapienza(capienza)`:
      * *Precondizioni:* Il nuovo valore rispetta i vincoli di non vuotezza (`RD-03`) o stretta positività (`RD-04`).
      * *Postcondizioni:* Aggiorna lo stato dell'aula preservando l'invariante di classe; in caso di violazione lancia `DatiNonValidiException` senza alterare lo stato precedente.

* **Classe `Docente`**
  * **Responsabilità:** Rappresenta un docente registrato nel dipartimento, identificato univocamente dalla sua e-mail istituzionale `@unisa.it` o `@<sottodominio>.unisa.it` (`RD-07`, `A01`).
  * **Attributi incapsulati (`private`):** `email` (`final String`), `nome` (`String`), `cognome` (`String`).
  * **Invarianti di classe:**
    * `email` rispetta il formato istituzionale `RD-07` ed è immutabile dopo la costruzione (`A01`).
    * `nome != null && !nome.trim().isEmpty()` e `cognome != null && !cognome.trim().isEmpty()` (`RD-09`).
  * **Contratti dei metodi principali:**
    * `Docente(email, nome, cognome)`:
      * *Precondizioni:* `email` valida secondo `RD-07`; `nome` e `cognome` non vuoti dopo trimming (`RD-09`).
      * *Postcondizioni:* Inizializza l'oggetto con campi normalizzati; lancia `DatiNonValidiException` in caso di violazione.
    * `compareTo(altro)`:
      * *Precondizioni:* `altro != null`.
      * *Postcondizioni:* Restituisce un intero negativo, zero o positivo confrontando alfabeticamente prima `cognome` (case-insensitive) e, a parità di cognome, `nome` (case-insensitive) (`RF-DOC-04`).

* **Classe `Prenotazione`**
  * **Responsabilità:** Rappresenta l'assegnazione di un'aula a un docente per un'attività in una specifica data e fascia oraria, singola o appartenente a una serie ricorrente (`idSerie`), conservando lo snapshot dei dati identificativi e descrittivi di aula e docente (`1.3`, `A02`).
  * **Attributi incapsulati (`private`):** `id` (`final UUID`), `codiceAula` (`String`), `nomeAula` (`String`), `emailDocente` (`String`), `nomeDocente` (`String`), `cognomeDocente` (`String`), `tipoAttivita` (`TipoAttivita`), `denominazione` (`String`), `data` (`LocalDate`), `oraInizio` (`LocalTime`), `oraFine` (`LocalTime`), `idSerie` (`UUID`, `null` se prenotazione singola).
  * **Invarianti di classe:**
    * `id != null`, snapshot di `aula` e `docente` valorizzati, `tipoAttivita != null` (`A08`, `RD-10`).
    * `denominazione != null && !denominazione.trim().isEmpty()` (`RD-11`).
    * $08:00 \le \text{oraInizio} < \text{oraFine} \le 20:00$ (`A03`, `RD-12`, `RD-15`).
  * **Contratti dei metodi principali:**
    * `isAttiva(riferimento)`:
      * *Precondizioni:* `riferimento != null`.
      * *Postcondizioni:* Restituisce `true` se e solo se `data.isAfter(riferimento.toLocalDate())` oppure (`data.isEqual(riferimento.toLocalDate()) && oraFine.isAfter(riferimento.toLocalTime())`) (`A02`).
    * `siSovrapponeA(altra)`:
      * *Precondizioni:* `altra != null`.
      * *Postcondizioni:* Restituisce `true` se e solo se `this.data.equals(altra.data) && this.oraInizio.isBefore(altra.oraFine) && altra.oraInizio.isBefore(this.oraFine)`. Se `this.oraFine.equals(altra.oraInizio)` (prenotazioni adiacenti), restituisce `false` (`A03`).
    * `aggiornaSnapshotAnagrafica(aula, docente)`:
      * *Precondizioni:* `aula != null`, `docente != null`, prenotazione ancora attiva (`isAttiva(now) == true`).
      * *Postcondizioni:* Aggiorna `nomeAula`, `nomeDocente` e `cognomeDocente` mantenendo immutate le prenotazioni già concluse (`A02`).

---

#### 2.2.2 Package `it.unisa.diemslot.persistence`

* **Interfaccia `ArchivioRepository` e Classe `JsonFileArchivioRepository`**
  * **Responsabilità:** Astrarre e realizzare la persistenza permanente su file locale in formato JSON codificato in **UTF-8** (`VIN-05`, `RNF-01`, `RNF-02`).
  * **Contratti dei metodi:**
    * `carica()`:
      * *Precondizioni:* Il percorso del file di archivio è configurato.
      * *Postcondizioni:*
        1. Se il file non esiste su disco, restituisce `EsitoCaricamento` con `ArchivioDati` vuoto e `fileCorrottoRinominato == false` (`RNF-01`).
        2. Se il file esiste ed è valido, decodifica il contenuto UTF-8 e restituisce i dati caricati (`RF-PER-01`).
        3. Se il file esiste ma è sintatticamente o strutturalmente corrotto, lo rinomina senza sovrascritture in `<nome>_corrotto_<yyyyMMdd_HHmmss>.json` e restituisce `ArchivioDati` vuoto con `fileCorrottoRinominato == true` e il percorso di backup valorizzato (`A10`, `RNF-02`).
        4. Per qualsiasi altro errore di I/O (es. permessi negati), non altera il file esistente e lancia `PersistenzaException` (`RNF-02`).
    * `salva(dati)`:
      * *Precondizioni:* `dati != null`.
      * *Postcondizioni:* Serializza `dati` in UTF-8 su un file temporaneo nella stessa directory e lo sposta atomicamente sul file di destinazione (`RF-PER-02`, `RNF-01`). In caso di errore di I/O, lascia intatto l'eventuale file precedente e lancia `PersistenzaException` (`RNF-02`).

---

#### 2.2.3 Package `it.unisa.diemslot.service`

* **Classe `ValidatoreDati`**
  * **Responsabilità:** Centralizzare le regole di normalizzazione (trimming) e validazione formale dei dati di input (`RD-01`…`RD-15`), evitando duplicazioni tra servizio e controllori UI (principio **DRY**).
  * **Contratti principali:**
    * `validaAula(...)`, `validaDocente(...)`, `validaCapienzaMinima(...)`, `validaIntervalloOrario(...)`, `validaPrenotazione(...)`, `validaRicorrenza(...)`: verificano rigorosamente i rispettivi vincoli `RD-01`…`RD-15` (inclusi dominio `unisa.it` / `<sottodominio>.unisa.it` di `RD-07`, finestra $[08:00, 20:00]$ di `RD-15`, data/orario non nel passato rispetto a `adesso` di `RD-13`, e $\text{dataFineRicorrenza} \ge \text{dataInizio}$ di `RD-14`), sollevando `DatiNonValidiException` con indicazione puntuale del campo e del vincolo violato (`IU-03`).

* **Classe `GestoreArchivio`**
  * **Responsabilità:** Coordinatore centrale della logica applicativa (`Facade`): gestisce le collezioni in memoria e i relativi indici per garantire prestazioni sub-millisecondo (`RNF-05`), applica le regole di integrità (`A01`…`A08`), orchestra il controllo delle sovrapposizioni (`UC-16`), gestisce il singolo livello di Undo tramite `ArchivioSnapshot` (`RF-ARC-01`, `RF-ARC-02`) e invoca il salvataggio automatico su `ArchivioRepository` (`RF-PER-01`, `RF-PER-02`).
  * **Invarianti di classe:**
    * `repository != null`.
    * `aulePerCodice` contiene aule con chiavi univoche case-insensitive (`RD-02`).
    * `docentiPerEmail` contiene docenti con chiavi univoche case-insensitive (`RD-08`).
    * Nessuna coppia di prenotazioni distinte in `prenotazioniPerId` presenta contemporaneamente sovrapposizione temporale (`A03`) e coincidenza di aula o docente (`RF-PRE-04`).
    * `prenotazioniPerData` è sempre sincronizzata con `prenotazioniPerId`.
    * `ultimoSnapshot` contiene al più uno stato precedente (`RF-ARC-02`).
  * **Contratti dei metodi principali:**
    * `rimuoviAula(codice)` / `rimuoviDocente(email)`:
      * *Precondizioni:* L'entità identificata esiste in archivio e nessuna prenotazione associata ad essa soddisfa `p.isAttiva(LocalDateTime.now())` (`A02`).
      * *Postcondizioni:* Salva lo snapshot corrente, rimuove l'entità dall'anagrafica (lasciando intatte eventuali prenotazioni storiche già concluse `A02`), persiste su `repository` (`RF-PER-02`) e abilita `puoAnnullare()`. Se esistono prenotazioni attive, lancia `EntitaConPrenotazioniAttiveException` lasciando invariato l'archivio.
    * `inserisciPrenotazioneRicorrente(...)`:
      * *Precondizioni:* `codiceAula` ed `emailDocente` appartengono ad entità registrate; tutti i parametri rispettano `RD-10`…`RD-15`; nessuna delle occorrenze settimanali generate da `dataInizio` a `dataFineRicorrenza` (`A04`) presenta conflitti su aula o docente (`UC-16`).
      * *Postcondizioni:* Genera tutte le occorrenze condividendo un unico `idSerie`, cattura lo snapshot pre-modifica, aggiunge atomicamente tutte le occorrenze agli indici, salva su `repository` (`RF-PER-02`) e abilita l'Undo atomico dell'intera serie (`A05`). Se almeno un'occorrenza è in conflitto, non modifica l'archivio (`RF-PRE-05`) e lancia `ConflittoPrenotazioneException` contenente tutte le occorrenze in conflitto (`RF-PRE-06`, `IU-04`).
    * `annullaUltimaOperazione()`:
      * *Precondizioni:* `puoAnnullare() == true` (`ultimoSnapshot != null`).
      * *Postcondizioni:* Ripristina aule, docenti e prenotazioni da `ultimoSnapshot` (ricostruendo gli indici), salva su `repository` (`RF-PER-02`) e imposta `ultimoSnapshot = null`, rendendo `puoAnnullare() == false` (`RF-ARC-01`, `RF-ARC-02`). Se `puoAnnullare() == false`, lancia `IllegalStateException`.

---

### 2.3 Analisi di Coesione, Accoppiamento e Principi di Progettazione

#### Alta Coesione (Intra-Modulo)
* **Coesione Funzionale:** Le classi `ValidatoreDati` (validazione formale dei dati), `JsonFileArchivioRepository` (serializzazione/deserializzazione UTF-8 su file), `ConflittoPrenotazione` (rappresentazione di un singolo conflitto rilevato) e `AlertHelper` (visualizzazione di alert e finestre di conferma) svolgono ciascuna un singolo compito atomico e ben definito.
* **Coesione Comunicazionale:** Le entità `Aula`, `Docente` e `Prenotazione` raggruppano esclusivamente operazioni che agiscono sui rispettivi attributi incapsulati (`siSovrapponeA`, `isAttiva`, `compareTo`). Allo stesso modo, `GestoreArchivio` mantiene la coesione operazionale/comunicazionale coordinando le operazioni sull'unico stato consistente dell'archivio. Sono state evitate classi "contenitore" con coesione coincidentale, logica o temporale.

#### Basso Accoppiamento (Inter-Modulo)
* **Accoppiamento per Dati (livello ottimale):** I metodi pubblici di `GestoreArchivio` e `ValidatoreDati` ricevono parametri primitivi o tipi valore immutabili (`String`, `int`, `LocalDate`, `LocalTime`, `UUID`, `TipoAttivita`), evitando sia l'accoppiamento *per timbro* (passaggio di interi oggetti complessi quando serve solo un identificativo) sia l'accoppiamento *per controllo* (assenza di flag booleani per alterare i flussi interni: ad esempio `cancellaSoloOccorrenzaSerie(UUID)` e `cancellaOccorrenzaESuccessiveSerie(UUID)` sono operazioni distinte ed esplicite).
* **Assenza di Accoppiamento per Contenuti e per Aree Comuni:** Tutti gli attributi sono `private` e le collezioni restituite dai getter sono esposte tramite `Collections.unmodifiableList(...)`, impedendo modifiche esterne incontrollate allo stato interno. Non esistono variabili `static` mutabili condivise.
* **Interruzione delle Dipendenze Transitive:** L'interfaccia `ArchivioRepository` disaccoppia `GestoreArchivio` dalla libreria di serializzazione JSON (`Jackson`), rendendo la logica applicativa indipendente dai dettagli dello storage.

#### Applicazione dei Principi SOLID, OOP e Generali
* **Single Responsibility Principle (SRP):** La separazione tra modello (`Aula`, `Docente`, `Prenotazione`), validazione (`ValidatoreDati`), orchestrazione (`GestoreArchivio`), persistenza (`JsonFileArchivioRepository`) e presentazione (`*Controller`) garantisce che ogni classe abbia un solo motivo per cambiare.
* **Open-Closed Principle (OCP):** L'astrazione `ArchivioRepository` permette di introdurre nuovi meccanismi di persistenza senza modificare `GestoreArchivio`. Inoltre, la logica di filtraggio in `cercaAule` e `filtraPrenotazioni` utilizza predicati componibili (`Predicate<T>`) in congiunzione logica `AND` (`RF-AUL-07`, `RF-PRE-08`), estendibili a nuovi criteri senza alterare il ciclo di filtro.
* **Liskov Substitution Principle (LSP):** `JsonFileArchivioRepository` rispetta integralmente precondizioni e postcondizioni del contratto `ArchivioRepository` (inclusa la gestione dei file assenti e corrotti). Le gerarchie di eccezioni (`DIEMSlotException`) e le implementazioni di `Comparable` (`Docente`, `Prenotazione`) preservano i contratti delle rispettive superclasse/interfacce.
* **Interface Segregation Principle (ISP):** `ArchivioRepository` espone esclusivamente i due metodi strettamente necessari alla persistenza (`carica` e `salva`), evitando interfacce sovradimensionate.
* **Dependency Inversion Principle (DIP):** `GestoreArchivio` (modulo di policy di alto livello) non istanzia né importa `JsonFileArchivioRepository`, ma riceve `ArchivioRepository` tramite iniezione nel costruttore.
* **Composizione/Associazione rispetto all'Ereditarietà:** `Prenotazione` utilizza snapshot/associazioni verso `Aula` e `Docente`, mentre `GestoreArchivio` compone `ArchivioRepository` e `ArchivioSnapshot`; l'ereditarietà è utilizzata esclusivamente per la tassonomia delle eccezioni di dominio.
* **Separation of Concerns, KISS, DRY, YAGNI e Principio di Robustezza (Legge di Postel):** La UI è completamente isolata dalla logica (`RNF-03`); non sono state introdotte funzionalità fuori ambito (`1.6`, es. autenticazione, multi-utente, Redo o ricorrenze non settimanali — principio **YAGNI**); la normalizzazione e validazione sono centralizzate in `ValidatoreDati` (**DRY**); ogni anomalia di input o corruzione file viene intercettata senza perdita di dati né chiusure anomale (`IU-03`, `RNF-02`, **Legge di Postel**).

---

## 3. Modello dinamico

### 3.1 Diagrammi di Sequenza

#### 3.1.1 Avvio dell'applicazione e caricamento dell'archivio (`RF-PER-01`, `RNF-01`, `RNF-02`, `A10`)

* **Riferimento ai requisiti:** `RF-PER-01`, `RNF-01`, `RNF-02`, `A10`, `IU-01`.
* **Precondizioni:** L'operatore avvia l'eseguibile desktop DIEMSlot su una postazione dotata di JRE 17+.
* **Postcondizioni:** L'archivio in memoria è inizializzato (caricato da file, vuoto al primo avvio o vuoto dopo rinomina di sicurezza di un file corrotto), gli indici in memoria sono costruiti e la finestra principale JavaFX è visualizzata.
* **Stile di controllo:** **Centralizzato** all'avvio in `DIEMSlotApp` (*Composition Root*), che istanzia e collega le dipendenze prima di cedere il controllo agli eventi UI di `MainController`.
* **Descrizione del flusso:** `DIEMSlotApp` istanzia `JsonFileArchivioRepository` e `GestoreArchivio`, quindi invoca `inizializzaDaRepository()`. Il repository verifica la presenza e la validità UTF-8/JSON del file locale: in caso di corruzione (`alt`), rinomina atomicamente il file con suffisso `_corrotto_<timestamp>` e restituisce un `EsitoCaricamento` con `fileCorrottoRinominato = true`, consentendo a `DIEMSlotApp` di informare l'operatore tramite `AlertHelper` prima di mostrare la schermata principale.

```mermaid
sequenceDiagram
    autonumber
    actor Operatore as Addetto di segreteria
    participant App as :DIEMSlotApp
    participant Repo as repo:JsonFileArchivioRepository
    participant Gestore as gestore:GestoreArchivio
    participant MainCtrl as mainCtrl:MainController

    Operatore->>App: avvia applicazione
    activate App
    create participant Repo
    App->>Repo: new JsonFileArchivioRepository(percorsoFile)
    create participant Gestore
    App->>Gestore: new GestoreArchivio(repo)

    App->>Gestore: inizializzaDaRepository()
    activate Gestore
    Gestore->>Repo: carica()
    activate Repo

    alt File non esistente (primo avvio - RNF-01)
        Repo-->>Gestore: EsitoCaricamento(ArchivioDati vuoto, false, null)
    else File valido UTF-8 (RF-PER-01)
        Repo-->>Gestore: EsitoCaricamento(datiCaricati, false, null)
    else File corrotto (RNF-02 / A10)
        Repo->>Repo: rinominaFileCorrotto()
        Repo-->>Gestore: EsitoCaricamento(ArchivioDati vuoto, true, percorsoBackup)
    end
    deactivate Repo

    Gestore->>Gestore: ricostruisciIndici(dati)
    Gestore-->>App: esitoCaricamento
    deactivate Gestore

    opt esitoCaricamento.isFileCorrottoRinominato() == true
        App->>Operatore: AlertHelper.mostraAvvisoFileCorrotto(percorsoBackup)
    end

    create participant MainCtrl
    App->>MainCtrl: inizializza(gestore)
    activate MainCtrl
    MainCtrl->>MainCtrl: aggiornaStatoUndo()
    MainCtrl-->>App: scena principale pronta
    deactivate MainCtrl

    App-->>Operatore: visualizza finestra principale (IU-01)
    deactivate App
```

---

#### 3.1.2 `UC-11` & `UC-16`: Inserimento prenotazione ricorrente settimanale e verifica atomica sovrapposizioni

* **Riferimento ai casi d'uso e requisiti:** `UC-11`, `UC-16` *(incluso)*, `RF-PRE-03`…`RF-PRE-06`, `RF-PER-02`, `RD-10`…`RD-15`, `IU-03`, `IU-04`, `A03`, `A04`, `A05`.
* **Precondizioni:** In archivio esistono almeno un'aula e un docente; l'operatore ha compilato i campi della prenotazione ricorrente nella vista `PrenotazioniController`.
* **Postcondizioni:** Se tutte le occorrenze settimanali sono valide e prive di conflitti, vengono salvate atomicamente in archivio e su file con lo stesso `idSerie` e viene abilitato il comando Undo; in caso di conflitto anche su una sola occorrenza, l'archivio resta invariato e viene mostrato l'elenco dettagliato dei conflitti.
* **Stile di controllo:** **Centralizzato** in `GestoreArchivio`, che coordina `ValidatoreDati`, le istanze di `Prenotazione` (che incapsulano le regole di sovrapposizione `siSovrapponeA` e `riguardaStessaAulaODocente`), `ArchivioSnapshot` e `ArchivioRepository`.
* **Descrizione del flusso:** Il controller raccoglie i dati dai selettori UI e invoca `inserisciPrenotazioneRicorrente(...)`. `GestoreArchivio` valida i vincoli formali e temporali tramite `ValidatoreDati`, genera la lista delle occorrenze candidate a cadenza settimanale ($+7\text{ giorni}$ fino a `dataFineRicorrenza`) ed esegue `verificaSovrapposizioni(candidate)` (`UC-16`). Se la lista dei conflitti non è vuota (`alt`), viene sollevata `ConflittoPrenotazioneException` e `AlertHelper` mostra all'operatore data, fascia oraria, aula, docente e denominazione per ogni occorrenza in conflitto (`IU-04`). In assenza di conflitti, `GestoreArchivio` cattura lo snapshot per l'Undo, aggiorna gli indici, persiste su file (`RF-PER-02`) e aggiorna la tabella e lo stato del pulsante Undo.

```mermaid
sequenceDiagram
    autonumber
    actor Operatore as Addetto di segreteria
    participant Ctrl as ctrl:PrenotazioniController
    participant Gestore as gestore:GestoreArchivio
    participant PExist as pEsistente:Prenotazione
    participant Repo as repo:ArchivioRepository
    participant MainCtrl as mainCtrl:MainController

    Operatore->>Ctrl: confermaInserimentoRicorrente(datiForm)
    activate Ctrl
    Ctrl->>Gestore: inserisciPrenotazioneRicorrente(codiceAula, emailDocente, tipo, denom, dataInizio, dataFine, oraInizio, oraFine)
    activate Gestore

    Gestore->>Gestore: ValidatoreDati.validaPrenotazione(...) & validaRicorrenza(...)
    Gestore->>Gestore: generaOccorrenzeSettimanali(...)

    Gestore->>Gestore: verificaSovrapposizioni(candidate)
    activate Gestore
    loop Per ogni pCand in candidate e pEsistente nella stessa data
        Gestore->>PExist: siSovrapponeA(pCand)
        activate PExist
        PExist-->>Gestore: sovrapposta (boolean)
        deactivate PExist
        opt sovrapposta == true
            Gestore->>PExist: riguardaStessaAulaODocente(pCand)
            activate PExist
            PExist-->>Gestore: stessoVincolo (boolean)
            deactivate PExist
        end
    end
    Gestore-->>Gestore: listaConflitti
    deactivate Gestore

    alt !listaConflitti.isEmpty() (Rifiuto atomico - A05)
        Gestore-->>Ctrl: throws ConflittoPrenotazioneException(listaConflitti)
        Ctrl->>Operatore: AlertHelper.mostraErroreConflitti(conflitti) (IU-04)
    else Nessun conflitto rilevato
        Gestore->>Gestore: creaSnapshotCorrente()
        Gestore->>Gestore: aggiungiOccorrenzeAgliIndici(candidate)
        Gestore->>Repo: salva(ArchivioDati)
        activate Repo
        Repo-->>Gestore: salvataggio completato (RF-PER-02)
        deactivate Repo
        Gestore-->>Ctrl: listaPrenotazioniCreate
        deactivate Gestore
        Ctrl->>MainCtrl: aggiornaStatoUndo()
        activate MainCtrl
        MainCtrl-->>Ctrl: pulsante Undo abilitato (IU-07)
        deactivate MainCtrl
        Ctrl->>Ctrl: aggiornaTabellaPrenotazioni()
        Ctrl-->>Operatore: mostra conferma inserimento serie
    end
    deactivate Ctrl
```

---

#### 3.1.3 `UC-09`: Ricerca aule disponibili

* **Riferimento ai casi d'uso e requisiti:** `UC-09`, `RF-PRE-01`, `RD-06`, `RD-12`, `RD-15`, `RNF-05`, `IU-02`, `IU-03`, `A03`.
* **Precondizioni:** L'operatore si trova nella sezione *Ricerca Disponibilità* e ha impostato `data`, `oraInizio`, `oraFine` e un'eventuale `capienzaMinima`.
* **Postcondizioni:** La tabella delle disponibilità visualizza le sole aule censite che soddisfano la capienza minima e non presentano alcuna prenotazione sovrapposta nell'intervallo richiesto.
* **Stile di controllo:** **Centralizzato** in `GestoreArchivio`.
* **Descrizione del flusso:** Dopo la validazione dell'intervallo orario ($[08:00, 20:00]$, $\text{oraInizio} < \text{oraFine}$) e della capienza minima ($\ge 0$), `GestoreArchivio` recupera in $O(1)$ le sole prenotazioni della `data` selezionata tramite `prenotazioniPerData`, individua i codici delle aule occupate verificando `siSovrapponeA` su un'occorrenza sonda, e filtra `aulePerCodice` restituendo le aule libere con capienza sufficiente.

```mermaid
sequenceDiagram
    autonumber
    actor Operatore as Addetto di segreteria
    participant Ctrl as ctrl:DisponibilitaController
    participant Gestore as gestore:GestoreArchivio
    participant PExist as pEsistente:Prenotazione

    Operatore->>Ctrl: cliccaCercaDisponibilita(data, oraInizio, oraFine, capienzaMin)
    activate Ctrl
    Ctrl->>Gestore: cercaAuleDisponibili(data, oraInizio, oraFine, capienzaMin)
    activate Gestore

    Gestore->>Gestore: ValidatoreDati.validaIntervalloOrario(oraInizio, oraFine)
    Gestore->>Gestore: ValidatoreDati.validaCapienzaMinima(capienzaMin)

    loop Per ogni pEsistente in prenotazioniPerData.get(data)
        Gestore->>PExist: siSovrapponeA(intervalloRichiesto)
        activate PExist
        PExist-->>Gestore: occupata (boolean)
        deactivate PExist
        opt occupata == true
            Gestore->>Gestore: aggiungiACodiciOccupati(pEsistente.getCodiceAula())
        end
    end

    Gestore-->>Ctrl: List~Aula~ auleLibere
    deactivate Gestore

    Ctrl->>Ctrl: popolaTabellaAuleLibere(auleLibere)
    Ctrl-->>Operatore: visualizza aule disponibili (IU-02)
    deactivate Ctrl
```

---

#### 3.1.4 `UC-03`: Cancellazione aula con verifica prenotazioni attive (`A02`)

* **Riferimento ai casi d'uso e requisiti:** `UC-03`, `RF-AUL-03`, `RF-PER-02`, `IU-03`, `IU-05`, `A02`.
* **Precondizioni:** L'operatore ha selezionato un'aula esistente nella tabella della sezione *Gestione Aule*.
* **Postcondizioni:** Se l'aula non ha prenotazioni attive e l'operatore conferma l'operazione, l'aula è eliminata dall'archivio (conservando eventuali prenotazioni storiche concluse) e il file locale è aggiornato; in caso contrario l'archivio resta inalterato.
* **Stile di controllo:** **Centralizzato** in `GestoreArchivio`, con interazione di conferma mediata da `AuleController` (`IU-05`).
* **Descrizione del flusso:** Ottenuta la conferma esplicita dell'operatore (`IU-05`), `GestoreArchivio` verifica su tutte le prenotazioni dell'aula se ne esista almeno una attiva rispetto all'istante corrente (`p.isAttiva(now)`). Se presente (`alt`), l'operazione viene bloccata con `EntitaConPrenotazioniAttiveException`; altrimenti l'aula viene rimossa previa creazione dello snapshot Undo e salvataggio su file (`RF-PER-02`).

```mermaid
sequenceDiagram
    autonumber
    actor Operatore as Addetto di segreteria
    participant Ctrl as ctrl:AuleController
    participant Gestore as gestore:GestoreArchivio
    participant Pren as p:Prenotazione
    participant Repo as repo:ArchivioRepository
    participant MainCtrl as mainCtrl:MainController

    Operatore->>Ctrl: richiedeCancellazioneAula(codiceAula)
    activate Ctrl
    Ctrl->>Operatore: AlertHelper.richiediConferma("Conferma eliminazione aula") (IU-05)
    Operatore-->>Ctrl: conferma == true

    Ctrl->>Gestore: rimuoviAula(codiceAula)
    activate Gestore

    loop Per ogni prenotazione p associata a codiceAula
        Gestore->>Pren: isAttiva(now)
        activate Pren
        Pren-->>Gestore: attiva (boolean)
        deactivate Pren
    end

    alt Almeno una prenotazione attiva trovata (A02)
        Gestore-->>Ctrl: throws EntitaConPrenotazioniAttiveException
        Ctrl->>Operatore: AlertHelper.mostraErroreValidazione("Aula con prenotazioni attive") (IU-03)
    else Nessuna prenotazione attiva
        Gestore->>Gestore: creaSnapshotCorrente()
        Gestore->>Gestore: rimuoviDaIndiceAule(codiceAula)
        Gestore->>Repo: salva(ArchivioDati)
        activate Repo
        Repo-->>Gestore: salvataggio completato (RF-PER-02)
        deactivate Repo
        Gestore-->>Ctrl: rimozione completata
        deactivate Gestore
        Ctrl->>MainCtrl: aggiornaStatoUndo()
        Ctrl->>Ctrl: aggiornaTabellaAule()
        Ctrl-->>Operatore: mostra tabella aule aggiornata
    end
    deactivate Ctrl
```

---

#### 3.1.5 `UC-14`: Cancellazione di occorrenze di una serie ricorrente (`A06`)

* **Riferimento ai casi d'uso e requisiti:** `UC-14`, `RF-PRE-10`, `RF-PRE-11`, `RF-PER-02`, `IU-05`, `A05`, `A06`.
* **Precondizioni:** L'operatore ha selezionato una prenotazione con `isRicorrente() == true` (`idSerie != null`).
* **Postcondizioni:** Viene eliminata solo l'occorrenza selezionata oppure l'occorrenza selezionata insieme a tutte le successive della stessa serie; lo snapshot Undo registra l'intera operazione atomica (`A05`) e il file locale è aggiornato.
* **Stile di controllo:** **Centralizzato** in `GestoreArchivio`.
* **Descrizione del flusso:** `PrenotazioniController` rileva che la prenotazione selezionata appartiene a una serie e chiede all'operatore la modalità di eliminazione tramite `AlertHelper.richiediSceltaCancellazioneSerie()`. In base alla scelta (`alt`), invoca il metodo dedicato (`cancellaSoloOccorrenzaSerie` oppure `cancellaOccorrenzaESuccessiveSerie`), evitando l'accoppiamento per controllo.

```mermaid
sequenceDiagram
    autonumber
    actor Operatore as Addetto di segreteria
    participant Ctrl as ctrl:PrenotazioniController
    participant Gestore as gestore:GestoreArchivio
    participant Repo as repo:ArchivioRepository
    participant MainCtrl as mainCtrl:MainController

    Operatore->>Ctrl: richiedeCancellazione(prenotazioneSelezionata)
    activate Ctrl
    Ctrl->>Operatore: AlertHelper.richiediSceltaCancellazioneSerie() (IU-05)
    Operatore-->>Ctrl: scelta (SOLO_QUESTA / QUESTA_E_SUCCESSIVE / ANNULLA)

    alt scelta == SOLO_QUESTA (RF-PRE-10)
        Ctrl->>Gestore: cancellaSoloOccorrenzaSerie(idPrenotazione)
        activate Gestore
        Gestore->>Gestore: creaSnapshotCorrente()
        Gestore->>Gestore: rimuoviSingolaOccorrenzaDaIndici(idPrenotazione)
        Gestore->>Repo: salva(ArchivioDati)
        activate Repo
        Repo-->>Gestore: ok
        deactivate Repo
        Gestore-->>Ctrl: completato
        deactivate Gestore
    else scelta == QUESTA_E_SUCCESSIVE (RF-PRE-11)
        Ctrl->>Gestore: cancellaOccorrenzaESuccessiveSerie(idPrenotazione)
        activate Gestore
        Gestore->>Gestore: creaSnapshotCorrente()
        Gestore->>Gestore: rimuoviOccorrenzaESuccessiveDaIndici(idSerie, dataSelezionata)
        Gestore->>Repo: salva(ArchivioDati)
        activate Repo
        Repo-->>Gestore: ok
        deactivate Repo
        Gestore-->>Ctrl: completato
        deactivate Gestore
    end

    opt scelta != ANNULLA
        Ctrl->>MainCtrl: aggiornaStatoUndo()
        Ctrl->>Ctrl: aggiornaTabellaPrenotazioni()
        Ctrl-->>Operatore: aggiorna vista prenotazioni
    end
    deactivate Ctrl
```

---

#### 3.1.6 `UC-15`: Annullamento dell'ultima operazione (`RF-ARC-01`, `RF-ARC-02`)

* **Riferimento ai casi d'uso e requisiti:** `UC-15`, `RF-ARC-01`, `RF-ARC-02`, `RF-PER-02`, `IU-07`, `A05`.
* **Precondizioni:** `gestore.puoAnnullare() == true` (è stata eseguita almeno un'operazione di modifica dell'archivio nella sessione corrente e non è ancora stata annullata).
* **Postcondizioni:** Lo stato dell'archivio in memoria e sul file locale torna esattamente a quello precedente all'ultima operazione eseguita; `ultimoSnapshot` viene azzerato e il comando Undo viene disabilitato.
* **Stile di controllo:** **Centralizzato** in `GestoreArchivio`.
* **Descrizione del flusso:** Alla pressione del pulsante globale *Annulla* su `MainController`, `GestoreArchivio` ricostruisce gli indici dall'oggetto `ArchivioSnapshot`, salva immediatamente su file (`RF-PER-02`), imposta `ultimoSnapshot = null` e notifica la UI affinché disabiliti il pulsante (`IU-07`) e aggiorni la tabella corrente.

```mermaid
sequenceDiagram
    autonumber
    actor Operatore as Addetto di segreteria
    participant MainCtrl as mainCtrl:MainController
    participant Gestore as gestore:GestoreArchivio
    participant Snap as ultimoSnapshot:ArchivioSnapshot
    participant Repo as repo:ArchivioRepository

    Operatore->>MainCtrl: cliccaPulsanteUndo()
    activate MainCtrl
    MainCtrl->>Gestore: annullaUltimaOperazione()
    activate Gestore

    Gestore->>Snap: getAule(), getDocenti(), getPrenotazioni()
    activate Snap
    Snap-->>Gestore: collezioni ripristinate
    deactivate Snap

    Gestore->>Gestore: ricostruisciIndici(datiRipristinati)
    Gestore->>Repo: salva(ArchivioDati)
    activate Repo
    Repo-->>Gestore: salvataggio completato (RF-PER-02)
    deactivate Repo

    Gestore->>Gestore: ultimoSnapshot = null (RF-ARC-02)
    Gestore-->>MainCtrl: undo completato
    deactivate Gestore

    MainCtrl->>MainCtrl: aggiornaStatoUndo() [btnUndo.setDisable(true)]
    MainCtrl->>MainCtrl: aggiornaVistaCorrente()
    MainCtrl-->>Operatore: archivio ripristinato e comando Undo disabilitato (IU-07)
    deactivate MainCtrl
```

---

### 3.2 Diagramma delle Attività con Partizioni (Swimlanes)

* **Riferimento ai Business Flow e Casi d'Uso:** `BF-02` (*Gestione di una richiesta di prenotazione*: `UC-09`, `UC-10`, `UC-11`, `UC-16`).
* **Scopo:** Rappresentare il flusso operativo completo con cui l'addetto di segreteria gestisce una richiesta di prenotazione, evidenziando tramite partizioni (swimlanes) le responsabilità di ciascun componente tra **Operatore**, **Strato UI (`Controller`)**, **Strato Logico (`GestoreArchivio` & `ValidatoreDati`)** e **Strato Persistenza (`JsonFileArchivioRepository`)**.

```mermaid
flowchart TD
    subgraph SwimOperatore ["Addetto di Segreteria (Attore)"]
        Start([Inizio: Richiesta prenotazione ricevuta])
        SceltaRic{Verifica preventiva<br/>disponibilità?}
        InputRic[Imposta data, fascia 08:00-20:00<br/>e capienza minima]
        CompilaForm[Seleziona aula/docente censiti e<br/>compila dati singoli o ricorrenti]
    end

    subgraph SwimUI ["Strato UI (DisponibilitaController / PrenotazioniController)"]
        MostraLibere[Visualizza tabella aule libere - IU-02]
        ErrUI[Mostra alert errore o dettaglio<br/>conflitti - IU-03 / IU-04]
        AggUI[Aggiorna tabella prenotazioni<br/>e abilita comando Undo - IU-07]
    end

    subgraph SwimService ["Strato Logico (GestoreArchivio & ValidatoreDati)"]
        ValDisp{Intervallo e<br/>capienza validi?}
        CercaLibere[Calcola aule senza sovrapposizioni<br/>su prenotazioniPerData]
        ValPren{Dati conformi a<br/>RD-10..RD-15?}
        GenOcc[Genera occorrenza/e candidate]
        CheckConf{UC-16: Conflitti su<br/>aula o docente?}
        SnapReg[Cattura ArchivioSnapshot e<br/>aggiorna indici in memoria]
    end

    subgraph SwimPersist ["Strato Persistenza (JsonFileArchivioRepository)"]
        SalvaFile[Serializza UTF-8 su file temporaneo<br/>e sposta atomicamente - RF-PER-02]
    end

    Start --> SceltaRic
    SceltaRic -- Sì (UC-09) --> InputRic
    InputRic --> ValDisp
    ValDisp -- No --> ErrUI
    ErrUI --> CompilaForm
    ValDisp -- Sì --> CercaLibere
    CercaLibere --> MostraLibere
    MostraLibere --> CompilaForm

    SceltaRic -- No --> CompilaForm
    CompilaForm --> ValPren
    ValPren -- No --> ErrUI
    ValPren -- Sì --> GenOcc
    GenOcc --> CheckConf
    CheckConf -- Sì --> ErrUI
    CheckConf -- No --> SnapReg
    SnapReg --> SalvaFile
    SalvaFile --> AggUI
    AggUI --> Fine([Fine flusso prenotazione])
```

---

### 3.3 Diagrammi di Macchina a Stati

#### 3.3.1 Ciclo di vita di una `Prenotazione` (`A02`, `A05`, `A06`)

* **Scopo:** Descrivere le transizioni di stato di un'istanza di `Prenotazione` dal momento della creazione fino al superamento dell'orario di fine (che la trasforma da prenotazione *attiva* a prenotazione *conclusa/storica* ai fini del vincolo `A02`) o alla sua cancellazione/ripristino tramite Undo.

```mermaid
stateDiagram-v2
    [*] --> Attiva : confermaInserimento [dati validi && nessun conflitto] / generaId e salvaSnapshot

    state Attiva {
        [*] --> Singola : [idSerie == null]
        [*] --> ParteDiSerie : [idSerie != null]
    }

    Attiva --> Conclusa : scadenzaTemporale [oraCorrente >= oraFine nella data] / non blocca più cancellazione aula/docente (A02)
    Attiva --> Cancellata : cancellaPrenotazione [conferma operatore] / rimuoviDaArchivio e salvaFile
    Conclusa --> Cancellata : cancellaPrenotazione [conferma operatore] / rimuoviDaArchivio e salvaFile

    Cancellata --> Attiva : annullaUltimaOperazione (UC-15) [undo disponibile && non ancora scaduta] / ripristinaDaSnapshot
    Cancellata --> Conclusa : annullaUltimaOperazione (UC-15) [undo disponibile && già scaduta] / ripristinaDaSnapshot

    Conclusa --> [*]
    Cancellata --> [*]
```

#### 3.3.2 Stato del meccanismo di Undo in `GestoreArchivio` (`RF-ARC-01`, `RF-ARC-02`, `IU-07`)

* **Scopo:** Formalizzare il comportamento a singolo livello dell'annullamento (`RF-ARC-02`) e la sincronizzazione con l'abilitazione del comando grafico `IU-07`.

```mermaid
stateDiagram-v2
    [*] --> NessunUndoDisponibile : avvioApplicazione / ultimoSnapshot = null, btnUndo disabilitato

    NessunUndoDisponibile --> UndoDisponibile : eseguiMutazioneArchivio (inserimento / modifica / cancellazione) / salva ultimoSnapshot, abilita btnUndo

    UndoDisponibile --> UndoDisponibile : eseguiNuovaMutazioneArchivio / sovrascrive ultimoSnapshot con nuovo stato precedente

    UndoDisponibile --> NessunUndoDisponibile : annullaUltimaOperazione (UC-15) / ripristina stato, salva file, ultimoSnapshot = null, disabilita btnUndo
```

---

## 4. Verifica di consistenza e Matrice di tracciabilità completa

### 4.1 Verifica di consistenza tra viste statiche, dinamiche e architetturali

Prima del rilascio del documento è stata eseguita una verifica incrociata sistematica tra le tre sezioni:

1. **Coerenza Package – Classi:** Ogni classe e interfaccia menzionata nei diagrammi statici e dinamici appartiene univocamente a uno dei quattro package definiti nella Sezione 1 (`ui`, `service`, `persistence`, `model`), garantendo la totale assenza di import verso `javafx.*` nei package `model`, `service` e `persistence` (`RNF-03`).
2. **Coerenza Diagrammi di Sequenza – Diagrammi delle Classi:** Ogni messaggio inviato a un partecipante nei diagrammi della Sezione 3.1 corrisponde esattamente per nome, parametri e visibilità a un metodo dichiarato nella relativa classe della Sezione 2.1 (es. `GestoreArchivio#inizializzaDaRepository`, `GestoreArchivio#inserisciPrenotazioneRicorrente`, `GestoreArchivio#verificaSovrapposizioni`, `GestoreArchivio#cercaAuleDisponibili`, `GestoreArchivio#rimuoviAula`, `GestoreArchivio#cancellaSoloOccorrenzaSerie`, `GestoreArchivio#cancellaOccorrenzaESuccessiveSerie`, `GestoreArchivio#annullaUltimaOperazione`).
3. **Navigabilità e Relazioni UML:** Ogni chiamata tra oggetti nei diagrammi di sequenza avviene lungo un'associazione, composizione, riferimento iniettato nel costruttore o istanziazione locale documentata nel modello statico, senza duplicazione sintattica tra attributi interni e frecce di associazione.

---

### 4.2 Matrice di tracciabilità (SRS – Design – Test)

La tabella seguente completa la matrice della Sezione 5 del SRS collegando ogni assunzione (`A*`), requisito (`RF-*`, `RD-*`, `IU-*`, `RNF-*`), vincolo (`VIN-*`) e caso d'uso (`UC-*`) ai rispettivi **componenti progettati (Package / Classe / Metodo)** e ai casi di test pianificati:

| Codice | Categoria | Priorità | Casi d'Uso Correlati | Componenti Progettati (Package / Classe / Metodo) | Casi di Test Pianificati |
| :--- | :--- | :---: | :--- | :--- | :--- |
| **A01** | Assunzione (Anagrafiche) | **Media** | `UC-02`, `UC-06` | `model.Aula` (`codice` final, assenza `setCodice`), `model.Docente` (`email` final, assenza `setEmail`), `service.GestoreArchivio#modificaAula`, `#modificaDocente` | `TestArchivio#modificaAula_codiceInvariato`, `TestArchivio#modificaDocente_emailInvariata` |
| **A02** | Assunzione (Integrità) | **Alta** | `UC-03`, `UC-07` | `model.Prenotazione#isAttiva`, `#aggiornaSnapshotAnagrafica`, `service.GestoreArchivio#rimuoviAula`, `#rimuoviDocente` | `TestArchivio#rimuoviAula_conPrenotazioniAttive_rifiutata`, `TestArchivio#rimuoviAula_soloPrenotazioniPassate_ok`, `TestArchivio#rimuoviDocente_conPrenotazioniAttive_rifiutata`, `TestArchivio#rimuoviDocente_soloPrenotazioniPassate_ok` |
| **A03** | Assunzione (Temporale) | **Alta** | `UC-09`, `UC-16` | `model.Prenotazione#siSovrapponeA`, `service.ValidatoreDati#validaIntervalloOrario` | `TestPrenotazione#sovrapposizione_casiLimite`, `TestPrenotazione#adiacenti_nonInConflitto` |
| **A04** | Assunzione (Ricorrenza) | **Alta** | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente`, `#generaOccorrenzeSettimanali` | `TestArchivio#serieSettimanale_generaOccorrenzeAttese` |
| **A05** | Assunzione (Integrità Serie) | **Alta** | `UC-11`, `UC-15`, `UC-16` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente`, `#annullaUltimaOperazione`, `model.ArchivioSnapshot` | `TestArchivio#serieConConflitto_rifiutataAtomicamente`, `TestArchivio#undoSerie_ripristinaTutteLeOccorrenze` |
| **A06** | Assunzione (Cancellazione Serie) | **Alta** | `UC-14` | `service.GestoreArchivio#cancellaSoloOccorrenzaSerie`, `#cancellaOccorrenzaESuccessiveSerie` | `TestArchivio#cancellaSerie_daOccorrenzaSelezionata` |
| **A07** | Assunzione (Temporale) | **Alta** | `UC-10`, `UC-11` | `service.ValidatoreDati#validaPrenotazione`, `persistence.JsonFileArchivioRepository#carica` | `TestPrenotazione#inserimentoNelPassato_rifiutato`, `TestPersistenza#caricaPrenotazioniStoriche_ok` |
| **A08** | Assunzione (Dominio) | **Media** | `UC-10`, `UC-11` | `model.TipoAttivita` (`LEZIONE`, `ESAME`, `SEMINARIO`, `ALTRO`) | `TestPrenotazione#tipoAttivita_soloValoriAmmessi` |
| **A09** | Assunzione (Ricerca e Filtri) | **Media** | `UC-12` | `service.GestoreArchivio#filtraPrenotazioni` | `TestArchivio#filtraPrenotazioni_dataEsatta` |
| **A10** | Assunzione (Persistenza) | **Alta** | — *(Avvio)* | `persistence.JsonFileArchivioRepository#carica`, `#rinominaFileCorrotto`, `model.EsitoCaricamento`, `ui.AlertHelper#mostraAvvisoFileCorrotto` | `TestPersistenza#fileCorrotto_nonSovrascritto`, `TestPersistenza#fileCorrotto_rinominatoConTimestamp` |
| **RF-AUL-01** | Gestione Aule | **Alta** | `UC-01` | `service.GestoreArchivio#inserisciAula`, `model.Aula#Aula` | `TestArchivio#inserisciAula_ok`, `TestArchivio#inserisciAula_codiceDuplicato` |
| **RF-AUL-02** | Gestione Aule | **Media** | `UC-02` | `service.GestoreArchivio#modificaAula`, `model.Aula#setNome`, `#setEdificio`, `#setPiano`, `#setCapienza` | `TestArchivio#modificaAula_ok` |
| **RF-AUL-03** | Gestione Aule | **Alta** | `UC-03` | `service.GestoreArchivio#rimuoviAula` | `TestArchivio#rimuoviAula_ok` |
| **RF-AUL-04** | Gestione Aule | **Alta** | `UC-04` | `service.GestoreArchivio#getTutteLeAule`, `#cercaAule` | `TestArchivio#elencoAule_completo` |
| **RF-AUL-05** | Gestione Aule | **Media** | `UC-04` | `service.GestoreArchivio#cercaAule` | `TestArchivio#cercaAule_sottostringaCodice`, `TestArchivio#cercaAule_sottostringaNome_caseInsensitive` |
| **RF-AUL-06** | Gestione Aule | **Media** | `UC-04` | `service.GestoreArchivio#cercaAule` | `TestArchivio#cercaAule_capienzaMinima` |
| **RF-AUL-07** | Gestione Aule | **Media** | `UC-04` | `service.GestoreArchivio#cercaAule` | `TestArchivio#cercaAule_criteriCombinatiAND` |
| **RF-DOC-01** | Gestione Docenti | **Alta** | `UC-05` | `service.GestoreArchivio#inserisciDocente`, `model.Docente#Docente` | `TestArchivio#inserisciDocente_ok`, `TestArchivio#inserisciDocente_emailDuplicata` |
| **RF-DOC-02** | Gestione Docenti | **Media** | `UC-06` | `service.GestoreArchivio#modificaDocente`, `model.Docente#setNome`, `#setCognome` | `TestArchivio#modificaDocente_ok` |
| **RF-DOC-03** | Gestione Docenti | **Alta** | `UC-07` | `service.GestoreArchivio#rimuoviDocente` | `TestArchivio#rimuoviDocente_ok` |
| **RF-DOC-04** | Gestione Docenti | **Alta** | `UC-08` | `model.Docente#compareTo`, `service.GestoreArchivio#getTuttiIDocenti` | `TestArchivio#elencoDocenti_ordinatoCognomeNome` |
| **RF-DOC-05** | Gestione Docenti | **Media** | `UC-08` | `service.GestoreArchivio#cercaDocenti` | `TestArchivio#cercaDocenti_perCognome`, `TestArchivio#cercaDocenti_perEmail` |
| **RF-PRE-01** | Gestione Prenotazioni | **Alta** | `UC-09` | `service.GestoreArchivio#cercaAuleDisponibili`, `ui.DisponibilitaController#eseguiRicercaDisponibilita` | `TestArchivio#auleLibere_fasciaOraria`, `TestArchivio#auleLibere_conCapienzaMinima` |
| **RF-PRE-02** | Gestione Prenotazioni | **Alta** | `UC-10` | `service.GestoreArchivio#inserisciPrenotazioneSingola`, `model.Prenotazione#Prenotazione` | `TestArchivio#inserisciPrenotazioneSingola_ok` |
| **RF-PRE-03** | Gestione Prenotazioni | **Alta** | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestArchivio#inserisciPrenotazioneRicorrente_ok` |
| **RF-PRE-04** | Gestione Prenotazioni | **Alta** | `UC-16` | `service.GestoreArchivio#verificaSovrapposizioni`, `model.Prenotazione#siSovrapponeA`, `#riguardaStessaAulaODocente` | `TestArchivio#conflittoAula_rilevato`, `TestArchivio#conflittoDocente_rilevato` |
| **RF-PRE-05** | Gestione Prenotazioni | **Alta** | `UC-16` | `service.GestoreArchivio#inserisciPrenotazioneSingola`, `#inserisciPrenotazioneRicorrente` | `TestArchivio#conflitto_archivioInvariato` |
| **RF-PRE-06** | Gestione Prenotazioni | **Alta** | `UC-16` | `service.GestoreArchivio#verificaSovrapposizioni`, `model.ConflittoPrenotazione`, `model.ConflittoPrenotazioneException` | `TestArchivio#conflitto_restituisceTutteLePrenotazioniInConflitto` |
| **RF-PRE-07** | Gestione Prenotazioni | **Alta** | `UC-12` | `model.Prenotazione#compareTo`, `service.GestoreArchivio#getTutteLePrenotazioni` | `TestArchivio#elencoPrenotazioni_ordineCronologico` |
| **RF-PRE-08** | Gestione Prenotazioni | **Media** | `UC-12` | `service.GestoreArchivio#filtraPrenotazioni`, `ui.PrenotazioniController#applicaFiltriPrenotazioni` | `TestArchivio#filtraPrenotazioni_perAula`, `TestArchivio#filtraPrenotazioni_perDocente`, `TestArchivio#filtraPrenotazioni_perData`, `TestArchivio#filtraPrenotazioni_filtriCombinatiAND` |
| **RF-PRE-09** | Gestione Prenotazioni | **Alta** | `UC-13` | `service.GestoreArchivio#cancellaPrenotazioneSingola` | `TestArchivio#cancellaPrenotazioneSingola_ok` |
| **RF-PRE-10** | Gestione Prenotazioni | **Alta** | `UC-14` | `service.GestoreArchivio#cancellaSoloOccorrenzaSerie` | `TestArchivio#cancellaSoloOccorrenza_ok` |
| **RF-PRE-11** | Gestione Prenotazioni | **Alta** | `UC-14` | `service.GestoreArchivio#cancellaOccorrenzaESuccessiveSerie` | `TestArchivio#cancellaOccorrenzaESuccessive_ok` |
| **RF-PER-01** | Persistenza | **Alta** | — *(Avvio)* | `service.GestoreArchivio#inizializzaDaRepository`, `persistence.JsonFileArchivioRepository#carica` | `TestPersistenza#caricaArchivio_ok` |
| **RF-PER-02** | Persistenza | **Alta** | — *(Mutazioni)* | `service.GestoreArchivio#persistiStatoCorrente`, `persistence.JsonFileArchivioRepository#salva` | `TestPersistenza#salvaDopoInserimento`, `TestPersistenza#salvaDopoModifica`, `TestPersistenza#salvaDopoCancellazione`, `TestPersistenza#salvaDopoUndo` |
| **RF-ARC-01** | Gestione Archivio | **Media** | `UC-15` | `service.GestoreArchivio#annullaUltimaOperazione`, `#creaSnapshotCorrente`, `model.ArchivioSnapshot` | `TestArchivio#undoUltimaOperazione_ok`, `TestArchivio#undoCancellazioneSerie_ripristinaTutto` |
| **RF-ARC-02** | Gestione Archivio | **Media** | `UC-15` | `service.GestoreArchivio#puoAnnullare`, `#annullaUltimaOperazione` | `TestArchivio#undoSecondoConsecutivo_nonConsentito` |
| **RD-01** | Dati (Validazione) | **Alta** | `UC-01` | `service.ValidatoreDati#normalizzaTesto`, `#validaAula`, `model.Aula#Aula` | `TestAula#codice_vuotoRifiutato`, `TestAula#codice_trimmed` |
| **RD-02** | Dati (Unicità) | **Alta** | `UC-01` | `service.GestoreArchivio#inserisciAula`, `model.Aula#equals` | `TestArchivio#codiceAula_unicoCaseInsensitive` |
| **RD-03** | Dati (Validazione) | **Alta** | `UC-01`, `UC-02` | `service.ValidatoreDati#validaAula`, `#validaModificaAula` | `TestAula#nomeEdificio_vuotiRifiutati` |
| **RD-04** | Dati (Validazione) | **Alta** | `UC-01`, `UC-02` | `service.ValidatoreDati#validaAula`, `#validaModificaAula` | `TestAula#capienza_nonPositivaRifiutata` |
| **RD-05** | Dati (Validazione) | **Media** | `UC-01`, `UC-02` | `model.Aula#Aula`, `#setPiano` | `TestAula#piano_negativoAmmesso` |
| **RD-06** | Dati (Validazione) | **Media** | `UC-04`, `UC-09` | `service.ValidatoreDati#validaCapienzaMinima` | `TestArchivio#capienzaMinima_negativaRifiutata` |
| **RD-07** | Dati (Validazione) | **Alta** | `UC-05` | `service.ValidatoreDati#validaDocente` | `TestDocente#email_formatoNonValido`, `TestDocente#email_parteLocaleVuota_rifiutata`, `TestDocente#email_dominioNonUnisa_rifiutata` |
| **RD-08** | Dati (Unicità) | **Alta** | `UC-05` | `service.GestoreArchivio#inserisciDocente`, `model.Docente#equals` | `TestArchivio#emailDocente_unicaCaseInsensitive` |
| **RD-09** | Dati (Validazione) | **Alta** | `UC-05`, `UC-06` | `service.ValidatoreDati#validaDocente`, `#validaModificaDocente` | `TestDocente#nomeCognome_vuotiRifiutati` |
| **RD-10** | Dati (Validazione) | **Alta** | `UC-10`, `UC-11` | `service.ValidatoreDati#validaPrenotazione`, `model.TipoAttivita` | `TestPrenotazione#tipoAttivita_nonAmmessoRifiutato` |
| **RD-11** | Dati (Validazione) | **Alta** | `UC-10`, `UC-11` | `service.ValidatoreDati#validaPrenotazione` | `TestPrenotazione#denominazione_vuotaRifiutata` |
| **RD-12** | Dati (Temporale) | **Alta** | `UC-09`, `UC-10`, `UC-11` | `service.ValidatoreDati#validaIntervalloOrario` | `TestPrenotazione#oraInizio_nonPrecedenteOraFine_rifiutata` |
| **RD-13** | Dati (Temporale) | **Alta** | `UC-10`, `UC-11` | `service.ValidatoreDati#validaPrenotazione` | `TestPrenotazione#orarioPassatoOggi_rifiutato` |
| **RD-14** | Dati (Ricorrenza) | **Alta** | `UC-11` | `service.ValidatoreDati#validaRicorrenza` | `TestArchivio#dataFineRicorrenza_precedenteRifiutata` |
| **RD-15** | Dati (Temporale) | **Alta** | `UC-09`, `UC-10`, `UC-11` | `service.ValidatoreDati#validaIntervalloOrario` | `TestPrenotazione#orariFuoriFascia_rifiutati`, `TestPrenotazione#orariEstremiFascia_ammessi` |
| **IU-01** | Interfaccia Utente | **Alta** | — *(Navigazione)* | `ui.MainController#mostraSezionePrenotazioni`, `#mostraSezioneDisponibilita`, `#mostraSezioneAule`, `#mostraSezioneDocenti` | Verifica manuale GUI |
| **IU-02** | Interfaccia Utente | **Alta** | `UC-04`, `UC-08`, `UC-09`, `UC-12` | `ui.AuleController`, `ui.DocentiController`, `ui.DisponibilitaController`, `ui.PrenotazioniController`, `model.Prenotazione#isRicorrente` | Verifica manuale GUI |
| **IU-03** | Interfaccia Utente | **Alta** | `UC-01`…`UC-11` | `ui.AlertHelper#mostraErroreValidazione` | Verifica manuale GUI |
| **IU-04** | Interfaccia Utente | **Alta** | `UC-10`, `UC-11`, `UC-16` | `ui.AlertHelper#mostraErroreConflitti`, `model.ConflittoPrenotazione` | Verifica manuale GUI |
| **IU-05** | Interfaccia Utente | **Media** | `UC-03`, `UC-07`, `UC-13`, `UC-14` | `ui.AlertHelper#richiediConferma`, `#richiediSceltaCancellazioneSerie` | Verifica manuale GUI |
| **IU-06** | Interfaccia Utente | **Media** | `UC-10`, `UC-11`, `UC-12` | `ui.PrenotazioniController`, `ui.DisponibilitaController`, `service.GestoreArchivio#getCodiciAuleStoricheEAttive`, `#getEmailDocentiStoriciEAttivi` | Verifica manuale GUI |
| **IU-07** | Interfaccia Utente | **Media** | `UC-15` | `ui.MainController#aggiornaStatoUndo`, `#gestisciUndo` | Verifica manuale GUI |
| **RNF-01** | Non Funzionale | **Alta** | — *(Persistenza)* | `persistence.JsonFileArchivioRepository#carica`, `#salva` (`StandardCharsets.UTF_8`) | `TestPersistenza#fileAssente_archivioVuoto`, `TestPersistenza#encodingUTF8_caratteriAccentati` |
| **RNF-02** | Non Funzionale | **Alta** | — *(Tolleranza guasti)* | `persistence.JsonFileArchivioRepository#carica`, `#salva`, `#rinominaFileCorrotto` | `TestPersistenza#fileCorrotto_nonAlterato`, `TestPersistenza#permessiNegati_errore` |
| **RNF-03** | Non Funzionale | **Alta** | — *(Architettura)* | Separazione package `model`, `service`, `persistence` da `ui` | Ispezione degli `import` nei package modello/logica/persistenza |
| **RNF-04** | Non Funzionale | **Alta** | — *(Testabilità)* | `service.GestoreArchivio`, `service.ValidatoreDati`, `persistence.JsonFileArchivioRepository` | `mvn test` |
| **RNF-05** | Non Funzionale | **Media** | — *(Prestazioni)* | `service.GestoreArchivio` (`aulePerCodice`, `docentiPerEmail`, `prenotazioniPerData`) | `TestPrestazioni#auleLibere_20000Prenotazioni`, `TestPrestazioni#verificaConflitti_20000Prenotazioni`, `TestPrestazioni#filtraggio_20000Prenotazioni` |
| **RNF-06** | Non Funzionale | **Media** | — *(Portabilità)* | `persistence.JsonFileArchivioRepository` (`java.nio.file.Path`, `UTF-8`), `pom.xml` (Java 17+) | Build, `mvn test` e avvio GUI su Windows, Linux e macOS |
| **VIN-01** | Vincolo Progetto | **Massima** | — *(Trasversale)* | Tutti i sorgenti `.java` in `src/main/java/it/unisa/diemslot/...` | Verifica `pom.xml` (Java 17+) |
| **VIN-02** | Vincolo Progetto | **Massima** | — *(Trasversale)* | Package `it.unisa.diemslot.ui` (`DIEMSlotApp`, `*Controller`) | Verifica `pom.xml` (JavaFX) |
| **VIN-03** | Vincolo Progetto | **Massima** | — *(Trasversale)* | Struttura standard Apache Maven (`pom.xml`, `src/main`, `src/test`) | `mvn clean compile` |
| **VIN-04** | Vincolo Progetto | **Massima** | — *(Trasversale)* | Suite JUnit 5 in `src/test/java/it/unisa/diemslot/...` | `mvn test` (report) |
| **VIN-05** | Vincolo Progetto | **Massima** | — *(Trasversale)* | `persistence.JsonFileArchivioRepository` (solo file locale, nessun DBMS) | `TestPersistenza#salvataggioSuFileLocale`, verifica assenza dipendenze DBMS |
| **VIN-06** | Vincolo Progetto | **Massima** | — *(Trasversale)* | Commenti Doxygen su tutte le classi e i metodi pubblici di `model`, `persistence`, `service`, `ui` | Generazione Doxygen senza warning |
| **VIN-07** | Vincolo Progetto | **Massima** | — *(Trasversale)* | Repository GitHub pubblico con documentazione SRS, SDD e sorgenti versionati | Verifica repository GitHub pubblico, SRS/SDD versionati e cronologia commit |