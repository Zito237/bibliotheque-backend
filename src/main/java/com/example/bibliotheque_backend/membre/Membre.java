package com.example.bibliotheque_backend.membre;

import com.example.bibliotheque_backend.emprunt.Emprunt;
import com.example.bibliotheque_backend.reservation.Reservation;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "membres")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Membre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String numero;

    @Column(nullable = false, length = 50)
    private String nom;

    @Column(nullable = false, length = 50)
    private String prenom;

    @Column(nullable = false, unique = true, length = 100)
    private String email;

    @Column(length = 20)
    private String telephone;

    @Column(length = 200)
    private String adresse;

    @Column(length = 100)
    private String ville;

    @Column(name = "code_postal", length = 10)
    private String codePostal;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription;

    @Builder.Default
    private Boolean actif = true;

    @Column(name = "penalites_total", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal penalitesTotal = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Version
    private Integer version;

    // Relations
    @OneToMany(mappedBy = "membre", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Emprunt> emprunts = new ArrayList<>();

    @OneToMany(mappedBy = "membre", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<Reservation> reservations = new ArrayList<>();

    // Méthodes utilitaires
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    public void ajouterPenalite(BigDecimal montant) {
        this.penalitesTotal = this.penalitesTotal.add(montant);
    }

    public void payerPenalites(BigDecimal montant) {
        this.penalitesTotal = this.penalitesTotal.subtract(montant).max(BigDecimal.ZERO);
    }

    public boolean peutEmprunter() {
        if (!this.actif) return false;

        long empruntsEnCours = this.emprunts.stream()
                .filter(e -> e.getStatut() == Emprunt.StatutEmprunt.EN_COURS)
                .count();

        return empruntsEnCours < 5; // Limite de 5 emprunts maximum
    }

    public long getNombreEmpruntsEnCours() {
        return this.emprunts.stream()
                .filter(e -> e.getStatut() == Emprunt.StatutEmprunt.EN_COURS)
                .count();
    }

    public long getNombreEmpruntsEnRetard() {
        return this.emprunts.stream()
                .filter(e -> e.getStatut() == Emprunt.StatutEmprunt.EN_RETARD)
                .count();
    }

    public long getNombreReservationsActives() {
        return this.reservations.stream()
                .filter(r -> r.getStatut() == Reservation.StatutReservation.ACTIVE ||
                        r.getStatut() == Reservation.StatutReservation.EN_ATTENTE)
                .count();
    }
}