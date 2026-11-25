
## 1. Diagramma delle classi

Il diagramma delle classi rappresenta la struttura statica
del sistema DIEMSlot, descrivendo le classi, i relativi
attributi, le operazioni e le relazioni.

```mermaid
classDiagram
    direction TB

    namespace Model {

        class Aula {
            -String codice
            -String nome
            -String edificio
            -int piano
            -int capienza
            +getCodice() String
            +getNome() String
            +getEdificio() String
            +getPiano() int
            +getCapienza() int
            +setNome(String nome) void
            +setEdificio(String edificio) void
            +setPiano(int piano) void
            +setCapienza(int capienza) void
        }

        class Docente {
            -String email
            -String nome
            -String cognome
            +getEmail() String
            +getNome() String
            +getCognome() String
            +setNome(String nome) void
            +setCognome(String cognome) void
            +compareTo(Docente d) int
        }
