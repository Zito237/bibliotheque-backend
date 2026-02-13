package com.example.bibliotheque_backend.statistique;

import com.example.bibliotheque_backend.emprunt.Emprunt;
import com.example.bibliotheque_backend.emprunt.EmpruntRepository;
import com.example.bibliotheque_backend.livre.Livre;
import com.example.bibliotheque_backend.livre.LivreRepository;
import com.example.bibliotheque_backend.membre.Membre;
import com.example.bibliotheque_backend.membre.MembreRepository;
import com.example.bibliotheque_backend.reservation.Reservation;
import com.example.bibliotheque_backend.reservation.ReservationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Slf4j
public class StatsServiceImpl implements StatsService {

    private final LivreRepository livreRepository;
    private final MembreRepository membreRepository;
    private final EmpruntRepository empruntRepository;
    private final ReservationRepository reservationRepository;

    // ==============================
    // STATISTIQUES GÉNÉRALES
    // ==============================

    public StatsDTO getDashboardStats() {
        log.info("Génération des statistiques du tableau de bord");

        LocalDate debutMois = LocalDate.now().withDayOfMonth(1);
        LocalDate finMois = LocalDate.now();
        LocalDate debutAnnee = LocalDate.now().withDayOfYear(1);

        return StatsDTO.builder()
                // Statistiques générales
                .totalLivres(livreRepository.count())
                .totalLivresDisponibles(livreRepository.countLivresDisponibles())
                .totalMembres(membreRepository.count())
                .totalMembresActifs(membreRepository.countMembresActifs())
                .totalEmpruntsEnCours(Long.valueOf(empruntRepository.findAllEmpruntsEnCours().size()))
                .totalEmpruntsEnRetard(Long.valueOf(empruntRepository.findAllEmpruntsEnRetard().size()))
                .totalReservationsActives(Long.valueOf(reservationRepository.findAllReservationsActives().size()))

                // Taux
                .tauxOccupation(calculerTauxOccupation())
                .tauxRetour(calculerTauxRetourPeriode(debutMois, finMois))
                .tauxReservation(calculerTauxReservation())

                // Pénalités
                .penalitesTotales(calculerPenalitesTotales())
                .penalitesMoyenne(calculerPenaliteMoyenne())
                .membresAvecPenalites(compterMembresAvecPenalites())

                // Données détaillées
                .livresPopulaires(getLivresLesPlusEmpruntes(10))
                .membresActifs(getMembresLesPlusActifs(10))
                .categoriesStats(getStatsParCategorie())
                .empruntsParJour(getEmpruntsParJour(debutMois, finMois))
                .reservationsParJour(getReservationsParJour(debutMois, finMois))
                .evolutionMensuelle(getEmpruntsParMois(LocalDate.now().getYear()))
                .build();
    }

    @Override
    public StatsDTO getStatsByPeriode(LocalDate debut, LocalDate fin) {
        log.info("Génération des statistiques pour la période du {} au {}", debut, fin);

        return StatsDTO.builder()
                .dateDebut(debut)
                .dateFin(fin)
                .totalLivres(livreRepository.count())
                .totalLivresDisponibles(livreRepository.countLivresDisponibles())
                .totalMembres(membreRepository.count())
                .totalMembresActifs(membreRepository.countMembresActifs())
                .totalEmpruntsEnCours((long) empruntRepository.findAllEmpruntsEnCours().size())
                .totalEmpruntsEnRetard((long) empruntRepository.findAllEmpruntsEnRetard().size())
                .totalReservationsActives((long) reservationRepository.findAllReservationsActives().size())
                .tauxOccupation(calculerTauxOccupationPeriode(debut, fin))
                .tauxRetour(calculerTauxRetourPeriode(debut, fin))
                .tauxReservation(calculerTauxReservationPeriode(debut, fin))
                .penalitesTotales(calculerPenalitesTotalesPeriode(debut, fin))
                .empruntsParJour(getEmpruntsParJour(debut, fin))
                .reservationsParJour(getReservationsParJour(debut, fin))
                .build();
    }

