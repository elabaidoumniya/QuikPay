# QuikPay – Earned Wage Access (Jakarta EE)

Solution permettant aux employés d'accéder à une partie de leur salaire déjà gagné avant la date officielle de paie, de manière sécurisée et contrôlée par l'entreprise. Projet d'équipe réalisé à l'ENSA Tanger par Oumniya El Abaid et Khadija Ouassi, encadré par Houda Bel Mokadem.

## Le problème
Un employé travaille 30 jours mais ne reçoit son salaire qu'à la fin du mois. QuikPay applique le principe Earned Wage Access : l'employé visualise le salaire déjà acquis et peut en retirer une partie sans attendre.

## Acteurs et fonctionnalités
- **Administrateur** : gestion des entreprises clientes, tableau de bord avec indicateurs
- **Responsable RH** : gestion des employés et de leurs contrats, configuration des règles de retrait (pourcentage maximal, nombre de retraits par mois, plafond, jour de clôture)
- **Employé** : consultation du salaire gagné, demande de retrait, comptes bancaires, historique des transactions
- Authentification par rôles avec JWT et refresh tokens, réinitialisation du mot de passe

## Architecture
N-Tier / MVC : vues JSF Facelets avec Ajax, beans CDI, DAO en EJB stateless, persistance Hibernate/JPA.

## Technologies
Java 17, Jakarta EE 10, JSF (Mojarra 4.0.8), Hibernate 6.6.3, WildFly 35, MySQL, Maven

## Ma contribution
- Authentification : JWT avec refresh tokens, réinitialisation du mot de passe
- Modules RH et Admin : gestion des employés, des contrats et des entreprises (CRUD en Ajax), règles de retrait
- Activation des comptes RH par invitation email
- Landing page
- Correction de la LazyInitializationException (Hibernate)
- Contribution de Khadija Ouassi : espace employé (calcul du salaire gagné, retrait, virement simulé), notifications

## Lancer le projet
./mvnw clean package, puis déployer le .war sur WildFly (datasource java:/jdbc/QuikPayDS)

## Captures d'écran
### Connexion
![Page de connexion](docs/login.png)

### Dashboard administrateur
![Dashboard admin](docs/dashboard-admin.png)

### Gestion des entreprises (module Admin)
![Gestion des entreprises](docs/gestion-entreprises.png)

### Gestion des employés (module RH)
![Gestion des employés](docs/gestion-employes.png)
