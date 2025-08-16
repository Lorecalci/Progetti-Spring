// src/main/java/com/example/sportapp/controller/TeamController.java
package com.mycompany.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mycompany.datamodel.Player;
import com.mycompany.datamodel.Team;
import com.mycompany.service.TeamService;

/**
 * Controller REST per la gestione delle operazioni sulle squadre.
 * Tutti gli endpoint sono protetti e richiedono un'autorizzazione.
 */
@RestController
@RequestMapping("/api/teams")
public class TeamController {

    private final TeamService teamService;

    @Autowired
    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    /**
     * Recupera tutte le squadre.
     * Accessibile a tutti i ruoli autenticati.
     * @return Una lista di tutte le squadre.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLAYER')")
    public ResponseEntity<List<Team>> getAllTeams() {
        List<Team> teams = teamService.getAllTeams();
        return new ResponseEntity<>(teams, HttpStatus.OK);
    }

    /**
     * Recupera una squadra tramite il suo ID.
     * Accessibile a tutti i ruoli autenticati.
     * @param id L'ID della squadra.
     * @return La squadra se trovata, altrimenti 404 Not Found.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLAYER')")
    public ResponseEntity<Team> getTeamById(@PathVariable Long id) {
        return teamService.getTeamById(id)
                .map(team -> new ResponseEntity<>(team, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Crea una nuova squadra.
     * Accessibile solo agli amministratori.
     * @param team La squadra da creare.
     * @return La squadra creata, con stato 201 Created.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Team> createTeam(@RequestBody Team team) {
        Team savedTeam = teamService.saveTeam(team);
        return new ResponseEntity<>(savedTeam, HttpStatus.CREATED);
    }

    /**
     * Aggiorna una squadra esistente.
     * Accessibile solo agli amministratori.
     * @param id L'ID della squadra da aggiornare.
     * @param teamDetails I dettagli aggiornati della squadra.
     * @return La squadra aggiornata se trovata, altrimenti 404 Not Found.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Team> updateTeam(@PathVariable Long id, @RequestBody Team teamDetails) {
        return teamService.updateTeam(id, teamDetails)
                .map(team -> new ResponseEntity<>(team, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Elimina una squadra tramite il suo ID.
     * Accessibile solo agli amministratori.
     * @param id L'ID della squadra da eliminare.
     * @return 204 No Content se eliminato, 404 Not Found altrimenti.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HttpStatus> deleteTeam(@PathVariable Long id) {
        boolean deleted = teamService.deleteTeam(id);
        return deleted ? new ResponseEntity<>(HttpStatus.NO_CONTENT) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    /**
     * Aggiunge un giocatore a una squadra esistente.
     * Accetta un oggetto Player completo nel corpo della richiesta e usa il nome e cognome
     * per trovare e associare il giocatore.
     * Accessibile solo agli amministratori.
     * @param teamId L'ID della squadra.
     * @param player Il giocatore da aggiungere, con nome e cognome.
     * @return La squadra aggiornata se trovata, altrimenti 404 Not Found.
     */
    @PostMapping("/{teamId}/players")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Team> addPlayerToTeam(@PathVariable Long teamId, @RequestBody Player player) {
        // Estrae nome e cognome dall'oggetto Player ricevuto nel corpo della richiesta
        String firstName = player.getFirstName();
        String lastName = player.getLastName();

        // Passa i parametri separati al service, come richiesto dal metodo
        return teamService.addPlayerToTeam(teamId, lastName, firstName)
                .map(team -> new ResponseEntity<>(team, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Rimuove un giocatore da una squadra esistente.
     * Accessibile solo agli amministratori.
     * @param teamId L'ID della squadra.
     * @param playerId L'ID del giocatore da rimuovere.
     * @return La squadra aggiornata se trovata, altrimenti 404 Not Found.
     */
    @DeleteMapping("/{teamId}/players/{playerId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Team> removePlayerFromTeam(@PathVariable Long teamId, @PathVariable Long playerId) {
        return teamService.removePlayerFromTeam(teamId, playerId)
                .map(team -> new ResponseEntity<>(team, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }
}
