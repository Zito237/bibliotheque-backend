package com.example.bibliotheque_backend.emprunt;

import com.example.bibliotheque_backend.livre.LivreDTO;
import com.example.bibliotheque_backend.membre.MembreDTO;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmpruntDTO {

    private Long id;

    private Long livreId;

    private LivreDTO livre;

    private Long membreId;

    private MembreDTO membre;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateEmprunt;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateRetourPrevue;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateRetourEffective;

    private Emprunt.StatutEmprunt statut;

    private Boolean prolonge;

    private BigDecimal penalite;

    // Champs calculés
    private Boolean enRetard;
    private Long joursDeRetard;
    private Boolean peutEtreProlonge;
    private String livreTitre;
    private String livreAuteur;
    private String membreNomComplet;
    private String membreEmail;

    public Boolean getEnRetard() {
        if (statut == Emprunt.StatutEmprunt.RETOURNE) return false;
        if (dateRetourEffective != null) {
            return dateRetourPrevue.isBefore(dateRetourEffective);
        }
        return dateRetourPrevue.isBefore(LocalDate.now());
    }

    public Long getJoursDeRetard() {
        if (dateRetourEffective != null) {
            return (long) dateRetourPrevue.until(dateRetourEffective).getDays();
        } else if (dateRetourPrevue.isBefore(LocalDate.now())) {
            return (long) dateRetourPrevue.until(LocalDate.now()).getDays();
        }
        return 0L;
    }

    public Boolean getPeutEtreProlonge() {
        return statut == Emprunt.StatutEmprunt.EN_COURS &&
                !prolonge &&
                !dateRetourPrevue.isBefore(LocalDate.now());
    }
}