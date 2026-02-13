package com.example.bibliotheque_backend.livre;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LivreDTO {

    private Long id;

    private String isbn;

    private String titre;

    private String auteur;

    private String editeur;

    private Integer anneePublication;

    private String categorie;

    private String description;

    private Integer nombreExemplaires;

    private Boolean disponible;

    private String imageCouverture;
}
