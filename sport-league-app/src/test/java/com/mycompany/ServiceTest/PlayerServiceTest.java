package com.mycompany.ServiceTest;

import com.mycompany.datamodel.Player;
import com.mycompany.datamodel.Team;
import com.mycompany.service.PlayerService;
import com.mycompany.dto.PlayerDto;
import com.mycompany.repository.PlayerRepository;
import com.mycompany.repository.TeamRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension; // Manteniamo MockitoExtension per altre utilità di Mockito
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.boot.test.mock.mockito.MockBean; // Nuovo import per @MockBean
import org.springframework.beans.factory.annotation.Autowired; // Import per @Autowired

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Classe di test per PlayerService.
 * Utilizza @MockBean per mockare i repository all'interno del contesto SpringBootTest.
 * ActiveProfiles("test") può essere usato per caricare una configurazione specifica per i test (es. H2 in-memory).
 */
@SpringBootTest // Carica un contesto Spring Boot completo o parziale
@ExtendWith(MockitoExtension.class) // Mantenuto per coerenza, ma @MockBean è gestito da Spring
@ActiveProfiles("test") // Attiva il profilo 'test' per l'applicazione
public class PlayerServiceTest {

    // Utilizziamo @MockBean per mockare i repository all'interno del contesto Spring.
    // Spring creerà un mock di PlayerRepository e lo inietterà dove PlayerRepository è richiesto.
    @MockBean
    private PlayerRepository playerRepository;

    // Utilizziamo @MockBean per mockare TeamRepository.
    @MockBean
    private TeamRepository teamRepository;

    // Con @SpringBootTest, Spring inietterà l'istanza "reale" di PlayerService
    // e vi inietterà i mock creati con @MockBean.
    // Usiamo @Autowired direttamente sul campo per l'iniezione.
    @Autowired // <--- Modifica qui: Iniezione diretta di PlayerService
    private PlayerService playerService;

    // Rimosso il metodo setter @Autowired, ora l'iniezione è diretta sul campo.
    // @org.springframework.beans.factory.annotation.Autowired
    // public void setPlayerService(PlayerService playerService) {
    //     this.playerService = playerService;
    // }

    private Player player1;
    private Player player2;
    private Team team1;
    private Team team2;
    private PlayerDto playerDto;
    private PlayerDto playerDtoUpdate;

    @BeforeEach // Questo metodo viene eseguito prima di ogni test
    void setUp() {
        // Reset dei mock prima di ogni test per garantire l'isolamento
        reset(playerRepository, teamRepository);

        // Inizializza gli oggetti Team
        team1 = new Team("Squadra A");
        team2 = new Team("Squadra B");

        // Inizializza gli oggetti Player
        player1 = new Player("Mario", "Rossi", 10);
        player2 = new Player("Luigi", "Verdi", 7);


        // Inizializza un PlayerDto per la creazione
        playerDto = new PlayerDto("Squadra A", "Paolo", "Bianchi", 5);

        // Inizializza un PlayerDto per l'aggiornamento
        playerDtoUpdate = new PlayerDto("Squadra B", "Marco", "Neri", 11);
    }

    @Test
    void testGetAllPlayers() {
        // Definisci il comportamento del mock: quando findAll() viene chiamato, restituisci una lista di giocatori
        when(playerRepository.findAll()).thenReturn(Arrays.asList(player1, player2));

        // Chiama il metodo del servizio
        List<Player> players = playerService.getAllPlayers();

        // Verifica i risultati
        assertNotNull(players);
        assertEquals(2, players.size());
        assertTrue(players.contains(player1));
        assertTrue(players.contains(player2));

        // Verifica che il metodo findAll() sia stato chiamato sul repository
        verify(playerRepository, times(1)).findAll();
    }

    @Test
    void testGetPlayerByIdFound() {
        // Definisci il comportamento del mock: quando findById(1L) viene chiamato, restituisci Optional con player1
        when(playerRepository.findById(1L)).thenReturn(Optional.of(player1));

        // Chiama il metodo del servizio
        Optional<Player> foundPlayer = playerService.getPlayerById(1L);

        // Verifica i risultati
        assertTrue(foundPlayer.isPresent());
        assertEquals(player1, foundPlayer.get());

        // Verifica che il metodo findById() sia stato chiamato
        verify(playerRepository, times(1)).findById(1L);
    }

