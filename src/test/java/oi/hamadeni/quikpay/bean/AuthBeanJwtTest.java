package oi.hamadeni.quikpay.bean;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.entity.RH;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;
import oi.hamadeni.quikpay.service.JwtService;
import oi.hamadeni.quikpay.service.PasswordService;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthBean JWT — Tests unitaires")
class AuthBeanJwtTest {

    @Mock private UtilisateurDAO utilisateurDAO;
    @Mock private PasswordService passwordService;
    @Mock private JwtService jwtService;
    @Mock private FacesContext facesContext;
    @Mock private ExternalContext externalContext;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;

    @InjectMocks
    private AuthBean authBean;

    private Utilisateur utilisateur;
    private Entreprise entreprise;
    private MockedStatic<FacesContext> facesContextMock;

    @BeforeEach
    void setUp() {
        entreprise = new Entreprise();
        entreprise.setNom("Test Corp");

        utilisateur = new RH();
        utilisateur.setEmail("test@test.com");
        utilisateur.setPassword("hashedPassword");
        utilisateur.setActif(true);
        utilisateur.setRole(Role.Admin);
        utilisateur.setEntreprise(entreprise);

        // Mock FacesContext
        facesContextMock = Mockito.mockStatic(FacesContext.class);
        facesContextMock.when(FacesContext::getCurrentInstance).thenReturn(facesContext);
        when(facesContext.getExternalContext()).thenReturn(externalContext);
        when(externalContext.getRequest()).thenReturn(request);
        when(externalContext.getResponse()).thenReturn(response);
    }

    @AfterEach
    void tearDown() {
        facesContextMock.close();
    }

    // =========================================================
    // LOGIN TESTS
    // =========================================================
    @Nested
    @DisplayName("Login avec JWT")
    class LoginTests {

        @Test
        @DisplayName("Login réussi → génère tokens")
        void testLoginSucces() {
            authBean.setEmail("test@test.com");
            authBean.setPassword("password123");

            when(utilisateurDAO.findByEmail("test@test.com")).thenReturn(utilisateur);
            when(passwordService.verifier("password123", "hashedPassword")).thenReturn(true);
            when(jwtService.genererAccessToken(anyLong(), anyString(), any(Role.class)))
                    .thenReturn("access.token.123");
            when(jwtService.genererRefreshToken(anyLong()))
                    .thenReturn("refresh.token.456");

            String result = authBean.login();

            assertNull(result);
            assertEquals("", authBean.getErreur());
            verify(jwtService).genererAccessToken(anyLong(), anyString(), any(Role.class));
            verify(jwtService).genererRefreshToken(anyLong());
        }

        @Test
        @DisplayName("Email incorrect → erreur")
        void testEmailIncorrect() {
            authBean.setEmail("wrong@test.com");
            authBean.setPassword("password123");

            when(utilisateurDAO.findByEmail("wrong@test.com")).thenReturn(null);

            String result = authBean.login();

            assertNull(result);
            assertEquals("Email ou mot de passe incorrect.", authBean.getErreur());
            verify(jwtService, never()).genererAccessToken(any(), any(), any());
        }

        @Test
        @DisplayName("Mot de passe incorrect → erreur")
        void testMotDePasseIncorrect() {
            authBean.setEmail("test@test.com");
            authBean.setPassword("wrongpassword");

            when(utilisateurDAO.findByEmail("test@test.com")).thenReturn(utilisateur);
            when(passwordService.verifier("wrongpassword", "hashedPassword")).thenReturn(false);

            String result = authBean.login();

            assertNull(result);
            assertEquals("Email ou mot de passe incorrect.", authBean.getErreur());
        }

        @Test
        @DisplayName("Compte inactif → erreur")
        void testCompteInactif() {
            utilisateur.setActif(false);
            authBean.setEmail("test@test.com");
            authBean.setPassword("password123");

            when(utilisateurDAO.findByEmail("test@test.com")).thenReturn(utilisateur);
            when(passwordService.verifier("password123", "hashedPassword")).thenReturn(true);

            String result = authBean.login();

            assertNull(result);
            assertEquals("Votre compte n'est pas encore activé.", authBean.getErreur());
        }

        @Test
        @DisplayName("Compte sans entreprise (non admin) → erreur")
        void testCompteSansEntreprise() {
            utilisateur.setEntreprise(null);
            utilisateur.setRole(Role.RH);
            authBean.setEmail("test@test.com");
            authBean.setPassword("password123");

            when(utilisateurDAO.findByEmail("test@test.com")).thenReturn(utilisateur);
            when(passwordService.verifier("password123", "hashedPassword")).thenReturn(true);

            String result = authBean.login();

            assertNull(result);
            assertEquals("Votre compte n'est pas associé à une entreprise.", authBean.getErreur());
        }
    }

    // =========================================================
    // LOGOUT TESTS
    // =========================================================
    @Nested
    @DisplayName("Logout")
    class LogoutTests {

        @Test
        @DisplayName("Logout réinitialise les champs et supprime les cookies")
        void testLogout() {
            authBean.setEmail("test@test.com");
            authBean.setPassword("password123");

            String result = authBean.logout();

            assertEquals("/login.xhtml?faces-redirect=true", result);
            assertEquals("", authBean.getEmail());
            assertEquals("", authBean.getPassword());
            assertEquals("", authBean.getErreur());
        }
    }

