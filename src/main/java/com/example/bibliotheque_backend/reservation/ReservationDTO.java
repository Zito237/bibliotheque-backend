package com.example.bibliotheque_backend.reservation;

import com.example.bibliotheque_backend.livre.LivreDTO;
import com.example.bibliotheque_backend.membre.MembreDTO;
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
public class ReservationDTO {

    private Long id;

    private Long livreId;

    private LivreDTO livre;

    private Long membreId;

    private MembreDTO membre;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateReservation;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateExpiration;

    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate dateNotification;

    private Reservation.StatutReservation statut;

    private Integer position;

    // Champs calculés
    private Boolean expiree;
    private Boolean peutEtreNotifiee;
    private Boolean peutEtreEmpruntee;
    private String livreTitre;
    private String livreAuteur;
    private String membreNomComplet;
    private String membreEmail;
    private Boolean livreDisponible;

    public Boolean getExpiree() {
        if (dateExpiration == null) return false;
        return dateExpiration.isBefore(LocalDate.now()) &&
                (statut == Reservation.StatutReservation.EN_ATTENTE ||
                        statut == Reservation.StatutReservation.ACTIVE);
    }

    public Boolean getPeutEtreNotifiee() {
        return statut == Reservation.StatutReservation.ACTIVE &&
                dateNotification == null &&
                livre != null && livre.getDisponible();
    }

    public Boolean getPeutEtreEmpruntee() {
        return statut == Reservation.StatutReservation.ACTIVE &&
                livre != null && livre.getDisponible() &&
                dateExpiration != null && !dateExpiration.isBefore(LocalDate.now());
    }

    public Boolean getLivreDisponible() {
        return livre != null ? livre.getDisponible() : false;
    }
}
