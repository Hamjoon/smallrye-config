package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.hamcrest.Matchers;
import org.eclipse.microprofile.config.spi.ConfigSource;

import java.net.URI;
import java.net.URL;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryJar_8_SBTest {

    /**
     * Concrete subclass that forces {@code toURL} to throw a known exception so we can verify the
     * error‑handling behaviour of {@code tryJar}.  No need to touch {@code consumeAsPath} – the
     * exception will be thrown before it is ever called.
     */
    static class TestLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected URL toURL(URI uri) throws Exception {
            // Simulate a failure while converting the URI to a URL.
            throw new IllegalStateException("simulated failure");
        }

        /** Expose the protected {@code tryJar} for the test. */
        public List<ConfigSource> invokeTryJar(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }
    }

    @Test
    public void testTryJar() throws Exception {
        TestLoader loader = new TestLoader();
        URI uri = new URI("file:/nonexistent.jar");
        int ordinal = 123;

        try {
            loader.invokeTryJar(uri, ordinal);
            fail("Expected an exception to be thrown by tryJar");
        } catch (RuntimeException e) {
            // The method should wrap the original exception with a ConfigMessages exception.
            assertNotNull("Exception message must not be null", e.getMessage());
            assertThat("Exception message should contain the URI string",
                    e.getMessage(), Matchers.containsString(uri.toString()));

            // The cause must be the IllegalStateException we threw in toURL.
            assertNotNull("Cause must be present", e.getCause());
            assertTrue("Cause should be IllegalStateException",
                    e.getCause() instanceof IllegalStateException);
            assertEquals("simulated failure", e.getCause().getMessage());

            // Verify that the exception type originates from ConfigMessages.
            // (ConfigMessages.msg.failedToLoadResource returns a RuntimeException subclass.)
            assertTrue("Exception should be the one produced by ConfigMessages",
                    e.getClass().getName().contains("ConfigMessages"));
        }
    }
}
