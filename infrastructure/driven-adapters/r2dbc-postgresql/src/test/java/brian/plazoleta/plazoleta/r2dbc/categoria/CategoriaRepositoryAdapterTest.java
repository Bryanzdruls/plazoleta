package brian.plazoleta.plazoleta.r2dbc.categoria;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoriaRepositoryAdapterTest {

    @Mock
    private CategoriaReactiveRepository repository;

    @InjectMocks
    private CategoriaRepositoryAdapter adapter;

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void consultaSiExisteLaCategoria(boolean existe) {
        when(repository.existsById(3L)).thenReturn(Mono.just(existe));

        StepVerifier.create(adapter.existePorId(3L))
                .expectNext(existe)
                .verifyComplete();
    }

    @Test
    void consultaConElIdRecibido() {
        when(repository.existsById(8L)).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existePorId(8L))
                .expectNext(true)
                .verifyComplete();

        verify(repository).existsById(8L);
    }
}
