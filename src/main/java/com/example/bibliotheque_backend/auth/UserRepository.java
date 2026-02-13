package com.example.bibliotheque_backend.auth;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    boolean existsByEmail(String email);

    Optional<User> findByMembreId(Long membreId);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.derniereConnexion = :date WHERE u.id = :id")
    void updateDerniereConnexion(@Param("id") Long id, @Param("date") LocalDateTime date);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.failedAttempts = :attempts WHERE u.email = :email")
    void updateFailedAttempts(@Param("email") String email, @Param("attempts") int attempts);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.lockTime = :lockTime WHERE u.email = :email")
    void updateLockTime(@Param("email") String email, @Param("lockTime") LocalDateTime lockTime);
}