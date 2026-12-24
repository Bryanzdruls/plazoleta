package brian.plazoleta.plazoleta.consumer.usuario;

import brian.plazoleta.plazoleta.model.exception.ServicioNoDisponibleException;
import brian.plazoleta.plazoleta.model.usuario.Rol;
import brian.plazoleta.plazoleta.model.usuario.gateways.UsuarioGateway;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.reactor.circuitbreaker.operator.CircuitBreakerOperator;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

@Service
public class UsuarioRestConsumer implements UsuarioGateway {

    public static final String CIRCUITO = "usuarios";

    private static final String RUTA_USUARIO = "/api/usuarios/{id}";

    private final WebClient client;
    private final CircuitBreaker circuitBreaker;

    public UsuarioRestConsumer(WebClient client, CircuitBreakerRegistry circuitBreakerRegistry) {
        this.client = client;
        this.circuitBreaker = circuitBreakerRegistry.circuitBreaker(CIRCUITO);
    }

    @Override
    public Mono<Rol> consultarRol(Long idUsuario) {
        return client.get()
                .uri(RUTA_USUARIO, idUsuario)
                .retrieve()
                .bodyToMono(UsuarioConsultado.class)
                .map(usuario -> Rol.valueOf(usuario.rol()))
                .onErrorResume(WebClientResponseException.NotFound.class, error -> Mono.empty())
                .transformDeferred(CircuitBreakerOperator.of(circuitBreaker))
                .onErrorMap(error -> new ServicioNoDisponibleException(
                        "El servicio de usuarios no está disponible", error));
    }
}
