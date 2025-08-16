package com.mycompany.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.mycompany.datamodel.Player;
import com.mycompany.datamodel.Team;
import com.mycompany.dto.PlayerDto;
import com.mycompany.repository.PlayerRepository;
import com.mycompany.repository.TeamRepository;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;

/**
 * Servizio per la gestione delle operazioni sui giocatori.
 * Contiene la logica di business e interagisce con il PlayerRepository.
 */
@Service
public class PlayerService {

    private final PlayerRepository playerRepository;
    private final TeamRepository teamRepository;

    public PlayerService(PlayerRepository playerRepository, TeamRepository teamRepository) {
        this.playerRepository = playerRepository;
        this.teamRepository = teamRepository;
    }


    public PlayerDto convertToDto(Player player) {
        return new PlayerDto(
            player.getTeam() != null ? player.getTeam().getName() : null,
            player.getFirstName(),
            player.getLastName(),
            player.getNumber()
        );
    }

    public Player convertFromDto(PlayerDto dto) {
        Player player = new Player();
        player.setFirstName(dto.getFirstName());
        player.setLastName(dto.getLastName());
        player.setNumber(dto.getNumber());
        // qui devi gestire l'associazione con Team se serve, ad esempio:
        // if (dto.getIdTeam() != null) {
        //    Team team = teamRepository.findById(dto.getIdTeam()).orElse(null);
        //    player.setTeam(team);
        // }
        return player;
    }

    /**
     * Recupera tutti i giocatori.
     * @return Una lista di tutti i giocatori.
     */
    public List<Player> getAllPlayers() {
        return playerRepository.findAll();
    }

    /**
     * Recupera un giocatore tramite il suo ID.
     * @param id L'ID del giocatore.
     * @return Un Optional contenente il giocatore se trovato, altrimenti vuoto.
     */
    public Optional<Player> getPlayerById(Long id) {
        return playerRepository.findById(id);
    }

    public Optional<Player> getPlayerByFullName(String lastName, String firstName) {
        return playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(lastName, firstName);
    }

    /**
     * Salva un nuovo giocatore o aggiorna uno esistente.
     * @param player Il giocatore da salvare.
     * @return Il giocatore salvato.
     */
    public Player savePlayer(Player player) {
        return playerRepository.save(player);
    }

    public Player createPlayerFromDTO(PlayerDto dto) {
    Team team = teamRepository.findByNameIgnoreCase(dto.getNameTeam())
        .orElseThrow(() -> new EntityNotFoundException("Team non trovato con id: " + dto.getNameTeam()));

    Player player = new Player();
    player.setFirstName(dto.getFirstName());
    player.setLastName(dto.getLastName());
    player.setNumber(dto.getNumber());
    player.setTeam(team);

    return playerRepository.save(player);
    }

    /**
     * Aggiorna un giocatore esistente.
     * @param id L'ID del giocatore da aggiornare.
     * @param dto I dettagli aggiornati del giocatore.
     * @return Un Optional contenente il giocatore aggiornato se trovato, altrimenti vuoto.
     */
    @Transactional
    public Player updatePlayer(Long id, PlayerDto dto) {
        Player player = playerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Player not found"));

            if (dto.getFirstName() != null) player.setFirstName(dto.getFirstName());
            if (dto.getLastName() != null) player.setLastName(dto.getLastName());
            if (dto.getNumber() != null) player.setNumber(dto.getNumber());

            if (dto.getNameTeam() != null) {
                Team team = teamRepository.findByNameIgnoreCase(dto.getNameTeam())
                    .orElseThrow(() -> new EntityNotFoundException("Team not found"));
                player.setTeam(team);
            }

            return playerRepository.save(player);
    }

    /**
     * Elimina un giocatore tramite il suo ID.
     * @param id L'ID del giocatore da eliminare.
     * @return true se il giocatore è stato eliminato con successo, false altrimenti.
     */
    public boolean deletePlayer(Long id) {
        if (playerRepository.existsById(id)) {
            playerRepository.deleteById(id);
            return true;
        }
        return false;
    }

    /**
     * DELETE /api/players/{lastName}/{firstName}
     * Elimina un giocatore tramite il suo nome e cognome
     * @param lastName
     * @param firstName
     * @return
     */    
    public boolean deletePlayerByFullName(String lastName, String firstName) {
    Optional<Player> playerOpt = playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(lastName, firstName);
        if (playerOpt.isPresent()) {
            playerRepository.delete(playerOpt.get());
            return true;
        }
        return false;
    }
}
