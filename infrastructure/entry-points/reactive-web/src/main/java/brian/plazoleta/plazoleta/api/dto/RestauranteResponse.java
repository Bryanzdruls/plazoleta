package brian.plazoleta.plazoleta.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un restaurante")
public record RestauranteResponse(
        @Schema(example = "1")
        Long id,
        @Schema(example = "La Fogata 24")
        String nombre,
        @Schema(example = "900123456")
        String nit,
        @Schema(example = "Calle 10 # 20-30")
        String direccion,
        @Schema(example = "+573005698325")
        String telefono,
        @Schema(example = "https://logos.com/fogata.png")
        String urlLogo,
        @Schema(example = "2")
        Long idPropietario) {
}
