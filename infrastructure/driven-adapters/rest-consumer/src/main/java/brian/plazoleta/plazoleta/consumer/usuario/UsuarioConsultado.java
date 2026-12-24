package brian.plazoleta.plazoleta.consumer.usuario;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UsuarioConsultado(Long id, String rol) {
}
