package oi.hamadeni.quikpay.service;
import jakarta.inject.Inject;
import jakarta.websocket.Session;

import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import oi.hamadeni.quikpay.dao.NotificationDAO;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.entity.Employe;
import oi.hamadeni.quikpay.entity.Notification;
import oi.hamadeni.quikpay.entity.Transaction;
import oi.hamadeni.quikpay.enums.NotificationType;
import oi.hamadeni.quikpay.enums.StatutTransaction;
import oi.hamadeni.quikpay.mock.BankingApiMock;
import oi.hamadeni.quikpay.mock.BankingApiMock.ResultatVirement;
import oi.hamadeni.quikpay.websocket.SessionRegistry;

import java.time.LocalDate;
import java.util.logging.Logger;

@Stateless
public class VirementService {

    private static final Logger LOG = Logger.getLogger(VirementService.class.getName());

    @EJB
    private BankingApiMock bankingApiMock;

    @EJB
    private TransactionDAO transactionDAO;

    @EJB
    private NotificationDAO notificationDAO;

    @Inject
    private SessionRegistry sessionRegistry;

    // ────────────────────────────────────────────────────────────
    // EFFECTUER LE VIREMENT D'UNE TRANSACTION VALIDÉE
    // ────────────────────────────────────────────────────────────
    public ResultatVirement effectuerVirement(Transaction transaction) {
        LOG.info("[VirementService] Démarrage virement → Transaction ID: "
                + transaction.getId());

        // ── Vérifier que la transaction est bien VALIDEE ──────────
        if (!StatutTransaction.VALIDEE.equals(transaction.getStatut())) {
            LOG.warning("[VirementService] Statut invalide : "
                    + transaction.getStatut());
            return ResultatVirement.echec("STATUT_INVALIDE");
        }
        // ── Récupérer l'employé concerné ──────────────────────────
        Employe employe = transaction.getCompteBancaire().getEmploye();
        String employeId = String.valueOf(employe.getId());
        //String employeNom = employe.getPrenom() + " " + employe.getNom();

        // ── Appel Banking API Mock ────────────────────────────────
        ResultatVirement resultat = bankingApiMock.effectuerVirement(
                transaction.getCompteBancaire(),
                transaction.getMontant()
        );

        // ── Mise à jour statut selon résultat ─────────────────────
        if (resultat.isSucces()) {
            transaction.setStatut(StatutTransaction.TRANSFERE);
            transaction.setDateEffective(LocalDate.now());
            LOG.info("[VirementService] TRANSFERE → REF: "
                    + resultat.getReferenceVirement());

            envoyerNotification(
                    employeId,
                    NotificationType.virement_transfere,
                    "Votre virement de " + transaction.getMontant()
                            + " MAD a été effectué avec succès. Réf: "
                            + resultat.getReferenceVirement()
            );
        } else {
            transaction.setStatut(StatutTransaction.ECHOUE);
            LOG.warning("[VirementService] ECHOUE → "
                    + resultat.getMessageErreur());
        }

        transactionDAO.update(transaction);
        return resultat;
    }

    private void envoyerNotification(String userId, NotificationType type, String content) {
        // 1. Persister en base
        Notification notification = new Notification(userId, type, content);
        notificationDAO.save(notification);

        // 2. Envoyer en temps réel si l'utilisateur est connecté
        for (Session session : sessionRegistry.getSessions(userId)) {
            if (session.isOpen()) {
                session.getAsyncRemote().sendObject(notification);
            }
        }
    }
}
