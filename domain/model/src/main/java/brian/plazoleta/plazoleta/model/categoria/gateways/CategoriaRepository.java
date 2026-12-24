package brian.plazoleta.plazoleta.model.categoria.gateways;

import reactor.core.publisher.Mono;

public interface CategoriaRepository {

    Mono<Boolean> existePorId(Long id);
}
