package com.example.bibliotheque_backend.auth.password;

import com.example.bibliotheque_backend.auth.User;
import com.example.bibliotheque_backend.auth.UserRepository;
import com.example.bibliotheque_backend.auth.token.PasswordResetToken;
import com.example.bibliotheque_backend.auth.token.PasswordResetTokenRepository;
import com.example.bibliotheque_backend.common.exception.BusinessException;
import com.example.bibliotheque_backend.common.exception.NotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class PasswordResetService {

    @Value("${jwt.reset-password-expiration:900000}")
    private Long resetTokenDurationMs;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    private final PasswordResetTokenRepository tokenRepository;
    private final UserRepository userRepository;
    private final JavaMailSender mailSender;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void createPasswordResetToken(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new NotFoundException("Utilisateur avec email: " + email));

        // Supprimer les anciens tokens
        tokenRepository.deleteByUser(user);

        // Créer un nouveau token
        String token = UUID.randomUUID().toString();
        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(token)
                .user(user)
                .expiryDate(LocalDateTime.now().plusMinutes(15))
                .used(false)
                .build();

        tokenRepository.save(resetToken);

        // Envoyer l'email
        sendResetEmail(user.getEmail(), token);
        log.info("Token de réinitialisation créé pour l'utilisateur: {}", email);
    }

    @Transactional
    public void resetPassword(String token, String newPassword) {
        PasswordResetToken resetToken = tokenRepository.findByToken(token)
                .orElseThrow(() -> new BusinessException("Token invalide"));

        if (!resetToken.isValid()) {
            tokenRepository.delete(resetToken);
            throw new BusinessException("Token expiré ou déjà utilisé");
        }

        User user = resetToken.getUser();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        // Marquer le token comme utilisé
        resetToken.setUsed(true);
        tokenRepository.save(resetToken);

        log.info("Mot de passe réinitialisé pour l'utilisateur: {}", user.getEmail());
    }

    private void sendResetEmail(String email, String token) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setTo(email);
        message.setSubject("Réinitialisation de votre mot de passe");
        message.setText(String.format(
                "Bonjour,\n\n" +
                "Vous avez demandé la réinitialisation de votre mot de passe.\n\n" +
                "Cliquez sur le lien suivant : %s/reset-password?token=%s\n\n" +
                "Ce lien expirera dans 15 minutes.\n\n" +
                "Si vous n'êtes pas à l'origine de cette demande, ignorez cet email.\n\n" +
                "Cordialement,\nL'équipe de la Bibliothèque",
                frontendUrl, token
        ));
        mailSender.send(message);
    }

    @Scheduled(cron = "0 0 1 * * *") // Tous les jours à 1h
    @Transactional
    public void cleanExpiredTokens() {
        tokenRepository.deleteAllExpiredSince(LocalDateTime.now());
        log.info("Nettoyage des tokens de réinitialisation expirés effectué");
    }
}