package brian.plazoleta.plazoleta.usecase.crearrestaurante;

import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import brian.plazoleta.plazoleta.model.exception.PropietarioNoValidoException;
import brian.plazoleta.plazoleta.model.exception.RestauranteYaExisteException;
import brian.plazoleta.plazoleta.model.exception.ServicioNoDisponibleException;
import brian.plazoleta.plazoleta.model.restaurante.Nit;
import brian.plazoleta.plazoleta.model.restaurante.NombreRestaurante;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import brian.plazoleta.plazoleta.model.restaurante.Telefono;
import brian.plazoleta.plazoleta.model.restaurante.gateways.RestauranteRepository;
import brian.plazoleta.plazoleta.model.usuario.Rol;
import brian.plazoleta.plazoleta.model.usuario.gateways.UsuarioGateway;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CrearRestauranteUseCaseTest {

    private static final Long ID_PROPIETARIO = 2L;

    @Mock
    private RestauranteRepository restauranteRepository;

    @Mock
    private UsuarioGateway usuarioGateway;

    private CrearRestauranteUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new CrearRestauranteUseCase(restauranteRepository, usuarioGateway);
        lenient().when(restauranteRepository.existePorNit(any())).thenReturn(Mono.just(false));
        lenient().when(usuarioGateway.consultarRol(ID_PROPIETARIO)).thenReturn(Mono.just(Rol.PROPIETARIO));
        lenient().when(restauranteRepository.guardar(any())).thenAnswer(invocacion ->
                Mono.just(invocacion.<Restaurante>getArgument(0).toBuilder().id(10L).build()));
    }

    @Test
    void creaElRestauranteCuandoElNitEstaLibreYElUsuarioEsPropietario() {
        StepVerifier.create(useCase.crear(restaurante()))
                .assertNext(creado -> {
                    assertEquals(10L, creado.getId());
                    assertEquals(new NombreRestaurante("La Fogata 24"), creado.getNombre());
                    assertEquals(new Nit("900123456"), creado.getNit());
                    assertEquals(ID_PROPIETARIO, creado.getIdPropietario());
                })
                .verifyComplete();

        verify(restauranteRepository).existePorNit(new Nit("900123456"));
        verify(usuarioGateway).consultarRol(ID_PROPIETARIO);
    }

    @Test
    void ignoraElIdQueLlegueEnLaSolicitud() {
        StepVerifier.create(useCase.crear(restaurante().toBuilder().id(99L).build()))
                .expectNextCount(1)
                .verifyComplete();

        ArgumentCaptor<Restaurante> guardado = ArgumentCaptor.forClass(Restaurante.class);
        verify(restauranteRepository).guardar(guardado.capture());
        assertNull(guardado.getValue().getId());
    }

    @Test
    void rechazaUnaSolicitudNula() {
        StepVerifier.create(useCase.crear(null))
                .expectErrorSatisfies(error -> {
                    assertEquals(DatosInvalidosException.class, error.getClass());
                    assertEquals("Los datos del restaurante son obligatorios", error.getMessage());
                })
                .verify();

        verifyNoInteractions(restauranteRepository, usuarioGateway);
    }

    @Test
    void rechazaUnNitQueYaExiste() {
        when(restauranteRepository.existePorNit(new Nit("900123456"))).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.crear(restaurante()))
                .expectErrorSatisfies(error -> {
                    assertEquals(RestauranteYaExisteException.class, error.getClass());
                    assertEquals("Ya existe un restaurante con ese NIT", error.getMessage());
                })
                .verify();

        verifyNoInteractions(usuarioGateway);
        verify(restauranteRepository, never()).guardar(any());
    }

    @Test
    void rechazaUnPropietarioQueNoExiste() {
        when(usuarioGateway.consultarRol(ID_PROPIETARIO)).thenReturn(Mono.empty());

        StepVerifier.create(useCase.crear(restaurante()))
                .expectErrorSatisfies(error -> {
                    assertEquals(PropietarioNoValidoException.class, error.getClass());
                    assertEquals("No existe un usuario con el id 2", error.getMessage());
                })
                .verify();

        verify(restauranteRepository, never()).guardar(any());
    }

    @ParameterizedTest
    @EnumSource(value = Rol.class, names = "PROPIETARIO", mode = EnumSource.Mode.EXCLUDE)
    void rechazaUnUsuarioQueNoTieneRolPropietario(Rol rol) {
        when(usuarioGateway.consultarRol(ID_PROPIETARIO)).thenReturn(Mono.just(rol));

        StepVerifier.create(useCase.crear(restaurante()))
                .expectErrorSatisfies(error -> {
                    assertEquals(PropietarioNoValidoException.class, error.getClass());
                    assertEquals("El usuario con id 2 no tiene el rol propietario", error.getMessage());
                })
                .verify();

        verify(restauranteRepository, never()).guardar(any());
    }

    @Test
    void propagaElErrorCuandoElServicioDeUsuariosNoResponde() {
        when(usuarioGateway.consultarRol(ID_PROPIETARIO)).thenReturn(Mono.error(
                new ServicioNoDisponibleException("El servicio de usuarios no está disponible", null)));

        StepVerifier.create(useCase.crear(restaurante()))
                .expectError(ServicioNoDisponibleException.class)
                .verify();

        verify(restauranteRepository, never()).guardar(any());
    }

    private Restaurante restaurante() {
        return Restaurante.builder()
                .nombre(new NombreRestaurante("La Fogata 24"))
                .nit(new Nit("900123456"))
                .direccion("Calle 10 # 20-30")
                .telefono(new Telefono("+573005698325"))
                .urlLogo("https://logos.com/fogata.png")
                .idPropietario(ID_PROPIETARIO)
                .build();
    }
}
