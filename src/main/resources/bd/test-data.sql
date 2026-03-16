
INSERT INTO entreprises (siret, email, siren, nom, adresse, secteur_activite, telephone) VALUES
                                                                                            ('12345678901234', 'contact@techcorp.fr', '123456789', 'TechCorp', '15 rue de Paris 75001', 'Informatique', '0123456789'),
                                                                                            ('98765432109876', 'contact@foodco.fr', '987654321', 'FoodCo', '25 avenue de Lyon 69001', 'Agroalimentaire', '0987654321');

-- 2. UTILISATEUR (2 par entreprise) avec mots de passe simples
INSERT INTO utilisateurs (date_creation, password, role, email, prenom, nom, telephone, entreprise_id) VALUES
                                                                                                         ('2024-01-15', '1234', 'EMPLOYE', 'jean.dupont@techcorp.fr', 'Jean', 'Dupont', '0612345678', 1),
                                                                                                         ('2024-01-20', '1234', 'RH', 'marie.martin@techcorp.fr', 'Marie', 'Martin', '0623456789', 1),
                                                                                                         ('2024-01-25', 'admin123', 'ADMIN', 'admin@techcorp.fr', 'Admin', 'Tech', '0600000000', 1),
                                                                                                         ('2024-02-01', '1234', 'EMPLOYE', 'pierre.durand@foodco.fr', 'Pierre', 'Durand', '0634567890', 2),
                                                                                                         ('2024-02-05', '1234', 'RH', 'sophie.lefebvre@foodco.fr', 'Sophie', 'Lefebvre', '0645678901', 2),
                                                                                                         ('2024-02-10', 'admin123', 'ADMIN', 'admin@foodco.fr', 'Admin', 'Food', '0600000001', 2);

-- 3. EMPLOYE (hérite de Utilisateur)
INSERT INTO employes (id, cin, adresse, employes.date_embauche, date_naissance) VALUES
                                                                        (1, '123456789012', '12 rue des Lilas 75001', '2023-01-10', '1990-05-15'),  -- Jean Dupont (id=1)
                                                                        (4, '987654321098', '8 avenue des Champs 69001', '2023-03-20', '1985-08-22'); -- Pierre Durand (id=4)

-- 4. RH (hérite de Utilisateur)
INSERT INTO rh (id, departement, ligne_directe) VALUES
                                                   (2, 'Ressources Humaines', '0145678901'),  -- Marie Martin (id=2)
                                                   (5, 'Administration', '0478901234');       -- Sophie Lefebvre (id=5)

-- ============================================================
-- DONNÉES DE TEST POUR EMPLOYÉ ID=1 (MAROC)
-- ============================================================

-- ------------------------------------------------------------
-- 1. RÈGLES ENTREPRISE (regles_entreprise)
-- ------------------------------------------------------------
INSERT INTO regles_entreprise (
    id,
    jour_cloture_mensuelle,
    nb_retrait_max_mois,
    plafond_montant_retrait,
    pourcentage_salaire_max,
    entreprise_id
) VALUES
      (1, 25, 2, 5000.00, 30.00, 1); -- Entreprise 1: clôture le 25, 2 retraits max, plafond 5000 DH, 30% du salaire max


-- ------------------------------------------------------------
-- 2. CONTRATS (contrat) pour employé id=1
-- ------------------------------------------------------------
INSERT INTO contrat (
    id,
    date_debut,
    date_fin,
    salaire_net,
    id_employe,
    type_contrat,
    poste,
    statut
) VALUES
-- Contrat actuel (CDI)
(1, '2020-03-15', NULL, 25000.00, 1, 'CDI', 'Directeur des Ressources Humaines', 'ACTIF');



-- ------------------------------------------------------------
-- 3. COMPTES BANCAIRES (comptes_bancaires) pour employé id=1
-- ------------------------------------------------------------
INSERT INTO comptes_bancaires (
    id,
    date_creation,
    est_principal,
    est_valide,
    employe_id,
    bic_swift,
    iban,
    nom_banque,
    titulaire
) VALUES
-- Compte principal
(1, '2020-03-20', TRUE, TRUE, 1, 'BCMAMAMC', 'MA64011500000012345678901234', 'Attijariwafa Bank', 'Ahmed Benani'),

-- Compte secondaire (épargne)
(2, '2021-06-15', FALSE, TRUE, 1, 'BCPMMAMC', 'MA23078900000098765432109876', 'Banque Centrale Populaire', 'Ahmed Benani'),

-- Ancien compte (clôturé)
(3, '2018-05-10', FALSE, FALSE, 1, 'BMCEMMC', 'MA56012300000045678901234567', 'BMCE Bank', 'Ahmed Benani');

-- ------------------------------------------------------------
-- 4. TRANSACTIONS (transaction) pour employé id=1
-- ------------------------------------------------------------
-- Beaucoup de lignes avec différents statuts pour l'historique
INSERT INTO transactions (
    id,
    date_effective,
    montant,
    compte_bancaire_id,
    date_demande,
    statut
) VALUES

