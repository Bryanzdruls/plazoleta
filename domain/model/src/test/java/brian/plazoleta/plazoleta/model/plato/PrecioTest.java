package brian.plazoleta.plazoleta.model.plato;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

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
    @ValueSource(strings = {"1", "32000", "32000.00", "2147483647"})
    void creaUnPrecioDesdeUnNumeroSinDecimales(String valor) {
        assertEquals(new BigDecimal(valor).intValue(), Precio.desde(new BigDecimal(valor)).valor());
    }

    @Test
    void rechazaNumeroNulo() {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> Precio.desde(null));

        assertEquals("El precio es obligatorio", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"12.5", "0.99", "32000.01", "2147483648", "0", "-3"})
    void rechazaNumeroConDecimalesFueraDeRangoONoPositivo(String valor) {
        BigDecimal numero = new BigDecimal(valor);

        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> Precio.desde(numero));

        assertEquals("El precio debe ser un número entero mayor a 0", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1, -25000})
    void rechazaPrecioQueNoEsMayorACero(int valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Precio(valor));

        assertEquals("El precio debe ser un número entero mayor a 0", error.getMessage());
    }
}
