//Interfaz declara metodos abstractos para la persistencia de los datos.
package cl.duoc.modalidades.dao;
import cl.duoc.modalidades.model.ModalidadEnvio;
import java.util.List;

    public interface ModalidadEnvioDAO {

        void guardar(ModalidadEnvio modalidad) throws PersistenciaException;

        void actualizar(ModalidadEnvio modalidad) throws PersistenciaException;

        void eliminar(long id) throws PersistenciaException;

        List<ModalidadEnvio> listarTodas() throws PersistenciaException;

        ModalidadEnvio buscarPorCodigo(String codigo) throws PersistenciaException;

        List<ModalidadEnvio> buscar(String filtro) throws PersistenciaException;
    }

