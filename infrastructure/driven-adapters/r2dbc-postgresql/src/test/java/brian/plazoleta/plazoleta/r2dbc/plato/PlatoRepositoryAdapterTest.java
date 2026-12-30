package brian.plazoleta.plazoleta.r2dbc.plato;

import brian.plazoleta.plazoleta.model.plato.Plato;
import brian.plazoleta.plazoleta.model.plato.Precio;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PlatoRepositoryAdapterTest {

    @Mock
    private PlatoReactiveRepository repository;

    private PlatoRepositoryAdapter adapter;

    @BeforeEach
    void setUp() {
        adapter = new PlatoRepositoryAdapter(repository);
    }

    @Test
    void guardaYDevuelveElPlatoConId() {
        when(repository.save(any(PlatoEntity.class))).thenAnswer(invocacion ->
                Mono.just(invocacion.<PlatoEntity>getArgument(0).toBuilder().id(11L).build()));

        StepVerifier.create(adapter.guardar(plato(true)))
                .assertNext(guardado -> {
                    assertEquals(11L, guardado.getId());
                    assertEquals("Bandeja paisa", guardado.getNombre());
                    assertEquals(new Precio(32000), guardado.getPrecio());
                    assertEquals("Frijoles, arroz y chicharrón", guardado.getDescripcion());
                    assertEquals("https://imagenes.com/bandeja.png", guardado.getUrlImagen());
                    assertEquals(3L, guardado.getIdCategoria());
                    assertEquals(7L, guardado.getIdRestaurante());
                    assertTrue(guardado.isActivo());
                })
                .verifyComplete();

        ArgumentCaptor<PlatoEntity> entidad = ArgumentCaptor.forClass(PlatoEntity.class);
        verify(repository).save(entidad.capture());
        assertNull(entidad.getValue().getId());
        assertEquals("Bandeja paisa", entidad.getValue().getNombre());
        assertEquals(32000, entidad.getValue().getPrecio());
        assertEquals("Frijoles, arroz y chicharrón", entidad.getValue().getDescripcion());
        assertEquals("https://imagenes.com/bandeja.png", entidad.getValue().getUrlImagen());
        assertEquals(3L, entidad.getValue().getIdCategoria());
        assertEquals(7L, entidad.getValue().getIdRestaurante());
        assertEquals(Boolean.TRUE, entidad.getValue().getActivo());
    }

    @Test
    void conservaElEstadoInactivo() {
        when(repository.save(any(PlatoEntity.class))).thenAnswer(invocacion ->
                Mono.just(invocacion.<PlatoEntity>getArgument(0).toBuilder().id(11L).build()));

        StepVerifier.create(adapter.guardar(plato(false)))
                .assertNext(guardado -> assertFalse(guardado.isActivo()))
                .verifyComplete();
    }

    @Test
    void trataComoInactivoUnPlatoSinEstadoEnLaBase() {
        Plato leido = PlatoEntityMapper.aDominio(PlatoEntityMapper.aEntidad(plato(true)).toBuilder()
                .activo(null)
                .build());

        assertFalse(leido.isActivo());
    }

    @Test
    void propagaLosErroresDeLaBase() {
        when(repository.save(any(PlatoEntity.class)))
                .thenReturn(Mono.error(new DataIntegrityViolationException("fk_platos_categoria")));

        StepVerifier.create(adapter.guardar(plato(true)))
                .expectError(DataIntegrityViolationException.class)
                .verify();
    }

    @Test
    void buscaElPlatoPorId() {
        when(repository.findById(11L)).thenReturn(Mono.just(
                PlatoEntityMapper.aEntidad(plato(true)).toBuilder().id(11L).build()));

        StepVerifier.create(adapter.buscarPorId(11L))
                .assertNext(encontrado -> {
                    assertEquals(11L, encontrado.getId());
                    assertEquals("Bandeja paisa", encontrado.getNombre());
                    assertEquals(new Precio(32000), encontrado.getPrecio());
                    assertEquals(7L, encontrado.getIdRestaurante());
                })
                .verifyComplete();
    }

    @Test
    void noDevuelveNadaSiElPlatoNoExiste() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(adapter.buscarPorId(99L))
                .verifyComplete();
    }

    @Test
    void conservaElIdAlGuardarUnPlatoExistente() {
        when(repository.save(any(PlatoEntity.class))).thenAnswer(invocacion ->
                Mono.just(invocacion.<PlatoEntity>getArgument(0)));

        StepVerifier.create(adapter.guardar(plato(true).toBuilder().id(11L).build()))
                .assertNext(guardado -> assertEquals(11L, guardado.getId()))
                .verifyComplete();

        ArgumentCaptor<PlatoEntity> entidad = ArgumentCaptor.forClass(PlatoEntity.class);
        verify(repository).save(entidad.capture());
        assertEquals(11L, entidad.getValue().getId());
    }

    private Plato plato(boolean activo) {
        return Plato.builder()
                .nombre("Bandeja paisa")
                .precio(new Precio(32000))
                .descripcion("Frijoles, arroz y chicharrón")
                .urlImagen("https://imagenes.com/bandeja.png")
                .idCategoria(3L)
                .idRestaurante(7L)
                .activo(activo)
                .build();
    }
}
