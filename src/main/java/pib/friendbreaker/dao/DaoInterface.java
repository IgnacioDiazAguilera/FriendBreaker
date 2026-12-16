package pib.friendbreaker.dao;

import java.util.List;

public interface DaoInterface<T>{
    List<T> listar();
    void insertar(T t);
    void actualizar(T t);
    void eliminar(int id);

}
