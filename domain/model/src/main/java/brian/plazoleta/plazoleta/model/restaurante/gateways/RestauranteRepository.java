package brian.plazoleta.plazoleta.model.restaurante.gateways;

import brian.plazoleta.plazoleta.model.restaurante.Nit;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import reactor.core.publisher.Mono;

public interface RestauranteRepository {

    Mono<Restaurante> guardar(Restaurante restaurante);

    Mono<Restaurante> buscarPorId(Long id);

    Mono<Boolean> existePorNit(Nit nit);
}
