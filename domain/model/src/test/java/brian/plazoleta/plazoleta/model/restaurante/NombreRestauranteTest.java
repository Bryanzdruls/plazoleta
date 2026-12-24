package brian.plazoleta.plazoleta.model.restaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class NombreRestauranteTest {

    @ParameterizedTest
    @ValueSource(strings = {"La Fogata", "Restaurante 24", "7 Mares", "El 5to Sabor", "A1"})
    void creaUnNombreValido(String valor) {
        assertEquals(valor, new NombreRestaurante(valor).valor());
    }

    @Test
    void quitaLosEspaciosSobrantes() {
        assertEquals("La Fogata", new NombreRestaurante("  La Fogata ").valor());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaNombreVacio(String valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> new NombreRestaurante(valor));

        assertEquals("El nombre del restaurante es obligatorio", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"12345", "7", "24 7", " 2026 "})
    void rechazaNombreConSoloNumeros(String valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> new NombreRestaurante(valor));

        assertEquals("El nombre del restaurante no puede contener solo números", error.getMessage());
    }

    @Test
    void rechazaNombreDeMasDeCienCaracteres() {
        String valor = "a".repeat(101);

        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> new NombreRestaurante(valor));

        assertEquals("El nombre del restaurante debe tener máximo 100 caracteres", error.getMessage());
    }

    @Test
    void aceptaNombreDeCienCaracteres() {
        String valor = "a".repeat(100);

        assertEquals(valor, new NombreRestaurante(valor).valor());
    }
}
