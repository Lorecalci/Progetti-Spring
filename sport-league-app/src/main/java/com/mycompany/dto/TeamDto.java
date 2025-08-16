package com.mycompany.dto;

import java.util.List;

public class TeamDto {

    private Long id;
    private String name;
    private List<PlayerDto> players;

    public TeamDto() {}

    public TeamDto(Long id, String name, List<PlayerDto> players) {
        this.id = id;
        this.name = name;
        this.players = players;
    }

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

    public List<PlayerDto> getPlayers() {
        return players;
    }

    public void setPlayers(List<PlayerDto> players) {
        this.players = players;
    }
}
