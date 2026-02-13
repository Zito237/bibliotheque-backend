package com.example.bibliotheque_backend.livre;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "livres")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Livre {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String isbn;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(nullable = false, length = 100)
    private String auteur;

    @Column(nullable = false, length = 100)
    private String editeur;

    @Column(name = "annee_publication", nullable = false)
    private Integer anneePublication;

    @Column(nullable = false, length = 50)
    private String categorie;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "nombre_exemplaires")
    @Builder.Default
    private Integer nombreExemplaires = 1;

    @Builder.Default
    private Boolean disponible = true;

    @Column(name = "image_couverture")
    private String imageCouverture;

    @CreationTimestamp
    @Column(name = "date_creation", updatable = false)
    private LocalDateTime dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification")
    private LocalDateTime dateModification;

    @Version
    private Integer version;
}