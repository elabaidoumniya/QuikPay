package oi.hamadeni.quikpay.service;


import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.entity.Transaction;
import oi.hamadeni.quikpay.enums.StatutTransaction;
import oi.hamadeni.quikpay.mock.BankingApiMock;
import oi.hamadeni.quikpay.mock.BankingApiMock.ResultatVirement;

import java.time.LocalDate;
import java.util.logging.Logger;

@Stateless
public class VirementService {

    private static final Logger LOG = Logger.getLogger(VirementService.class.getName());

    @EJB
    private BankingApiMock bankingApiMock;

    @EJB
    private TransactionDAO transactionDAO;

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
        } else {
            transaction.setStatut(StatutTransaction.ECHOUE);
            LOG.warning("[VirementService] ECHOUE → "
                    + resultat.getMessageErreur());
        }

        transactionDAO.update(transaction);
        return resultat;
    }
}
