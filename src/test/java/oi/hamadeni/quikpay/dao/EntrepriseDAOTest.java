package oi.hamadeni.quikpay.dao;

import static org.junit.jupiter.api.Assertions.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import oi.hamadeni.quikpay.entity.Entreprise;

import java.lang.reflect.Field;
import java.util.List;

/**
 * Tests d'intégration pour EntrepriseDAO.
 *
 * NOTE: Ces tests sont actuellement désactivés car ils nécessitent une configuration
 * JPA complète avec H2 en mémoire. Ils seront réactivés ultérieurement.
 *
 * Pour exécuter ces tests : supprimer l'annotation @Disabled
 */
@Disabled("En attente de la configuration complète de JPA pour les tests d'intégration")
@DisplayName("EntrepriseDAO — Tests d'intégration (H2)")
class EntrepriseDAOTest {

    private static EntityManagerFactory emf;
    private EntityManager em;
    private EntrepriseDAO dao;

    @BeforeAll
    static void initEMF() {
        // Initialisation de l'EntityManagerFactory pour H2 en mémoire
        emf = Persistence.createEntityManagerFactory("QuikPayTestPU");
    }

    @AfterAll
    static void closeEMF() {
        if (emf != null) emf.close();
    }

    @BeforeEach
    void openEM() throws Exception {
        em = emf.createEntityManager();
        dao = new EntrepriseDAO();

        // Injection manuelle du EntityManager
        Field f = EntrepriseDAO.class.getDeclaredField("em");
        f.setAccessible(true);
        f.set(dao, em);
    }

    @AfterEach
    void rollbackAndClose() {
        if (em.getTransaction().isActive()) {
            em.getTransaction().rollback();
        }
        em.close();
    }

    // =========================================================
    // HELPER
    // =========================================================

    private Entreprise buildEntreprise(String nom, String siret, String siren) {
        Entreprise e = new Entreprise();
        e.setNom(nom);
        e.setSiret(siret);
        e.setSiren(siren);
        e.setTelephone("0600000000");
        e.setAdresse("1 Rue Test");
        e.setSecteurActivite("Tech");
        return e;
    }

    private Entreprise persist(Entreprise e) {
        em.getTransaction().begin();
        dao.save(e);
        em.getTransaction().commit();
        return e;
    }

    // =========================================================
    // TESTS CRUD
    // =========================================================

    @Test
    @DisplayName("save() génère un ID et findById() retrouve l'entité")
    void testSaveAndFind() {
        Entreprise e = persist(buildEntreprise("Test SARL", "11111111111111", "111111111"));
        assertNotNull(e.getId());

        Entreprise found = dao.findById(e.getId());
        assertNotNull(found);
        assertEquals("Test SARL", found.getNom());
        assertEquals("11111111111111", found.getSiret());
    }

    @Test
    @DisplayName("findById() avec ID inexistant retourne null")
    void testFindByIdInexistant() {
        assertNull(dao.findById(999999L));
    }

    @Test
    @DisplayName("save() persiste tous les champs")
    void testSaveTousChamps() {
        Entreprise e = buildEntreprise("Complète SAS", "22222222222222", "222222222");
        e.setTelephone("0612345678");
        e.setAdresse("42 Avenue de la République");
        e.setSecteurActivite("Finance");
        persist(e);

        Entreprise found = dao.findById(e.getId());
        assertEquals("0612345678", found.getTelephone());
        assertEquals("42 Avenue de la République", found.getAdresse());
        assertEquals("Finance", found.getSecteurActivite());
    }

    // =========================================================
    // TESTS FIND ALL
    // =========================================================

    @Test
    @DisplayName("findAll() retourne la liste triée par nom ASC")
    void testFindAllOrder() {
        persist(buildEntreprise("Zeta Corp", "33333333333333", "333333333"));
        persist(buildEntreprise("Alpha Corp", "44444444444444", "444444444"));
        persist(buildEntreprise("Beta Corp", "55555555555555", "555555555"));

        List<Entreprise> all = dao.findAll();
        assertTrue(all.size() >= 3);

        // Vérifier l'ordre alphabétique
        for (int i = 0; i < all.size() - 1; i++) {
            assertTrue(all.get(i).getNom().compareTo(all.get(i + 1).getNom()) <= 0);
        }
    }

    @Test
    @DisplayName("findAll() sur base vide retourne liste non null")
    void testFindAllVide() {
        List<Entreprise> all = dao.findAll();
        assertNotNull(all);
    }

