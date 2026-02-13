package com.example.bibliotheque_backend.statistique;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface StatsService {

    // ==============================
    // STATISTIQUES GÉNÉRALES
    // ==============================

    StatsDTO getDashboardStats();

    StatsDTO getStatsByPeriode(LocalDate debut, LocalDate fin);

    Map<String, Object> getStatsComparatives(LocalDate periode1Debut, LocalDate periode1Fin,
                                            LocalDate periode2Debut, LocalDate periode2Fin);

    // ==============================
    // STATISTIQUES LIVRES
    // ==============================

    List<StatsDTO.LivreStatsDTO> getLivresLesPlusEmpruntes(int limit);

    List<StatsDTO.LivreStatsDTO> getLivresLesPlusReserves(int limit);

    List<StatsDTO.LivreStatsDTO> getLivresAvecPlusRetard(int limit);

    List<StatsDTO.LivreStatsDTO> getLivresJamaisEmpruntes();

    List<StatsDTO.CategorieStatsDTO> getStatsParCategorie();

    Map<String, Long> getRepartitionLivresParCategorie();

    Double getTauxDisponibiliteMoyen();

    // ==============================
    // STATISTIQUES MEMBRES
    // ==============================

    List<StatsDTO.MembreStatsDTO> getMembresLesPlusActifs(int limit);

    List<StatsDTO.MembreStatsDTO> getMembresAvecPlusRetards(int limit);

    List<StatsDTO.MembreStatsDTO> getMembresAvecPlusPenalites(int limit);

    Map<String, Long> getRepartitionMembresParVille();

    List<StatsDTO.MoisStatsDTO> getEvolutionInscriptions(int mois);

    // ==============================
    // STATISTIQUES EMPRUNTS
    // ==============================

    List<StatsDTO.EmpruntStatsDTO> getEmpruntsParJour(LocalDate debut, LocalDate fin);

    List<StatsDTO.MoisStatsDTO> getEmpruntsParMois(int annee);

    Double getTauxRetourATemps(LocalDate debut, LocalDate fin);

    Double getDureeMoyenneEmprunt();

    Map<String, Object> getStatsPenalites();

    // ==============================
    // STATISTIQUES RÉSERVATIONS
    // ==============================

    List<StatsDTO.ReservationStatsDTO> getReservationsParJour(LocalDate debut, LocalDate fin);

    Double getTauxConversionReservations(LocalDate debut, LocalDate fin);

    Double getDureeMoyenneAvantConversion();

    List<StatsDTO.LivreStatsDTO> getLivresReservesNonEmpruntes(int limit);

    // ==============================
    // STATISTIQUES DE PERFORMANCE
    // ==============================

    Double getTauxOccupation(LocalDate date);

    List<Map<String, Object>> getTauxOccupationParJour(LocalDate debut, LocalDate fin);

    Double getTauxRotationLivres(LocalDate debut, LocalDate fin);

    Map<Integer, Long> getHeuresDePointe();

    // ==============================
    // RAPPORTS ET EXPORTS
    // ==============================

    byte[] genererRapportPDF(LocalDate debut, LocalDate fin);

    byte[] genererRapportExcel(LocalDate debut, LocalDate fin);

    String genererRapportCSV(LocalDate debut, LocalDate fin);

    // ==============================
    // PRÉVISIONS ET TENDANCES
    // ==============================

    Map<LocalDate, Long> getPrevisionsEmprunts(int jours);

    Map<String, Object> getTendances();
}
