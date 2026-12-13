![alt text](docs/requisiti/diemslot_logo.png)

# DIEMSlot

DIEMSlot é un'applicazione Desktop realizzata in Java per la gestione delle **aule, dei docenti e delle prenotazioni** di un dipartimento universitario.

Progetto sviluppato per il corso di **Ingegneria del Software** (corso di laurea in Ingegneria Informatica, DIEM - Universitá di Salerno, 2026/2027)

## Introduzione
DIEMSlot nasce per sostituire la gestione manuale delle prenotazioni delle aule del dipartimento. Il sistema é utilizzato dall'**addetto di segreteria**, unico attore del sistema, il quale gestisce e consulta le prenotazioni per conto dei docenti.
I docenti sono entitá gestite dal sistema (non utenti che vi accedono) e non é previsto al momento un sistema di autenticazione.


## Funzionalitá Principali:
- **Aule:** inserimento, modifica, cancellazione, visualizzazione e ricerca;
- **Docenti:** inserimento, modifica, cancellazione, visualizzazione (ordinata) e ricerca;
- **Disponibilitá:** ricerca delle aule libere secondo una fascia temporale (oraria, data);
- **Prenotazioni:** inserimento di prenotazioni singole o ricorrenti (eventuale cadenza settimanale con data di termine o fissa), visualizzazione ordinata per data/ora con filtri per aula o docente, cancellazione di una singola prenotazione di tutte le future correlate alla serie;
- **Controllo delle sovrapposizioni:** un'aula non puó essere occupata da 2+ docenti allo stesso momento e conseguentemente uno stesso docente non puó trovarsi in 2 aule contemporaneamente;
- **Persistenza:** l'archivio é salvato su file (!da stabilire come);


## Tecnologie
|  | Strumento |
|---|---|
| Linguaggio | Java |
| Interfaccia grafica | JavaFX |
| Build | Maven |
| Test | JUnit |
| Documentazione del codice | Doxygen |
| Versionamento | Git / GitHub |
| Scrittura documenti | Markdown  | 


## Documentazione del progetto
- [Specifica dei requisiti](docs/requisiti)
- [Documento di design](docs/design)


## Team di lavoro
| Nome e cognome | GitHub |
|---|---|
| Edoardo Remo Fabiano | @edoremo |
| Antonio Ferrentino | @Antoferre917 |
| Karol De Maio | @karoldemaio |
| Giovanni Furno | @giof05 |


## Prerequisiti
Per compilare, testare ed eseguire il progetto in locale sono necessari:
- **Java Development Kit (JDK):** versione 17 o superiore
- **Apache Maven:** versione 3.8 o superiore
- **Doxygen** *(opzionale)*: necessario solo se si desidera rigenerare la documentazione 

---

## Compilazione ed Esecuzione

Clonare la repo e spostarsi nella directory principale del progetto (dove si trova il file `pom.xml`):
```bash
git clone https://github.com/edoremo/DiemSlot/
cd DIEMSlot
```

### Compilazione
Per pulire build precedenti e compilare il codice sorgente:
```bash
mvn clean compile
```

### Avvio dell'applicazione
Per avviare l'interfaccia grafica tramite Maven (se configurato `javafx-maven-plugin`):
```bash
mvn javafx:run
```

In alternativa, per generare il pacchetto eseguibile nella cartella `target/`:
```bash
mvn clean package
```
e avviarlo tramite la classe `Launcher`:
```bash
java -jar target/DIEMSlot-1.0-SNAPSHOT.jar
```
*(Al primo avvio, se non esiste ancora un file di archivio locale, l'applicazione lo inizializza automaticamente).*

---

## Esecuzione dei Test

Per lanciare l'intera suite di test automatizzati JUnit (modello, logica, persistenza e prestazioni):
```bash
mvn test
```

---

## Documentazione (Doxygen)

La documentazione delle classi e delle interfacce pubbliche è già generata ed è consultabile aprendo nel browser il file:
```text
docs/doxygen/html/index.html
```

Per rigenerarla dopo eventuali modifiche ai commenti nel codice sorgente, eseguire dalla cartella principale del progetto:
```bash
doxygen Doxyfile
```
