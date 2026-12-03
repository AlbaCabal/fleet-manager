package com.company.database;

import java.util.ArrayList;


public interface GenericDAO<T, K> {
    ArrayList<T> getAll();

    boolean insert(T objeto);

    boolean delete(K id);

    T searchById(K id);

    T searchByName(String name);

    boolean update(T objeto);
}