# DIEMSlot — Documento di Progettazione del Sistema (SDD)

| Metadati Documento | Dettagli |
| :--- | :--- |
| **Progetto** | DIEMSlot — Sistema di Gestione e Prenotazione di Aule Universitarie |
| **Corso** | Ingegneria del Software — DIEM, Università degli Studi di Salerno |
| **Versione** | 2.5 (Versione finale) |
| **Riferimento** | Documento di Specifica dei Requisiti (SRS) v1.4 |

Il presente documento descrive la progettazione dell'architettura, dei dati, del comportamento e dell'interfaccia utente di **DIEMSlot**, sulla base dei requisiti definiti nell'SRS v1.4. La soluzione è pensata per un'applicazione desktop monoutente e privilegia una struttura chiara e semplice da realizzare. L'Appendice A collega i requisiti alle classi previste e ai relativi test.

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
   - [4.2 Finestra principale e Scheda Prenotazioni](#42-finestra-principale-e-scheda-prenotazioni)
   - [4.3 Dialog Nuova Prenotazione](#43-dialog-nuova-prenotazione)
   - [4.4 Dialog Conflitti](#44-dialog-conflitti)
   - [4.5 Schede Aule e Docenti e Dialog Modulo](#45-schede-aule-e-docenti-e-dialog-modulo)
   - [4.6 Scheda Disponibilità](#46-scheda-disponibilità)
   - [4.7 Dialog Conferma Cancellazione](#47-dialog-conferma-cancellazione)
- [Appendice A — Matrice di tracciabilità](#appendice-a--matrice-di-tracciabilità)

---

## 1. Architettura del sistema

**DIEMSlot** è un'applicazione desktop monoutente realizzata in Java 17 con interfaccia grafica JavaFX e sistema di build Apache Maven (`VIN-01`…`VIN-04`). L'intero archivio (aule, docenti e prenotazioni) è mantenuto in memoria centrale e salvato su un file locale in codifica UTF-8 al termine di ogni modifica (`VIN-05`, `RNF-01`, `RF-PER-02`). L'assenza di concorrenza multiutente e di database remoti consente di adottare una struttura a livelli semplice e modulare, in cui tutta la logica applicativa è verificabile con test automatici senza avviare la grafica.

### 1.1 Moduli principali e responsabilità

Il codice sorgente è organizzato sotto il package radice `it.unisa.diemslot`, suddiviso in cinque package:

| Package | Responsabilità | Classi / Interfacce contenute | Dipendenze |
| :--- | :--- | :--- | :--- |
| `it.unisa.diemslot.ui` | **Interfaccia grafica:** gestisce le schermate JavaFX (file FXML), gli eventi utente, il passaggio tra schede e le finestre di avviso, conflitto e conferma (`IU-01`…`IU-07`). Non contiene regole applicative. | `DIEMSlotApp`, `MainController`, `AuleController`, `DocentiController`, `PrenotazioniController`, `DisponibilitaController`, `DialogHelper`, `SceltaCancellazioneSerie` | `service`, `model`, `exception`, JavaFX; `persistence` solo all'avvio |
| `it.unisa.diemslot.service` | **Logica applicativa:** gestisce i casi d'uso (`UC-01`…`UC-16`), controlla i vincoli tra dati, crea le prenotazioni ricorrenti, rileva i conflitti e gestisce l'Undo. | `GestoreArchivio`, `VerificatoreConflitti` | `model`, `persistence` (interfaccia `ArchivioRepository`), `exception` |
| `it.unisa.diemslot.persistence` | **Salvataggio su disco:** legge e scrive l'archivio su un file locale UTF-8 tramite Java I/O (`java.io`) e gestisce file assenti o danneggiati. | `ArchivioRepository` (interfaccia), `FileArchivioRepository` | `model`, `exception`, JDK (`java.io`, `java.nio.file`) |
| `it.unisa.diemslot.model` | **Dati del dominio:** definisce le entità (`Aula`, `Docente`, `Prenotazione`), l'enumerazione `TipoAttivita`, il contenitore `Archivio` e la classe `ConflittoPrenotazione`. Contiene i controlli sui singoli campi e il calcolo delle sovrapposizioni. | `Aula`, `Docente`, `Prenotazione`, `TipoAttivita`, `Archivio`, `ConflittoPrenotazione` | `exception` e JDK (`java.time`, `java.util`) |
| `it.unisa.diemslot.exception` | **Gestione errori:** raccoglie le 3 eccezioni usate per segnalare dati non validi, conflitti di prenotazione ed errori di lettura/scrittura su file. | `DiemSlotException`, `ConflittoPrenotazioneException`, `PersistenzaException` | JDK; usato dagli altri package |

### 1.2 Diagramma dei package e analisi delle dipendenze

```mermaid
flowchart TB
    UI["it.unisa.diemslot.ui<br/>DIEMSlotApp, Controller JavaFX, DialogHelper"]
    SV["it.unisa.diemslot.service<br/>GestoreArchivio, VerificatoreConflitti"]
    PE["it.unisa.diemslot.persistence<br/>ArchivioRepository, FileArchivioRepository"]
    MO["it.unisa.diemslot.model<br/>Aula, Docente, Prenotazione, Archivio"]
    EX["it.unisa.diemslot.exception<br/>DiemSlotException, ConflittoPrenotazioneException, PersistenzaException"]

    UI -.->|invoca operazioni| SV
    UI -.->|legge dati| MO
    UI -.->|gestisce errori| EX
    UI -.->|solo DIEMSlotApp crea FileArchivioRepository| PE
    SV -.->|usa ArchivioRepository| PE
    SV -.->|gestisce e interroga| MO
    SV -.->|usa eccezioni| EX
    PE -.->|legge e salva| MO
    PE -.->|segnala errori su file| EX
```

**Commento sulle dipendenze.** Le frecce tratteggiate indicano che un package utilizza le classi di un altro senza creare dipendenze circolari:
- **`model`** contiene i dati principali e le loro regole di validazione; non dipende né da JavaFX né dal salvataggio su file.
- **`persistence`** dipende da `model` per ricostruire e salvare `Archivio` e le sue entità.
- **`service`** dipende da `model` e dall'interfaccia `ArchivioRepository`, senza legarsi direttamente al file system.
- **`ui`** è l'unico package che usa JavaFX; la classe di avvio `DIEMSlotApp` crea `FileArchivioRepository` e lo passa a `GestoreArchivio`.

### 1.3 Scelte architetturali principali

| Scelta | Componenti coinvolti | Ruolo e motivazione progettuale |
| :--- | :--- | :--- |
| **Struttura a livelli** | `ui`, `service`, `model`, `persistence` | Separa interfaccia grafica, logica applicativa, dati e salvataggio su file in moduli distinti e privi di dipendenze circolari. |
| **Model-View-Controller (MVC)** | *Model:* `model` + `GestoreArchivio`<br>*View:* file `.fxml` + `DialogHelper`<br>*Controller:* `MainController` e controller di scheda | Separa la grafica (FXML) dalla gestione dei pulsanti (Controller JavaFX) e dai dati dell'applicazione (`GestoreArchivio`). |
| **Punto di accesso unico** | `GestoreArchivio` | Raccoglie tutte le operazioni disponibili per l'interfaccia grafica in un'unica classe, nascondendo la gestione interna delle liste, dei conflitti e del salvataggio. |
| **Separazione dal salvataggio su disco** | `ArchivioRepository`, `FileArchivioRepository` | Permette alla logica applicativa di salvare e caricare i dati tramite un'interfaccia semplice, così nei test JUnit si può usare un archivio in memoria senza toccare il disco. |
| **Stream Java I/O** | `FileArchivioRepository` | Usa `BufferedReader` e `BufferedWriter` per leggere e scrivere il file in UTF-8 (`RNF-01`), evitando librerie esterne. |
| **Copia di sicurezza per Undo** | `GestoreArchivio` (`corrente`, `precedente`) e `Archivio.copia()` | Conserva una copia dello stato precedente per consentire l'annullamento dell'ultima operazione (`RF-ARC-01`, `RF-ARC-02`). |
| **Parametri passati dall'esterno** | Costruttore di `GestoreArchivio(ArchivioRepository, Clock)` | Riceve dall'esterno sia il componente di salvataggio sia l'orologio (`java.time.Clock`), così nei test è possibile fissare data e ora per verificare prenotazioni passate (`RD-13`) e attive (`A02`). |

### 1.4 Soddisfacimento dei requisiti non funzionali e vincoli

- **Codifica UTF-8 e primo avvio (`RNF-01`):** `FileArchivioRepository` usa `StandardCharsets.UTF_8` in lettura e scrittura e crea un `Archivio` vuoto se il file non esiste ancora.
- **Gestione errori su file (`RNF-02`, `A10`):** Se all'avvio il file risulta danneggiato, viene rinominato conservando i dati (`nome_corrotto_timestamp`) e viene sollevata `PersistenzaException` con `archivioCorrotto = true`. Se invece si verifica un errore di sistema (es. permessi negati o disco pieno), solleva `PersistenzaException` con `archivioCorrotto = false` senza toccare il file esistente. Il salvataggio avviene prima su un file temporaneo e poi sostituisce quello definitivo (`ATOMIC_MOVE` se supportato dal sistema operativo, altrimenti `REPLACE_EXISTING`).
- **Separazione dalla grafica e testabilità (`RNF-03`, `RNF-04`, `VIN-04`):** I package `model`, `service` e `persistence` non contengono alcun riferimento a JavaFX, permettendo di eseguire tutta la suite JUnit tramite `mvn test`.
- **Prestazioni (`RNF-05`):** Le ricerche operano direttamente sulle collezioni in memoria. Il rispetto della soglia massima di 1 secondo per ricerca disponibilità, filtraggio e verifica conflitti verrà verificato con test su un archivio di **100 aule, 500 docenti e 20.000 prenotazioni** su un PC desktop standard (dual-core o superiore, almeno 4 GB di RAM).
- **Portabilità e standard (`RNF-06`, `VIN-01`…`VIN-07`):** Uso di `java.nio.file.Path`, JavaFX e JUnit 5, con commenti Doxygen su classi e metodi pubblici.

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

#### 2.1.2 Diagramma delle classi dei package `service`, `persistence`, `ui` ed `exception`

```mermaid
classDiagram
    direction TB

    class DIEMSlotApp {
        +start(primaryStage) void
        +main(args) void
    }

    class MainController {
        +initialize() void
        +setGestore(gestore, archivioCorrotto) void
        +aggiornaTutteLeViste() void
        -onUndo() void
    }

    class AuleController {
        -Runnable onArchivioModificato
        +init(gestore, onArchivioModificato) void
        +aggiorna() void
        -onCerca() void
        -onNuovaAula() void
        -onModificaAula() void
        -onCancellaAula() void
    }

    class DocentiController {
        -Runnable onArchivioModificato
        +init(gestore, onArchivioModificato) void
        +aggiorna() void
        -onCerca() void
        -onNuovoDocente() void
        -onModificaDocente() void
        -onCancellaDocente() void
    }

    class PrenotazioniController {
        -Runnable onArchivioModificato
        +init(gestore, onArchivioModificato) void
        +aggiorna() void
        -onFiltra() void
        -onAzzeraFiltri() void
        -onNuovaPrenotazione() void
        -onCancellaPrenotazione() void
    }

    class DisponibilitaController {
        +init(gestore) void
        +aggiorna() void
        -onCercaDisponibilita() void
    }

    class SceltaCancellazioneSerie {
        <<enumeration>>
        ANNULLA
        SOLO_OCCORRENZA
        OCCORRENZA_E_SUCCESSIVE
    }

    class DialogHelper {
        +mostraErrore(titolo, messaggio) void
        +mostraAvviso(titolo, messaggio) void
        +mostraConflitti(conflitti) void
        +chiediConferma(titolo, messaggio) boolean
        +chiediModalitaCancellazioneSerie() SceltaCancellazioneSerie
    }

    class GestoreArchivio {
        -Clock clock
        +GestoreArchivio(repository, clock)
        +inizializza() boolean
        +inserisciAula(codice, nome, edificio, piano, capienza) void
        +modificaAula(codice, nome, edificio, piano, capienza) void
        +rimuoviAula(codice) void
        +cercaAule(codice, nome, capienzaMinima) List
        +haPrenotazioniAttiveAula(codice) boolean
        +inserisciDocente(email, nome, cognome) void
        +modificaDocente(email, nome, cognome) void
        +rimuoviDocente(email) void
        +cercaDocenti(chiave) List
        +haPrenotazioniAttiveDocente(email) boolean
        +cercaAuleDisponibili(data, inizio, fine, capienzaMinima) List
        +inserisciPrenotazione(...) void
        +inserisciPrenotazioneRicorrente(...) void
        +elencaPrenotazioni(codiceAula, emailDocente, data) List
        +cancellaPrenotazione(id) void
        +cancellaSerieDa(id) void
        +getAuleFiltro() Map
        +getDocentiFiltro() Map
        +annullaUltimaOperazione() void
        +isUndoDisponibile() boolean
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
        -Path percorsoFile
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

    DIEMSlotApp ..> FileArchivioRepository : crea
    DIEMSlotApp ..> GestoreArchivio : crea
    DIEMSlotApp --> "1" MainController : carica
    MainController *-- "1" AuleController
    MainController *-- "1" DocentiController
    MainController *-- "1" PrenotazioniController
    MainController *-- "1" DisponibilitaController
    MainController --> "1" GestoreArchivio
    AuleController --> "1" GestoreArchivio
    DocentiController --> "1" GestoreArchivio
    PrenotazioniController --> "1" GestoreArchivio
    DisponibilitaController --> "1" GestoreArchivio
    AuleController ..> DialogHelper
    DocentiController ..> DialogHelper
    PrenotazioniController ..> DialogHelper
    DialogHelper ..> SceltaCancellazioneSerie
    DisponibilitaController ..> DialogHelper
    MainController ..> DialogHelper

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
    - `Docente(mail, nome, cognome)`: rimuove spazi iniziali e finali e normalizza `mail` in minuscolo (`trim().toLowerCase()`). *Precondizione:* `nome` e `cognome` non vuoti; `mail` conforme all'espressione regolare istituzionale (parte locale non vuota, singolo `@` e dominio `unisa.it` oppure `<sottodominio>.unisa.it`). Se violato, solleva `DiemSlotException`.
    - `conNome(nome, cognome)`: restituisce un nuovo `Docente` con la stessa `mail` (`A01`, `RF-DOC-02`).
    - `equals` / `hashCode`: confrontano `mail` senza distinzione tra maiuscole e minuscole (`RD-08`).

- **`TipoAttivita` (Enumerazione)**
  - **Responsabilità:** Definisce le tipologie di attività prenotabili (`A08`, `RD-10`): `LEZIONE`, `ESAME`, `SEMINARIO`, `ALTRO`. Espone il metodo `getEtichetta()` che restituisce il valore enumerato corrente.

- **`Prenotazione` (Immutabile, `Comparable<Prenotazione>`, `Serializable`)**
  - **Responsabilità:** Rappresenta una singola prenotazione (singola se `idSerie == null`, parte di una serie ricorrente se `idSerie != null`). Controlla i campi obbligatori e la coerenza degli orari (`RD-10`, `RD-11`, `RD-12`), calcola le sovrapposizioni (`A03`) e verifica se la prenotazione è in corso in un determinato istante (`A02`).
  - **Attributi:** `id` (`UUID`), `idSerie` (`UUID` nullable), `codiceAula`, `nomeAula`, `mailDocente`, `nomeDocente`, `cognomeDocente`, `tipoAttivita` (`TipoAttivita`), `denominazione`, `data` (`LocalDate`), `oraInizio` (`LocalTime`), `oraFine` (`LocalTime`).
  - **Metodi principali:**
    - `Prenotazione(...)`: applica `.trim()` ai campi testuali. *Precondizione:* campi obbligatori non nulli e non vuoti, `oraInizio.isBefore(oraFine)`. Il costruttore non impone vincoli su date passate o fascia oraria massima, così da consentire il caricamento dello storico da file (`A07`). Se violato, solleva `DiemSlotException`.
    - I campi `nomeAula`, `nomeDocente` e `cognomeDocente` salvano i dati dell'aula e del docente al momento in cui viene creata la prenotazione: eventuali modifiche o cancellazioni successive nell'anagrafica non alterano lo storico (`A02`).
    - `siSovrappone(data, inizio, fine)`: restituisce `true` se `this.data.equals(data) && this.oraInizio.isBefore(fine) && inizio.isBefore(this.oraFine)` (`A03`: due prenotazioni consecutive sullo stesso orario non vanno in conflitto).
    - `siSovrapponeA(altra)`: delega a `siSovrappone` confrontando data e fascia oraria con un'altra `Prenotazione`.
    - `isAttiva(LocalDate data, LocalTime ora)`: restituisce `true` se la data coincide e `ora` ricade nell'intervallo semi-aperto `[oraInizio, oraFine)` (`!ora.isBefore(oraInizio) && ora.isBefore(oraFine)`).
    - `appartieneASerie(UUID idSerie)`: restituisce `true` se la prenotazione appartiene alla serie identificata da `idSerie`.
    - `compareTo(Prenotazione altra)`: ordina per `data` crescente, poi `oraInizio`, poi `oraFine` e infine `codiceAula` *case-insensitive* (`RF-PRE-07`).
    - `equals` / `hashCode`: confrontano l'identificativo univoco `id`.

- **`Archivio` (`Serializable`)**
  - **Responsabilità:** Contiene le collezioni in memoria di aule (`LinkedHashMap<String, Aula>`), docenti (`LinkedHashMap<String, Docente>`) e prenotazioni (`ArrayList<Prenotazione>`). Espone copie non modificabili delle collezioni (`Collections.unmodifiableList`) e mette a disposizione il metodo `copia()` per creare una copia su cui lavorare prima di confermare una modifica.
  - **Metodi principali:** `trovaAula` (ritorna `Aula` o `null`), `trovaDocente` (ritorna `Docente` o `null`), `trovaPrenotazione` (ritorna `Prenotazione` o `null`), `aggiungi*`, `sostituisci*`, `rimuovi*`, `copia()`. È utilizzato internamente da `GestoreArchivio` e non viene mai passato ai controller dell'interfaccia grafica.

- **`ConflittoPrenotazione`**
  - **Responsabilità:** Contiene i dettagli di un conflitto rilevato in `UC-16`: `dataOccorrenza`, `prenotazioneEsistente`, `conflittoAula` (`boolean`) e `conflittoDocente` (`boolean`). Il costruttore verifica che `dataOccorrenza` e `prenotazioneEsistente` non siano nulli e che almeno uno tra `conflittoAula` e `conflittoDocente` sia `true` (altrimenti solleva `DiemSlotException`). Ridefinisce `toString()` per la formattazione sintetica del conflitto.

#### 2.2.2 Package `it.unisa.diemslot.exception`

L'applicazione utilizza **tre sole eccezioni non controllate** (`RuntimeException`), scelte in base alla diversa gestione richiesta nell'interfaccia grafica o all'avvio:
- **`DiemSlotException`:** eccezione generale usata per dati non validi (`RD-01`…`RD-15`), codici o e-mail duplicati, cancellazione bloccata da prenotazioni attive (`A02`) e Undo non disponibile (`RF-ARC-02`). Nei controller UI fa aprire un avviso con il messaggio di errore (`IU-03`).
- **`ConflittoPrenotazioneException extends DiemSlotException`:** trasporta la lista `List<ConflittoPrenotazione>` rilevata in `UC-16`, permettendo a `PrenotazioniController` di mostrare la tabella dei conflitti (`IU-04`).
- **`PersistenzaException extends DiemSlotException`:** segnala problemi nella lettura o scrittura del file (`RNF-01`, `RNF-02`). Il flag `archivioCorrotto` distingue un file danneggiato che è stato rinominato (`true`, avvio con archivio vuoto e avviso all'utente `A10`) da un errore grave su disco (`false`, blocco dell'operazione senza sovrascrivere il file `RNF-02`).

#### 2.2.3 Package `it.unisa.diemslot.persistence`

- **`ArchivioRepository` (Interfaccia)**
  - **Responsabilità:** Definisce le due operazioni di salvataggio e caricamento (`carica(): Archivio` e `salva(Archivio): void`).

- **`FileArchivioRepository`**
  - **Responsabilità:** Legge e scrive l'archivio su file locale in `UTF-8` usando `BufferedReader` e `BufferedWriter` (`VIN-05`, `RNF-01`, `RNF-02`, `A10`).
  - **Contratti:**
    - `carica()`: se il file non esiste, restituisce un `Archivio` vuoto (`RNF-01`). Se il file esiste, controlla intestazione, numero di campi, validità dei valori e assenza di identificativi duplicati (codici aula, e-mail docente e ID prenotazione). Se trova errori di formato, rinomina il file in `nome_corrotto_timestamp` e solleva `PersistenzaException(..., true)` (`A10`). Se non riesce a leggere o rinominare il file per errori di sistema, solleva `PersistenzaException(..., false)` lasciando intatto il file originale (`RNF-02`). In lettura non vengono ricontrollate le date passate né le sovrapposizioni tra prenotazioni già salvate, così da caricare regolarmente lo storico (`A07`).
    - `salva(archivio)`: crea la cartella se mancante, scrive l'archivio in un file temporaneo nella stessa directory e poi sostituisce il file definitivo (`ATOMIC_MOVE` se supportato dal sistema operativo, altrimenti `REPLACE_EXISTING`). In caso di errore solleva `PersistenzaException(..., false)`.

#### 2.2.4 Package `it.unisa.diemslot.service`

- **`GestoreArchivio`**
  - **Responsabilità:** Punto di accesso unico della logica applicativa. Mantiene lo stato `corrente`, conserva lo stato `precedente` per l'Undo e coordina controlli, conflitti e salvataggio su file.
  - **Funzionamento generale:** Ogni operazione di modifica lavora su una copia (`bozza`) dell'archivio. Lo stato in memoria (`corrente` e `precedente`) viene aggiornato solo dopo che `repository.salva(bozza)` è andato a buon fine.
  - **Riepilogo dei metodi e contratti principali:**

| Caso d'uso | Metodo | Precondizioni e regole applicate | Postcondizioni |
| :--- | :--- | :--- | :--- |
| Avvio (`BF-01`) | `inizializza(): boolean` | Invocato all'avvio. Carica i dati tramite `repository.carica()`. | Se valido, popola `corrente` e ritorna `false`. Se il file era danneggiato (`isArchivioCorrotto() == true`), avvia con archivio vuoto e ritorna `true` (`A10`). Se è un errore grave di I/O, propaga l'eccezione (`RNF-02`). |
| `UC-01` | `inserisciAula(codice, nome, edificio, piano, capienza)` | Dati validi (`Aula`) e nessuna aula già presente con lo stesso codice (`RD-02`). | Aula aggiunta, salvata su file, `precedente` aggiornato. |
| `UC-02` | `modificaAula(codice, nome, edificio, piano, capienza)` | Aula esistente in `corrente` e nuovi dati validi. | Aula aggiornata (`A01`); le prenotazioni già registrate mantengono i dati dell'aula presenti al momento della creazione (`A02`); salvato su file. |
| `UC-03` | `rimuoviAula(codice)` | Aula esistente e `!haPrenotazioniAttiveAula(codice)` (`A02`). | Aula rimossa dall'anagrafica (storico prenotazioni intatto), salvato su file. |
| `UC-04` | `cercaAule(codice, nome, capienzaMinima)` | Se `capienzaMinima != null`, `capienzaMinima >= 0` (`RD-06`). | Ritorna le aule filtrate in `AND` (sottostringa *case insensitive*, `RF-AUL-04`…`07`), ordinate per `codice`. |
| `UC-05`…`08` | `inserisciDocente`, `modificaDocente`, `rimuoviDocente`, `cercaDocenti` | Analoghi alle aule (`RD-07`…`RD-09`, `A01`, `A02`, `RF-DOC-01`…`05`). | In `modificaDocente`, le prenotazioni già registrate mantengono i dati del docente presenti al momento della creazione (`A02`). `cercaDocenti` ordina per `cognome`, `nome`. |
| `UC-09` | `cercaAuleDisponibili(data, inizio, fine, capienzaMinima)` | `data != null`, `inizio < fine` in `[08:00, 20:00]` (`RD-12`, `RD-15`), `capienzaMinima == null || capienzaMinima >= 0` (`RD-06`). | Ritorna le aule con `capienza >= capienzaMinima` prive di prenotazioni sovrapposte nella fascia richiesta, ordinate per `codice`. |
| `UC-10`, `UC-16` | `inserisciPrenotazione(...)` | Aula e docente esistenti; data/ora non nel passato rispetto a `clock` (`RD-13`); nessun conflitto (`UC-16`). | Prenotazione singola (`idSerie = null`) registrata e salvata; `precedente` aggiornato. |
| `UC-11`, `UC-16` | `inserisciPrenotazioneRicorrente(...)` | Come `UC-10` + `dataFineRicorrenza >= dataInizio` (`RD-14`). Genera occorrenze settimanali (`+7` giorni, `A04`). | Se non ci sono conflitti, tutte le occorrenze vengono inserite insieme con lo stesso `idSerie` e salvate (`A05`). Altrimenti solleva `ConflittoPrenotazioneException`. |
| `UC-12` | `elencaPrenotazioni(codiceAula, emailDocente, data)` | Filtri opzionali (`null` = nessun filtro). | Ritorna le prenotazioni filtrate in `AND` per corrispondenza esatta (`A09`), ordinate cronologicamente (`RF-PRE-07`). |
| `UC-12` (`IU-06`) | `getAuleFiltro()` / `getDocentiFiltro()` | Nessuna precondizione. | Restituisce le mappe `codice -> etichetta` e `email -> etichetta` combinando anagrafica attiva ed eventuali entità cancellate ma presenti nello storico prenotazioni. |
| `UC-13`, `UC-14` | `cancellaPrenotazione(id)` / `cancellaSerieDa(id)` | `id` presente in `corrente`. | Rimuove la singola occorrenza oppure tutte le occorrenze della stessa serie con `data >= dataSelezionata` (`A06`), salva e aggiorna `precedente`. |
| `UC-15` | `annullaUltimaOperazione()` | `isUndoDisponibile() == true` (`precedente != null`). | Ripristina `precedente`, salva su file e azzera `precedente` (`RF-ARC-01`, `RF-ARC-02`). |

- **`VerificatoreConflitti`**
  - **Responsabilità:** Verifica i conflitti in `UC-16`. Il metodo `trovaConflitti(esistenti, candidate)` confronta ogni occorrenza da inserire con le prenotazioni già presenti nella stessa data: se le fasce orarie si sovrappongono (`siSovrapponeA`) e coincidono aula o docente, aggiunge un elemento `ConflittoPrenotazione` alla lista dei conflitti (`RF-PRE-04`, `RF-PRE-06`).

#### 2.2.5 Package `it.unisa.diemslot.ui`

- **`DIEMSlotApp`:** Punto di avvio JavaFX. Crea `FileArchivioRepository` (su `System.getProperty("user.home") + "/.diemslot/archivio.txt"`), crea `GestoreArchivio` con `Clock.systemDefaultZone()`, chiama `inizializza()` e apre `MainView.fxml`.
- **`MainController`:** Gestisce la finestra principale con 4 schede (`IU-01`) e il pulsante **Undo** (`IU-07`). Fornisce `aggiornaTutteLeViste()` ai controller delle schede per aggiornare tabelle, filtri e stato del pulsante Undo dopo ogni modifica.
- **`AuleController`, `DocentiController`, `PrenotazioniController`, `DisponibilitaController`:** Controller JavaFX delle rispettive schede; raccolgono i dati inseriti dall'utente, chiamano `GestoreArchivio`, gestiscono `DiemSlotException` e mostrano gli avvisi tramite `DialogHelper`.
- **`DialogHelper` e `SceltaCancellazioneSerie`:** Gestisce le finestre modali di errore (`IU-03`), l'elenco dei conflitti (`IU-04`), la conferma cancellazione (`IU-05`) e la scelta di eliminazione su serie (`ANNULLA`, `SOLO_OCCORRENZA`, `OCCORRENZA_E_SUCCESSIVE`).

---

### 2.3 Formato di persistenza su file locale (`java.io`)

Per soddisfare `VIN-05`, `RNF-01` e `RNF-02` senza librerie esterne, `FileArchivioRepository` salva i dati in un file di testo **UTF-8**, letto e scritto riga per riga con `BufferedReader` e `BufferedWriter`:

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

- **Gestione caratteri speciali:** Nei campi testuali eventuali caratteri riservati vengono codificati (`\` → `\\`, `|` → `\p`, ritorno a capo → `\n` / `\r`) in scrittura e decodificati in lettura. Per le prenotazioni singole (`idSerie == null`), il secondo campo viene scritto vuoto (`||`), evitando ambiguità con stringhe testuali; in lettura la riga viene suddivisa preservando i campi vuoti (`split("\\|", -1)`).
- **Gestione file danneggiati (`A10`, `RNF-02`):** Se il file presenta intestazione errata, campi mancanti, dati non validi o codici duplicati, viene rinominato in `nome_corrotto_timestamp` e viene sollevata `PersistenzaException` con `archivioCorrotto = true`. Se invece il file non è accessibile per errori di sistema, viene sollevata `PersistenzaException` con `archivioCorrotto = false` senza modificarlo.

---

### 2.4 Scelte progettuali: coesione, accoppiamento e principi di buona progettazione

#### Coesione
- **Regole vicine ai dati:** `Aula`, `Docente` e `Prenotazione` validano i propri campi alla creazione e calcolano direttamente sovrapposizioni (`siSovrappone`) e stato attivo (`isAttiva`).
- **Controllo conflitti separato:** Il confronto tra prenotazioni è isolato in `VerificatoreConflitti`, mantenendo `GestoreArchivio` ordinato e facile da testare.
- **Un controller per scheda:** Ogni scheda dell'interfaccia grafica ha il proprio controller, evitando classi troppo grandi e difficili da mantenere.

#### Accoppiamento
- **Dipendenza dall'interfaccia di salvataggio:** `GestoreArchivio` usa solo `ArchivioRepository` (`carica` e `salva`), senza conoscere il formato del file o il percorso su disco.
- **Protezione dello stato interno:** `Archivio` restituisce liste non modificabili di oggetti immutabili e non viene mai passato ai controller UI: qualsiasi modifica passa obbligatoriamente dai metodi di `GestoreArchivio`.
- **Nessuna dipendenza circolare:** I controller delle schede non si richiamano tra loro, ma notificano `MainController` tramite callback `Runnable`.

#### Buone pratiche adottate nel progetto

| Buona pratica | Applicazione concreta in DIEMSlot |
| :--- | :--- |
| **Compiti chiari e separati** | Ogni classe ha un compito preciso: formato file (`FileArchivioRepository`), conflitti (`VerificatoreConflitti`), dati e regole base (`Aula`, `Docente`, `Prenotazione`), coordinamento (`GestoreArchivio`), interfaccia (`*Controller`). |
| **Facilità di sostituzione del salvataggio** | Cambiare il modo in cui i dati vengono salvati richiede solo una nuova classe che implementi `ArchivioRepository`, senza toccare `GestoreArchivio`. |
| **Interfaccia essenziale** | `ArchivioRepository` contiene solo i due metodi effettivamente usati dalla logica applicativa (`carica` e `salva`). |
| **Oggetti immutabili e incapsulamento** | Le entità di dominio hanno campi `private final` e `Archivio` espone solo copie non modificabili. |
| **Nessuna duplicazione dei controlli** | Le regole di validazione nei costruttori delle entità sono riutilizzate sia all'inserimento da UI sia al caricamento da file. |
| **Semplicità progettuale** | Nessuna classe `Serie` separata (basta `idSerie`), un solo livello di Undo (`RF-ARC-02`), 3 eccezioni essenziali e ricerche dirette in memoria (`RNF-05`). |

---

## 3. Modello dinamico

### 3.1 Schema delle operazioni di modifica (Diagramma di Attività)

Riferimenti: `UC-01`…`UC-03`, `UC-05`…`UC-07`, `UC-10`, `UC-11`, `UC-13`, `UC-14`, `RF-PER-02`, `A05`.

```mermaid
flowchart TD
    Start(["Invocazione metodo di modifica su GestoreArchivio"]) --> Valida["Validazione dati e verifica regole di integrità"]
    Valida --> Check{"Regole rispettate?"}
    Check -- No --> ErrDom(["Solleva DiemSlotException o ConflittoPrenotazioneException"])
    Check -- Sì --> Bozza["Crea bozza = corrente.copia()"]
    Bozza --> Applica["Applica modifica sulla bozza"]
    Applica --> Salva["repository.salva(bozza)"]
    Salva --> CheckIO{"Salvataggio su file riuscito?"}
    CheckIO -- No --> ErrIO(["Solleva PersistenzaException"])
    CheckIO -- Sì --> Commit["precedente = corrente e corrente = bozza"]
    Commit --> Fine(["Ritorno al controller: aggiornamento viste e abilitazione Undo"])
```

**Commento.** Tutte le operazioni che modificano l'archivio lavorano prima su una copia (`bozza`) e aggiornano lo stato in memoria solo dopo che il salvataggio su file è riuscito. In questo modo, se si verifica un errore di validazione, un conflitto o un problema su disco, l'archivio resta intatto e lo stato precedente rimane disponibile per l'Undo (`RF-ARC-01`, `A05`).

---

### 3.2 Avvio dell'applicazione e caricamento dell'archivio (Diagramma di Sequenza)

Riferimenti: `BF-01`, `RF-PER-01`, `RNF-01`, `RNF-02`, `A10`, `IU-01`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant App as DIEMSlotApp
    participant Repo as FileArchivioRepository
    participant Gest as GestoreArchivio
    participant Main as MainController
    participant Dlg as DialogHelper

    Op->>App: avvia applicazione
    App->>Repo: new FileArchivioRepository(percorsoFile)
    App->>Gest: new GestoreArchivio(repository, clock)
    App->>Gest: inizializza()
    Gest->>Repo: carica()
    alt File non esistente (primo avvio)
        Repo-->>Gest: new Archivio() vuoto
        Gest-->>App: false
    else File esistente e valido
        Repo-->>Gest: Archivio caricato (UTF-8)
        Gest-->>App: false
    else File corrotto (A10)
        Repo->>Repo: rinomina file in nome_corrotto_timestamp
        Repo-->>Gest: throw PersistenzaException(archivioCorrotto=true)
        Gest->>Gest: corrente = new Archivio()
        Gest-->>App: true
    else Errore grave di I/O (RNF-02)
        Repo-->>Gest: throw PersistenzaException(archivioCorrotto=false)
        Gest-->>App: propaga PersistenzaException
        App->>Dlg: mostraErrore("Impossibile accedere all'archivio", msg)
        App-->>Op: termina senza sovrascrivere il file
    end
    App->>Main: setGestore(gestore, archivioCorrotto)
    App-->>Op: mostra finestra principale (IU-01)
    opt archivioCorrotto == true
        Main->>Dlg: mostraAvviso("Archivio corrotto", "File preservato con suffisso _corrotto")
    end
```

**Commento.** All'avvio `DIEMSlotApp` carica l'archivio tramite `GestoreArchivio.inizializza()`. Se il file manca, parte con un archivio vuoto (`RNF-01`). Se il file è danneggiato, viene rinominato per non perdere i dati e l'utente viene avvisato (`A10`). Se invece si verifica un errore grave di accesso al disco, l'applicazione mostra un messaggio di errore e si chiude senza sovrascrivere il file (`RNF-02`).

---

### 3.3 Inserimento di una prenotazione ricorrente e verifica sovrapposizioni (Diagramma di Sequenza)

Riferimenti: `UC-11`, `UC-16` (incluso), `RF-PRE-03`…`RF-PRE-06`, `RD-10`…`RD-15`, `IU-03`, `IU-04`, `A03`, `A04`, `A05`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant Ctrl as PrenotazioniController
    participant Gest as GestoreArchivio
    participant Ver as VerificatoreConflitti
    participant Repo as ArchivioRepository
    participant Dlg as DialogHelper

    Op->>Ctrl: compila modulo ricorrente e preme Conferma
    Ctrl->>Gest: inserisciPrenotazioneRicorrente(...)
    Gest->>Gest: valida dati e vincoli temporali (RD-10..RD-15)
    alt Dati non validi
        Gest-->>Ctrl: throw DiemSlotException
        Ctrl->>Dlg: mostraErrore("Dati non validi", msg)
    else Dati validi
        Gest->>Gest: genera occorrenze settimanali (+7 gg) con unico idSerie (A04)
        Gest->>Ver: trovaConflitti(corrente.getPrenotazioni(), occorrenze)
        Ver-->>Gest: conflitti
        alt conflitti non vuoto (UC-16)
            Gest-->>Ctrl: throw ConflittoPrenotazioneException(conflitti)
            Ctrl->>Dlg: mostraConflitti(conflitti)
            Dlg-->>Op: mostra tabella conflitti (IU-04)
        else nessun conflitto
            Gest->>Gest: bozza = corrente.copia() e aggiunge occorrenze
            Gest->>Repo: salva(bozza)
            alt Salvataggio riuscito
                Repo-->>Gest: ok
                Gest->>Gest: precedente = corrente e corrente = bozza
                Gest-->>Ctrl: ok
                Ctrl->>Ctrl: aggiorna() e notifica MainController (abilita Undo)
                Ctrl-->>Op: chiude dialog e aggiorna tabella
            else Errore I/O
                Repo-->>Gest: throw PersistenzaException
                Gest-->>Ctrl: propaga PersistenzaException
                Ctrl->>Dlg: mostraErrore("Errore salvataggio", msg)
            end
        end
    end
```

**Commento.** `GestoreArchivio` controlla i dati e i vincoli orari (incluso che la prima data non sia nel passato `RD-13` e che la data finale non preceda quella iniziale `RD-14`), genera tutte le occorrenze settimanali con lo stesso `idSerie` e le passa a `VerificatoreConflitti`. Se emerge anche un solo conflitto, l'intera serie viene rifiutata senza modificare l'archivio (`A05`, `RF-PRE-05`) e l'utente visualizza l'elenco completo delle sovrapposizioni (`IU-04`). L'inserimento singolo (`UC-10`) segue gli stessi passaggi con una sola occorrenza e `idSerie == null`.

---

### 3.4 Ricerca delle aule disponibili (Diagramma di Sequenza)

Riferimenti: `UC-09`, `BF-02`, `RF-PRE-01`, `RD-06`, `RD-12`, `RD-15`, `IU-02`, `IU-03`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant Ctrl as DisponibilitaController
    participant Gest as GestoreArchivio
    participant Arch as Archivio
    participant Dlg as DialogHelper

    Op->>Ctrl: imposta data, oraInizio, oraFine, capienzaMinima e preme Cerca
    Ctrl->>Gest: cercaAuleDisponibili(data, oraInizio, oraFine, capienzaMinima)
    Gest->>Gest: valida fascia 08:00-20:00, inizio < fine, capienza >= 0
    alt Parametri non validi
        Gest-->>Ctrl: throw DiemSlotException
        Ctrl->>Dlg: mostraErrore("Parametri ricerca non validi", msg)
    else Parametri validi
        Gest->>Arch: getPrenotazioni()
        Arch-->>Gest: listaPrenotazioni
        Gest->>Gest: individua aule occupate tramite siSovrappone
        Gest->>Arch: getAule()
        Arch-->>Gest: listaAule
        Gest->>Gest: filtra aule libere con capienza >= capienzaMinima, ordinate per codice
        Gest-->>Ctrl: lista aule disponibili
        Ctrl-->>Op: aggiorna tabella risultati (IU-02)
    end
```

**Commento.** Operazione di sola lettura che non modifica l'archivio né influisce sull'Undo. Usa lo stesso metodo `siSovrappone(...)` impiegato nel controllo conflitti, garantendo risultati sempre coerenti (`A03`).

---

### 3.5 Cancellazione di un'aula con verifica prenotazioni attive (Diagramma di Sequenza)

Riferimenti: `UC-03` (analogo per `UC-07` sui docenti), `RF-AUL-03`, `A02`, `IU-03`, `IU-05`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant Ctrl as AuleController
    participant Gest as GestoreArchivio
    participant Dlg as DialogHelper
    participant Repo as ArchivioRepository

    Op->>Ctrl: seleziona aula e preme Cancella
    Ctrl->>Gest: haPrenotazioniAttiveAula(codice)
    Gest-->>Ctrl: attivo
    alt attivo == true (A02)
        Ctrl->>Dlg: mostraErrore("Cancellazione non consentita", "L'aula ha prenotazioni attive in archivio.")
    else attivo == false
        Ctrl->>Dlg: chiediConferma("Conferma cancellazione", "Eliminare l'aula selezionata?")
        Dlg-->>Ctrl: confermato
        alt confermato == false
            Ctrl-->>Op: operazione annullata (archivio invariato)
        else confermato == true
            Ctrl->>Gest: rimuoviAula(codice)
            Gest->>Gest: riverifica haPrenotazioniAttiveAula(codice)
            Gest->>Gest: bozza = corrente.copia() e rimuove aula
            Gest->>Repo: salva(bozza)
            Repo-->>Gest: ok
            Gest->>Gest: precedente = corrente e corrente = bozza
            Gest-->>Ctrl: ok
            Ctrl->>Ctrl: aggiorna() e notifica MainController
            Ctrl-->>Op: tabella aule aggiornata e Undo abilitato
        end
    end
```

**Commento.** Prima di chiedere conferma, il controller verifica tramite `haPrenotazioniAttiveAula(codice)` che l'aula non abbia prenotazioni in corso o future (`A02`). In caso contrario l'operazione viene bloccata con un avviso (`IU-03`). La cancellazione di un docente (`UC-07`) segue esattamente lo stesso flusso.

---

### 3.6 Cancellazione di occorrenze di una serie ricorrente (Diagramma di Sequenza)

Riferimenti: `UC-13`, `UC-14`, `RF-PRE-09`…`RF-PRE-11`, `A05`, `A06`, `IU-05`.

```mermaid
sequenceDiagram
    actor Op as Addetto di segreteria
    participant Ctrl as PrenotazioniController
    participant Dlg as DialogHelper
    participant Gest as GestoreArchivio
    participant Repo as ArchivioRepository

    Op->>Ctrl: seleziona prenotazione e preme Cancella
    alt Prenotazione singola (UC-13)
        Ctrl->>Dlg: chiediConferma("Conferma", "Eliminare la prenotazione selezionata?")
        Dlg-->>Ctrl: confermato
        opt confermato == true
            Ctrl->>Gest: cancellaPrenotazione(id)
            Gest->>Gest: bozza = corrente.copia() e rimuove id
            Gest->>Repo: salva(bozza)
            Repo-->>Gest: ok
            Gest->>Gest: precedente = corrente e corrente = bozza
            Gest-->>Ctrl: ok
        end
    else Prenotazione in serie ricorrente (UC-14)
        Ctrl->>Dlg: chiediModalitaCancellazioneSerie()
        Dlg-->>Ctrl: scelta
        alt scelta == ANNULLA
            Ctrl-->>Op: nessuna modifica eseguita
        else scelta == SOLO_OCCORRENZA
            Ctrl->>Gest: cancellaPrenotazione(id)
            Gest->>Gest: bozza = corrente.copia() e rimuove id
            Gest->>Repo: salva(bozza)
            Repo-->>Gest: ok
            Gest->>Gest: precedente = corrente e corrente = bozza
            Gest-->>Ctrl: ok
        else scelta == OCCORRENZA_E_SUCCESSIVE (A06)
            Ctrl->>Gest: cancellaSerieDa(id)
            Gest->>Gest: raccoglie ID della serie con data >= dataSelezionata
            Gest->>Gest: bozza = corrente.copia() e rimuove idsSerie
            Gest->>Repo: salva(bozza)
            Repo-->>Gest: ok
            Gest->>Gest: precedente = corrente e corrente = bozza
            Gest-->>Ctrl: ok
        end
    end
    opt Modifica eseguita
        Ctrl->>Ctrl: aggiorna() e notifica MainController
        Ctrl-->>Op: tabella aggiornata e Undo abilitato
    end
```

**Commento.** Se la prenotazione fa parte di una serie (`appartieneASerie()`), l'utente può scegliere se eliminare solo l'occorrenza selezionata o anche tutte le successive (`A06`). In entrambi i casi l'eliminazione avviene in un solo passaggio, così da poter essere annullata interamente con **Undo** (`A05`).

---

### 3.7 Annullamento dell'ultima operazione — Undo (Diagramma a Stati)

Riferimenti: `UC-15`, `RF-ARC-01`, `RF-ARC-02`, `IU-07`, `A05`.

```mermaid
stateDiagram-v2
    [*] --> UndoDisabilitato : Avvio applicazione (precedente == null)

    UndoDisabilitato --> UndoAbilitato : Modifica riuscita (precedente = vecchio corrente)
    UndoDisabilitato --> UndoDisabilitato : Modifica rifiutata o errore I/O (precedente resta null)

    UndoAbilitato --> UndoAbilitato : Nuova modifica riuscita (precedente = nuovo vecchio corrente)
    UndoAbilitato --> UndoAbilitato : Nuova modifica rifiutata o errore I/O (precedente invariato)
    UndoAbilitato --> UndoDisabilitato : annullaUltimaOperazione() riuscita (precedente = null)
    UndoAbilitato --> UndoAbilitato : annullaUltimaOperazione() fallita (errore I/O)
```

**Commento.** All'avvio il pulsante **Undo** è disabilitato (`precedente == null`). Ogni modifica salvata con successo abilita l'Undo memorizzando lo stato precedente. Premendo **Undo**, viene ripristinato lo stato salvato, aggiornato il file su disco e disabilitato nuovamente il pulsante, impedendo due annullamenti consecutivi (`RF-ARC-02`).

---

## 4. Design dell'interfaccia utente

L'interfaccia utente è progettata per un unico profilo operativo (**Addetto di segreteria**) privilegiando rapidità di consultazione, prevenzione degli errori e messaggi chiari (`IU-01`…`IU-07`).

### 4.1 Mappa di navigazione

```mermaid
flowchart LR
    Main["Finestra Principale<br/>Barra Schede + Pulsante Undo"]
    TabPre["Scheda Prenotazioni<br/>Vista predefinita"]
    TabAul["Scheda Aule"]
    TabDoc["Scheda Docenti"]
    TabDis["Scheda Disponibilità"]

    DlgNewPre["Dialog Nuova Prenotazione<br/>Singola o Ricorrente"]
    DlgConf["Dialog Conflitti<br/>Tabella sovrapposizioni"]
    DlgForm["Dialog Modulo<br/>Nuova o Modifica Aula o Docente"]
    DlgDel["Dialog Conferma Cancellazione<br/>Opzioni Serie se applicabile"]

    Main --> TabPre
    Main --> TabAul
    Main --> TabDoc
    Main --> TabDis

    TabPre -->|Nuova prenotazione| DlgNewPre
    DlgNewPre -->|Conflitto rilevato| DlgConf
    TabPre -->|Cancella| DlgDel

    TabAul -->|Nuova / Modifica| DlgForm
    TabAul -->|Cancella| DlgDel

    TabDoc -->|Nuovo / Modifica| DlgForm
    TabDoc -->|Cancella| DlgDel
```

**Commento.** La finestra principale usa un pannello a schede (`TabPane`) che permette di passare con un clic tra le quattro sezioni (`IU-01`). Tutte le operazioni di inserimento, modifica, conferma ed errore avvengono tramite finestre modali.

---

### 4.2 Finestra principale e Scheda Prenotazioni

#### Wireframe

```text
+---------------------------------------------------------------------------------------------------+
| DIEMSlot — Gestione Aule e Prenotazioni                                            [ ↶ Undo ]   |
+---------------------------------------------------------------------------------------------------+
| [ Prenotazioni ] |   Aule   |   Docenti   |   Disponibilità                                       |
+---------------------------------------------------------------------------------------------------+
| Filtri:  Aula: [ Tutte              v ]   Docente: [ Tutti              v ]   Data: [ gg/mm/aaaa ]|
|          [ Azzera filtri ]                                 [ + Nuova prenotazione ]  [ Cancella ] |
+---------------------------------------------------------------------------------------------------+
| Data       | Inizio | Fine  | Aula            | Docente              | Tipo      | Denominazione | Tipologia  |
|------------+--------+-------+-----------------+----------------------+-----------+---------------+------------|
| 10/12/2026 | 09:00  | 11:00 | F2 - Aula Magna | Rossi Mario          | Lezione   | Ing. Software | Ricorrente |
| 10/12/2026 | 11:00  | 13:00 | P3 - Lab. Inf.  | Bianchi Laura        | Esame     | Algoritmi     | Singola    |
| ...        | ...    | ...   | ...             | ...                  | ...       | ...           | ...        |
+---------------------------------------------------------------------------------------------------+
```

#### Componenti e interazioni principali
- **Barra superiore e navigazione (`IU-01`, `IU-07`):** Le quattro schede sono sempre visibili in alto. Il pulsante **Undo** in alto a destra è disabilitato all'avvio e dopo un annullamento, mentre si attiva automaticamente dopo ogni modifica salvata.
- **Filtri di ricerca (`RF-PRE-08`, `IU-06`, `A09`):** I menu a discesa *Aula* e *Docente* includono sia le anagrafiche attive sia eventuali aule o docenti cancellati ma ancora presenti nello storico prenotazioni. Il selettore *Data* filtra per data esatta. Tutti i filtri attivi lavorano in `AND`; *Azzera filtri* mostra di nuovo l'elenco completo.
- **Tabella cronologica (`RF-PRE-07`, `IU-02`):** Elenca le prenotazioni in ordine cronologico. La colonna *Tipologia* distingue *Singola* e *Ricorrente*.
- **Azioni:** *Nuova prenotazione* apre il modulo di inserimento (è disabilitato se manca almeno un'aula o un docente in archivio, `IU-06`). *Cancella* si attiva quando viene selezionata una riga della tabella (`UC-13`, `UC-14`).

---

### 4.3 Dialog Nuova Prenotazione

#### Wireframe

```text
+---------------------------------------------------------------------+
| Nuova Prenotazione                                                  |
+---------------------------------------------------------------------+
| Modalità:       (•) Singola    ( ) Ricorrente settimanale           |
|                                                                     |
| Aula *:         [ F2 - Aula Magna (Cap. 250)                    v ] |
| Docente *:      [ Rossi Mario (m.rossi@unisa.it)                v ] |
| Tipo attività *:[ Lezione                                       v ] |
| Denominazione *:[ Ingegneria del Software                         ] |
|                                                                     |
| Data *:         [ 10/12/2026   ]   Fine ricorrenza: [ disabilitato ]|
| Ora inizio *:   [ 09:00      v ]   Ora fine *:      [ 11:00      v ]|
|                                                                     |
|                                       [ Annulla ]    [ Conferma ]   |
+---------------------------------------------------------------------+
```

#### Componenti e interazioni principali
- **Controllo dell'input (`IU-06`, `RD-10`, `RD-15`):** Aula, docente e tipo attività (`A08`) si scelgono tramite menu a discesa non editabili; la data tramite calendario; gli orari tramite menu a discesa limitati alla fascia `08:00–20:00`.
- **Modalità Singola vs Ricorrente (`RF-PRE-02`, `RF-PRE-03`):** Selezionando *Ricorrente settimanale*, si attiva il campo *Fine ricorrenza* (`A04`).
- **Conferma e gestione errori (`IU-03`, `IU-04`):** Premendo **Conferma**, se ci sono dati errati compare un avviso senza chiudere la finestra; se vengono rilevate sovrapposizioni (`UC-16`) si apre il *Dialog Conflitti*.

---

### 4.4 Dialog Conflitti

#### Wireframe

```text
+---------------------------------------------------------------------------------------------------+
| Inserimento Rifiutato — Conflitti Rilevati                                                        |
+---------------------------------------------------------------------------------------------------+
| [!] Impossibile registrare la prenotazione: rilevate sovrapposizioni su aula o docente.           |
|     Nessuna modifica è stata apportata all'archivio.                                              |
|                                                                                                   |
| Data       | Fascia Oraria | Aula            | Docente              | Denominazione               |
|------------+---------------+-----------------+----------------------+-----------------------------|
| 10/12/2026 | 09:00 - 11:00 | F2 - Aula Magna | Verdi Giuseppe       | Analisi Matematica I        |
| 17/12/2026 | 09:00 - 11:00 | F2 - Aula Magna | Rossi Mario          | Ricevimento Studenti        |
+---------------------------------------------------------------------------------------------------+
|                                                                                          [  OK  ] |
+---------------------------------------------------------------------------------------------------+
```

#### Componenti e interazioni principali
- **Dettaglio conflitti (`RF-PRE-06`, `IU-04`):** Mostra per ogni sovrapposizione *Data*, *Fascia Oraria*, *Aula*, *Docente* e *Denominazione* della prenotazione già presente.
- **Ripristino flusso:** Premendo **OK** si torna al *Dialog Nuova Prenotazione* mantenendo i campi già compilati per poter modificare aula, data o orario.

---

### 4.5 Schede Aule e Docenti e Dialog Modulo

#### Wireframe (Scheda Aule e Dialog Modulo Aula)

```text
+---------------------------------------------------------------------------------------------------+
| Filtri:  Codice: [        ]   Nome: [            ]   Capienza min.: [      ]   [ Cerca ]         |
|                                                       [ + Nuova ]   [ Modifica ]   [ Cancella ]   |
+---------------------------------------------------------------------------------------------------+
| Codice | Nome                    | Edificio   | Piano | Capienza                                  |
|--------+-------------------------+------------+-------+-------------------------------------------|
| F2     | Aula Magna              | Edificio F | 0     | 250                                       |
| P3     | Laboratorio Informatica | Edificio F2| -1    | 60                                        |
+---------------------------------------------------------------------------------------------------+

       Dialog Modulo Aula (Nuova / Modifica):
       +--------------------------------------------------+
       | Dati Aula                                        |
       |--------------------------------------------------|
       | Codice *:   [ F2            ] (sola lettura se mod)|
       | Nome *:     [ Aula Magna                       ] |
       | Edificio *: [ Edificio F                       ] |
       | Piano *:    [ 0                                ] |
       | Capienza *: [ 250                              ] |
       |                        [ Annulla ]   [  Salva  ] |
       +--------------------------------------------------+
```

#### Componenti e interazioni principali
- **Scheda Aule (`UC-01`…`UC-04`):** Elenca le aule ordinate per codice (`IU-02`). I filtri si combinano in `AND` (`RF-AUL-05`…`07`). In modifica il campo *Codice* non è modificabile (`A01`).
- **Scheda Docenti (`UC-05`…`UC-08`):** Ha la stessa impostazione con barra di ricerca su cognome o e-mail (`RF-DOC-05`), tabella ordinata per cognome e nome (`RF-DOC-04`) e campo *E-mail* non modificabile in aggiornamento (`A01`).
- **Cancellazione sicura (`UC-03`, `UC-07`, `A02`):** Se l'aula o il docente hanno prenotazioni attive, **Cancella** mostra un messaggio di divieto (`IU-03`); altrimenti chiede conferma (`IU-05`).

---

### 4.6 Scheda Disponibilità

#### Wireframe

```text
+---------------------------------------------------------------------------------------------------+
| Data *: [ 10/12/2026 ]   Ora inizio *: [ 09:00 v ]   Ora fine *: [ 11:00 v ]                      |
| Capienza minima (opzionale): [ 50    ]                                   [ Cerca disponibilità ]  |
+---------------------------------------------------------------------------------------------------+
| Aule libere nella fascia selezionata:                                                             |
| Codice | Nome                    | Edificio   | Piano | Capienza                                  |
|--------+-------------------------+------------+-------+-------------------------------------------|
| P3     | Laboratorio Informatica | Edificio F2| -1    | 60                                        |
+---------------------------------------------------------------------------------------------------+
```

#### Componenti e interazioni principali
- **Ricerca (`UC-09`, `RF-PRE-01`, `BF-02`):** L'utente imposta data, fascia oraria (`08:00–20:00`) ed eventuale capienza minima. Premendo **Cerca disponibilità**, la tabella mostra le aule libere e capienti (`IU-02`). Parametri errati attivano un avviso (`IU-03`).

---

### 4.7 Dialog Conferma Cancellazione

#### Wireframe (Variante per prenotazione appartenente a una serie ricorrente)

```text
+------------------------------------------------------------------------+
| Conferma Cancellazione                                                 |
+------------------------------------------------------------------------+
| [?] La prenotazione selezionata appartiene a una serie ricorrente.     |
|     Scegliere la modalità di eliminazione:                             |
|                                                                        |
|     (•) Elimina solo questa occorrenza (10/12/2026)                    |
|     ( ) Elimina questa occorrenza e tutte le successive della serie    |
|                                                                        |
|                                           [ Annulla ]    [ Conferma ]  |
+------------------------------------------------------------------------+
```

#### Componenti e interazioni principali
- **Conferma esplicita (`IU-05`):** Ogni cancellazione richiede conferma. **Annulla** chiude la finestra senza modificare l'archivio.
- **Gestione serie (`UC-14`, `RF-PRE-10`, `RF-PRE-11`, `A06`):** Per le prenotazioni ricorrenti (`idSerie != null`), l'utente sceglie tramite pulsanti di opzione se eliminare la singola occorrenza oppure anche tutte quelle successive.

---

## Appendice A — Matrice di tracciabilità

La tabella seguente collega le assunzioni, i requisiti funzionali, i requisiti sui dati, i requisiti di interfaccia, i requisiti non funzionali e i vincoli dell'SRS v1.4 ai componenti progettati e alle verifiche previste.

| Codice | Categoria | Casi d'Uso | Componenti Progettati (`it.unisa.diemslot.*`) | Casi di Test / Verifica |
| :--- | :--- | :--- | :--- | :--- |
| **A01** | Assunzione (Anagrafiche) | `UC-02`, `UC-06` | `model.Aula#conDati`, `model.Docente#conNome`, `ui.AuleController`, `ui.DocentiController` | `TestGestoreArchivio#modificaAula_codiceInvariato`, `TestGestoreArchivio#modificaDocente_emailInvariata` |
| **A02** | Assunzione (Integrità e Storico) | `UC-02`, `UC-03`, `UC-06`, `UC-07` | `model.Prenotazione#isAttiva`, campi snapshot in `model.Prenotazione`, `service.GestoreArchivio#haPrenotazioniAttiveAula`, `service.GestoreArchivio#haPrenotazioniAttiveDocente`, `service.GestoreArchivio#modificaAula`, `service.GestoreArchivio#modificaDocente` | `TestGestoreArchivio#rimuoviAula_conPrenotazioniAttive_rifiutata`, `TestGestoreArchivio#rimuoviAula_soloPrenotazioniPassate_ok`, `TestGestoreArchivio#rimuoviDocente_conPrenotazioniAttive_rifiutata`, `TestGestoreArchivio#rimuoviDocente_soloPrenotazioniPassate_ok`, `TestGestoreArchivio#modificaAnagrafica_nonAlteraStoricoPrenotazioni` |
| **A03** | Assunzione (Temporale) | `UC-09`, `UC-16` | `model.Prenotazione#siSovrappone`, `model.Prenotazione#siSovrapponeA`, `service.VerificatoreConflitti#trovaConflitti` | `TestPrenotazione#sovrapposizione_casiLimite`, `TestPrenotazione#adiacenti_nonInConflitto` |
| **A04** | Assunzione (Ricorrenza) | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestGestoreArchivio#serieSettimanale_generaOccorrenzeAttese` |
| **A05** | Assunzione (Integrità Serie) | `UC-11`, `UC-15`, `UC-16` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente`, `service.GestoreArchivio#cancellaSerieDa`, `service.GestoreArchivio#annullaUltimaOperazione`, `model.Archivio#copia` | `TestGestoreArchivio#serieConConflitto_rifiutataAtomicamente`, `TestGestoreArchivio#undoSerie_ripristinaTutteLeOccorrenze` |
| **A06** | Assunzione (Cancellazione Serie) | `UC-14` | `service.GestoreArchivio#cancellaSerieDa`, `ui.DialogHelper#chiediModalitaCancellazioneSerie` | `TestGestoreArchivio#cancellaSerie_daOccorrenzaSelezionata` |
| **A07** | Assunzione (Temporale) | `UC-10`, `UC-11` | `service.GestoreArchivio#inserisciPrenotazione`, `model.Prenotazione` (costruttore senza vincolo passato), `persistence.FileArchivioRepository#carica` | `TestGestoreArchivio#inserimentoNelPassato_rifiutato`, `TestPersistenza#caricaPrenotazioniStoriche_ok` |
| **A08** | Assunzione (Dominio) | `UC-10`, `UC-11` | `model.TipoAttivita` | `TestPrenotazione#tipoAttivita_soloValoriAmmessi` |
| **A09** | Assunzione (Ricerca e Filtri) | `UC-12` | `service.GestoreArchivio#elencaPrenotazioni` | `TestGestoreArchivio#filtraPrenotazioni_dataEsatta` |
| **A10** | Assunzione (Persistenza) | Avvio (`BF-01`) | `persistence.FileArchivioRepository#carica`, `exception.PersistenzaException#isArchivioCorrotto`, `service.GestoreArchivio#inizializza`, `ui.MainController` | `TestPersistenza#fileCorrotto_nonSovrascritto`, `TestPersistenza#fileCorrotto_rinominatoConTimestamp` |
| **RF-AUL-01** | Gestione Aule | `UC-01` | `model.Aula`, `service.GestoreArchivio#inserisciAula`, `ui.AuleController` | `TestGestoreArchivio#inserisciAula_ok`, `TestGestoreArchivio#inserisciAula_codiceDuplicato` |
| **RF-AUL-02** | Gestione Aule | `UC-02` | `model.Aula#conDati`, `service.GestoreArchivio#modificaAula`, `ui.AuleController` | `TestGestoreArchivio#modificaAula_ok` |
| **RF-AUL-03** | Gestione Aule | `UC-03` | `service.GestoreArchivio#rimuoviAula`, `ui.AuleController` | `TestGestoreArchivio#rimuoviAula_ok` |
| **RF-AUL-04** | Gestione Aule | `UC-04` | `service.GestoreArchivio#cercaAule`, `ui.AuleController` | `TestGestoreArchivio#elencoAule_completo` |
| **RF-AUL-05** | Gestione Aule | `UC-04` | `service.GestoreArchivio#cercaAule`, `ui.AuleController` | `TestGestoreArchivio#cercaAule_sottostringaCodice`, `TestGestoreArchivio#cercaAule_sottostringaNome_caseInsensitive` |
| **RF-AUL-06** | Gestione Aule | `UC-04` | `service.GestoreArchivio#cercaAule`, `ui.AuleController` | `TestGestoreArchivio#cercaAule_capienzaMinima` |
| **RF-AUL-07** | Gestione Aule | `UC-04` | `service.GestoreArchivio#cercaAule`, `ui.AuleController` | `TestGestoreArchivio#cercaAule_criteriCombinatiAND` |
| **RF-DOC-01** | Gestione Docenti | `UC-05` | `model.Docente`, `service.GestoreArchivio#inserisciDocente`, `ui.DocentiController` | `TestGestoreArchivio#inserisciDocente_ok`, `TestGestoreArchivio#inserisciDocente_emailDuplicata` |
| **RF-DOC-02** | Gestione Docenti | `UC-06` | `model.Docente#conNome`, `service.GestoreArchivio#modificaDocente`, `ui.DocentiController` | `TestGestoreArchivio#modificaDocente_ok` |
| **RF-DOC-03** | Gestione Docenti | `UC-07` | `service.GestoreArchivio#rimuoviDocente`, `ui.DocentiController` | `TestGestoreArchivio#rimuoviDocente_ok` |
| **RF-DOC-04** | Gestione Docenti | `UC-08` | `service.GestoreArchivio#cercaDocenti`, `ui.DocentiController` | `TestGestoreArchivio#elencoDocenti_ordinatoCognomeNome` |
| **RF-DOC-05** | Gestione Docenti | `UC-08` | `service.GestoreArchivio#cercaDocenti`, `ui.DocentiController` | `TestGestoreArchivio#cercaDocenti_perCognome`, `TestGestoreArchivio#cercaDocenti_perEmail` |
| **RF-PRE-01** | Gestione Prenotazioni | `UC-09` | `service.GestoreArchivio#cercaAuleDisponibili`, `model.Prenotazione#siSovrappone`, `ui.DisponibilitaController` | `TestGestoreArchivio#auleLibere_fasciaOraria`, `TestGestoreArchivio#auleLibere_conCapienzaMinima` |
| **RF-PRE-02** | Gestione Prenotazioni | `UC-10` | `model.Prenotazione`, `service.GestoreArchivio#inserisciPrenotazione`, `ui.PrenotazioniController` | `TestGestoreArchivio#inserisciPrenotazioneSingola_ok` |
| **RF-PRE-03** | Gestione Prenotazioni | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente`, `ui.PrenotazioniController` | `TestGestoreArchivio#inserisciPrenotazioneRicorrente_ok` |
| **RF-PRE-04** | Gestione Prenotazioni | `UC-16` | `service.VerificatoreConflitti#trovaConflitti`, `model.Prenotazione#siSovrapponeA` | `TestGestoreArchivio#conflittoAula_rilevato`, `TestGestoreArchivio#conflittoDocente_rilevato` |
| **RF-PRE-05** | Gestione Prenotazioni | `UC-16` | `service.GestoreArchivio#inserisciPrenotazione`, `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestGestoreArchivio#conflitto_archivioInvariato` |
| **RF-PRE-06** | Gestione Prenotazioni | `UC-16` | `model.ConflittoPrenotazione`, `exception.ConflittoPrenotazioneException`, `service.VerificatoreConflitti#trovaConflitti` | `TestGestoreArchivio#conflitto_restituisceTutteLePrenotazioniInConflitto` |
| **RF-PRE-07** | Gestione Prenotazioni | `UC-12` | `model.Prenotazione#compareTo`, `service.GestoreArchivio#elencaPrenotazioni` | `TestGestoreArchivio#elencoPrenotazioni_ordineCronologico` |
| **RF-PRE-08** | Gestione Prenotazioni | `UC-12` | `service.GestoreArchivio#elencaPrenotazioni`, `ui.PrenotazioniController` | `TestGestoreArchivio#filtraPrenotazioni_perAula`, `TestGestoreArchivio#filtraPrenotazioni_perDocente`, `TestGestoreArchivio#filtraPrenotazioni_perData`, `TestGestoreArchivio#filtraPrenotazioni_filtriCombinatiAND` |
| **RF-PRE-09** | Gestione Prenotazioni | `UC-13` | `service.GestoreArchivio#cancellaPrenotazione`, `ui.PrenotazioniController` | `TestGestoreArchivio#cancellaPrenotazioneSingola_ok` |
| **RF-PRE-10** | Gestione Prenotazioni | `UC-14` | `service.GestoreArchivio#cancellaPrenotazione`, `ui.PrenotazioniController` | `TestGestoreArchivio#cancellaSoloOccorrenza_ok` |
| **RF-PRE-11** | Gestione Prenotazioni | `UC-14` | `service.GestoreArchivio#cancellaSerieDa`, `ui.PrenotazioniController` | `TestGestoreArchivio#cancellaOccorrenzaESuccessive_ok` |
| **RF-PER-01** | Persistenza | Avvio (`BF-01`) | `persistence.ArchivioRepository#carica`, `persistence.FileArchivioRepository#carica`, `service.GestoreArchivio#inizializza` | `TestPersistenza#caricaArchivio_ok` |
| **RF-PER-02** | Persistenza | Modifiche archivio | `persistence.ArchivioRepository#salva`, `persistence.FileArchivioRepository#salva`, `service.GestoreArchivio` | `TestPersistenza#salvaDopoInserimento`, `TestPersistenza#salvaDopoModifica`, `TestPersistenza#salvaDopoCancellazione`, `TestPersistenza#salvaDopoUndo` |
| **RF-ARC-01** | Gestione Archivio | `UC-15` | `service.GestoreArchivio#annullaUltimaOperazione`, `model.Archivio#copia` | `TestGestoreArchivio#undoUltimaOperazione_ok`, `TestGestoreArchivio#undoCancellazioneSerie_ripristinaTutto` |
| **RF-ARC-02** | Gestione Archivio | `UC-15` | `service.GestoreArchivio#annullaUltimaOperazione`, `service.GestoreArchivio#isUndoDisponibile` | `TestGestoreArchivio#undoSecondoConsecutivo_nonConsentito` |
| **RD-01** | Dati (Validazione) | `UC-01` | `model.Aula` (costruttore), `exception.DiemSlotException` | `TestAula#codice_vuotoRifiutato`, `TestAula#codice_trimmed` |
| **RD-02** | Dati (Unicità) | `UC-01` | `model.Aula#equals`, `model.Archivio#trovaAula`, `service.GestoreArchivio#inserisciAula` | `TestGestoreArchivio#codiceAula_unicoCaseInsensitive` |
| **RD-03** | Dati (Validazione) | `UC-01`, `UC-02` | `model.Aula` (costruttore e `conDati`) | `TestAula#nomeEdificio_vuotiRifiutati` |
| **RD-04** | Dati (Validazione) | `UC-01`, `UC-02` | `model.Aula` (costruttore e `conDati`) | `TestAula#capienza_nonPositivaRifiutata` |
| **RD-05** | Dati (Validazione) | `UC-01`, `UC-02` | `model.Aula` (costruttore e `conDati`) | `TestAula#piano_negativoAmmesso` |
| **RD-06** | Dati (Validazione) | `UC-04`, `UC-09` | `service.GestoreArchivio#cercaAule`, `service.GestoreArchivio#cercaAuleDisponibili` | `TestGestoreArchivio#capienzaMinima_negativaRifiutata` |
| **RD-07** | Dati (Validazione) | `UC-05` | `model.Docente` (costruttore) | `TestDocente#email_formatoNonValido`, `TestDocente#email_parteLocaleVuota_rifiutata`, `TestDocente#email_dominioNonUnisa_rifiutata` |
| **RD-08** | Dati (Unicità) | `UC-05` | `model.Docente#equals`, `model.Archivio#trovaDocente`, `service.GestoreArchivio#inserisciDocente` | `TestGestoreArchivio#emailDocente_unicaCaseInsensitive` |
| **RD-09** | Dati (Validazione) | `UC-05`, `UC-06` | `model.Docente` (costruttore e `conNome`) | `TestDocente#nomeCognome_vuotiRifiutati` |
| **RD-10** | Dati (Validazione) | `UC-10`, `UC-11` | `model.Prenotazione` (costruttore), `model.TipoAttivita` | `TestPrenotazione#tipoAttivita_nonAmmessoRifiutato` |
| **RD-11** | Dati (Validazione) | `UC-10`, `UC-11` | `model.Prenotazione` (costruttore) | `TestPrenotazione#denominazione_vuotaRifiutata` |
| **RD-12** | Dati (Temporale) | `UC-09`, `UC-10`, `UC-11` | `model.Prenotazione` (costruttore), `service.GestoreArchivio#cercaAuleDisponibili` | `TestPrenotazione#oraInizio_nonPrecedenteOraFine_rifiutata` |
| **RD-13** | Dati (Temporale) | `UC-10`, `UC-11` | `service.GestoreArchivio#inserisciPrenotazione`, `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestGestoreArchivio#orarioPassatoOggi_rifiutato` |
| **RD-14** | Dati (Ricorrenza) | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestGestoreArchivio#dataFineRicorrenza_precedenteRifiutata` |
| **RD-15** | Dati (Temporale) | `UC-09`, `UC-10`, `UC-11` | `model.Prenotazione` (costruttore), `service.GestoreArchivio#cercaAuleDisponibili` | `TestPrenotazione#orariFuoriFascia_rifiutati`, `TestPrenotazione#orariEstremiFascia_ammessi` |
| **IU-01** | Interfaccia Utente | Navigazione | `ui.MainController`, `MainView.fxml` (`TabPane` a 4 schede) | Verifica manuale GUI |
| **IU-02** | Interfaccia Utente | `UC-04`, `UC-08`, `UC-09`, `UC-12` | `ui.AuleController`, `ui.DocentiController`, `ui.PrenotazioniController`, `ui.DisponibilitaController` (`TableView`) | Verifica manuale GUI |
| **IU-03** | Interfaccia Utente | Flussi alternativi | `ui.DialogHelper#mostraErrore` e blocchi `catch (DiemSlotException)` nei controller | Verifica manuale GUI |
| **IU-04** | Interfaccia Utente | `UC-10`, `UC-11`, `UC-16` | `ui.DialogHelper#mostraConflitti`, `ui.PrenotazioniController` | Verifica manuale GUI |
| **IU-05** | Interfaccia Utente | `UC-03`, `UC-07`, `UC-13`, `UC-14` | `ui.DialogHelper#chiediConferma`, `ui.DialogHelper#chiediModalitaCancellazioneSerie` | Verifica manuale GUI |
| **IU-06** | Interfaccia Utente | `UC-09`, `UC-10`, `UC-11`, `UC-12` | `ui.PrenotazioniController`, `ui.DisponibilitaController` (`ComboBox` non editabili, `DatePicker`), `service.GestoreArchivio#getAuleFiltro`, `service.GestoreArchivio#getDocentiFiltro` | Verifica manuale GUI |
| **IU-07** | Interfaccia Utente | `UC-15` | `ui.MainController#aggiornaTutteLeViste`, `service.GestoreArchivio#isUndoDisponibile` | Verifica manuale GUI |
| **RNF-01** | Non Funzionale | Persistenza | `persistence.FileArchivioRepository` (`StandardCharsets.UTF_8`, file assente → `new Archivio()`) | `TestPersistenza#fileAssente_archivioVuoto`, `TestPersistenza#encodingUTF8_caratteriAccentati` |
| **RNF-02** | Non Funzionale | Tolleranza guasti | `persistence.FileArchivioRepository#carica`, `persistence.FileArchivioRepository#salva` (`PersistenzaException`) | `TestPersistenza#fileCorrotto_nonAlterato`, `TestPersistenza#permessiNegati_errore` |
| **RNF-03** | Non Funzionale | Architettura | Separazione package `model`, `service`, `persistence` senza import `javafx.*` | Ispezione import nei package non-UI |
| **RNF-04** | Non Funzionale | Testabilità | Passaggio di `ArchivioRepository` e `Clock` al costruttore di `service.GestoreArchivio` | Esecuzione `mvn test` |
| **RNF-05** | Non Funzionale | Prestazioni | Strutture in memoria in `model.Archivio`; scenario di prova: 100 aule, 500 docenti e 20.000 prenotazioni, su desktop dual-core o superiore con almeno 4 GB RAM | `TestPrestazioni#auleLibere_20000Prenotazioni`, `TestPrestazioni#verificaConflitti_20000Prenotazioni`, `TestPrestazioni#filtraggio_20000Prenotazioni`; ciascuna operazione deve completarsi in meno di 1 s |
| **RNF-06** | Non Funzionale | Portabilità | `java.nio.file.Path`, `StandardCharsets.UTF_8` in `persistence.FileArchivioRepository` e `ui.DIEMSlotApp` | Build (`mvn package`), `mvn test` e avvio GUI su Windows, Linux e macOS |
| **VIN-01** | Vincolo Progetto | Struttura progetto | Configurazione Maven Java 17 (`pom.xml`) e sorgenti `it.unisa.diemslot.*` | Verifica `pom.xml` (Java 17+) |
| **VIN-02** | Vincolo Progetto | GUI | Package `it.unisa.diemslot.ui` e viste `.fxml` | Verifica `pom.xml` (JavaFX) |
| **VIN-03** | Vincolo Progetto | Build | Configurazione `pom.xml` e plugin `javafx-maven-plugin` | `mvn clean compile` |
| **VIN-04** | Vincolo Progetto | Testing | Suite JUnit 5 in `src/test/java/it/unisa/diemslot/` | `mvn test` |
| **VIN-05** | Vincolo Progetto | Persistenza | `persistence.FileArchivioRepository` su file locale (`java.io`) | `TestPersistenza#salvataggioSuFileLocale`, assenza dipendenze DBMS |
| **VIN-06** | Vincolo Progetto | Documentazione | Commenti Doxygen su tutte le classi e i metodi pubblici di `it.unisa.diemslot.*` | Generazione Doxygen senza warning |
| **VIN-07** | Vincolo Progetto | Versioning | Repository GitHub pubblico con documenti SRS/SDD, sorgenti e test | Verifica repository remoto e commit history |
