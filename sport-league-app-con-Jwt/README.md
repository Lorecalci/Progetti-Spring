Requisiti per l’esecuzione:

- Java 21 installato
- MySQL con un database chiamato `sport_league`
- Maven per gestire le dipendenze

Nel file `application.properties`, dovrai inserire le tue credenziali MySQL, ad esempio:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/sport_league
spring.datasource.username=root
spring.datasource.password=1234
spring.jpa.hibernate.ddl-auto=update

Per testare il progetto:

L'applicazione espone le API REST all'avvio su `http://localhost:8888`. Puoi testare i vari endpoint tramite strumenti come Postman, Insomnia o semplicemente usando un plugin HTTP da IntelliJ o Visual Studio Code.


Relazione sul Progetto: Sport League App

Sport League App è un'applicazione basata su Spring Boot progettata per la gestione di squadre e giocatori all'interno di un campionato sportivo. L'obiettivo principale del progetto è fornire un'API RESTful per eseguire operazioni CRUD (Create, Read, Update, Delete) sull’entità Team e Player, oltre a gestire le relazioni tra di esse. L'applicazione è collegata a un database MySQL, creato e gestito tramite phpMyAdmin, dove vengono memorizzati tutti i dati relativi a squadre e giocatori.

L'applicazione segue un'architettura a livelli:

Livello Controller (com.mycompany.controller): Questo livello gestisce le richieste HTTP in entrata e restituisce le risposte HTTP. I controller interagiscono con il livello di servizio per eseguire le operazioni di business.

Livello Servizio (com.mycompany.service): Contiene la logica di business dell'applicazione. I servizi gestiscono le operazioni, interagendo con il livello di persistenza per recuperare o salvare i dati.

Livello Repository (com.mycompany.repository): Questo livello si occupa dell'interazione con il database. Utilizza Spring Data JPA per fornire un'interfaccia astratta per le operazioni CRUD e per definire query personalizzate.

Livello Modello/Entità (com.mycompany.datamodel): Contiene le classi che rappresentano le entità del dominio (Team e Player) e la loro mappatura al database tramite JPA.

Livello DTO: L'uso di DTO (PlayerDto, TeamDto) nel livello di servizio e nei test indica una buona pratica per separare i dati esposti dall'API dalla rappresentazione interna delle entità.

Oltre a questi livelli ho creato ed utilizzato una cartella serviceTest per effettuare i test automatici sui miei service.

Funzionalità Implementate

Le funzionalità che ho implementato nel mio progetto permettono:
•	Visualizzare tutte le squadre (GET /api/teams) oppure soltanto una tramite l’utilizzo dell’id (GET /api/teams/{id}) oppure del nome della squadra (GET /api/teams/name/{name}) per rendere anche la ricerca più user-friendly.
•	Creare una nuova squadra (POST /api/teams)
•	Modificare una squadra (PUT /api/teams/{id})
•	Eliminare una squadra tramite id (DELETE /api/teams/{id}) oppure tramite il nome della squadra (DELETE /api/teams/name/{name})
•	Spostare un giocatore da una squadra ad un’altra cercando tramite il nome della squadra e nome e cognome giocatore passato nel body (PUT /api/teams/{teamName}/players)
•	Rimuove un giocatore da una squadra tramite l’id della squadra e l’id del giocatore (DELETE api/teams/{teamId}/players/{playerId}) oppure tramite nome della squadra e del giocatore (DELETE api/teams/{teamName}/players/{lastName}/{firstName})
•	Visualizzare tutti i giocatori (GET /api/players) oppure soltanto uno tramite l’utilizzo dell’id (GET /api/players/{id}) oppure del nome della squadra (GET /api/players/name/{lastName}/{firstName}) per rendere anche la ricerca più user-friendly.
•	Creare un giocatore (POST /api/players)
•	Modificare un giocatore (PUT /api/players/{id})
•	Eliminare un giocatore tramite id (DELETE /api/players/{id}) oppure tramite il nome del giocatore (DELETE /api/players/byName/{lastName}/{firstName})

Dipendenze utilizzate:

Nel progetto Sport League App ho utilizzato diverse dipendenze fornite dal framework Spring Boot per semplificare lo sviluppo e la gestione dell’applicazione. La dipendenza spring-boot-starter-web consente di creare un’API REST per gestire le operazioni principali del campionato sportivo, mentre spring-boot-starter-data-jpa permette l'interazione con il database in modo semplice e strutturato grazie all’uso delle entità JPA. Il connettore mysql-connector-j viene utilizzato per collegare l’applicazione a un database MySQL, dove sono memorizzati i dati relativi a giocatori, squadre. Per il monitoraggio e il controllo dello stato dell’app è integrato spring-boot-starter-actuator, che espone endpoint utili per la diagnostica.
Per quanto riguarda la fase di test, il progetto utilizza spring-boot-starter-test, che include strumenti essenziali per il testing delle componenti, insieme a junit-jupiter per scrivere e lanciare i test con JUnit 5, e mockito-junit-jupiter per simulare il comportamento di oggetti e dipendenze. Inoltre, è presente spring-security-test per eventuali test su logiche di sicurezza, anche se la sicurezza applicativa (spring-boot-starter-security) è attualmente commentata e non attiva. 

La dipendenza spring-boot-starter-security è attualmente commentata e non attiva perché inizialmente la mia idea era quella di gestire, oltre alle cose sopra citate, la sicurezza degli utenti (player, coach e admin) aventi permessi diversi nella realizzazione delle API RESTful con il player e il coach che hanno soltanto la possibilità di effettuare le api di visualizzazione, mentre l’admin che può effettuare tutte le api ovvero sia quelle di visualizzazione che quelle di modifica, creazione e eliminazione per i player e i team. Implementando poi anche la gestione di un eventuale campionato tra i team che vengono creati con partite, classifica ecc…
Non sono riuscito ad implementare tutte queste idee che avevo e sono anche al corrente di non aver gestito la parte della jwt che comunque occupava una parte del progetto, ma per il tempo e mie difficoltà non sono riuscito ad implementarle, ho visto che ha anche posticipato la consegna ma io durante questa settimana in più che ha concesso sono fuori senza la possibilità di utilizzare il pc di conseguenza ho deciso intanto di consegnare il lavoro effettuato per poi eventualmente inviarle di nuovo il progetto a lavoro terminato con l’aggiunta della jwt. 
