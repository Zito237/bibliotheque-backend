package com.example.bibliotheque_backend.reservation;

import com.example.bibliotheque_backend.livre.Livre;
import com.example.bibliotheque_backend.livre.LivreMapper;
import com.example.bibliotheque_backend.membre.Membre;
import com.example.bibliotheque_backend.membre.MembreMapper;
import org.mapstruct.*;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        uses = {LivreMapper.class, MembreMapper.class})
public interface ReservationMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "livre", ignore = true)
    @Mapping(target = "membre", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "version", ignore = true)
    Reservation toEntity(ReservationDTO dto);

    @Mapping(target = "livreId", source = "livre.id")
    @Mapping(target = "membreId", source = "membre.id")
    @Mapping(target = "livre", source = "livre")
    @Mapping(target = "membre", source = "membre")
    @Mapping(target = "livreTitre", source = "livre.titre")
    @Mapping(target = "livreAuteur", source = "livre.auteur")
    @Mapping(target = "membreNomComplet", expression = "java(reservation.getMembre().getNomComplet())")
    @Mapping(target = "membreEmail", source = "membre.email")
    ReservationDTO toDto(Reservation reservation);

    List<ReservationDTO> toDtoList(List<Reservation> reservations);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "livre", ignore =true)
    @Mapping(target = "membre", ignore = true)
    @Mapping(target = "dateReservation", ignore = true)
    @Mapping(target = "dateExpiration", ignore = true)
    @Mapping(target = "dateCreation", ignore = true)
    @Mapping(target = "dateModification", ignore = true)
    @Mapping(target = "version", ignore = true)
    void updateEntity(@MappingTarget Reservation entity, ReservationDTO dto);

    default Reservation toEntityWithRelations(ReservationDTO dto, Livre livre, Membre membre) {
        if (dto == null) {
            return null;
        }

        Reservation reservation = toEntity(dto);
        reservation.setLivre(livre);
        reservation.setMembre(membre);

        return reservation;
    }
}