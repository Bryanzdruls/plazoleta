package brian.plazoleta.plazoleta.api;

import brian.plazoleta.plazoleta.api.config.OpenApiConfig;
import brian.plazoleta.plazoleta.api.dto.CrearPlatoRequest;
import brian.plazoleta.plazoleta.api.dto.ErrorResponse;
import brian.plazoleta.plazoleta.api.dto.ModificarPlatoRequest;
import brian.plazoleta.plazoleta.api.dto.PlatoResponse;
import brian.plazoleta.plazoleta.api.mapper.PlatoDtoMapper;
import brian.plazoleta.plazoleta.model.exception.AccesoDenegadoException;
import brian.plazoleta.plazoleta.usecase.crearplato.CrearPlatoUseCase;
import brian.plazoleta.plazoleta.usecase.modificarplato.ModificarPlatoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Optional;

@RestController
@RequestMapping(value = "/api/platos", produces = MediaType.APPLICATION_JSON_VALUE)
@RequiredArgsConstructor
@Tag(name = "Platos", description = "Menú de los restaurantes")
public class PlatoController {

    private final CrearPlatoUseCase crearPlatoUseCase;
    private final ModificarPlatoUseCase modificarPlatoUseCase;

    @PreAuthorize("hasRole('PROPIETARIO')")
    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Crear plato",
            description = "Crea un plato activo en un restaurante. Solo la puede usar el propietario de ese restaurante.",
            security = @SecurityRequirement(name = OpenApiConfig.ESQUEMA_BEARER))
    @ApiResponse(responseCode = "201", description = "Plato creado",
            content = @Content(schema = @Schema(implementation = PlatoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos o faltantes, o la categoría no existe",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente, vencido o inválido", content = @Content)
    @ApiResponse(responseCode = "403",
            description = "El usuario autenticado no es propietario, o no lo es de ese restaurante",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "El restaurante no existe",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Mono<PlatoResponse> crearPlato(@RequestBody CrearPlatoRequest solicitud,
                                          @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return Mono.fromCallable(() -> PlatoDtoMapper.aDominio(solicitud))
                .flatMap(plato -> crearPlatoUseCase.crear(plato, idDelUsuario(jwt)))
                .map(PlatoDtoMapper::aRespuesta);
    }

    @PreAuthorize("hasRole('PROPIETARIO')")
    @PatchMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Modificar plato",
            description = "Cambia el precio, la descripción o ambos. Solo la puede usar el propietario del restaurante del plato.",
            security = @SecurityRequirement(name = OpenApiConfig.ESQUEMA_BEARER))
    @ApiResponse(responseCode = "200", description = "Plato modificado",
            content = @Content(schema = @Schema(implementation = PlatoResponse.class)))
    @ApiResponse(responseCode = "400", description = "Datos inválidos o no se envió ningún cambio",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Token ausente, vencido o inválido", content = @Content)
    @ApiResponse(responseCode = "403",
            description = "El usuario autenticado no es propietario, o no lo es del restaurante del plato",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "El plato no existe",
            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public Mono<PlatoResponse> modificarPlato(@PathVariable("id") Long id,
                                              @RequestBody ModificarPlatoRequest solicitud,
                                              @Parameter(hidden = true) @AuthenticationPrincipal Jwt jwt) {
        return Mono.fromCallable(() -> Optional.ofNullable(PlatoDtoMapper.aPrecio(solicitud)))
                .flatMap(precio -> modificarPlatoUseCase.modificar(
                        id, precio.orElse(null), solicitud.descripcion(), idDelUsuario(jwt)))
                .map(PlatoDtoMapper::aRespuesta);
    }

    private Long idDelUsuario(Jwt jwt) {
        try {
            return Long.valueOf(jwt.getSubject());
        } catch (NumberFormatException error) {
            throw new AccesoDenegadoException("El token no identifica a un usuario válido");
        }
    }
}
