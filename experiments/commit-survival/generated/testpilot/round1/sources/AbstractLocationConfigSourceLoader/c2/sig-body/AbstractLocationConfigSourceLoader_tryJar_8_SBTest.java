package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

public class AbstractLocationConfigSourceLoader_tryJar_8_SBTest {

    @Test
    public void testTryJar() throws Exception {
        // -------------------------------------------------
        // 1) Successful execution – consumeAsPath does nothing,
        //    therefore the returned list must be empty.
        // -------------------------------------------------
        AbstractLocationConfigSourceLoader successfulLoader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected URL toURL(URI uri) throws Exception {
                // any URL works – the method under test never inspects it
                return new URL("file:/tmp");
            }

            @Override
            protected void consumeAsPath(URL url, ConfigSourcePathConsumer consumer) throws Exception {
                // Simulate a “no‑config‑source‑found” situation.
                // The consumer is deliberately left untouched.
            }
        };

        URI dummyUri = new URI("file:/tmp");
        List<ConfigSource> successResult = successfulLoader.tryJar(dummyUri, 100);
        assertNotNull("Result list must not be null", successResult);
        assertTrue("Result list must be empty when no ConfigSource is added", successResult.isEmpty());

        // -------------------------------------------------
        // 2) Failure execution – consumeAsPath throws an exception,
        //    the method must wrap it with ConfigMessages.msg.failedToLoadResource.
        // -------------------------------------------------
        AbstractLocationConfigSourceLoader failingLoader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected URL toURL(URI uri) throws Exception {
                return new URL("file:/tmp");
            }

            @Override
            protected void consumeAsPath(URL url, ConfigSourcePathConsumer consumer) throws Exception {
                throw new IOException("simulated I/O failure");
            }
        };

        try {
            failingLoader.tryJar(dummyUri, 200);
            fail("Expected an exception to be thrown when consumeAsPath fails");
        } catch (Exception e) {
            // The exact exception type is defined by ConfigMessages.msg.failedToLoadResource;
            // we only assert that the message contains the URI string, proving the wrapper was used.
            assertThat(e.getMessage(), containsString(dummyUri.toString()));
        }
    }
}
