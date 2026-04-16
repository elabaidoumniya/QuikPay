
package oi.hamadeni.quikpay.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Utilitaire pour la gestion des cookies JWT.
 *
 * Règles de sécurité appliquées :
 *  - HttpOnly  → inaccessible au JavaScript (protection XSS)
 *  - Secure    → transmis uniquement en HTTPS (désactivé en dev local)
 *  - SameSite=Strict → protection CSRF
 *  - Path=/    → valable sur toute l'application
 */
public class CookieUtil {

    private CookieUtil() {}

    // Détecte si on est en production (HTTPS) ou en dev local
    private static final boolean IS_PROD =
            "true".equalsIgnoreCase(System.getenv("QUIKPAY_PROD"));

    /**
     * Crée et ajoute un cookie JWT sécurisé à la réponse.
     *
     * @param response     réponse HTTP
     * @param name         nom du cookie (ex: "qp_access")
     * @param value        valeur (token JWT)
     * @param maxAgeSeconds durée de vie en secondes (0 = session)
     */
    public static void setCookie(HttpServletResponse response,
                                 String name,
                                 String value,
                                 int maxAgeSeconds) {
        Cookie cookie = new Cookie(name, value);
        cookie.setHttpOnly(true);
        cookie.setSecure(IS_PROD);        // true en prod (HTTPS)
        cookie.setPath("/");
        cookie.setMaxAge(maxAgeSeconds);

        // SameSite=Strict via header Set-Cookie manuel
        // (l'API Cookie Jakarta ne supporte pas encore SameSite nativement)
        String cookieHeader = name + "=" + value
                + "; Path=/"
                + "; Max-Age=" + maxAgeSeconds
                + "; HttpOnly"
                + (IS_PROD ? "; Secure" : "")
                + "; SameSite=Strict";

        response.addHeader("Set-Cookie", cookieHeader);
    }

    /**
     * Supprime un cookie (expiration immédiate, valeur vide).
     */
    public static void deleteCookie(HttpServletResponse response, String name) {
        String cookieHeader = name + "="
                + "; Path=/"
                + "; Max-Age=0"
                + "; HttpOnly"
                + (IS_PROD ? "; Secure" : "")
                + "; SameSite=Strict";
        response.addHeader("Set-Cookie", cookieHeader);
    }

    /**
     * Lit la valeur d'un cookie par son nom.
     * Retourne null si absent.
     */
    public static String getCookieValue(HttpServletRequest request, String name) {
        if (request.getCookies() == null) return null;
        for (Cookie c : request.getCookies()) {
            if (name.equals(c.getName())) {
                return c.getValue();
            }
        }
        return null;
    }
}