    @Override
    public Map<String, Object> getStatsComparatives(LocalDate periode1Debut, LocalDate periode1Fin,
                                                    LocalDate periode2Debut, LocalDate periode2Fin) {
        log.info("Génération des statistiques comparatives");

        StatsDTO periode1 = getStatsByPeriode(periode1Debut, periode1Fin);
        StatsDTO periode2 = getStatsByPeriode(periode2Debut, periode2Fin);

        Map<String, Object> comparatives = new HashMap<>();

        // Comparaison des emprunts
        long empruntsPeriode1 = periode1.getEmpruntsParJour().stream()
                .mapToLong(StatsDTO.EmpruntStatsDTO::getNombreEmprunts).sum();
        long empruntsPeriode2 = periode2.getEmpruntsParJour().stream()
                .mapToLong(StatsDTO.EmpruntStatsDTO::getNombreEmprunts).sum();

        comparatives.put("empruntsPeriode1", empruntsPeriode1);
        comparatives.put("empruntsPeriode2", empruntsPeriode2);
        comparatives.put("variationEmprunts", calculerVariation(empruntsPeriode1, empruntsPeriode2));

        // Comparaison des réservations
        long reservationsPeriode1 = periode1.getReservationsParJour().stream()
                .mapToLong(StatsDTO.ReservationStatsDTO::getNombreReservations).sum();
        long reservationsPeriode2 = periode2.getReservationsParJour().stream()
                .mapToLong(StatsDTO.ReservationStatsDTO::getNombreReservations).sum();

        comparatives.put("reservationsPeriode1", reservationsPeriode1);
        comparatives.put("reservationsPeriode2", reservationsPeriode2);
        comparatives.put("variationReservations", calculerVariation(reservationsPeriode1, reservationsPeriode2));

        // Comparaison des pénalités
        comparatives.put("penalitesPeriode1", periode1.getPenalitesTotales());
        comparatives.put("penalitesPeriode2", periode2.getPenalitesTotales());
        comparatives.put("variationPenalites",
                calculerVariation(periode1.getPenalitesTotales(), periode2.getPenalitesTotales()));

        // Comparaison des taux
        comparatives.put("tauxOccupationPeriode1", periode1.getTauxOccupation());
        comparatives.put("tauxOccupationPeriode2", periode2.getTauxOccupation());
        comparatives.put("tauxRetourPeriode1", periode1.getTauxRetour());
        comparatives.put("tauxRetourPeriode2", periode2.getTauxRetour());

        return comparatives;
    }

    // ==============================
    // STATISTIQUES LIVRES
    // ==============================