    // =========================================================
    // TESTS UPDATE
    // =========================================================

    @Test
    @DisplayName("update() modifie les champs de l'entreprise")
    void testUpdate() {
        Entreprise e = persist(buildEntreprise("Original SAS", "66666666666666", "666666666"));

        e.setNom("Updated SAS");
        e.setSecteurActivite("Santé");
        em.getTransaction().begin();
        dao.update(e);
        em.getTransaction().commit();
        em.clear();

        Entreprise updated = dao.findById(e.getId());
        assertEquals("Updated SAS", updated.getNom());
        assertEquals("Santé", updated.getSecteurActivite());
    }

    // =========================================================
    // TESTS DELETE
    // =========================================================

    @Test
    @DisplayName("delete() supprime l'entité, findById retourne null")
    void testDelete() {
        Entreprise e = persist(buildEntreprise("A Supprimer", "77777777777777", "777777777"));
        Long id = e.getId();
        assertNotNull(dao.findById(id));

        em.getTransaction().begin();
        dao.delete(id);
        em.getTransaction().commit();
        em.clear();

        assertNull(dao.findById(id));
    }

    @Test
    @DisplayName("delete() avec ID inexistant ne plante pas")
    void testDeleteIdInexistant() {
        em.getTransaction().begin();
        assertDoesNotThrow(() -> dao.delete(999999L));
        em.getTransaction().commit();
    }

    // =========================================================
    // TESTS COUNT
    // =========================================================

    @Test
    @DisplayName("countAll() s'incrémente après un save()")
    void testCountAllIncremente() {
        long before = dao.countAll();
        persist(buildEntreprise("Count Test", "88888888888888", "888888888"));
        long after = dao.countAll();
        assertEquals(before + 1, after);
    }

    @Test
    @DisplayName("countAll() ne retourne jamais une valeur négative")
    void testCountAllPositif() {
        assertTrue(dao.countAll() >= 0);
    }

    @Test
    @DisplayName("countUtilisateursByEntrepriseId() retourne 0 pour ID inexistant")
    void testCountUtilisateursSansEntreprise() {
        assertEquals(0L, dao.countUtilisateursByEntrepriseId(999999L));
    }

    // =========================================================
    // TESTS EXISTS BY SIRET
    // =========================================================

    @Test
    @DisplayName("SIRET existant sans exclude → true")
    void testSiretExisteSansExclude() {
        persist(buildEntreprise("Siret Exist", "12121212121212", "121212121"));
        assertTrue(dao.existsBySiret("12121212121212", null));
    }

    @Test
    @DisplayName("SIRET inexistant → false")
    void testSiretInexistant() {
        assertFalse(dao.existsBySiret("00000000000000", null));
    }

    @Test
    @DisplayName("SIRET existant avec exclusion de sa propre ID → false")
    void testSiretExisteAvecExclusion() {
        Entreprise e = persist(buildEntreprise("Exclusion Test", "13131313131313", "131313131"));
        assertFalse(dao.existsBySiret("13131313131313", e.getId()));
    }

    @Test
    @DisplayName("SIRET existant avec exclusion d'un autre ID → true")
    void testSiretExisteAvecAutreExclusion() {
        persist(buildEntreprise("Siret Autre", "14141414141414", "141414141"));
        assertTrue(dao.existsBySiret("14141414141414", 999L));
    }

    // =========================================================
    // TESTS EXISTS BY EMAIL
    // =========================================================

    @Test
    @DisplayName("Email inexistant → false")
    void testEmailInexistant() {
        assertFalse(dao.existsByEmail("inconnu@test.com", null));
    }

    @Test
    @DisplayName("Email existant sans exclusion → true")
    void testEmailExiste() {
        Entreprise e = buildEntreprise("Email Test", "15151515151515", "151515151");
        e.setEmail("contact@emailtest.com");
        persist(e);
        assertTrue(dao.existsByEmail("contact@emailtest.com", null));
    }

    @Test
    @DisplayName("Email existant avec exclusion de sa propre ID → false")
    void testEmailAvecExclusion() {
        Entreprise e = buildEntreprise("Email Exclu", "16161616161616", "161616161");
        e.setEmail("exclu@test.com");
        persist(e);
        assertFalse(dao.existsByEmail("exclu@test.com", e.getId()));
    }
}