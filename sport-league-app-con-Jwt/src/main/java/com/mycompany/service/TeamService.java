package com.mycompany.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.mycompany.datamodel.Player;
import com.mycompany.datamodel.Team;
import com.mycompany.dto.PlayerDto;
import com.mycompany.dto.TeamDto;
import com.mycompany.repository.PlayerRepository;
import com.mycompany.repository.TeamRepository;

import jakarta.transaction.Transactional;

/**
 * Servizio per la gestione delle operazioni sulle squadre.
 * Contiene la logica di business e interagisce con il TeamRepository.
 */
@Service
public class TeamService {

    private final TeamRepository teamRepository;
    private final PlayerRepository playerRepository;
    
    public TeamService(TeamRepository teamRepository, PlayerRepository playerRepository) {
        this.teamRepository = teamRepository;
        this.playerRepository = playerRepository;
    }

    public TeamDto convertToDto(Team team) {
        List<PlayerDto> players = team.getPlayers().stream()
            .map(player -> new PlayerDto(
                player.getTeam() != null ? player.getTeam().getName() : null,
                player.getFirstName(),
                player.getLastName(),
                player.getNumber()))
            .collect(Collectors.toList());

        return new TeamDto(team.getId(), team.getName(), players);
    }


    public Team convertToEntity(TeamDto dto) {
        Team team = new Team();
        team.setId(dto.getId());
        team.setName(dto.getName());

        List<Player> players = dto.getPlayers() != null ? dto.getPlayers().stream()
            .map(playerDto -> {
                Player p = new Player();
                p.setFirstName(playerDto.getFirstName());
                p.setLastName(playerDto.getLastName());
                p.setNumber(playerDto.getNumber());
                p.setTeam(team); // associa il team
                return p;
            }).collect(Collectors.toList()) : new ArrayList<>();

        team.setPlayers(players);
        return team;
    }

    /**
     * Recupera tutte le squadre.
     * @return Una lista di tutte le squadre.
     */
    public List<Team> getAllTeams() {
        return teamRepository.findAll();
    }

    /**
     * Recupera una squadra tramite il suo ID.
     * @param id L'ID della squadra.
     * @return Un Optional contenente la squadra se trovata, altrimenti vuoto.
     */
    public Optional<Team> getTeamById(Long id) {
        return teamRepository.findById(id);
    }

    /**
     * Recupera squadra tramite il suo nome
     * @param name
     * @return
     */
    public Optional<Team> getTeamByName(String name) {
    return teamRepository.findByNameIgnoreCase(name);
    }

    /**
     * Salva una nuova squadra o aggiorna una esistente.
     * @param team La squadra da salvare.
     * @return La squadra salvata.
     */
    public Team saveTeam(Team team) {
        return teamRepository.save(team);
    }

    /**
     * Aggiorna una squadra esistente.
     * @param id L'ID della squadra da aggiornare.
     * @param teamDetails I dettagli aggiornati della squadra.
     * @return Un Optional contenente la squadra aggiornata se trovata, altrimenti vuoto.
     */
    public Optional<Team> updateTeam(Long id, Team teamDetails) {
        return teamRepository.findById(id).map(team -> {
            team.setName(teamDetails.getName());
            // Potresti voler gestire l'aggiornamento dei giocatori qui,
            // ma per semplicità, si assume che i giocatori vengano gestiti separatamente
            // o tramite un'operazione specifica di aggiunta/rimozione.
            return teamRepository.save(team);
        });
    }

    /**
     * Elimina una squadra tramite il suo ID.
     * @param id L'ID della squadra da eliminare.
     * @return true se la squadra è stata eliminata con successo, false altrimenti.
     */
    @Transactional
    public boolean deleteTeam(Long teamId) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();
            
            List<Player> players = team.getPlayers();

            // Scollega i player
            for (Player player : players) {
                player.setTeam(null);
            }

            // Salva i player scollegati
            playerRepository.saveAll(players);

            // Ora elimina il team
            teamRepository.delete(team);

