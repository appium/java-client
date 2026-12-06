/*
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * See the NOTICE file distributed with this work for additional
 * information regarding copyright ownership.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package io.appium.java_client.testkit;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * An HTTP server that answers the Appium commands with canned JSON and records what it received.
 * The session id is {@code s1}; a command without a canned response gets {@code {"value":null}}.
 */
public final class StubAppiumServer implements AutoCloseable {
    private static final Gson GSON = new Gson();

    private final HttpServer server;
    private final Map<String, String> responses = new HashMap<>();
    private final List<String> requests = new ArrayList<>();
    private final List<Map<String, Object>> bodies = new ArrayList<>();

    /**
     * Starts the server on a free local port.
     *
     * @param platformName the platform that the session reports in its capabilities
     */
    public StubAppiumServer(String platformName) {
        responses.put("POST /session", "{\"value\":{\"sessionId\":\"s1\",\"capabilities\":{\"platformName\":"
                + GSON.toJson(platformName) + "}}}");
        try {
            server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        server.createContext("/", this::handle);
        server.start();
    }

    /**
     * Sets the response of a command.
     *
     * @param request the HTTP method and the path, e.g. {@code GET /session/s1/contexts}
     * @param json the whole response body
     * @return this server
     */
    public synchronized StubAppiumServer respond(String request, String json) {
        responses.put(request, json);
        return this;
    }

    /**
     * Returns the address to connect a driver to.
     *
     * @return the base URL of the server
     */
    public URL url() {
        try {
            return URI.create("http://127.0.0.1:" + server.getAddress().getPort()).toURL();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /**
     * Returns the last request.
     *
     * @return the HTTP method and the path, e.g. {@code POST /session/s1/context}
     */
    public synchronized String lastRequest() {
        return requests.get(requests.size() - 1);
    }

    /**
     * Returns the JSON body of the last request.
     *
     * @return the parsed body, empty if the request had none
     */
    public synchronized Map<String, Object> lastBody() {
        return bodies.get(bodies.size() - 1);
    }

    /**
     * Returns all requests in the order they were received.
     *
     * @return a copy of the list
     */
    public synchronized List<String> requests() {
        return new ArrayList<>(requests);
    }

    /**
     * Returns the JSON bodies of all requests, in the same order as {@link #requests()}.
     *
     * @return a copy of the list, an empty map for a request without a body
     */
    public synchronized List<Map<String, Object>> bodies() {
        return new ArrayList<>(bodies);
    }

    @Override
    public void close() {
        server.stop(0);
    }

    private synchronized void handle(HttpExchange exchange) throws IOException {
        var key = exchange.getRequestMethod() + " " + exchange.getRequestURI().getPath();
        var body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        requests.add(key);
        Map<String, Object> parsed = null;
        int status = 200;
        String json = responses.getOrDefault(key, "{\"value\":null}");
        try {
            parsed = body.isEmpty() ? null : GSON.<Map<String, Object>>fromJson(body, Map.class);
        } catch (JsonParseException e) {
            status = 500;
            json = "{\"value\":{\"error\":\"unknown error\",\"message\":" + GSON.toJson("The body of " + key
                    + " is not a JSON object: " + body) + "}}";
        }
        bodies.add(parsed == null ? Map.of() : parsed);
        var bytes = json.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
        exchange.close();
    }
}
