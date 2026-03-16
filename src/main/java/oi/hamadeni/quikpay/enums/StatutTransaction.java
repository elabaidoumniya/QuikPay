package oi.hamadeni.quikpay.enums;

public enum StatutTransaction {
    EN_ATTENTE,    // demande créée, pas encore traitée
    VALIDEE,       // transaction acceptée et effectuée
    TRANSFERE,
    ECHOUE,       // virement bancaire échoué
    REJETEE,       // transaction refusée
    ANNULEE        // annulé par utilisateur
}
