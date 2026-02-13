package com.example.bibliotheque_backend.reservation;

import com.example.bibliotheque_backend.livre.Livre;
import com.example.bibliotheque_backend.membre.Membre;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "reservations")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membre_id", nullable = false)
    private Membre membre;

    @Column(name = "date_reservation", nullable = false)
    private LocalDate dateReservation;

    @Column(name = "date_expiration", nullable = false)
    private LocalDate dateExpiration;

    @Column(name = "date_notification")
    private LocalDate dateNotification;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutReservation statut = StatutReservation.EN_ATTENTE;

    @Column(name = "position")
    private Integer position;

    @CreationTimestamp
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Version
    private Integer version;

    public enum StatutReservation {
        EN_ATTENTE,    // En attente que le livre soit disponible
        ACTIVE,        // Livre disponible, en attente que le membre vienne le chercher
        TERMINEE,      // Réservation terminée (livre emprunté)
        ANNULEE,       // Réservation annulée par le membre
        EXPIREE        // Réservation expirée (délai dépassé)
    }

    public boolean isExpiree() {
        return dateExpiration.isBefore(LocalDate.now()) &&
                (statut == StatutReservation.EN_ATTENTE || statut == StatutReservation.ACTIVE);
    }

    public boolean peutEtreNotifiee() {
        return statut == StatutReservation.ACTIVE &&
                dateNotification == null &&
                livre.getDisponible();
    }

    public boolean peutEtreEmpruntee() {
        return statut == StatutReservation.ACTIVE &&
                livre.getDisponible() &&
                !dateExpiration.isBefore(LocalDate.now());
    }
}