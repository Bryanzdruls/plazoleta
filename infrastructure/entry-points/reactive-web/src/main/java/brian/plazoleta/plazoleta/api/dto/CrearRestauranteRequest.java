package brian.plazoleta.plazoleta.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para crear un restaurante")
public record CrearRestauranteRequest(
        @Schema(example = "La Fogata 24", description = "Puede tener números, pero no solo números")
        String nombre,
        @Schema(example = "900123456", description = "Únicamente numérico")
        String nit,
        @Schema(example = "Calle 10 # 20-30")
        String direccion,
        @Schema(example = "+573005698325", description = "Máximo 13 caracteres; puede iniciar con +")
        String telefono,
        @Schema(example = "https://logos.com/fogata.png")
        String urlLogo,
        @Schema(example = "2", description = "Id de un usuario con rol propietario")
        Long idPropietario) {
}
