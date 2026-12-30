package brian.plazoleta.plazoleta.usecase.modificarplato;

import brian.plazoleta.plazoleta.model.exception.AccesoDenegadoException;
import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import brian.plazoleta.plazoleta.model.exception.PlatoNoEncontradoException;
import brian.plazoleta.plazoleta.model.exception.RestauranteNoEncontradoException;
import brian.plazoleta.plazoleta.model.plato.Plato;
import brian.plazoleta.plazoleta.model.plato.Precio;
import brian.plazoleta.plazoleta.model.plato.gateways.PlatoRepository;
import brian.plazoleta.plazoleta.model.restaurante.Nit;
import brian.plazoleta.plazoleta.model.restaurante.NombreRestaurante;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import brian.plazoleta.plazoleta.model.restaurante.Telefono;
import brian.plazoleta.plazoleta.model.restaurante.gateways.RestauranteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ModificarPlatoUseCaseTest {

    private static final Long ID_PLATO = 11L;
    private static final Long ID_PROPIETARIO = 2L;
    private static final Long ID_RESTAURANTE = 7L;

    @Mock
    private PlatoRepository platoRepository;

    @Mock
    private RestauranteRepository restauranteRepository;

    private ModificarPlatoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ModificarPlatoUseCase(platoRepository, restauranteRepository);
        lenient().when(platoRepository.buscarPorId(ID_PLATO)).thenReturn(Mono.just(plato()));
        lenient().when(restauranteRepository.buscarPorId(ID_RESTAURANTE)).thenReturn(Mono.just(restaurante()));
        lenient().when(platoRepository.guardar(any())).thenAnswer(invocacion ->
                Mono.just(invocacion.<Plato>getArgument(0)));
    }

    @Test
    void modificaPrecioYDescripcionYConservaLoDemas() {
        StepVerifier.create(useCase.modificar(ID_PLATO, new Precio(35000), "Ahora con aguacate", ID_PROPIETARIO))
                .assertNext(modificado -> {
                    assertEquals(ID_PLATO, modificado.getId());
                    assertEquals(new Precio(35000), modificado.getPrecio());
                    assertEquals("Ahora con aguacate", modificado.getDescripcion());
                    assertEquals("Bandeja paisa", modificado.getNombre());
                    assertEquals("https://imagenes.com/bandeja.png", modificado.getUrlImagen());
                    assertEquals(3L, modificado.getIdCategoria());
                    assertEquals(ID_RESTAURANTE, modificado.getIdRestaurante());
                    assertTrue(modificado.isActivo());
                })
                .verifyComplete();

        ArgumentCaptor<Plato> guardado = ArgumentCaptor.forClass(Plato.class);
        verify(platoRepository).guardar(guardado.capture());
        assertEquals(ID_PLATO, guardado.getValue().getId());
        assertEquals(new Precio(35000), guardado.getValue().getPrecio());
    }

    @Test
    void modificaSoloElPrecio() {
        StepVerifier.create(useCase.modificar(ID_PLATO, new Precio(35000), null, ID_PROPIETARIO))
                .assertNext(modificado -> {
                    assertEquals(new Precio(35000), modificado.getPrecio());
                    assertEquals("Frijoles, arroz y chicharrón", modificado.getDescripcion());
                })
                .verifyComplete();
    }

    @Test
    void modificaSoloLaDescripcion() {
        StepVerifier.create(useCase.modificar(ID_PLATO, null, "Ahora con aguacate", ID_PROPIETARIO))
                .assertNext(modificado -> {
                    assertEquals(new Precio(32000), modificado.getPrecio());
                    assertEquals("Ahora con aguacate", modificado.getDescripcion());
                })
                .verifyComplete();
    }

    @Test
    void rechazaSiNoLlegaNingunCambio() {
        verificarError(useCase.modificar(ID_PLATO, null, null, ID_PROPIETARIO),
                DatosInvalidosException.class, "Debes enviar el precio, la descripción o ambos");

        verifyNoInteractions(platoRepository, restauranteRepository);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(longs = {0L, -4L})
    void rechazaUnIdDePlatoQueNoEsPositivo(Long idPlato) {
        verificarError(useCase.modificar(idPlato, new Precio(35000), null, ID_PROPIETARIO),
                DatosInvalidosException.class, "El id del plato debe ser un número positivo");

        verifyNoInteractions(platoRepository, restauranteRepository);
    }

    @Test
    void rechazaSiNoSeConoceAlPropietario() {
        verificarError(useCase.modificar(ID_PLATO, new Precio(35000), null, null),
                AccesoDenegadoException.class, "No se pudo identificar al propietario");

        verifyNoInteractions(platoRepository, restauranteRepository);
    }

    @Test
    void rechazaUnPlatoQueNoExiste() {
        when(platoRepository.buscarPorId(ID_PLATO)).thenReturn(Mono.empty());

        verificarError(useCase.modificar(ID_PLATO, new Precio(35000), null, ID_PROPIETARIO),
                PlatoNoEncontradoException.class, "No existe un plato con el id 11");

        verifyNoInteractions(restauranteRepository);
        verify(platoRepository, never()).guardar(any());
    }

    @Test
    void rechazaAlPropietarioDeOtroRestaurante() {
        verificarError(useCase.modificar(ID_PLATO, new Precio(35000), null, 55L),
                AccesoDenegadoException.class, "Solo el propietario del restaurante puede modificar sus platos");

        verify(platoRepository, never()).guardar(any());
    }

    @Test
    void fallaSiElRestauranteDelPlatoNoExiste() {
        when(restauranteRepository.buscarPorId(ID_RESTAURANTE)).thenReturn(Mono.empty());

        verificarError(useCase.modificar(ID_PLATO, new Precio(35000), null, ID_PROPIETARIO),
                RestauranteNoEncontradoException.class, "No existe un restaurante con el id 7");

        verify(platoRepository, never()).guardar(any());
    }

    @Test
    void rechazaUnaDescripcionVacia() {
        verificarError(useCase.modificar(ID_PLATO, null, "   ", ID_PROPIETARIO),
                DatosInvalidosException.class, "La descripción es obligatoria");

        verify(platoRepository, never()).guardar(any());
    }

    private void verificarError(Mono<Plato> resultado, Class<? extends Throwable> tipo, String mensaje) {
        StepVerifier.create(resultado)
                .expectErrorSatisfies(error -> {
                    assertEquals(tipo, error.getClass());
                    assertEquals(mensaje, error.getMessage());
                })
                .verify();
    }

    private Plato plato() {
        return Plato.builder()
                .id(ID_PLATO)
                .nombre("Bandeja paisa")
                .precio(new Precio(32000))
                .descripcion("Frijoles, arroz y chicharrón")
                .urlImagen("https://imagenes.com/bandeja.png")
                .idCategoria(3L)
                .idRestaurante(ID_RESTAURANTE)
                .activo(true)
                .build();
    }

    private Restaurante restaurante() {
        return Restaurante.builder()
                .id(ID_RESTAURANTE)
                .nombre(new NombreRestaurante("La Fogata 24"))
                .nit(new Nit("900123456"))
                .direccion("Calle 10 # 20-30")
                .telefono(new Telefono("+573005698325"))
                .urlLogo("https://logos.com/fogata.png")
                .idPropietario(ID_PROPIETARIO)
                .build();
    }
}
