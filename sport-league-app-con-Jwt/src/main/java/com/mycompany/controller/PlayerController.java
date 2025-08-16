// src/main/java/com/example/sportapp/controller/PlayerController.java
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
import com.mycompany.dto.PlayerDto;
import com.mycompany.service.PlayerService;

import jakarta.persistence.EntityNotFoundException;

/**
 * Controller REST per la gestione delle operazioni sui giocatori.
 * Tutti gli endpoint sono protetti e richiedono un'autorizzazione.
 */
@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;

    @Autowired
    public PlayerController(PlayerService playerService) {
        this.playerService = playerService;
    }

    /**
     * Recupera tutti i giocatori.
     * Accessibile a tutti i ruoli autenticati.
     * @return Una lista di tutti i giocatori.
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'PLAYER')")
    public ResponseEntity<List<Player>> getAllPlayers() {
        List<Player> players = playerService.getAllPlayers();
        return new ResponseEntity<>(players, HttpStatus.OK);
    }

    /**
     * Recupera un giocatore tramite il suo ID.
     * Accessibile a tutti i ruoli autenticati.
     * @param id L'ID del giocatore.
     * @return Il giocatore se trovato, altrimenti 404 Not Found.
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'PLAYER')")
    public ResponseEntity<Player> getPlayerById(@PathVariable Long id) {
        return playerService.getPlayerById(id)
                .map(player -> new ResponseEntity<>(player, HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    /**
     * Crea un nuovo giocatore.
     * Accessibile solo agli amministratori.
     * @param player Il giocatore da creare.
     * @return Il giocatore creato, con stato 201 Created.
     */
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Player> createPlayer(@RequestBody Player player) {
        Player savedPlayer = playerService.savePlayer(player);
        return new ResponseEntity<>(savedPlayer, HttpStatus.CREATED);
    }

     /**
     * Aggiorna un giocatore esistente.
     * Accessibile solo agli amministratori.
     * @param id L'ID del giocatore da aggiornare.
     * @param dto I dettagli aggiornati del giocatore in formato DTO.
     * @return Il giocatore aggiornato se trovato, altrimenti 404 Not Found.
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Player> updatePlayer(@PathVariable Long id, @RequestBody PlayerDto dto) {
        try {
            Player updatedPlayer = playerService.updatePlayer(id, dto);
            return new ResponseEntity<>(updatedPlayer, HttpStatus.OK);
        } catch (EntityNotFoundException e) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }
    }

    /**
     * Elimina un giocatore tramite il suo ID.
     * Accessibile solo agli amministratori.
     * @param id L'ID del giocatore da eliminare.
     * @return 204 No Content se eliminato, 404 Not Found altrimenti.
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<HttpStatus> deletePlayer(@PathVariable Long id) {
        boolean deleted = playerService.deletePlayer(id);
        return deleted ? new ResponseEntity<>(HttpStatus.NO_CONTENT) : new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
}
