package oi.hamadeni.quikpay.filter;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import jakarta.ejb.EJB;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;
import oi.hamadeni.quikpay.service.JwtService;
import oi.hamadeni.quikpay.util.CookieUtil;

import java.io.IOException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@WebFilter(urlPatterns = "/*")
public class JwtFilter implements Filter {

    @EJB private JwtService     jwtService;
    @EJB private UtilisateurDAO utilisateurDAO;

    // Routes publiques (accessibles sans authentification)
    private static final Set<String> PUBLIC_PATHS = new HashSet<>(Arrays.asList(
            "/login.xhtml",
            "/forgot-password.xhtml",
            "/reset-password.xhtml",
            "/activation-rh.xhtml",
            "/landing.xhtml",
            "/index.xhtml",
            "/jakarta.faces.resource/",
            "/javax.faces.resource/",
            "/css/",
            "/js/"
    ));

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest  request  = (HttpServletRequest)  req;
        HttpServletResponse response = (HttpServletResponse) res;

        String path = request.getRequestURI();
        String contextPath = request.getContextPath();
        String relativePath = path.substring(contextPath.length());
        //c'est pour debugger
        System.out.println("DEBUG: Le Filtre JWT s'exécute pour le chemin : " + ((HttpServletRequest)req).getRequestURI());

        // ── 1. Routes publiques → laisser passer (NE PAS vérifier JWT) ──
        if (isPublicPath(relativePath)) {
            chain.doFilter(req, res);
            return;
        }

        // ── 2. Routes protégées → vérifier JWT ──────────────────────────
        String accessToken = CookieUtil.getCookieValue(request, JwtService.ACCESS_COOKIE);

        if (accessToken != null && !accessToken.isEmpty() && !"null".equals(accessToken)) {
            try {
                if (jwtService.estValide(accessToken) && jwtService.estAccessToken(accessToken)) {
                    injecterContexte(request, accessToken);
                    Role role = jwtService.extraireRole(accessToken);
                    if (!roleAutorise(relativePath, role)) {
                        response.sendRedirect(contextPath + "/login.xhtml");
                        return;
                    }
                    chain.doFilter(req, res);
                    return;
                }
            } catch (JwtException e) {
                // Token invalide, continuer
            }
        }

        // ── 3. Essayer le refresh token ─────────────────────────────────
        String refreshToken = CookieUtil.getCookieValue(request, JwtService.REFRESH_COOKIE);
        if (refreshToken != null && !refreshToken.isEmpty() && !"null".equals(refreshToken)) {
            try {
                if (jwtService.estValide(refreshToken) && jwtService.estRefreshToken(refreshToken)) {
                    Long userId = jwtService.extraireUserId(refreshToken);
                    Utilisateur u = utilisateurDAO.findById(userId);
                    if (u != null && u.isActif()) {
                        String newAccess = jwtService.genererAccessToken(u.getId(), u.getEmail(), u.getRole());
                        CookieUtil.setCookie(response, JwtService.ACCESS_COOKIE, newAccess,
                                (int)(JwtService.ACCESS_TOKEN_MS / 1000));
                        injecterContexte(request, newAccess);
                        chain.doFilter(req, res);
                        return;
                    }
                }
            } catch (JwtException | NumberFormatException e) {
                // Ignorer
            }
        }

        // ── 4. Non authentifié → rediriger vers login ───────────────────
        response.sendRedirect(contextPath + "/login.xhtml");
    }

    private boolean isPublicPath(String path) {
        for (String publicPath : PUBLIC_PATHS) {
            if (path.contains(publicPath)) {
                return true;
            }
        }
        return false;
    }

    private void injecterContexte(HttpServletRequest request, String token) {
        try {
            Claims claims = jwtService.valider(token);
            String subject = claims.getSubject();
            if (subject != null && !subject.isEmpty() && !"null".equals(subject)) {
                request.setAttribute("jwt_userId", Long.parseLong(subject));
            }
            request.setAttribute("jwt_email", claims.get("email", String.class));
            request.setAttribute("jwt_role", claims.get("role", String.class));
        } catch (JwtException | NumberFormatException e) {
            // Ignorer
        }
    }

    private boolean roleAutorise(String path, Role role) {
        if (role == null) return false;
        if (path.contains("/admin/") && role != Role.Admin) return false;
        if (path.contains("/rh/") && role != Role.RH) return false;
        if (path.contains("/employe/") && role != Role.Employe) return false;
        return true;
    }
}