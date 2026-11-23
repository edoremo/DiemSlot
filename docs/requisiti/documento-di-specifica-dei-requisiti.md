
# DIEMSlot — Documento di Specifica dei Requisiti (SRS)

| | Dettagli |
| :--- | :--- |
| *Progetto* | DIEMSlot — Sistema di Gestione e Prenotazione Aule Universitarie |
| *Corso* | Ingegneria del Software — DIEM, Università degli Studi di Salerno |
| *Versione* | 0.2 (Da rifinire nelle prossime fasi) |


---

## Indice

1.⁠ ⁠[Descrizione dell'applicazione](#1-descrizione-dellapplicazione)
   - [1.1 Scopo](#11-scopo)
   - [1.2 Attori coinvolti](#12-attori)
   - [1.3 Entità del dominio](#13-entità-del-dominio)
   - [1.4 Funzionalità principali](#14-funzionalità-principali)

---

## 1. Descrizione dell'applicazione

### 1.1 Scopo
*DIEMSlot* è un'applicazione desktop dotata di interfaccia grafica progettata per gestire le *aule, i **docenti* e le *prenotazioni delle aule* di un dipartimento universitario (nella versione attuale il sistema é pensato per un solo dipartimento. L'estensione è lasciata a future implementazioni).

Il sistema, utilizzato dal solo addetto di segreteria, sostituisce la gestione manuale delle richieste di prenotazione, automatizzando la verifica delle disponibilità impedendo sovrapposizioni (sia per aula che per docente) e permettendo una consultazione rapida e ordinata dell'occupazione degli spazi.

### 1.2 Attori

| Attore | Descrizione |
| :--- | :--- |
| *Addetto di segreteria* | Unico attore (umano) che interagisce direttamente con il sistema. Gestisce l'anagrafica delle aule e dei docenti, consulta le disponibilità e registra/cancella le prenotazioni per conto dei docenti, i quali inoltrano le richieste tramite canali esterni al sistema (di persona, via mail o telefonicamente). |

I *docenti* non accedono direttamente all'applicazione: rappresentano entità del dominio nel sistema e associate alle prenotazioni. Di conseguenza, non sono previsti al momento sistemi di autenticazione o di ruoli.

### 1.3 Entità del dominio

| Entità | Attributi | Note e Vincoli |
| :--- | :--- | :--- |
| **Aula** | `codice`, `nome`, `edificio`, `piano`, `capienza` | `codice` è l'identificativo univoco dell'aula; `capienza` è un intero positivo. |
| **Docente** | `email`, `nome`, `cognome` | `email` (indirizzo e-mail istituzionale) è univoca e funge da identificativo del docente. |
| **Prenotazione** | `aula`, `docente`, `tipoAttivita`, `denominazione`, `data`, `oraInizio`, `oraFine`, `idSerie` e `dataFineRicorrenza` (opzionali) | `docente` è il docente responsabile. `tipoAttivita` assume valori predefiniti (vedi AS-07). Le prenotazioni ricorrenti condividono uno stesso identificativo di serie (`idSerie`); `dataFineRicorrenza` è presente solo nelle prenotazioni ricorrenti. |

### 1.4 Funzionalità principali
* **Gestione delle aule:** inserimento, modifica, cancellazione, visualizzazione dell'elenco e ricerca per nome, codice o capienza minima.
* **Gestione dei docenti:** inserimento, modifica, cancellazione, visualizzazione dell'elenco ordinato per cognome e nome, e ricerca per cognome o indirizzo e-mail istituzionale.
* **Ricerca delle disponibilità:** individuazione e visualizzazione delle aule libere in una specifica data e fascia oraria.
* **Gestione delle prenotazioni:** inserimento di prenotazioni singole o ricorrenti (con cadenza settimanale e data di termine), visualizzazione ordinata per data e ora con possibilità di filtro per aula o per docente, cancellazione di una singola prenotazione oppure di tutte le prenotazioni future di una serie ricorrente.
* **Controllo automatico delle sovrapposizioni:** un'aula non può essere occupata contemporaneamente da più docenti e un docente non può trovarsi contemporaneamente in più aule; il sistema blocca ogni inserimento che violi questa regola.
* **Persistenza su file:** salvataggio dell'archivio (aule, docenti e prenotazioni) su file locale e ripristino all'avvio dell'applicazione.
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

### 1.6 Fuori ambito
La versione corrente del sistema, non include al momento:

* accesso al sistema da parte di docenti o altri utenti esterni (consultazione, richiesta autonoma di prenotazioni, ...);
* autenticazione e gestione dei ruoli;
* architettura client-server e accesso da più postazioni contemporaneamente;
* ricorrenze diverse da quella settimanale;
* modifica diretta di una prenotazione esistente;
* notifiche ai docenti.

Alcuni di questi punti potrebbero costituire sviluppi futuri.
