package brian.plazoleta.plazoleta.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos de un plato")
public record PlatoResponse(
        @Schema(example = "1")
        Long id,
        @Schema(example = "Bandeja paisa")
        String nombre,
        @Schema(example = "32000")
        Integer precio,
        @Schema(example = "Frijoles, arroz, carne molida y chicharrón")
        String descripcion,
        @Schema(example = "https://imagenes.com/bandeja.png")
        String urlImagen,
        @Schema(example = "2")
        Long idCategoria,
        @Schema(example = "1")
        Long idRestaurante,
        @Schema(example = "true")
        boolean activo) {
}
