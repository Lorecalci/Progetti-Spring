
package com.mycompany.dto;

public class PlayerDto{

    private String teamName;  
    private String firstName;
    private String lastName;
    private Integer number;


    public PlayerDto(String teamName, String firstName, String lastName, Integer number){
        this.teamName = teamName;
        this.firstName = firstName;
        this.lastName = lastName;
        this.number = number;
    }

    public String getNameTeam() {
    return teamName;
}

public void setNameTeam(String teamName) {
    this.teamName = teamName;
}

public String getFirstName() {
    return firstName;
}

public void setFirstName(String firstName) {
    this.firstName = firstName;
}

public String getLastName() {
    return lastName;
}

public void setLastName(String lastName) {
    this.lastName = lastName;
}

public Integer getNumber() {
    return number;
}

public void setNumber(Integer number) {
    this.number = number;
}

}