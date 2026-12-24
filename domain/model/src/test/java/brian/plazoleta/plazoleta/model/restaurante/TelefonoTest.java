package brian.plazoleta.plazoleta.model.restaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TelefonoTest {

    @ParameterizedTest
    @ValueSource(strings = {"+573005698325", "3005698325", "1234567890123", "6045551234"})
    void creaUnTelefonoValido(String valor) {
        assertEquals(valor, new Telefono(valor).valor());
    }

    @Test
    void quitaLosEspaciosSobrantes() {
        assertEquals("+573005698325", new Telefono(" +573005698325 ").valor());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaTelefonoVacio(String valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Telefono(valor));

        assertEquals("El teléfono es obligatorio", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"+5730056983251", "12345678901234"})
    void rechazaTelefonoDeMasDeTreceCaracteres(String valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Telefono(valor));

        assertEquals("El teléfono debe tener máximo 13 caracteres", error.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"300abc8325", "57+3005698325", "300 569 8325", "+", "++573005698"})
    void rechazaTelefonoConFormatoInvalido(String valor) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, () -> new Telefono(valor));

        assertEquals("El teléfono solo puede contener números y, opcionalmente, el símbolo + al inicio",
                error.getMessage());
    }
}
