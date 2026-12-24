package brian.plazoleta.plazoleta.r2dbc.categoria;

import brian.plazoleta.plazoleta.model.categoria.gateways.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;

@Repository
@RequiredArgsConstructor
public class CategoriaRepositoryAdapter implements CategoriaRepository {

    private final CategoriaReactiveRepository repository;

    @Override
    public Mono<Boolean> existePorId(Long id) {
        return repository.existsById(id);
    }
}
