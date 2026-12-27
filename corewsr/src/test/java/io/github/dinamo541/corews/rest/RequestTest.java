/*
 * CoreFx - JavaFX utility library
 * Tests for Request
 * Package: io.github.dinamo541.corews.rest
 */
package io.github.dinamo541.corews.rest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sun.net.httpserver.Headers;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import jakarta.ws.rs.core.GenericType;
import jakarta.ws.rs.core.MultivaluedHashMap;
import jakarta.ws.rs.core.MultivaluedMap;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Tests for {@link Request}. Requests are sent to a real HTTP server from the
 * JDK ({@link HttpServer}) listening on an ephemeral local port, which records
 * what it receives and answers with whatever each test configures.
 *
 * <p>
 * {@link RestUrl} is a process-wide singleton, so the base URL is pointed to
 * the local server before each test and restored afterward.
 * </p>
 */
class RequestTest {

    private static HttpServer server;
    private static String serverUrl;
    private static String savedBaseUrl;

    // Response the server answers with; configured by each test.
    private static volatile int responseStatus;
    private static volatile String responseContentType;
    private static volatile String responseBody;

    // Last request seen by the server.
    private static volatile String receivedMethod;
    private static volatile String receivedPath;
    private static volatile Headers receivedHeaders;
    private static volatile String receivedBody;

