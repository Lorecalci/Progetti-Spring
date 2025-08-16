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

import com.mycompany.datamodel.Player;
import com.mycompany.dto.PlayerDto;
import com.mycompany.service.PlayerService;

import jakarta.persistence.EntityNotFoundException;

/**
 * Controller REST per la gestione delle operazioni sui giocatori.
 * Espone endpoint HTTP per creare, leggere, aggiornare ed eliminare giocatori.
 */
@RestController
@RequestMapping("/api/players") // Prefisso per tutti gli endpoint di questo controller
public class PlayerController {

    private final PlayerService playerService;

    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    /**
     * GET /api/players
     * Recupera tutti i giocatori.
     * @return Una lista di giocatori con stato HTTP 200 OK.
     */
    @GetMapping
    public ResponseEntity<List<PlayerDto>> getAllPlayers() {
        List<Player> players = playerService.getAllPlayers();
        List<PlayerDto> dtos = players.stream()
                .map(playerService::convertToDto)
                .toList();
        return ResponseEntity.ok(dtos);
    }


    /**
     * GET /api/players/{id}
     * Recupera un giocatore tramite il suo ID.
     * @param id L'ID del giocatore.
     * @return Il giocatore con stato HTTP 200 OK, o 404 Not Found se non trovato.
     */

    @GetMapping("/{id}")
    public ResponseEntity<PlayerDto> getPlayerById(@PathVariable Long id) {
        return playerService.getPlayerById(id)
                .map(playerService::convertToDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET /api/players/lastName/firstname
     * Recupera un giocatore tramite il suo nome e cognome
     * @param lastName
     * @param firstName
     * @return
     */

    @GetMapping("/{lastName}/{firstName}")
    public ResponseEntity<PlayerDto> getPlayerByFullName(@PathVariable String lastName, @PathVariable String firstName) {
        return playerService.getPlayerByFullName(lastName, firstName)
                .map(playerService::convertToDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * POST /api/players
     * Crea un nuovo giocatore.
     * @param player Il giocatore da creare (inviato nel corpo della richiesta).
     * @return Il giocatore creato con stato HTTP 201 Created.
     */

    @PostMapping
    public ResponseEntity<PlayerDto> createPlayer(@RequestBody PlayerDto dto) {
        Player savedPlayer = playerService.createPlayerFromDTO(dto);
        return new ResponseEntity<>(playerService.convertToDto(savedPlayer), HttpStatus.CREATED);
    }

    /**
     * PUT /api/players/{id}
     * Aggiorna un giocatore esistente.
     * @param id L'ID del giocatore da aggiornare.
     * @param dto I dettagli aggiornati del giocatore (inviati nel corpo della richiesta).
     * @return Il giocatore aggiornato con stato HTTP 200 OK, o 404 Not Found se non trovato.
     */
    @PutMapping("/{id}")
    public ResponseEntity<PlayerDto> updatePlayer(@PathVariable Long id, @RequestBody PlayerDto dto) {
        try {
            Player updatedPlayer = playerService.updatePlayer(id, dto);
            return ResponseEntity.ok(playerService.convertToDto(updatedPlayer));
        } catch (EntityNotFoundException e) {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * DELETE /api/players/{id}
     * Elimina un giocatore tramite il suo ID.
     * @param id L'ID del giocatore da eliminare.
     * @return Stato HTTP 204 No Content se eliminato con successo, o 404 Not Found se non trovato.
     */

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePlayer(@PathVariable Long id) {
        boolean deleted = playerService.deletePlayer(id);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }

    /**
     * DELETE /api/players/{lastName}/{firstName}
     * Elimina un giocatore tramite il suo nome e cognome
     * @param lastName
     * @param firstName
     * @return
     */
    @DeleteMapping("/byName/{lastName}/{firstName}")
    public ResponseEntity<Void> deletePlayerByFullName(@PathVariable String lastName, @PathVariable String firstName) {
        boolean deleted = playerService.deletePlayerByFullName(lastName, firstName);
        return deleted ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build();
    }
}