package com.mycompany.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.mycompany.datamodel.Team;
import com.mycompany.dto.PlayerDto;
import com.mycompany.dto.TeamDto;
import com.mycompany.service.TeamService;

/**
 * Controller REST per la gestione delle operazioni sulle squadre.
 * Espone endpoint HTTP per creare, leggere, aggiornare ed eliminare squadre.
 */
@RestController
@RequestMapping("/api/teams") // Prefisso per tutti gli endpoint di questo controller
public class TeamController {

    private final TeamService teamService;

    public TeamController(TeamService teamService) {
        this.teamService = teamService;
    }

    /**
     * GET /api/teams
     * Recupera tutte le squadre.
     * @return Una lista di squadre con stato HTTP 200 OK.
     */
    @GetMapping
    public ResponseEntity<List<TeamDto>> getAllTeams() {
        List<Team> teams = teamService.getAllTeams();
        List<TeamDto> dtos = teams.stream()
            .map(teamService::convertToDto)
            .toList();
        return ResponseEntity.ok(dtos);
    }

    /**
     * GET /api/teams/{id}
     * Recupera una squadra tramite il suo ID.
     * @param id L'ID della squadra.
     * @return La squadra con stato HTTP 200 OK, o 404 Not Found se non trovata.
     */
    @GetMapping("/{id}")
    public ResponseEntity<TeamDto> getTeamById(@PathVariable Long id) {
        return teamService.getTeamById(id)
                .map(teamService::convertToDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/teams/{name}
     * Recupera una squadra tramite il suo nome.
     * @param name Il nome della squadra.
     * @return La squadra con i suoi giocatori in formato DTO.
     */
    @GetMapping("/name/{name}")
    public ResponseEntity<TeamDto> getTeamByName(@PathVariable String name) {
        return teamService.getTeamByName(name)
                .map(teamService::convertToDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/teams
     * Crea una nuova squadra.
     * @param team La squadra da creare (inviata nel corpo della richiesta).
     * @return La squadra creata con stato HTTP 201 Created.
     */
    @PostMapping
    public ResponseEntity<TeamDto> createTeam(@RequestBody TeamDto teamDto) {
        // Converti TeamDto in Team entity
        Team team = teamService.convertToEntity(teamDto);
        Team saved = teamService.saveTeam(team);
        return new ResponseEntity<>(teamService.convertToDto(saved), HttpStatus.CREATED);
    }

    /**
     * PUT /api/teams/{id}
     * Aggiorna una squadra esistente.
     * @param id L'ID della squadra da aggiornare.
     * @param teamDetails I dettagli aggiornati della squadra (inviati nel corpo della richiesta).
     * @return La squadra aggiornata con stato HTTP 200 OK, o 404 Not Found se non trovata.
     */

    @PutMapping("/{id}")
    public ResponseEntity<TeamDto> updateTeam(@PathVariable Long id, @RequestBody TeamDto teamDto) {
        Team teamDetails = teamService.convertToEntity(teamDto);
        return teamService.updateTeam(id, teamDetails)
                .map(teamService::convertToDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/teams/{id}
     * Elimina una squadra tramite il suo ID.
     * @param id L'ID della squadra da eliminare.
     * @return Stato HTTP 204 No Content se eliminata con successo, o 404 Not Found se non trovata.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeam(@PathVariable Long id) {
        boolean deleted = teamService.deleteTeam(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    /**
     * Elimina una squadra tramite il suo nome
     * @param name
     * @return
     */
    @DeleteMapping("/name/{name}")
    public ResponseEntity<Void> deleteTeamByName(@PathVariable String name) {
        boolean deleted = teamService.deleteTeamByName(name);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    /**
     * PUT /api/teams/{teamName}/players
     * Sposta un giocatore esistente in una nuova squadra, cercando per nome e cognome.
     * @param teamName Il nome della squadra di destinazione.
     * @param player Il giocatore da spostare (nome e cognome nel body).
     * @return La squadra aggiornata o 404 se non trovata.
     */
    @PutMapping("/{teamName}/players")
    public ResponseEntity<TeamDto> movePlayerToTeamByName(
            @PathVariable String teamName,
            @RequestBody PlayerDto playerDto) {

        return teamService.movePlayerToTeamByName(teamName, playerDto.getFirstName(), playerDto.getLastName())
                .map(teamService::convertToDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }


    /**
     * DELETE /api/teams/{teamId}/players/{playerId}
     * Rimuove un giocatore da una squadra esistente.
     * @param teamId L'ID della squadra da cui rimuovere il giocatore.
     * @param playerId L'ID del giocatore da rimuovere.
     * @return La squadra aggiornata con stato HTTP 200 OK, o 404 Not Found se la squadra o il giocatore non esistono.
     */

    @DeleteMapping("/{teamId}/players/{playerId}")
    public ResponseEntity<TeamDto> removePlayerFromTeam(@PathVariable Long teamId, @PathVariable Long playerId) {
        return teamService.removePlayerFromTeam(teamId, playerId)
                .map(teamService::convertToDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * DELETE /api/teams/{teamName}/players/{fullName}
     * Rimuove un giocatore da una squadra esistente, cercando tramite nome squadra e fullName giocatore.
     * 
     * @param teamName il nome della squadra da cui rimuovere il giocatore
     * @param fullName il nome completo del giocatore da rimuovere
     * @return la squadra aggiornata con HTTP 200 OK, oppure 404 Not Found se squadra o giocatore non esistono o non corrispondono
     */
    @DeleteMapping("/{teamName}/players/{lastName}/{firstName}")
    public ResponseEntity<TeamDto> removePlayerFromTeamByName(
            @PathVariable String teamName,
            @PathVariable String lastName,
            @PathVariable String firstName) {

        return teamService.removePlayerByName(teamName, lastName, firstName)
                .map(teamService::convertToDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
}
