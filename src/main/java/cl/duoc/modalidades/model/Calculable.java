//Esta interfaz se encarga del calculo a implementar de la tarifa segun tipo de envio.
package cl.duoc.modalidades.model;

import java.math.BigDecimal;

public interface Calculable {
    BigDecimal calcularResultado();
}