    @Override
    public List<StatsDTO.LivreStatsDTO> getLivresLesPlusEmpruntes(int limit) {
        log.debug("Récupération des {} livres les plus empruntés", limit);

        List<Object[]> results = empruntRepository.findTopLivresEmpruntes(PageRequest.of(0, limit));

        return results.stream()
                .map(result -> {
                    Long livreId = (Long) result[0];
                    Long nombreEmprunts = (Long) result[1];

                    Livre livre = livreRepository.findById(livreId).orElse(null);
                    if (livre == null) return null;

                    return StatsDTO.LivreStatsDTO.builder()
                            .id(livre.getId())
                            .titre(livre.getTitre())
                            .auteur(livre.getAuteur())
                            .categorie(livre.getCategorie())
                            .nombreEmprunts(nombreEmprunts)
                            .nombreReservations(compterReservationsLivre(livreId))
                            .joursMoyenRetour(calculerJoursMoyenRetour(livreId))
                            .tauxDisponibilite(calculerTauxDisponibiliteLivre(livreId))
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsDTO.LivreStatsDTO> getLivresLesPlusReserves(int limit) {
        log.debug("Récupération des {} livres les plus réservés", limit);

        List<Object[]> results = reservationRepository.findTopLivresReserves(PageRequest.of(0, limit));

        return results.stream()
                .map(result -> {
                    Long livreId = (Long) result[0];
                    Long nombreReservations = (Long) result[1];

                    Livre livre = livreRepository.findById(livreId).orElse(null);
                    if (livre == null) return null;

                    return StatsDTO.LivreStatsDTO.builder()
                            .id(livre.getId())
                            .titre(livre.getTitre())
                            .auteur(livre.getAuteur())
                            .categorie(livre.getCategorie())
                            .nombreEmprunts(compterEmpruntsLivre(livreId))
                            .nombreReservations(nombreReservations)
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsDTO.LivreStatsDTO> getLivresAvecPlusRetard(int limit) {
        log.debug("Récupération des {} livres avec le plus de retards", limit);

        List<Emprunt> empruntsEnRetard = empruntRepository.findAllEmpruntsEnRetard();

        Map<Long, Long> retardsParLivre = empruntsEnRetard.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getLivre().getId(),
                        Collectors.counting()
                ));

        return retardsParLivre.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Livre livre = livreRepository.findById(entry.getKey()).orElse(null);
                    if (livre == null) return null;

                    return StatsDTO.LivreStatsDTO.builder()
                            .id(livre.getId())
                            .titre(livre.getTitre())
                            .auteur(livre.getAuteur())
                            .categorie(livre.getCategorie())
                            .nombreEmprunts(compterEmpruntsLivre(livre.getId()))
                            .nombreReservations(compterReservationsLivre(livre.getId()))
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsDTO.LivreStatsDTO> getLivresJamaisEmpruntes() {
        log.debug("Récupération des livres jamais empruntés");

        List<Livre> tousLivres = livreRepository.findAll();
        List<Object[]> emprunts = empruntRepository.findTopLivresEmpruntes(PageRequest.of(0, Integer.MAX_VALUE));

        Set<Long> livresEmpruntes = emprunts.stream()
                .map(result -> (Long) result[0])
                .collect(Collectors.toSet());

        return tousLivres.stream()
                .filter(livre -> !livresEmpruntes.contains(livre.getId()))
                .map(livre -> StatsDTO.LivreStatsDTO.builder()
                        .id(livre.getId())
                        .titre(livre.getTitre())
                        .auteur(livre.getAuteur())
                        .categorie(livre.getCategorie())
                        .nombreEmprunts(0L)
                        .nombreReservations(compterReservationsLivre(livre.getId()))
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsDTO.CategorieStatsDTO> getStatsParCategorie() {
        log.debug("Récupération des statistiques par catégorie");

        List<Livre> tousLivres = livreRepository.findAll();
        List<Emprunt> tousEmprunts = empruntRepository.findAll();

        Map<String, Long> livresParCategorie = tousLivres.stream()
                .collect(Collectors.groupingBy(
                        Livre::getCategorie,
                        Collectors.counting()
                ));

        Map<String, Long> empruntsParCategorie = tousEmprunts.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getLivre().getCategorie(),
                        Collectors.counting()
                ));

        long totalEmprunts = tousEmprunts.size();

        return livresParCategorie.entrySet().stream()
                .map(entry -> {
                    String categorie = entry.getKey();
                    Long nbLivres = entry.getValue();
                    Long nbEmprunts = empruntsParCategorie.getOrDefault(categorie, 0L);

                    return StatsDTO.CategorieStatsDTO.builder()
                            .categorie(categorie)
                            .nombreLivres(nbLivres)
                            .nombreEmprunts(nbEmprunts)
                            .pourcentageEmprunts(totalEmprunts > 0 ?
                                    (double) nbEmprunts / totalEmprunts * 100 : 0)
                            .build();
                })
                .sorted((c1, c2) -> Long.compare(c2.getNombreEmprunts(), c1.getNombreEmprunts()))
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> getRepartitionLivresParCategorie() {
        log.debug("Récupération de la répartition des livres par catégorie");

        return livreRepository.findAll().stream()
                .collect(Collectors.groupingBy(
                        Livre::getCategorie,
                        Collectors.counting()
                ));
    }

    @Override
    public Double getTauxDisponibiliteMoyen() {
        log.debug("Calcul du taux de disponibilité moyen");

        List<Livre> tousLivres = livreRepository.findAll();

        if (tousLivres.isEmpty()) return 0.0;

        long livresDisponibles = tousLivres.stream()
                .filter(Livre::getDisponible)
                .count();

        return (double) livresDisponibles / tousLivres.size() * 100;
    }

    // ==============================
    // STATISTIQUES MEMBRES
    // ==============================

    @Override
    public List<StatsDTO.MembreStatsDTO> getMembresLesPlusActifs(int limit) {
        log.debug("Récupération des {} membres les plus actifs", limit);

        List<Object[]> results = empruntRepository.findTopMembresEmprunteurs(PageRequest.of(0, limit));

        return results.stream()
                .map(result -> {
                    Long membreId = (Long) result[0];
                    Long nombreEmprunts = (Long) result[1];

                    Membre membre = membreRepository.findById(membreId).orElse(null);
                    if (membre == null) return null;

                    return StatsDTO.MembreStatsDTO.builder()
                            .id(membre.getId())
                            .nom(membre.getNom())
                            .prenom(membre.getPrenom())
                            .email(membre.getEmail())
                            .nombreEmprunts(nombreEmprunts)
                            .nombreEmpruntsEnCours(membre.getNombreEmpruntsEnCours())
                            .nombreEmpruntsEnRetard(membre.getNombreEmpruntsEnRetard())
                            .nombreReservations(membre.getNombreReservationsActives())
                            .penalitesTotal(membre.getPenalitesTotal())
                            .build();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsDTO.MembreStatsDTO> getMembresAvecPlusRetards(int limit) {
        log.debug("Récupération des {} membres avec le plus de retards", limit);

        return membreRepository.findAll().stream()
                .filter(m -> m.getNombreEmpruntsEnRetard() > 0)
                .sorted((m1, m2) -> Long.compare(
                        m2.getNombreEmpruntsEnRetard(),
                        m1.getNombreEmpruntsEnRetard()))
                .limit(limit)
                .map(m -> StatsDTO.MembreStatsDTO.builder()
                        .id(m.getId())
                        .nom(m.getNom())
                        .prenom(m.getPrenom())
                        .email(m.getEmail())
                        .nombreEmprunts((long) m.getEmprunts().size())
                        .nombreEmpruntsEnCours(m.getNombreEmpruntsEnCours())
                        .nombreEmpruntsEnRetard(m.getNombreEmpruntsEnRetard())
                        .nombreReservations(m.getNombreReservationsActives())
                        .penalitesTotal(m.getPenalitesTotal())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public List<StatsDTO.MembreStatsDTO> getMembresAvecPlusPenalites(int limit) {
        log.debug("Récupération des {} membres avec le plus de pénalités", limit);

        return membreRepository.findMembresAvecPenalites(PageRequest.of(0, limit))
                .stream()
                .map(m -> StatsDTO.MembreStatsDTO.builder()
                        .id(m.getId())
                        .nom(m.getNom())
                        .prenom(m.getPrenom())
                        .email(m.getEmail())
                        .nombreEmprunts((long) m.getEmprunts().size())
                        .nombreEmpruntsEnCours(m.getNombreEmpruntsEnCours())
                        .nombreEmpruntsEnRetard(m.getNombreEmpruntsEnRetard())
                        .nombreReservations(m.getNombreReservationsActives())
                        .penalitesTotal(m.getPenalitesTotal())
                        .build())
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Long> getRepartitionMembresParVille() {
        log.debug("Récupération de la répartition des membres par ville");

        return membreRepository.findAll().stream()
                .filter(m -> m.getVille() != null && !m.getVille().isEmpty())
                .collect(Collectors.groupingBy(
                        Membre::getVille,
                        Collectors.counting()
                ));
    }

    @Override
    public List<StatsDTO.MoisStatsDTO> getEvolutionInscriptions(int mois) {
        log.debug("Récupération de l'évolution des inscriptions sur {} mois", mois);

        List<StatsDTO.MoisStatsDTO> evolution = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (int i = mois - 1; i >= 0; i--) {
            LocalDate date = now.minusMonths(i);
            LocalDate debutMois = date.withDayOfMonth(1);
            LocalDate finMois = date.withDayOfMonth(date.lengthOfMonth());

            long nouvellesInscriptions = membreRepository.findMembresInscritsEntre(debutMois, finMois).size();

            evolution.add(StatsDTO.MoisStatsDTO.builder()
                    .mois(debutMois.getMonth().toString())
                    .annee(debutMois.getYear())
                    .nouveauxMembres(nouvellesInscriptions)
                    .build());
        }

        return evolution;
    }

    // ==============================
    // STATISTIQUES EMPRUNTS
    // ==============================

    @Override
    public List<StatsDTO.EmpruntStatsDTO> getEmpruntsParJour(LocalDate debut, LocalDate fin) {
        log.debug("Récupération des emprunts par jour du {} au {}", debut, fin);

        Map<LocalDate, StatsDTO.EmpruntStatsDTO> statsParJour = new HashMap<>();

        // Initialiser tous les jours de la période
        LocalDate date = debut;
        while (!date.isAfter(fin)) {
            statsParJour.put(date, StatsDTO.EmpruntStatsDTO.builder()
                    .date(date)
                    .nombreEmprunts(0L)
                    .nombreRetours(0L)
                    .nombreRetards(0L)
                    .penalites(0.0)
                    .build());
            date = date.plusDays(1);
        }

        // Agréger les emprunts
        List<Emprunt> empruntsPeriode = empruntRepository.findByDateEmpruntBetween(debut, fin);
        for (Emprunt e : empruntsPeriode) {
            StatsDTO.EmpruntStatsDTO stats = statsParJour.get(e.getDateEmprunt());
            if (stats != null) {
                stats.setNombreEmprunts(stats.getNombreEmprunts() + 1);
            }
        }

        // Agréger les retours
        List<Emprunt> retoursPeriode = empruntRepository.findByDateRetourBetween(debut, fin);
        for (Emprunt e : retoursPeriode) {
            if (e.getDateRetourEffective() != null) {
                StatsDTO.EmpruntStatsDTO stats = statsParJour.get(e.getDateRetourEffective());
                if (stats != null) {
                    stats.setNombreRetours(stats.getNombreRetours() + 1);

                    if (e.getDateRetourEffective().isAfter(e.getDateRetourPrevue())) {
                        stats.setNombreRetards(stats.getNombreRetards() + 1);
                        stats.setPenalites(stats.getPenalites() + e.getPenalite().doubleValue());
                    }
                }
            }
        }

        return new ArrayList<>(statsParJour.values());
    }

    @Override
    public List<StatsDTO.MoisStatsDTO> getEmpruntsParMois(int annee) {
        log.debug("Récupération des emprunts par mois pour l'année {}", annee);

        List<StatsDTO.MoisStatsDTO> statsMensuelles = new ArrayList<>();

        for (int mois = 1; mois <= 12; mois++) {
            LocalDate debutMois = LocalDate.of(annee, mois, 1);
            LocalDate finMois = debutMois.withDayOfMonth(debutMois.lengthOfMonth());

            List<Emprunt> empruntsMois = empruntRepository.findByDateEmpruntBetween(debutMois, finMois);
            List<Reservation> reservationsMois = reservationRepository
                    .findByDateReservationBetween(debutMois, finMois);

            double penalitesMois = empruntsMois.stream()
                    .mapToDouble(e -> e.getPenalite().doubleValue())
                    .sum();

            statsMensuelles.add(StatsDTO.MoisStatsDTO.builder()
                    .mois(debutMois.getMonth().toString())
                    .annee(annee)
                    .nouveauxEmprunts((long) empruntsMois.size())
                    .nouvellesReservations((long) reservationsMois.size())
                    .penalites(penalitesMois)
                    .build());
        }

        return statsMensuelles;
    }

    @Override
    public Double getTauxRetourATemps(LocalDate debut, LocalDate fin) {
        log.debug("Calcul du taux de retour à temps du {} au {}", debut, fin);

        List<Emprunt> retoursPeriode = empruntRepository.findByDateRetourBetween(debut, fin);

        if (retoursPeriode.isEmpty()) return 0.0;

        long retoursATemps = retoursPeriode.stream()
                .filter(e -> e.getDateRetourEffective() != null &&
                        !e.getDateRetourEffective().isAfter(e.getDateRetourPrevue()))
                .count();

        return (double) retoursATemps / retoursPeriode.size() * 100;
    }

    @Override
    public Double getDureeMoyenneEmprunt() {
        log.debug("Calcul de la durée moyenne d'emprunt");

        List<Emprunt> empruntsRetournes = empruntRepository.findByStatut(Emprunt.StatutEmprunt.RETOURNE);

        if (empruntsRetournes.isEmpty()) return 0.0;

        double dureeTotale = empruntsRetournes.stream()
                .filter(e -> e.getDateRetourEffective() != null)
                .mapToLong(e -> ChronoUnit.DAYS.between(e.getDateEmprunt(), e.getDateRetourEffective()))
                .sum();

        return dureeTotale / empruntsRetournes.size();
    }

    @Override
    public Map<String, Object> getStatsPenalites() {
        log.debug("Récupération des statistiques des pénalités");

        Map<String, Object> stats = new HashMap<>();

        List<Emprunt> tousEmprunts = empruntRepository.findAll();
        List<Emprunt> empruntsAvecPenalites = tousEmprunts.stream()
                .filter(e -> e.getPenalite().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());

        double penalitesTotales = empruntsAvecPenalites.stream()
                .mapToDouble(e -> e.getPenalite().doubleValue())
                .sum();

        double penaliteMoyenne = empruntsAvecPenalites.isEmpty() ? 0 :
                penalitesTotales / empruntsAvecPenalites.size();

        long joursRetardMoyen = empruntsAvecPenalites.stream()
                .mapToLong(Emprunt::getJoursDeRetard)
                .average()
                .stream()
                .mapToLong(d -> (long) d)
                .findFirst()
                .orElse(0);

        stats.put("penalitesTotales", Math.round(penalitesTotales * 100.0) / 100.0);
        stats.put("nombreEmpruntsAvecPenalites", empruntsAvecPenalites.size());
        stats.put("penaliteMoyenne", Math.round(penaliteMoyenne * 100.0) / 100.0);
        stats.put("joursRetardMoyen", joursRetardMoyen);
        stats.put("tauxEmpruntsAvecPenalites",
                tousEmprunts.isEmpty() ? 0 :
                        (double) empruntsAvecPenalites.size() / tousEmprunts.size() * 100);

        return stats;
    }

    // ==============================
    // STATISTIQUES RÉSERVATIONS
    // ==============================

    @Override
    public List<StatsDTO.ReservationStatsDTO> getReservationsParJour(LocalDate debut, LocalDate fin) {
        log.debug("Récupération des réservations par jour du {} au {}", debut, fin);

        Map<LocalDate, StatsDTO.ReservationStatsDTO> statsParJour = new HashMap<>();

        // Initialiser tous les jours de la période
        LocalDate date = debut;
        while (!date.isAfter(fin)) {
            statsParJour.put(date, StatsDTO.ReservationStatsDTO.builder()
                    .date(date)
                    .nombreReservations(0L)
                    .nombreConversions(0L)
                    .nombreAnnulations(0L)
                    .nombreExpirations(0L)
                    .build());
            date = date.plusDays(1);
        }

        // Agréger les réservations
        List<Reservation> reservationsPeriode = reservationRepository.findAll().stream()
                .filter(r -> !r.getDateReservation().isBefore(debut) &&
                        !r.getDateReservation().isAfter(fin))
                .collect(Collectors.toList());

        for (Reservation r : reservationsPeriode) {
            StatsDTO.ReservationStatsDTO stats = statsParJour.get(r.getDateReservation());
            if (stats != null) {
                stats.setNombreReservations(stats.getNombreReservations() + 1);

                switch (r.getStatut()) {
                    case TERMINEE:
                        stats.setNombreConversions(stats.getNombreConversions() + 1);
                        break;
                    case ANNULEE:
                        stats.setNombreAnnulations(stats.getNombreAnnulations() + 1);
                        break;
                    case EXPIREE:
                        stats.setNombreExpirations(stats.getNombreExpirations() + 1);
                        break;
                }
            }
        }

        return new ArrayList<>(statsParJour.values());
    }

    @Override
    public Double getTauxConversionReservations(LocalDate debut, LocalDate fin) {
        log.debug("Calcul du taux de conversion des réservations du {} au {}", debut, fin);

        List<Reservation> reservationsPeriode = reservationRepository.findAll().stream()
                .filter(r -> !r.getDateReservation().isBefore(debut) &&
                        !r.getDateReservation().isAfter(fin))
                .collect(Collectors.toList());

        if (reservationsPeriode.isEmpty()) return 0.0;

        long conversions = reservationsPeriode.stream()
                .filter(r -> r.getStatut() == Reservation.StatutReservation.TERMINEE)
                .count();

        return (double) conversions / reservationsPeriode.size() * 100;
    }

    @Override
    public Double getDureeMoyenneAvantConversion() {
        log.debug("Calcul de la durée moyenne avant conversion des réservations");

        List<Reservation> reservationsConverties = reservationRepository.findAll().stream()
                .filter(r -> r.getStatut() == Reservation.StatutReservation.TERMINEE &&
                        r.getDateNotification() != null)
                .collect(Collectors.toList());

        if (reservationsConverties.isEmpty()) return 0.0;

        double dureeTotale = reservationsConverties.stream()
                .mapToLong(r -> ChronoUnit.DAYS.between(
                        r.getDateReservation(),
                        r.getDateNotification()))
                .sum();

        return dureeTotale / reservationsConverties.size();
    }

    @Override
    public List<StatsDTO.LivreStatsDTO> getLivresReservesNonEmpruntes(int limit) {
        log.debug("Récupération des livres réservés mais jamais empruntés");

        List<Livre> tousLivres = livreRepository.findAll();

        return tousLivres.stream()
                .filter(l -> compterReservationsLivre(l.getId()) > 0 &&
                        compterEmpruntsLivre(l.getId()) == 0)
                .map(l -> StatsDTO.LivreStatsDTO.builder()
                        .id(l.getId())
                        .titre(l.getTitre())
                        .auteur(l.getAuteur())
                        .categorie(l.getCategorie())
                        .nombreEmprunts(0L)
                        .nombreReservations(compterReservationsLivre(l.getId()))
                        .build())
                .sorted((l1, l2) -> Long.compare(
                        l2.getNombreReservations(),
                        l1.getNombreReservations()))
                .limit(limit)
                .collect(Collectors.toList());
    }

    // ==============================
    // STATISTIQUES DE PERFORMANCE
    // ==============================

    @Override
    public Double getTauxOccupation(LocalDate date) {
        return calculerTauxOccupationPeriode(date, date);
    }

    @Override
    public List<Map<String, Object>> getTauxOccupationParJour(LocalDate debut, LocalDate fin) {
        log.debug("Calcul du taux d'occupation par jour du {} au {}", debut, fin);

        List<Map<String, Object>> resultats = new ArrayList<>();
        LocalDate date = debut;

        while (!date.isAfter(fin)) {
            Map<String, Object> jour = new HashMap<>();
            jour.put("date", date);
            jour.put("tauxOccupation", calculerTauxOccupationPeriode(date, date));
            resultats.add(jour);
            date = date.plusDays(1);
        }

        return resultats;
    }

    @Override
    public Double getTauxRotationLivres(LocalDate debut, LocalDate fin) {
        log.debug("Calcul du taux de rotation des livres du {} au {}", debut, fin);

        long totalLivres = livreRepository.count();
        if (totalLivres == 0) return 0.0;

        long empruntsPeriode = empruntRepository.findByDateEmpruntBetween(debut, fin).size();

        return (double) empruntsPeriode / totalLivres;
    }

    @Override
    public Map<Integer, Long> getHeuresDePointe() {
        log.debug("Identification des heures de pointe");

        // Cette méthode nécessiterait d'avoir l'heure dans les emprunts
        // Pour l'instant, nous retournons des données simulées
        Map<Integer, Long> heures = new HashMap<>();

        for (int i = 8; i <= 19; i++) {
            if (i == 12 || i == 17) {
                heures.put(i, (long) (Math.random() * 30 + 40)); // Heures de pointe
            } else {
                heures.put(i, (long) (Math.random() * 20 + 10)); // Heures normales
            }
        }

        return heures;
    }

    // ==============================
    // RAPPORTS ET EXPORTS
    // ==============================

    @Override
    public byte[] genererRapportPDF(LocalDate debut, LocalDate fin) {
        log.info("Génération du rapport PDF du {} au {}", debut, fin);
        // Implémentation à faire avec une bibliothèque comme iText ou JasperReports
        return new byte[0];
    }

    @Override
    public byte[] genererRapportExcel(LocalDate debut, LocalDate fin) {
        log.info("Génération du rapport Excel du {} au {}", debut, fin);
        // Implémentation à faire avec Apache POI
        return new byte[0];
    }

    @Override
    public String genererRapportCSV(LocalDate debut, LocalDate fin) {
        log.info("Génération du rapport CSV du {} au {}", debut, fin);

        StringBuilder csv = new StringBuilder();

        // En-têtes
        csv.append("Date,Emprunts,Retours,Retards,Réservations,Conversions,Pénalités\n");

        // Données
        List<StatsDTO.EmpruntStatsDTO> empruntsParJour = getEmpruntsParJour(debut, fin);
        List<StatsDTO.ReservationStatsDTO> reservationsParJour = getReservationsParJour(debut, fin);

        Map<LocalDate, StatsDTO.ReservationStatsDTO> reservationsMap = reservationsParJour.stream()
                .collect(Collectors.toMap(
                        StatsDTO.ReservationStatsDTO::getDate,
                        r -> r
                ));

        for (StatsDTO.EmpruntStatsDTO emprunt : empruntsParJour) {
            StatsDTO.ReservationStatsDTO reservation = reservationsMap.get(emprunt.getDate());

            csv.append(emprunt.getDate()).append(",")
                    .append(emprunt.getNombreEmprunts()).append(",")
                    .append(emprunt.getNombreRetours()).append(",")
                    .append(emprunt.getNombreRetards()).append(",")
                    .append(reservation != null ? reservation.getNombreReservations() : 0).append(",")
                    .append(reservation != null ? reservation.getNombreConversions() : 0).append(",")
                    .append(String.format("%.2f", emprunt.getPenalites())).append("\n");
        }

        return csv.toString();
    }

    // ==============================
    // PRÉVISIONS ET TENDANCES
    // ==============================

    @Override
    public Map<LocalDate, Long> getPrevisionsEmprunts(int jours) {
        log.debug("Génération des prévisions d'emprunts pour les {} prochains jours", jours);

        Map<LocalDate, Long> previsions = new HashMap<>();
        LocalDate aujourdhui = LocalDate.now();

        // Récupérer les emprunts des 30 derniers jours pour calculer la moyenne
        LocalDate debutPeriode = aujourdhui.minusDays(30);
        List<Emprunt> empruntsRecents = empruntRepository.findByDateEmpruntBetween(debutPeriode, aujourdhui);

        // Grouper par jour de semaine
        Map<Integer, Long> moyenneParJourSemaine = empruntsRecents.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getDateEmprunt().getDayOfWeek().getValue(),
                        Collectors.counting()
                ));

        // Appliquer une moyenne pour les jours sans données
        for (int i = 1; i <= 7; i++) {
            moyenneParJourSemaine.putIfAbsent(i, 10L); // Valeur par défaut
        }

        // Calculer les prévisions
        for (int i = 0; i < jours; i++) {
            LocalDate datePrevision = aujourdhui.plusDays(i);
            int jourSemaine = datePrevision.getDayOfWeek().getValue();

            long prevision = moyenneParJourSemaine.getOrDefault(jourSemaine, 10L);

            // Ajustements saisonniers (simplifiés)
            if (datePrevision.getMonth().getValue() == 7 || datePrevision.getMonth().getValue() == 8) {
                prevision = (long) (prevision * 0.7); // Moins d'emprunts en été
            } else if (datePrevision.getMonth().getValue() == 9) {
                prevision = (long) (prevision * 1.3); // Plus d'emprunts à la rentrée
            }

            previsions.put(datePrevision, prevision);
        }

        return previsions;
    }

    @Override
    public Map<String, Object> getTendances() {
        log.debug("Analyse des tendances");

        Map<String, Object> tendances = new HashMap<>();

        // Tendances sur les catégories
        List<StatsDTO.CategorieStatsDTO> statsCategories = getStatsParCategorie();
        List<String> categoriesTendance = statsCategories.stream()
                .filter(c -> c.getPourcentageEmprunts() > 10)
                .map(StatsDTO.CategorieStatsDTO::getCategorie)
                .collect(Collectors.toList());
        tendances.put("categoriesPopulaires", categoriesTendance);

        // Tendances sur les périodes
        List<StatsDTO.MoisStatsDTO> evolution = getEmpruntsParMois(LocalDate.now().getYear());

        if (!evolution.isEmpty()) {
            long empruntsDebut = evolution.get(0).getNouveauxEmprunts();
            long empruntsFin = evolution.get(evolution.size() - 1).getNouveauxEmprunts();
            tendances.put("evolutionAnnuelle", calculerVariation(empruntsDebut, empruntsFin));
        }

        // Livres émergents
        List<StatsDTO.LivreStatsDTO> livresPopulaires = getLivresLesPlusEmpruntes(5);
        tendances.put("livresPopulaires", livresPopulaires.stream()
                .map(l -> l.getTitre())
                .collect(Collectors.toList()));

        // Membres fidèles
        tendances.put("tauxFidelisation", calculerTauxFidelisation());

        return tendances;
    }

    // ==============================
    // MÉTHODES PRIVÉES UTILITAIRES
    // ==============================

    private Double calculerTauxOccupation() {
        long totalLivres = livreRepository.count();
        long empruntsEnCours = empruntRepository.findAllEmpruntsEnCours().size();

        if (totalLivres == 0) return 0.0;

        return (double) empruntsEnCours / totalLivres * 100;
    }

    private Double calculerTauxOccupationPeriode(LocalDate debut, LocalDate fin) {
        // Approximation du taux d'occupation sur une période
        List<Emprunt> empruntsPeriode = empruntRepository.findByDateEmpruntBetween(debut, fin);

        long totalLivres = livreRepository.count();
        if (totalLivres == 0) return 0.0;

        // Compter les emprunts uniques
        Set<Long> livresEmpruntes = empruntsPeriode.stream()
                .map(e -> e.getLivre().getId())
                .collect(Collectors.toSet());

        return (double) livresEmpruntes.size() / totalLivres * 100;
    }

    private Double calculerTauxRetourPeriode(LocalDate debut, LocalDate fin) {
        List<Emprunt> empruntsPeriode = empruntRepository.findByDateEmpruntBetween(debut, fin);

        if (empruntsPeriode.isEmpty()) return 0.0;

        long empruntsRetournes = empruntsPeriode.stream()
                .filter(e -> e.getStatut() == Emprunt.StatutEmprunt.RETOURNE)
                .count();

        return (double) empruntsRetournes / empruntsPeriode.size() * 100;
    }

    private Double calculerTauxReservation() {
        long totalLivresNonDisponibles = livreRepository.count() - livreRepository.countLivresDisponibles();

        if (totalLivresNonDisponibles == 0) return 0.0;

        long reservationsActives = reservationRepository.findAllReservationsActives().size();

        return (double) reservationsActives / totalLivresNonDisponibles * 100;
    }

    private Double calculerTauxReservationPeriode(LocalDate debut, LocalDate fin) {
        long totalLivresNonDisponibles = livreRepository.count() - livreRepository.countLivresDisponibles();

        if (totalLivresNonDisponibles == 0) return 0.0;

        long reservationsPeriode = reservationRepository.countByDateReservationBetween(debut, fin);

        return (double) reservationsPeriode / totalLivresNonDisponibles * 100;
    }

    private Double calculerPenalitesTotales() {
        return empruntRepository.findAll().stream()
                .mapToDouble(e -> e.getPenalite().doubleValue())
                .sum();
    }

    private Double calculerPenalitesTotalesPeriode(LocalDate debut, LocalDate fin) {
        return empruntRepository.findByDateRetourBetween(debut, fin).stream()
                .mapToDouble(e -> e.getPenalite().doubleValue())
                .sum();
    }

    private Double calculerPenaliteMoyenne() {
        List<Emprunt> empruntsAvecPenalites = empruntRepository.findAll().stream()
                .filter(e -> e.getPenalite().compareTo(BigDecimal.ZERO) > 0)
                .collect(Collectors.toList());

        if (empruntsAvecPenalites.isEmpty()) return 0.0;

        double penalitesTotales = empruntsAvecPenalites.stream()
                .mapToDouble(e -> e.getPenalite().doubleValue())
                .sum();

        return penalitesTotales / empruntsAvecPenalites.size();
    }

    private Long compterMembresAvecPenalites() {
        return membreRepository.findAll().stream()
                .filter(m -> m.getPenalitesTotal().compareTo(BigDecimal.ZERO) > 0)
                .count();
    }

    private Long compterEmpruntsLivre(Long livreId) {
        return (long) empruntRepository.findByLivreId(livreId).size();
    }

    private Long compterReservationsLivre(Long livreId) {
        return (long) reservationRepository.findByLivreId(livreId).size();
    }

    private Double calculerJoursMoyenRetour(Long livreId) {
        List<Emprunt> empruntsLivre = empruntRepository.findByLivreId(livreId).stream()
                .filter(e -> e.getDateRetourEffective() != null)
                .collect(Collectors.toList());

        if (empruntsLivre.isEmpty()) return 0.0;

        double joursTotaux = empruntsLivre.stream()
                .mapToLong(e -> ChronoUnit.DAYS.between(e.getDateEmprunt(), e.getDateRetourEffective()))
                .sum();

        return joursTotaux / empruntsLivre.size();
    }

    private Double calculerTauxDisponibiliteLivre(Long livreId) {
        Livre livre = livreRepository.findById(livreId).orElse(null);
        if (livre == null) return 0.0;

        long totalJours = 365; // Approximation sur un an
        List<Emprunt> empruntsLivre = empruntRepository.findByLivreId(livreId);

        long joursEmprunte = empruntsLivre.stream()
                .filter(e -> e.getDateRetourEffective() != null)
                .mapToLong(e -> ChronoUnit.DAYS.between(e.getDateEmprunt(), e.getDateRetourEffective()))
                .sum();

        return 100 - ((double) joursEmprunte / totalJours * 100);
    }

    private Double calculerVariation(double valeur1, double valeur2) {
        if (valeur1 == 0) return 0.0;
        return ((valeur2 - valeur1) / valeur1) * 100;
    }

    private Double calculerTauxFidelisation() {
        List<Membre> tousMembres = membreRepository.findAll();

        if (tousMembres.isEmpty()) return 0.0;

        long membresAvecEmprunts = tousMembres.stream()
                .filter(m -> !m.getEmprunts().isEmpty())
                .count();

        return (double) membresAvecEmprunts / tousMembres.size() * 100;
    }

}
