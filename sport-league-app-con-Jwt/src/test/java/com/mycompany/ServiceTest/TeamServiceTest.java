package com.mycompany.ServiceTest;
import com.mycompany.datamodel.Player;
import com.mycompany.datamodel.Team;
import com.mycompany.service.TeamService;
import com.mycompany.dto.PlayerDto;
import com.mycompany.dto.TeamDto;
import com.mycompany.repository.PlayerRepository;
import com.mycompany.repository.TeamRepository;
//import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

/**
 * Classe di test per TeamService.
 * Utilizza @MockBean per mockare i repository all'interno del contesto SpringBootTest.
 * ActiveProfiles("test") può essere usato per caricare una configurazione specifica per i test (es. H2 in-memory).
 */
@SpringBootTest
@ExtendWith(MockitoExtension.class)
@ActiveProfiles("test")
public class TeamServiceTest {

    @MockBean
    private TeamRepository teamRepository;

    @MockBean
    private PlayerRepository playerRepository;

    @Autowired
    private TeamService teamService;

    private Team team1;
    private Team team2;
    private Player player1;
    private Player player2;
    private TeamDto teamDto;
    private TeamDto teamDtoWithPlayers;

    @BeforeEach
    void setUp() {
        // Reset dei mock prima di ogni test per garantire l'isolamento
        reset(teamRepository, playerRepository);

        // Inizializza gli oggetti Team
        team1 = new Team("Squadra Alpha");
        team2 = new Team("Squadra Beta");

        // Simula l'assegnazione degli ID dopo il salvataggio (autogenerato)
        team1.setId(1L); // Assegna un ID per il test
        team2.setId(2L); // Assegna un ID per il test

        // Inizializza gli oggetti Player
        player1 = new Player("Giocatore", "Uno", 1);
        player1.setId(101L); // Assegna un ID per il test
        player2 = new Player("Giocatore", "Due", 2);
        player2.setId(102L); // Assegna un ID per il test

        // Associa i player al team e viceversa per coerenza bidirezionale
        // Questo è cruciale per i test che accedono a player.getTeam().getId()
        player1.setTeam(team1);
        player2.setTeam(team1);
        team1.setPlayers(new ArrayList<>(Arrays.asList(player1, player2)));


        // Inizializza TeamDto
        teamDto = new TeamDto(null, "Nuova Squadra", Collections.emptyList());

        // Inizializza TeamDto con giocatori per test di conversione o creazione
        List<PlayerDto> playerDtos = Arrays.asList(
                new PlayerDto("Squadra Alpha", "Giocatore", "Uno", 1),
                new PlayerDto("Squadra Alpha", "Giocatore", "Due", 2)
        );
        teamDtoWithPlayers = new TeamDto(null, "Squadra Alpha", playerDtos);
    }

    @Test
    void testConvertToDto() {
        TeamDto convertedDto = teamService.convertToDto(team1);

        assertNotNull(convertedDto);
        assertEquals(team1.getId(), convertedDto.getId());
        assertEquals(team1.getName(), convertedDto.getName());
        assertNotNull(convertedDto.getPlayers());
        assertEquals(2, convertedDto.getPlayers().size());
        assertEquals(player1.getFirstName(), convertedDto.getPlayers().get(0).getFirstName());
        assertEquals(player1.getTeam().getName(), convertedDto.getPlayers().get(0).getNameTeam());
    }

    @Test
    void testConvertToEntity() {
        Team convertedEntity = teamService.convertToEntity(teamDtoWithPlayers);

        assertNotNull(convertedEntity);
        assertEquals(teamDtoWithPlayers.getName(), convertedEntity.getName());
        assertNotNull(convertedEntity.getPlayers());
        assertEquals(2, convertedEntity.getPlayers().size());
        assertEquals(teamDtoWithPlayers.getPlayers().get(0).getFirstName(), convertedEntity.getPlayers().get(0).getFirstName());
        assertEquals(convertedEntity, convertedEntity.getPlayers().get(0).getTeam()); // Verifica che il team sia associato
    }

    @Test
    void testGetAllTeams() {
        when(teamRepository.findAll()).thenReturn(Arrays.asList(team1, team2));

        List<Team> teams = teamService.getAllTeams();

        assertNotNull(teams);
        assertEquals(2, teams.size());
        assertTrue(teams.contains(team1));
        assertTrue(teams.contains(team2));
        verify(teamRepository, times(1)).findAll();
    }