    @Test
    void testGetPlayerByIdNotFound() {
        // Definisci il comportamento del mock: quando findById(qualsiasi Long) viene chiamato, restituisci Optional vuoto
        when(playerRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Chiama il metodo del servizio
        Optional<Player> foundPlayer = playerService.getPlayerById(99L); // ID che non esiste

        // Verifica i risultati
        assertFalse(foundPlayer.isPresent());

        // Verifica che il metodo findById() sia stato chiamato
        verify(playerRepository, times(1)).findById(99L);
    }

    @Test
    void testGetPlayerByFullNameFound() {
        // Definisci il comportamento del mock
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Rossi", "Mario"))
                .thenReturn(Optional.of(player1));

        // Chiama il metodo del servizio
        Optional<Player> foundPlayer = playerService.getPlayerByFullName("Rossi", "Mario");

        // Verifica i risultati
        assertTrue(foundPlayer.isPresent());
        assertEquals(player1, foundPlayer.get());
        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Rossi", "Mario");
    }

    @Test
    void testGetPlayerByFullNameNotFound() {
        // Definisci il comportamento del mock
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(anyString(), anyString()))
                .thenReturn(Optional.empty());

        // Chiama il metodo del servizio
        Optional<Player> foundPlayer = playerService.getPlayerByFullName("Sconosciuto", "Giocatore");

        // Verifica i risultati
        assertFalse(foundPlayer.isPresent());
        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Sconosciuto", "Giocatore");
    }

    @Test
    void testSavePlayer() {
        // Definisci il comportamento del mock: quando save(qualsiasi Player) viene chiamato, restituisci lo stesso player
        when(playerRepository.save(any(Player.class))).thenReturn(player1);

        // Chiama il metodo del servizio
        Player savedPlayer = playerService.savePlayer(player1);

        // Verifica i risultati
        assertNotNull(savedPlayer);
        assertEquals(player1.getFirstName(), savedPlayer.getFirstName());

        // Verifica che il metodo save() sia stato chiamato
        verify(playerRepository, times(1)).save(player1);
    }

    @Test
    void testCreatePlayerFromDTOSuccess() {
        // Definisci il comportamento dei mock
        when(teamRepository.findByNameIgnoreCase("Squadra A")).thenReturn(Optional.of(team1));
        when(playerRepository.save(any(Player.class))).thenAnswer(invocation -> {
            Player p = invocation.getArgument(0);
            p.setId(3L); // Simula l'ID generato dal database
            return p;
        });

        // Chiama il metodo del servizio
        Player createdPlayer = playerService.createPlayerFromDTO(playerDto);

        // Verifica i risultati
        assertNotNull(createdPlayer);
        assertEquals("Paolo", createdPlayer.getFirstName());
        assertEquals("Bianchi", createdPlayer.getLastName());
        assertEquals(5, createdPlayer.getNumber());
        assertEquals(team1, createdPlayer.getTeam());
        assertNotNull(createdPlayer.getId()); // Verifica che l'ID sia stato impostato

        // Verifica che i metodi dei repository siano stati chiamati
        verify(teamRepository, times(1)).findByNameIgnoreCase("Squadra A");
        verify(playerRepository, times(1)).save(any(Player.class));
    }

    @Test
    void testCreatePlayerFromDTOThrowsExceptionWhenTeamNotFound() {
        // Definisci il comportamento del mock: team non trovato
        when(teamRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());

        // Verifica che venga lanciata l'eccezione
        Exception exception = assertThrows(EntityNotFoundException.class, () -> {
            playerService.createPlayerFromDTO(playerDto);
        });

        // Verifica il messaggio dell'eccezione
        assertTrue(exception.getMessage().contains("Team non trovato con id: Squadra A"));

        // Verifica che playerRepository.save() non sia stato chiamato
        verify(playerRepository, never()).save(any(Player.class));
    }

    @Test
    void testUpdatePlayerThrowsExceptionWhenPlayerNotFound() {
        // Definisci il comportamento del mock: player non trovato
        when(playerRepository.findById(anyLong())).thenReturn(Optional.empty());

        // Verifica che venga lanciata l'eccezione
        Exception exception = assertThrows(EntityNotFoundException.class, () -> {
            playerService.updatePlayer(99L, playerDtoUpdate);
        });

        // Verifica il messaggio dell'eccezione
        assertTrue(exception.getMessage().contains("Player not found"));

        // Verifica che teamRepository.findByNameIgnoreCase() e playerRepository.save() non siano stati chiamati
        verify(teamRepository, never()).findByNameIgnoreCase(anyString());
        verify(playerRepository, never()).save(any(Player.class));
    }

