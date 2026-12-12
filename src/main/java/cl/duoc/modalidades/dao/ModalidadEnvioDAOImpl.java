// Clase que Implementa Enviodao para realizar sentencias sql sobre la tabla y transformar filas en objetos (estandar, expres).
package cl.duoc.modalidades.dao;

import cl.duoc.modalidades.conexion.ConexionBD;
import cl.duoc.modalidades.model.Estandar;
import cl.duoc.modalidades.model.Expres;
import cl.duoc.modalidades.model.ModalidadEnvio;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ModalidadEnvioDAOImpl implements ModalidadEnvioDAO {

    private static final int ERROR_CLAVE_DUPLICADA = 1;

    @Override
    public void guardar(ModalidadEnvio modalidad) throws PersistenciaException {
        String sql = "INSERT INTO MODALIDAD_ENVIO (CODIGO, NOMBRE, TIPO, TARIFA_BASE) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, modalidad);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se pudo registrar la modalidad.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_CLAVE_DUPLICADA) {
                throw new PersistenciaException("El código " + modalidad.getCodigo() + " ya está registrado.");
            }
            throw new PersistenciaException("Error SQL (" + e.getErrorCode() + "): " + e.getMessage());
        }
    }

    @Override
    public void actualizar(ModalidadEnvio modalidad) throws PersistenciaException {
        String sql = "UPDATE MODALIDAD_ENVIO SET CODIGO = ?, NOMBRE = ?, TIPO = ?, TARIFA_BASE = ? WHERE ID = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            cargarParametros(ps, modalidad);
            ps.setLong(5, modalidad.getId());

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró el registro que intentas modificar.");
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == ERROR_CLAVE_DUPLICADA) {
                throw new PersistenciaException("Ya existe otra modalidad con el código " + modalidad.getCodigo() + ".");
            }
            throw new PersistenciaException("Ocurrió un problema al actualizar la modalidad.");
        }
    }

    @Override
    public void eliminar(long id) throws PersistenciaException {
        String sql = "DELETE FROM MODALIDAD_ENVIO WHERE ID = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, id);

            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("El registro que intentas eliminar ya no existe.");
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Ocurrió un problema al eliminar la modalidad.");
        }
    }

    @Override
    public List<ModalidadEnvio> listarTodas() throws PersistenciaException {
        String sql = "SELECT ID, CODIGO, NOMBRE, TIPO, TARIFA_BASE FROM MODALIDAD_ENVIO ORDER BY ID";
        List<ModalidadEnvio> modalidades = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                modalidades.add(construirModalidad(rs));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudieron cargar las modalidades de envío.");
        }
        return modalidades;
    }

    @Override
    public ModalidadEnvio buscarPorCodigo(String codigo) throws PersistenciaException {
        if (codigo == null || codigo.isBlank()) {
            return null;
        }

        String sql = "SELECT ID, CODIGO, NOMBRE, TIPO, TARIFA_BASE FROM MODALIDAD_ENVIO WHERE UPPER(CODIGO) = UPPER(?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigo.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return construirModalidad(rs);
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo consultar el código ingresado.");
        }
        return null;
    }

    @Override
    public List<ModalidadEnvio> buscar(String filtro) throws PersistenciaException {
        String sql = "SELECT ID, CODIGO, NOMBRE, TIPO, TARIFA_BASE FROM MODALIDAD_ENVIO " +
                "WHERE UPPER(CODIGO) LIKE UPPER(?) OR UPPER(NOMBRE) LIKE UPPER(?) ORDER BY ID";
        List<ModalidadEnvio> resultados = new ArrayList<>();

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            String texto = "%" + (filtro == null ? "" : filtro.trim()) + "%";
            ps.setString(1, texto);
            ps.setString(2, texto);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    resultados.add(construirModalidad(rs));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("No se pudo completar la búsqueda.");
        }
        return resultados;
    }

    private void cargarParametros(PreparedStatement ps, ModalidadEnvio modalidad) throws SQLException {
        ps.setString(1, modalidad.getCodigo());
        ps.setString(2, modalidad.getNombre());

        if (modalidad instanceof Estandar estandar) {
            ps.setString(3, "ESTANDAR");
            ps.setBigDecimal(4, estandar.getTarifaBase());
        } else if (modalidad instanceof Expres expres) {
            ps.setString(3, "EXPRES");
            ps.setBigDecimal(4, expres.getTarifaBase());
        } else {
            throw new PersistenciaException("Tipo de modalidad no reconocido.");
        }
    }

    private ModalidadEnvio construirModalidad(ResultSet rs) throws SQLException {
        long id = rs.getLong("ID");
        String codigo = rs.getString("CODIGO");
        String nombre = rs.getString("NOMBRE");
        String tipo = rs.getString("TIPO");
        BigDecimal tarifaBase = rs.getBigDecimal("TARIFA_BASE");

        return switch (tipo.toUpperCase()) {
            case "ESTANDAR" -> new Estandar(id, codigo, nombre, tarifaBase);
            case "EXPRES" -> new Expres(id, codigo, nombre, tarifaBase);
            default -> throw new PersistenciaException("Registro con tipo inválido en la base de datos: " + tipo);
        };
    }
}
