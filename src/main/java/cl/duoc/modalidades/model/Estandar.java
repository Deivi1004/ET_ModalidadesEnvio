//Esta subclase hereda de ModalidadEnvio, agrega atributos propios e implementa interfaz calculable.
package cl.duoc.modalidades.model;

import java.math.BigDecimal;

    public class Estandar extends ModalidadEnvio {

        private BigDecimal tarifaBase;

        public Estandar() {
            super();
        }

        public Estandar(String codigo, String nombre, BigDecimal tarifaBase) {
            super(codigo, nombre);
            setTarifaBase(tarifaBase);
        }

        public Estandar(long id, String codigo, String nombre, BigDecimal tarifaBase) {
            super(id, codigo, nombre);
            setTarifaBase(tarifaBase);
        }

        public BigDecimal getTarifaBase() {
            return tarifaBase;
        }

        public void setTarifaBase(BigDecimal tarifaBase) {
            if (tarifaBase == null || tarifaBase.compareTo(BigDecimal.ZERO) <= 0) {
                throw new IllegalArgumentException("La tarifa base debe ser un número positivo.");
            }
            this.tarifaBase = tarifaBase;
        }

        @Override
        public BigDecimal calcularResultado() {
            return tarifaBase;
        }
    }

