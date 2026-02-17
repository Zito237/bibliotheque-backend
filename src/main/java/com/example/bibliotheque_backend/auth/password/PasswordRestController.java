package com.example.bibliotheque_backend.auth.password;

import com.example.bibliotheque_backend.auth.dto.MessageResponseDto;
import com.example.bibliotheque_backend.auth.dto.ResetPasswordConfirmRequestDto;
import com.example.bibliotheque_backend.auth.password.PasswordResetService;
import com.example.bibliotheque_backend.auth.User;
import com.example.bibliotheque_backend.auth.UserRepository;
import com.example.bibliotheque_backend.common.exception.BusinessException;
import com.example.bibliotheque_backend.auth.dto.ChangePasswordRequestDto;
import com.example.bibliotheque_backend.auth.dto.ResetPasswordRequestDto;
import io.github.bucket4j.Bucket;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/password")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
public class PasswordRestController {

    private final PasswordResetService passwordResetService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final Bucket passwordResetBucket;

    @PostMapping("/reset-request")
    public ResponseEntity<?> requestPasswordReset(@Valid @RequestBody ResetPasswordRequestDto request) {
        // Rate limiting
        if (!passwordResetBucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Trop de demandes. Veuillez réessayer plus tard.")
                            .build());
        }

        try {
            passwordResetService.createPasswordResetToken(request.getEmail());

            // Toujours retourner un message positif même si l'email n'existe pas (sécurité)
            return ResponseEntity.ok(MessageResponseDto.builder()
                    .success(true)
                    .message("Si un compte existe avec cet email, vous recevrez un lien de réinitialisation.")
                    .build());

        } catch (Exception e) {
            log.error("Erreur lors de la demande de reset", e);
            return ResponseEntity.ok(MessageResponseDto.builder()
                    .success(true)
                    .message("Si un compte existe avec cet email, vous recevrez un lien de réinitialisation.")
                    .build());
        }
    }

    @PostMapping("/reset")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordConfirmRequestDto request) {
        try {
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                return ResponseEntity.badRequest()
                        .body(MessageResponseDto.builder()
                                .success(false)
                                .message("Les mots de passe ne correspondent pas")
                                .build());
            }

            passwordResetService.resetPassword(request.getToken(), request.getNewPassword());

            return ResponseEntity.ok(MessageResponseDto.builder()
                    .success(true)
                    .message("Mot de passe réinitialisé avec succès")
                    .build());

        } catch (BusinessException e) {
            return ResponseEntity.badRequest()
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message(e.getMessage())
                            .build());
        }
    }

    @PostMapping("/change")
    public ResponseEntity<?> changePassword(@Valid @RequestBody ChangePasswordRequestDto request,
                                            Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = (User) authentication.getPrincipal();

        try {
            // Vérifier l'ancien mot de passe
            if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
                return ResponseEntity.badRequest()
                        .body(MessageResponseDto.builder()
                                .success(false)
                                .message("Ancien mot de passe incorrect")
                                .build());
            }

            // Vérifier que les nouveaux mots de passe correspondent
            if (!request.getNewPassword().equals(request.getConfirmPassword())) {
                return ResponseEntity.badRequest()
                        .body(MessageResponseDto.builder()
                                .success(false)
                                .message("Les nouveaux mots de passe ne correspondent pas")
                                .build());
            }

            // Mettre à jour le mot de passe
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userRepository.save(user);

            log.info("Mot de passe changé pour l'utilisateur: {}", user.getEmail());

            return ResponseEntity.ok(MessageResponseDto.builder()
                    .success(true)
                    .message("Mot de passe modifié avec succès")
                    .build());

        } catch (Exception e) {
            log.error("Erreur lors du changement de mot de passe", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Erreur lors du changement de mot de passe")
                            .build());
        }
    }
}