# DIEMSlot — Documento di Specifica dei Requisiti (SRS)

| | Dettagli |
| :--- | :--- |
| **Progetto** | DIEMSlot — Sistema di Gestione e Prenotazione di Aule Universitarie |
| **Corso** | Ingegneria del Software — DIEM, Università degli Studi di Salerno |
| **Versione** | 0.4 (Da rifinire nelle prossime fasi) |


---

## Indice

1. [Descrizione dell'applicazione](#1-descrizione-dellapplicazione)
  - [1.1 Scopo](#11-scopo)
  - [1.2 Attori coinvolti](#12-attori)
  - [1.3 Entità del dominio](#13-entità-del-dominio)
  - [1.4 Funzionalità principali](#14-funzionalità-principali)
  - [1.5 Assunzioni sulla specifica](#15-assunzioni-sulla-specifica)
  - [1.6 Fuori ambito](#16-fuori-ambito)
2. [Requisiti funzionali](#2-requisiti-funzionali)
  - [2.1 Business Flow principali](#21-business-flow-principali)
  - [2.2 Funzionalità individuali (Requisiti Funzionali)](#22-funzionalità-individuali-requisiti-funzionali)
  - [2.3 Requisiti relativi ai Dati](#23-requisiti-relativi-ai-dati)
  - [2.4 Requisiti dell'Interfaccia Utente](#24-requisiti-dellinterfaccia-utente)
 3. [Requisiti non funzionali e vincoli](#3-requisiti-non-funzionali-e-vincoli)
  - [3.1 Requisiti Non Funzionali](#31-requisiti-non-funzionali)
  - [3.2 Vincoli di Progetto](#32-vincoli-di-progetto-e-tecnologici)
4. [Casi d'uso](#4-casi-duso)
  - [4.1 Diagramma dei Casi d'Uso](#41-diagramma-dei-casi-duso)
  - [4.2 Dettaglio dei Casi d'Uso](#42-descrizione-dei-singoli-casi-duso)

---

## 1. Descrizione dell'applicazione

### 1.1 Scopo
**DIEMSlot** è un'applicazione desktop dotata di interfaccia grafica, progettata per gestire i **docenti**, le **aule** e le **prenotazioni delle aule** di un dipartimento universitario. Il sistema è pensato per un singolo dipartimento; l'estensione a più dipartimenti è lasciata a sviluppi futuri.

Il sistema, utilizzato dall'addetto di segreteria, automatizza la gestione delle richieste di prenotazione: verifica la disponibilità delle aule, impedisce le sovrapposizioni temporali (sia per aula sia per docente) e permette di consultare in modo rapido e ordinato l'occupazione delle aule.

### 1.2 Attori

| Attore | Descrizione |
| :--- | :--- |
| **Addetto di segreteria** | Unico attore (umano) che interagisce direttamente con il sistema. Gestisce l'anagrafica delle aule e dei docenti, consulta le disponibilità e registra/cancella le prenotazioni per conto dei docenti, che inoltrano le richieste tramite canali esterni al sistema (di persona, via e-mail o telefono). |

I **docenti** non accedono direttamente all'applicazione: sono entità del dominio presenti nel sistema e associate alle prenotazioni. Di conseguenza non sono previsti sistemi di autenticazione o di ruoli.

### 1.3 Entità del dominio

| Entità | Attributi | Note e Vincoli |
| :--- | :--- | :--- |
| **Aula** | `codice`, `nome`, `edificio`, `piano`, `capienza` | `codice` è l'identificativo univoco dell'aula; `capienza` è un intero positivo. |
| **Docente** | `email`, `nome`, `cognome` | `email` (indirizzo e-mail istituzionale) è univoca e funge da identificativo del docente. |
| **Prenotazione** | `aula`, `docente`, `tipoAttivita`, `denominazione`, `data`, `oraInizio`, `oraFine`, `idSerie` e `dataFineRicorrenza` (opzionali) | `docente` è il docente responsabile. `tipoAttivita` assume valori predefiniti (vedi AS-07). Le prenotazioni ricorrenti condividono uno stesso identificativo di serie (`idSerie`); `dataFineRicorrenza` è presente solo nelle prenotazioni ricorrenti. `denominazione` é il nome attribuito all'attivitá (es. lezione Ing. del Software, Incontro orientamento al lavoro A-H, ecc...).|

### 1.4 Funzionalità principali
- **Gestione delle aule:** inserimento, modifica, cancellazione, visualizzazione dell'elenco e ricerca per nome, codice o capienza minima.
- **Gestione dei docenti:** inserimento, modifica, cancellazione, visualizzazione dell'elenco ordinato per cognome e nome, e ricerca per cognome o indirizzo e-mail istituzionale.
- **Ricerca delle disponibilità:** individuazione e visualizzazione delle aule libere in una specifica data e fascia oraria.
- **Gestione delle prenotazioni:** inserimento di prenotazioni singole o ricorrenti (con cadenza settimanale e data di termine), visualizzazione ordinata per data e ora con possibilità di filtro per aula o per docente, cancellazione di una singola prenotazione oppure di tutte le prenotazioni future di una serie ricorrente.
- **Controllo automatico delle sovrapposizioni:** un'aula non può essere occupata contemporaneamente da più docenti e un docente non può trovarsi contemporaneamente in più aule; il sistema blocca ogni inserimento che violi questa regola.
- **Persistenza su file:** salvataggio dell'archivio (aule, docenti e prenotazioni) su file locale e ripristino all'avvio dell'applicazione.
- **Annullamento operazione (Undo):** possibilità di tornare indietro annullando l'ultima operazione di modifica effettuata sull'archivio, ripristinando lo stato precedente.

### 1.5 Assunzioni sulla specifica
Le informazioni da registrare per docenti, aule e prenotazioni, le funzionalità richieste, il divieto di sovrapposizioni e il salvataggio dell'archivio su file sono fissati dalla specifica del progetto. Le assunzioni seguenti riguardano invece i punti che la specifica lascia aperti, e su cui il gruppo ha scelto un'interpretazione.

|  | Ambito | Assunzione |
| :--- | :--- | :--- |
| **A01** | Intervalli temporali | Ogni prenotazione si svolge all'interno di una singola giornata con oraInizio < oraFine. Due prenotazioni adiacenti (la oraFine della prima coincide con la oraInizio della seconda) **non** risultano in conflitto. |
| **A02** | Ricorrenza | Una prenotazione ricorrente genera una occorrenza ogni settimana, nello stesso giorno della settimana e nella stessa fascia oraria, dalla data iniziale fino alla data di termine inclusa. |
| **A03** | Conflitti nelle serie | Se anche una sola occorrenza presenta una sovrapposizione (aula o docente), l'intera serie viene rifiutata e il sistema segnala all'addetto le date in conflitto. |
| **A04** | Cancellazione di una serie | Per "prenotazioni future di una serie" si intende la cancellazione delle future ricorrenze a partire da una data scelta. Ad esempio il segretario ha la possibilitá di cancellare una serie partendo da una determinata data |
| **A05** | Integrità | Un'aula o un docente associati ad almeno una prenotazione salvata in archivio non possono essere cancellati. |
| **A06** | Prenotazioni nel passato | Non è consentito inserire prenotazioni con data precedente alla data attuale di sistema (o con orario di inizio già passato nella giornata corrente). |
| **A07** | Tipo di attività | Il tipo di attività è scelto da un elenco predefinito: *Lezione*, *Esame*, *Seminario*, *Altro*. |
| **A08** | Ricerche testuali | Le ricerche testuali (nome e codice delle aule, cognome ed e-mail dei docenti) operano senza distinzione tra maiuscole e minuscole. |
| **A09** | Salvataggio | L'archivio viene salvato su file locale automaticamente al termine di ogni operazione di inserimento, modifica o cancellazione. E'inoltre presente una funzione di snapshot.|
| **A10** | Annullamento (Undo) | L'interfaccia consente di annullare l'ultima operazione di modifica dell'archivio (inserimento, modifica o cancellazione) ripristinando lo snapshot immediatamente precedente nella sessione corrente e aggiornando il file locale. |

### 1.6 Fuori ambito
La versione corrente del sistema, non include al momento:

- accesso al sistema da parte di docenti o altri utenti esterni (consultazione, richiesta autonoma di prenotazioni, ...);
- autenticazione e gestione dei ruoli;
- architettura client-server e accesso da più postazioni contemporaneamente;
- ricorrenze diverse da quella settimanale;
- modifica diretta di una prenotazione esistente;
- notifiche ai docenti.

Alcuni di questi punti potrebbero costituire sviluppi futuri.



---

## 2. Requisiti funzionali
In questa sezione sono elencati i requisiti funzionali del sistema, suddivisi per categoria:

### 2.1 Business Flow


#### BF-01: Configurazione e manutenzione delle anagrafiche
1. L'addetto di segreteria avvia l'applicazione; il sistema carica automaticamente l'archivio esistente da file (oppure inizializza un archivio vuoto al primo avvio).
2. L'operatore registra le aule del dipartimento inserendone codice, nome, edificio, piano e capienza.
3. L'operatore reegistra i dati dei docenti inserendone indirizzo e-mail istituzionale, nome e cognome.
4. All'occorrenza, l'operatore aggiorna i dati anagrafici (es. cambio capienza aula o correzione nominativo) oppure rimuove entità non più attive (necessaria verifica dell'assenza di prenotazioni ancora attive, altrimenti l'eliminazione verrá segnalata come errore).

#### BF-02: Gestione richiesta di prenotazione (singola o ricorrente)
1. Un docente richiede all'addetto di segreteria di prenotare un'aula per un'attività (lezione, esame, seminario) in una certa data e fascia oraria (eventualmente con ricorrenza settimanale).
2. L'addetto di segreteria consulta le aule disponibili nella data e fascia oraria richieste (filtrando eventualmente per capienza).
3. L'operatore compila i dati della prenotazione selezionando aula, docente, tipologia, denominazione e intervallo temporale.
4. Il sistema verifica l'assenza di sovrapposizioni sull'aula e sul docente (su tutte le settimane previste in caso di ricorrenza).
5. In assenza di conflitti, il sistema registra la prenotazione (o l'intera serie), aggiorna immediatamente il file di archivio e conferma l'operazione. ! In caso di conflitto, segnala l'errore nel dettaglio e l'archivio non viene alterato.

#### BF-03: Consultazione e cancellazione delle prenotazioni
1. L'addetto di segreteria accede all'elenco delle prenotazioni attive, applicando eventuali filtri per aula, docente o ordinato per data.
2. Su richiesta di annullamento, l'operatore seleziona la prenotazione interessata.
3. Se la prenotazione fa parte di una serie ricorrente, l'operatore sceglie se annullare la singola occorrenza oppure l'occorrenza selezionata e tutte le future.
4. Il sistema rimuove le prenotazioni interessate e aggiorna in automatico il file di archivio.

#### BF-04: Annullamento dell'ultima operazione (Undo)
1. Dopo aver eseguito una qualsiasi operazione di inserimento, modifica o cancellazione sull'archivio, l'addetto di segreteria capisce di aver commesso un errore o ha un ripensamento.
2. L'operatore seleziona l'apposito comando di ritorno allo stato precedente (freccia indietro) nella UI.
3. Il sistema ripristina lo snapshot dell'archivio precedente all'ultima operazione, aggiorna automaticamente il file locale e tutto ritorna allo stato precendente.

---

### 2.2 Funzionalità individuali (Requisiti Funzionali)

| Codice | Categoria | Descrizione del Requisito | Priorità | Casi d'Uso Correlati |
| :--- | :--- | :--- | :---: | :---: |
| **RF-AUL-01** | Gestione Aule | Il sistema deve consentire l'inserimento di una nuova aula specificando codice univoco, nome, edificio, piano e capienza, rifiutando eventuali codici già presenti in archivio. | **Alta** | `UC-01` |
| **RF-AUL-02** | Gestione Aule | Il sistema deve consentire la modifica degli attributi (`nome`, `edificio`, `piano`, `capienza`) di un'aula esistente. | **Media** | `UC-02` |
| **RF-AUL-03** | Gestione Aule | Il sistema deve consentire la cancellazione di un'aula esistente, bloccando l'operazione se all'aula risultano associate una o più prenotazioni. | **Alta** | `UC-03` |
| **RF-AUL-04** | Gestione Aule | Il sistema deve visualizzare l'elenco completo delle aule registrate in archivio. | **Alta** | `UC-04` |
| **RF-AUL-05** | Gestione Aule | Il sistema deve consentire la ricerca di aule filtrando per codice (corrispondenza case-insensitive), per nome (corrispondenza  case-insensitive) e/o per capienza minima. | **Media** | `UC-04` |
| **RF-DOC-01** | Gestione Docenti | Il sistema deve consentire l'inserimento di un nuovo docente specificando e-mail istituzionale univoca, nome e cognome, rifiutando indirizzi e-mail già presenti in archivio. | **Alta** | `UC-05` |
| **RF-DOC-02** | Gestione Docenti | Il sistema deve consentire la modifica dei dati (`nome`, `cognome`) di un docente esistente. | **Media** | `UC-06` |
| **RF-DOC-03** | Gestione Docenti | Il sistema deve consentire la cancellazione di un docente esistente, bloccando l'operazione se al docente risultano associate 1+ prenotazioni attive. | **Alta** | `UC-07` |
| **RF-DOC-04** | Gestione Docenti | Il sistema deve visualizzare l'elenco dei docenti ordinato alfabeticamente per cognome e, a parità di cognome, per nome. | **Alta** | `UC-08` |
| **RF-DOC-05** | Gestione Docenti | Il sistema deve consentire la ricerca di docenti filtrando per cognome o per indirizzo e-mail istituzionale (corrispondenza  case-insensitive). | **Media** | `UC-08` |
| **RF-PRE-01** | Gestione Prenotazioni | Il sistema deve consentire di ricercare e visualizzare l'elenco delle aule libere in una determinata data e fascia oraria. | **Alta** | `UC-09` |
| **RF-PRE-02** | Gestione Prenotazioni | Il sistema deve consentire l'inserimento di una prenotazione singola associando aula, docente, tipo di attività, denominazione, data, ora di inizio e ora di fine. | **Alta** | `UC-10` |
| **RF-PRE-03** | Gestione Prenotazioni | Il sistema deve consentire l'inserimento di una prenotazione ricorrente a cadenza settimanale fino a una data di termine inclusa, generando le relative occorrenze settimanali. | **Alta** | `UC-11` |
| **RF-PRE-04** | Gestione Prenotazioni | Prima di confermare una prenotazione singola o ricorrente, il sistema deve verificare che per ogni occorrenza non esistano prenotazioni sovrapposte né sulla stessa aula né sullo stesso docente; in caso di conflitto deve rifiutare l'inserimento e indicarne la causa. | **Alta** | `UC-10`, `UC-11` |
| **RF-PRE-05** | Gestione Prenotazioni | Il sistema deve visualizzare l'elenco delle prenotazioni ordinato cronologicamente per data e ora di inizio. | **Alta** | `UC-12` |
| **RF-PRE-06** | Gestione Prenotazioni | Il sistema deve consentire di filtrare l'elenco delle prenotazioni per aula specifica oppure per docente specifico. | **Media** | `UC-12` |
| **RF-PRE-07** | Gestione Prenotazioni | Il sistema deve consentire la cancellazione di una singola prenotazione selezionata. | **Alta** | `UC-13` |
| **RF-PRE-08** | Gestione Prenotazioni | Per una prenotazione appartenente a una serie ricorrente, il sistema deve consentire la cancellazione dell'occorrenza selezionata insieme a tutte le occorrenze future della medesima serie (vedi AS-04). | **Alta** | `UC-13` |
| **RF-PER-01** | Persistenza | All'avvio dell'applicazione, il sistema deve caricare automaticamente lo stato di aule, docenti e prenotazioni dal file di archivio locale. | **Alta** | `UC-14` |
| **RF-PER-02** | Persistenza | Al termine di ogni operazione di inserimento, modifica o cancellazione di aule, docenti o prenotazioni, il sistema deve salvare automaticamente lo stato aggiornato sul file di archivio locale. | **Alta** | `UC-01`..`UC-03`, `UC-05`..`UC-07`, `UC-10`, `UC-11`, `UC-13` |
| **RF-ARC-01** | Gestione Archivio | Il sistema deve consentire di annullare l'ultima operazione di modifica dell'archivio (inserimento, modifica o cancellazione di aule, docenti o prenotazioni), ripristinando lo stato precedente e aggiornando automaticamente il file di archivio locale. | **Media** | `UC-15` |

---

### 2.3 Requisiti relativi ai Dati

| Codice | Categoria | Descrizione del Requisito | Priorità |
| :--- | :--- | :--- | :---: |
| **RD-01** | Integrità e Unicità | Il codice identificativo dell'aula non può essere nullo e deve essere univoco nell'archivio (confronto case-insensitive). | **Alta** |
| **RD-02** | Validazione Dati | La capienza di un'aula deve essere un numero intero strettamente maggiore di zero il piano deve essere un numero intero valido (anche negativo per piani seminterrati) e incluso nell'insieme valido dei piani esistenti. | **Alta** |
| **RD-03** | Integrità e Unicità | L'indirizzo e-mail istituzionale del docente deve rispettare un formato e-mail valido e deve essere univoco nell'archivio (confronto case-insensitive). | **Alta** |
| **RD-04** | Validazione Dati | I campi testuali obbligatori (`nome` aula, `edificio`, `nome` e `cognome` docente, `tipoAttivita`, `denominazione`) non possono essere nulli o composti da soli spazi bianchi. | **Alta** |
| **RD-05** | Validazione Temporale | In ogni prenotazione, `oraInizio` deve essere strettamente precedente a `oraFine` e la `data` non può essere antecedente alla data corrente di sistema. | **Alta** |
| **RD-06** | Validazione Ricorrenza | Nelle prenotazioni ricorrenti, la `dataFineRicorrenza` deve essere maggiore o uguale alla `data` della prima occorrenza. | **Alta** |

---

### 2.4 Requisiti dell'Interfaccia Utente

| Codice | Categoria | Descrizione del Requisito | Priorità |
| :--- | :--- | :--- | :---: |
| **IU-01** | Struttura Navigazione | L'interfaccia grafica deve organizzare le funzionalità in sezioni distinte e raggiungibili facilmente dall'operatore: gestione delle prenotazioni, delle aule, dei docenti e ricerca delle disponibilità. | **Alta** |
| **IU-02** | Visualizzazione | Gli elenchi di aule, docenti e prenotazioni devono essere presentati in forma tabellare, con intestazioni esplicite per ogni attributo. | **Alta** |
| **IU-03** | Feedback  | Ogni operazione non valida (campi mancanti, duplicati, violazione integrità, conflitti, ...) deve mostrare un messaggio di alert chiaro che spieghi il motivo del blocco, senza causare la chiusura anomala dell'applicazione. | **Alta** |
| **IU-04** | Conferma Azioni Critiche | Prima di eseguire qualsiasi operazione di cancellazione, l'interfaccia deve richiedere conferma esplicita all'operatore. | **Media** |
| **IU-05** | Selezione Guidata | Nei moduli di inserimento prenotazione e di filtraggio, la selezione di aula, docente, tipologia di attività, date e orari deve avvenire tramite elenchi di scelta e selettori dedicati, per minimizzare gli errori di digitazione (es. menu a tendina rispetto a inserimento manuale data).| **Bassa** |
| **IU-06** | Annullamento Operazione | L'interfaccia grafica deve mettere a disposizione un controllo dedicato (pulsante con icona freccia indietro) per annullare l'ultima operazione eseguita sull'archivio, abilitato solo quando è disponibile uno stato precedente. | **Media** |

---

## 3. Requisiti non funzionali e vincoli

### 3.1 Requisiti Non Funzionali

| Codice | Categoria | Descrizione del Requisito | Priorità |
| :--- | :--- | :--- | :---: |
| **RNF-01** | Affidabilità / Persistenza | Il meccanismo di lettura e scrittura su file deve gestire l'assenza del file al primo avvio (inizializzare un archivio vuoto) e notificare eventuali errori di I/O senza compromettere i dati giá presenti. | **Alta** |
| **RNF-02** | Manutenibilità / Architettura | Il sistema deve rispettare una separazione delle responsabilità tra modello, logica, file e interfaccia grafica, evitando che modello e logica applicativa dipendano dal motore grafico e viceversa. | **Alta** |
| **RNF-03** | Testabilità | Tutte le classi (tranne UI) devono essere verificabili tramite Unit Test automatizzati eseguiti senza avviare l'interfaccia grafica. | **Alta** |
| **RNF-04** | Prestazioni | Le operazioni su un archivio di dimensioni dipartimentali tipiche (ordine di 100 aule, 500 docenti e 5.000 prenotazioni) devono completarsi in meno di 1s. | **Media** |
| **RNF-05** | Portabilità | L'applicazione deve essere eseguibile senza ulteriori modifiche al codice , sui principali sistemi operativi desktop (Windows, Linux, macOS) dotati di Java Runtime Environment compatibile. | **Media** |
| **RNF-06** | Documentazione | Tutte le classi e i metodi pubblici devono essere documentati mediante commenti strutturati Doxygen. | **Alta** |

### 3.2 Vincoli di Progetto e Tecnologici
*(Per specifica progettuale, tutti i vincoli hanno priorità **Massima**).*

| Codice | Categoria | Descrizione del Vincolo | Priorità |
| :--- | :--- | :--- | :---: |
| **VIN-01** | Linguaggio | L'applicazione deve essere sviluppata in linguaggio **Java**. | **Massima** |
| **VIN-02** | Framework GUI | L'interfaccia grafica desktop deve essere realizzata utilizzando **JavaFX**. | **Massima** |
| **VIN-03** | Build Automation | La struttura del progetto, le dipendenze e la compilazione devono essere gestite tramite **Maven** (`pom.xml`). | **Massima** |
| **VIN-04** | Framework di Testing | I test unitari automatizzati devono essere implementati con **JUnit** ed essere eseguibili da terminale tramite comando `mvn test`. | **Massima** |
| **VIN-05** | Persistenza Dati | La memorizzazione permanente dei dati deve avvenire esclusivamente su **file locale**. | **Massima** |
| **VIN-06** | Documentazione Codice | La generazione della documentazione tecnica delle interfacce deve essere supportata tramite **Doxygen**. | **Massima** |
| **VIN-07** | Controllo Versione | Il codice sorgente e la documentazione di progetto devono essere ospitati su un repository pubblico **GitHub** gestito tramite **Git**. | **Massima** |

---

## 4. Casi d'uso

### 4.1 Diagramma dei Casi d'Uso

```mermaid
flowchart LR
    Attore(["Addetto di segreteria"])

    subgraph DIEMSlot ["Sistema DIEMSlot"]
        direction TB
        subgraph AreaAvvio ["Avvio"]
            UC14(["UC-14: Avvio e caricamento archivio"])
        end

        subgraph AreaArchivio ["Gestione Archivio"]
            UC15(["UC-15: Annullamento ultima operazione (Undo)"])
        end

        subgraph AreaAule ["Gestione Aule"]
            UC01(["UC-01: Inserimento nuova aula"])
            UC02(["UC-02: Modifica dati aula"])
            UC03(["UC-03: Cancellazione aula"])
            UC04(["UC-04: Visualizzazione e ricerca aule"])
        end

        subgraph AreaDocenti ["Gestione Docenti"]
            UC05(["UC-05: Inserimento nuovo docente"])
            UC06(["UC-06: Modifica dati docente"])
            UC07(["UC-07: Cancellazione docente"])
            UC08(["UC-08: Visualizzazione e ricerca docenti"])
        end

        subgraph AreaPrenotazioni ["Gestione Prenotazioni e Disponibilità"]
            UC09(["UC-09: Ricerca aule disponibili"])
            UC10(["UC-10: Inserimento prenotazione singola"])
            UC11(["UC-11: Inserimento prenotazione ricorrente"])
            UC12(["UC-12: Visualizzazione e filtraggio prenotazioni"])
            UC13(["UC-13: Cancellazione prenotazione / serie"])
            UC_CONF(["Verifica assenza sovrapposizioni"])
        end
    end

    Attore --> UC14
    Attore --> UC15
    Attore --> UC01
    Attore --> UC02
    Attore --> UC03
    Attore --> UC04
    Attore --> UC05
    Attore --> UC06
    Attore --> UC07
    Attore --> UC08
    Attore --> UC09
    Attore --> UC10
    Attore --> UC11
    Attore --> UC12
    Attore --> UC13

    UC10 -.->|"include"| UC_CONF
    UC11 -.->|"include"| UC_CONF
```


### 4.2 Dettaglio dei Casi d'Uso
#### UC-01: Inserimento di una nuova aula
| Campo | Descrizione |
| :--- | :--- |
| *Attore* | Addetto di segreteria |
| *Requisiti correlati* | RF-AUL-01, RF-PER-02, RD-01, RD-02, RD-04, RUI-03 |
| *Precondizioni* | Il programma è avviato e l'operatore si trova nella sezione Gestione Aule. |
| *Postcondizioni* | La nuova aula è stata registrata e salvata nel file locale. |
| *Flusso principale* | 1. L'operatore avvia l'inserimento di una nuova aula.<br>2. L'operatore inserisce codice, nome, edificio, piano e capienza.<br>3. L'operatore conferma l'operazione.<br>4. Il sistema valida i dati inseriti e verifica che il codice non sia già presente.<br>5. L'aula viene aggiunta in archivio, si salva su file e la tabella a schermo é aggiornata di conseguenza. |
| *Flussi alternativi* | *4a. Campi vuoti o non validi* il sistema mostra un alert di errore e annulla l'inserimento.<br>*4b. Codice aula duplicato*: il sistema segnala che esiste già un'aula con lo stesso codice e richiede di correggere. |

---

#### UC-02: Modifica dati aula
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-AUL-02`, `RF-PER-02`, `RD-02`, `RD-04`, `RUI-03` |
| **Precondizioni** | Esiste almeno un'aula in archivio e l'operatore l'ha selezionata nella sezione apposita della UI *Gestione Aule*. |
| **Postcondizioni** | I dati dell'aula selezionata sono stati aggiornati in archivio e salvati su file. |
| **Flusso principale** | 1. L'operatore seleziona un'aula dall'elenco e attiva la modalitá di modifica.<br>2. Il sistema mostra i dati attuali dell'aula.<br>3. L'operatore modifica uno o più campi a seconda di cosa deve essere aggiornato e conferma l'operazione.<br>4. Il sistema valida i nuovi valori, aggiorna l'aula, salva su file e aggiorna la vista. |
| **Flussi alternativi** | **4a. Campi non validi** il sistema mostra un messaggio di errore e mantiene i dati precedenti all'operazione. (modificando un campo, lo invalida per sbaglio. Es. cambia capacitá da 50 a 0..., mostra errore e il campo rimane a 50)|

---

#### UC-03: Cancellazione di un'aula
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-AUL-03`, `RF-PER-02`, `RUI-03`, `RUI-04` |
| **Precondizioni** | Esiste almeno un'aula in archivio e l'operatore ha selezionato quella da eliminare. |
| **Postcondizioni** | L'aula selezionata è rimossa dall'archivio e il file locale è aggiornato. |
| **Flusso principale** | 1. L'operatore seleziona un'aula e richiede la cancellazione premendo sul tasto corrispondente.<br>2. Il sistema verifica che l'aula non sia associata ad alcuna prenotazione in archivio.<br>3. Il sistema chiede conferma dell'operazione.<br>4. L'operatore conferma; il sistema rimuove l'aula, salva su file e aggiorna l'elenco. |
| **Flussi alternativi** | **2a. Aula associata a prenotazioni**: il sistema blocca la cancellazione e avvisa l'operatore che l'aula ha prenotazioni registrate.<br>**4a. L'operatore annulla la conferma**: l'operazione viene interrotta senza modifiche. |

---

#### UC-04: Visualizzazione e ricerca aule
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-AUL-04`, `RF-AUL-05`, `RUI-02` |
| **Precondizioni** | L'applicazione è avviata. |
| **Postcondizioni** | L'elenco completo o filtrato delle aule è visualizzato nella tabella secondo il criterio scelto. |
| **Flusso principale** | 1. L'operatore accede alla sezione *Gestione Aule*.<br>2. Il sistema mostra la tabella con tutte le aule presenti in archivio.<br>3. L'operatore sceglie criteri di ricerca (testo per codice/nome e/o capienza minima) nella sottosezione apposita.<br>4. Il sistema filtra le aule che soddisfano tutti i criteri e/o applica l'ordinamento e le mostra. |
| **Flussi alternativi** | **4a. Nessun aula corrisponde ai criteri**: il sistema mostra la tabella vuota con un avviso a schermo. |

---

#### UC-05: Inserimento di un nuovo docente
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-DOC-01`, `RF-PER-02`, `RD-03`, `RD-04`, `RUI-03` |
| **Precondizioni** | L'operatore si trova nella sezione *Gestione Docenti*. |
| **Postcondizioni** | Il nuovo docente da registrare è salvato in archivio e l'archivio locale é aggiornato. |
| **Flusso principale** | 1. L'operatore avvia l'inserimento di un nuovo docente dall'interfaccia.<br>2. L'operatore inserisce `email` istituzionale, `nome` e `cognome` e conferma.<br>3. Il sistema verifica la validità e unicitá della mail e l'obbligatorietà dei campi.<br>4. Il sistema salva il docente in archivio, aggiorna il file e ridisegna a schermo la tabella aggiornata. |
| **Flussi alternativi** | **3a. Indirizzo mail non valido o campi vuoti**: il sistema mostra un errore di validazione a schermo.<br>**3b. E-mail già presente in archivio**: il sistema segnala la duplicazione a schermo e blocca l'inserimento. |

---

#### UC-06: Modifica dati docente
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-DOC-02`, `RF-PER-02`, `RD-04`, `RUI-03` |
| **Precondizioni** | Esiste almeno un docente in archivio e l'operatore ha selezionato l'interessato. |
| **Postcondizioni** | I dati del docente sono aggiornati in archivio e salvati su file. |
| **Flusso principale** | 1. L'operatore seleziona un docente e avvia la modifica via interfaccia.<br>2. L'operatore aggiorna `nome` e/o `cognome` e/o `mail` e conferma.<br>3. Il sistema valida i campi, aggiorna il docente, salva su file e riordina l'elenco. |
| **Flussi alternativi** | **3a. Campi lasciati vuoti**: il sistema mostra un avviso di errore e annulla la modifica. |

---

#### UC-07: Cancellazione docente
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-DOC-03`, `RF-PER-02`, `RUI-03`, `RUI-04` |
| **Precondizioni** | Esiste almeno un docente in archivio e l'operatore lo ha selezionato. |
| **Postcondizioni** | Il docente selezionato è rimosso dall'archivio e di conseguenza dal file locale. |
| **Flusso principale** | 1. L'operatore seleziona un docente e richiede la cancellazione via interfaccia.<br>2. Il sistema verifica che il docente non sia associato ad alcuna prenotazione ancora attiva.<br>3. Il sistema richiede conferma di sicurezza all'operatore.<br>4. L'operatore conferma e il sistema rimuove il docente, salva su file e aggiorna la tabella. |
| **Flussi alternativi** | **2a. Docente associato a prenotazioni**: il sistema impedisce l'eliminazione e avvisa l'operatore.<br>**4a. Annullamento conferma**: nessuna modifica é applicata. |

---

#### UC-08: Visualizzazione e ricerca docenti
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-DOC-04`, `RF-DOC-05`, `RUI-02` |
| **Precondizioni** | L'applicazione è avviata. |
| **Postcondizioni** | L'elenco dei docenti è visualizzato ordinato per cognome e nome, eventualmente filtrato. |
| **Flusso principale** | 1. L'operatore accede alla sezione *Gestione Docenti*.<br>2. Il sistema mostra tutti i docenti ordinati alfabeticamente per `cognome` e poi per `nome`.<br>3. L'operatore inserisce una stringa di ricerca (cognome o email).<br>4. Il sistema visualizza i docenti che corrispondono al criterio (mantenendo l'ordine alfabetico). |
| **Flussi alternativi** | **4a. Nessun risultato**: il docente ricercato non é in archivio, viene mostrata una tabella vuota e un avviso. |

---

#### UC-09: Ricerca aule disponibili
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-01`, `RD-05`, `RUI-03`, `RUI-05` |
| **Precondizioni** | Esistono aule registrate in archivio. |
| **Postcondizioni** | Viene mostrato l'elenco delle aule libere (non impegnate in lezioni/attivitá) nell'intervallo di tempo richiesto. |
| **Flusso principale** | 1. L'operatore seleziona una `data`, un `oraInizio` e un `oraFine` (e nel caso sia necessaria una capienza minima).<br>2. L'operatore avvia la ricerca disponibilità via interfaccia.<br>3. Il sistema verifica la validitá dell'intervallo di prenotazione (oraInizio<oraFIne).<br>4. Il sistema individua tutte le aule che non hanno prenotazioni sovrapposte in data e fascia oraria indicate e le mostra all'operatore. |
| **Flussi alternativi** | **3a. Intervallo orario non valido** (oraInizio>=oraFine): il sistema segnala l'errore di inserimento.<br>**4a. Tutte le aule risultano occupate**: il sistema comunica che non ci sono aule disponibili per la fascia richiesta. |

---

#### UC-10: Inserimento prenotazione singola
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-02`, `RF-PRE-04`, `RF-PER-02`, `RD-04`, `RD-05`, `RUI-03`, `RUI-05` |
| **Precondizioni** | In archivio esistono almeno un'aula e un docente. |
| **Postcondizioni** | La prenotazione è stata aggiunta all'archivio e salvata su file. |
| **Flusso principale** | 1. L'operatore avvia l'inserimento di una prenotazione in modalità *Singola*.<br>2. L'operatore seleziona `aula`, `docente`, `tipoAttivita`, `denominazione`, `data`, `oraInizio` e `oraFine`.<br>3. L'operatore conferma.<br>4. Il sistema valida i dati e verifica eventuali sovrapposizioni sull'aula e sul docente.<br>5. Il sistema registra la prenotazione, salva su file e aggiorna l'elenco prenotazioni. |
| **Flussi alternativi** | **4a. Dati mancanti, data/ora nel passato oppure oraInizio>=oraFine:** il sistema blocca l'operazione con un messaggio di errore.<br>**4b. Conflitto rilevato (aula occupata o docente già impegnato)**: il sistema blocca l'inserimento indicando i dettagli della prenotazione in conflitto a schermo. |

---

#### UC-11: Inserimento prenotazione ricorrente settimanale
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-03`, `RF-PRE-04`, `RF-PER-02`, `RD-04`, `RD-05`, `RD-06`, `RUI-03`, `RUI-05` |
| **Precondizioni** | In archivio esistono almeno un'aula e un docente. |
| **Postcondizioni** | Tutte le occorrenze settimanali da generare sono state registrate in archivio con uno stesso identificativo di serie e salvate su file. |
| **Flusso principale** | 1. L'operatore avvia l'inserimento di una prenotazione selezionando l'opzione *Ricorrente settimanale*.<br>2. L'operatore inserisce `aula`, `docente`, `tipoAttivita`, `denominazione`, `data` di inizio, `dataFineRicorrenza`, `oraInizio` e `oraFine`.<br>3. Il sistema genera l'elenco delle date a cadenza settimanale da `data` a `dataFineRicorrenza` inclusa.<br>4. Il sistema verifica l'assenza di sovrapposizioni (aula e docente) per **ciascuna** occorrenza.<br>5. Se tutte le occorrenze sono valide, il sistema genera e assegna un `idSerie` univoco, le salva in blocco nell'archivio e su file, e aggiorna la vista utente. |
| **Flussi alternativi** | **3a. dataFineRicorrenza < data**: il sistema segnala l'errore sull'intervallo di ricorrenza.<br>**4a. Conflitto su una o più occorrenze**: il sistema annulla in blocco l'intera serie e mostra l'elenco delle date in cui si verifica una sovrapposizione. |

---

#### UC-12: Visualizzazione e filtro prenotazioni
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-05`, `RF-PRE-06`, `RUI-02`, `RUI-05` |
| **Precondizioni** | L'applicazione è avviata. |
| **Postcondizioni** | Le prenotazioni sono mostrate in ordine cronologico, eventualmente filtrate per aula o docente. |
| **Flusso principale** | 1. L'operatore accede alla sezione *Prenotazioni*.<br>2. Il sistema visualizza tutte le prenotazioni ordinate cronologicamente per `data` e `oraInizio`.<br>3. L'operatore seleziona un filtro (un'aula specifica oppure un docente specifico).<br>4. Il sistema aggiorna la tabella mostrando le sole prenotazioni relative all'aula o al docente selezionato, mantenendo l'ordine cronologico. |
| **Flussi alternativi** | **3a. Rimozione filtro**: l'operatore azzera il filtro e torna a visualizzare l'intero archivio prenotazioni. |

---
#### UC-13: Cancellazione prenotazione (singola o serie futura)
| Campo | Descrizione |
| :--- | :--- |
| *Attore* | Addetto di segreteria |
| *Requisiti correlati* | RF-PRE-07, RF-PRE-08, RF-PER-02, RUI-04 |
| *Precondizioni* | Esiste almeno una prenotazione in archivio e l'operatore l'ha selezionata nella tabella. |
| *Postcondizioni* | La singola prenotazione oppure la serie di ricorrenze future selezionate sono rimosse dall'archivio e dal file. |
| *Flusso principale* | 1. L'operatore seleziona una prenotazione dall'elenco e richiede la cancellazione.<br>2. Se la prenotazione è *singola, il sistema chiede conferma ed elimina quella specifica prenotazione.<br>3. Se la prenotazione appartiene a una **serie ricorrente, il sistema chiede all'operatore se intende eliminare:<br>   - *solo l'occorrenza selezionata; oppure<br>   - l'occorrenza selezionata e tutte le future della serie.<br>4. L'operatore conferma la scelta e il sistema rimuove le prenotazioni interessate, salva su file e aggiorna la tabella. |
| *Flussi alternativi* | *4a. Annullamento dell'operazione*: il sistema chiude la finestra di dialogo senza eliminare alcuna prenotazione. |

---

#### UC-14: Avvio e caricamento archivio
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PER-01`, `RNF-01` |
| **Precondizioni** | L'applicazione non è ancora in esecuzione. |
| **Postcondizioni** | Lo stato di aule, docenti e prenotazioni è disponibile in memoria e l'interfaccia è in esecuzione. |
| **Flusso principale** | 1. L'operatore avvia l'applicazione.<br>2. Il sistema cerca il file di archivio locale.<br>3. Il sistema carica automaticamente aule, docenti e prenotazioni e il loro stato dal file.<br>4. Il sistema mostra l'interfaccia principale con i dati caricati. |
| **Flussi alternativi** | **2a. File di archivio assente (primo avvio)**: il sistema inizializza un archivio vuoto e prosegue dal passo 4.<br>**3a. File illeggibile o con contenuto invalido, caso estremo**: il sistema segnala l'errore all'operatore e non modifica il file esistente, in modo da rendere comunque recuperabili i dati all'interno. |

---

#### UC-15: Annullamento ultima operazione (Undo)
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-ARC-01`, `IU-06` |
| **Precondizioni** | L'operatore ha effettuato almeno un'operazione di modifica dell'archivio (inserimento, modifica o cancellazione) nella sessione corrente ed è presente uno stato precedente salvato. |
| **Postcondizioni** | L'archivio in memoria e il file locale sono ripristinati allo stato immediatamente precedente all'ultima operazione eseguita. |
| **Flusso principale** | 1. L'operatore attiva il comando di annullamento (pulsante con freccia indietro) dall'interfaccia grafica.<br>2. Il sistema recupera lo snapshot dell'archivio precedente all'ultima modifica.<br>3. Il sistema ripristina tutti i dati allo stato precedente.<br>4. Il sistema aggiorna automaticamente il file di archivio locale e aggiorna le viste a schermo. |
| **Flussi alternativi** | **1a. Nessuna operazione annullabile disponibile** (es. all'avvio dell'applicazione o dopo aver già annullato l'ultima operazione): il comando risulta disabilitato (icona opacizzata) e non ha nessun effetto. |

---

## 5. Matrice di tracciabilità

> La tabella collega i requisiti ai casi d'uso, ai componenti (package/classi/metodi) e ai casi di test. Le colonne *Componenti* e *Casi di Test* sono inizialmente vuote e vengono compilate al termine di ciascuna fase: *Design* (7 Dicembre) e *Implementazione e Testing* (14 Dicembre).

| Codice Requisito | Caso d'Uso | Componenti (Package / Classe / Metodo) | Casi di Test |
| :--- | :--- | :--- | :--- |
| **RF-AUL-01** | `UC-01` | | |
| **RF-AUL-02** | `UC-02` | | |
| **RF-AUL-03** | `UC-03` | | |
| **RF-AUL-04** | `UC-04` | | |
| **RF-AUL-05** | `UC-04` | | |
| **RF-DOC-01** | `UC-05` | | |
| **RF-DOC-02** | `UC-06` | | |
| **RF-DOC-03** | `UC-07` | | |
| **RF-DOC-04** | `UC-08` | | |
| **RF-DOC-05** | `UC-08` | | |
| **RF-PRE-01** | `UC-09` | | |
| **RF-PRE-02** | `UC-10` | | |
| **RF-PRE-03** | `UC-11` | | |
| **RF-PRE-04** | `UC-10`, `UC-11` | | |
| **RF-PRE-05** | `UC-12` | | |
| **RF-PRE-06** | `UC-12` | | |
| **RF-PRE-07** | `UC-13` | | |
| **RF-PRE-08** | `UC-13` | | |
| **RF-PER-01** | `UC-14` | | |
| **RF-PER-02** | `UC-01`..`UC-03`, `UC-05`..`UC-07`, `UC-10`, `UC-11`, `UC-13` | | |
| **RF-ARC-01** | `UC-15` | | |
| **RD-01** | `UC-01` | | |
| **RD-02** | `UC-01`, `UC-02` | | |
| **RD-03** | `UC-05` | | |
| **RD-04** | `UC-01`, `UC-02`, `UC-05`, `UC-06`, `UC-10`, `UC-11` | | |
| **RD-05** | `UC-09`, `UC-10`, `UC-11` | | |
| **RD-06** | `UC-11` | | |
| **RUI-01** | Tutti | | |
| **RUI-02** | `UC-04`, `UC-08`, `UC-12` | | |
| **RUI-03** | `UC-01`..`UC-03`, `UC-05`..`UC-07`, `UC-09`..`UC-11` | | |
| **RUI-04** | `UC-03`, `UC-07`, `UC-13` | | |
| **RUI-05** | `UC-09`..`UC-12` | | |
| **IU-06** | `UC-15` | | |
| **RNF-01** | `UC-14` | | |
| **RNF-02** | — | | |
| **RNF-03** | — | | |
| **RNF-04** | — | | |
| **RNF-05** | — | | |
| **RNF-06** | — | | |
| **VIN-01..07** | — | | |
