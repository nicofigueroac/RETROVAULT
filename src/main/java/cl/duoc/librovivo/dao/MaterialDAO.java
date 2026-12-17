package cl.duoc.librovivo.dao;

import cl.duoc.librovivo.model.ArticuloRetro;

import java.util.List;

/**
 * Operaciones de almacenamiento que utiliza la ventana.
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje en el
 * área de mensajes.
 */
public interface MaterialDAO {

    /**
     * @return todos los artículos retro almacenados, cada uno como objeto de su tipo
     *         (JuegoCaset o JuegoCD), con todos sus datos y su identificador.
     */
    List<ArticuloRetro> obtenerTodos() throws PersistenciaException;

    /**
     * Guarda un registro nuevo con todos sus datos, incluidos los propios de su tipo.
     * El identificador lo genera la base de datos.
     */
    void insertar(ArticuloRetro articulo) throws PersistenciaException;

    /**
     * Modifica todos los datos del registro que tiene el mismo identificador,
     * incluidos los propios de su tipo.
     */
    void actualizar(ArticuloRetro articulo) throws PersistenciaException;

    /**
     * Elimina el registro con el identificador indicado.
     */
    void eliminar(int id) throws PersistenciaException;

    /**
     * Actualiza el estado de vendido de un artículo y persiste el cambio.
     */
    default void cambiarEstadoVendido(int id, boolean vendido) throws PersistenciaException {
        List<ArticuloRetro> articulos = obtenerTodos();
        for (ArticuloRetro articulo : articulos) {
            if (articulo.getId() == id) {
                articulo.setVendido(vendido);
                actualizar(articulo);
                return;
            }
        }
        throw new PersistenciaException("No se encontró el artículo con ID " + id + " al cambiar el estado de vendido.");
    }
}