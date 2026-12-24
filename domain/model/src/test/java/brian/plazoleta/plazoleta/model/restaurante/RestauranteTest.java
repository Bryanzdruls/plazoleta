package brian.plazoleta.plazoleta.model.restaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RestauranteTest {

    @Test
    void creaUnRestauranteCompleto() {
        Restaurante restaurante = completo().build();

        assertNull(restaurante.getId());
        assertEquals(new NombreRestaurante("La Fogata 24"), restaurante.getNombre());
        assertEquals(new Nit("900123456"), restaurante.getNit());
        assertEquals("Calle 10 # 20-30", restaurante.getDireccion());
        assertEquals(new Telefono("+573005698325"), restaurante.getTelefono());
        assertEquals("https://logos.com/fogata.png", restaurante.getUrlLogo());
        assertEquals(2L, restaurante.getIdPropietario());
    }

    @Test
    void quitaLosEspaciosSobrantesDeDireccionYUrlDelLogo() {
        Restaurante restaurante = completo()
                .direccion("  Calle 10 # 20-30 ")
                .urlLogo(" https://logos.com/fogata.png  ")
                .build();

        assertEquals("Calle 10 # 20-30", restaurante.getDireccion());
        assertEquals("https://logos.com/fogata.png", restaurante.getUrlLogo());
    }

    @Test
    void laCopiaConservaLosDatosYAplicaElCambio() {
        Restaurante copia = completo().build().toBuilder().id(9L).build();

        assertEquals(9L, copia.getId());
        assertEquals(new Nit("900123456"), copia.getNit());
    }

    @Test
    void rechazaNombreNulo() {
        verificarRechazo(completo().nombre(null), "El nombre del restaurante es obligatorio");
    }

    @Test
    void rechazaNitNulo() {
        verificarRechazo(completo().nit(null), "El NIT es obligatorio");
    }

    @Test
    void rechazaTelefonoNulo() {
        verificarRechazo(completo().telefono(null), "El teléfono es obligatorio");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaDireccionVacia(String direccion) {
        verificarRechazo(completo().direccion(direccion), "La dirección es obligatoria");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaUrlDelLogoVacia(String urlLogo) {
        verificarRechazo(completo().urlLogo(urlLogo), "La URL del logo es obligatoria");
    }

    @Test
    void rechazaDireccionDeMasDeDoscientosCaracteres() {
        verificarRechazo(completo().direccion("a".repeat(201)), "La dirección debe tener máximo 200 caracteres");
    }

    @Test
    void aceptaDireccionDeDoscientosCaracteres() {
        assertEquals(200, completo().direccion("a".repeat(200)).build().getDireccion().length());
    }

    @Test
    void rechazaUrlDelLogoDeMasDeQuinientosCaracteres() {
        verificarRechazo(completo().urlLogo("a".repeat(501)), "La URL del logo debe tener máximo 500 caracteres");
    }

    @Test
    void aceptaUrlDelLogoDeQuinientosCaracteres() {
        assertEquals(500, completo().urlLogo("a".repeat(500)).build().getUrlLogo().length());
    }

    @Test
    void rechazaIdDelPropietarioNulo() {
        verificarRechazo(completo().idPropietario(null), "El id del propietario es obligatorio");
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -3L})
    void rechazaIdDelPropietarioQueNoEsPositivo(long idPropietario) {
        verificarRechazo(completo().idPropietario(idPropietario),
                "El id del propietario debe ser un número positivo");
    }

    private void verificarRechazo(Restaurante.RestauranteBuilder incompleto, String mensajeEsperado) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, incompleto::build);

        assertEquals(mensajeEsperado, error.getMessage());
    }

    private Restaurante.RestauranteBuilder completo() {
        return Restaurante.builder()
                .nombre(new NombreRestaurante("La Fogata 24"))
                .nit(new Nit("900123456"))
                .direccion("Calle 10 # 20-30")
                .telefono(new Telefono("+573005698325"))
                .urlLogo("https://logos.com/fogata.png")
                .idPropietario(2L)
                .build()
                .toBuilder();
    }
}