    // =========================================================
    // FORGOT PASSWORD TESTS
    // =========================================================
    @Nested
    @DisplayName("Forgot Password")
    class ForgotPasswordTests {

        @Test
        @DisplayName("Email valide → demande de reset")
        void testDemanderResetEmailValide() {
            authBean.setForgotEmail("test@test.com");

            when(utilisateurDAO.findByEmail("test@test.com")).thenReturn(utilisateur);
            when(passwordService.genererToken()).thenReturn("reset-token-123");

            String result = authBean.demanderReset();

            assertNull(result);
            assertTrue(authBean.isForgotSent());
            assertTrue(authBean.getForgotMessage().contains("Si cet email est enregistré"));
        }

        @Test
        @DisplayName("Email vide → erreur")
        void testDemanderResetEmailVide() {
            authBean.setForgotEmail("");

            String result = authBean.demanderReset();

            assertNull(result);
            assertFalse(authBean.isForgotSent());
            assertEquals("Veuillez saisir votre adresse email.", authBean.getForgotMessage());
        }

        @Test
        @DisplayName("Email inexistant → message neutre (sécurité)")
        void testDemanderResetEmailInexistant() {
            authBean.setForgotEmail("inexistant@test.com");

            when(utilisateurDAO.findByEmail("inexistant@test.com")).thenReturn(null);

            String result = authBean.demanderReset();

            assertNull(result);
            assertTrue(authBean.isForgotSent());
            assertTrue(authBean.getForgotMessage().contains("Si cet email est enregistré"));
        }
    }

    // =========================================================
    // RESET PASSWORD TESTS
    // =========================================================
    @Nested
    @DisplayName("Reset Password")
    class ResetPasswordTests {

        @Test
        @DisplayName("Token valide → affiche formulaire")
        void testValiderTokenDepuisUrlValide() {
            authBean.setResetToken("valid-token");
            when(passwordService.tokenValide("valid-token")).thenReturn(true);

            authBean.validerTokenDepuisUrl();

            assertTrue(authBean.isTokenValide());
            assertEquals("", authBean.getResetErreur());
        }

        @Test
        @DisplayName("Token invalide → erreur")
        void testValiderTokenDepuisUrlInvalide() {
            authBean.setResetToken("invalid-token");
            when(passwordService.tokenValide("invalid-token")).thenReturn(false);

            authBean.validerTokenDepuisUrl();

            assertFalse(authBean.isTokenValide());
            assertTrue(authBean.getResetErreur().contains("expiré"));
        }

        @Test
        @DisplayName("Token null → erreur")
        void testValiderTokenDepuisUrlNull() {
            authBean.setResetToken(null);

            authBean.validerTokenDepuisUrl();

            assertFalse(authBean.isTokenValide());
            assertEquals("Lien invalide ou manquant.", authBean.getResetErreur());
        }

        @Test
        @DisplayName("Réinitialisation réussie")
        void testReinitialiserMotDePasseSucces() {
            authBean.setResetToken("valid-token");
            authBean.setNouveauMotDePasse("NewPass123!");
            authBean.setConfirmMotDePasse("NewPass123!");

            when(passwordService.messageErreurMotDePasse("NewPass123!")).thenReturn(null);
            when(passwordService.reinitialiserMotDePasse("valid-token", "NewPass123!")).thenReturn(true);

            String result = authBean.reinitialiserMotDePasse();

            assertNull(result);
            assertTrue(authBean.getResetSucces().contains("réinitialisé"));
            assertEquals("", authBean.getResetErreur());
        }

        @Test
        @DisplayName("Mots de passe ne correspondent pas → erreur")
        void testReinitialiserMotDePasseMismatch() {
            authBean.setResetToken("valid-token");
            authBean.setNouveauMotDePasse("NewPass123!");
            authBean.setConfirmMotDePasse("DifferentPass123!");

            String result = authBean.reinitialiserMotDePasse();

            assertNull(result);
            assertEquals("Les mots de passe ne correspondent pas.", authBean.getResetErreur());
        }

        @Test
        @DisplayName("Mot de passe trop simple → erreur")
        void testReinitialiserMotDePasseTropSimple() {
            authBean.setResetToken("valid-token");
            authBean.setNouveauMotDePasse("simple");
            authBean.setConfirmMotDePasse("simple");

            when(passwordService.messageErreurMotDePasse("simple"))
                    .thenReturn("Le mot de passe doit contenir au moins 8 caractères.");

            String result = authBean.reinitialiserMotDePasse();

            assertNull(result);
            assertEquals("Le mot de passe doit contenir au moins 8 caractères.", authBean.getResetErreur());
        }

        @Test
        @DisplayName("Token expiré → erreur")
        void testReinitialiserMotDePasseTokenExpire() {
            authBean.setResetToken("expired-token");
            authBean.setNouveauMotDePasse("NewPass123!");
            authBean.setConfirmMotDePasse("NewPass123!");

            when(passwordService.messageErreurMotDePasse("NewPass123!")).thenReturn(null);
            when(passwordService.reinitialiserMotDePasse("expired-token", "NewPass123!")).thenReturn(false);

            String result = authBean.reinitialiserMotDePasse();

            assertNull(result);
            assertTrue(authBean.getResetErreur().contains("expiré"));
        }
    }
}