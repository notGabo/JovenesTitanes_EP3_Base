package cl.duoc.titanes.dao;

import cl.duoc.titanes.model.Titan;
import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 */
public interface TitanDAO {

    List<Titan> obtenerTodos() throws PersistenciaException;

    void insertar(Titan titan) throws PersistenciaException;

    void actualizar(Titan titan) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}
