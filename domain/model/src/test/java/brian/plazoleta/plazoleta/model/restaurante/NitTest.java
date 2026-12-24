package brian.plazoleta.plazoleta.model.restaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NitTest {

    @ParameterizedTest
    @ValueSource(strings = {"900123456", "1", "12345678901234567890"})
    void creaUnNitValido(String valor) {
        assertEquals(valor, new Nit(valor).valor());
    }

    @Test
    void quitaLosEspaciosSobrantes() {
        assertEquals("900123456", new Nit(" 900123456 ").valor());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaNitVacio(String valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Nit(valor));

        assertEquals("El NIT es obligatorio", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"900123456-7", "900.123.456", "NIT900", "900 123", "+900123"})
    void rechazaNitQueNoEsNumerico(String valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Nit(valor));

        assertEquals("El NIT debe ser únicamente numérico", error.getMessage());
    }

    @Test
    void rechazaNitDeMasDeVeinteDigitos() {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> new Nit("123456789012345678901"));

        assertEquals("El NIT debe tener máximo 20 dígitos", error.getMessage());
    }
}
