package brian.plazoleta.plazoleta.api;

import brian.plazoleta.plazoleta.api.config.AuthorizationJwt;
import brian.plazoleta.plazoleta.api.error.ManejadorGlobalErrores;
import brian.plazoleta.plazoleta.model.exception.PropietarioNoValidoException;
import brian.plazoleta.plazoleta.model.exception.RestauranteYaExisteException;
import brian.plazoleta.plazoleta.model.exception.ServicioNoDisponibleException;
import brian.plazoleta.plazoleta.model.restaurante.Nit;
import brian.plazoleta.plazoleta.model.restaurante.NombreRestaurante;
import brian.plazoleta.plazoleta.model.restaurante.Restaurante;
import brian.plazoleta.plazoleta.model.restaurante.Telefono;
import brian.plazoleta.plazoleta.usecase.crearrestaurante.CrearRestauranteUseCase;
import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSAlgorithm;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webflux.test.autoconfigure.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@WebFluxTest
@ContextConfiguration(classes = {RestauranteController.class, ManejadorGlobalErrores.class, AuthorizationJwt.class})
@TestPropertySource(properties = {
        "jwt.issuer=" + RestauranteControllerTest.EMISOR,
        "jwt.json-exp-roles=/roles",
        "jwt.secret=" + RestauranteControllerTest.SECRETO
})
class RestauranteControllerTest {

    static final String EMISOR = "plazoleta-usuarios";
    static final String SECRETO = "cGxhem9sZXRhLXBsYXpvbGV0YS1jbGF2ZS1kZS1wcnVlYmFzLTAwMDE=";

    private static final String RUTA = "/api/restaurantes";
    private static final String SOLICITUD_VALIDA = """
            {
              "nombre": "La Fogata 24",
              "nit": "900123456",
              "direccion": "Calle 10 # 20-30",
              "telefono": "+573005698325",
              "urlLogo": "https://logos.com/fogata.png",
              "idPropietario": 2
            }
            """;

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private CrearRestauranteUseCase crearRestauranteUseCase;

    @Test
    void creaElRestauranteCuandoLoPideUnAdministrador() throws JOSEException {
        when(crearRestauranteUseCase.crear(any())).thenAnswer(invocacion -> Mono.just(
                invocacion.<Restaurante>getArgument(0).toBuilder().id(5L).build()));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(5)
                .jsonPath("$.nombre").isEqualTo("La Fogata 24")
                .jsonPath("$.nit").isEqualTo("900123456")
                .jsonPath("$.direccion").isEqualTo("Calle 10 # 20-30")
                .jsonPath("$.telefono").isEqualTo("+573005698325")
                .jsonPath("$.urlLogo").isEqualTo("https://logos.com/fogata.png")
                .jsonPath("$.idPropietario").isEqualTo(2);

        ArgumentCaptor<Restaurante> recibido = ArgumentCaptor.forClass(Restaurante.class);
        verify(crearRestauranteUseCase).crear(recibido.capture());
        assertNull(recibido.getValue().getId());
        assertEquals(new NombreRestaurante("La Fogata 24"), recibido.getValue().getNombre());
        assertEquals(new Nit("900123456"), recibido.getValue().getNit());
        assertEquals(new Telefono("+573005698325"), recibido.getValue().getTelefono());
        assertEquals(2L, recibido.getValue().getIdPropietario());
    }

    @Test
    void respondeNoAutorizadoSinToken() {
        webTestClient.post().uri(RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isUnauthorized();

        verifyNoInteractions(crearRestauranteUseCase);
    }

    @Test
    void respondeNoAutorizadoConTokenVencido() throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR", Instant.now().minusSeconds(3600)))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isUnauthorized();

        verifyNoInteractions(crearRestauranteUseCase);
    }

    @Test
    void respondeProhibidoSiElRolNoEsAdministrador() throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isForbidden();

        verifyNoInteractions(crearRestauranteUseCase);
    }

    @Test
    void respondeSolicitudIncorrectaSiElNombreSoloTieneNumeros() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("La Fogata 24", "12345"),
                "El nombre del restaurante no puede contener solo números");
    }

    @Test
    void respondeSolicitudIncorrectaSiElNitNoEsNumerico() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("900123456", "900123456-7"),
                "El NIT debe ser únicamente numérico");
    }

    @Test
    void respondeSolicitudIncorrectaSiElTelefonoSuperaElLargo() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("+573005698325", "+5730056983251"),
                "El teléfono debe tener máximo 13 caracteres");
    }

    @Test
    void respondeSolicitudIncorrectaSiFaltaLaDireccion() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("Calle 10 # 20-30", ""),
                "La dirección es obligatoria");
    }

    @Test
    void respondeSolicitudIncorrectaSiFaltaElPropietario() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("\"idPropietario\": 2", "\"idPropietario\": null"),
                "El id del propietario es obligatorio");
    }

    @Test
    void respondeSolicitudIncorrectaSiElCuerpoNoSePuedeLeer() throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA.replace("\"idPropietario\": 2", "\"idPropietario\": \"dos\""))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SOLICITUD_INVALIDA");

        verifyNoInteractions(crearRestauranteUseCase);
    }

    @Test
    void respondeSolicitudIncorrectaSiElPropietarioNoEsValido() throws JOSEException {
        when(crearRestauranteUseCase.crear(any())).thenReturn(Mono.error(
                new PropietarioNoValidoException("El usuario con id 2 no tiene el rol propietario")));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("PROPIETARIO_NO_VALIDO")
                .jsonPath("$.mensaje").isEqualTo("El usuario con id 2 no tiene el rol propietario");
    }

    @Test
    void respondeConflictoSiElNitYaExiste() throws JOSEException {
        when(crearRestauranteUseCase.crear(any())).thenReturn(Mono.error(
                new RestauranteYaExisteException("Ya existe un restaurante con ese NIT")));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isEqualTo(409)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("RESTAURANTE_YA_EXISTE")
                .jsonPath("$.mensaje").isEqualTo("Ya existe un restaurante con ese NIT");
    }

    @Test
    void respondeServicioNoDisponibleSiUsuariosNoResponde() throws JOSEException {
        when(crearRestauranteUseCase.crear(any())).thenReturn(Mono.error(
                new ServicioNoDisponibleException("El servicio de usuarios no está disponible", null)));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isEqualTo(503)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SERVICIO_NO_DISPONIBLE")
                .jsonPath("$.mensaje").isEqualTo("El servicio de usuarios no está disponible");
    }

    private void verificarDatosInvalidos(String solicitud, String mensajeEsperado) throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(solicitud)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("DATOS_INVALIDOS")
                .jsonPath("$.mensaje").isEqualTo(mensajeEsperado);

        verifyNoInteractions(crearRestauranteUseCase);
    }

    private String token(String rol) throws JOSEException {
        return token(rol, Instant.now().plusSeconds(3600));
    }

    private String token(String rol, Instant expira) throws JOSEException {
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(EMISOR)
                .subject("1")
                .claim("roles", List.of(rol))
                .issueTime(Date.from(expira.minusSeconds(7200)))
                .expirationTime(Date.from(expira))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(Base64.getDecoder().decode(SECRETO)));
        return jwt.serialize();
    }
}
