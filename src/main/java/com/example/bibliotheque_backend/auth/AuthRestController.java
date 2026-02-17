package com.example.bibliotheque_backend.auth;

import com.example.bibliotheque_backend.auth.audit.LoginAttemptService;
import com.example.bibliotheque_backend.auth.dto.*;
import com.example.bibliotheque_backend.auth.jwt.JwtService;
import com.example.bibliotheque_backend.auth.token.RefreshToken;
import com.example.bibliotheque_backend.auth.token.RefreshTokenService;
import com.example.bibliotheque_backend.common.exception.BusinessException;
import com.example.bibliotheque_backend.membre.Membre;
import com.example.bibliotheque_backend.membre.MembreDTO;
import com.example.bibliotheque_backend.membre.MembreMapper;
import com.example.bibliotheque_backend.membre.MembreRepository;
import com.example.bibliotheque_backend.membre.MembreService;
import io.github.bucket4j.Bucket;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "http://localhost:3000")
public class AuthRestController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;
    private final MembreService membreService;
    private final MembreRepository membreRepository;
    private final MembreMapper membreMapper;
    private final Bucket loginBucket;

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequestDto request,
                                   HttpServletRequest httpRequest) {
        // Rate limiting
        if (!loginBucket.tryConsume(1)) {
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Trop de tentatives. Veuillez réessayer dans 1 minute.")
                            .build());
        }

        try {
            // Authentification
            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
            );

            SecurityContextHolder.getContext().setAuthentication(authentication);
            User user = (User) authentication.getPrincipal();

            // Vérifier si le compte est verrouillé
            if (!user.isAccountNonLocked()) {
                return ResponseEntity.status(HttpStatus.LOCKED)
                        .body(MessageResponseDto.builder()
                                .success(false)
                                .message("Compte verrouillé. Réessayez dans 15 minutes.")
                                .build());
            }

            // Générer tokens
            String accessToken = jwtService.generateToken(user);
            RefreshToken refreshToken = refreshTokenService.createRefreshToken(user.getId(), httpRequest);

            // Réinitialiser les tentatives échouées
            loginAttemptService.loginSucceeded(user.getEmail());

            // Récupérer les infos du membre si existant
            String nom = user.getMembre() != null ? user.getMembre().getNom() : "";
            String prenom = user.getMembre() != null ? user.getMembre().getPrenom() : "";

            JwtResponseDto response = JwtResponseDto.builder()
                    .accessToken(accessToken)
                    .refreshToken(refreshToken.getToken())
                    .id(user.getId())
                    .email(user.getEmail())
                    .role(user.getRole().name())
                    .nom(nom)
                    .prenom(prenom)
                    .expiresIn(jwtService.getJwtExpiration())
                    .message("Connexion réussie")
                    .build();

            log.info("Connexion réussie pour: {}", user.getEmail());
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException e) {
            loginAttemptService.loginFailed(request.getEmail());
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Email ou mot de passe incorrect")
                            .build());
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequestDto request) {
        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.badRequest()
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Un compte avec cet email existe déjà")
                            .build());
        }

        // Vérifier que les mots de passe correspondent
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            return ResponseEntity.badRequest()
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Les mots de passe ne correspondent pas")
                            .build());
        }

        // Vérifier les conditions d'utilisation
        if (!request.getAccepterConditions()) {
            return ResponseEntity.badRequest()
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Vous devez accepter les conditions d'utilisation")
                            .build());
        }

        try {
            // Créer le membre associé
            MembreDTO membreDTO = MembreDTO.builder()
                    .nom(request.getNom())
                    .prenom(request.getPrenom())
                    .email(request.getEmail())
                    .telephone(request.getTelephone())
                    .dateInscription(LocalDate.now())
                    .actif(true)
                    .build();

            membreDTO = membreService.createMembre(membreDTO);

// Créer l'utilisateur
            User user = User.builder()
                    .email(request.getEmail())
                    .password(passwordEncoder.encode(request.getPassword()))
                    .role(request.getRole() != null ? User.Role.valueOf(request.getRole()) : User.Role.MEMBRE)
                    .actif(true)
                    .locked(false)
                    .failedAttempts(0)
                    .membre(membreMapper.toEntity(membreDTO))
                    .build();

            userRepository.save(user);

            log.info("Nouvel utilisateur enregistré: {}", user.getEmail());

            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(MessageResponseDto.builder()
                            .success(true)
                            .message("Compte créé avec succès. Vous pouvez maintenant vous connecter.")
                            .build());

        } catch (Exception e) {
            log.error("Erreur lors de l'inscription", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Erreur lors de la création du compte: " + e.getMessage())
                            .build());
        }
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> refreshToken(@Valid @RequestBody RefreshTokenRequestDto request,
                                          HttpServletRequest httpRequest) {
        try {
            String refreshToken = request.getRefreshToken();
            
            RefreshToken token = refreshTokenService.findByToken(refreshToken)
                    .orElseThrow(() -> new BusinessException("Refresh token invalide"));

            refreshTokenService.verifyExpiration(token);

            User user = token.getUser();
            String accessToken = jwtService.generateToken(user);

            Map<String, String> response = new HashMap<>();
            response.put("access_token", accessToken);
            response.put("refresh_token", refreshToken);
            response.put("token_type", "Bearer");

            log.info("Token rafraîchi pour: {}", user.getEmail());
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(MessageResponseDto.builder()
                            .success(false)
                            .message("Token invalide ou expiré")
                            .build());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            String token = authHeader.substring(7);
            String email = jwtService.extractUsername(token);
            
            userRepository.findByEmail(email).ifPresent(user -> {
                refreshTokenService.revokeAllUserTokens(user.getId());
                log.info("Déconnexion de l'utilisateur: {}", email);
            });
        }

        return ResponseEntity.ok(MessageResponseDto.builder()
                .success(true)
                .message("Déconnexion réussie")
                .build());
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        User user = (User) authentication.getPrincipal();
        
        Map<String, Object> userInfo = new HashMap<>();
        userInfo.put("id", user.getId());
        userInfo.put("email", user.getEmail());
        userInfo.put("role", user.getRole());
        userInfo.put("actif", user.getActif());

        if (user.getMembre() != null) {
            userInfo.put("membreId", user.getMembre().getId());
            userInfo.put("nom", user.getMembre().getNom());
            userInfo.put("prenom", user.getMembre().getPrenom());
            userInfo.put("telephone", user.getMembre().getTelephone());
        }

        return ResponseEntity.ok(userInfo);
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token) {
        // Implémentation de la vérification d'email
        return ResponseEntity.ok(MessageResponseDto.builder()
                .success(true)
                .message("Email vérifié avec succès")
                .build());
    }
}