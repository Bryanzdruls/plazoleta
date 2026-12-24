package brian.plazoleta.plazoleta.usecase.crearplato;

import brian.plazoleta.plazoleta.model.categoria.gateways.CategoriaRepository;
import brian.plazoleta.plazoleta.model.exception.AccesoDenegadoException;
import brian.plazoleta.plazoleta.model.exception.CategoriaNoValidaException;
import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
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
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrearPlatoUseCaseTest {

    private static final Long ID_PROPIETARIO = 2L;
    private static final Long ID_RESTAURANTE = 7L;
    private static final Long ID_CATEGORIA = 3L;

    @Mock
    private PlatoRepository platoRepository;

    @Mock
    private RestauranteRepository restauranteRepository;

    @Mock
    private CategoriaRepository categoriaRepository;

    private CrearPlatoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CrearPlatoUseCase(platoRepository, restauranteRepository, categoriaRepository);
        lenient().when(restauranteRepository.buscarPorId(ID_RESTAURANTE)).thenReturn(Mono.just(restaurante()));
        lenient().when(categoriaRepository.existePorId(ID_CATEGORIA)).thenReturn(Mono.just(true));
        lenient().when(platoRepository.guardar(any())).thenAnswer(invocacion ->
                Mono.just(invocacion.<Plato>getArgument(0).toBuilder().id(10L).build()));
    }

    @Test
    void creaElPlatoActivoCuandoLoPideElPropietarioDelRestaurante() {
        StepVerifier.create(useCase.crear(plato(), ID_PROPIETARIO))
                .assertNext(creado -> {
                    assertEquals(10L, creado.getId());
                    assertEquals("Bandeja paisa", creado.getNombre());
                    assertEquals(new Precio(32000), creado.getPrecio());
                    assertEquals(ID_CATEGORIA, creado.getIdCategoria());
                    assertEquals(ID_RESTAURANTE, creado.getIdRestaurante());
                    assertTrue(creado.isActivo());
                })
                .verifyComplete();
    }

    @Test
    void guardaElPlatoActivoYSinIdAunqueLaSolicitudDigaOtraCosa() {
        StepVerifier.create(useCase.crear(plato().toBuilder().id(99L).activo(false).build(), ID_PROPIETARIO))
                .expectNextCount(1)
                .verifyComplete();

        ArgumentCaptor<Plato> guardado = ArgumentCaptor.forClass(Plato.class);
        verify(platoRepository).guardar(guardado.capture());
        assertNull(guardado.getValue().getId());
        assertTrue(guardado.getValue().isActivo());
    }

    @Test
    void rechazaUnaSolicitudNula() {
        StepVerifier.create(useCase.crear(null, ID_PROPIETARIO))
                .expectErrorSatisfies(error -> {
                    assertEquals(DatosInvalidosException.class, error.getClass());
                    assertEquals("Los datos del plato son obligatorios", error.getMessage());
                })
                .verify();

        verifyNoInteractions(platoRepository, restauranteRepository, categoriaRepository);
    }

    @Test
    void rechazaSiNoSeConoceAlPropietario() {
        StepVerifier.create(useCase.crear(plato(), null))
                .expectErrorSatisfies(error -> {
                    assertEquals(AccesoDenegadoException.class, error.getClass());
                    assertEquals("No se pudo identificar al propietario", error.getMessage());
                })
                .verify();

        verifyNoInteractions(platoRepository, restauranteRepository, categoriaRepository);
    }

    @Test
    void rechazaUnRestauranteQueNoExiste() {
        when(restauranteRepository.buscarPorId(ID_RESTAURANTE)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.crear(plato(), ID_PROPIETARIO))
                .expectErrorSatisfies(error -> {
                    assertEquals(RestauranteNoEncontradoException.class, error.getClass());
                    assertEquals("No existe un restaurante con el id 7", error.getMessage());
                })
                .verify();

        verifyNoInteractions(categoriaRepository);
        verify(platoRepository, never()).guardar(any());
    }

    @Test
    void rechazaAlPropietarioDeOtroRestaurante() {
        StepVerifier.create(useCase.crear(plato(), 55L))
                .expectErrorSatisfies(error -> {
                    assertEquals(AccesoDenegadoException.class, error.getClass());
                    assertEquals("Solo el propietario del restaurante puede crear sus platos", error.getMessage());
                })
                .verify();

        verifyNoInteractions(categoriaRepository);
        verify(platoRepository, never()).guardar(any());
    }

    @Test
    void rechazaUnaCategoriaQueNoExiste() {
        when(categoriaRepository.existePorId(ID_CATEGORIA)).thenReturn(Mono.just(false));

        StepVerifier.create(useCase.crear(plato(), ID_PROPIETARIO))
                .expectErrorSatisfies(error -> {
                    assertEquals(CategoriaNoValidaException.class, error.getClass());
                    assertEquals("No existe una categoría con el id 3", error.getMessage());
                })
                .verify();

        verify(platoRepository, never()).guardar(any());
    }

    private Plato plato() {
        return Plato.builder()
                .nombre("Bandeja paisa")
                .precio(new Precio(32000))
                .descripcion("Frijoles, arroz, carne molida y chicharrón")
                .urlImagen("https://imagenes.com/bandeja.png")
                .idCategoria(ID_CATEGORIA)
                .idRestaurante(ID_RESTAURANTE)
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