-- Année 2024 (janvier - mars)
-- Compte principal (id=1)
(1, '2024-01-07', 5000.00, 1, '2024-01-05 09:30:00', 'TRANSFERE'),
(2, '2024-01-22', 3000.00, 1, '2024-01-20 11:15:00', 'TRANSFERE'),
(3, '2024-02-04', 7000.00, 1, '2024-02-02 14:45:00', 'TRANSFERE'),
(4, '2024-02-20', 2500.00, 1, '2024-02-18 10:20:00', 'TRANSFERE'),
(5, '2024-03-05', 6000.00, 1, '2024-03-03 08:50:00', 'TRANSFERE'),
(6, NULL, 4000.00, 1, '2024-03-19 15:10:00', 'EN_ATTENTE'),  -- En attente
(7, NULL, 5500.00, 1, '2024-03-25 09:05:00', 'EN_ATTENTE'),  -- En attente
(8, '2024-03-15', 3500.00, 1, '2024-03-13 10:30:00', 'VALIDEE'),  -- Validée mais pas encore transférée
(9, NULL, 2000.00, 1, '2024-03-28 14:20:00', 'ANNULEE'),  -- Annulée par l'utilisateur
(10, NULL, 4500.00, 1, '2024-03-10 16:45:00', 'ECHOUE'),  -- Échec du virement
(11, NULL, 3800.00, 1, '2024-03-22 11:10:00', 'REJETEE'),  -- Rejetée par validation

-- Compte secondaire (id=2)
(12, '2024-01-12', 2000.00, 2, '2024-01-10 09:15:00', 'TRANSFERE'),
(13, '2024-02-08', 1500.00, 2, '2024-02-06 14:30:00', 'TRANSFERE'),
(14, '2024-03-18', 2500.00, 2, '2024-03-16 10:45:00', 'TRANSFERE'),
(15, NULL, 1800.00, 2, '2024-03-26 13:25:00', 'EN_ATTENTE'),

-- Ancien compte (id=3) - transactions historiques
(16, '2023-11-10', 1200.00, 3, '2023-11-08 09:30:00', 'TRANSFERE'),
(17, '2023-12-15', 1500.00, 3, '2023-12-13 11:20:00', 'TRANSFERE'),

-- Année 2023 (pour historique)
(18, '2023-01-15', 4500.00, 1, '2023-01-13 10:00:00', 'TRANSFERE'),
(19, '2023-02-10', 3200.00, 1, '2023-02-08 14:30:00', 'TRANSFERE'),
(20, '2023-03-20', 5500.00, 1, '2023-03-18 09:45:00', 'TRANSFERE'),
(21, '2023-04-05', 2800.00, 1, '2023-04-03 11:15:00', 'TRANSFERE'),
(22, '2023-05-22', 6000.00, 1, '2023-05-20 16:20:00', 'TRANSFERE'),
(23, '2023-06-18', 3500.00, 1, '2023-06-16 10:40:00', 'TRANSFERE'),
(24, '2023-07-12', 4200.00, 1, '2023-07-10 13:55:00', 'TRANSFERE'),
(25, '2023-08-25', 3800.00, 1, '2023-08-23 09:30:00', 'TRANSFERE'),
(26, '2023-09-14', 5000.00, 1, '2023-09-12 15:10:00', 'TRANSFERE'),
(27, '2023-10-08', 2900.00, 1, '2023-10-06 11:45:00', 'TRANSFERE'),
(28, '2023-11-19', 4800.00, 1, '2023-11-17 14:20:00', 'TRANSFERE'),
(29, '2023-12-07', 4000.00, 1, '2023-12-05 10:05:00', 'TRANSFERE'),

-- Quelques transactions avec statuts variés en 2023
(30, NULL, 2500.00, 1, '2023-09-28 16:30:00', 'ANNULEE'),
(31, NULL, 3300.00, 1, '2023-10-25 09:50:00', 'ECHOUE'),
(32, NULL, 1800.00, 1, '2023-11-30 13:15:00', 'REJETEE'),

-- Année 2022
(33, '2022-02-14', 3000.00, 1, '2022-02-12 10:30:00', 'TRANSFERE'),
(34, '2022-04-20', 4500.00, 1, '2022-04-18 14:45:00', 'TRANSFERE'),
(35, '2022-06-05', 3800.00, 1, '2022-06-03 09:20:00', 'TRANSFERE'),
(36, '2022-08-17', 5200.00, 1, '2022-08-15 11:55:00', 'TRANSFERE'),
(37, '2022-10-09', 4100.00, 1, '2022-10-07 16:10:00', 'TRANSFERE'),
(38, '2022-12-22', 6000.00, 1, '2022-12-20 13:40:00', 'TRANSFERE'),

-- Année 2021
(39, '2021-03-11', 2500.00, 1, '2021-03-09 09:15:00', 'TRANSFERE'),
(40, '2021-05-23', 3800.00, 1, '2021-05-21 14:30:00', 'TRANSFERE'),
(41, '2021-07-18', 4200.00, 1, '2021-07-16 10:45:00', 'TRANSFERE'),
(42, '2021-09-05', 3000.00, 1, '2021-09-03 12:20:00', 'TRANSFERE'),
(43, '2021-11-28', 5500.00, 1, '2021-11-26 15:55:00', 'TRANSFERE'),

-- Année 2020 (début des contrats)
(44, '2020-04-15', 2000.00, 1, '2020-04-13 10:00:00', 'TRANSFERE'),
(45, '2020-07-20', 2800.00, 1, '2020-07-18 14:20:00', 'TRANSFERE'),
(46, '2020-10-05', 3500.00, 1, '2020-10-03 09:40:00', 'TRANSFERE'),
(47, '2020-12-18', 4000.00, 1, '2020-12-16 11:30:00', 'TRANSFERE');


