package brian.plazoleta.plazoleta.api;

import brian.plazoleta.plazoleta.api.config.OpenApiConfig;
import brian.plazoleta.plazoleta.api.dto.CrearRestauranteRequest;
import brian.plazoleta.plazoleta.api.dto.ErrorResponse;
import brian.plazoleta.plazoleta.api.dto.RestauranteResponse;
import brian.plazoleta.plazoleta.api.mapper.RestauranteDtoMapper;
import brian.plazoleta.plazoleta.usecase.crearrestaurante.CrearRestauranteUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping(value = "/api/restaurantes", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Restaurantes", description = "Restaurantes de la plazoleta")
public class RestauranteController {

    private final CrearRestauranteUseCase crearRestauranteUseCase;

    @PreAuthorize("hasRole('ADMINISTRADOR')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear restaurante",
            description = "Crea un restaurante y lo asocia a un propietario. Solo la puede usar un administrador.",
            security = @SecurityRequirement(name = OpenApiConfig.ESQUEMA_BEARER))
    @ApiResponse(responseCode = "201", description = "Restaurante creado",
            content = @Content(schema = @Schema(implementation = RestauranteResponse.class)))
    @ApiResponse(responseCode = "400",
            description = "Datos inválidos o faltantes, o el usuario indicado no existe o no es propietario",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente, vencido o inválido", content = @Content)
    @ApiResponse(responseCode = "403", description = "El usuario autenticado no es administrador", content = @Content)
    @ApiResponse(responseCode = "409", description = "El NIT ya está registrado",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "503", description = "No se pudo consultar el servicio de usuarios",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Mono<RestauranteResponse> crearRestaurante(@RequestBody CrearRestauranteRequest solicitud) {
        return Mono.fromCallable(() -> RestauranteDtoMapper.aDominio(solicitud))
                .flatMap(crearRestauranteUseCase::crear)
                .map(RestauranteDtoMapper::aRespuesta);
    }
}
