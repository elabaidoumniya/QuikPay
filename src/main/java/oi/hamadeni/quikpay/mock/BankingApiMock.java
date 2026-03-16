package oi.hamadeni.quikpay.mock;


import jakarta.ejb.Stateless;
import oi.hamadeni.quikpay.entity.CompteBancaire;

import java.util.Random;
import java.util.logging.Logger;

@Stateless
public class BankingApiMock {

    private static final Logger LOG = Logger.getLogger(BankingApiMock.class.getName());

    // ── Taux d'échec simulé : 20% ─────────────────────────────────
    private static final double TAUX_ECHEC = 0.20;

    // ────────────────────────────────────────────────────────────
    // RÉSULTAT DU VIREMENT
    // ────────────────────────────────────────────────────────────
    public static class ResultatVirement {
        private final boolean succes;
        private final String  referenceVirement;
        private final String  messageErreur;

        private ResultatVirement(boolean succes, String referenceVirement,
                                 String messageErreur) {
            this.succes            = succes;
            this.referenceVirement = referenceVirement;
            this.messageErreur     = messageErreur;
        }

        public static ResultatVirement succes(String reference) {
            return new ResultatVirement(true, reference, null);
        }

        public static ResultatVirement echec(String message) {
            return new ResultatVirement(false, null, message);
        }

        public boolean isSucces()              { return succes; }
        public String getReferenceVirement()   { return referenceVirement; }
        public String getMessageErreur()       { return messageErreur; }
    }

    // ────────────────────────────────────────────────────────────
    // EFFECTUER UN VIREMENT
    // ────────────────────────────────────────────────────────────
    public ResultatVirement effectuerVirement(CompteBancaire compte,
                                              Double montant) {
        LOG.info("[BankingAPI] Tentative virement → IBAN: " +
                compte.getIban() + " | Montant: " + montant + " DH");

        // ── Simulation délai réseau (200ms) ───────────────────────
        simulerDelai(200);

        // ── Simulation aléatoire d'un échec (20%) ─────────────────
        if (new Random().nextDouble() < TAUX_ECHEC) {
            String erreur = choisirErreurAleatoire();
            LOG.warning("[BankingAPI] Échec virement → " + erreur);
            return ResultatVirement.echec(erreur);
        }

        // ── Succès : génération référence unique ──────────────────
        String reference = genererReference(compte, montant);
        LOG.info("[BankingAPI] Virement réussi → REF: " + reference);
        return ResultatVirement.succes(reference);
    }

    // ────────────────────────────────────────────────────────────
    // HELPERS PRIVÉS
    // ────────────────────────────────────────────────────────────
    private String genererReference(CompteBancaire compte, Double montant) {
        return "VIR-"
                + compte.getIban().substring(compte.getIban().length() - 4)
                + "-"
                + System.currentTimeMillis()
                + "-"
                + montant.intValue();
    }

    private String choisirErreurAleatoire() {
        String[] erreurs = {
                "SOLDE_INSUFFISANT_BANQUE",
                "IBAN_INVALIDE",
                "TIMEOUT_RESEAU",
                "BANQUE_INDISPONIBLE"
        };
        return erreurs[new Random().nextInt(erreurs.length)];
    }

    private void simulerDelai(long ms) {
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
