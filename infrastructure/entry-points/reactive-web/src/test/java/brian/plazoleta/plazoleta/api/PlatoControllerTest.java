package brian.plazoleta.plazoleta.api;

import brian.plazoleta.plazoleta.api.config.AuthorizationJwt;
import brian.plazoleta.plazoleta.api.error.ManejadorGlobalErrores;
import brian.plazoleta.plazoleta.model.exception.AccesoDenegadoException;
import brian.plazoleta.plazoleta.model.exception.CategoriaNoValidaException;
import brian.plazoleta.plazoleta.model.exception.RestauranteNoEncontradoException;
import brian.plazoleta.plazoleta.model.plato.Plato;
import brian.plazoleta.plazoleta.model.plato.Precio;
import brian.plazoleta.plazoleta.model.exception.PlatoNoEncontradoException;
import brian.plazoleta.plazoleta.usecase.crearplato.CrearPlatoUseCase;
import brian.plazoleta.plazoleta.usecase.modificarplato.ModificarPlatoUseCase;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@WebFluxTest
@ContextConfiguration(classes = {PlatoController.class, ManejadorGlobalErrores.class, AuthorizationJwt.class})
@TestPropertySource(properties = {
        "jwt.issuer=" + PlatoControllerTest.EMISOR,
        "jwt.json-exp-roles=/roles",
        "jwt.secret=" + PlatoControllerTest.SECRETO
})
class PlatoControllerTest {

    static final String EMISOR = "plazoleta-usuarios";
    static final String SECRETO = "cGxhem9sZXRhLXBsYXpvbGV0YS1jbGF2ZS1kZS1wcnVlYmFzLTAwMDE=";

    private static final String RUTA = "/api/platos";
    private static final String ID_PROPIETARIO = "2";
    private static final String SOLICITUD_VALIDA = """
            {
              "nombre": "Bandeja paisa",
              "precio": 32000,
              "descripcion": "Frijoles, arroz y chicharrón",
              "urlImagen": "https://imagenes.com/bandeja.png",
              "idCategoria": 3,
              "idRestaurante": 7
            }
            """;

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private CrearPlatoUseCase crearPlatoUseCase;

    @MockitoBean
    private ModificarPlatoUseCase modificarPlatoUseCase;

    @Test
    void creaElPlatoConElIdDelPropietarioQueVieneEnElToken() throws JOSEException {
        when(crearPlatoUseCase.crear(any(), eq(2L))).thenAnswer(invocacion -> Mono.just(
                invocacion.<Plato>getArgument(0).toBuilder().id(11L).build()));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(11)
                .jsonPath("$.nombre").isEqualTo("Bandeja paisa")
                .jsonPath("$.precio").isEqualTo(32000)
                .jsonPath("$.descripcion").isEqualTo("Frijoles, arroz y chicharrón")
                .jsonPath("$.urlImagen").isEqualTo("https://imagenes.com/bandeja.png")
                .jsonPath("$.idCategoria").isEqualTo(3)
                .jsonPath("$.idRestaurante").isEqualTo(7)
                .jsonPath("$.activo").isEqualTo(true);

        ArgumentCaptor<Plato> recibido = ArgumentCaptor.forClass(Plato.class);
        verify(crearPlatoUseCase).crear(recibido.capture(), eq(2L));
        assertNull(recibido.getValue().getId());
        assertEquals(new Precio(32000), recibido.getValue().getPrecio());
        assertEquals(3L, recibido.getValue().getIdCategoria());
        assertEquals(7L, recibido.getValue().getIdRestaurante());
    }

    @Test
    void respondeNoAutorizadoSinToken() {
        webTestClient.post().uri(RUTA)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isUnauthorized();

        verifyNoInteractions(crearPlatoUseCase);
    }

    @Test
    void respondeProhibidoSiElRolNoEsPropietario() throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("ADMINISTRADOR", "1"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isForbidden();

        verifyNoInteractions(crearPlatoUseCase);
    }

    @Test
    void respondeProhibidoSiElTokenNoIdentificaAUnUsuario() throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO", "no-es-un-id"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isForbidden()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("ACCESO_DENEGADO")
                .jsonPath("$.mensaje").isEqualTo("El token no identifica a un usuario válido");

