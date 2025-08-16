// src/main/java/com/mycompany/dto/LoginRequest.java
package com.mycompany.dto;

/**
 * Data Transfer Object (DTO) per le credenziali di login.
 * Utilizzato per mappare il corpo della richiesta di login.
 */
public class LoginRequest {

    private String username;
    private String password;

    public LoginRequest() {
    }

    public LoginRequest(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
