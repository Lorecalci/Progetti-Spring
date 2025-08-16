package com.mycompany;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaRepositories("com.mycompany.repository")
@EntityScan(basePackages = "com.mycompany.datamodel")
@ComponentScan(basePackages = {
    "com.mycompany.league", // Includi il package della classe main
    "com.mycompany.controller",
    "com.mycompany.service",
    "com.mycompany.repository",
    "com.mycompany.datamodel" // O qualsiasi altro package che contenga le tue entità/modelli
})public class SportLeagueAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(SportLeagueAppApplication.class, args);
	}

}
