package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import static org.junit.Assert.*;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#tryHttpResource(URI, int)}.
 */
public class AbstractLocationConfigSourceLoader_tryHttpResource_10_STest {

    /**
     * A minimal {@link ConfigSource} implementation used by the test loader.
     */
    private static final class DummyConfigSource implements ConfigSource {
        private final Map<String, String> props;
        private final int ordinal;

        DummyConfigSource(Map<String, String> props, int ordinal) {
            this.props = props;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return "dummy";
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    /**
     * Concrete loader exposing the protected {@code tryHttpResource} method.
     */
    private static final class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            try (InputStream is = url.openStream()) {
                Properties p = new Properties();
                p.load(is);
                Map<String, String> map = new HashMap<>();
                for (String name : p.stringPropertyNames()) {
                    map.put(name, p.getProperty(name));
                }
                return new DummyConfigSource(map, ordinal);
            }
        }
    }

    @Test
    public void testTryHttpResource() throws Exception {
        // -----------------------------------------------------------------
        // Set up an embedded HTTP server with two endpoints:
        //   /ok        -> 200 with a simple properties payload
        //   /notfound  -> 404 with no payload
        // -----------------------------------------------------------------
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/ok", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                String body = "myKey=myValue\nanotherKey=anotherValue";
                exchange.getResponseHeaders().add("Content-Type", "text/plain");
                exchange.sendResponseHeaders(200, body.getBytes().length);
                exchange.getResponseBody().write(body.getBytes());
                exchange.close();
            }
        });
        server.createContext("/notfound", new HttpHandler() {
            @Override
            public void handle(HttpExchange exchange) throws IOException {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
            }
        });
        server.start();

        try {
            int port = server.getAddress().getPort();
            URI okUri = new URI("http://localhost:" + port + "/ok");
            URI notFoundUri = new URI("http://localhost:" + port + "/notfound");

            TestLoader loader = new TestLoader();

            // -------------------------------------------------------------
            // 1. Successful HTTP 200 – expect a single ConfigSource with the
            //    properties we sent.
            // -------------------------------------------------------------
            List<ConfigSource> okSources = loader.tryHttpResource(okUri, 123);
            assertNotNull("Result list must not be null", okSources);
            assertEquals("Exactly one ConfigSource should be returned for 200 response", 1, okSources.size());

            ConfigSource cs = okSources.get(0);
            assertEquals("Ordinal must be propagated", 123, cs.getOrdinal());
            assertEquals("myValue", cs.getValue("myKey"));
            assertEquals("anotherValue", cs.getValue("anotherKey"));

            // -------------------------------------------------------------
            // 2. HTTP 404 – expect an empty list.
            // -------------------------------------------------------------
            List<ConfigSource> notFoundSources = loader.tryHttpResource(notFoundUri, 456);
            assertNotNull("Result list must not be null for 404 response", notFoundSources);
            assertTrue("Result list must be empty for non‑200 response", notFoundSources.isEmpty());

        } finally {
            server.stop(0);
        }
    }
}
