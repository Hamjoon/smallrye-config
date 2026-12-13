package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryJar_8_SBTest {

    /**
     * A concrete subclass that deliberately makes {@code consumeAsPath} fail so that we can verify
     * the exception handling performed by {@code AbstractLocationConfigSourceLoader#tryJar}.
     */
    static class FailingLoader extends AbstractLocationConfigSourceLoader {

        // expose the protected method for the test
        List<ConfigSource> tryJarPublic(URI uri, int ordinal) {
            return super.tryJar(uri, ordinal);
        }

        @Override
        protected void consumeAsPath(URL url, ConfigSourcePathConsumer consumer) throws Exception {
            // Simulate a failure while trying to read the JAR
            throw new IOException("simulated I/O failure");
        }

        // The abstract methods required by AbstractLocationConfigSourceLoader.
        @Override
        protected String getFileExtension() {
            return "properties";
        }

        @Override
        protected List<ConfigSource> loadConfigSource(URL url, int ordinal) throws IOException {
            // Not used in this test because consumeAsPath always throws.
            return Collections.emptyList();
        }
    }

    @Test
    public void testTryJar() throws Exception {
        // Arrange: a dummy URI (the actual value is irrelevant because the loader never reaches it)
        URI dummyUri = new URI("file:/nonexistent.jar");
        FailingLoader loader = new FailingLoader();

        // Act & Assert: the loader should wrap the IOException in the ConfigException produced by
        // ConfigMessages.msg.failedToLoadResource and propagate it.
        try {
            loader.tryJarPublic(dummyUri, 100);
            fail("Expected an exception to be thrown");
        } catch (RuntimeException e) {
            // The exact type returned by ConfigMessages.msg.failedToLoadResource is a RuntimeException
            // (typically ConfigException). We only need to verify that the message contains the URI.
            assertTrue("Exception message should contain the URI",
                    e.getMessage().contains(dummyUri.toString()));
        }
    }
}
