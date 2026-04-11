package oi.hamadeni.quikpay.service;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import oi.hamadeni.quikpay.dao.EntrepriseDAO;
import oi.hamadeni.quikpay.dao.RhInvitationTokenDAO;
import oi.hamadeni.quikpay.dao.UtilisateurDAO;
import oi.hamadeni.quikpay.entity.Entreprise;
import oi.hamadeni.quikpay.entity.RhInvitationToken;
import oi.hamadeni.quikpay.entity.Utilisateur;
import oi.hamadeni.quikpay.enums.Role;
import oi.hamadeni.quikpay.entity.RH;

@Stateless
public class EntrepriseService {

    @EJB private EntrepriseDAO       entrepriseDAO;
    @EJB private UtilisateurDAO      utilisateurDAO;
    @EJB private RhInvitationTokenDAO tokenDAO;
    @EJB private MailService         mailService;
    @EJB private PasswordService     passwordService;

    private static final String APP_BASE_URL = "http://localhost:8080/QuikPay-1.0-SNAPSHOT";


    public Entreprise creerAvecRH(String nom, String siret, String siren,
                                  String telephone, String adresse,
                                  String secteurActivite,
                                  String rhPrenom, String rhNom, String rhEmail) {

        // 1. Créer l'entreprise
        Entreprise entreprise = new Entreprise(
                nom, siret, siren,
                null,          // plus d'email entreprise — remplacé par email RH
                telephone, adresse, null, secteurActivite);
        entrepriseDAO.save(entreprise);

        // 2. Créer le compte RH inactif
        Utilisateur rh = creerCompteRHInactif(rhPrenom, rhNom, rhEmail, entreprise);

        // 3. Générer le token d'invitation et envoyer l'email
        envoyerInvitation(rh, entreprise);

        return entreprise;
    }


    public void remplacerRH(Long entrepriseId,
                            String rhPrenom, String rhNom, String rhEmail) {

        Entreprise entreprise = entrepriseDAO.findById(entrepriseId);
        if (entreprise == null)
            throw new IllegalArgumentException("Entreprise introuvable : " + entrepriseId);

        // Désactiver l'ancien compte RH s'il existe
        Utilisateur ancienRH = utilisateurDAO.findRhByEntrepriseId(entrepriseId);
        if (ancienRH != null) {
            ancienRH.setActif(false);
            utilisateurDAO.update(ancienRH);
        }

        // Créer le nouveau compte RH inactif
        Utilisateur nouveauRH = creerCompteRHInactif(rhPrenom, rhNom, rhEmail, entreprise);

        // Envoyer l'invitation
        envoyerInvitation(nouveauRH, entreprise);
    }

    public void renvoyerInvitationRH(Long entrepriseId) {
        Entreprise entreprise = entrepriseDAO.findById(entrepriseId);
        if (entreprise == null)
            throw new IllegalArgumentException("Entreprise introuvable : " + entrepriseId);

        Utilisateur rh = utilisateurDAO.findRhByEntrepriseId(entrepriseId);
        if (rh == null)
            throw new IllegalStateException("Aucun responsable RH pour cette entreprise.");

        if (rh.isActif())
            throw new IllegalStateException("Le compte RH est déjà actif.");

        envoyerInvitation(rh, entreprise);
    }


    private Utilisateur creerCompteRHInactif(String prenom, String nom,
                                             String email, Entreprise entreprise) {
        RH rh = new RH();
        rh.setPrenom(prenom);
        rh.setNom(nom);
        rh.setEmail(email);
        rh.setPassword("");
        rh.setRole(Role.RH);
        rh.setActif(false);
        rh.setEntreprise(entreprise);
        rh.setDepartement("");       // champ obligatoire dans la table rh
        rh.setLigneDirecte("");
        utilisateurDAO.save(rh);
        return rh;
    }

    private void envoyerInvitation(Utilisateur rh, Entreprise entreprise) {
        // Invalide les anciens tokens actifs pour ce RH
        tokenDAO.invalidateAllForUser(rh.getId());

        // Générer un nouveau token
        String tokenValue = passwordService.genererToken();
        RhInvitationToken token = new RhInvitationToken();
        token.setToken(tokenValue);
        token.setUtilisateur(rh);
        tokenDAO.save(token);

        // Envoyer l'email d'invitation (asynchrone)
        mailService.envoyerInvitationRH(
                rh.getEmail(),
                entreprise.getNom(),
                tokenValue,
                APP_BASE_URL);
    }
}
