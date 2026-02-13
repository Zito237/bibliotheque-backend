package com.example.bibliotheque_backend.statistique;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatsDTO {

    // Statistiques générales
    private Long totalLivres;
    private Long totalLivresDisponibles;
    private Long totalMembres;
    private Long totalMembresActifs;
    private Long totalEmpruntsEnCours;
    private Long totalEmpruntsEnRetard;
    private Long totalReservationsActives;

    // Évolution
    private Double tauxOccupation;
    private Double tauxRetour;
    private Double tauxReservation;

    // Pénalités
    private Double penalitesTotales;
    private Double penalitesMoyenne;
    private Long membresAvecPenalites;

    // Période
    private LocalDate dateDebut;
    private LocalDate dateFin;

    // Données détaillées
    private List<LivreStatsDTO> livresPopulaires;
    private List<MembreStatsDTO> membresActifs;
    private List<CategorieStatsDTO> categoriesStats;
    private List<EmpruntStatsDTO> empruntsParJour;
    private List<ReservationStatsDTO> reservationsParJour;
    private List<MoisStatsDTO> evolutionMensuelle;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LivreStatsDTO {
        private Long id;
        private String titre;
        private String auteur;
        private String categorie;
        private Long nombreEmprunts;
        private Long nombreReservations;
        private Double joursMoyenRetour;
        private Double tauxDisponibilite;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MembreStatsDTO {
        private Long id;
        private String nom;
        private String prenom;
        private String email;
        private Long nombreEmprunts;
        private Long nombreEmpruntsEnCours;
        private Long nombreEmpruntsEnRetard;
        private Long nombreReservations;
        private BigDecimal penalitesTotal;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CategorieStatsDTO {
        private String categorie;
        private Long nombreLivres;
        private Long nombreEmprunts;
        private Double pourcentageEmprunts;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EmpruntStatsDTO {
        private LocalDate date;
        private Long nombreEmprunts;
        private Long nombreRetours;
        private Long nombreRetards;
        private Double penalites;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReservationStatsDTO {
        private LocalDate date;
        private Long nombreReservations;
        private Long nombreConversions;
        private Long nombreAnnulations;
        private Long nombreExpirations;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MoisStatsDTO {
        private String mois;
        private Integer annee;
        private Long nouveauxLivres;
        private Long nouveauxMembres;
        private Long nouveauxEmprunts;
        private Long nouvellesReservations;
        private Double penalites;
    }
}