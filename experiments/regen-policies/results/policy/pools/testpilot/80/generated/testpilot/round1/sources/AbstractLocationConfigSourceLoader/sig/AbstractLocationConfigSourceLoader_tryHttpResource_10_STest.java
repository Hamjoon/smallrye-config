package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryHttpResource_10_STest {

    /**
     * Verifies that {@code tryHttpResource(URI,int)} correctly reads a HTTP resource,
     * creates a {@link ConfigSource} from its content and respects the supplied ordinal.
     */
    @Test
    public void testTryHttpResource() throws Exception {
        // -----------------------------------------------------------------
        // 1. Spin up a tiny HTTP server that serves a simple properties payload
        // -----------------------------------------------------------------
        HttpServer server = HttpServer.create(new InetSocketAddress(0), 0);
        server.createContext("/test.properties", (HttpExchange exchange) -> {
            String payload = "my.key=hello\nanother.key=world";
            byte[] bytes = payload.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "text/plain; charset=UTF-8");
            exchange.sendResponseHeaders(200, bytes.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(bytes);
            }
        });
        server.start();
        int port = server.getAddress().getPort();

        // -----------------------------------------------------------------
        // 2. Build the URI that points to the server's endpoint
        // -----------------------------------------------------------------
        URI uri = new URI("http://localhost:" + port + "/test.properties");
        int expectedOrdinal = 123;

        // -----------------------------------------------------------------
        // 3. Create a minimal concrete loader – only the file‑extension method
        //    is required for the abstract class.
        // -----------------------------------------------------------------
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected String getFileExtension() {
                // The loader only cares that the extension matches; the actual value
                // is irrelevant for the HTTP path.
                return "properties";
            }
        };

        // -----------------------------------------------------------------
        // 4. Invoke the method under test
        // -----------------------------------------------------------------
        List<ConfigSource> sources = loader.tryHttpResource(uri, expectedOrdinal);

        // -----------------------------------------------------------------
        // 5. Verify the result
        // -----------------------------------------------------------------
        assertNotNull("Resulting list must not be null", sources);
        assertEquals("Exactly one ConfigSource should be created", 1, sources.size());

        ConfigSource cs = sources.get(0);
        assertEquals("Ordinal must be the one supplied to the method", expectedOrdinal, cs.getOrdinal());
        assertEquals("Property value must be read from the HTTP payload", "hello", cs.getValue("my.key"));
        assertEquals("Second property must also be present", "world", cs.getValue("another.key"));

        // -----------------------------------------------------------------
        // 6. Clean up the HTTP server
        // -----------------------------------------------------------------
        server.stop(0);
    }
}
