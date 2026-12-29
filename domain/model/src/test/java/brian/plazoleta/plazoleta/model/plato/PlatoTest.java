package brian.plazoleta.plazoleta.model.plato;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PlatoTest {

    @Test
    void creaUnPlatoCompleto() {
        Plato plato = completo().build();

        assertNull(plato.getId());
        assertEquals("Bandeja paisa", plato.getNombre());
        assertEquals(new Precio(32000), plato.getPrecio());
        assertEquals("Frijoles, arroz, carne molida y chicharrón", plato.getDescripcion());
        assertEquals("https://imagenes.com/bandeja.png", plato.getUrlImagen());
        assertEquals(3L, plato.getIdCategoria());
        assertEquals(7L, plato.getIdRestaurante());
        assertTrue(plato.isActivo());
    }

    @Test
    void quitaLosEspaciosSobrantesDeLosTextos() {
        Plato plato = completo()
                .nombre("  Bandeja paisa ")
                .descripcion(" Con chicharrón  ")
                .urlImagen(" https://imagenes.com/bandeja.png ")
                .build();

        assertEquals("Bandeja paisa", plato.getNombre());
        assertEquals("Con chicharrón", plato.getDescripcion());
        assertEquals("https://imagenes.com/bandeja.png", plato.getUrlImagen());
    }

    @Test
    void laCopiaConservaLosDatosYAplicaElCambio() {
        Plato copia = completo().build().toBuilder().id(9L).activo(false).build();

        assertEquals(9L, copia.getId());
        assertFalse(copia.isActivo());
        assertEquals("Bandeja paisa", copia.getNombre());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaNombreVacio(String nombre) {
        verificarRechazo(completo().nombre(nombre), "El nombre del plato es obligatorio");
    }

    @Test
    void rechazaNombreDeMasDeCienCaracteres() {
        verificarRechazo(completo().nombre("a".repeat(101)), "El nombre del plato debe tener máximo 100 caracteres");
    }

    @Test
    void aceptaNombreDeCienCaracteres() {
        assertEquals(100, completo().nombre("a".repeat(100)).build().getNombre().length());
    }

    @Test
    void rechazaPrecioNulo() {
        verificarRechazo(completo().precio(null), "El precio es obligatorio");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaDescripcionVacia(String descripcion) {
        verificarRechazo(completo().descripcion(descripcion), "La descripción es obligatoria");
    }

    @Test
    void rechazaDescripcionDeMasDeQuinientosCaracteres() {
        verificarRechazo(completo().descripcion("a".repeat(501)), "La descripción debe tener máximo 500 caracteres");
    }

    @Test
    void aceptaDescripcionDeQuinientosCaracteres() {
        assertEquals(500, completo().descripcion("a".repeat(500)).build().getDescripcion().length());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void rechazaUrlDeLaImagenVacia(String urlImagen) {
        verificarRechazo(completo().urlImagen(urlImagen), "La URL de la imagen es obligatoria");
    }

    @Test
    void rechazaUrlDeLaImagenDeMasDeQuinientosCaracteres() {
        verificarRechazo(completo().urlImagen("a".repeat(501)),
                "La URL de la imagen debe tener máximo 500 caracteres");
    }

    @Test
    void aceptaUrlDeLaImagenDeQuinientosCaracteres() {
        assertEquals(500, completo().urlImagen("a".repeat(500)).build().getUrlImagen().length());
    }

    @Test
    void rechazaCategoriaNula() {
        verificarRechazo(completo().idCategoria(null), "El id de la categoría es obligatorio");
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -2L})
    void rechazaCategoriaQueNoEsPositiva(long idCategoria) {
        verificarRechazo(completo().idCategoria(idCategoria), "El id de la categoría debe ser un número positivo");
    }

    @Test
    void rechazaRestauranteNulo() {
        verificarRechazo(completo().idRestaurante(null), "El id del restaurante es obligatorio");
    }

    @ParameterizedTest
    @ValueSource(longs = {0L, -2L})
    void rechazaRestauranteQueNoEsPositivo(long idRestaurante) {
        verificarRechazo(completo().idRestaurante(idRestaurante),
                "El id del restaurante debe ser un número positivo");
    }

    @Test
    void modificaPrecioYDescripcionSinTocarLoDemas() {
        Plato original = completo().id(9L).build();

        Plato modificado = original.modificar(new Precio(35000), "Ahora con aguacate");

        assertEquals(new Precio(35000), modificado.getPrecio());
        assertEquals("Ahora con aguacate", modificado.getDescripcion());
        assertEquals(9L, modificado.getId());
        assertEquals("Bandeja paisa", modificado.getNombre());
        assertEquals("https://imagenes.com/bandeja.png", modificado.getUrlImagen());
        assertEquals(3L, modificado.getIdCategoria());
        assertEquals(7L, modificado.getIdRestaurante());
        assertTrue(modificado.isActivo());
        assertEquals(new Precio(32000), original.getPrecio());
    }

    @Test
    void conservaLaDescripcionSiSoloCambiaElPrecio() {
        Plato modificado = completo().build().modificar(new Precio(35000), null);

        assertEquals(new Precio(35000), modificado.getPrecio());
        assertEquals("Frijoles, arroz, carne molida y chicharrón", modificado.getDescripcion());
    }

    @Test
    void conservaElPrecioSiSoloCambiaLaDescripcion() {
        Plato modificado = completo().build().modificar(null, "Ahora con aguacate");

        assertEquals(new Precio(32000), modificado.getPrecio());
        assertEquals("Ahora con aguacate", modificado.getDescripcion());
    }

    @Test
    void conservaElEstadoInactivoAlModificar() {
        Plato modificado = completo().activo(false).build().modificar(new Precio(1), null);

        assertFalse(modificado.isActivo());
    }

    @Test
    void rechazaModificarConUnaDescripcionVacia() {
        Plato plato = completo().build();

        DatosInvalidosException error = assertThrows(DatosInvalidosException.class,
                () -> plato.modificar(null, "   "));

        assertEquals("La descripción es obligatoria", error.getMessage());
    }

    private void verificarRechazo(Plato.PlatoBuilder incompleto, String mensajeEsperado) {
        DatosInvalidosException error = assertThrows(DatosInvalidosException.class, incompleto::build);

        assertEquals(mensajeEsperado, error.getMessage());
    }

    private Plato.PlatoBuilder completo() {
        return Plato.builder()
                .nombre("Bandeja paisa")
                .precio(new Precio(32000))
                .descripcion("Frijoles, arroz, carne molida y chicharrón")
                .urlImagen("https://imagenes.com/bandeja.png")
                .idCategoria(3L)
                .idRestaurante(7L)
                .activo(true);
    }
}