        verifyNoInteractions(crearPlatoUseCase);
    }

    @Test
    void respondeProhibidoSiElRestauranteEsDeOtroPropietario() throws JOSEException {
        when(crearPlatoUseCase.crear(any(), eq(2L))).thenReturn(Mono.error(
                new AccesoDenegadoException("Solo el propietario del restaurante puede crear sus platos")));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isForbidden()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("ACCESO_DENEGADO")
                .jsonPath("$.mensaje").isEqualTo("Solo el propietario del restaurante puede crear sus platos");
    }

    @Test
    void respondeNoEncontradoSiElRestauranteNoExiste() throws JOSEException {
        when(crearPlatoUseCase.crear(any(), eq(2L))).thenReturn(Mono.error(
                new RestauranteNoEncontradoException("No existe un restaurante con el id 7")));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("RESTAURANTE_NO_ENCONTRADO")
                .jsonPath("$.mensaje").isEqualTo("No existe un restaurante con el id 7");
    }

    @Test
    void respondeSolicitudIncorrectaSiLaCategoriaNoExiste() throws JOSEException {
        when(crearPlatoUseCase.crear(any(), eq(2L))).thenReturn(Mono.error(
                new CategoriaNoValidaException("No existe una categoría con el id 3")));

        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("CATEGORIA_NO_VALIDA")
                .jsonPath("$.mensaje").isEqualTo("No existe una categoría con el id 3");
    }

    @Test
    void respondeSolicitudIncorrectaSiElPrecioEsCero() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("32000", "0"),
                "El precio debe ser un número entero mayor a 0");
    }

    @Test
    void respondeSolicitudIncorrectaSiElPrecioEsNegativo() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("32000", "-500"),
                "El precio debe ser un número entero mayor a 0");
    }

    @Test
    void respondeSolicitudIncorrectaSiElPrecioTieneDecimales() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("32000", "12.5"),
                "El precio debe ser un número entero mayor a 0");
    }

    @Test
    void respondeSolicitudIncorrectaSiFaltaElPrecio() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("32000", "null"), "El precio es obligatorio");
    }

    @Test
    void respondeSolicitudIncorrectaSiFaltaElNombre() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("Bandeja paisa", " "),
                "El nombre del plato es obligatorio");
    }

    @Test
    void respondeSolicitudIncorrectaSiFaltaLaCategoria() throws JOSEException {
        verificarDatosInvalidos(SOLICITUD_VALIDA.replace("\"idCategoria\": 3", "\"idCategoria\": null"),
                "El id de la categoría es obligatorio");
    }

    @Test
    void respondeSolicitudIncorrectaSiElPrecioNoEsUnNumero() throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(SOLICITUD_VALIDA.replace("32000", "\"treinta mil\""))
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SOLICITUD_INVALIDA");

        verifyNoInteractions(crearPlatoUseCase);
    }

    @Test
    void modificaElPlatoConElIdDeLaRutaYElPropietarioDelToken() throws JOSEException {
        when(modificarPlatoUseCase.modificar(11L, new Precio(35000), "Ahora con aguacate", 2L))
                .thenReturn(Mono.just(platoModificado()));

        webTestClient.patch().uri(RUTA + "/11")
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"precio": 35000, "descripcion": "Ahora con aguacate"}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(11)
                .jsonPath("$.nombre").isEqualTo("Bandeja paisa")
                .jsonPath("$.precio").isEqualTo(35000)
                .jsonPath("$.descripcion").isEqualTo("Ahora con aguacate");
    }

    @Test
    void modificaSoloElPrecio() throws JOSEException {
        when(modificarPlatoUseCase.modificar(11L, new Precio(35000), null, 2L))
                .thenReturn(Mono.just(platoModificado()));

        webTestClient.patch().uri(RUTA + "/11")
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"precio": 35000}
                        """)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void modificaSoloLaDescripcion() throws JOSEException {
        when(modificarPlatoUseCase.modificar(11L, null, "Ahora con aguacate", 2L))
                .thenReturn(Mono.just(platoModificado()));

        webTestClient.patch().uri(RUTA + "/11")
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"descripcion": "Ahora con aguacate"}
                        """)
                .exchange()
                .expectStatus().isOk();
    }

    @Test
    void ignoraLosCamposQueNoSePuedenModificar() throws JOSEException {
        when(modificarPlatoUseCase.modificar(11L, new Precio(35000), null, 2L))
                .thenReturn(Mono.just(platoModificado()));

        webTestClient.patch().uri(RUTA + "/11")
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("""
                        {"precio": 35000, "nombre": "Otro nombre", "idRestaurante": 99, "activo": false}
                        """)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.nombre").isEqualTo("Bandeja paisa");
    }

    @Test
    void laModificacionRespondeNoAutorizadoSinToken() {
        webTestClient.patch().uri(RUTA + "/11")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"precio\": 35000}")
                .exchange()
                .expectStatus().isUnauthorized();

        verifyNoInteractions(modificarPlatoUseCase);
    }

    @Test
    void laModificacionRespondeProhibidoSiElRolNoEsPropietario() throws JOSEException {
        webTestClient.patch().uri(RUTA + "/11")
                .header("Authorization", "Bearer " + token("EMPLEADO", "8"))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"precio\": 35000}")
                .exchange()
                .expectStatus().isForbidden();

        verifyNoInteractions(modificarPlatoUseCase);
    }

    @Test
    void laModificacionRespondeProhibidoSiElPlatoEsDeOtroPropietario() throws JOSEException {
        when(modificarPlatoUseCase.modificar(any(), any(), any(), eq(2L))).thenReturn(Mono.error(
                new AccesoDenegadoException("Solo el propietario del restaurante puede modificar sus platos")));

        webTestClient.patch().uri(RUTA + "/11")
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"precio\": 35000}")
                .exchange()
                .expectStatus().isForbidden()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("ACCESO_DENEGADO");
    }

    @Test
    void laModificacionRespondeNoEncontradoSiElPlatoNoExiste() throws JOSEException {
        when(modificarPlatoUseCase.modificar(any(), any(), any(), eq(2L))).thenReturn(Mono.error(
                new PlatoNoEncontradoException("No existe un plato con el id 11")));

        webTestClient.patch().uri(RUTA + "/11")
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"precio\": 35000}")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("PLATO_NO_ENCONTRADO")
                .jsonPath("$.mensaje").isEqualTo("No existe un plato con el id 11");
    }

    @Test
    void laModificacionRechazaUnPrecioConDecimales() throws JOSEException {
        webTestClient.patch().uri(RUTA + "/11")
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"precio\": 35000.5}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("DATOS_INVALIDOS")
                .jsonPath("$.mensaje").isEqualTo("El precio debe ser un número entero mayor a 0");

        verifyNoInteractions(modificarPlatoUseCase);
    }

    @Test
    void laModificacionRechazaUnIdDeRutaQueNoEsNumerico() throws JOSEException {
        webTestClient.patch().uri(RUTA + "/abc")
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"precio\": 35000}")
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SOLICITUD_INVALIDA");

        verifyNoInteractions(modificarPlatoUseCase);
    }

    private Plato platoModificado() {
        return Plato.builder()
                .id(11L)
                .nombre("Bandeja paisa")
                .precio(new Precio(35000))
                .descripcion("Ahora con aguacate")
                .urlImagen("https://imagenes.com/bandeja.png")
                .idCategoria(3L)
                .idRestaurante(7L)
                .activo(true)
                .build();
    }

    private void verificarDatosInvalidos(String solicitud, String mensajeEsperado) throws JOSEException {
        webTestClient.post().uri(RUTA)
                .header("Authorization", "Bearer " + token("PROPIETARIO", ID_PROPIETARIO))
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(solicitud)
                .exchange()
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("DATOS_INVALIDOS")
                .jsonPath("$.mensaje").isEqualTo(mensajeEsperado);

        verifyNoInteractions(crearPlatoUseCase);
    }

    private String token(String rol, String idUsuario) throws JOSEException {
        Instant expira = Instant.now().plusSeconds(3600);
        JWTClaimsSet claims = new JWTClaimsSet.Builder()
                .issuer(EMISOR)
                .subject(idUsuario)
                .claim("roles", List.of(rol))
                .issueTime(Date.from(expira.minusSeconds(7200)))
                .expirationTime(Date.from(expira))
                .build();
        SignedJWT jwt = new SignedJWT(new JWSHeader(JWSAlgorithm.HS256), claims);
        jwt.sign(new MACSigner(Base64.getDecoder().decode(SECRETO)));
        return jwt.serialize();
    }
}
