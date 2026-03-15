package oi.hamadeni.quikpay.dao;

import java.util.List;

public interface GenericDAO<T, ID> {
    List<T> findAll();
    T findById(ID id);
    void save(T t);
    void delete(T t);
    void update(T t);
}
