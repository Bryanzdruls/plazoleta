package brian.plazoleta.plazoleta.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Datos para crear un plato")
public record CrearPlatoRequest(
        @Schema(example = "Bandeja paisa")
        String nombre,
        @Schema(example = "32000", description = "Entero mayor a 0")
        Integer precio,
        @Schema(example = "Frijoles, arroz, carne molida y chicharrón")
        String descripcion,
        @Schema(example = "https://imagenes.com/bandeja.png")
        String urlImagen,
        @Schema(example = "2", description = "Id de una categoría existente")
        Long idCategoria,
        @Schema(example = "1", description = "Id de un restaurante del propietario autenticado")
        Long idRestaurante) {
}
