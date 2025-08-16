package com.mycompany.datamodel;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Entità che rappresenta una squadra.
 */
@Entity
@Table(name = "teams") // Specifica il nome della tabella nel database
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Generazione automatica dell'ID
    private Long id;

    @Column(nullable = false, unique = true) // Il nome della squadra deve essere unico
    private String name;

    // Relazione One-to-Many: una squadra può avere molti giocatori.
    // mappedBy indica il campo nell'entità Player che possiede la relazione (es. team_id nel Player)
    // CascadeType.ALL significa che le operazioni (persist, remove, merge, refresh, detach)
    // sulla squadra si propagheranno anche ai giocatori associati.
    // orphanRemoval = true significa che se un giocatore viene rimosso dalla lista,
    // verrà eliminato anche dal database.
    @OneToMany(mappedBy= "team")
    //@JoinColumn(name = "team_id") // Specifica la colonna di join nella tabella 'players'
    @JsonIgnore
    private List<Player> players = new ArrayList<>();

    // Costruttore di default richiesto da JPA
    public Team() {
    }

    public Team(String name) {
        this.name = name;
    }

    // Getter e Setter
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<Player> getPlayers() {
        return players;
    }

    public void setPlayers(List<Player> players) {
        this.players = players;
    }

    /**
     * Aggiunge un giocatore alla squadra.
     * @param player Il giocatore da aggiungere.
     */
    public void addPlayer(Player player) {
        this.players.add(player);
        player.setTeam(this);
    }

    /**
     * Rimuove un giocatore dalla squadra.
     * @param player Il giocatore da rimuovere.
     */
    public void removePlayer(Player player) {
        players.remove(player);
        player.setTeam(null);
    }

    @Override
    public String toString() {
        return "Team{" +
               "id=" + id +
               ", name='" + name + '\'' +
               ", players=" + players.size() + " players" +
               '}';
    }
}
