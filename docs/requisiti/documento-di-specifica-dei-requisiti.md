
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
