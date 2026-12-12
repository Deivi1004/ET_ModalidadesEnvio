//Valida reglas de negocio capa intermedia entre controlador y dao.
package cl.duoc.modalidades.repository;

import cl.duoc.modalidades.dao.ModalidadEnvioDAO;
import cl.duoc.modalidades.dao.ModalidadEnvioDAOImpl;
import cl.duoc.modalidades.dao.PersistenciaException;
import cl.duoc.modalidades.model.Estandar;
import cl.duoc.modalidades.model.Expres;
import cl.duoc.modalidades.model.ModalidadEnvio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ModalidadEnvioRepository {

    private final ModalidadEnvioDAO dao;

    public ModalidadEnvioRepository() {
        this(new ModalidadEnvioDAOImpl());
    }

    public ModalidadEnvioRepository(ModalidadEnvioDAO dao) {
        if (dao == null) {
            throw new IllegalArgumentException("El DAO no puede ser nulo.");
        }
        this.dao = dao;
    }

    public void guardar(ModalidadEnvio modalidad) throws PersistenciaException {
        if (modalidad == null) {
            throw new IllegalArgumentException("Debes completar los datos de la modalidad.");
        }
        dao.guardar(modalidad);
    }

    public void actualizar(ModalidadEnvio modalidad) throws PersistenciaException {
        if (modalidad == null || modalidad.getId() <= 0) {
            throw new IllegalArgumentException("Selecciona un registro válido antes de actualizar.");
        }
        dao.actualizar(modalidad);
    }

    public void eliminar(long id) throws PersistenciaException {
        if (id <= 0) {
            throw new IllegalArgumentException("El identificador del registro no es válido.");
        }
        dao.eliminar(id);
    }

    public List<ModalidadEnvio> listarTodas() throws PersistenciaException {
        return dao.listarTodas();
    }

    public ModalidadEnvio buscarPorCodigo(String codigo) throws PersistenciaException {
        return dao.buscarPorCodigo(codigo);
    }

    public List<ModalidadEnvio> buscar(String filtro) throws PersistenciaException {
        if (filtro == null || filtro.isBlank()) {
            return dao.listarTodas();
        }
        return dao.buscar(filtro);
    }

    public List<ModalidadEnvio> buscar(String filtro, String tipo) throws PersistenciaException {
        List<ModalidadEnvio> base = buscar(filtro);

        if (tipo == null || tipo.isBlank() || "TODOS".equalsIgnoreCase(tipo)) {
            return base;
        }

        List<ModalidadEnvio> filtradas = new ArrayList<>();
        for (ModalidadEnvio modalidad : base) {
            boolean coincideEstandar = "ESTANDAR".equalsIgnoreCase(tipo) && modalidad instanceof Estandar;
            boolean coincideExpres = "EXPRES".equalsIgnoreCase(tipo) && modalidad instanceof Expres;

            if (coincideEstandar || coincideExpres) {
                filtradas.add(modalidad);
            }
        }
        return filtradas;
    }

    public BigDecimal calcularTotalTarifas() throws PersistenciaException {
        List<ModalidadEnvio> modalidades = dao.listarTodas();
        BigDecimal total = BigDecimal.ZERO;

        for (ModalidadEnvio modalidad : modalidades) {
            total = total.add(modalidad.calcularResultado());
        }
        return total;
    }
}
