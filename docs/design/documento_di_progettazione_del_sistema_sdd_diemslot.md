# DIEMSlot — Documento di Progettazione del Sistema (SDD)

| Metadati Documento | Dettagli |
| :--- | :--- |
| **Progetto** | DIEMSlot — Sistema di Gestione e Prenotazione di Aule Universitarie |
| **Corso** | Ingegneria del Software — DIEM, Università degli Studi di Salerno |
| **Versione** | 2.5 (Versione finale) |
| **Riferimento** | Documento di Specifica dei Requisiti (SRS) v1.4 |

Il presente documento descrive la progettazione dell'architettura, dei dati, del comportamento e dell'interfaccia utente di **DIEMSlot**, sulla base dei requisiti definiti nell'SRS v1.4. La soluzione è pensata per un'applicazione desktop monoutente e privilegia una struttura chiara e semplice da realizzare. L'Appendice A collega i requisiti alle classi implementate e ai relativi test.

---

## Indice

1. [Architettura del sistema](#1-architettura-del-sistema)
   - [1.1 Moduli principali e responsabilità](#11-moduli-principali-e-responsabilità)
   - [1.2 Diagramma dei package e analisi delle dipendenze](#12-diagramma-dei-package-e-analisi-delle-dipendenze)
   - [1.3 Scelte architetturali principali](#13-scelte-architetturali-principali)
   - [1.4 Soddisfacimento dei requisiti non funzionali e vincoli](#14-soddisfacimento-dei-requisiti-non-funzionali-e-vincoli)
2. [Modello statico](#2-modello-statico)
   - [2.1 Diagrammi delle classi](#21-diagrammi-delle-classi)
   - [2.2 Descrizione delle classi e specifica dei contratti](#22-descrizione-delle-classi-e-specifica-dei-contratti)
   - [2.3 Formato di persistenza su file locale (`java.io`)](#23-formato-di-persistenza-su-file-locale-javaio)
   - [2.4 Scelte progettuali: coesione, accoppiamento e principi di buona progettazione](#24-scelte-progettuali-coesione-accoppiamento-e-principi-di-buona-progettazione)
3. [Modello dinamico](#3-modello-dinamico)
   - [3.1 Schema delle operazioni di modifica (Diagramma di Attività)](#31-schema-delle-operazioni-di-modifica-diagramma-di-attività)
   - [3.2 Avvio dell'applicazione e caricamento dell'archivio (Diagramma di Sequenza)](#32-avvio-dellapplicazione-e-caricamento-dellarchivio-diagramma-di-sequenza)
   - [3.3 Inserimento di una prenotazione ricorrente e verifica sovrapposizioni (Diagramma di Sequenza)](#33-inserimento-di-una-prenotazione-ricorrente-e-verifica-sovrapposizioni-diagramma-di-sequenza)
   - [3.4 Ricerca delle aule disponibili (Diagramma di Sequenza)](#34-ricerca-delle-aule-disponibili-diagramma-di-sequenza)
   - [3.5 Cancellazione di un'aula con verifica prenotazioni attive (Diagramma di Sequenza)](#35-cancellazione-di-unaula-con-verifica-prenotazioni-attive-diagramma-di-sequenza)
   - [3.6 Cancellazione di occorrenze di una serie ricorrente (Diagramma di Sequenza)](#36-cancellazione-di-occorrenze-di-una-serie-ricorrente-diagramma-di-sequenza)
   - [3.7 Annullamento dell'ultima operazione — Undo (Diagramma a Stati)](#37-annullamento-dellultima-operazione--undo-diagramma-a-stati)
4. [Design dell'interfaccia utente](#4-design-dellinterfaccia-utente)
   - [4.1 Mappa di navigazione](#41-mappa-di-navigazione)
   - [4.2 Finestra principale, Sidebar e Sezione Prenotazioni](#42-finestra-principale-sidebar-e-sezione-prenotazioni)
   - [4.3 Pannello Nuova Prenotazione e Dialog Conflitti](#43-pannello-nuova-prenotazione-e-dialog-conflitti)
   - [4.4 Sezione Docenti](#44-sezione-docenti)
   - [4.5 Sezione Aule e Verifica Disponibilità](#45-sezione-aule-e-verifica-disponibilità)
   - [4.6 Finestre di dialogo e conferma (`DialogHelper`)](#46-finestre-di-dialogo-e-conferma-dialoghelper)
- [Appendice A — Matrice di tracciabilità](#appendice-a--matrice-di-tracciabilità)

---

## 1. Architettura del sistema

**DIEMSlot** è un'applicazione desktop monoutente realizzata in Java 17 con interfaccia grafica JavaFX e sistema di build Apache Maven (`VIN-01`…`VIN-04`). L'intero archivio (aule, docenti e prenotazioni) è mantenuto in memoria centrale e salvato su un file locale in codifica UTF-8 al termine di ogni modifica (`VIN-05`, `RNF-01`, `RF-PER-02`). L'assenza di concorrenza multiutente e di database remoti consente di adottare una struttura a livelli semplice e modulare, in cui tutta la logica applicativa è verificabile con test automatici senza avviare la grafica.

### 1.1 Moduli principali e responsabilità

Il codice sorgente è organizzato sotto il package radice `it.unisa.diemslot` (che ospita le classi di avvio) e suddiviso in cinque sottopackage funzionali:

| Package | Responsabilità | Classi / Interfacce contenute | Dipendenze |
| :--- | :--- | :--- | :--- |
| `it.unisa.diemslot` | **Avvio applicazione:** inizializza il repository su file, il gestore dell'archivio e la finestra principale JavaFX (`BF-01`). | `App`, `Launcher` | `ui`, `service`, `persistence`, JavaFX |
| `it.unisa.diemslot.ui` | **Interfaccia grafica:** gestisce la schermata JavaFX (`MainView.fxml`), gli eventi utente, il passaggio tra viste e le finestre di avviso, conflitto e conferma (`IU-01`…`IU-07`). Non contiene regole di dominio. | `MainController`, `DialogHelper`, `SceltaCancellazioneSerie` | `service`, `model`, `exception`, JavaFX |
| `it.unisa.diemslot.service` | **Logica applicativa:** gestisce i casi d'uso (`UC-01`…`UC-16`), controlla i vincoli tra dati, crea le prenotazioni ricorrenti, rileva i conflitti e gestisce l'Undo. | `GestoreArchivio`, `VerificatoreConflitti` | `model`, `persistence` (interfaccia `ArchivioRepository`), `exception` |
| `it.unisa.diemslot.persistence` | **Salvataggio su disco:** legge e scrive l'archivio su un file locale UTF-8 tramite Java I/O (`java.io`) e gestisce file assenti o danneggiati. | `ArchivioRepository` (interfaccia), `FileArchivioRepository` | `model`, `exception`, JDK (`java.io`, `java.nio.file`, `java.time`) |
| `it.unisa.diemslot.model` | **Dati del dominio:** definisce le entità (`Aula`, `Docente`, `Prenotazione`), l'enumerazione `TipoAttivita`, il contenitore `Archivio` e la classe `ConflittoPrenotazione`. Contiene i controlli sui singoli campi e il calcolo delle sovrapposizioni. | `Aula`, `Docente`, `Prenotazione`, `TipoAttivita`, `Archivio`, `ConflittoPrenotazione` | `exception` e JDK (`java.time`, `java.util`) |
| `it.unisa.diemslot.exception` | **Gestione errori:** raccoglie le 3 eccezioni non controllate usate per segnalare dati non validi, conflitti di prenotazione ed errori di lettura/scrittura su file. | `DiemSlotException`, `ConflittoPrenotazioneException`, `PersistenzaException` | `model` (solo `ConflittoPrenotazione`) e JDK |

### 1.2 Diagramma dei package e analisi delle dipendenze

```mermaid
flowchart TB
    ROOT["it.unisa.diemslot<br/>App, Launcher"]
    UI["it.unisa.diemslot.ui<br/>MainController, DialogHelper, SceltaCancellazioneSerie"]
    SV["it.unisa.diemslot.service<br/>GestoreArchivio, VerificatoreConflitti"]
    PE["it.unisa.diemslot.persistence<br/>ArchivioRepository, FileArchivioRepository"]
    MO["it.unisa.diemslot.model<br/>Aula, Docente, Prenotazione, TipoAttivita, Archivio, ConflittoPrenotazione"]
    EX["it.unisa.diemslot.exception<br/>DiemSlotException, ConflittoPrenotazioneException, PersistenzaException"]

    ROOT -.->|inizializza vista| UI
    ROOT -.->|crea e avvia| SV
    ROOT -.->|crea FileArchivioRepository| PE
    UI -.->|invoca operazioni| SV
    UI -.->|legge dati| MO
    UI -.->|gestisce errori| EX
    SV -.->|usa ArchivioRepository| PE
    SV -.->|gestisce e interroga| MO
    SV -.->|usa eccezioni| EX
    PE -.->|legge e salva| MO
    PE -.->|segnala errori su file| EX
    EX -.->|trasporta conflitti| MO
```

**Commento sulle dipendenze.** Le frecce tratteggiate indicano le relazioni di utilizzo tra i moduli applicativi, prive di dipendenze circolari tra i livelli:
- **`model`** contiene le entità principali e le regole di validazione sui singoli campi; non dipende né da JavaFX né dal salvataggio su file.
- **`persistence`** dipende da `model` per serializzare e ricostruire `Archivio` e le relative entità.
- **`service`** dipende da `model` e dall'interfaccia `ArchivioRepository`, rimanendo disaccoppiato dall'implementazione concreta su file system.
- **`ui`** dipende esclusivamente da `service`, `model`, `exception` e JavaFX, senza accedere direttamente a `persistence`.
- **`it.unisa.diemslot`** (`App`, `Launcher`) funge da *composition root*: istanzia `FileArchivioRepository`, lo inietta in `GestoreArchivio` e collega quest'ultimo a `MainController`.

### 1.3 Scelte architetturali principali

| Scelta | Componenti coinvolti | Ruolo e motivazione progettuale |
| :--- | :--- | :--- |
| **Struttura a livelli** | `ui`, `service`, `model`, `persistence` | Separa interfaccia grafica, logica applicativa, dati del dominio e persistenza su file in moduli distinti. |
| **Model-View-Controller (MVC)** | *Model:* `model` + `GestoreArchivio`<br>*View:* `/fxml/MainView.fxml` + `DialogHelper`<br>*Controller:* `MainController` | Separa il layout grafico (FXML) dalla gestione degli eventi utente (`MainController`) e dalla logica di business (`GestoreArchivio`). |
| **Punto di accesso unico** | `GestoreArchivio` | Raccoglie tutte le operazioni disponibili per l'interfaccia grafica in un'unica classe facciata, incapsulando la gestione interna delle collezioni, dei conflitti e del salvataggio. |
| **Astrazione della persistenza** | `ArchivioRepository`, `FileArchivioRepository` | Consente alla logica applicativa di caricare e salvare i dati tramite un'interfaccia a due metodi, permettendo nei test JUnit di sostituire il file con un repository in memoria. |
| **Stream Java I/O** | `FileArchivioRepository` | Utilizza `BufferedReader`, `BufferedWriter` e `PrintWriter` su stream `FileInputStream`/`FileOutputStream` con `StandardCharsets.UTF_8` (`RNF-01`, `VIN-05`), senza librerie esterne. |
| **Backup e rollback per Undo** | `GestoreArchivio` (`corrente`, `precedente`) e `Archivio.copia()` | Crea una copia `backup` prima di ogni modifica: se il salvataggio su file fallisce, ripristina `corrente = backup`; se riesce, aggiorna `precedente = backup` abilitando l'Undo (`RF-ARC-01`, `RF-ARC-02`). |
| **Iniezione delle dipendenze** | Costruttore di `GestoreArchivio(ArchivioRepository, Clock)` | Riceve dall'esterno sia il repository sia l'orologio (`java.time.Clock`), così nei test è possibile fissare data e ora per verificare prenotazioni attive o future (`A02`). |

### 1.4 Soddisfacimento dei requisiti non funzionali e vincoli

- **Codifica UTF-8 e primo avvio (`RNF-01`):** `FileArchivioRepository` usa `StandardCharsets.UTF_8` in lettura e scrittura e restituisce un `Archivio` vuoto se il file non esiste ancora.
- **Gestione errori su file (`RNF-02`, `A10`):** Se all'avvio il file risulta danneggiato (intestazione errata, campi mancanti, dati malformati o righe extra), `FileArchivioRepository.carica()` chiude lo stream e nel blocco `finally` rinomina il file in `<nome>_corrotto_<yyyyMMdd_HHmmss>`, sollevando `PersistenzaException` con `archivioCorrotto = true`. `GestoreArchivio.inizializza()` intercetta l'anomalia, avvia con un archivio vuoto e segnala ad `App` di mostrare un avviso all'utente (`DialogHelper.mostraErrore`). Se invece si verifica un `IOException` di sistema, viene sollevata `PersistenzaException` con `archivioCorrotto = false` lasciando intatto il file originale.
- **Separazione dalla grafica e testabilità (`RNF-03`, `RNF-04`, `VIN-04`):** I package `model`, `service`, `persistence` ed `exception` non contengono alcun riferimento a JavaFX, permettendo di eseguire tutta la suite JUnit tramite `mvn test`.
- **Prestazioni (`RNF-05`):** Le ricerche operano direttamente sulle collezioni in memoria (`LinkedHashMap` e `ArrayList`). Il rispetto della soglia massima di 1 secondo per ricerca disponibilità, filtraggio e verifica conflitti viene verificato con test su un archivio di **100 aule, 500 docenti e 20.000 prenotazioni** su un PC desktop standard (dual-core o superiore, almeno 4 GB di RAM).
- **Portabilità e standard (`RNF-06`, `VIN-01`…`VIN-07`):** Uso di `java.nio.file.Path`, JavaFX, JUnit 5 e commenti Doxygen su classi e metodi pubblici.

---

## 2. Modello statico

### 2.1 Diagrammi delle classi

#### 2.1.1 Diagramma delle classi del package `model`

```mermaid
classDiagram
    direction TB

    class Aula {
        -String codice
        -String nome
        -String edificio
        -int piano
        -int capienza
        +Aula(codice, nome, edificio, piano, capienza)
        +conDati(nome, edificio, piano, capienza) Aula
        +getCodice() String
        +getNome() String
        +getEdificio() String
        +getPiano() int
        +getCapienza() int
        +equals(o) boolean
        +hashCode() int
    }

    class Docente {
        -String mail
        -String nome
        -String cognome
        +Docente(mail, nome, cognome)
        +conNome(nome, cognome) Docente
        +getMail() String
        +getNome() String
        +getCognome() String
        +equals(o) boolean
        +hashCode() int
    }

    class TipoAttivita {
        <<enumeration>>
        LEZIONE
        ESAME
        SEMINARIO
        ALTRO
        +getEtichetta() TipoAttivita
    }

    class Prenotazione {
        -UUID id
        -UUID idSerie
        -String codiceAula
        -String nomeAula
        -String mailDocente
        -String nomeDocente
        -String cognomeDocente
        -TipoAttivita tipoAttivita
        -String denominazione
        -LocalDate data
        -LocalTime oraInizio
        -LocalTime oraFine
        +Prenotazione(...)
        +siSovrappone(data, inizio, fine) boolean
        +siSovrapponeA(altra) boolean
        +isAttiva(data, ora) boolean
        +appartieneASerie(idSerie) boolean
        +compareTo(altra) int
        +equals(o) boolean
        +hashCode() int
        +getId() UUID
        +getIdSerie() UUID
        +getCodiceAula() String
        +getNomeAula() String
        +getMailDocente() String
        +getNomeDocente() String
        +getCognomeDocente() String
        +getTipoAttivita() TipoAttivita
        +getDenominazione() String
        +getData() LocalDate
        +getOraInizio() LocalTime
        +getOraFine() LocalTime
    }

    class Archivio {
        -Map aule
        -Map docenti
        -List prenotazioni
        +Archivio()
        +getAule() List
        +getDocenti() List
        +getPrenotazioni() List
        +trovaAula(codice) Aula
        +trovaDocente(email) Docente
        +trovaPrenotazione(id) Prenotazione
        +aggiungiAula(aula) void
        +sostituisciAula(aula) void
        +rimuoviAula(codice) void
        +aggiungiDocente(docente) void
        +sostituisciDocente(docente) void
        +rimuoviDocente(email) void
        +aggiungiPrenotazioni(nuove) void
        +rimuoviPrenotazioni(ids) void
        +copia() Archivio
    }

    class ConflittoPrenotazione {
        -LocalDate dataOccorrenza
        -boolean conflittoAula
        -boolean conflittoDocente
        +ConflittoPrenotazione(dataOccorrenza, prenotazioneEsistente, conflittoAula, conflittoDocente)
        +getDataOccorrenza() LocalDate
        +getPrenotazioneEsistente() Prenotazione
        +isConflittoAula() boolean
        +isConflittoDocente() boolean
        +toString() String
    }

    Archivio "1" *-- "0..*" Aula : aule
    Archivio "1" *-- "0..*" Docente : docenti
    Archivio "1" *-- "0..*" Prenotazione : prenotazioni
    Prenotazione "0..*" --> "1" TipoAttivita : tipoAttivita
    ConflittoPrenotazione "0..*" --> "1" Prenotazione : prenotazioneEsistente
```

#### 2.1.2 Diagramma delle classi dei package `it.unisa.diemslot`, `ui`, `service`, `persistence` ed `exception`

```mermaid
classDiagram
    direction TB

    class Launcher {
        +main(args) void
    }

    class App {
        +start(stage) void
        +main(args) void
    }

    class MainController {
        -GestoreArchivio gestore
        -ModalitaPrenotazioni modalitaCorrente
        +initialize() void
        +setGestore(gestore) void
        -aggiornaTutto() void
        -ricaricaTabellaPrenotazioni() void
        -onSalvaPrenotazione() void
        -onRimuoviPrenotazione() void
        -onInserisciDocente() void
        -onModificaDocente() void
        -onEliminaDocente() void
        -onCercaDocenti() void
        -onInserisciAula() void
        -onModificaAula() void
        -onEliminaAula() void
        -onCercaAule() void
        -onCercaAuleDisponibili() void
        -onAnnullaModifica() void
        -onEsci() void
    }

    class SceltaCancellazioneSerie {
        <<enumeration>>
        SOLO_OCCORRENZA
        OCCORRENZA_e_SUCCESSIVE
        ANNULLA
        +getEtichetta() SceltaCancellazioneSerie
    }

    class DialogHelper {
        -DialogHelper()
        +mostraInfo(titolo, messaggio)$ void
        +mostraErrore(titolo, messaggio)$ void
        +mostraConflitti(ex)$ void
        +conferma(titolo, messaggio)$ boolean
        +chiediCancellazioneSerie()$ SceltaCancellazioneSerie
    }

    class GestoreArchivio {
        -Clock clk
        +GestoreArchivio(repository, clk)
        +inizializza() boolean
        +annullaUltimaOperazione() void
        +isUndoDisponibile() boolean
        +inserisciAula(codice, nome, edificio, piano, capienza) void
        +modificaAula(codice, nome, edificio, piano, capienza) void
        +rimuoviAula(codice) void
        +haPrenotazioniAttiveAula(codice) boolean
        +cercaAule(codice, nome, capienzaMinima) List
        +getAuleFiltro() Map
        +cercaAuleDisponibili(data, oraInizio, oraFine, capMinima) List
        +inserisciDocente(mail, nome, cognome) void
        +modificaDocente(mail, nome, cognome) void
        +rimuoviDocente(mail) void
        +cercaDocenti(key) List
        +getDocentiFiltro() Map
        +haPrenotazioniAttiveDocente(mail) boolean
        +inserisciPrenotazione(...) void
        +inserisciPrenotazioneRicorrente(...) void
        +elencaPrenotazioni(codiceAula, emailDocente, data) List
        +cancellaPrenotazione(id) void
        +cancellaSerieDa(id) void
    }

    class VerificatoreConflitti {
        +trovaConflitti(esistenti, candidate) List
    }

    class ArchivioRepository {
        <<interface>>
        +carica() Archivio
        +salva(archivio) void
    }

    class FileArchivioRepository {
        +PERCORSO_DEFAULT$ Path
        -INTESTAZIONE$ String
        -FORMATO_TS$ DateTimeFormatter
        -Path percorsoFile
        +FileArchivioRepository()
        +FileArchivioRepository(percorsoFile)
        +carica() Archivio
        +salva(archivio) void
    }

    class RuntimeException

    class DiemSlotException {
        +DiemSlotException(message)
        +DiemSlotException(message, cause)
    }

    class ConflittoPrenotazioneException {
        -List conflitti
        +ConflittoPrenotazioneException(conflitti)
        +getConflitti() List
    }

    class PersistenzaException {
        -boolean archivioCorrotto
        +PersistenzaException(message, archivioCorrotto, cause)
        +isArchivioCorrotto() boolean
    }

    class Archivio
    class ConflittoPrenotazione

    Launcher ..> App : avvia
    App ..> FileArchivioRepository : crea
    App ..> GestoreArchivio : crea
    App ..> DialogHelper : usa
    App --> "1" MainController : carica
    MainController --> "1" GestoreArchivio : gestore
    MainController ..> DialogHelper : usa
    DialogHelper ..> SceltaCancellazioneSerie : restituisce
    DialogHelper ..> ConflittoPrenotazioneException : legge

    GestoreArchivio --> "1" Archivio : corrente
    GestoreArchivio --> "0..1" Archivio : precedente
    GestoreArchivio --> "1" ArchivioRepository : repository
    GestoreArchivio *-- "1" VerificatoreConflitti : verificatore
    VerificatoreConflitti ..> ConflittoPrenotazione : crea
    FileArchivioRepository ..|> ArchivioRepository
    ArchivioRepository ..> Archivio : legge/scrive

    RuntimeException <|-- DiemSlotException
    DiemSlotException <|-- ConflittoPrenotazioneException
    DiemSlotException <|-- PersistenzaException
    ConflittoPrenotazioneException --> "1..*" ConflittoPrenotazione : conflitti
```

---

### 2.2 Descrizione delle classi e specifica dei contratti

#### 2.2.1 Package `it.unisa.diemslot.model`

- **`Aula` (Immutabile, `Serializable`)**
  - **Responsabilità:** Rappresenta un'aula universitaria e ne verifica i dati al momento della creazione (`RD-01`, `RD-03`, `RD-04`, `RD-05`).
  - **Attributi:** `codice` (`String`), `nome` (`String`), `edificio` (`String`), `piano` (`int`), `capienza` (`int`).
  - **Metodi principali:**
    - `Aula(codice, nome, edificio, piano, capienza)`: rimuove eventuali spazi iniziali e finali dai campi testuali. *Precondizione:* `codice`, `nome` ed `edificio` non nulli e non vuoti; `capienza > 0`. Se violato, solleva `DiemSlotException`.
    - `conDati(nome, edificio, piano, capienza)`: restituisce una nuova istanza di `Aula` mantenendo invariato il `codice` (`A01`, `RF-AUL-02`).
    - `equals` / `hashCode`: confrontano il `codice` senza distinzione tra maiuscole e minuscole (`RD-02`).

- **`Docente` (Immutabile, `Serializable`)**
  - **Responsabilità:** Rappresenta un docente dell'Ateneo e ne controlla nome, cognome e formato dell'indirizzo e-mail istituzionale (`RD-07`, `RD-09`).
  - **Attributi:** `mail` (`String`), `nome` (`String`), `cognome` (`String`).
  - **Metodi principali:**
    - `Docente(mail, nome, cognome)`: rimuove spazi iniziali e finali e normalizza `mail` in minuscolo (`trim().toLowerCase()`). *Precondizione:* `nome` e `cognome` non vuoti; `mail` conforme al formato istituzionale (parte locale non vuota, singolo `@` e dominio `unisa.it` oppure `<sottodominio>.unisa.it`). Se violato, solleva `DiemSlotException`.
    - `conNome(nome, cognome)`: restituisce un nuovo `Docente` con la stessa `mail` (`A01`, `RF-DOC-02`).
    - `equals` / `hashCode`: confrontano `mail` senza distinzione tra maiuscole e minuscole (`RD-08`).

- **`TipoAttivita` (Enumerazione)**
  - **Responsabilità:** Definisce le tipologie di attività prenotabili (`A08`, `RD-10`): `LEZIONE`, `ESAME`, `SEMINARIO`, `ALTRO`. Espone il metodo `getEtichetta()` che restituisce il valore enumerato corrente.

- **`Prenotazione` (Immutabile, `Comparable<Prenotazione>`, `Serializable`)**
  - **Responsabilità:** Rappresenta una singola prenotazione (singola se `idSerie == null`, parte di una serie ricorrente se `idSerie != null`). Controlla i campi obbligatori e la coerenza degli orari (`RD-10`, `RD-11`, `RD-12`, `RD-15`), calcola le sovrapposizioni (`A03`) e verifica se la prenotazione è in corso in un determinato istante (`A02`).
  - **Attributi:** `id` (`UUID`), `idSerie` (`UUID` nullable), `codiceAula`, `nomeAula`, `mailDocente`, `nomeDocente`, `cognomeDocente`, `tipoAttivita` (`TipoAttivita`), `denominazione`, `data` (`LocalDate`), `oraInizio` (`LocalTime`), `oraFine` (`LocalTime`).
  - **Metodi principali:**
    - `Prenotazione(...)`: applica `.trim()` ai campi testuali. *Precondizione:* campi obbligatori non nulli e non vuoti, `oraInizio.isBefore(oraFine)` e fascia oraria ammessa (`RD-12`, `RD-15`). Il costruttore non impone vincoli su date passate, così da consentire il caricamento dello storico da file (`A07`). Se violato, solleva `DiemSlotException`.
    - I campi `nomeAula`, `nomeDocente` e `cognomeDocente` memorizzano i dati dell'aula e del docente al momento in cui viene creata la prenotazione: eventuali modifiche o cancellazioni successive nell'anagrafica non alterano lo storico (`A02`).
    - `siSovrappone(data, inizio, fine)`: restituisce `true` se `this.data.equals(data) && this.oraInizio.isBefore(fine) && inizio.isBefore(this.oraFine)` (`A03`: due prenotazioni consecutive sullo stesso orario non vanno in conflitto).
    - `siSovrapponeA(altra)`: delega a `siSovrappone` confrontando data e fascia oraria con un'altra `Prenotazione`.
    - `isAttiva(LocalDate data, LocalTime ora)`: restituisce `true` se la data coincide e `ora` ricade nell'intervallo semi-aperto `[oraInizio, oraFine)` (`!ora.isBefore(oraInizio) && ora.isBefore(oraFine)`).
    - `appartieneASerie(UUID idSerie)`: restituisce `true` se la prenotazione appartiene alla serie identificata da `idSerie`.
    - `compareTo(Prenotazione altra)`: ordina per `data` crescente, poi `oraInizio`, poi `oraFine` e infine `codiceAula` *case-insensitive* (`RF-PRE-07`).
    - `equals` / `hashCode`: confrontano l'identificativo univoco `id`.

- **`Archivio` (`Serializable`)**
  - **Responsabilità:** Contiene le collezioni in memoria di aule (`LinkedHashMap<String, Aula>`), docenti (`LinkedHashMap<String, Docente>`) e prenotazioni (`ArrayList<Prenotazione>`). Espone copie non modificabili delle collezioni (`Collections.unmodifiableList`) e mette a disposizione il metodo `copia()` per creare una copia su cui lavorare prima di confermare una modifica.
  - **Metodi principali:** `trovaAula` (ritorna `Aula` o `null`), `trovaDocente` (ritorna `Docente` o `null`), `trovaPrenotazione` (ritorna `Prenotazione` o `null`), `aggiungi*`, `sostituisci*`, `rimuovi*`, `copia()`. È utilizzato internamente da `GestoreArchivio` e non viene mai passato al controller dell'interfaccia grafica.

- **`ConflittoPrenotazione`**
  - **Responsabilità:** Contiene i dettagli di un conflitto rilevato in `UC-16`: `dataOccorrenza`, `prenotazioneEsistente`, `conflittoAula` (`boolean`) e `conflittoDocente` (`boolean`). Il costruttore verifica che `dataOccorrenza` e `prenotazioneEsistente` non siano nulli e che almeno uno tra `conflittoAula` e `conflittoDocente` sia `true` (altrimenti solleva `DiemSlotException`). Ridefinisce `toString()` per la formattazione sintetica del conflitto mostrata in `DialogHelper.mostraConflitti`.

#### 2.2.2 Package `it.unisa.diemslot.exception`

L'applicazione utilizza **tre sole eccezioni non controllate** (`RuntimeException`), distinte in base alla gestione richiesta nell'interfaccia grafica o all'avvio:
- **`DiemSlotException`:** eccezione generale usata per dati non validi (`RD-01`…`RD-15`), codici o e-mail duplicati, cancellazione bloccata da prenotazioni attive (`A02`), argomenti nulli e Undo non disponibile (`RF-ARC-02`). Espone i costruttori `DiemSlotException(String message)` e `DiemSlotException(String message, Throwable cause)`. In `MainController` viene intercettata per aprire una finestra di errore (`DialogHelper.mostraErrore`, `IU-03`).
- **`ConflittoPrenotazioneException extends DiemSlotException`:** trasporta una copia difensiva della lista non vuota `List<ConflittoPrenotazione>` rilevata in `UC-16` (accessibile tramite `getConflitti()`), permettendo a `MainController` di mostrare l'elenco dettagliato dei conflitti (`DialogHelper.mostraConflitti`, `IU-04`).
- **`PersistenzaException extends DiemSlotException`:** segnala problemi nella lettura o scrittura del file (`RNF-01`, `RNF-02`). Il flag `archivioCorrotto` (letto tramite `isArchivioCorrotto()`) distingue un file danneggiato che è stato rinominato (`true`, avvio con archivio vuoto e segnalazione all'utente `A10`) da un errore di I/O su disco (`false`, blocco dell'operazione senza sovrascrivere il file `RNF-02`).

#### 2.2.3 Package `it.unisa.diemslot.persistence`

- **`ArchivioRepository` (Interfaccia)**
  - **Responsabilità:** Definisce il contratto per la persistenza dell'`Archivio` tramite due operazioni: `Archivio carica()` e `void salva(Archivio archivio)`.

- **`FileArchivioRepository`**
  - **Responsabilità:** Implementa `ArchivioRepository` serializzando e deserializzando l'`Archivio` su file di testo `UTF-8` tramite stream `java.io` (`BufferedReader`, `BufferedWriter`, `PrintWriter`) (`VIN-05`, `RNF-01`, `RNF-02`, `A10`).
  - **Costruttori e costanti:**
    - `PERCORSO_DEFAULT = Path.of("data", "archivio.txt")`, `INTESTAZIONE = "DIEMSLOT_ARCHIVE_V1"`, `FORMATO_TS = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")`.
    - `FileArchivioRepository()` (usa `PERCORSO_DEFAULT`) e `FileArchivioRepository(Path percorsoFile)` (solleva `DiemSlotException` se `percorsoFile == null`).
  - **Contratti:**
    - `carica()`: se il file non esiste, restituisce un `Archivio` vuoto (`RNF-01`). Se il file esiste, verifica intestazione, contatori di sezione (`AULE`, `DOCENTI`, `PRENOTAZIONI`), numero esatto di campi per riga, validità dei dati (tramite i costruttori di `Aula`, `Docente`, `Prenotazione`), assenza di duplicati e assenza di righe extra in coda. Se rileva un errore di formato o contenuto (`RuntimeException`), imposta `fileCorrotto = true`, chiude lo stream (`try-with-resources`), rinomina nel blocco `finally` il file danneggiato in `<nome>_corrotto_<yyyyMMdd_HHmmss>` e solleva `PersistenzaException(..., true, e)` (`A10`). Se si verifica un `IOException`, solleva `PersistenzaException(..., false, e)` lasciando intatto il file (`RNF-02`).
    - `salva(archivio)`: solleva `DiemSlotException` se `archivio == null`. Crea eventuali directory padre mancanti (`mkdirs()`), scrive intestazione e sezioni su disco in `UTF-8` tramite `PrintWriter` e `BufferedWriter`, e in caso di `IOException` solleva `PersistenzaException(..., false, e)`.

#### 2.2.4 Package `it.unisa.diemslot.service`

- **`GestoreArchivio`**
  - **Responsabilità:** Punto di accesso unico della logica applicativa. Mantiene lo stato `corrente`, conserva lo stato `precedente` per l'Undo, collabora con `VerificatoreConflitti` e salva ogni modifica tramite `ArchivioRepository`.
  - **Meccanismo transazionale e Undo:** Ogni operazione di modifica salva preventivamente `Archivio backup = corrente.copia()`, applica la modifica su `corrente` e invoca `repository.salva(corrente)`. Se il salvataggio riesce, aggiorna `precedente = backup`; se viene sollevata una `RuntimeException` (validazione o errore I/O), ripristina `corrente = backup` e propaga l'eccezione, lasciando invariato lo stato in memoria e l'eventuale `precedente` già presente.
  - **Riepilogo dei metodi e contratti principali:**

| Caso d'uso | Metodo | Precondizioni e regole applicate | Postcondizioni |
| :--- | :--- | :--- | :--- |
| Avvio (`BF-01`) | `inizializza(): boolean` | Invocato all'avvio. Carica i dati tramite `repository.carica()`. | Se valido, popola `corrente`, azzera `precedente` e ritorna `false`. Se il file era danneggiato (`isArchivioCorrotto() == true`), inizializza `corrente` vuoto e ritorna `true` (`A10`). Se è un errore di I/O (`false`), propaga l'eccezione (`RNF-02`). |
| `UC-01` | `inserisciAula(codice, nome, edificio, piano, capienza)` | Dati validi (`Aula`) e nessuna aula già presente con lo stesso codice (`RD-02`). | Aula aggiunta, salvata su file, `precedente` aggiornato. |
| `UC-02` | `modificaAula(codice, nome, edificio, piano, capienza)` | Aula esistente in `corrente` (`trovaAula(codice) != null`) e nuovi dati validi (`conDati`). | Aula aggiornata (`A01`); le prenotazioni già registrate mantengono i dati dell'aula presenti al momento della creazione (`A02`); salvato su file. |
| `UC-03` | `rimuoviAula(codice)` | Aula esistente e `!haPrenotazioniAttiveAula(codice)` (`A02`). | Aula rimossa dall'anagrafica (storico prenotazioni intatto), salvato su file. |
| `UC-04` | `cercaAule(codice, nome, capienzaMinima)` | Filtri opzionali (`null` o vuoto = non applicato). | Ritorna le aule filtrate in `AND` (sottostringa *case-insensitive* su codice/nome e `capienza >= capienzaMinima`, `RF-AUL-04`…`07`). |
| `UC-05`…`08` | `inserisciDocente`, `modificaDocente`, `rimuoviDocente`, `cercaDocenti(key)` | Analoghi alle aule (`RD-07`…`RD-09`, `A01`, `A02`, `RF-DOC-01`…`05`). `cercaDocenti` cerca `key` (*case-insensitive*) su `mail`, `nome` o `cognome`. | In `modificaDocente`, le prenotazioni già registrate mantengono i dati del docente presenti al momento della creazione (`A02`). |
| `UC-09` | `cercaAuleDisponibili(data, oraInizio, oraFine, capMinima)` | `data`, `oraInizio`, `oraFine` non nulli; `oraInizio.isBefore(oraFine)` (`RD-12`); se `capMinima != null`, `capMinima > 0` (`RD-06`). | Ritorna le aule con `capienza >= capMinima` prive di prenotazioni sovrapposte (`siSovrappone`) nella data e fascia richiesta. |
| `UC-10`, `UC-16` | `inserisciPrenotazione(...)` | Aula e docente esistenti in `corrente`; dati validi (`Prenotazione`); nessun conflitto (`verificatore.trovaConflitti`, `UC-16`). | Prenotazione singola (`idSerie = null`) registrata e salvata; `precedente` aggiornato. |
| `UC-11`, `UC-16` | `inserisciPrenotazioneRicorrente(...)` | Come `UC-10` + `dataInizio != null`, `dataFine != null` e `!dataFine.isBefore(dataInizio)` (`RD-14`). Genera occorrenze settimanali (`plusWeeks(1)`, `A04`). | Se non ci sono conflitti, tutte le occorrenze vengono inserite insieme con lo stesso `idSerie` e salvate (`A05`). Altrimenti solleva `ConflittoPrenotazioneException`. |
| `UC-12` | `elencaPrenotazioni(codiceAula, emailDocente, data)` | Filtri opzionali (`null` o vuoto = nessun filtro). | Ritorna le prenotazioni filtrate in `AND` per corrispondenza esatta (`A09`), ordinate cronologicamente (`RF-PRE-07`). |
| `UC-12` (`IU-06`) | `getAuleFiltro()` / `getDocentiFiltro()` | Nessuna precondizione. | Restituisce le mappe ordinate `codice -> "<codice> - <nome>"` ed `email -> "<mail> - <nome> <cognome>"` per popolare i `ComboBox` della UI. |
| `UC-13`, `UC-14` | `cancellaPrenotazione(id)` / `cancellaSerieDa(id)` | `id` presente in `corrente` (`trovaPrenotazione(id) != null`). | Rimuove la singola occorrenza oppure tutte le occorrenze della stessa serie con `!p.getData().isBefore(esistente.getData())` (`A06`), salva e aggiorna `precedente`. |
| `UC-15` | `annullaUltimaOperazione()` | `isUndoDisponibile() == true` (`precedente != null`). | Ripristina `precedente`, salva su file (con rollback su `tmp` in caso di errore I/O) e imposta `precedente = null` (`RF-ARC-01`, `RF-ARC-02`). |

- **`VerificatoreConflitti`**
  - **Responsabilità:** Verifica i conflitti in `UC-16`. Il metodo `trovaConflitti(esistenti, candidate)` controlla che le collezioni e gli elementi candidati non siano nulli (`DiemSlotException`), quindi confronta ogni occorrenza candidata con le prenotazioni già presenti: se si sovrappongono temporalmente (`siSovrapponeA`) e condividono la stessa aula (`codiceAula` *case-insensitive*) o lo stesso docente (`mailDocente` *case-insensitive*), aggiunge un oggetto `ConflittoPrenotazione` alla lista restituita (`RF-PRE-04`, `RF-PRE-06`).

#### 2.2.5 Package `it.unisa.diemslot` e `it.unisa.diemslot.ui`

- **`Launcher` e `App` (`it.unisa.diemslot`):** `Launcher.main(args)` avvia l'applicazione JavaFX invocando `App.main(args)`. `App.start(Stage)` istanzia `FileArchivioRepository(Path.of("archivio_diemslot.dat"))`, crea `GestoreArchivio` con `Clock.systemDefaultZone()`, invoca `inizializza()` (mostrando `DialogHelper.mostraErrore(...)` se `corrotto == true`), carica `/fxml/MainView.fxml`, passa il gestore a `MainController.setGestore(gestore)` e visualizza la finestra principale.
- **`MainController` (`it.unisa.diemslot.ui`):** Controller unico associato a `MainView.fxml`. Gestisce la sidebar di navigazione (con orologio e data di sistema aggiornati ogni secondo tramite `Timeline`), il passaggio animato (`FadeTransition` + `TranslateTransition`) tra i tre pannelli principali (`panePrenotazioni`, `paneDocenti`, `paneAule`), le tre modalità di consultazione delle prenotazioni (`ModalitaPrenotazioni`: `OGGI`, `ATTIVE`, `STORICO`), i filtri di ricerca, il modulo a scomparsa per nuove prenotazioni (`boxNuovaPrenotazione`), la ricerca di disponibilità aule, le operazioni CRUD su aule e docenti e il pulsante **Undo** (`IU-01`…`IU-07`).
- **`DialogHelper` e `SceltaCancellazioneSerie` (`it.unisa.diemslot.ui`):** Classe utility non istanziabile con metodi statici per finestre modali JavaFX: `mostraInfo`, `mostraErrore` (`IU-03`), `mostraConflitti` con area di testo scorrevole (`IU-04`), `conferma` con pulsanti `"Sì"`/`"No"` (`IU-05`) e `chiediCancellazioneSerie` che restituisce `SceltaCancellazioneSerie` (`SOLO_OCCORRENZA`, `OCCORRENZA_e_SUCCESSIVE`, `ANNULLA`).

---

### 2.3 Formato di persistenza su file locale (`java.io`)

Per soddisfare `VIN-05`, `RNF-01` e `RNF-02` senza librerie esterne, `FileArchivioRepository` salva i dati in un file di testo **UTF-8**, letto riga per riga con `BufferedReader` e scritto con `PrintWriter` su `BufferedWriter`:

```text
DIEMSLOT_ARCHIVE_V1
AULE|2
AULA|F2|Aula Magna|Edificio F|0|250
AULA|P3|Laboratorio Informatica|Edificio F2|-1|60
DOCENTI|1
DOCENTE|m.rossi@unisa.it|Mario|Rossi
PRENOTAZIONI|1
PRENOTAZIONE|550e8400-e29b-41d4-a716-446655440000||F2|Aula Magna|m.rossi@unisa.it|Mario|Rossi|LEZIONE|Ingegneria del Software|2026-12-10|09:00|11:00
```

- **Gestione caratteri speciali:** Nei campi testuali eventuali caratteri riservati vengono codificati (`\` → `\\`, `|` → `\p`, ritorno a capo → `\r` / `\n`) tramite `escape(String)` in scrittura e decodificati tramite `unescape(String)` in lettura. Per le prenotazioni singole (`idSerie == null`), il terzo campo della riga `PRENOTAZIONE` viene scritto vuoto (`||`); in lettura la riga viene suddivisa preservando i campi vuoti (`split("\\|", -1)`).
- **Gestione file danneggiati (`A10`, `RNF-02`):** Se il file presenta intestazione errata, contatori o campi mancanti, sequenze di escape non valide, dati non conformi ai vincoli di dominio, righe extra in coda o identificativi duplicati, viene chiuso lo stream e nel blocco `finally` il file viene rinominato in `<nome>_corrotto_<yyyyMMdd_HHmmss>`, sollevando `PersistenzaException` con `archivioCorrotto = true`. Se invece si verifica un errore di I/O di sistema, viene sollevata `PersistenzaException` con `archivioCorrotto = false` senza alterare il file esistente.

---

### 2.4 Scelte progettuali: coesione, accoppiamento e principi di buona progettazione

#### Coesione
- **Regole vicine ai dati:** `Aula`, `Docente` e `Prenotazione` validano i propri campi alla creazione e calcolano direttamente sovrapposizioni (`siSovrappone`) e stato attivo (`isAttiva`).
- **Controllo conflitti separato:** Il confronto tra prenotazioni è isolato in `VerificatoreConflitti`, mantenendo `GestoreArchivio` snello e facilmente testabile.
- **Separazione delle finestre di dialogo:** Tutta la costruzione delle finestre modali JavaFX (`Alert`, `TextArea` dei conflitti, scelte serie) è centralizzata in `DialogHelper`, evitando duplicazioni in `MainController`.

#### Accoppiamento
- **Dipendenza dall'interfaccia di salvataggio:** `GestoreArchivio` usa solo `ArchivioRepository` (`carica` e `salva`), senza conoscere il formato del file o il percorso su disco.
- **Protezione dello stato interno:** `Archivio` restituisce liste non modificabili di oggetti immutabili e non viene mai passato a `MainController`: qualsiasi lettura o modifica passa obbligatoriamente dai metodi di `GestoreArchivio`.
- **Nessuna dipendenza circolare:** La UI dipende da `service`, `model` ed `exception`, mentre i package di dominio e persistenza sono completamente indipendenti da JavaFX.

#### Buone pratiche adottate nel progetto

| Buona pratica | Applicazione concreta in DIEMSlot |
| :--- | :--- |
| **Compiti chiari e separati** | Ogni classe ha un ruolo preciso: formato file (`FileArchivioRepository`), conflitti (`VerificatoreConflitti`), dati e regole base (`Aula`, `Docente`, `Prenotazione`), coordinamento (`GestoreArchivio`), avvio (`App`, `Launcher`), UI e dialoghi (`MainController`, `DialogHelper`). |
| **Facilità di sostituzione del salvataggio** | Cambiare il supporto di memorizzazione richiede solo una nuova classe che implementi `ArchivioRepository`, senza toccare `GestoreArchivio`. |
| **Interfaccia essenziale** | `ArchivioRepository` espone solo i due metodi effettivamente usati dalla logica applicativa (`carica` e `salva`). |
| **Oggetti immutabili e incapsulamento** | Le entità di dominio hanno campi `private final` e `Archivio` espone solo viste non modificabili. |
| **Nessuna duplicazione dei controlli** | Le regole di validazione nei costruttori delle entità sono riutilizzate sia all'inserimento da UI sia al caricamento da file. |
| **Semplicità progettuale** | Nessuna classe `Serie` separata (è sufficiente `idSerie`), un solo livello di Undo (`RF-ARC-02`), 3 eccezioni essenziali e ricerche dirette in memoria (`RNF-05`). |

---

## 3. Modello dinamico

### 3.1 Schema delle operazioni di modifica (Diagramma di Attività)

Riferimenti: `UC-01`…`UC-03`, `UC-05`…`UC-07`, `UC-10`, `UC-11`, `UC-13`, `UC-14`, `RF-PER-02`, `A05`.

```mermaid
flowchart TD
    Start(["Invocazione metodo di modifica su GestoreArchivio"]) --> Valida["Validazione dati, precondizioni e verifica conflitti"]
    Valida --> Check{"Regole rispettate?"}
    Check -- No --> ErrDom(["Solleva DiemSlotException o ConflittoPrenotazioneException"])
    Check -- Sì --> Backup["Crea backup = corrente.copia()"]
    Backup --> Applica["Applica modifica su corrente"]
    Applica --> Salva["repository.salva(corrente)"]
    Salva --> CheckIO{"Salvataggio su file riuscito?"}
    CheckIO -- No --> Rollback["Ripristina corrente = backup e solleva PersistenzaException"]
    CheckIO -- Sì --> Commit["Aggiorna precedente = backup"]
    Commit --> Fine(["Ritorno a MainController: aggiornaTutto() e abilita Undo"])
```

**Commento.** Tutte le operazioni che modificano l'archivio creano preventivamente una copia `backup = corrente.copia()`. Se il salvataggio tramite `repository.salva(corrente)` solleva un'eccezione, il blocco `catch` ripristina `corrente = backup` prima di propagare l'errore; se il salvataggio riesce, `precedente` viene impostato a `backup`, abilitando l'Undo (`RF-ARC-01`, `A05`).

---

### 3.2 Avvio dell'applicazione e caricamento dell'archivio (Diagramma di Sequenza)

Riferimenti: `BF-01`, `RF-PER-01`, `RNF-01`, `RNF-02`, `A10`, `IU-01`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant App as App
    participant Repo as FileArchivioRepository
    participant Gest as GestoreArchivio
    participant Dlg as DialogHelper
    participant Main as MainController

    Op->>App: avvia applicazione
    App->>Repo: new FileArchivioRepository(Path.of("archivio_diemslot.dat"))
    App->>Gest: new GestoreArchivio(repo, Clock.systemDefaultZone())
    App->>Gest: inizializza()
    Gest->>Repo: carica()
    alt File non esistente (primo avvio)
        Repo-->>Gest: new Archivio() vuoto
        Gest-->>App: false
    else File esistente e valido
        Repo-->>Gest: Archivio caricato (UTF-8)
        Gest-->>App: false
    else File corrotto (A10)
        Repo->>Repo: chiude stream e rinomina in nome_corrotto_timestamp
        Repo-->>Gest: throw PersistenzaException(archivioCorrotto=true)
        Gest->>Gest: corrente = new Archivio(), precedente = null
        Gest-->>App: true
        App->>Dlg: mostraErrore("Archivio corrotto", msg)
    else Errore grave di I/O (RNF-02)
        Repo-->>Gest: throw PersistenzaException(archivioCorrotto=false)
        Gest-->>App: propaga PersistenzaException
    end
    App->>Main: FXMLLoader.load("/fxml/MainView.fxml")
    App->>Main: setGestore(gestore)
    Main->>Main: aggiornaTutto() e onMostraOggi()
    App-->>Op: mostra finestra principale (IU-01)
```

**Commento.** All'avvio `App` inizializza `GestoreArchivio` tramite `inizializza()`. Se il file manca, parte con un archivio vuoto (`RNF-01`). Se il file è danneggiato, `FileArchivioRepository` lo rinomina nel blocco `finally` preservando i dati originali, `GestoreArchivio` inizializza un archivio vuoto restituendo `true` e `App` avvisa l'utente tramite `DialogHelper.mostraErrore` (`A10`). Se invece si verifica un errore di accesso al disco, l'eccezione viene propagata senza sovrascrivere il file (`RNF-02`).

---

### 3.3 Inserimento di una prenotazione ricorrente e verifica sovrapposizioni (Diagramma di Sequenza)

Riferimenti: `UC-11`, `UC-16` (incluso), `RF-PRE-03`…`RF-PRE-06`, `RD-10`…`RD-15`, `IU-03`, `IU-04`, `A03`, `A04`, `A05`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant Ctrl as MainController
    participant Gest as GestoreArchivio
    participant Ver as VerificatoreConflitti
    participant Repo as ArchivioRepository
    participant Dlg as DialogHelper

    Op->>Ctrl: compila form ricorrente e preme Salva (onSalvaPrenotazione)
    Ctrl->>Ctrl: parseOra(inizio) e parseOra(fine)
    Ctrl->>Gest: inserisciPrenotazioneRicorrente(...)
    Gest->>Gest: verifica intervallo date, aula e docente (RD-10..RD-15)
    alt Dati non validi
        Gest-->>Ctrl: throw DiemSlotException
        Ctrl->>Dlg: mostraErrore("Errore prenotazione", msg)
    else Dati validi
        Gest->>Gest: genera occorrenze settimanali (plusWeeks(1)) con unico idSerie (A04)
        Gest->>Ver: trovaConflitti(corrente.getPrenotazioni(), candidate)
        Ver-->>Gest: conflitti
        alt conflitti non vuoto (UC-16)
            Gest-->>Ctrl: throw ConflittoPrenotazioneException(conflitti)
            Ctrl->>Dlg: mostraConflitti(ex)
            Dlg-->>Op: mostra elenco scorrevole conflitti (IU-04)
        else nessun conflitto
            Gest->>Gest: backup = corrente.copia() e aggiunge candidate
            Gest->>Repo: salva(corrente)
            alt Salvataggio riuscito
                Repo-->>Gest: ok
                Gest->>Gest: precedente = backup
                Gest-->>Ctrl: ok
                Ctrl->>Ctrl: pulisce form, onChiudiFormPrenotazione(), aggiornaTutto()
                Ctrl->>Dlg: mostraInfo("Prenotazione confermata", msg)
            else Errore I/O
                Repo-->>Gest: throw PersistenzaException
                Gest->>Gest: corrente = backup
                Gest-->>Ctrl: propaga PersistenzaException
                Ctrl->>Dlg: mostraErrore("Errore prenotazione", msg)
            end
        end
    end
```

**Commento.** `GestoreArchivio` verifica l'intervallo di date (`!dataFine.isBefore(dataInizio)`), l'esistenza di aula e docente e la validità dei dati di ciascuna occorrenza settimanale generata con lo stesso `idSerie`. Passa poi le occorrenze a `VerificatoreConflitti`: se emerge anche un solo conflitto, solleva `ConflittoPrenotazioneException` senza alterare l'archivio (`A05`, `RF-PRE-05`) e `MainController` mostra tutti i conflitti tramite `DialogHelper.mostraConflitti(ex)` (`IU-04`). L'inserimento singolo (`UC-10`) segue gli stessi passaggi con una sola occorrenza e `idSerie == null`.

---

### 3.4 Ricerca delle aule disponibili (Diagramma di Sequenza)

Riferimenti: `UC-09`, `BF-02`, `RF-PRE-01`, `RD-06`, `RD-12`, `IU-02`, `IU-03`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant Ctrl as MainController
    participant Gest as GestoreArchivio
    participant Arch as Archivio
    participant Dlg as DialogHelper

    Op->>Ctrl: imposta data, oraInizio, oraFine, capienzaMinima e preme Verifica disponibilità
    Ctrl->>Ctrl: parseOra(inizio), parseOra(fine) e parse capienzaMinima
    Ctrl->>Gest: cercaAuleDisponibili(data, inizio, fine, capMin)
    Gest->>Gest: valida data/orari non nulli, inizio < fine, capMin > 0
    alt Parametri non validi
        Gest-->>Ctrl: throw DiemSlotException
        Ctrl->>Dlg: mostraErrore("Verifica disponibilità", msg)
    else Parametri validi
        Gest->>Arch: getAule()
        Arch-->>Gest: listaAule
        Gest->>Arch: getPrenotazioni()
        Arch-->>Gest: listaPrenotazioni
        Gest->>Gest: filtra aule con capienza >= capMin prive di prenotazioni con siSovrappone(...)
        Gest-->>Ctrl: lista aule libere
        Ctrl-->>Op: aggiorna tblAule con le aule disponibili (IU-02)
    end
```

**Commento.** Operazione di sola lettura eseguita direttamente nella sezione *Aule* (`onCercaAuleDisponibili`) che non modifica l'archivio né influisce sull'Undo. Utilizza lo stesso metodo `siSovrappone(...)` impiegato nel controllo conflitti, garantendo risultati sempre coerenti (`A03`).

---

### 3.5 Cancellazione di un'aula con verifica prenotazioni attive (Diagramma di Sequenza)

Riferimenti: `UC-03` (analogo per `UC-07` sui docenti), `RF-AUL-03`, `A02`, `IU-03`, `IU-05`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant Ctrl as MainController
    participant Dlg as DialogHelper
    participant Gest as GestoreArchivio
    participant Repo as ArchivioRepository

    Op->>Ctrl: seleziona aula in tblAule e preme Elimina (onEliminaAula)
    Ctrl->>Dlg: conferma("Conferma eliminazione", "Vuoi rimuovere l'aula ...?")
    Dlg-->>Ctrl: confermato
    alt confermato == false
        Ctrl-->>Op: operazione annullata (archivio invariato)
    else confermato == true
        Ctrl->>Gest: rimuoviAula(codice)
        Gest->>Gest: verifica esistenza e haPrenotazioniAttiveAula(codice)
        alt prenotazioni attive o future presenti (A02)
            Gest-->>Ctrl: throw DiemSlotException("Impossibile rimuovere l'aula...")
            Ctrl->>Dlg: mostraErrore("Impossibile eliminare", msg)
        else nessuna prenotazione attiva o futura
            Gest->>Gest: backup = corrente.copia() e rimuove aula
            Gest->>Repo: salva(corrente)
            Repo-->>Gest: ok
            Gest->>Gest: precedente = backup
            Gest-->>Ctrl: ok
            Ctrl->>Ctrl: onPulisciFormAula() e aggiornaTutto()
            Ctrl-->>Op: tabella aule aggiornata e Undo abilitato
        end
    end
```

**Commento.** Dopo la conferma dell'utente (`DialogHelper.conferma`), `GestoreArchivio.rimuoviAula(codice)` verifica tramite `haPrenotazioniAttiveAula(codice)` (basato sull'orologio `clk`) che l'aula non abbia prenotazioni in corso o future (`A02`). In caso contrario solleva `DiemSlotException` e `MainController` mostra l'avviso di errore (`IU-03`). La cancellazione di un docente (`UC-07`, `onEliminaDocente`) segue esattamente lo stesso flusso.

---

### 3.6 Cancellazione di occorrenze di una serie ricorrente (Diagramma di Sequenza)

Riferimenti: `UC-13`, `UC-14`, `RF-PRE-09`…`RF-PRE-11`, `A05`, `A06`, `IU-05`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant Ctrl as MainController
    participant Dlg as DialogHelper
    participant Gest as GestoreArchivio
    participant Repo as ArchivioRepository

    Op->>Ctrl: seleziona prenotazione in tblPrenotazioni e preme Rimuovi (onRimuoviPrenotazione)
    alt Prenotazione singola (idSerie == null, UC-13)
        Ctrl->>Dlg: conferma("Conferma eliminazione", "Vuoi eliminare la prenotazione selezionata?")
        Dlg-->>Ctrl: confermato
        opt confermato == true
            Ctrl->>Gest: cancellaPrenotazione(id)
            Gest->>Gest: backup = corrente.copia() e rimuove id
            Gest->>Repo: salva(corrente)
            Repo-->>Gest: ok
            Gest->>Gest: precedente = backup
            Gest-->>Ctrl: ok
        end
    else Prenotazione in serie ricorrente (idSerie != null, UC-14)
        Ctrl->>Dlg: chiediCancellazioneSerie()
        Dlg-->>Ctrl: scelta
        alt scelta == ANNULLA
            Ctrl-->>Op: nessuna modifica eseguita
        else scelta == SOLO_OCCORRENZA
            Ctrl->>Gest: cancellaPrenotazione(id)
            Gest->>Gest: backup = corrente.copia() e rimuove id
            Gest->>Repo: salva(corrente)
            Repo-->>Gest: ok
            Gest->>Gest: precedente = backup
            Gest-->>Ctrl: ok
        else scelta == OCCORRENZA_e_SUCCESSIVE (A06)
            Ctrl->>Gest: cancellaSerieDa(id)
            Gest->>Gest: raccoglie ID della serie con !p.getData().isBefore(esistente.getData())
            Gest->>Gest: backup = corrente.copia() e rimuove daRimuovere
            Gest->>Repo: salva(corrente)
            Repo-->>Gest: ok
            Gest->>Gest: precedente = backup
            Gest-->>Ctrl: ok
        end
    end
    opt Modifica eseguita
        Ctrl->>Ctrl: aggiornaTutto()
        Ctrl-->>Op: tabella aggiornata e Undo abilitato
    end
```

**Commento.** Se la prenotazione fa parte di una serie (`getIdSerie() != null`), `DialogHelper.chiediCancellazioneSerie()` consente di eliminare solo l'occorrenza selezionata (`SOLO_OCCORRENZA`) oppure anche tutte le successive (`OCCORRENZA_e_SUCCESSIVE`, `A06`). In entrambi i casi l'eliminazione avviene in un'unica operazione atomica, così da poter essere annullata interamente con **Undo** (`A05`).

---

### 3.7 Annullamento dell'ultima operazione — Undo (Diagramma a Stati)

Riferimenti: `UC-15`, `RF-ARC-01`, `RF-ARC-02`, `IU-07`, `A05`.

```mermaid
stateDiagram-v2
    [*] --> UndoDisabilitato : Avvio applicazione (precedente == null)

    UndoDisabilitato --> UndoAbilitato : Modifica riuscita (precedente = backup)
    UndoDisabilitato --> UndoDisabilitato : Modifica rifiutata o errore I/O (precedente resta null)

    UndoAbilitato --> UndoAbilitato : Nuova modifica riuscita (precedente = nuovo backup)
    UndoAbilitato --> UndoAbilitato : Nuova modifica rifiutata o errore I/O (precedente invariato)
    UndoAbilitato --> UndoDisabilitato : annullaUltimaOperazione() riuscita (precedente = null)
    UndoAbilitato --> UndoAbilitato : annullaUltimaOperazione() fallita (rollback corrente = tmp)
```

**Commento.** All'avvio il pulsante **Undo** (`btnUndo`) è disabilitato (`isUndoDisponibile() == false`). Ogni modifica salvata con successo abilita il pulsante memorizzando `precedente = backup`. Premendo **Undo** (`onAnnullaModifica`), viene ripristinato lo stato precedente, aggiornato il file su disco e reimpostato `precedente = null`, disabilitando nuovamente il pulsante per impedire due annullamenti consecutivi (`RF-ARC-02`).

---

## 4. Design dell'interfaccia utente

L'interfaccia utente (`MainView.fxml` controllata da `MainController` con il supporto di `DialogHelper`) è progettata per un unico profilo operativo (**Addetto di segreteria**) privilegiando rapidità di consultazione, prevenzione degli errori e messaggi chiari (`IU-01`…`IU-07`).

### 4.1 Mappa di navigazione

```mermaid
flowchart LR
    Main["Finestra Principale (MainView.fxml)<br/>Sidebar di Navigazione + Orologio + Undo"]
    ViewOggi["Vista Oggi (predefinita)<br/>panePrenotazioni"]
    ViewAttive["Vista Prenotazioni attive<br/>panePrenotazioni + Filtri"]
    ViewStorico["Vista Storico<br/>panePrenotazioni + Filtri"]
    ViewDoc["Sezione Docenti<br/>paneDocenti"]
    ViewAul["Sezione Aule e Disponibilità<br/>paneAule"]

    BoxPre["Pannello a scomparsa Nuova Prenotazione<br/>boxNuovaPrenotazione"]
    DlgConf["DialogHelper.mostraConflitti<br/>Elenco scorrevole sovrapposizioni"]
    DlgInfoErr["DialogHelper.mostraInfo / mostraErrore<br/>Avvisi e segnalazioni"]
    DlgDel["DialogHelper.conferma / chiediCancellazioneSerie<br/>Conferme eliminazione"]

    Main --> ViewOggi
    Main --> ViewAttive
    Main --> ViewStorico
    Main --> ViewDoc
    Main --> ViewAul

    ViewOggi -->|Pulsante +| BoxPre
    ViewAttive -->|Pulsante +| BoxPre
    ViewStorico -->|Pulsante +| BoxPre
    BoxPre -->|Conflitto rilevato| DlgConf
    BoxPre -->|Esito / Errore| DlgInfoErr

    ViewOggi -->|Pulsante -| DlgDel
    ViewAttive -->|Pulsante -| DlgDel
    ViewStorico -->|Pulsante -| DlgDel
    ViewDoc -->|Elimina| DlgDel
    ViewAul -->|Elimina| DlgDel
```

**Commento.** La finestra principale presenta una barra laterale fissa (*Sidebar*) che consente di passare con un clic tra le viste *Oggi*, *Prenotazioni attive*, *Storico*, *Docenti* e *Aule* (`IU-01`), oltre ai pulsanti *Undo* ed *Esci*. Il cambio di pannello nell'area centrale avviene con una transizione fluida di dissolvenza e scorrimento.

---

### 4.2 Finestra principale, Sidebar e Sezione Prenotazioni

#### Wireframe

```text
+-------------------+----------------------------------------------------------------------------------------+
| DIEMSlot          | Oggi                                                                     [ + ]   [ - ] |
| 09:45  10/12/2026 |----------------------------------------------------------------------------------------|
|-------------------| (Barra filtri visibile in "Prenotazioni attive" e "Storico"):                           |
| > Oggi            | Aula: [ Tutte            v ]  Docente: [ Tutti          v ]  Data: [ gg/mm/aaaa ]     |
|   Prenot. attive  |                                                         [ Applica ]   [ Azzera filtri ] |
|   Storico         |----------------------------------------------------------------------------------------|
|   Docenti         | Aula            | Docente       | Tipo    | Attività      | Data       | Inizio | Fine  |
|   Aule            |-----------------+---------------+---------+---------------+------------+--------+-------|
|-------------------| F2 (Aula Magna) | Rossi Mario   | LEZIONE | Ing. Software | 10/12/2026 | 09:00  | 11:00 |
|   [ ↶ Undo ]      | P3 (Lab. Inf.)  | Bianchi Laura | ESAME   | Algoritmi     | 10/12/2026 | 11:00  | 13:00 |
|   [ Esci ]        |                 |               |         |               |            |        |       |
+-------------------+----------------------------------------------------------------------------------------+
```

#### Componenti e interazioni principali
- **Sidebar e pulsante Undo (`IU-01`, `IU-07`):** Mostra l'ora e la data correnti aggiornate ogni secondo, evidenzia la sezione attiva e ospita in basso il pulsante **Undo** (disabilitato quando `isUndoDisponibile() == false`) e **Esci**.
- **Tre modalità di consultazione (`RF-PRE-07`, `RF-PRE-08`, `IU-02`):**
  - *Oggi* (vista iniziale): mostra automaticamente le prenotazioni della data odierna nascondendo la barra dei filtri.
  - *Prenotazioni attive*: mostra le prenotazioni in corso o future (`data > oggi` oppure `data == oggi && oraFine > adesso`) con barra filtri attiva.
  - *Storico*: mostra tutte le prenotazioni registrate (incluse quelle passate) con barra filtri attiva.
- **Filtri combinati (`RF-PRE-08`, `IU-06`, `A09`):** Menu a discesa non editabili per *Aula* (`codice - nome`) e *Docente* (`mail - nome cognome`) e selettore *Data*. Tutti i filtri impostati lavorano in `AND`; *Azzera filtri* ripristina l'elenco completo della vista.
- **Azioni rapide:** I pulsanti icona `+` (verde al passaggio del mouse) e `-` (rosso al passaggio del mouse) consentono rispettivamente di aprire il pannello di inserimento e di eliminare la prenotazione selezionata in tabella (`UC-10`, `UC-11`, `UC-13`, `UC-14`).

---

### 4.3 Pannello Nuova Prenotazione e Dialog Conflitti

#### Wireframe (Pannello `boxNuovaPrenotazione` e `DialogHelper.mostraConflitti`)

```text
Pannello Nuova Prenotazione (a scomparsa in panePrenotazioni):
+-------------------------------------------------------------------+
| Nuova Prenotazione                                        [  X  ] |
|-------------------------------------------------------------------|
| Aula *:         [ F2 - Aula Magna                             v ] |
| Docente *:      [ m.rossi@unisa.it - Mario Rossi              v ] |
| Tipo *:         [ LEZIONE                                     v ] |
| Denominazione *:[ Ingegneria del Software                       ] |
| Data *:         [ 10/12/2026 ]                                    |
| Ora inizio *:   [ 09:00      ]   Ora fine *:   [ 11:00          ] |
| [x] Ricorrente settimanale       Fine serie:   [ 24/12/2026     ] |
|                                          [ Salva prenotazione ]   |
+-------------------------------------------------------------------+

Dialog Conflitti (DialogHelper.mostraConflitti):
+-------------------------------------------------------------------+
| Conflitto di prenotazione                                         |
|-------------------------------------------------------------------|
| [!] Impossibile completare la prenotazione a causa dei seguenti   |
|     conflitti:                                                    |
| +---------------------------------------------------------------+ |
| | • 10/12/2026 09:00-11:00 - Aula F2 già occupata...            | |
| | • 17/12/2026 09:00-11:00 - Docente m.rossi@unisa.it impegnato | |
| +---------------------------------------------------------------+ |
|                                                          [  OK  ] |
+-------------------------------------------------------------------+
```

#### Componenti e interazioni principali
- **Controllo dell'input (`IU-06`, `RD-10`, `RD-12`, `RD-15`):** Aula, docente e tipologia di attività (`TipoAttivita`) sono selezionati tramite `ComboBox`; la data tramite `DatePicker`; gli orari di inizio e fine in formato `HH:mm` sono validati dal metodo `parseOra`.
- **Ricorrenza settimanale (`RF-PRE-02`, `RF-PRE-03`, `A04`):** Spuntando *Ricorrente settimanale* (`chkPrenRicorrente`), si abilita il selettore `dpPrenDataFineSerie`.
- **Gestione conflitti ed errori (`IU-03`, `IU-04`):** In caso di parametri non validi (`DiemSlotException`), `DialogHelper.mostraErrore` segnala il problema mantenendo i dati nel modulo; in caso di sovrapposizioni (`ConflittoPrenotazioneException`), `DialogHelper.mostraConflitti` mostra l'elenco completo in una `TextArea` scorrevole.

---

### 4.4 Sezione Docenti

#### Wireframe

```text
+---------------------------------------------------------------------------------------------------+
| Docenti                                                                                           |
| Cerca docente (e-mail, nome o cognome): [ Rossi                        ]        [ Elimina ]       |
+--------------------------------------------------------------------+------------------------------+
| E-mail                   | Nome             | Cognome              | Dati Docente                 |
|--------------------------+------------------+----------------------| E-mail *:                    |
| m.rossi@unisa.it         | Mario            | Rossi                | [ m.rossi@unisa.it         ] |
| l.bianchi@unisa.it       | Laura            | Bianchi              | Nome *:                      |
|                          |                  |                      | [ Mario                    ] |
|                          |                  |                      | Cognome *:                   |
|                          |                  |                      | [ Rossi                    ] |
|                          |                  |                      | [Inserisci][Modifica][Pulisci]|
+--------------------------------------------------------------------+------------------------------+
```

#### Componenti e interazioni principali
- **Ricerca e ordinamento (`UC-08`, `RF-DOC-04`, `RF-DOC-05`, `IU-02`):** Il campo `txtCercaDocente` filtra la tabella `tblDocenti` per corrispondenza parziale *case-insensitive* su e-mail, nome o cognome.
- **Inserimento e modifica (`UC-05`, `UC-06`, `A01`):** Selezionando una riga in tabella, i campi vengono precompilati e `txtDocEmail` diventa non editabile (`setEditable(false)`) per proteggere l'identificativo. Il pulsante *Pulisci* azzera la selezione e riabilita l'inserimento di un nuovo docente.
- **Cancellazione sicura (`UC-07`, `A02`, `IU-03`, `IU-05`):** *Elimina* chiede conferma tramite `DialogHelper.conferma` e invoca `gestore.rimuoviDocente`, bloccando l'operazione con `DialogHelper.mostraErrore` se il docente ha prenotazioni in corso o future.

---

### 4.5 Sezione Aule e Verifica Disponibilità

#### Wireframe

```text
+---------------------------------------------------------------------------------------------------+
| Aule e Verifica Disponibilità                                                                     |
| Filtri anagrafica: Codice: [     ]  Nome: [          ]  Capienza min.: [ 50  ]  [ Filtra ]        |
| Verifica libere:   Data: [ 10/12/2026 ]  Inizio: [ 09:00 ]  Fine: [ 11:00 ]   [ Cerca libere ]    |
+--------------------------------------------------------------------+------------------------------+
| Codice | Nome              | Edificio    | Piano | Capienza        | Dati Aula                    |
|--------+-------------------+-------------+-------+-----------------| Codice *: [ F2             ] |
| F2     | Aula Magna        | Edificio F  | 0     | 250             | Nome *:   [ Aula Magna     ] |
| P3     | Lab. Informatica  | Edificio F2 | -1    | 60              | Edificio *:[ Edificio F    ] |
|        |                   |             |       |                 | Piano *:  [ 0              ] |
|        |                   |             |       |                 | Capienza *:[ 250           ] |
|        |                   |             |       |                 | [Inserisci][Modifica][Pulisci]|
+--------------------------------------------------------------------+------------------------------+
```

#### Componenti e interazioni principali
- **Gestione anagrafica (`UC-01`…`UC-04`, `A01`, `A02`):** Permette di filtrare `tblAule` per codice, nome e capienza minima (`onCercaAule`), inserire nuove aule (`onInserisciAula`), aggiornare quelle esistenti con campo *Codice* bloccato (`onModificaAula`) ed eliminare aule prive di prenotazioni attive o future (`onEliminaAula`).
- **Verifica disponibilità (`UC-09`, `RF-PRE-01`, `BF-02`):** Impostando data, ora inizio (`HH:mm`), ora fine (`HH:mm`) ed eventuale capienza minima, il pulsante dedicato (`onCercaAuleDisponibili`) aggiorna `tblAule` mostrando esclusivamente le aule libere e capienti nella fascia richiesta (`IU-02`).

---

### 4.6 Finestre di dialogo e conferma (`DialogHelper`)

#### Wireframe (`DialogHelper.chiediCancellazioneSerie`)

```text
+------------------------------------------------------------------------+
| Elimina prenotazione ricorrente                                        |
+------------------------------------------------------------------------+
| [?] Questa prenotazione fa parte di una serie ricorrente.              |
|     Cosa vuoi eliminare?                                               |
|                                                                        |
|     [ Solo questa occorrenza ]  [ Questa e tutte le successive ]       |
|                                                              [ Annulla ]|
+------------------------------------------------------------------------+
```

#### Componenti e interazioni principali
- **Conferma esplicita (`IU-05`):** Le eliminazioni di aule, docenti e prenotazioni singole passano da `DialogHelper.conferma` con pulsanti `"Sì"` e `"No"`.
- **Gestione serie (`UC-14`, `RF-PRE-10`, `RF-PRE-11`, `A06`):** Per le prenotazioni ricorrenti (`getIdSerie() != null`), `DialogHelper.chiediCancellazioneSerie()` restituisce `SOLO_OCCORRENZA`, `OCCORRENZA_e_SUCCESSIVE` oppure `ANNULLA`.

---

## Appendice A — Matrice di tracciabilità

La tabella seguente collega le assunzioni, i requisiti funzionali, i requisiti sui dati, i requisiti di interfaccia, i requisiti non funzionali e i vincoli dell'SRS v1.4 ai componenti progettati e alle verifiche previste.

| Codice | Categoria | Casi d'Uso | Componenti Progettati (`it.unisa.diemslot.*`) | Casi di Test / Verifica |
| :--- | :--- | :--- | :--- | :--- |
| **A01** | Assunzione (Anagrafiche) | `UC-02`, `UC-06` | `model.Aula#conDati`, `model.Docente#conNome`, `ui.MainController#configuraSelezioneTabelle` | `TestGestoreArchivio#modificaAula_codiceInvariato`, `TestGestoreArchivio#modificaDocente_emailInvariata` |
| **A02** | Assunzione (Integrità e Storico) | `UC-02`, `UC-03`, `UC-06`, `UC-07` | `model.Prenotazione#isAttiva`, campi snapshot in `model.Prenotazione`, `service.GestoreArchivio#haPrenotazioniAttiveAula`, `service.GestoreArchivio#haPrenotazioniAttiveDocente`, `service.GestoreArchivio#modificaAula`, `service.GestoreArchivio#modificaDocente` | `TestGestoreArchivio#rimuoviAula_conPrenotazioniAttive_rifiutata`, `TestGestoreArchivio#rimuoviAula_soloPrenotazioniPassate_ok`, `TestGestoreArchivio#rimuoviDocente_conPrenotazioniAttive_rifiutata`, `TestGestoreArchivio#rimuoviDocente_soloPrenotazioniPassate_ok`, `TestGestoreArchivio#modificaAnagrafica_nonAlteraStoricoPrenotazioni` |
| **A03** | Assunzione (Temporale) | `UC-09`, `UC-16` | `model.Prenotazione#siSovrappone`, `model.Prenotazione#siSovrapponeA`, `service.VerificatoreConflitti#trovaConflitti` | `TestPrenotazione#sovrapposizione_casiLimite`, `TestPrenotazione#adiacenti_nonInConflitto` |
| **A04** | Assunzione (Ricorrenza) | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestGestoreArchivio#serieSettimanale_generaOccorrenzeAttese` |
| **A05** | Assunzione (Integrità Serie) | `UC-11`, `UC-15`, `UC-16` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente`, `service.GestoreArchivio#cancellaSerieDa`, `service.GestoreArchivio#annullaUltimaOperazione`, `model.Archivio#copia` | `TestGestoreArchivio#serieConConflitto_rifiutataAtomicamente`, `TestGestoreArchivio#undoSerie_ripristinaTutteLeOccorrenze` |
| **A06** | Assunzione (Cancellazione Serie) | `UC-14` | `service.GestoreArchivio#cancellaSerieDa`, `ui.DialogHelper#chiediCancellazioneSerie`, `ui.SceltaCancellazioneSerie` | `TestGestoreArchivio#cancellaSerie_daOccorrenzaSelezionata` |
| **A07** | Assunzione (Temporale) | `UC-10`, `UC-11` | `model.Prenotazione` (costruttore senza vincolo passato), `persistence.FileArchivioRepository#carica` | `TestPersistenza#caricaPrenotazioniStoriche_ok` |
| **A08** | Assunzione (Dominio) | `UC-10`, `UC-11` | `model.TipoAttivita` | `TestPrenotazione#tipoAttivita_soloValoriAmmessi` |
| **A09** | Assunzione (Ricerca e Filtri) | `UC-12` | `service.GestoreArchivio#elencaPrenotazioni` | `TestGestoreArchivio#filtraPrenotazioni_dataEsatta` |
| **A10** | Assunzione (Persistenza) | Avvio (`BF-01`) | `persistence.FileArchivioRepository#carica`, `exception.PersistenzaException#isArchivioCorrotto`, `service.GestoreArchivio#inizializza`, `App`, `ui.DialogHelper#mostraErrore` | `TestPersistenza#fileCorrotto_nonSovrascritto`, `TestPersistenza#fileCorrotto_rinominatoConTimestamp` |
| **RF-AUL-01** | Gestione Aule | `UC-01` | `model.Aula`, `service.GestoreArchivio#inserisciAula`, `ui.MainController#onInserisciAula` | `TestGestoreArchivio#inserisciAula_ok`, `TestGestoreArchivio#inserisciAula_codiceDuplicato` |
| **RF-AUL-02** | Gestione Aule | `UC-02` | `model.Aula#conDati`, `service.GestoreArchivio#modificaAula`, `ui.MainController#onModificaAula` | `TestGestoreArchivio#modificaAula_ok` |
| **RF-AUL-03** | Gestione Aule | `UC-03` | `service.GestoreArchivio#rimuoviAula`, `ui.MainController#onEliminaAula` | `TestGestoreArchivio#rimuoviAula_ok` |
| **RF-AUL-04** | Gestione Aule | `UC-04` | `service.GestoreArchivio#cercaAule`, `ui.MainController#onCercaAule` | `TestGestoreArchivio#elencoAule_completo` |
| **RF-AUL-05** | Gestione Aule | `UC-04` | `service.GestoreArchivio#cercaAule`, `ui.MainController#onCercaAule` | `TestGestoreArchivio#cercaAule_sottostringaCodice`, `TestGestoreArchivio#cercaAule_sottostringaNome_caseInsensitive` |
| **RF-AUL-06** | Gestione Aule | `UC-04` | `service.GestoreArchivio#cercaAule`, `ui.MainController#onCercaAule` | `TestGestoreArchivio#cercaAule_capienzaMinima` |
| **RF-AUL-07** | Gestione Aule | `UC-04` | `service.GestoreArchivio#cercaAule`, `ui.MainController#onCercaAule` | `TestGestoreArchivio#cercaAule_criteriCombinatiAND` |
| **RF-DOC-01** | Gestione Docenti | `UC-05` | `model.Docente`, `service.GestoreArchivio#inserisciDocente`, `ui.MainController#onInserisciDocente` | `TestGestoreArchivio#inserisciDocente_ok`, `TestGestoreArchivio#inserisciDocente_emailDuplicata` |
| **RF-DOC-02** | Gestione Docenti | `UC-06` | `model.Docente#conNome`, `service.GestoreArchivio#modificaDocente`, `ui.MainController#onModificaDocente` | `TestGestoreArchivio#modificaDocente_ok` |
| **RF-DOC-03** | Gestione Docenti | `UC-07` | `service.GestoreArchivio#rimuoviDocente`, `ui.MainController#onEliminaDocente` | `TestGestoreArchivio#rimuoviDocente_ok` |
| **RF-DOC-04** | Gestione Docenti | `UC-08` | `service.GestoreArchivio#cercaDocenti`, `ui.MainController#onCercaDocenti` | `TestGestoreArchivio#elencoDocenti_ordinatoCognomeNome` |
| **RF-DOC-05** | Gestione Docenti | `UC-08` | `service.GestoreArchivio#cercaDocenti`, `ui.MainController#onCercaDocenti` | `TestGestoreArchivio#cercaDocenti_perCognome`, `TestGestoreArchivio#cercaDocenti_perEmail` |
| **RF-PRE-01** | Gestione Prenotazioni | `UC-09` | `service.GestoreArchivio#cercaAuleDisponibili`, `model.Prenotazione#siSovrappone`, `ui.MainController#onCercaAuleDisponibili` | `TestGestoreArchivio#auleLibere_fasciaOraria`, `TestGestoreArchivio#auleLibere_conCapienzaMinima` |
| **RF-PRE-02** | Gestione Prenotazioni | `UC-10` | `model.Prenotazione`, `service.GestoreArchivio#inserisciPrenotazione`, `ui.MainController#onSalvaPrenotazione` | `TestGestoreArchivio#inserisciPrenotazioneSingola_ok` |
| **RF-PRE-03** | Gestione Prenotazioni | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente`, `ui.MainController#onSalvaPrenotazione` | `TestGestoreArchivio#inserisciPrenotazioneRicorrente_ok` |
| **RF-PRE-04** | Gestione Prenotazioni | `UC-16` | `service.VerificatoreConflitti#trovaConflitti`, `model.Prenotazione#siSovrapponeA` | `TestGestoreArchivio#conflittoAula_rilevato`, `TestGestoreArchivio#conflittoDocente_rilevato` |
| **RF-PRE-05** | Gestione Prenotazioni | `UC-16` | `service.GestoreArchivio#inserisciPrenotazione`, `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestGestoreArchivio#conflitto_archivioInvariato` |
| **RF-PRE-06** | Gestione Prenotazioni | `UC-16` | `model.ConflittoPrenotazione`, `exception.ConflittoPrenotazioneException`, `service.VerificatoreConflitti#trovaConflitti` | `TestGestoreArchivio#conflitto_restituisceTutteLePrenotazioniInConflitto` |
| **RF-PRE-07** | Gestione Prenotazioni | `UC-12` | `model.Prenotazione#compareTo`, `service.GestoreArchivio#elencaPrenotazioni` | `TestGestoreArchivio#elencoPrenotazioni_ordineCronologico` |
| **RF-PRE-08** | Gestione Prenotazioni | `UC-12` | `service.GestoreArchivio#elencaPrenotazioni`, `ui.MainController#ricaricaTabellaPrenotazioni` | `TestGestoreArchivio#filtraPrenotazioni_perAula`, `TestGestoreArchivio#filtraPrenotazioni_perDocente`, `TestGestoreArchivio#filtraPrenotazioni_perData`, `TestGestoreArchivio#filtraPrenotazioni_filtriCombinatiAND` |
| **RF-PRE-09** | Gestione Prenotazioni | `UC-13` | `service.GestoreArchivio#cancellaPrenotazione`, `ui.MainController#onRimuoviPrenotazione` | `TestGestoreArchivio#cancellaPrenotazioneSingola_ok` |
| **RF-PRE-10** | Gestione Prenotazioni | `UC-14` | `service.GestoreArchivio#cancellaPrenotazione`, `ui.MainController#onRimuoviPrenotazione` | `TestGestoreArchivio#cancellaSoloOccorrenza_ok` |
| **RF-PRE-11** | Gestione Prenotazioni | `UC-14` | `service.GestoreArchivio#cancellaSerieDa`, `ui.MainController#onRimuoviPrenotazione` | `TestGestoreArchivio#cancellaOccorrenzaESuccessive_ok` |
| **RF-PER-01** | Persistenza | Avvio (`BF-01`) | `persistence.ArchivioRepository#carica`, `persistence.FileArchivioRepository#carica`, `service.GestoreArchivio#inizializza` | `TestPersistenza#caricaArchivio_ok` |
| **RF-PER-02** | Persistenza | Modifiche archivio | `persistence.ArchivioRepository#salva`, `persistence.FileArchivioRepository#salva`, `service.GestoreArchivio` | `TestPersistenza#salvaDopoInserimento`, `TestPersistenza#salvaDopoModifica`, `TestPersistenza#salvaDopoCancellazione`, `TestPersistenza#salvaDopoUndo` |
| **RF-ARC-01** | Gestione Archivio | `UC-15` | `service.GestoreArchivio#annullaUltimaOperazione`, `model.Archivio#copia` | `TestGestoreArchivio#undoUltimaOperazione_ok`, `TestGestoreArchivio#undoCancellazioneSerie_ripristinaTutto` |
| **RF-ARC-02** | Gestione Archivio | `UC-15` | `service.GestoreArchivio#annullaUltimaOperazione`, `service.GestoreArchivio#isUndoDisponibile` | `TestGestoreArchivio#undoSecondoConsecutivo_nonConsentito` |
| **RD-01** | Dati (Validazione) | `UC-01` | `model.Aula` (costruttore), `exception.DiemSlotException` | `TestAula#codice_vuotoRifiutato`, `TestAula#codice_trimmed` |
| **RD-02** | Dati (Unicità) | `UC-01` | `model.Aula#equals`, `model.Archivio#trovaAula`, `service.GestoreArchivio#inserisciAula` | `TestGestoreArchivio#codiceAula_unicoCaseInsensitive` |
| **RD-03** | Dati (Validazione) | `UC-01`, `UC-02` | `model.Aula` (costruttore e `conDati`) | `TestAula#nomeEdificio_vuotiRifiutati` |
| **RD-04** | Dati (Validazione) | `UC-01`, `UC-02` | `model.Aula` (costruttore e `conDati`) | `TestAula#capienza_nonPositivaRifiutata` |
| **RD-05** | Dati (Validazione) | `UC-01`, `UC-02` | `model.Aula` (costruttore e `conDati`) | `TestAula#piano_negativoAmmesso` |
| **RD-06** | Dati (Validazione) | `UC-04`, `UC-09` | `service.GestoreArchivio#cercaAuleDisponibili`, `service.GestoreArchivio#cercaAule`, `ui.MainController#onCercaAuleDisponibili` | `TestGestoreArchivio#capienzaMinima_nonPositivaRifiutata` |
| **RD-07** | Dati (Validazione) | `UC-05` | `model.Docente` (costruttore) | `TestDocente#email_formatoNonValido`, `TestDocente#email_parteLocaleVuota_rifiutata`, `TestDocente#email_dominioNonUnisa_rifiutata` |
| **RD-08** | Dati (Unicità) | `UC-05` | `model.Docente#equals`, `model.Archivio#trovaDocente`, `service.GestoreArchivio#inserisciDocente` | `TestGestoreArchivio#emailDocente_unicaCaseInsensitive` |
| **RD-09** | Dati (Validazione) | `UC-05`, `UC-06` | `model.Docente` (costruttore e `conNome`) | `TestDocente#nomeCognome_vuotiRifiutati` |
| **RD-10** | Dati (Validazione) | `UC-10`, `UC-11` | `model.Prenotazione` (costruttore), `model.TipoAttivita` | `TestPrenotazione#tipoAttivita_nonAmmessoRifiutato` |
| **RD-11** | Dati (Validazione) | `UC-10`, `UC-11` | `model.Prenotazione` (costruttore) | `TestPrenotazione#denominazione_vuotaRifiutata` |
| **RD-12** | Dati (Temporale) | `UC-09`, `UC-10`, `UC-11` | `model.Prenotazione` (costruttore), `service.GestoreArchivio#cercaAuleDisponibili` | `TestPrenotazione#oraInizio_nonPrecedenteOraFine_rifiutata` |
| **RD-13** | Dati (Temporale) | `UC-10`, `UC-11` | `model.Prenotazione`, `service.GestoreArchivio#inserisciPrenotazione`, `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestGestoreArchivio#orarioPassatoOggi_rifiutato` |
| **RD-14** | Dati (Ricorrenza) | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestGestoreArchivio#dataFineRicorrenza_precedenteRifiutata` |
| **RD-15** | Dati (Temporale) | `UC-09`, `UC-10`, `UC-11` | `model.Prenotazione` (costruttore) | `TestPrenotazione#orariFuoriFascia_rifiutati`, `TestPrenotazione#orariEstremiFascia_ammessi` |
| **IU-01** | Interfaccia Utente | Navigazione | `ui.MainController`, `MainView.fxml` (sidebar con viste `Oggi`, `Prenotazioni attive`, `Storico`, `Docenti`, `Aule`) | Verifica manuale GUI |
| **IU-02** | Interfaccia Utente | `UC-04`, `UC-08`, `UC-09`, `UC-12` | `ui.MainController` (`TableView` `tblPrenotazioni`, `tblDocenti`, `tblAule`) | Verifica manuale GUI |
| **IU-03** | Interfaccia Utente | Flussi alternativi | `ui.DialogHelper#mostraErrore` e blocchi `catch (DiemSlotException)` in `ui.MainController` | Verifica manuale GUI |
| **IU-04** | Interfaccia Utente | `UC-10`, `UC-11`, `UC-16` | `ui.DialogHelper#mostraConflitti`, `ui.MainController#onSalvaPrenotazione` | Verifica manuale GUI |
| **IU-05** | Interfaccia Utente | `UC-03`, `UC-07`, `UC-13`, `UC-14` | `ui.DialogHelper#conferma`, `ui.DialogHelper#chiediCancellazioneSerie`, `ui.MainController` | Verifica manuale GUI |
| **IU-06** | Interfaccia Utente | `UC-09`, `UC-10`, `UC-11`, `UC-12` | `ui.MainController` (`ComboBox`, `DatePicker`), `service.GestoreArchivio#getAuleFiltro`, `service.GestoreArchivio#getDocentiFiltro` | Verifica manuale GUI |
| **IU-07** | Interfaccia Utente | `UC-15` | `ui.MainController#aggiornaTutto`, `ui.MainController#onAnnullaModifica`, `service.GestoreArchivio#isUndoDisponibile` | Verifica manuale GUI |
| **RNF-01** | Non Funzionale | Persistenza | `persistence.FileArchivioRepository` (`StandardCharsets.UTF_8`, file assente → `new Archivio()`) | `TestPersistenza#fileAssente_archivioVuoto`, `TestPersistenza#encodingUTF8_caratteriAccentati` |
| **RNF-02** | Non Funzionale | Tolleranza guasti | `persistence.FileArchivioRepository#carica`, `persistence.FileArchivioRepository#salva` (`PersistenzaException`) | `TestPersistenza#fileCorrotto_nonAlterato`, `TestPersistenza#permessiNegati_errore` |
| **RNF-03** | Non Funzionale | Architettura | Separazione package `model`, `service`, `persistence`, `exception` senza import `javafx.*` | Ispezione import nei package non-UI |
| **RNF-04** | Non Funzionale | Testabilità | Passaggio di `ArchivioRepository` e `Clock` al costruttore di `service.GestoreArchivio` | Esecuzione `mvn test` |
| **RNF-05** | Non Funzionale | Prestazioni | Strutture in memoria in `model.Archivio`; scenario di prova: 100 aule, 500 docenti e 20.000 prenotazioni, su desktop dual-core o superiore con almeno 4 GB RAM | `TestPrestazioni#auleLibere_20000Prenotazioni`, `TestPrestazioni#verificaConflitti_20000Prenotazioni`, `TestPrestazioni#filtraggio_20000Prenotazioni`; ciascuna operazione deve completarsi in meno di 1 s |
| **RNF-06** | Non Funzionale | Portabilità | `java.nio.file.Path`, `StandardCharsets.UTF_8` in `persistence.FileArchivioRepository` e `App` | Build (`mvn package`), `mvn test` e avvio GUI su Windows, Linux e macOS |
| **VIN-01** | Vincolo Progetto | Struttura progetto | Configurazione Maven Java 17 (`pom.xml`) e sorgenti `it.unisa.diemslot` e sottopackage | Verifica `pom.xml` (Java 17+) |
| **VIN-02** | Vincolo Progetto | GUI | Package `it.unisa.diemslot`, `it.unisa.diemslot.ui` e vista `/fxml/MainView.fxml` | Verifica `pom.xml` (JavaFX) |
| **VIN-03** | Vincolo Progetto | Build | Configurazione `pom.xml` e plugin `javafx-maven-plugin` | `mvn clean compile` |
| **VIN-04** | Vincolo Progetto | Testing | Suite JUnit 5 in `src/test/java/it/unisa/diemslot/` | `mvn test` |
| **VIN-05** | Vincolo Progetto | Persistenza | `persistence.FileArchivioRepository` su file locale (`java.io`) | `TestPersistenza#salvataggioSuFileLocale`, assenza dipendenze DBMS |
| **VIN-06** | Vincolo Progetto | Documentazione | Commenti Doxygen su tutte le classi e i metodi pubblici di `it.unisa.diemslot.*` | Generazione Doxygen senza warning |
| **VIN-07** | Vincolo Progetto | Versioning | Repository GitHub pubblico con documenti SRS/SDD, sorgenti e test | Verifica repository remoto e commit history |
