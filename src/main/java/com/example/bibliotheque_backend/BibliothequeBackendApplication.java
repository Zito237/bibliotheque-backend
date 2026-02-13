package com.example.bibliotheque_backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
@OpenAPIDefinition(
        info = @Info(
                title = "API de Gestion de Bibliothèque",
                version = "1.0.0",
                description = "API REST pour la gestion complète d'une bibliothèque",
                contact = @Contact(
                        name = "Support Bibliothèque",
                        email = "bertrandtafempa@gmail.com"
                        // url = "https://bibliotheque.com"
                )
                // license = @License(
                //         name = "Apache 2.0",
                //         url = "https://www.apache.org/licenses/LICENSE-2.0"
                // )
        )
)
@SpringBootApplication
public class BibliothequeBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(BibliothequeBackendApplication.class, args);
	}

}
