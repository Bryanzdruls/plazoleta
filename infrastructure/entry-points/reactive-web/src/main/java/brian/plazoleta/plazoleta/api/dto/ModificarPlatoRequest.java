package brian.plazoleta.plazoleta.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

@Schema(description = "Cambios de un plato; se puede enviar el precio, la descripción o ambos")
public record ModificarPlatoRequest(
        @Schema(example = "35000", type = "integer", description = "Entero mayor a 0, sin decimales")
        BigDecimal precio,
        @Schema(example = "Ahora con aguacate")
        String descripcion) {
}
