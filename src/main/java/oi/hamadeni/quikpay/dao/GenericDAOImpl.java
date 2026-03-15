package oi.hamadeni.quikpay.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import oi.hamadeni.quikpay.entity.Entreprise;

import java.util.List;

public abstract class GenericDAOImpl<T, ID> implements GenericDAO<T, ID> {
    @PersistenceContext(unitName = "QuikPayPU")
    protected EntityManager em;
    private Class<T> entityClass;
    public GenericDAOImpl(Class<T> entityClass) {
        this.entityClass = entityClass;
    }

    @Override
    public List<T> findAll() {
        return em.createQuery("FROM "+entityClass.getSimpleName(), entityClass).getResultList();
    }

    @Override
    public T findById(ID id) {
        return em.find(entityClass, id);
    }

    @Override
    public void save(T t) {
        em.persist(t);
    }

    @Override
    public void update(T t) {
        em.merge(t);
    }

    @Override
    public void delete(T t) {
        em.remove(em.merge(t));
    }
}
