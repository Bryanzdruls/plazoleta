package brian.plazoleta.plazoleta.model.usuario.gateways;

import brian.plazoleta.plazoleta.model.usuario.Rol;
import reactor.core.publisher.Mono;

public interface UsuarioGateway {

    Mono<Rol> consultarRol(Long idUsuario);
}
