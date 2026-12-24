package brian.plazoleta.plazoleta.consumer.usuario;

import brian.plazoleta.plazoleta.consumer.config.RestConsumerConfig;
import brian.plazoleta.plazoleta.model.exception.ServicioNoDisponibleException;
import brian.plazoleta.plazoleta.model.usuario.Rol;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.test.StepVerifier;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

class UsuarioRestConsumerTest {

    private static final int TIEMPO_LIMITE = 2000;

    private MockWebServer servidorUsuarios;
    private CircuitBreakerRegistry circuitos;
    private UsuarioRestConsumer consumer;

    @BeforeEach
    void setUp() throws IOException {
        servidorUsuarios = new MockWebServer();
        servidorUsuarios.start();
        circuitos = CircuitBreakerRegistry.ofDefaults();
        consumer = crearConsumer(servidorUsuarios.url("/").toString());
    }

    @AfterEach
    void tearDown() throws IOException {
        servidorUsuarios.shutdown();
    }

    @Test
    void devuelveElRolDelUsuarioConsultado() throws InterruptedException {
        responder(200, """
                {"id": 2, "nombre": "Ana", "correo": "ana@correo.com", "rol": "PROPIETARIO"}
                """);

        StepVerifier.create(consumer.consultarRol(2L))
                .expectNext(Rol.PROPIETARIO)
                .verifyComplete();

        RecordedRequest solicitud = servidorUsuarios.takeRequest();
        assertEquals("GET", solicitud.getMethod());
        assertEquals("/api/usuarios/2", solicitud.getPath());
    }

    @Test
    void reenviaElTokenDelUsuarioAutenticado() throws InterruptedException {
        responder(200, """
                {"id": 2, "rol": "CLIENTE"}
                """);
        Jwt jwt = Jwt.withTokenValue("token-del-administrador")
                .header("alg", "HS256")
                .subject("1")
                .build();

        StepVerifier.create(consumer.consultarRol(2L)
                        .contextWrite(ReactiveSecurityContextHolder.withAuthentication(
                                new JwtAuthenticationToken(jwt))))
                .expectNext(Rol.CLIENTE)
                .verifyComplete();

        assertEquals("Bearer token-del-administrador",
                servidorUsuarios.takeRequest().getHeader(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void noEnviaTokenSiNoHayUsuarioAutenticado() throws InterruptedException {
        responder(200, """
                {"id": 2, "rol": "EMPLEADO"}
                """);

        StepVerifier.create(consumer.consultarRol(2L))
                .expectNext(Rol.EMPLEADO)
                .verifyComplete();

        assertNull(servidorUsuarios.takeRequest().getHeader(HttpHeaders.AUTHORIZATION));
    }

    @Test
    void noDevuelveNadaSiElUsuarioNoExiste() {
        responder(404, """
                {"codigo": "USUARIO_NO_ENCONTRADO", "mensaje": "No existe un usuario con el id 99"}
                """);

        StepVerifier.create(consumer.consultarRol(99L))
                .verifyComplete();
    }

    @Test
    void fallaSiElServicioRespondeConError() {
        responder(500, "{}");

        verificarServicioNoDisponible();
    }

    @Test
    void fallaSiElServicioRechazaElToken() {
        responder(401, "");

        verificarServicioNoDisponible();
    }

    @Test
    void fallaSiElServicioDevuelveUnRolDesconocido() {
        responder(200, """
                {"id": 2, "rol": "SUPERVISOR"}
                """);

        verificarServicioNoDisponible();
    }

    @Test
    void fallaSiElServicioEstaApagado() throws IOException {
        String url = servidorUsuarios.url("/").toString();
        servidorUsuarios.shutdown();

        StepVerifier.create(crearConsumer(url).consultarRol(2L))
                .expectError(ServicioNoDisponibleException.class)
                .verify();
    }

    @Test
    void fallaSinLlamarAlServicioSiElCircuitoEstaAbierto() {
        circuitos.circuitBreaker(UsuarioRestConsumer.CIRCUITO).transitionToOpenState();

        StepVerifier.create(consumer.consultarRol(2L))
                .expectErrorSatisfies(error -> {
                    assertEquals(ServicioNoDisponibleException.class, error.getClass());
                    assertInstanceOf(CallNotPermittedException.class, error.getCause());
                })
                .verify();

        assertEquals(0, servidorUsuarios.getRequestCount());
    }

    private void verificarServicioNoDisponible() {
        StepVerifier.create(consumer.consultarRol(2L))
                .expectErrorSatisfies(error -> {
                    assertEquals(ServicioNoDisponibleException.class, error.getClass());
                    assertEquals("El servicio de usuarios no está disponible", error.getMessage());
                })
                .verify();
    }

    private void responder(int estado, String cuerpo) {
        servidorUsuarios.enqueue(new MockResponse()
                .setResponseCode(estado)
                .setHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .setBody(cuerpo));
    }

    private UsuarioRestConsumer crearConsumer(String url) {
        WebClient client = new RestConsumerConfig(url, TIEMPO_LIMITE).getWebClient(WebClient.builder());
        return new UsuarioRestConsumer(client, circuitos);
    }
}