    @Test
    void testGetTeamByIdFound() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team1));

        Optional<Team> foundTeam = teamService.getTeamById(1L);

        assertTrue(foundTeam.isPresent());
        assertEquals(team1, foundTeam.get());
        verify(teamRepository, times(1)).findById(1L);
    }

    @Test
    void testGetTeamByIdNotFound() {
        when(teamRepository.findById(anyLong())).thenReturn(Optional.empty());

        Optional<Team> foundTeam = teamService.getTeamById(99L);

        assertFalse(foundTeam.isPresent());
        verify(teamRepository, times(1)).findById(99L);
    }

    @Test
    void testGetTeamByNameFound() {
        when(teamRepository.findByNameIgnoreCase("Squadra Alpha")).thenReturn(Optional.of(team1));

        Optional<Team> foundTeam = teamService.getTeamByName("Squadra Alpha");

        assertTrue(foundTeam.isPresent());
        assertEquals(team1, foundTeam.get());
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Alpha");
    }

    @Test
    void testGetTeamByNameNotFound() {
        when(teamRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());

        Optional<Team> foundTeam = teamService.getTeamByName("Squadra Inesistente");

        assertFalse(foundTeam.isPresent());
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Inesistente");
    }

    @Test
    void testSaveTeam() {
        when(teamRepository.save(any(Team.class))).thenReturn(team1);

        Team savedTeam = teamService.saveTeam(team1);

        assertNotNull(savedTeam);
        assertEquals(team1.getName(), savedTeam.getName());
        verify(teamRepository, times(1)).save(team1);
    }

    @Test
    void testUpdateTeamSuccess() {
        Team updatedDetails = new Team("Nome Aggiornato");
        // Assegna un ID a updatedDetails per simulare un'entità persistita
        updatedDetails.setId(1L);
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team1));
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> {
            Team teamToSave = invocation.getArgument(0);
            teamToSave.setId(1L); // Assicurati che l'ID sia mantenuto
            return teamToSave;
        });

        Optional<Team> updatedTeam = teamService.updateTeam(1L, updatedDetails);

        assertTrue(updatedTeam.isPresent());
        assertEquals("Nome Aggiornato", updatedTeam.get().getName());
        verify(teamRepository, times(1)).findById(1L);
        verify(teamRepository, times(1)).save(team1); // team1 è l'oggetto originale aggiornato
    }

    @Test
    void testUpdateTeamNotFound() {
        Team updatedDetails = new Team("Nome Aggiornato");
        when(teamRepository.findById(anyLong())).thenReturn(Optional.empty());

        Optional<Team> updatedTeam = teamService.updateTeam(99L, updatedDetails);

        assertFalse(updatedTeam.isPresent());
        verify(teamRepository, times(1)).findById(99L);
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void testDeleteTeamSuccess() {
        when(teamRepository.findById(1L)).thenReturn(Optional.of(team1));
        // Simula il salvataggio dei giocatori con team=null
        when(playerRepository.saveAll(anyList())).thenReturn(Arrays.asList(player1, player2));
        doNothing().when(teamRepository).delete(team1);

        boolean deleted = teamService.deleteTeam(1L);

        assertTrue(deleted);
        verify(teamRepository, times(1)).findById(1L);
        // Cast esplicito a List<Player> per accedere a stream() e size()
        verify(playerRepository, times(1)).saveAll(argThat(playersArg -> {
            List<Player> players = (List<Player>) playersArg; // Cast qui
            return players.stream().allMatch(p -> p.getTeam() == null) && players.size() == 2;
        }));
        verify(teamRepository, times(1)).delete(team1);
    }

    @Test
    void testDeleteTeamNotFound() {
        when(teamRepository.findById(anyLong())).thenReturn(Optional.empty());

        boolean deleted = teamService.deleteTeam(99L);

        assertFalse(deleted);
        verify(teamRepository, times(1)).findById(99L);
        verify(playerRepository, never()).saveAll(anyList());
        verify(teamRepository, never()).delete(any(Team.class));
    }

    @Test
    void testDeleteTeamByNameSuccess() {
        when(teamRepository.findByNameIgnoreCase("Squadra Alpha")).thenReturn(Optional.of(team1));
        when(playerRepository.saveAll(anyList())).thenReturn(Arrays.asList(player1, player2));
        doNothing().when(teamRepository).delete(team1);

        boolean deleted = teamService.deleteTeamByName("Squadra Alpha");

        assertTrue(deleted);
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Alpha");
        // Cast esplicito a List<Player> per accedere a stream() e size()
        verify(playerRepository, times(1)).saveAll(argThat(playersArg -> {
            List<Player> players = (List<Player>) playersArg; // Cast qui
            return players.stream().allMatch(p -> p.getTeam() == null) && players.size() == 2;
        }));
        verify(teamRepository, times(1)).delete(team1);
    }

    @Test
    void testDeleteTeamByNameNotFound() {
        when(teamRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());

        boolean deleted = teamService.deleteTeamByName("Squadra Inesistente");

        assertFalse(deleted);
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Inesistente");
        verify(playerRepository, never()).saveAll(anyList());
        verify(teamRepository, never()).delete(any(Team.class));
    }

    @Test
    void testMovePlayerToTeamByNameSuccess() {
        Team newTeam = new Team("Squadra Gamma");
        newTeam.setId(3L); // Assegna ID per il test

        Player playerToMove = new Player("Giocatore", "Tre", 3);
        playerToMove.setId(103L); // Assegna ID per il test
        playerToMove.setTeam(team1); // Il giocatore è inizialmente in team1
        team1.getPlayers().add(playerToMove); // Aggiungi il giocatore alla lista di team1

        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Tre", "Giocatore"))
                .thenReturn(Optional.of(playerToMove));
        when(teamRepository.findByNameIgnoreCase("Squadra Gamma")).thenReturn(Optional.of(newTeam));
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(playerRepository.save(any(Player.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Team> result = teamService.movePlayerToTeamByName("Squadra Gamma", "Giocatore", "Tre");

        assertTrue(result.isPresent());
        assertEquals(newTeam, result.get());
        assertEquals(newTeam, playerToMove.getTeam()); // Verifica che il giocatore sia ora nel nuovo team
        assertFalse(team1.getPlayers().contains(playerToMove)); // Verifica che sia stato rimosso dal vecchio team

        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Tre", "Giocatore");
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Gamma");
        verify(teamRepository, times(1)).save(team1); // Salvataggio del vecchio team (rimozione giocatore)
        verify(playerRepository, times(1)).save(playerToMove); // Salvataggio del giocatore con nuovo team
        verify(teamRepository, times(1)).save(newTeam); // Salvataggio del nuovo team (aggiunta giocatore)
    }

    @Test
    void testMovePlayerToTeamByNamePlayerNotFound() {
        // Mock: il giocatore non viene trovato
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(anyString(), anyString()))
                .thenReturn(Optional.empty());

        Optional<Team> result = teamService.movePlayerToTeamByName("Squadra Gamma", "Giocatore", "Inesistente");

        assertFalse(result.isPresent());
        verify(teamRepository, times(1)).findByNameIgnoreCase(anyString()); // Verifica che sia stato chiamato una volta
        verify(playerRepository, never()).save(any(Player.class));
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void testMovePlayerToTeamByNameNewTeamNotFound() {
        // Assicurati che player1 abbia un ID e un team associato per il setup di questo test
        player1.setId(101L); // Assegna ID
        player1.setTeam(team1); // Assegna team

        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Uno", "Giocatore"))
                .thenReturn(Optional.of(player1));
        when(teamRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());

        Optional<Team> result = teamService.movePlayerToTeamByName("Squadra Inesistente", "Giocatore", "Uno");

        assertFalse(result.isPresent());
        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Uno", "Giocatore");
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Inesistente");
        verify(playerRepository, never()).save(any(Player.class));
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void testMovePlayerToTeamByNameSameTeam() {
        // Simula il caso in cui il giocatore è già nel team di destinazione
        Player playerInTeam1 = new Player("Giocatore", "Uno", 1);
        playerInTeam1.setId(101L); // Assegna ID per il test
        playerInTeam1.setTeam(team1); // Assegna team per il test
        team1.setPlayers(new ArrayList<>(Arrays.asList(playerInTeam1))); // Assicurati che il team contenga il giocatore

        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Uno", "Giocatore"))
                .thenReturn(Optional.of(playerInTeam1));
        when(teamRepository.findByNameIgnoreCase("Squadra Alpha")).thenReturn(Optional.of(team1)); // Stessa squadra

        Optional<Team> result = teamService.movePlayerToTeamByName("Squadra Alpha", "Giocatore", "Uno");

        assertTrue(result.isPresent());
        assertEquals(team1, result.get());
        assertEquals(team1, playerInTeam1.getTeam()); // Il team del giocatore non cambia

        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Uno", "Giocatore");
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Alpha");
        // Il servizio chiama teamRepository.save(newTeam) anche se la squadra è la stessa.
        // newTeam in questo caso è team1.
        verify(teamRepository, times(1)).save(team1);
        verify(playerRepository, times(1)).save(playerInTeam1);
        // Nota: la logica del servizio salva sempre il player e il newTeam.
        // Se il player era già nel newTeam, oldTeam.getPlayers().remove(player) non fa nulla
        // e teamRepository.save(oldTeam) non viene chiamato.
        // newTeam.getPlayers().add(player) aggiunge solo se non presente (Set) o duplica (List),
        // ma in JPA la relazione è gestita dal lato @ManyToOne.
        // Qui ci aspettiamo che playerRepository.save(player) e teamRepository.save(newTeam) vengano chiamati.
    }


    @Test
    void testRemovePlayerFromTeamSuccess() {
        // Crea una nuova istanza di Team dedicata per questo test con un ID esplicito.
        Team testTeam = new Team("Squadra Test");
        testTeam.setId(1L); // Assegna un ID per questo test

        // Crea una nuova istanza di Player dedicata per questo test con un ID esplicito
        // e associa questo player alla testTeam (che ha un ID valido).
        Player playerToBeRemoved = new Player("Giocatore", "Uno", 1);
        playerToBeRemoved.setId(101L); // Assegna ID per questo test
        playerToBeRemoved.setTeam(testTeam); // Associa il team (che ha un ID)

        // Assicurati che la lista di giocatori del testTeam contenga questo giocatore per coerenza.
        testTeam.setPlayers(new ArrayList<>(Collections.singletonList(playerToBeRemoved)));


        // Mock le chiamate ai repository
        // Quando teamRepository.findById viene chiamato con l'ID di testTeam, restituisci testTeam.
        when(teamRepository.findById(testTeam.getId())).thenReturn(Optional.of(testTeam));
        // Quando playerRepository.findById viene chiamato con l'ID di playerToBeRemoved, restituisci playerToBeRemoved.
        when(playerRepository.findById(playerToBeRemoved.getId())).thenReturn(Optional.of(playerToBeRemoved));

        // Mock il comportamento di save per entrambi i repository.
        when(playerRepository.save(any(Player.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // Chiama il metodo del servizio
        Optional<Team> result = teamService.removePlayerFromTeam(testTeam.getId(), playerToBeRemoved.getId());

        // Verifica i risultati
        assertTrue(result.isPresent());
        assertEquals(testTeam, result.get());
        assertNull(playerToBeRemoved.getTeam()); // Verifica che il giocatore sia stato scollegato
        assertFalse(testTeam.getPlayers().contains(playerToBeRemoved)); // Verifica che sia stato rimosso dalla lista del team

        // Verifica le interazioni del repository
        verify(teamRepository, times(1)).findById(testTeam.getId());
        verify(playerRepository, times(1)).findById(playerToBeRemoved.getId());
        verify(playerRepository, times(1)).save(playerToBeRemoved);
        verify(teamRepository, times(1)).save(testTeam);
    }

    @Test
    void testRemovePlayerFromTeamTeamNotFound() {
        when(teamRepository.findById(anyLong())).thenReturn(Optional.empty());
        // Assicurati che player1 abbia un ID e un team associato per il setup di questo test
        player1.setId(101L);
        player1.setTeam(team1);
        when(playerRepository.findById(anyLong())).thenReturn(Optional.of(player1));

        Optional<Team> result = teamService.removePlayerFromTeam(99L, player1.getId());

        assertFalse(result.isPresent());
        verify(teamRepository, times(1)).findById(99L);
        verify(playerRepository, never()).save(any(Player.class));
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void testRemovePlayerFromTeamPlayerNotFound() {
        when(teamRepository.findById(anyLong())).thenReturn(Optional.of(team1));
        when(playerRepository.findById(anyLong())).thenReturn(Optional.empty());

        Optional<Team> result = teamService.removePlayerFromTeam(team1.getId(), 999L);

        assertFalse(result.isPresent());
        verify(teamRepository, times(1)).findById(team1.getId());
        verify(playerRepository, times(1)).findById(999L);
        verify(playerRepository, never()).save(any(Player.class));
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void testRemovePlayerFromTeamPlayerNotInThisTeam() {
        // Simula che player1 sia in team2, non in team1
        player1.setTeam(team2);
        team2.addPlayer(player1);

        when(teamRepository.findById(team1.getId())).thenReturn(Optional.of(team1));
        when(playerRepository.findById(player1.getId())).thenReturn(Optional.of(player1));

        Optional<Team> result = teamService.removePlayerFromTeam(team1.getId(), player1.getId());

        assertFalse(result.isPresent()); // Il giocatore non appartiene a team1
        verify(teamRepository, times(1)).findById(team1.getId());
        verify(playerRepository, times(1)).findById(player1.getId());
        verify(playerRepository, never()).save(any(Player.class));
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void testRemovePlayerByNameSuccess() {
        // Simula che player1 sia nel team1
        player1.setTeam(team1);
        team1.addPlayer(player1);

        when(teamRepository.findByNameIgnoreCase("Squadra Alpha")).thenReturn(Optional.of(team1));
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Uno", "Giocatore"))
                .thenReturn(Optional.of(player1));
        when(playerRepository.save(any(Player.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(teamRepository.save(any(Team.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Optional<Team> result = teamService.removePlayerByName("Squadra Alpha", "Uno", "Giocatore");

        assertTrue(result.isPresent());
        assertEquals(team1, result.get());
        assertNull(player1.getTeam()); // Verifica che il giocatore sia stato scollegato
        assertFalse(team1.getPlayers().contains(player1)); // Verifica che sia stato rimosso dalla lista del team

        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Alpha");
        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Uno", "Giocatore");
        verify(playerRepository, times(1)).save(player1);
        verify(teamRepository, times(1)).save(team1);
    }

    @Test
    void testRemovePlayerByNameTeamNotFound() {
        when(teamRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());
        // Assicurati che player1 abbia un ID e un team associato per il setup di questo test
        player1.setId(101L);
        player1.setTeam(team1);
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(anyString(), anyString()))
                .thenReturn(Optional.of(player1));

        Optional<Team> result = teamService.removePlayerByName("Squadra Inesistente", "Uno", "Giocatore");

        assertFalse(result.isPresent());
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Inesistente");
        verify(playerRepository, never()).save(any(Player.class));
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void testRemovePlayerByNamePlayerNotFound() {
        when(teamRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.of(team1));
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(anyString(), anyString()))
                .thenReturn(Optional.empty());

        Optional<Team> result = teamService.removePlayerByName("Squadra Alpha", "Inesistente", "Giocatore");

        assertFalse(result.isPresent());
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Alpha");
        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Inesistente", "Giocatore");
        verify(playerRepository, never()).save(any(Player.class));
        verify(teamRepository, never()).save(any(Team.class));
    }

    @Test
    void testRemovePlayerByNamePlayerNotInThisTeam() {
        // Simula che player1 sia in team2, non in team1
        player1.setTeam(team2);
        team2.addPlayer(player1);

        when(teamRepository.findByNameIgnoreCase("Squadra Alpha")).thenReturn(Optional.of(team1));
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Uno", "Giocatore"))
                .thenReturn(Optional.of(player1));

        Optional<Team> result = teamService.removePlayerByName("Squadra Alpha", "Uno", "Giocatore");

        assertFalse(result.isPresent()); // Il giocatore non appartiene a team1
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra Alpha");
        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Uno", "Giocatore");
        verify(playerRepository, never()).save(any(Player.class));
        verify(teamRepository, never()).save(any(Team.class));
    }
}
