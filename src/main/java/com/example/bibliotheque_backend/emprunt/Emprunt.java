package com.example.bibliotheque_backend.emprunt;

import com.example.bibliotheque_backend.livre.Livre;
import com.example.bibliotheque_backend.membre.Membre;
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

@Entity
@Table(name = "emprunts")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Emprunt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "livre_id", nullable = false)
    private Livre livre;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "membre_id", nullable = false)
    private Membre membre;

    @Column(name = "date_emprunt", nullable = false)
    private LocalDate dateEmprunt;

    @Column(name = "date_retour_prevue", nullable = false)
    private LocalDate dateRetourPrevue;

    @Column(name = "date_retour_effective")
    private LocalDate dateRetourEffective;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private StatutEmprunt statut = StatutEmprunt.EN_COURS;

    @Builder.Default
    private Boolean prolonge = false;

    @Column(precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal penalite = BigDecimal.ZERO;

    @CreationTimestamp
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Version
    private Integer version;

    public enum StatutEmprunt {
        EN_COURS,
        EN_RETARD,
        RETOURNE,
        PROLONGE
    }

    public boolean estEnRetard() {
        return dateRetourEffective == null &&
                dateRetourPrevue.isBefore(LocalDate.now()) &&
                statut != StatutEmprunt.RETOURNE;
    }

    public long getJoursDeRetard() {
        if (dateRetourEffective != null) {
            return dateRetourPrevue.until(dateRetourEffective).getDays();
        } else if (dateRetourPrevue.isBefore(LocalDate.now())) {
            return dateRetourPrevue.until(LocalDate.now()).getDays();
        }
        return 0;
    }

    public boolean peutEtreProlonge() {
        return statut == StatutEmprunt.EN_COURS &&
                !prolonge &&
                !dateRetourPrevue.isBefore(LocalDate.now());
    }
}