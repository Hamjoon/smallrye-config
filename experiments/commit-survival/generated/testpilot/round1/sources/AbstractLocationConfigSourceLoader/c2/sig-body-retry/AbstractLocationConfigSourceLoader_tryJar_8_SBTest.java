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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests the {@code tryJar} implementation of {@link AbstractLocationConfigSourceLoader}.
 *
 * <p>The original test tried to override {@code consumeAsPath}, but the
 * {@code ConfigSourcePathConsumer} type used in that method is {@code private}
 * inside {@code AbstractLocationConfigSourceLoader}, making it impossible to
 * reference from a subclass.  The fix is to avoid overriding that method
 * altogether – it already has a concrete implementation – and only provide an
 * implementation for the single abstract method {@code loadConfigSource}.
 *
 * <p>Two scenarios are exercised:
 *
 * <ul>
 *   <li>When {@code loadConfigSource} never returns a {@link ConfigSource},
 *       {@code tryJar} must return an empty list.</li>
 *   <li>When {@code loadConfigSource} throws an exception, {@code tryJar}
 *       must wrap it using {@link ConfigMessages#msg.failedToLoadResource}.</li>
 * </ul>
 */
public class AbstractLocationConfigSourceLoader_tryJar_8_SBTest {

    /**
     * Loader that never produces a {@link ConfigSource}.  The default
     * {@code consumeAsPath} implementation will invoke the supplied consumer
     * zero times, so the result list stays empty.
     */
    private static final class SuccessfulLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected URL toURL(URI uri) throws Exception {
            // Any URL works – the method under test never inspects it.
            return new URL("file:/tmp");
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int priority) throws IOException {
            // Simulate “no config source found”.
            return null;
        }
    }

    /**
     * Loader that deliberately fails while loading a config source.  The
     * exception thrown from {@code loadConfigSource} is caught by {@code tryJar}
     * and wrapped.
     */
    private static final class FailingLoader extends AbstractLocationConfigSourceLoader {
        @Override
        protected URL toURL(URI uri) throws Exception {
            return new URL("file:/tmp");
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int priority) throws IOException {
            throw new IOException("simulated I/O failure");
        }
    }

    @Test
    public void testTryJar() throws Exception {
        URI dummyUri = new URI("file:/tmp");

        // -------------------------------------------------
        // 1) Successful execution – no ConfigSource is added,
        //    therefore the returned list must be empty.
        // -------------------------------------------------
        AbstractLocationConfigSourceLoader successfulLoader = new SuccessfulLoader();
        List<ConfigSource> successResult = successfulLoader.tryJar(dummyUri, 100);
        assertNotNull("Result list must not be null", successResult);
        assertTrue("Result list must be empty when no ConfigSource is added", successResult.isEmpty());

        // -------------------------------------------------
        // 2) Failure execution – loadConfigSource throws an exception,
        //    the method must wrap it with ConfigMessages.msg.failedToLoadResource.
        // -------------------------------------------------
        AbstractLocationConfigSourceLoader failingLoader = new FailingLoader();

        try {
            failingLoader.tryJar(dummyUri, 200);
            fail("Expected an exception to be thrown when loadConfigSource fails");
        } catch (Exception e) {
            // The wrapper message must contain the URI, proving that the
            // ConfigMessages.msg.failedToLoadResource was used.
            assertThat(e.getMessage(), containsString(dummyUri.toString()));
        }
    }
}
