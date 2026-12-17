package cl.duoc.librovivo.dao;

import cl.duoc.librovivo.conexion.ConexionBD;
import cl.duoc.librovivo.model.ArticuloRetro;
import cl.duoc.librovivo.model.JuegoCD;
import cl.duoc.librovivo.model.JuegoCaset;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class MaterialDAOImpl implements MaterialDAO {

    @Override
    public List<ArticuloRetro> obtenerTodos() throws PersistenciaException {
        List<ArticuloRetro> materiales = new ArrayList<>();

        String select = "SELECT id, tipo, titulo, anio_publicacion, copias_disponibles, " +
                        "autor, buen_estado, vendido, peso_gb " +
                        "FROM material ORDER BY id ASC";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(select);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String tipo = rs.getString("tipo");
                String titulo = rs.getString("titulo");
                int anioPublicacion = rs.getInt("anio_publicacion");
                int copiasDisponibles = rs.getInt("copias_disponibles");
                boolean vendido = (rs.getInt("vendido") == 1);

                if (JuegoCaset.TIPO.equals(tipo)) {
                    String autor = rs.getString("autor");
                    boolean buenEstado = (rs.getInt("buen_estado") == 1);

                    JuegoCaset juegoCaset = new JuegoCaset(titulo, anioPublicacion, copiasDisponibles,
                            autor, buenEstado, vendido);
                    juegoCaset.setId(id);
                    materiales.add(juegoCaset);

                } else if (JuegoCD.TIPO.equals(tipo)) {
                    double pesoGb = rs.getDouble("peso_gb");

                    JuegoCD juegoCd = new JuegoCD(titulo, anioPublicacion, copiasDisponibles,
                            pesoGb, vendido, ArticuloRetro.VALOR_MINIMO_JUEGO);
                    juegoCd.setId(id);
                    materiales.add(juegoCd);
                }
            }
        } catch (Exception ex) {
            throw new PersistenciaException("Error al obtener los materiales de la base de datos.", ex);
        }

        return materiales;
    }

    @Override
    public void insertar(ArticuloRetro material) throws PersistenciaException {
        String insert = "INSERT INTO material (tipo, titulo, anio_publicacion, copias_disponibles, " +
                        "autor, buen_estado, vendido, peso_gb) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String tipo = material.getTipo();
        String titulo = material.getTitulo();
        int anioPublicacion = material.getAnioPublicacion();
        int copiasDisponibles = material.getCopiasDisponibles();

        String autor = null;
        Integer buenEstado = null;
        Integer vendido = material.isVendido() ? 1 : 0;
        Double pesoGb = null;

        if (material instanceof JuegoCaset juegoCaset) {
            tipo = JuegoCaset.TIPO;
            autor = juegoCaset.getAutor();
            buenEstado = juegoCaset.isBuenEstado() ? 1 : 0;
        } else if (material instanceof JuegoCD juegoCd) {
            tipo = JuegoCD.TIPO;
            pesoGb = juegoCd.getPesoGb();
        }

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(insert)) {

            int i = 1;
            ps.setObject(i++, tipo, Types.VARCHAR);
            ps.setString(i++, titulo);
            ps.setInt(i++, anioPublicacion);
            ps.setInt(i++, copiasDisponibles);
            ps.setObject(i++, autor, Types.VARCHAR);
            ps.setObject(i++, buenEstado, Types.INTEGER);
            ps.setObject(i++, vendido, Types.INTEGER);
            ps.setObject(i++, pesoGb, Types.DOUBLE);

            ps.executeUpdate();
        } catch (Exception ex) {
            throw new PersistenciaException("Error al registrar el material en la base de datos.", ex);
        }
    }

    @Override
    public void actualizar(ArticuloRetro material) throws PersistenciaException {
        String update = "UPDATE material SET tipo = ?, titulo = ?, anio_publicacion = ?, " +
                        "copias_disponibles = ?, autor = ?, buen_estado = ?, vendido = ?, " +
                        "peso_gb = ? WHERE id = ?";

        String tipo = material.getTipo();
        String titulo = material.getTitulo();
        int anioPublicacion = material.getAnioPublicacion();
        int copiasDisponibles = material.getCopiasDisponibles();

        String autor = null;
        Integer buenEstado = null;
        Integer vendido = material.isVendido() ? 1 : 0;
        Double pesoGb = null;

        if (material instanceof JuegoCaset juegoCaset) {
            tipo = JuegoCaset.TIPO;
            autor = juegoCaset.getAutor();
            buenEstado = juegoCaset.isBuenEstado() ? 1 : 0;
        } else if (material instanceof JuegoCD juegoCd) {
            tipo = JuegoCD.TIPO;
            pesoGb = juegoCd.getPesoGb();
        }

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(update)) {

            int i = 1;
            ps.setObject(i++, tipo, Types.VARCHAR);
            ps.setString(i++, titulo);
            ps.setInt(i++, anioPublicacion);
            ps.setInt(i++, copiasDisponibles);
            ps.setObject(i++, autor, Types.VARCHAR);
            ps.setObject(i++, buenEstado, Types.INTEGER);
            ps.setObject(i++, vendido, Types.INTEGER);
            ps.setObject(i++, pesoGb, Types.DOUBLE);
            ps.setInt(i++, material.getId());

            ps.executeUpdate();
        } catch (Exception ex) {
            throw new PersistenciaException("Error al actualizar el material en la base de datos.", ex);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String delete = "DELETE FROM material WHERE id = ?";

        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(delete)) {

            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (Exception ex) {
            throw new PersistenciaException("Error al eliminar el material de la base de datos.", ex);
        }
    }
}