package com.example.bibliotheque_backend.livre;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LivreRepository extends JpaRepository<Livre, Long> {

    Optional<Livre> findByIsbn(String isbn);

    Page<Livre> findByTitreContainingIgnoreCase(String titre, Pageable pageable);

    Page<Livre> findByAuteurContainingIgnoreCase(String auteur, Pageable pageable);

    Page<Livre> findByCategorieIgnoreCase(String categorie, Pageable pageable);

    Page<Livre> findByDisponible(Boolean disponible, Pageable pageable);

    @Query("SELECT l FROM Livre l WHERE " +
            "LOWER(l.titre) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(l.auteur) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(l.isbn) LIKE LOWER(CONCAT('%', :searchTerm, '%')) OR " +
            "LOWER(l.categorie) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<Livre> searchLivres(@Param("searchTerm") String searchTerm, Pageable pageable);

    @Query("SELECT l FROM Livre l WHERE " +
            "(:titre IS NULL OR LOWER(l.titre) LIKE LOWER(CONCAT('%', :titre, '%'))) AND " +
            "(:auteur IS NULL OR LOWER(l.auteur) LIKE LOWER(CONCAT('%', :auteur, '%'))) AND " +
            "(:categorie IS NULL OR LOWER(l.categorie) = LOWER(:categorie)) AND " +
            "(:disponible IS NULL OR l.disponible = :disponible)")
    Page<Livre> searchLivresAvancee(
            @Param("titre") String titre,
            @Param("auteur") String auteur,
            @Param("categorie") String categorie,
            @Param("disponible") Boolean disponible,
            Pageable pageable);

    @Query("SELECT DISTINCT l.categorie FROM Livre l ORDER BY l.categorie")
    List<String> findAllCategories();

    @Query("SELECT COUNT(l) FROM Livre l WHERE l.disponible = true")
    long countLivresDisponibles();
    @Query("SELECT l FROM Livre l ORDER BY (SELECT COUNT(e) FROM Emprunt e WHERE e.livre = l) DESC")
   Page<Livre> findPopularLivres(Pageable pageable);

    @Query("SELECT l FROM Livre l ORDER BY l.titre ASC")
    Page<Livre> findAllOrderedByTitre(Pageable pageable);

    boolean existsByIsbn(String isbn);
}