    @BeforeAll
    static void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        server.createContext("/", RequestTest::handle);
        server.start();
        serverUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        savedBaseUrl = RestUrl.INSTANCE.getBaseUrl();
    }

    @AfterAll
    static void stopServer() {
        server.stop(0);
        RestUrl.INSTANCE.setBaseUrl(savedBaseUrl);
    }

    @BeforeEach
    void reset() {
        RestUrl.INSTANCE.setBaseUrl(serverUrl);
        respondWith(200, null, null);
        receivedMethod = null;
        receivedPath = null;
        receivedHeaders = null;
        receivedBody = null;
    }

    @AfterEach
    void cleanup() {
        RestUrl.INSTANCE.setBaseUrl(savedBaseUrl);
    }

    private static void handle(HttpExchange exchange) throws IOException {
        receivedMethod = exchange.getRequestMethod();
        receivedPath = exchange.getRequestURI().getRawPath();
        receivedHeaders = exchange.getRequestHeaders();
        receivedBody = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);

        if (responseContentType != null) {
            exchange.getResponseHeaders().set("Content-Type", responseContentType);
        }
        if (responseBody == null) {
            exchange.sendResponseHeaders(responseStatus, -1);
        } else {
            byte[] bytes = responseBody.getBytes(StandardCharsets.UTF_8);
            exchange.sendResponseHeaders(responseStatus, bytes.length);
            try (OutputStream out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        }
        exchange.close();
    }

    private static void respondWith(int status, String contentType, String body) {
        responseStatus = status;
        responseContentType = contentType;
        responseBody = body;
    }

    // ---------------------------------------------------------------------
    // Constructors / target
    // ---------------------------------------------------------------------

    @Test
    void targetConstructorAppendsTargetToBaseUrl() {
        Request request = new Request("/users");
        request.get();

        assertEquals("GET", receivedMethod);
        assertEquals("/users", receivedPath);
        assertEquals(200, request.getStatus());
    }

    @Test
    void defaultConstructorThenSetTarget() {
        Request request = new Request();
        request.setTarget("/orders/5");
        request.get();

        assertEquals("/orders/5", receivedPath);
    }

    @Test
    void setTargetCanBeCalledAgain() {
        Request request = new Request("/first");
        request.setTarget("/second");
        request.get();

        assertEquals("/second", receivedPath);
    }

    @Test
    void templateConstructorResolvesValues() {
        Request request = new Request("/users", "{id}/items/{name}", Map.of("id", 7, "name", "pen"));
        request.get();

        assertEquals("/users/7/items/pen", receivedPath);
    }

    @Test
    void templateConstructorEncodesValues() {
        Request request = new Request("/users", "{name}", Map.of("name", "Ada Lovelace"));
        request.get();

        assertEquals("/users/Ada%20Lovelace", receivedPath);
    }

    @Test
    void baseUrlIsReadWhenTargetIsSet() {
        Request request = new Request("/users");
        RestUrl.INSTANCE.setBaseUrl("http://127.0.0.1:1");
        request.get();

        assertEquals("/users", receivedPath);
    }

    @Test
    void usingRequestBeforeSetTargetThrows() {
        // Documents current behavior: without a target there is no builder.
        Request request = new Request();
        assertThrows(NullPointerException.class, () -> request.setHeader("X-Test", "1"));
        assertThrows(NullPointerException.class, request::get);
        assertThrows(NullPointerException.class, request::getStatus);
    }

    // ---------------------------------------------------------------------
    // Headers
    // ---------------------------------------------------------------------

    @Test
    void contentTypeHeaderIsSentByDefault() {
        Request request = new Request("/users");
        request.get();

        assertEquals("application/json; charset=UTF-8", receivedHeaders.getFirst("Content-Type"));
    }

    @Test
    void setHeaderSendsSingleHeader() {
        Request request = new Request("/users");
        request.setHeader("Authorization", "Bearer abc123");
        request.get();

        assertEquals("Bearer abc123", receivedHeaders.getFirst("Authorization"));
        assertEquals("application/json; charset=UTF-8", receivedHeaders.getFirst("Content-Type"));
    }

    @Test
    void setHeaderMapSendsEveryHeader() {
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("X-First", "one");
        headers.add("X-Second", "two");

        Request request = new Request("/users");
        request.setHeader(headers);
        request.get();

        assertEquals("one", receivedHeaders.getFirst("X-First"));
        assertEquals("two", receivedHeaders.getFirst("X-Second"));
        assertEquals("application/json; charset=UTF-8", receivedHeaders.getFirst("Content-Type"));
    }

    @Test
    void setHeaderMapAddsContentTypeToTheGivenMap() {
        // Documents current behavior: the caller's map is modified.
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("X-First", "one");

        new Request("/users").setHeader(headers);

        assertEquals("application/json; charset=UTF-8", headers.getFirst("Content-Type"));
    }

    @Test
    void setHeaderMapReplacesPreviousHeaders() {
        // Documents current behavior: the map replaces headers set earlier.
        MultivaluedMap<String, Object> headers = new MultivaluedHashMap<>();
        headers.add("X-Second", "two");

        Request request = new Request("/users");
        request.setHeader("X-First", "one");
        request.setHeader(headers);
        request.get();

        assertNull(receivedHeaders.getFirst("X-First"));
        assertEquals("two", receivedHeaders.getFirst("X-Second"));
    }

    // ---------------------------------------------------------------------
    // HTTP methods
    // ---------------------------------------------------------------------

    @Test
    void getSendsGetWithoutBody() {
        Request request = new Request("/users");
        request.get();

        assertEquals("GET", receivedMethod);
        assertEquals("", receivedBody);
    }

    @Test
    void getTokenSendsGet() {
        Request request = new Request("/token");
        request.getToken();

        assertEquals("GET", receivedMethod);
        assertEquals("/token", receivedPath);
        assertEquals(200, request.getStatus());
    }

    @Test
    void postSendsEntityAsJson() {
        Request request = new Request("/users");
        request.post(Map.of("name", "Ada"));

        assertEquals("POST", receivedMethod);
        assertEquals("{\"name\":\"Ada\"}", receivedBody);
        assertEquals("application/json;charset=UTF-8", receivedHeaders.getFirst("Content-Type"));
    }

    @Test
    void putSendsEntityAsJson() {
        Request request = new Request("/users/1");
        request.put(Map.of("name", "Grace"));

        assertEquals("PUT", receivedMethod);
        assertEquals("/users/1", receivedPath);
        assertEquals("{\"name\":\"Grace\"}", receivedBody);
        assertEquals("application/json;charset=UTF-8", receivedHeaders.getFirst("Content-Type"));
    }

    @Test
    void postSendsStringEntityAsIs() {
        Request request = new Request("/users");
        request.post("{\"name\":\"Ada\"}");

        assertEquals("{\"name\":\"Ada\"}", receivedBody);
    }

    @Test
    void deleteSendsDeleteWithoutBody() {
        Request request = new Request("/users/1");
        request.delete();

        assertEquals("DELETE", receivedMethod);
        assertEquals("/users/1", receivedPath);
        assertEquals("", receivedBody);
    }

    @Test
    void getAndDeleteThrowAfterSendingAnEntity() {
        // Documents current behavior: the entity sent by post/put stays in the
        // underlying builder, so the same Request cannot be reused for
        // methods without body until setTarget is called again.
        Request request = new Request("/users");
        request.post(Map.of("name", "Ada"));

        assertThrows(IllegalStateException.class, request::get);
        assertThrows(IllegalStateException.class, request::delete);

        request.setTarget("/users");
        request.get();
        assertEquals("GET", receivedMethod);
    }

    // ---------------------------------------------------------------------
    // Status
    // ---------------------------------------------------------------------

    @Test
    void getStatusReturnsResponseStatus() {
        respondWith(404, null, null);
        Request request = new Request("/missing");
        request.get();

        assertEquals(404, request.getStatus());
    }

    @Test
    void isErrorIsFalseOnlyForOk() {
        Request request = new Request("/users");
        request.get();

        assertFalse(request.isError());
    }

    @Test
    void isErrorIsTrueForClientAndServerErrors() {
        Request request = new Request("/users");

        respondWith(404, null, null);
        request.get();
        assertTrue(request.isError());

        respondWith(500, null, null);
        request.get();
        assertTrue(request.isError());
    }

    @Test
    void isErrorIsTrueForOtherSuccessStatuses() {
        // Documents current behavior: any status other than 200 is an error,
        // including 201 Created and 204 No Content.
        Request request = new Request("/users");

        respondWith(201, null, null);
        request.post(Map.of("name", "Ada"));
        assertEquals(201, request.getStatus());
        assertTrue(request.isError());

        respondWith(204, null, null);
        Request deleteRequest = new Request("/users/1");
        deleteRequest.delete();
        assertEquals(204, deleteRequest.getStatus());
        assertTrue(deleteRequest.isError());
    }

    // ---------------------------------------------------------------------
    // Error message
    // ---------------------------------------------------------------------

    @Test
    void getErrorIsNullForOk() {
        respondWith(200, "text/plain", "all good");
        Request request = new Request("/users");
        request.get();

        assertNull(request.getError());
    }

    @Test
    void getErrorReadsPlainTextEntity() {
        respondWith(400, "text/plain", "Invalid name");
        Request request = new Request("/users");
        request.get();

        assertEquals("Invalid name", request.getError());
    }

    @Test
    void getErrorExtractsMessageFromHtmlEntity() {
        respondWith(500, "text/html",
                "<html><body><h1>HTTP Status 500</h1><p><b>type</b> Exception report</p>"
                        + "<p><b>message</b> Database is down</p><p><b>description</b> Internal error</p>"
                        + "</body></html>");
        Request request = new Request("/users");
        request.get();

        assertEquals(" Database is down", request.getError());
    }

    @Test
    void getErrorExtractsMessageFromHtmlEntityWithCharset() {
        respondWith(500, "text/html;charset=utf-8", "<p><b>message</b>Database is down</p>");
        Request request = new Request("/users");
        request.get();

        assertEquals("Database is down", request.getError());
    }

    @Test
    void getErrorReadsJsonEntity() {
        respondWith(409, "application/json", "{\"error\":\"Duplicated\"}");
        Request request = new Request("/users");
        request.get();

        assertEquals("{\"error\":\"Duplicated\"}", request.getError());
    }

    @Test
    void getErrorUsesReasonPhraseWithoutEntity() {
        respondWith(404, null, null);
        Request request = new Request("/missing");
        request.get();

        assertEquals("Not Found", request.getError());
    }

    @Test
    void getErrorUsesReasonPhraseForOtherMediaTypes() {
        respondWith(503, "application/xml", "<error>down</error>");
        Request request = new Request("/users");
        request.get();

        assertEquals("Service Unavailable", request.getError());
    }

    @Test
    void getErrorUsesReasonPhraseWhenPlainTextOrJsonDeclareCharset() {
        // Documents current behavior: text/plain and application/json are
        // compared including parameters, so a charset skips the entity.
        Request request = new Request("/users");

        respondWith(400, "text/plain; charset=UTF-8", "Invalid name");
        request.get();
        assertEquals("Bad Request", request.getError());

        respondWith(409, "application/json; charset=UTF-8", "{\"error\":\"Duplicated\"}");
        request.get();
        assertEquals("Conflict", request.getError());
    }

    @Test
    void getErrorThrowsForHtmlEntityWithoutClosingParagraph() {
        // Documents current behavior: the HTML branch expects "</p>" after
        // the message marker.
        respondWith(500, "text/html", "<html><body>Something went really wrong</body></html>");
        Request request = new Request("/users");
        request.get();

        assertThrows(StringIndexOutOfBoundsException.class, request::getError);
    }

    @Test
    void getErrorThrowsForEntityWithoutContentType() {
        // Documents current behavior: an entity without media type is not handled.
        respondWith(500, null, "boom");
        Request request = new Request("/users");
        request.get();

        assertThrows(NullPointerException.class, request::getError);
    }

    // ---------------------------------------------------------------------
    // Entities
    // ---------------------------------------------------------------------

    @Test
    void readEntityWithClass() {
        respondWith(200, "application/json", "{\"name\":\"Ada\"}");
        Request request = new Request("/users/1");
        request.get();

        assertEquals("{\"name\":\"Ada\"}", request.readEntity(String.class));
    }

    @Test
    void readEntityWithClassBindsJson() {
        respondWith(200, "application/json", "{\"name\":\"Ada\"}");
        Request request = new Request("/users/1");
        request.get();

        Object entity = request.readEntity(Map.class);
        assertEquals(Map.of("name", "Ada"), entity);
    }

    @Test
    void readEntityWithGenericType() {
        respondWith(200, "application/json", "[\"Ada\",\"Grace\"]");
        Request request = new Request("/users");
        request.get();

        Object entity = request.readEntity(new GenericType<List<String>>() {
        });
        assertEquals(List.of("Ada", "Grace"), entity);
    }

    @Test
    void readEntityAfterPost() {
        respondWith(200, "application/json", "{\"id\":1}");
        Request request = new Request("/users");
        request.post(Map.of("name", "Ada"));

        assertFalse(request.isError());
        assertEquals("{\"id\":1}", request.readEntity(String.class));
    }

    @Test
    void responseIsReplacedByTheNextCall() {
        Request request = new Request("/users");
        request.get();
        assertEquals(200, request.getStatus());

        respondWith(404, null, null);
        request.get();
        assertEquals(404, request.getStatus());
        assertSame(Boolean.TRUE, request.isError());
    }

}