    @Test
    void testUpdatePlayerThrowsExceptionWhenTeamNotFound() {
        // Definisci il comportamento dei mock: player trovato, ma team non trovato
        when(playerRepository.findById(1L)).thenReturn(Optional.of(player1));
        when(teamRepository.findByNameIgnoreCase(anyString())).thenReturn(Optional.empty());

        // Verifica che venga lanciata l'eccezione
        Exception exception = assertThrows(EntityNotFoundException.class, () -> {
            playerService.updatePlayer(1L, playerDtoUpdate);
        });

        // Verifica il messaggio dell'eccezione
        assertTrue(exception.getMessage().contains("Team not found"));

        // Verifica che playerRepository.save() non sia stato chiamato
        verify(playerRepository, never()).save(any(Player.class));
    }

    @Test
    void testDeletePlayerSuccess() {
        // Definisci il comportamento del mock: player esiste
        when(playerRepository.existsById(1L)).thenReturn(true);
        doNothing().when(playerRepository).deleteById(1L); // Simula l'eliminazione

        // Chiama il metodo del servizio
        boolean deleted = playerService.deletePlayer(1L);

        // Verifica i risultati
        assertTrue(deleted);

        // Verifica che i metodi dei repository siano stati chiamati
        verify(playerRepository, times(1)).existsById(1L);
        verify(playerRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeletePlayerNotFound() {
        // Definisci il comportamento del mock: player non esiste
        when(playerRepository.existsById(anyLong())).thenReturn(false);

        // Chiama il metodo del servizio
        boolean deleted = playerService.deletePlayer(99L);

        // Verifica i risultati
        assertFalse(deleted);

        // Verifica che i metodi dei repository siano stati chiamati
        verify(playerRepository, times(1)).existsById(99L);
        verify(playerRepository, never()).deleteById(anyLong()); // deleteById non deve essere chiamato
    }

    @Test
    void testDeletePlayerByFullNameSuccess() {
        // Definisci il comportamento del mock
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Rossi", "Mario"))
                .thenReturn(Optional.of(player1));
        doNothing().when(playerRepository).delete(player1);

        // Chiama il metodo del servizio
        boolean deleted = playerService.deletePlayerByFullName("Rossi", "Mario");

        // Verifica i risultati
        assertTrue(deleted);
        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Rossi", "Mario");
        verify(playerRepository, times(1)).delete(player1);
    }

    @Test
    void testDeletePlayerByFullNameNotFound() {
        // Definisci il comportamento del mock
        when(playerRepository.findByLastNameIgnoreCaseAndFirstNameIgnoreCase(anyString(), anyString()))
                .thenReturn(Optional.empty());
        boolean deleted = playerService.deletePlayerByFullName("Sconosciuto", "Giocatore");
        assertFalse(deleted);
        verify(playerRepository, times(1)).findByLastNameIgnoreCaseAndFirstNameIgnoreCase("Sconosciuto", "Giocatore");
        verify(playerRepository, never()).delete(any(Player.class));
    }

    @Test
    void testConvertToDto() {
        PlayerDto dto = playerService.convertToDto(player1);
        assertNotNull(dto);
        assertEquals("Mario", dto.getFirstName());
        assertEquals("Rossi", dto.getLastName());
        assertEquals(10, dto.getNumber());
    }

    @Test
    void testConvertToDtoPlayerWithoutTeam() {
        Player playerWithoutTeam = new Player("Luca", "Neri", 15);
        PlayerDto dto = playerService.convertToDto(playerWithoutTeam);
        assertNotNull(dto);
        assertNull(dto.getNameTeam());
        assertEquals("Luca", dto.getFirstName());
    }

    @Test
    void testConvertFromDto() {
        Player convertedPlayer = playerService.convertFromDto(playerDto);
        assertNotNull(convertedPlayer);
        assertNull(convertedPlayer.getId());
        assertEquals("Paolo", convertedPlayer.getFirstName());
        assertEquals("Bianchi", convertedPlayer.getLastName());
        assertEquals(5, convertedPlayer.getNumber());
        assertNull(convertedPlayer.getTeam());
    }
}
