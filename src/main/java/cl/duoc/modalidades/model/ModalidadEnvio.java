//Superclase abstracta encapsula atributos comunes y establece validaciones.
package cl.duoc.modalidades.model;

import java.math.BigDecimal;

public abstract class ModalidadEnvio implements Calculable {

    private long id;
    private String codigo;
    private String nombre;

    public ModalidadEnvio() {
    }

    public ModalidadEnvio(String codigo, String nombre) {
        setCodigo(codigo);
        setNombre(nombre);
    }

    public ModalidadEnvio(long id, String codigo, String nombre) {
        this.id = id;
        setCodigo(codigo);
        setNombre(nombre);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new IllegalArgumentException("El código es obligatorio.");
        }
        this.codigo = codigo.trim();
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre descriptivo es obligatorio.");
        }
        this.nombre = nombre.trim();
    }

    @Override
    public abstract BigDecimal calcularResultado();
}