            return true;
        }
        return false;
    }

    /**
     * Elimina una squadra tramite il suo nome
     * @param name
     * @return
     */
    @Transactional
    public boolean deleteTeamByName(String name) {
        Optional<Team> teamOpt = teamRepository.findByNameIgnoreCase(name);
        if (teamOpt.isPresent()) {
            Team team = teamOpt.get();

            List<Player> players = team.getPlayers();
            
            // Scollega i player dal team
            for (Player player : players) {
                player.setTeam(null);
            }

            // Salva i player aggiornati
            playerRepository.saveAll(players);

            // Elimina il team
            teamRepository.delete(team);

            return true;
        }
        return false;
    }

        /**
    /**
     * Aggiunge un giocatore esistente a una squadra.
     * @param teamId L'ID della squadra.
     * @param lastName Il cognome del giocatore.
     * @param firstName Il nome del giocatore.
     * @return Un Optional contenente la squadra aggiornata se trovata, altrimenti vuoto.
     */
    public Optional<Team> addPlayerToTeam(Long teamId, String lastName, String firstName) {
        // Cerca la squadra e il giocatore per ID
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        Optional<Player> playerOpt = playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(lastName, firstName);

        if (teamOpt.isPresent() && playerOpt.isPresent()) {
            Team team = teamOpt.get();
            Player player = playerOpt.get();

            // Imposta la relazione bidirezionale
            player.setTeam(team);
            team.getPlayers().add(player);

            // Salva il giocatore, che aggiornerà anche la relazione nel database
            playerRepository.save(player);
            return Optional.of(team);
        } else {
            return Optional.empty();
        }
    }


    /**
     * Sposta un giocatore esistente in un'altra  squadra.
     * @param teamName Il nome della nuova squadra.
     * @param firstName Il nome del giocatore.
     * @param lastName Il cognome del giocatore.
     * @return Un Optional contenente la squadra aggiornata se trovata, altrimenti vuoto.
     */
    @Transactional
    public Optional<Team> movePlayerToTeamByName(String teamName, String firstName, String lastName) {
        Optional<Player> playerOpt = playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(lastName, firstName);
        Optional<Team> newTeamOpt = teamRepository.findByNameIgnoreCase(teamName);

        if (playerOpt.isPresent() && newTeamOpt.isPresent()) {
            Player player = playerOpt.get();
            Team oldTeam = player.getTeam();
            Team newTeam = newTeamOpt.get();

            if (oldTeam != null && !oldTeam.equals(newTeam)) {
                oldTeam.getPlayers().remove(player);
                teamRepository.save(oldTeam); // buona pratica
            }

            player.setTeam(newTeam);
            newTeam.getPlayers().add(player);

            playerRepository.save(player);
            teamRepository.save(newTeam);

            return Optional.of(newTeam);
        }

        return Optional.empty();
    }


    /**
     * Rimuove un giocatore da una squadra esistente tramite id
     * Nota: Per rimuovere un giocatore, è necessario che il giocatore sia già gestito
     * dal suo repository e poi rimosso dalla lista della squadra.
     * @param teamId L'ID della squadra.
     * @param playerId L'ID del giocatore da rimuovere.
     * @return Un Optional contenente la squadra aggiornata se trovata, altrimenti vuoto.
     */
    public Optional<Team> removePlayerFromTeam(Long teamId, Long playerId) {
        Optional<Team> teamOpt = teamRepository.findById(teamId);
        Optional<Player> playerOpt = playerRepository.findById(playerId);

        if (teamOpt.isEmpty() || playerOpt.isEmpty()) {
            return Optional.empty();
        }

        Team team = teamOpt.get();
        Player player = playerOpt.get();

        // Verifica che il player appartenga davvero a questa squadra
        if (player.getTeam() == null || !player.getTeam().getId().equals(team.getId())) {
            return Optional.empty(); // Player non appartiene a questa squadra
        }

        // Dissocia il player dalla squadra (ma NON lo elimina)
        
        player.setTeam(null);              // ← dissocia il team
        playerRepository.save(player);     // salva il player aggiornato
        team.getPlayers().removeIf(p -> p.getId().equals(player.getId()));
 // ← aggiorna la lista della squadra
        teamRepository.save(team);         // salva la squadra aggiornata

        return Optional.of(team);
    }

    /**
     * Rimuove giocatore da una squadra tramite il nome della squadra e il nome del giocatore
     * @param name
     * @param lastName
     * @param firstName
     * @return
     */
    public Optional<Team> removePlayerByName(String name, String lastName, String firstName) {
    Optional<Team> teamOpt = teamRepository.findByNameIgnoreCase(name);
    Optional<Player> playerOpt = playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(lastName, firstName);

    if (teamOpt.isEmpty() || playerOpt.isEmpty()) {
        return Optional.empty();
    }

    Team team = teamOpt.get();
    Player player = playerOpt.get();

    if (player.getTeam() == null || !player.getTeam().getId().equals(team.getId())) {
        return Optional.empty();
    }

    player.setTeam(null);
    playerRepository.save(player);

    team.getPlayers().removeIf(p -> p.getId().equals(player.getId()));
    teamRepository.save(team);

    return Optional.of(team);
    }

}
