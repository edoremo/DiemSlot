# DIEMSlot — Documento di Specifica dei Requisiti (SRS)

| Metadati Documento | Dettagli |
| :--- | :--- |
| **Progetto** | DIEMSlot — Sistema di Gestione e Prenotazione di Aule Universitarie |
| **Corso** | Ingegneria del Software — DIEM, Università degli Studi di Salerno |
| **Versione** | 1.5 |
| **Stato** | Definitivo |

---

## Indice

1. [Descrizione dell'applicazione](#1-descrizione-dellapplicazione)
  - [1.1 Scopo](#11-scopo)
  - [1.2 Attori coinvolti](#12-attori-coinvolti)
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
  - [3.2 Vincoli di Progetto e Tecnologici](#32-vincoli-di-progetto-e-tecnologici)
4. [Casi d'uso](#4-casi-duso)
  - [4.1 Diagramma dei Casi d'Uso](#41-diagramma-dei-casi-duso)
  - [4.2 Dettaglio dei Casi d'Uso](#42-dettaglio-dei-casi-duso)
5. [Matrice di tracciabilità](#5-matrice-di-tracciabilità)

---

## 1. Descrizione dell'applicazione

### 1.1 Scopo
**DIEMSlot** è un'applicazione desktop dotata di interfaccia grafica, progettata per gestire i **docenti**, le **aule** e le **prenotazioni delle aule** di un dipartimento universitario. Il sistema è pensato per un singolo dipartimento (l'estensione a più dipartimenti è lasciata a eventuali sviluppi futuri).

Il sistema, utilizzato dall'addetto di segreteria, automatizza la gestione manuale delle richieste di prenotazione. Verifica la disponibilità delle aule, impedisce le sovrapposizioni temporali (sia per aula sia per docente) e permette di consultare in modo rapido e ordinato l'occupazione degli spazi.

### 1.2 Attori coinvolti

| Attore | Descrizione |
| :--- | :--- |
| **Addetto di segreteria** | Unico attore umano che interagisce direttamente con il sistema. Gestisce l'anagrafica delle aule e dei docenti, consulta le disponibilità e registra o cancella le prenotazioni per conto dei docenti, i quali inoltrano le richieste tramite canali esterni (di persona, via mail o telefonicamente). |

I **docenti** non accedono direttamente all'applicazione. Costituiscono entità del dominio registrate nel sistema e associate alle prenotazioni. Di conseguenza, non sono previsti al momento meccanismi di autenticazione e gestione ruoli.

### 1.3 Entità del dominio

| Entità | Attributi | Note e Vincoli |
| :--- | :--- | :--- |
| **Aula** | `codice`, `nome`, `edificio`, `piano`, `capienza` | `codice` è l'identificativo univoco dell'aula; `piano` è un numero intero; `capienza` è un numero intero strettamente positivo. |
| **Docente** | `email`, `nome`, `cognome` | `email` (indirizzo e-mail istituzionale) è univoca e funge da codice identificativo del docente. |
| **Prenotazione** | `id`, `aula`, `docente`, `tipoAttivita`, `denominazione`, `data`, `oraInizio`, `oraFine`, `idSerie` (opzionale) | `id` è l'identificativo univoco UUID della prenotazione. `docente` è il docente responsabile. `tipoAttivita` assume valori predefiniti (vedi `A08`). `denominazione` indica il nome dell'attività (es. *Ingegneria del Software*, *Seminario di orientamento*, ...). Le prenotazioni appartenenti a una serie ricorrente condividono uno stesso identificativo `idSerie` (assente per le prenotazioni singole). Ogni prenotazione conserva i dati identificativi e descrittivi di `aula` (`codice`, `nome`) e `docente` (`email`, `nome`, `cognome`) al momento della registrazione (vedi `A02`). |

### 1.4 Funzionalità principali
- **Gestione delle aule:** inserimento, modifica, cancellazione, visualizzazione dell'elenco completo e ricerca per codice, nome o capienza minima.
- **Gestione dei docenti:** inserimento, modifica, cancellazione, visualizzazione dell'elenco e ricerca per nome, cognome o indirizzo mail istituzionale.
- **Ricerca delle disponibilità:** individuazione e visualizzazione delle aule libere in una specifica data e fascia oraria.
- **Gestione delle prenotazioni:** inserimento di prenotazioni singole o ricorrenti (con cadenza settimanale fino a una certa data di termine), visualizzazione ordinata cronologicamente con possibilità di filtro per aula, docente o data, cancellazione di una singola prenotazione oppure di un'occorrenza selezionata di una serie, da sola o insieme a tutte le successive.
- **Controllo automatico delle sovrapposizioni:** un'aula non può essere occupata contemporaneamente da più docenti e un docente non può risultare assegnato contemporaneamente a più aule. Il sistema blocca ogni inserimento che viola questa regola.
- **Persistenza su file:** salvataggio automatico dell'archivio (aule, docenti e prenotazioni) su file locale e ripristino all'avvio dell'applicazione.
- **Annullamento dell'ultima operazione (UNDO):** possibilità di tornare indietro annullando l'ultima operazione di modifica effettuata sull'archivio, ripristinando lo stato immediatamente precedente.

### 1.5 Assunzioni sulla specifica
Le informazioni da registrare per docenti, aule e prenotazioni, le funzionalità richieste, il divieto di sovrapposizioni e il salvataggio su file sono fissati dalla specifica del progetto. Le assunzioni seguenti definiscono le scelte adottate dal gruppo per risolvere i punti lasciati aperti dalla traccia:

| Codice | Categoria | Priorità | Assunzione |
| :--- | :--- | :---: | :--- |
| **A01** | Anagrafiche | **Media** | Gli identificativi delle varie entità (`codice` per l'aula ed `email` per il docente) non sono modificabili dopo l'inserimento. Per modificare i loro valori è necessario eliminare l'entità (se consentito da `A02`) e reinserirla. |
| **A02** | Integrità | **Alta** | Un'aula o un docente possono essere cancellati solo se non sono associati ad alcuna **prenotazione attiva** in archivio. Una prenotazione si considera attiva (non ancora conclusa) se ha `data` successiva alla data attuale di sistema oppure se coincide con la data attuale e ha `oraFine` successiva all'ora corrente. Le prenotazioni già concluse conservano i dati di `aula` (`codice`, `nome`) e `docente` (`email`, `nome`, `cognome`) registrati all'atto della creazione: non bloccano la cancellazione dell'anagrafica e restano consultabili nello storico senza creare collisioni in caso di successivo reinserimento di un'aula con lo stesso codice. |
| **A03** | Intervallo temporale | **Alta** | Ogni prenotazione si svolge entro una singola giornata solare (`00:00`–`23:59`). Due prenotazioni nella stessa data si sovrappongono se e solo se `inizio1 < fine2` e `inizio2 < fine1`. Due prenotazioni adiacenti (`oraFine` della prima coincide con `oraInizio` della seconda) **non** risultano in un conflitto. |
| **A04** | Ricorrenza | **Alta** | Una prenotazione ricorrente genera un'occorrenza ogni 7 giorni nello stesso giorno della settimana e nella stessa fascia oraria a partire dalla `data` iniziale fino alla `dataFineRicorrenza` inclusa, entro una durata massima di 1 anno dalla data iniziale. |
| **A05** | Integrità serie | **Alta** | L'inserimento di una serie ricorrente è atomico. Se anche una sola occorrenza mostra una sovrapposizione (aula o docente), l'intera serie viene rifiutata. Allo stesso modo, l'annullamento (undo) di un'operazione su una serie (inserimento o cancellazione di più occorrenze) ripristina o rimuove tutte le occorrenze coinvolte in un'unica azione. |
| **A06** | Cancellazione serie | **Alta** | Selezionando una specifica occorrenza in elenco, l'operatore può eliminare esclusivamente quell'occorrenza oppure l'occorrenza selezionata insieme a tutte le successive della stessa serie (per annullare l'intera serie si seleziona la prima occorrenza). |
| **A07** | Dominio temporale | **Alta** | Gli orari hanno specifica al minuto e sono espressi nell'orologio di sistema. I vincoli temporali sull'inserimento (`RD-13`) non invalidano prenotazioni storiche già presenti in archivio al caricamento. |
| **A08** | Dominio | **Media** | Il tipo di attività (`tipoAttivita`) ammette esclusivamente i seguenti valori predefiniti: *Lezione*, *Esame*, *Seminario*, *Altro*. |
| **A09** | Ricerca e filtri | **Media** | Il filtro per data delle prenotazioni (`RF-PRE-08`) lavora su una singola data (non intervalli) e i filtri per aula e per docente lavorano per corrispondenza esatta sull'entità. |
| **A10** | Persistenza | **Alta** | Se all'avvio il file di archivio esiste ma è corrotto, l'applicazione segnala l'anomalia all'operatore, rinomina il file esistente aggiungendo il suffisso `_corrotto_` seguito da timestamp (`_corrotto_<timestamp>`) e si avvia con un nuovo archivio vuoto pronto per le nuove operazioni. |

### 1.6 Fuori ambito
La versione attuale del sistema non include al momento:

- accesso al sistema da parte di docenti o altri utenti esterni;
- autenticazione e gestione ruoli;
- architettura strutturata e accesso da più postazioni contemporaneamente;
- ricorrenze diverse da quella settimanale;
- modifica diretta di una prenotazione esistente (per cambiarla si cancella e si reinserisce);
- ripristino di un'operazione annullata (redo);
- notifiche ai docenti.

Alcuni di questi punti potrebbero essere inclusi grazie a sviluppi futuri.

---

## 2. Requisiti funzionali

In questa sezione sono elencati i requisiti funzionali del sistema, suddivisi per categoria, e viene indicata la corrispondente priorità:

### 2.1 Business Flow principali

#### BF-01: Configurazione e manutenzione delle anagrafiche
1. All'avvio dell'applicazione, il sistema carica automaticamente l'archivio esistente da file locale (oppure inizializza un archivio vuoto al primo avvio).
2. L'addetto di segreteria censisce le aule del dipartimento inserendone codice, nome, edificio, piano e capienza, e registra i docenti inserendone e-mail istituzionale, nome e cognome.
3. All'occorrenza, l'operatore aggiorna i dati anagrafici modificabili oppure elimina aule/docenti non più utilizzati, previa verifica automatica dell'assenza di prenotazioni attive associate (`A02`).
4. Al termine di ciascuna modifica, il sistema aggiorna immediatamente il file di archivio locale.

#### BF-02: Gestione di una richiesta di prenotazione
1. Un docente richiede fuori sistema all'addetto di segreteria la prenotazione di un'aula per un'attività in una data e fascia oraria (singola o con ricorrenza settimanale).
2. L'operatore interroga il sistema per trovare le aule libere nella data e fascia oraria richieste (filtrando eventualmente per capienza minima).
3. Scelta l'aula disponibile, l'operatore inserisce la prenotazione selezionando aula, docente, tipologia, denominazione e intervallo temporale (oltre alla data di fine in caso di ricorrenza).
4. Il sistema verifica l'assenza di sovrapposizioni sull'aula e sul docente (su tutte le occorrenze previste). In assenza di conflitti registra la prenotazione e aggiorna il file locale; in caso di conflitto segnala il dettaglio delle sovrapposizioni senza alterare l'archivio.
5. Qualora l'operatore rilevi un errore subito dopo la conferma (così come dopo qualsiasi operazione di modifica delle anagrafiche in `BF-01` o di cancellazione in `BF-03`), può utilizzare il comando di annullamento (*Undo*) per ripristinare lo stato precedente dell'archivio.

#### BF-03: Consultazione e annullamento delle prenotazioni
1. L'addetto di segreteria consulta l'elenco cronologico delle prenotazioni, applicando eventuali filtri per aula, per docente e/o per data.
2. Su richiesta di annullamento, l'operatore seleziona la prenotazione interessata; se appartiene a una serie ricorrente, sceglie se eliminare la singola occorrenza oppure l'occorrenza selezionata e tutte le successive.
3. Il sistema rimuove le prenotazioni interessate e aggiorna automaticamente il file di archivio.

---

### 2.2 Funzionalità individuali (Requisiti Funzionali)

| Codice | Categoria | Descrizione del Requisito | Priorità | Casi d'Uso Correlati |
| :--- | :--- | :--- | :---: | :---: |
| **RF-AUL-01** | Gestione Aule | Il sistema deve consentire l'inserimento di una nuova aula nell'archivio rifiutando l'inserimento se i dati inseriti violano `RD-01`…`RD-05`. | **Alta** | `UC-01` |
| **RF-AUL-02** | Gestione Aule | Il sistema deve consentire la modifica degli attributi (`nome`, `edificio`, `piano`, `capienza`) di un'aula esistente lasciando invariato il `codice` (`A01`). | **Media**| `UC-02` |
| **RF-AUL-03** | Gestione Aule | Il sistema deve consentire la cancellazione di un'aula esistente priva di prenotazioni attive (`A02`). | **Alta** | `UC-03` |
| **RF-AUL-04** | Gestione Aule | Il sistema deve mostrare l'elenco completo delle aule registrate in archivio quando nessun criterio di ricerca è attivo. | **Alta** | `UC-04` |
| **RF-AUL-05** | Gestione Aule | Il sistema deve consentire la ricerca di aule per sottostringa su `codice` e/o `nome`, con comparazione case insensitive. | **Media** | `UC-04` |
| **RF-AUL-06** | Gestione Aule | Il sistema deve consentire il filtraggio delle aule per capienza minima (inserita dall'operatore). | **Media**| `UC-04` |
| **RF-AUL-07** | Gestione Aule | Quando più criteri di ricerca sulle aule sono impostati contemporaneamente, il sistema deve combinarli in congiunzione logica AND. | **Media** | `UC-04` |
| **RF-DOC-01** | Gestione Docenti | Il sistema deve consentire l'inserimento di un nuovo docente nell'archivio, rifiutando l'operazione se i dati violano `RD-07`…`RD-09`. | **Alta** | `UC-05` |
| **RF-DOC-02** | Gestione Docenti | Il sistema deve consentire la modifica dei dati anagrafici (`nome`, `cognome`) di un docente esistente lasciando invariata l'`email` (`A01`). | **Media**| `UC-06` |
| **RF-DOC-03** | Gestione Docenti | Il sistema deve consentire la cancellazione di un docente privo di prenotazioni attive in archivio (`A02`). | **Alta** | `UC-07` |
| **RF-DOC-04** | Gestione Docenti | Il sistema deve visualizzare l'elenco dei docenti registrati in archivio secondo l'ordine di inserimento. | **Alta** | `UC-08` |
| **RF-DOC-05** | Gestione Docenti | Il sistema deve consentire la ricerca di docenti per sottostringa, case insensitive, sul `nome`, sul `cognome` oppure sull'`email`. | **Media** | `UC-08` |
| **RF-PRE-01** | Gestione Prenotazioni | Il sistema deve consentire di ricercare e visualizzare le aule libere in una specifica data e fascia oraria, con eventuale soglia minima di capienza. | **Alta**| `UC-09` |
| **RF-PRE-02** | Gestione Prenotazioni | Il sistema deve consentire l'inserimento di una prenotazione singola associando aula, docente, tipo di attività, denominazione, data, ora di inizio e ora di fine. | **Alta** | `UC-10` |
| **RF-PRE-03** | Gestione Prenotazioni | Il sistema deve consentire l'inserimento di una prenotazione ricorrente a cadenza settimanale fino a una certa data di termine scelta (`A04`). | **Alta** | `UC-11` |
| **RF-PRE-04** | Gestione Prenotazioni | Prima di confermare una prenotazione singola o ricorrente, il sistema deve verificare per ogni occorrenza l'assenza di sovrapposizioni (`A03`) con prenotazioni già esistenti che abbiano la stessa aula **oppure** lo stesso docente. | **Alta** | `UC-16` |
| **RF-PRE-05** | Gestione Prenotazioni | Se la verifica di `RF-PRE-04` rileva un conflitto su almeno un'occorrenza, il sistema deve rifiutare l'inserimento lasciando invariato l'archivio (`A05`). | **Alta** | `UC-16` |
| **RF-PRE-06** | Gestione Prenotazioni | Se la verifica di `RF-PRE-04` rileva un conflitto, il sistema deve segnalare all'operatore ciascuna prenotazione in conflitto e, per le serie, la data dell'occorrenza interessata. | **Alta** | `UC-16` |
| **RF-PRE-07** | Gestione Prenotazioni | Il sistema deve visualizzare l'elenco delle prenotazioni ordinato cronologicamente per `data`, poi `oraInizio`, poi `oraFine` e infine codice aula, tutti in ordine crescente. | **Alta** | `UC-12` |
| **RF-PRE-08** | Gestione Prenotazioni | Il sistema deve consentire di filtrare l'elenco delle prenotazioni per aula, per docente e/o per data, combinando i filtri impostati in congiunzione logica AND (`A09`). | **Media** | `UC-12` |
| **RF-PRE-09** | Gestione Prenotazioni | Il sistema deve consentire la cancellazione di una prenotazione singola. | **Alta** | `UC-13` |
| **RF-PRE-10** | Gestione Prenotazioni | Per una prenotazione appartenente a una serie ricorrente, il sistema deve consentire la cancellazione della sola occorrenza selezionata (`A06`). | **Alta** | `UC-14` |
| **RF-PRE-11** | Gestione Prenotazioni | Per una prenotazione appartenente a una serie ricorrente, il sistema deve consentire la cancellazione dell'occorrenza selezionata e di tutte le occorrenze successive della serie (`A06`). | **Alta** | `UC-14` |
| **RF-PER-01** | Persistenza | All'avvio dell'applicazione, il sistema deve caricare automaticamente lo stato di aule, docenti e prenotazioni dal file locale. | **Alta** | — *(Trasversale: avvio)* |
| **RF-PER-02** | Persistenza | Al termine di ogni operazione di inserimento, modifica, cancellazione o annullamento (`RF-ARC-01`) che altera l'archivio, il sistema deve salvare automaticamente lo stato aggiornato sul file di archivio locale. | **Alta** | — *(Trasversale: modifiche archivio)* |
| **RF-ARC-01** | Gestione Archivio | Il sistema deve consentire di annullare l'ultima operazione di modifica, ripristinando lo stato immediatamente precedente. Un'operazione su più occorrenze di una serie viene annullata per intero (`A05`). | **Media** | `UC-15` |
| **RF-ARC-02** | Gestione Archivio | Il sistema deve limitare l'annullamento a un livello solo (undo singolo), impedendo ulteriori annullamenti consecutivi fino alla prossima operazione di modifica dell'archivio. | **Media**| `UC-15` |

---

### 2.3 Requisiti relativi ai Dati

| Codice | Categoria | Descrizione del Requisito | Priorità |
| :--- | :--- | :--- | :---: |
| **RD-01** | Validazione dati | Il `codice` dell'aula non può essere nullo, vuoto o composto da soli spazi. Gli eventuali spazi iniziali e finali sono rimossi (trimming) prima della validazione. | **Alta** |
| **RD-02** | Integrità e unicità | Il `codice` dell'aula deve essere univoco nell'archivio attivo (confronto case insensitive). | **Alta**  |
| **RD-03** | Validazione dati | Gli attributi `nome` ed `edificio` dell'aula non possono essere nulli, vuoti o composti da soli spazi; gli eventuali spazi iniziali e finali sono rimossi (trimming) prima della validazione. | **Alta** |
| **RD-04** | Validazione dati | La `capienza` di un'aula deve essere un numero intero maggiore di zero. | **Alta** |
| **RD-05** | Validazione dati | Il `piano` di un'aula deve essere un numero intero (sono ammessi anche valori negativi per i piani interrati). | **Media** |
| **RD-06** | Validazione dati | La capienza minima usata come criterio di ricerca anagrafico (`RF-AUL-06`) deve essere un numero intero maggiore o uguale a zero; quella usata nella ricerca disponibilità (`RF-PRE-01`) deve essere un numero intero strettamente positivo (`> 0`). | **Media** |
| **RD-07** | Validazione dati | L'`email` istituzionale del docente, previo trimming e conversione in minuscolo, deve avere il formato `<xxx>@<dominio>`, priva di spazi bianchi interni, con esattamente un carattere `@`, una `<xxx>` non vuota (almeno un carattere) e `<dominio>` pari a `unisa.it` oppure `<sottodominio>.unisa.it` con `<sottodominio>` non vuoto e privo di punti iniziali, finali o consecutivi (es. `docenti.unisa.it`). | **Alta**|
| **RD-08** | Integrità e unicità | L'`email` del docente deve essere unica nell'archivio attivo (confronto case insensitive). | **Alta** |
| **RD-09** | Validazione dati | Gli attributi `nome` e `cognome` del docente non possono essere nulli, vuoti o composti da soli spazi. Eventuali spazi iniziali e finali sono rimossi (trimming) prima della validazione. | **Alta** |
| **RD-10** | Validazione dati | Il `tipoAttivita` di una prenotazione deve appartenere all'elenco predefinito definito in `A08`. | **Alta** |
| **RD-11** | Validazione dati | La `denominazione` di una prenotazione non può essere nulla, vuota o composta da soli spazi; gli eventuali spazi iniziali e finali sono rimossi (trimming) prima della validazione. | **Alta** |
| **RD-12** | Validazione temporale | In ogni intervallo temporale richiesto (`UC-09`, `UC-10`, `UC-11`), `oraInizio` deve essere strettamente precedente a `oraFine`. | **Alta** |
| **RD-13** | Validazione temporale | Al momento dell'inserimento di una prenotazione (`UC-10`, `UC-11`) la `data` non può essere precedente alla data attuale di sistema e se coincide con la data attuale, `oraInizio` non può essere precedente all'ora corrente (`oraInizio` uguale all'ora corrente è ammessa; `A07`). | **Alta** |
| **RD-14** | Validazione ricorrenza | Nelle prenotazioni ricorrenti, la `dataFineRicorrenza` deve essere maggiore o uguale alla `data` della prima occorrenza e non superiore a 1 anno dalla `data` iniziale (`A04`). | **Alta** |
| **RD-15** | Validazione temporale | In ogni intervallo temporale richiesto (`UC-09`, `UC-10`, `UC-11`), `oraInizio` e `oraFine` devono essere orari validi della giornata solare (`00:00`–`23:59`; `A03`). | **Alta**|

---

### 2.4 Requisiti dell'Interfaccia Utente

| Codice | Categoria | Descrizione del Requisito | Priorità | Criterio di Verifica |
| :--- | :--- | :--- | :---: | :--- |
| **IU-01** | Schema navigazione | L'interfaccia grafica deve rendere facilmente raggiungibili dall'operatore le sezioni di gestione delle prenotazioni, ricerca delle disponibilità, gestione delle aule e dei docenti. | **Alta**  | Dalla schermata principale ognuna delle 4 sezioni si raggiunge con un solo click. |
| **IU-02** | Visualizzazione | Gli elenchi di aule, docenti e prenotazioni devono essere presentati in forma tabellare con titoli per ciascun attributo. Nella tabella prenotazioni, l'eventuale appartenenza a una serie ricorrente è indicata tramite una colonna di tipologia (*Singola* / *Ricorrente*), senza esporre identificativi interni. | **Alta**| Per ciascuna delle 3 tabelle tutti i campi di dominio hanno una colonna con intestazione e la colonna tipologia distingue prenotazioni singole e ricorrenti. |
| **IU-03** | Feedback validazione | Ogni operazione non valida deve mostrare un alert che indica chiaramente il campo/vincolo violato senza causare chiusure anomale dell'app. | **Alta** | Per ogni flusso alternativo di `UC-01`…`UC-11` si provoca l'errore e si verifica che compaia l'alert e che l'applicazione resti operativa. |
| **IU-04** | Feedback conflitti | In caso di conflitto su una prenotazione singola o ricorrente, l'alert di errore deve riportare per ogni prenotazione in conflitto, data, fascia oraria, aula, docente e denominazione. | **Alta** | Se si provoca un conflitto su prenotazione singola e su serie ricorrente (`UC-10`, `UC-11`), l'alert riporta tutti i 5 campi per ciascuna occorrenza in conflitto. |
| **IU-05** | Conferma azioni critiche | Prima di eseguire qualsiasi operazione di cancellazione, l'interfaccia deve richiedere conferma all'operatore per una questione di sicurezza aggiuntiva. | **Media** | Per ciascuno dei 4 tipi di cancellazione (aula, docente, prenotazione singola, occorrenze di serie) compare la richiesta di conferma e la scelta *Annulla* lascia intatto l'archivio. |
| **IU-06** | Integrità selezione | Nei moduli di inserimento delle prenotazioni, l'interfaccia deve consentire la selezione di aule e docenti esclusivamente tra quelli attualmente registrati in archivio (disabilitando o bloccando con avviso l'inserimento se l'anagrafica aule o docenti è vuota). Nei moduli di filtraggio consente di selezionare tra le entità attive o presenti nello storico. Data e ora vanno impostate tramite appositi selettori per ridurre al minimo gli errori umani di digitazione. | **Media** | Nei moduli di inserimento non deve essere possibile digitare un'aula o un docente non registrato. Data e ora si impostano solo tramite selettori dedicati. |
| **IU-07** | Annullamento operazione | L'interfaccia grafica deve mettere a disposizione un comando dedicato e riconoscibile per annullare l'ultima operazione eseguita sull'archivio, abilitato solo nel caso in cui sia disponibile un'operazione annullabile. | **Media** | Il comando è disabilitato all'avvio e dopo un annullamento, ed è abilitato dopo ogni operazione di modifica dell'archivio. |

---

## 3. Requisiti non funzionali e vincoli

### 3.1 Requisiti Non Funzionali

| Codice | Categoria | Descrizione del Requisito | Priorità | Criterio di Verifica |
| :--- | :--- | :--- | :---: | :--- |
| **RNF-01** | Persistenza e codifica | Il sistema di lettura e scrittura su file locale deve utilizzare la codifica **UTF-8** e inizializzare un archivio vuoto nel caso in cui il file non esiste al primo avvio. | **Alta** | Test automatizzati su file assente e su salvataggio/caricamento di attributi di prova. |
| **RNF-02** | Tolleranza falle I/O | In caso di file esistente ma corrotto all'avvio, il sistema deve segnalare l'anomalia e deve preservare il suo contenuto rinominandolo con suffisso `_corrotto_` secondo `A10` (semplicemente rinominarlo rendendolo un file di backup non caricato più in automatico). In caso di altri errori di I/O deve segnalare l'anomalia senza alterare né sovrascrivere il file presente su disco. | **Alta**| Test automatizzati con simulazione di file corrotto (verifica di rinomina in `_corrotto_<timestamp>` senza sovrascrittura). |
| **RNF-03** | Manutenibilità | Il sistema deve isolare il modello, la logica e la persistenza dal motore grafico, evitando qualsiasi dipendenza dalle librerie della UI. | **Alta** | Ispezione del codice sorgente -> assenza di import di librerie grafiche (JavaFX) nei package di modello, logica e persistenza. |
| **RNF-04** | Testabilità | Tutte le classi contenenti logica, validazione, ricerca e persistenza devono essere verificabili con test automatizzati senza avviare l'interfaccia grafica. | **Alta**| Build con esito positivo tramite Maven con il comando `mvn test` da terminale. |
| **RNF-05** | Prestazioni | Le operazioni di ricerca disponibilità, filtraggio e verifica dei conflitti su un archivio di circa 100 aule, 500 docenti e 20.000 prenotazioni devono completarsi in meno di 1sec su un computer desktop base (processore dual-core o superiore, almeno 4 GB di RAM). | **Media** | Test automatizzato JUnit su un archivio di prova. Ogni operazione deve richiedere meno di 1sec. |
| **RNF-06** | Portabilità | L'applicazione deve essere compilabile ed eseguibile senza modifiche al codice sorgente sui principali sistemi operativi (Windows, Linux e macOS) dotati di JRE versione 17 o superiore. | **Media** | Compilazione (`mvn package`), esecuzione dei test (`mvn test`) e avvio dell'applicazione su un ambiente per ciascuna delle tre famiglie (Windows, Linux e macOS). |

### 3.2 Vincoli di Progetto e Tecnologici
*(Per specifica di progetto imposta, tutti questi vincoli hanno priorità **Massima**.)*

| Codice | Categoria | Descrizione del Vincolo | Priorità| Criterio di Verifica |
| :--- | :--- | :--- | :---: | :--- |
| **VIN-01** | Linguaggio | L'applicazione deve essere sviluppata in linguaggio **Java**. | **Massima** | Verifica della configurazione del compilatore nel file `pom.xml` e dei sorgenti `.java`. |
| **VIN-02** | Motore GUI | L'interfaccia grafica desktop deve essere realizzata utilizzando **JavaFX**. | **Massima**  | Verifica delle dipendenze JavaFX nel `pom.xml` e delle classi della parte grafica. |
| **VIN-03** | Build Automation | La struttura del progetto, le dipendenze e la compilazione devono essere gestite tramite **Apache Maven**. | **Massima** | Compilazione pulita tramite comando `mvn clean compile`. |
| **VIN-04** | Testing | I test unitari automatizzati devono essere implementati con **JUnit** ed essere eseguibili da terminale tramite comando `mvn test`. | **Massima**| Esecuzione del comando `mvn test` con generazione di report. |
| **VIN-05** | Persistenza dati | La memorizzazione permanente dei dati deve avvenire esclusivamente su **file locale**. | **Massima** | Verifica della creazione e operatività del file locale. |
| **VIN-06** | Documentazione | Tutte le classi e i metodi pubblici devono essere documentati mediante commenti strutturati **Doxygen**. | **Massima** | Generazione della documentazione con `doxygen` senza avvisi su classi o metodi pubblici non documentati. |
| **VIN-07** | Controllo versione | Il codice sorgente e la documentazione del progetto devono essere hostati su un repository pubblico **GitHub** gestito da ogni membro tramite **Git**. | **Massima** | Repository remoto pubblico attivo su GitHub con documentazioni. |

---

## 4. Casi d'uso

### 4.1 Diagramma dei Casi d'Uso

```mermaid
flowchart LR
    Attore(["Addetto di segreteria"])

    subgraph DIEMSlot ["Sistema DIEMSlot"]
        direction TB
        subgraph AreaArchivio ["Gestione Archivio"]
            UC15(["UC-15: Annullamento ultima operazione"])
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
            UC13(["UC-13: Cancellazione prenotazione singola"])
            UC14(["UC-14: Cancellazione occorrenze serie ricorrente"])
            UC16(["UC-16: Verifica assenza sovrapposizioni"])
        end
    end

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
    Attore --> UC14

    UC10 -.->|"include"| UC16
    UC11 -.->|"include"| UC16
```

---

### 4.2 Dettaglio dei Casi d'Uso

#### UC-01: Inserimento di una nuova aula
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-AUL-01`, `RD-01`, `RD-02`, `RD-03`, `RD-04`, `RD-05`, `IU-03` |
| **Precondizioni** | L'applicazione è avviata e l'operatore si trova nella sezione *Gestione Aule*. |
| **Postcondizioni** | La nuova aula è stata registrata in archivio e salvata sul file locale. |
| **Flusso principale** | 1. L'operatore avvia l'inserimento di una nuova aula.<br>2. L'operatore inserisce `codice`, `nome`, `edificio`, `piano` e `capienza`.<br>3. L'operatore conferma l'operazione.<br>4. Il sistema normalizza i campi di testo, valida i dati inseriti e verifica che il codice non sia già presente.<br>5. Il sistema aggiunge l'aula all'archivio, salva su file e aggiorna la tabella a schermo.|
| **Flussi alternativi** | **4a. Campi vuoti o non validi** (es. capienza <= 0 o testo composto da soli spazi): il sistema segnala il vincolo violato (`IU-03`) e annulla l'inserimento.<br>**4b. Codice aula duplicato**: il sistema segnala che esiste già un'aula con lo stesso codice (`IU-03`) e blocca l'inserimento. |

---

#### UC-02: Modifica dati aula
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-AUL-02`, `RD-03`, `RD-04`, `RD-05`, `IU-03`, `A01` |
| **Precondizioni** | Esiste almeno un'aula in archivio e l'operatore l'ha selezionata nella sezione *Gestione Aule*. |
| **Postcondizioni** | I dati dell'aula selezionata vengono aggiornati in archivio e salvati su file. |
| **Flusso principale** | 1. L'operatore seleziona un'aula dall'elenco e attiva la modalità di modifica.<br>2. Il sistema mostra i dati correnti dell'aula mantenendo il `codice` non modificabile.<br>3. L'operatore modifica uno o più campi consentiti (`nome`, `edificio`, `piano`, `capienza`) e conferma.<br>4. Il sistema normalizza i campi testuali, valida i nuovi valori, aggiorna l'aula, salva su file e aggiorna la vista. |
| **Flussi alternativi** | **4a. Valori non validi** (es. capienza <= 0 o campo obbligatorio svuotato): il sistema segnala il vincolo violato (`IU-03`) e mantiene i dati precedenti. |

---

#### UC-03: Cancellazione di un'aula
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-AUL-03`, `IU-03`, `IU-05`, `A02` |
| **Precondizioni** | Esiste almeno un'aula in archivio e l'operatore ha selezionato quella da eliminare. |
| **Postcondizioni** | L'aula selezionata è rimossa dall'archivio e il file locale è stato aggiornato. |
| **Flusso principale** | 1. L'operatore seleziona un'aula e richiede la cancellazione.<br>2. Il sistema verifica che l'aula non sia associata ad alcuna prenotazione attiva in archivio (`A02`).<br>3. Il sistema chiede conferma (`IU-05`).<br>4. L'operatore conferma. Il sistema rimuove l'aula, aggiorna il file locale e aggiorna la vista a schermo. |
| **Flussi alternativi** | **2a. Aula associata a prenotazioni attive**: il sistema blocca la cancellazione e avvisa l'operatore che l'aula ha prenotazioni attive in archivio (`IU-03`).<br>**4a. L'operatore annulla la conferma**: l'operazione è interrotta senza modifiche. |

---

#### UC-04: Visualizzazione e ricerca aule
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-AUL-04`, `RF-AUL-05`, `RF-AUL-06`, `RF-AUL-07`, `RD-06`, `IU-02`, `IU-03` |
| **Precondizioni** | L'applicazione è avviata. |
| **Postcondizioni** | L'elenco completo o filtrato delle aule è visualizzato nella tabella. |
| **Flusso principale** | 1. L'operatore accede alla sezione *Gestione Aule*.<br>2. Il sistema mostra la tabella con tutte le aule presenti in archivio.<br>3. L'operatore inserisce uno o più criteri di ricerca (per `codice`, per `nome` e/o soglia di `capienza` minima).<br>4. Il sistema filtra le aule che soddisfano contemporaneamente tutti i criteri scelti e le mostra in tabella. |
| **Flussi alternativi** | **3a. Capienza minima non valida** (non intera o negativa): il sistema segnala il vincolo violato (`IU-03`) e non aggiorna la tabella.<br>**4a. Nessuna aula corrisponde ai criteri**: il sistema mostra la tabella vuota. |

---

#### UC-05: Inserimento di un nuovo docente
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-DOC-01`, `RD-07`, `RD-08`, `RD-09`, `IU-03` |
| **Precondizioni** | L'operatore si trova nella sezione *Gestione Docenti*. |
| **Postcondizioni** | Il nuovo docente è registrato in archivio e salvato sul file locale. |
| **Flusso principale** | 1. L'operatore avvia l'inserimento di un nuovo docente.<br>2. L'operatore inserisce `email`, `nome` e `cognome` e conferma.<br>3. Il sistema normalizza i campi, verifica la validità sintattica e che la mail sia unica, oltre all'obbligatorietà dei campi.<br>4. Il sistema salva il docente in archivio, aggiorna il file e aggiorna la tabella. |
| **Flussi alternativi** | **3a. Indirizzo e-mail non valido o campi vuoti**: il sistema segnala il vincolo violato (`IU-03`).<br>**3b. E-mail già presente**: il sistema segnala la duplicazione (`IU-03`) e blocca l'inserimento. |

---

#### UC-06: Modifica dati docente
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-DOC-02`, `RD-09`, `IU-03`, `A01` |
| **Precondizioni** | Esiste almeno un docente in archivio e l'operatore lo ha selezionato. |
| **Postcondizioni** | I dati anagrafici del docente sono aggiornati in archivio e salvati su file. |
| **Flusso principale** | 1. L'operatore seleziona un docente e avvia la modifica.<br>2. Il sistema mostra i dati correnti mantenendo l'`email` non modificabile.<br>3. L'operatore aggiorna `nome` e/o `cognome` e conferma.<br>4. Il sistema normalizza e valida i campi, aggiorna il docente, salva su file e aggiorna la tabella. |
| **Flussi alternativi** | **4a. Campi lasciati vuoti**: il sistema segnala la violazione (`IU-03`) e mantiene i dati precedenti. |

---

#### UC-07: Cancellazione di un docente
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-DOC-03`, `IU-03`, `IU-05`, `A02` |
| **Precondizioni** | Esiste almeno un docente in archivio e l'operatore lo ha selezionato. |
| **Postcondizioni** | Il docente selezionato è rimosso dall'archivio e dal file locale. |
| **Flusso principale** | 1. L'operatore seleziona un docente e richiede la cancellazione.<br>2. Il sistema verifica che il docente non sia associato a nessuna prenotazione attiva in archivio (`A02`).<br>3. Il sistema richiede conferma all'operatore (`IU-05`).<br>4. L'operatore conferma; il sistema rimuove il docente, salva su file e aggiorna la tabella. |
| **Flussi alternativi** | **2a. Docente associato a prenotazioni attive**: il sistema impedisce l'eliminazione e avvisa l'operatore (`IU-03`).<br>**4a. Annullamento della conferma**: nessuna modifica viene applicata. |

---

#### UC-08: Visualizzazione e ricerca docenti
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-DOC-04`, `RF-DOC-05`, `IU-02` |
| **Precondizioni** | L'applicazione è avviata. |
| **Postcondizioni** | L'elenco dei docenti è visualizzato, eventualmente filtrato. |
| **Flusso principale** | 1. L'operatore accede alla sezione *Gestione Docenti*.<br>2. Il sistema mostra tutti i docenti registrati in archivio.<br>3. L'operatore inserisce una chiave di ricerca.<br>4. Il sistema visualizza i docenti il cui `nome`, il cui `cognome` oppure la cui `email` contiene la chiave (sottostringa, insensibile alle maiuscole/minuscole). |
| **Flussi alternativi** | **4a. Nessun risultato**: il sistema mostra la tabella vuota. |

---

#### UC-09: Ricerca aule disponibili
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-01`, `RD-06`, `RD-12`, `RD-15`, `IU-02`, `IU-03`, `A03` |
| **Precondizioni** | L'applicazione è avviata. |
| **Postcondizioni** | Viene mostrato l'elenco delle aule libere nell'intervallo temporale richiesto. |
| **Flusso principale** | 1. L'operatore seleziona una `data`, un'`oraInizio` e un'`oraFine` (e opzionalmente una capienza minima).<br>2. L'operatore avvia la ricerca delle disponibilità.<br>3. Il sistema verifica la validità dell'intervallo e della capienza minima.<br>4. Il sistema individua tutte le aule senza sovrapposizioni nella data e fascia oraria indicate e le mostra in tabella. |
| **Flussi alternativi** | **3a. Intervallo orario non valido** (`oraInizio >= oraFine`) **o capienza minima non valida** (`<= 0`): il sistema segnala il vincolo violato (`IU-03`).<br>**4a. Nessuna aula censita o tutte le aule risultano occupate**: il sistema mostra la tabella vuota. |

---

#### UC-10: Inserimento di una prenotazione singola
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-02`, `RD-10`, `RD-11`, `RD-12`, `RD-13`, `RD-15`, `IU-03`, `IU-04`, `IU-06`, `A07`, `A08` |
| **Precondizioni** | L'applicazione è avviata (per completare l'inserimento devono esistere almeno un'aula e almeno un docente in archivio). |
| **Postcondizioni** | La prenotazione singola è aggiunta all'archivio e salvata su file. |
| **Flusso principale** | 1. L'operatore avvia l'inserimento di una prenotazione in modalità *Singola*.<br>2. L'operatore seleziona `aula` e `docente` tra quelli censiti, imposta `tipoAttivita`, `denominazione`, `data`, `oraInizio` e `oraFine`.<br>3. L'operatore conferma.<br>4. Il sistema normalizza e valida i dati ed esegue il caso d'uso incluso `UC-16` (*Verifica assenza sovrapposizioni*).<br>5. Il sistema registra la prenotazione, salva su file e aggiorna l'elenco prenotazioni. |
| **Flussi alternativi** | **1a. Archivio privo di aule o docenti**: il comando di inserimento risulta disabilitato oppure il sistema avvisa che occorre registrare prima almeno un'aula e un docente (`IU-06`).<br>**4a. Dati mancanti, data/ora nel passato oppure `oraInizio >= oraFine`**: il sistema blocca l'operazione segnalando la violazione (`IU-03`).<br>**4b. Conflitto rilevato (`UC-16`)**: il sistema blocca l'inserimento segnalando le prenotazioni esistenti in conflitto (`IU-04`). |

---

#### UC-11: Inserimento di una prenotazione ricorrente settimanale
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-03`, `RD-10`, `RD-11`, `RD-12`, `RD-13`, `RD-14`, `RD-15`, `IU-03`, `IU-04`, `IU-06`, `A04`, `A05`, `A07`, `A08` |
| **Precondizioni** | L'applicazione è avviata (per completare l'inserimento devono esistere almeno un'aula e almeno un docente in archivio). |
| **Postcondizioni** | Tutte le occorrenze settimanali generate sono registrate in archivio con uno stesso identificativo di serie e salvate su file. |
| **Flusso principale** | 1. L'operatore avvia l'inserimento di una prenotazione selezionando la modalità *Ricorrente settimanale*.<br>2. L'operatore seleziona `aula` e `docente` tra quelli registrati, inserisce `tipoAttivita`, `denominazione`, `data` di inizio, `dataFineRicorrenza`, `oraInizio` e `oraFine`.<br>3. Il sistema genera l'elenco delle date a cadenza settimanale da `data` a `dataFineRicorrenza` inclusa.<br>4. Il sistema normalizza e valida i dati ed esegue il caso d'uso incluso `UC-16` (*Verifica assenza sovrapposizioni*) per **ciascuna** occorrenza generata.<br>5. Se tutte le occorrenze sono valide, il sistema assegna un `idSerie` univoco, le registra in blocco nell'archivio, salva su file e aggiorna la vista. |
| **Flussi alternativi** | **1a. Archivio privo di aule o docenti**: il comando di inserimento risulta disabilitato oppure il sistema avvisa che occorre registrare prima almeno un'aula e un docente (`IU-06`).<br>**3a. `dataFineRicorrenza < data` oppure durata della serie superiore a 1 anno**: il sistema segnala l'errore sull'intervallo (`IU-03`).<br>**4a. Dati mancanti, data/ora nel passato oppure `oraInizio >= oraFine`**: il sistema blocca l'operazione segnalando la violazione (`IU-03`).<br>**4b. Conflitto su una o più occorrenze (`UC-16`)**: il sistema rifiuta atomicamente l'intera serie e segnala le occorrenze e le prenotazioni esistenti in conflitto (`IU-04`). |

---

#### UC-12: Visualizzazione e filtraggio prenotazioni
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-07`, `RF-PRE-08`, `IU-02`, `IU-06`, `A09` |
| **Precondizioni** | L'applicazione è avviata. |
| **Postcondizioni** | Le prenotazioni sono mostrate in ordine cronologico, eventualmente filtrate per aula, docente e/o data. |
| **Flusso principale** | 1. L'operatore accede alla sezione *Prenotazioni*.<br>2. Il sistema visualizza tutte le prenotazioni ordinate per `data`, `oraInizio`, `oraFine` e codice dell'aula.<br>3. L'operatore applica uno o più filtri (aula, docente e/o data).<br>4. Il sistema aggiorna la tabella mostrando le sole prenotazioni che soddisfano tutti i filtri impostati, mantenendo l'ordine cronologico. |
| **Flussi alternativi** | **3a. Rimozione filtri**: l'operatore azzera i filtri e torna a visualizzare l'intero elenco delle prenotazioni.<br>**4a. Nessuna prenotazione corrisponde ai filtri**: il sistema mostra la tabella vuota. |

---

#### UC-13: Cancellazione di una prenotazione singola
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-09`, `IU-05` |
| **Precondizioni** | Esiste almeno una prenotazione singola (non appartenente a una serie) in archivio e l'operatore l'ha selezionata nella tabella. |
| **Postcondizioni** | La prenotazione selezionata è rimossa dall'archivio e dal file locale. |
| **Flusso principale** | 1. L'operatore seleziona una prenotazione singola dall'elenco e richiede la cancellazione.<br>2. Il sistema richiede conferma esplicita all'operatore (`IU-05`).<br>3. L'operatore conferma; il sistema rimuove la prenotazione selezionata, salva su file e aggiorna la tabella. |
| **Flussi alternativi** | **3a. Annullamento dell'operazione**: il sistema interrompe la cancellazione senza modificare l'archivio. |

*Nota:* se l'operatore seleziona una prenotazione che appartiene a una serie, la cancellazione è gestita da `UC-14`.

---

#### UC-14: Cancellazione di occorrenze di una serie ricorrente
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-PRE-10`, `RF-PRE-11`, `IU-05`, `A06` |
| **Precondizioni** | Esiste almeno una prenotazione appartenente a una serie ricorrente in archivio e l'operatore l'ha selezionata nella tabella. |
| **Postcondizioni** | La sola occorrenza selezionata oppure l'occorrenza selezionata e tutte le successive della stessa serie sono rimosse dall'archivio e dal file locale. |
| **Flusso principale** | 1. L'operatore seleziona un'occorrenza appartenente a una serie ricorrente e richiede la cancellazione.<br>2. Il sistema chiede all'operatore (`IU-05`) se intende eliminare:<br>   - *solo l'occorrenza selezionata*; oppure<br>   - *l'occorrenza selezionata e tutte le occorrenze successive della serie* (selezionando la prima occorrenza si elimina l'intera serie).<br>3. L'operatore effettua la scelta e conferma; il sistema rimuove le occorrenze interessate, salva su file e aggiorna la tabella. |
| **Flussi alternativi** | **3a. Annullamento dell'operazione**: il sistema interrompe la cancellazione senza eliminare alcuna occorrenza. |

---

#### UC-15: Annullamento dell'ultima operazione
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | Addetto di segreteria |
| **Requisiti correlati** | `RF-ARC-01`, `RF-ARC-02`, `IU-07`, `A05` |
| **Precondizioni** | L'operatore ha effettuato almeno un'operazione di modifica dell'archivio (inserimento singolo o ricorrente, modifica o cancellazione) nella sessione corrente e non l'ha ancora annullata. |
| **Postcondizioni** | L'archivio in memoria e il file locale sono ripristinati allo stato immediatamente precedente all'ultima operazione eseguita; il comando di annullamento viene disabilitato. |
| **Flusso principale** | 1. L'operatore attiva il comando dedicato all'annullamento dell'ultima operazione.<br>2. Il sistema ripristina lo stato dell'archivio (aule, docenti e prenotazioni) immediatamente precedente all'ultima modifica eseguita, comprese tutte le occorrenze coinvolte se l'operazione riguardava una serie.<br>3. Il sistema aggiorna automaticamente il file di archivio locale, aggiorna la tabella a schermo e disabilita il comando fino alla prossima modifica. |
| **Flussi alternativi** | **1a. Nessuna operazione annullabile disponibile** (all'avvio o subito dopo aver già eseguito un annullamento): il comando risulta disabilitato e non produce alcun effetto. |

---

#### UC-16: Verifica assenza sovrapposizioni *(Caso d'uso incluso)*
| Campo | Descrizione |
| :--- | :--- |
| **Attore** | — *(Caso d'uso incluso da `UC-10` e `UC-11`; non attivabile direttamente dall'operatore)* |
| **Requisiti correlati** | `RF-PRE-04`, `RF-PRE-05`, `RF-PRE-06`, `IU-04`, `A03`, `A05` |
| **Precondizioni** | È stato definito un insieme di una o più occorrenze candidate con `aula`, `docente`, `data`, `oraInizio` e `oraFine` validi. |
| **Postcondizioni** | Il sistema conferma l'assenza di conflitti oppure restituisce il dettaglio delle prenotazioni sovrapposte. |
| **Flusso principale** | 1. Per ciascuna occorrenza candidata, il sistema confronta l'intervallo [`oraInizio`, `oraFine`) nella `data` indicata con tutte le prenotazioni esistenti in archivio.<br>2. Il sistema verifica che non esistano prenotazioni sovrapposte con la stessa `aula` oppure con lo stesso `docente` (`RF-PRE-04`).<br>3. Se nessuna occorrenza presenta conflitti, la verifica termina con esito positivo. |
| **Flussi alternativi** | **2a. Rilevata sovrapposizione su aula o docente**: il sistema rifiuta l'inserimento lasciando invariato l'archivio (`RF-PRE-05`) e restituisce le prenotazioni esistenti in conflitto, con la data dell'occorrenza interessata (`RF-PRE-06`, `IU-04`). |

---

## 5. Matrice di tracciabilità

> **Nota metodologica:** la tabella collega assunzioni (`A*`), requisiti (`RF-*`, `RD-*`, `IU-*`, `RNF-*`), vincoli (`VIN-*`) e casi d'uso (`UC-*`) ai componenti software implementati nel package `it.unisa.diemslot` e ai rispettivi casi di test JUnit. I requisiti di interfaccia (`IU-*`) sono verificati manualmente secondo il relativo criterio di verifica.

| Codice | Categoria | Priorità | Fonte | Casi d'Uso Correlati | Componenti (Package / Classe / Metodo) | Casi di Test JUnit / Verifica |
| :--- | :--- | :---: | :---: | :--- | :--- | :--- |
| **A01** | Assunzione (Anagrafiche) | **Media** | Scelta di gruppo | `UC-02`, `UC-06` | `model.Aula#conDati`, `model.Docente#conNome` | `TestArchivio#modificaAula_codiceInvariato`, `TestArchivio#modificaDocente_emailInvariata` |
| **A02** | Assunzione (Integrità) | **Alta** | Scelta di gruppo | `UC-03`, `UC-07` | `service.GestoreArchivio#haPrenotazioniAttiveAula`, `service.GestoreArchivio#haPrenotazioniAttiveDocente` | `TestArchivio#rimuoviAula_conPrenotazioniAttive_rifiutata`, `TestArchivio#rimuoviAula_soloPrenotazioniPassate_ok`, `TestArchivio#rimuoviDocente_conPrenotazioniAttive_rifiutata`, `TestArchivio#rimuoviDocente_soloPrenotazioniPassate_ok` |
| **A03** | Assunzione (Temporale) | **Alta** | Scelta di gruppo | `UC-09`, `UC-16` | `model.Prenotazione#siSovrappone`, `model.Prenotazione#siSovrapponeA` | `TestPrenotazione#sovrapposizione_casiLimite`, `TestPrenotazione#adiacenti_nonInConflitto` |
| **A04** | Assunzione (Ricorrenza) | **Alta** | Scelta di gruppo | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestArchivio#serieSettimanale_generaOccorrenzeAttese` |
| **A05** | Assunzione (Integrità Serie) | **Alta** | Scelta di gruppo | `UC-11`, `UC-15`, `UC-16` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente`, `service.GestoreArchivio#annullaUltimaOperazione` | `TestArchivio#serieConConflitto_rifiutataAtomicamente`, `TestArchivio#undoSerie_ripristinaTutteLeOccorrenze` |
| **A06** | Assunzione (Cancellazione Serie) | **Alta** | Scelta di gruppo | `UC-14` | `service.GestoreArchivio#cancellaSerieDa`, `model.Prenotazione#appartieneASerie` | `TestArchivio#cancellaSerie_daOccorrenzaSelezionata` |
| **A07** | Assunzione (Temporale) | **Alta** | Scelta di gruppo | `UC-10`, `UC-11` | `service.GestoreArchivio#validaDataOraFutura`, `persistence.FileArchivioRepository#carica` | `TestPrenotazione#inserimentoNelPassato_rifiutato`, `TestPersistenza#caricaPrenotazioniStoriche_ok` |
| **A08** | Assunzione (Dominio) | **Media** | Scelta di gruppo | `UC-10`, `UC-11` | `model.TipoAttivita` | `TestPrenotazione#tipoAttivita_soloValoriAmmessi` |
| **A09** | Assunzione (Ricerca e Filtri) | **Media** | Scelta di gruppo | `UC-12` | `service.GestoreArchivio#elencaPrenotazioni` | `TestArchivio#filtraPrenotazioni_dataEsatta` |
| **A10** | Assunzione (Persistenza) | **Alta** | Scelta di gruppo | — *(Trasversale: avvio)* | `persistence.FileArchivioRepository#carica`, `persistence.FileArchivioRepository#rinominaFileCorrotto`, `service.GestoreArchivio#inizializza` | `TestPersistenza#fileCorrotto_nonSovrascritto`, `TestPersistenza#fileCorrotto_rinominatoConTimestamp` |
| **RF-AUL-01** | Gestione Aule | **Alta** | Specifica | `UC-01` | `service.GestoreArchivio#inserisciAula`, `model.Archivio#aggiungiAula` | `TestArchivio#inserisciAula_ok`, `TestArchivio#inserisciAula_codiceDuplicato` |
| **RF-AUL-02** | Gestione Aule | **Media** | Specifica | `UC-02` | `service.GestoreArchivio#modificaAula`, `model.Archivio#sostituisciAula` | `TestArchivio#modificaAula_ok` |
| **RF-AUL-03** | Gestione Aule | **Alta** | Specifica | `UC-03` | `service.GestoreArchivio#rimuoviAula`, `model.Archivio#rimuoviAula` | `TestArchivio#rimuoviAula_ok` |
| **RF-AUL-04** | Gestione Aule | **Alta** | Specifica | `UC-04` | `model.Archivio#getAule`, `service.GestoreArchivio#cercaAule` | `TestArchivio#elencoAule_completo` |
| **RF-AUL-05** | Gestione Aule | **Media** | Specifica | `UC-04` | `service.GestoreArchivio#cercaAule` | `TestArchivio#cercaAule_sottostringaCodice`, `TestArchivio#cercaAule_sottostringaNome_caseInsensitive` |
| **RF-AUL-06** | Gestione Aule | **Media** | Specifica | `UC-04` | `service.GestoreArchivio#cercaAule` | `TestArchivio#cercaAule_capienzaMinima` |
| **RF-AUL-07** | Gestione Aule | **Media** | Specifica | `UC-04` | `service.GestoreArchivio#cercaAule` | `TestArchivio#cercaAule_criteriCombinatiAND` |
| **RF-DOC-01** | Gestione Docenti | **Alta** | Specifica | `UC-05` | `service.GestoreArchivio#inserisciDocente`, `model.Archivio#aggiungiDocente` | `TestArchivio#inserisciDocente_ok`, `TestArchivio#inserisciDocente_emailDuplicata` |
| **RF-DOC-02** | Gestione Docenti | **Media** | Specifica | `UC-06` | `service.GestoreArchivio#modificaDocente`, `model.Archivio#sostituisciDocente` | `TestArchivio#modificaDocente_ok` |
| **RF-DOC-03** | Gestione Docenti | **Alta** | Specifica | `UC-07` | `service.GestoreArchivio#rimuoviDocente`, `model.Archivio#rimuoviDocente` | `TestArchivio#rimuoviDocente_ok` |
| **RF-DOC-04** | Gestione Docenti | **Alta** | Specifica | `UC-08` | `model.Archivio#getDocenti`, `service.GestoreArchivio#cercaDocenti` | `TestArchivio#elencoDocenti_completo` |
| **RF-DOC-05** | Gestione Docenti | **Media** | Specifica | `UC-08` | `service.GestoreArchivio#cercaDocenti` | `TestArchivio#cercaDocenti_perNome`, `TestArchivio#cercaDocenti_perCognome`, `TestArchivio#cercaDocenti_perEmail` |
| **RF-PRE-01** | Gestione Prenotazioni | **Alta** | Specifica | `UC-09` | `service.GestoreArchivio#cercaAuleDisponibili` | `TestArchivio#auleLibere_fasciaOraria`, `TestArchivio#auleLibere_conCapienzaMinima` |
| **RF-PRE-02** | Gestione Prenotazioni | **Alta** | Specifica | `UC-10` | `service.GestoreArchivio#inserisciPrenotazione`, `model.Archivio#aggiungiPrenotazioni` | `TestArchivio#inserisciPrenotazioneSingola_ok` |
| **RF-PRE-03** | Gestione Prenotazioni | **Alta** | Specifica | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestArchivio#inserisciPrenotazioneRicorrente_ok` |
| **RF-PRE-04** | Gestione Prenotazioni | **Alta** | Specifica | `UC-16` | `service.VerificatoreConflitti#trovaConflitti` | `TestArchivio#conflittoAula_rilevato`, `TestArchivio#conflittoDocente_rilevato` |
| **RF-PRE-05** | Gestione Prenotazioni | **Alta** | Specifica | `UC-16` | `service.GestoreArchivio#inserisciPrenotazione`, `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestArchivio#conflitto_archivioInvariato` |
| **RF-PRE-06** | Gestione Prenotazioni | **Alta** | Scelta di gruppo | `UC-16` | `exception.ConflittoPrenotazioneException`, `model.ConflittoPrenotazione` | `TestArchivio#conflitto_restituisceTutteLePrenotazioniInConflitto` |
| **RF-PRE-07** | Gestione Prenotazioni | **Alta** | Specifica | `UC-12` | `model.Prenotazione#compareTo`, `model.Archivio#getPrenotazioni` | `TestArchivio#elencoPrenotazioni_ordineCronologico` |
| **RF-PRE-08** | Gestione Prenotazioni | **Media** | Specifica | `UC-12` | `service.GestoreArchivio#elencaPrenotazioni` | `TestArchivio#filtraPrenotazioni_perAula`, `TestArchivio#filtraPrenotazioni_perDocente`, `TestArchivio#filtraPrenotazioni_perData`, `TestArchivio#filtraPrenotazioni_filtriCombinatiAND` |
| **RF-PRE-09** | Gestione Prenotazioni | **Alta** | Specifica | `UC-13` | `service.GestoreArchivio#cancellaPrenotazione`, `model.Archivio#rimuoviPrenotazioni` | `TestArchivio#cancellaPrenotazioneSingola_ok` |
| **RF-PRE-10** | Gestione Prenotazioni | **Alta** | Specifica | `UC-14` | `service.GestoreArchivio#cancellaPrenotazione` | `TestArchivio#cancellaSoloOccorrenza_ok` |
| **RF-PRE-11** | Gestione Prenotazioni | **Alta** | Specifica | `UC-14` | `service.GestoreArchivio#cancellaSerieDa` | `TestArchivio#cancellaOccorrenzaESuccessive_ok` |
| **RF-PER-01** | Persistenza | **Alta** | Specifica | — *(Trasversale: avvio)* | `persistence.ArchivioRepository#carica`, `persistence.FileArchivioRepository#carica` | `TestPersistenza#caricaArchivio_ok` |
| **RF-PER-02** | Persistenza | **Alta** | Specifica | — *(Trasversale: modifiche archivio)* | `persistence.ArchivioRepository#salva`, `persistence.FileArchivioRepository#salva` | `TestPersistenza#salvaDopoInserimento`, `TestPersistenza#salvaDopoModifica`, `TestPersistenza#salvaDopoCancellazione`, `TestPersistenza#salvaDopoUndo` |
| **RF-ARC-01** | Gestione Archivio | **Media** | Specifica | `UC-15` | `model.Archivio#copia`, `service.GestoreArchivio#annullaUltimaOperazione` | `TestArchivio#undoUltimaOperazione_ok`, `TestArchivio#undoCancellazioneSerie_ripristinaTutto` |
| **RF-ARC-02** | Gestione Archivio | **Media** | Scelta di gruppo | `UC-15` | `service.GestoreArchivio#annullaUltimaOperazione`, `service.GestoreArchivio#isUndoDisponibile` | `TestArchivio#undoSecondoConsecutivo_nonConsentito` |
| **RD-01** | Dati (Validazione) | **Alta** | Specifica | `UC-01` | `model.Aula#Aula` | `TestAula#codice_vuotoRifiutato`, `TestAula#codice_trimmed` |
| **RD-02** | Dati (Unicità) | **Alta** | Specifica | `UC-01` | `model.Archivio#aggiungiAula`, `model.Aula#equals` | `TestArchivio#codiceAula_unicoCaseInsensitive` |
| **RD-03** | Dati (Validazione) | **Alta** | Specifica | `UC-01`, `UC-02` | `model.Aula#Aula` | `TestAula#nomeEdificio_vuotiRifiutati` |
| **RD-04** | Dati (Validazione) | **Alta** | Specifica | `UC-01`, `UC-02` | `model.Aula#Aula` | `TestAula#capienza_nonPositivaRifiutata` |
| **RD-05** | Dati (Validazione) | **Media** | Specifica | `UC-01`, `UC-02` | `model.Aula#Aula` | `TestAula#piano_negativoAmmesso` |
| **RD-06** | Dati (Validazione) | **Media** | Scelta di gruppo | `UC-04`, `UC-09` | `service.GestoreArchivio#cercaAule`, `service.GestoreArchivio#cercaAuleDisponibili` | `TestArchivio#capienzaMinima_negativaRifiutata`, `TestArchivio#auleLibere_capienzaNonPositivaRifiutata` |
| **RD-07** | Dati (Validazione) | **Alta** | Scelta di gruppo | `UC-05` | `model.Docente#Docente` | `TestDocente#email_formatoNonValido`, `TestDocente#email_parteLocaleVuota_rifiutata`, `TestDocente#email_dominioNonUnisa_rifiutata` |
| **RD-08** | Dati (Unicità) | **Alta** | Specifica | `UC-05` | `model.Archivio#aggiungiDocente`, `model.Docente#equals` | `TestArchivio#emailDocente_unicaCaseInsensitive` |
| **RD-09** | Dati (Validazione) | **Alta** | Specifica | `UC-05`, `UC-06` | `model.Docente#Docente` | `TestDocente#nomeCognome_vuotiRifiutati` |
| **RD-10** | Dati (Validazione) | **Alta** | Specifica | `UC-10`, `UC-11` | `model.Prenotazione#Prenotazione`, `model.TipoAttivita` | `TestPrenotazione#tipoAttivita_nonAmmessoRifiutato` |
| **RD-11** | Dati (Validazione) | **Alta** | Specifica | `UC-10`, `UC-11` | `model.Prenotazione#Prenotazione` | `TestPrenotazione#denominazione_vuotaRifiutata` |
| **RD-12** | Dati (Temporale) | **Alta** | Specifica | `UC-09`, `UC-10`, `UC-11` | `model.Prenotazione#Prenotazione`, `service.GestoreArchivio#cercaAuleDisponibili` | `TestPrenotazione#oraInizio_nonPrecedenteOraFine_rifiutata` |
| **RD-13** | Dati (Temporale) | **Alta** | Scelta di gruppo | `UC-10`, `UC-11` | `service.GestoreArchivio#validaDataOraFutura` | `TestPrenotazione#orarioPassatoOggi_rifiutato` |
| **RD-14** | Dati (Ricorrenza) | **Alta** | Specifica | `UC-11` | `service.GestoreArchivio#inserisciPrenotazioneRicorrente` | `TestArchivio#dataFineRicorrenza_precedenteRifiutata`, `TestArchivio#dataFineRicorrenza_oltreUnAnnoRifiutata` |
| **RD-15** | Dati (Temporale) | **Alta** | Scelta di gruppo | `UC-09`, `UC-10`, `UC-11` | `model.Prenotazione#Prenotazione`, `service.GestoreArchivio#cercaAuleDisponibili` | `TestPrenotazione#orariEstremiGiornata_ammessi` |
| **IU-01** | Interfaccia Utente | **Alta** | Scelta di gruppo | — *(Trasversale: navigazione)* | Package `ui` (viste principali e navigazione) | Verifica manuale GUI |
| **IU-02** | Interfaccia Utente | **Alta** | Specifica | `UC-04`, `UC-08`, `UC-09`, `UC-12` | Package `ui` (tabelle aule, docenti, prenotazioni) | Verifica manuale GUI |
| **IU-03** | Interfaccia Utente | **Alta** | Scelta di gruppo | — *(Trasversale: flussi di validazione)* | Package `ui` (gestione `DiemSlotException` e alert) | Verifica manuale GUI |
| **IU-04** | Interfaccia Utente | **Alta** | Scelta di gruppo | `UC-10`, `UC-11`, `UC-16` | `model.ConflittoPrenotazione#toString`, `exception.ConflittoPrenotazioneException`, package `ui` | Verifica manuale GUI |
| **IU-05** | Interfaccia Utente | **Media** | Scelta di gruppo | `UC-03`, `UC-07`, `UC-13`, `UC-14` | Package `ui` (finestre di conferma cancellazione) | Verifica manuale GUI |
| **IU-06** | Interfaccia Utente | **Media** | Scelta di gruppo | `UC-10`, `UC-11`, `UC-12` | `service.GestoreArchivio#getAuleFiltro`, `getAuleFiltroCompleto`, `getDocentiFiltro`, `getDocentiFiltroCompleto`, package `ui` | Verifica manuale GUI |
| **IU-07** | Interfaccia Utente | **Media** | Specifica | `UC-15` | `service.GestoreArchivio#isUndoDisponibile`, `annullaUltimaOperazione`, package `ui` | Verifica manuale GUI |
| **RNF-01** | Non Funzionale | **Alta** | Specifica | — *(Trasversale: persistenza)* | `persistence.FileArchivioRepository#carica`, `persistence.FileArchivioRepository#salva` | `TestPersistenza#fileAssente_archivioVuoto`, `TestPersistenza#encodingUTF8_caratteriAccentati` |
| **RNF-02** | Non Funzionale | **Alta** | Scelta di gruppo | — *(Trasversale: tolleranza guasti)* | `persistence.FileArchivioRepository#rinominaFileCorrotto`, `exception.PersistenzaException` | `TestPersistenza#fileCorrotto_nonAlterato`, `TestPersistenza#permessiNegati_errore` |
| **RNF-03** | Non Funzionale | **Alta** | Specifica | — *(Trasversale: architettura)* | Package `model`, `service`, `persistence`, `exception` | Ispezione degli `import` nei package modello/logica/persistenza |
| **RNF-04** | Non Funzionale | **Alta** | Specifica | — *(Trasversale: testabilità)* | `service.GestoreArchivio`, `service.VerificatoreConflitti`, `persistence.FileArchivioRepository` | `mvn test` |
| **RNF-05** | Non Funzionale | **Media** | Scelta di gruppo | — *(Trasversale: prestazioni)* | `service.GestoreArchivio`, `service.VerificatoreConflitti`, `model.Archivio` | `TestPrestazioni#auleLibere_20000Prenotazioni`, `TestPrestazioni#verificaConflitti_20000Prenotazioni`, `TestPrestazioni#filtraggio_20000Prenotazioni` |
| **RNF-06** | Non Funzionale | **Media** | Scelta di gruppo | — *(Trasversale: portabilità)* | `pom.xml`, package `ui`, `service`, `persistence`, `model` | Build, `mvn test` e avvio GUI su Windows, Linux e macOS |
| **VIN-01** | Vincolo Progetto | **Massima** | Specifica | — *(Trasversale)* | `pom.xml` (`<release>17</release>`) | Verifica `pom.xml` (Java 17+) |
| **VIN-02** | Vincolo Progetto | **Massima** | Specifica | — *(Trasversale)* | `pom.xml` (`org.openjfx`), package `ui` | Verifica `pom.xml` (JavaFX) |
| **VIN-03** | Vincolo Progetto | **Massima** | Specifica | — *(Trasversale)* | `pom.xml` | `mvn clean compile` |
| **VIN-04** | Vincolo Progetto | **Massima** | Specifica | — *(Trasversale)* | `pom.xml` (`junit-jupiter`), `src/test/java` | `mvn test` (report) |
| **VIN-05** | Vincolo Progetto | **Massima** | Specifica | — *(Trasversale)* | `persistence.FileArchivioRepository` | `TestPersistenza#salvataggioSuFileLocale`, verifica assenza dipendenze DBMS |
| **VIN-06** | Vincolo Progetto | **Massima** | Specifica | — *(Trasversale)* | Tutte le classi e i metodi pubblici in `src/main/java` | Generazione Doxygen senza warning |
| **VIN-07** | Vincolo Progetto | **Massima** | Specifica | — *(Trasversale)* | Repository GitHub del progetto | Verifica repository GitHub pubblico, SRS versionato e cronologia commit |
