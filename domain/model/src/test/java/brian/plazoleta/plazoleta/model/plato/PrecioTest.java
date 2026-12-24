package brian.plazoleta.plazoleta.model.plato;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PrecioTest {

    @ParameterizedTest
    @ValueSource(ints = {1, 25000, Integer.MAX_VALUE})
    void creaUnPrecioValido(int valor) {
        assertEquals(valor, new Precio(valor).valor());
    }

    @Test
    void rechazaPrecioNulo() {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Precio(null));

        assertEquals("El precio es obligatorio", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -25000})
    void rechazaPrecioQueNoEsMayorACero(int valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Precio(valor));

        assertEquals("El precio debe ser un número entero mayor a 0", error.getMessage());
    }
}
