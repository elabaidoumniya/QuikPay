package oi.hamadeni.quikpay.dao;

import jakarta.ejb.Stateless;
import jakarta.persistence.*;
import oi.hamadeni.quikpay.entity.Employe;
import java.util.List;

@Stateless
public class EmployeDAO {

    @PersistenceContext(unitName = "QuikPayPU")
    private EntityManager em;

    public List<Employe> findAll() {
        return em.createQuery("SELECT e FROM Employe e", Employe.class)
                .getResultList();
    }

    public Employe findById(Long id) {
        return em.find(Employe.class, id);
    }

    public void save(Employe e) {
        em.persist(e);
    }

    public Employe update(Employe e) {
        return em.merge(e);
    }

    public void delete(Long id) {
        Employe e = em.find(Employe.class, id);
        if (e != null) em.remove(e);
    }
}