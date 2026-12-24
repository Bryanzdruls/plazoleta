package brian.plazoleta.plazoleta.model.plato;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;

import java.math.BigDecimal;

public record Precio(Integer valor) {

    private static final String MENSAJE_NO_VALIDO = "El precio debe ser un número entero mayor a 0";

    public Precio {
        if (valor == null) {
            throw new DatosInvalidosException("El precio es obligatorio");
        }
        if (valor <= 0) {
            throw new DatosInvalidosException(MENSAJE_NO_VALIDO);
        }
    }

    public static Precio desde(BigDecimal valor) {
        if (valor == null) {
            throw new DatosInvalidosException("El precio es obligatorio");
        }
        try {
            return new Precio(valor.intValueExact());
        } catch (ArithmeticException error) {
            throw new DatosInvalidosException(MENSAJE_NO_VALIDO);
        }
    }
}
