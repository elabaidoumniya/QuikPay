package oi.hamadeni.quikpay.service;



import jakarta.ejb.EJB;
import jakarta.ejb.Stateless;
import oi.hamadeni.quikpay.dao.CompteBancaireDAO;
import oi.hamadeni.quikpay.dao.RegleDAO;
import oi.hamadeni.quikpay.dao.TransactionDAO;
import oi.hamadeni.quikpay.entity.*;
import oi.hamadeni.quikpay.enums.StatutTransaction;
import oi.hamadeni.quikpay.mock.BankingApiMock.ResultatVirement;

import java.time.LocalDateTime;
import java.util.logging.Logger;

@Stateless
public class RetraitService {

    private static final Logger LOG = Logger.getLogger(RetraitService.class.getName());

    @EJB private TransactionDAO    transactionDAO;
    @EJB private CompteBancaireDAO compteBancaireDAO;
    @EJB private RegleDAO          regleDAO;
    @EJB private SalaireService    salaireService;
    @EJB private VirementService   virementService;

    // ────────────────────────────────────────────────────────────
    // DEMANDE DE RETRAIT
    // ────────────────────────────────────────────────────────────
    public ResultatRetrait demanderRetrait(Employe employe, Double montant) {

        // ── 1. Vérifier règles ────────────────────────────────────
        if (!salaireService.isRetraitAutorise(employe, montant))
            return ResultatRetrait.REFUSE;

        // ── 2. Compte principal ───────────────────────────────────
        CompteBancaire comptePrincipal = compteBancaireDAO
                .findComptePrincipalByEmployeId(employe.getId());
        if (comptePrincipal == null)
            return ResultatRetrait.COMPTE_INTROUVABLE;

        // ── 3. Règle entreprise ───────────────────────────────────
        RegleEntreprise regle = regleDAO
                .findByEntrepriseId(employe.getEntreprise().getId());
        if (regle == null)
            return ResultatRetrait.REGLE_INTROUVABLE;

        // ── 4. Créer la transaction EN_ATTENTE ────────────────────
        Transaction transaction = new Transaction();
        transaction.setMontant(montant);
        transaction.setDateDemande(LocalDateTime.now());
        transaction.setCompteBancaire(comptePrincipal);
        transaction.setStatut(StatutTransaction.EN_ATTENTE);
        transactionDAO.save(transaction);

        LOG.info("[RetraitService] Transaction créée ID: "
                + transaction.getId() + " | Montant: " + montant);

        // ── 5. Validation auto si montant < plafond ───────────────
        if (montant < regle.getPlafondMontantRetrait()) {
            return validerEtVirer(transaction);
        }

        // ── 6. Sinon → attente validation RH ─────────────────────
        LOG.info("[RetraitService] En attente validation RH");
        return ResultatRetrait.EN_ATTENTE_VALIDATION_RH;
    }

    // ────────────────────────────────────────────────────────────
    // VALIDATION PAR LE RH
    // EN_ATTENTE → VALIDEE → TRANSFERE
    // ────────────────────────────────────────────────────────────
    public ResultatRetrait validerParRH(Transaction transaction) {

        // ── Vérifier statut EN_ATTENTE ────────────────────────────
        if (!StatutTransaction.EN_ATTENTE.equals(transaction.getStatut())) {
            LOG.warning("[RetraitService] Validation RH impossible, statut: "
                    + transaction.getStatut());
            return ResultatRetrait.REFUSE;
        }

        // ── Passer à VALIDEE ──────────────────────────────────────
        transaction.setStatut(StatutTransaction.VALIDEE);
        transactionDAO.update(transaction);
        LOG.info("[RetraitService] Transaction VALIDEE par RH → ID: "
                + transaction.getId());

        // ── Lancer le virement ────────────────────────────────────
        return validerEtVirer(transaction);
    }

    // ────────────────────────────────────────────────────────────
    // REJETER PAR LE RH
    // ────────────────────────────────────────────────────────────
    public ResultatRetrait rejeterParRH(Transaction transaction) {
        if (!StatutTransaction.EN_ATTENTE.equals(transaction.getStatut()))
            return ResultatRetrait.REFUSE;

        transaction.setStatut(StatutTransaction.REJETEE);
        transactionDAO.update(transaction);
        LOG.info("[RetraitService] Transaction REJETEE par RH → ID: "
                + transaction.getId());
        return ResultatRetrait.REJETEE;
    }

    // ────────────────────────────────────────────────────────────
    // HELPER : VALIDEE → virement → TRANSFERE ou ECHOUE
    // ────────────────────────────────────────────────────────────
    private ResultatRetrait validerEtVirer(Transaction transaction) {
        // Passer à VALIDEE si pas encore fait
        if (!StatutTransaction.VALIDEE.equals(transaction.getStatut())) {
            transaction.setStatut(StatutTransaction.VALIDEE);
            transactionDAO.update(transaction);
        }

        // Appel virement
        ResultatVirement resultat = virementService
                .effectuerVirement(transaction);

        if (resultat.isSucces()) {
            LOG.info("[RetraitService] TRANSFERE avec succès");
            return ResultatRetrait.TRANSFERE;
        } else {
            LOG.warning("[RetraitService] Virement ECHOUE : "
                    + resultat.getMessageErreur());
            return ResultatRetrait.VIREMENT_ECHOUE;
        }
    }

    // ────────────────────────────────────────────────────────────
    // ENUM RÉSULTAT
    // ────────────────────────────────────────────────────────────
    public enum ResultatRetrait {
        TRANSFERE,
        EN_ATTENTE_VALIDATION_RH,
        REJETEE,
        VIREMENT_ECHOUE,
        REFUSE,
        COMPTE_INTROUVABLE,
        REGLE_INTROUVABLE
    }
}