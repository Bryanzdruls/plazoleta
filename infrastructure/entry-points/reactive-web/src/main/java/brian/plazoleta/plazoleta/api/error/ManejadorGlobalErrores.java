package brian.plazoleta.plazoleta.api.error;

import brian.plazoleta.plazoleta.api.dto.ErrorResponse;
import brian.plazoleta.plazoleta.model.exception.DatosInvalidosException;
import brian.plazoleta.plazoleta.model.exception.PropietarioNoValidoException;
import brian.plazoleta.plazoleta.model.exception.RestauranteYaExisteException;
import brian.plazoleta.plazoleta.model.exception.ServicioNoDisponibleException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.ServerWebInputException;

@RestControllerAdvice
public class ManejadorGlobalErrores {

    @ExceptionHandler(DatosInvalidosException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse datosInvalidos(DatosInvalidosException error) {
        return new ErrorResponse("DATOS_INVALIDOS", error.getMessage());
    }

    @ExceptionHandler(PropietarioNoValidoException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse propietarioNoValido(PropietarioNoValidoException error) {
        return new ErrorResponse("PROPIETARIO_NO_VALIDO", error.getMessage());
    }

    @ExceptionHandler(RestauranteYaExisteException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse restauranteYaExiste(RestauranteYaExisteException error) {
        return new ErrorResponse("RESTAURANTE_YA_EXISTE", error.getMessage());
    }

    @ExceptionHandler(ServicioNoDisponibleException.class)
    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    public ErrorResponse servicioNoDisponible(ServicioNoDisponibleException error) {
        return new ErrorResponse("SERVICIO_NO_DISPONIBLE", error.getMessage());
    }

    @ExceptionHandler(ServerWebInputException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse solicitudIlegible(ServerWebInputException error) {
        return new ErrorResponse("SOLICITUD_INVALIDA",
                "La solicitud no se pudo leer; revisa el formato JSON y el tipo de cada dato");
    }
}
