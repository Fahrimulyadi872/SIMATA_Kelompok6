package dao;

import java.sql.SQLException;
import java.util.List;

/** Kontrak operasi dasar (interface) yang dipakai semua DAO yang punya CRUD. */
public interface CrudDAO<T> {
    List<T> findAll() throws SQLException;

    void insert(T data) throws SQLException;

    void update(T data) throws SQLException;

    void delete(int id) throws SQLException;
}
