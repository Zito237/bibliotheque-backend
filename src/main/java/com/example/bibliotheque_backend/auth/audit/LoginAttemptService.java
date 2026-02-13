package com.example.bibliotheque_backend.auth.audit;

import com.example.bibliotheque_backend.auth.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class LoginAttemptService {

    @Value("${login.attempts.max:5}")
    private int maxAttempts;

    @Value("${login.attempts.block-duration:15}")
    private int blockDuration;

    private final UserRepository userRepository;

    @Transactional
    public void loginSucceeded(String email) {
        userRepository.findByEmail(email).ifPresent(user -> {
            user.resetFailedAttempts();
            userRepository.save(user);
            log.info("Connexion réussie pour: {}", email);
        });
    }

    @Transactional
    public void loginFailed(String email) {
        userRepository.findByEmail(email).ifPresentOrElse(user -> {
            user.incrementFailedAttempts();
            
            if (user.getFailedAttempts() >= maxAttempts) {
                user.lock();
                user.setLockTime(LocalDateTime.now());
                log.warn("Compte verrouillé pour: {} ({} tentatives échouées)", 
                        email, user.getFailedAttempts());
            }
            
            userRepository.save(user);
            log.warn("Tentative de connexion échouée pour: {} (tentative #{})", 
                    email, user.getFailedAttempts());
        }, () -> log.warn("Tentative de connexion sur email inexistant: {}", email));
    }
}