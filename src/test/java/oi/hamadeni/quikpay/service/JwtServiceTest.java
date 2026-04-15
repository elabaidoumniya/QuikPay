package oi.hamadeni.quikpay.service;

import static org.junit.jupiter.api.Assertions.*;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import oi.hamadeni.quikpay.enums.Role;

@DisplayName("JwtService — Tests unitaires")
class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        jwtService.init(); // Initialiser la clé secrète
    }

    // =========================================================
    // GÉNÉRATION TESTS
    // =========================================================
    @Nested
    @DisplayName("Génération des tokens")
    class GenerationTests {

        @Test
        @DisplayName("Générer access token avec tous les claims")
        void testGenererAccessToken() {
            String token = jwtService.genererAccessToken(1L, "user@test.com", Role.Admin);

            assertNotNull(token);
            assertTrue(token.split("\\.").length == 3);
        }

        @Test
        @DisplayName("Générer refresh token")
        void testGenererRefreshToken() {
            String token = jwtService.genererRefreshToken(1L);

            assertNotNull(token);
            assertTrue(token.split("\\.").length == 3);
        }
    }

    // =========================================================
    // VALIDATION TESTS
    // =========================================================
    @Nested
    @DisplayName("Validation des tokens")
    class ValidationTests {

        @Test
        @DisplayName("Access token valide")
        void testAccessTokenValide() {
            String token = jwtService.genererAccessToken(1L, "user@test.com", Role.Admin);

            assertTrue(jwtService.estValide(token));
            assertTrue(jwtService.estAccessToken(token));
            assertFalse(jwtService.estRefreshToken(token));
        }

        @Test
        @DisplayName("Refresh token valide")
        void testRefreshTokenValide() {
            String token = jwtService.genererRefreshToken(1L);

            assertTrue(jwtService.estValide(token));
            assertTrue(jwtService.estRefreshToken(token));
            assertFalse(jwtService.estAccessToken(token));
        }

        @Test
        @DisplayName("Token falsifié → invalide")
        void testTokenFalsifie() {
            String token = jwtService.genererAccessToken(1L, "user@test.com", Role.Admin);
            String falsified = token.substring(0, token.length() - 5) + "xxxxx";

            assertFalse(jwtService.estValide(falsified));
        }

        @Test
        @DisplayName("Token null → invalide")
        void testTokenNull() {
            assertFalse(jwtService.estValide(null));
        }

        @Test
        @DisplayName("Token vide → invalide")
        void testTokenVide() {
            assertFalse(jwtService.estValide(""));
        }
    }

    // =========================================================
    // EXTRACTION TESTS
    // =========================================================
    @Nested
    @DisplayName("Extraction des claims")
    class ExtractionTests {

        @Test
        @DisplayName("Extraire userId de l'access token")
        void testExtraireUserId() {
            String token = jwtService.genererAccessToken(42L, "user@test.com", Role.RH);

            Long userId = jwtService.extraireUserId(token);

            assertEquals(42L, userId);
        }

        @Test
        @DisplayName("Extraire email de l'access token")
        void testExtraireEmail() {
            String token = jwtService.genererAccessToken(1L, "john@example.com", Role.Admin);

            String email = jwtService.extraireEmail(token);

            assertEquals("john@example.com", email);
        }

        @Test
        @DisplayName("Extraire rôle de l'access token")
        void testExtraireRole() {
            String token = jwtService.genererAccessToken(1L, "user@test.com", Role.Employe);

            Role role = jwtService.extraireRole(token);

            assertEquals(Role.Employe, role);
        }
    }

    // =========================================================
    // TEMPS RESTANT TESTS
    // =========================================================
    @Nested
    @DisplayName("Temps restant")
    class TempsRestantTests {

        @Test
        @DisplayName("Access token a une durée de vie de 15 min")
        void testAccessTokenTempsRestant() {
            String token = jwtService.genererAccessToken(1L, "user@test.com", Role.Admin);

            long tempsRestant = jwtService.tempsRestantMs(token);

            assertTrue(tempsRestant > 0);
            assertTrue(tempsRestant <= 15 * 60 * 1000); // <= 15 min
        }

        @Test
        @DisplayName("Refresh token a une durée de vie de 7 jours")
        void testRefreshTokenTempsRestant() {
            String token = jwtService.genererRefreshToken(1L);

            long tempsRestant = jwtService.tempsRestantMs(token);

            assertTrue(tempsRestant > 0);
            assertTrue(tempsRestant <= 7 * 24 * 60 * 60 * 1000L); // <= 7 jours
        }

        @Test
        @DisplayName("Token invalide → retourne 0")
        void testTempsRestantTokenInvalide() {
            long tempsRestant = jwtService.tempsRestantMs("invalid.token.here");

            assertEquals(0, tempsRestant);
        }
    }
}