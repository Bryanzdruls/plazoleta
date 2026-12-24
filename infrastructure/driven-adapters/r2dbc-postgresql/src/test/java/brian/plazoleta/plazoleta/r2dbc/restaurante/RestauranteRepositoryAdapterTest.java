package brian.plazoleta.plazoleta.r2dbc.restaurante;

import brian.plazoleta.plazoleta.model.exception.RestauranteYaExisteException;
import brian.plazoleta.plazoleta.model.restaurante.Nit;
import brian.plazoleta.plazoleta.model.restaurante.NombreRestaurante;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import brian.plazoleta.plazoleta.model.restaurante.Telefono;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestauranteRepositoryAdapterTest {

    @Mock
    private RestauranteReactiveRepository repository;

    private RestauranteRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new RestauranteRepositoryAdapter(repository);
    }

    @Test
    void guardaYDevuelveElRestauranteConId() {
        when(repository.save(any(RestauranteEntity.class))).thenAnswer(invocacion ->
                Mono.just(invocacion.<RestauranteEntity>getArgument(0).toBuilder().id(7L).build()));

        StepVerifier.create(adapter.guardar(restaurante()))
                .assertNext(guardado -> {
                    assertEquals(7L, guardado.getId());
                    assertEquals(new NombreRestaurante("La Fogata 24"), guardado.getNombre());
                    assertEquals(new Nit("900123456"), guardado.getNit());
                    assertEquals("Calle 10 # 20-30", guardado.getDireccion());
                    assertEquals(new Telefono("+573005698325"), guardado.getTelefono());
                    assertEquals("https://logos.com/fogata.png", guardado.getUrlLogo());
                    assertEquals(2L, guardado.getIdPropietario());
                })
                .verifyComplete();

        ArgumentCaptor<RestauranteEntity> entidad = ArgumentCaptor.forClass(RestauranteEntity.class);
        verify(repository).save(entidad.capture());
        assertNull(entidad.getValue().getId());
        assertEquals("La Fogata 24", entidad.getValue().getNombre());
        assertEquals("900123456", entidad.getValue().getNit());
        assertEquals("Calle 10 # 20-30", entidad.getValue().getDireccion());
        assertEquals("+573005698325", entidad.getValue().getTelefono());
        assertEquals("https://logos.com/fogata.png", entidad.getValue().getUrlLogo());
        assertEquals(2L, entidad.getValue().getIdPropietario());
    }

    @Test
    void traduceElNitDuplicado() {
        when(repository.save(any(RestauranteEntity.class))).thenReturn(Mono.error(new DuplicateKeyException(
                "duplicate key value violates unique constraint \"uq_restaurantes_nit\"")));

        StepVerifier.create(adapter.guardar(restaurante()))
                .expectErrorSatisfies(error -> {
                    assertEquals(RestauranteYaExisteException.class, error.getClass());
                    assertEquals("Ya existe un restaurante con ese NIT", error.getMessage());
                })
                .verify();
    }

    @Test
    void noTraduceOtrosErroresDeLaBase() {
        when(repository.save(any(RestauranteEntity.class)))
                .thenReturn(Mono.error(new DataIntegrityViolationException("ck_restaurantes_nombre")));

        StepVerifier.create(adapter.guardar(restaurante()))
                .expectError(DataIntegrityViolationException.class)
                .verify();
    }

    @Test
    void buscaElRestaurantePorId() {
        when(repository.findById(7L)).thenReturn(Mono.just(RestauranteEntity.builder()
                .id(7L)
                .nombre("La Fogata 24")
                .nit("900123456")
                .direccion("Calle 10 # 20-30")
                .telefono("+573005698325")
                .urlLogo("https://logos.com/fogata.png")
                .idPropietario(2L)
                .build()));

        StepVerifier.create(adapter.buscarPorId(7L))
                .assertNext(encontrado -> {
                    assertEquals(7L, encontrado.getId());
                    assertEquals(new Nit("900123456"), encontrado.getNit());
                    assertEquals(2L, encontrado.getIdPropietario());
                })
                .verifyComplete();
    }

    @Test
    void noDevuelveNadaSiElRestauranteNoExiste() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(adapter.buscarPorId(99L))
                .verifyComplete();
    }

    @Test
    void consultaSiExisteElNit() {
        when(repository.existeNit("900123456")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existePorNit(new Nit("900123456")))
                .expectNext(true)
                .verifyComplete();
    }

    private Restaurante restaurante() {
        return Restaurante.builder()
                .nombre(new NombreRestaurante("La Fogata 24"))
                .nit(new Nit("900123456"))
                .direccion("Calle 10 # 20-30")
                .telefono(new Telefono("+573005698325"))
                .urlLogo("https://logos.com/fogata.png")
                .idPropietario(2L)
                .build();
    }
}
