package brian.plazoleta.plazoleta.r2dbc.restaurante;

import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface RestauranteReactiveRepository extends ReactiveCrudRepository<RestauranteEntity, Long> {

    @Query("SELECT EXISTS (SELECT 1 FROM restaurantes WHERE nit = :nit)")
    Mono<Boolean> existeNit(@Param("nit") String nit);
}
