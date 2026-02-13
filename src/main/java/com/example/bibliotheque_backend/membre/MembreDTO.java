package com.example.bibliotheque_backend.membre;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MembreDTO {

    private Long id;

    private String numero;

    private String nom;

    private String prenom;

    private String email;

    private String telephone;

    private String adresse;

    private String ville;

    private String codePostal;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateInscription;

    private Boolean actif;

    private Double penalitesTotal;

    // Champs calculés
    private String nomComplet;
    private Long nombreEmpruntsEnCours;
    private Long nombreEmpruntsEnRetard;
    private Long nombreReservationsActives;
    private Boolean peutEmprunter;

    public String getNomComplet() {
        return prenom + " " + nom;
    }
}
