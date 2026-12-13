package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSourcePathConsumer;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryClassPath_7_SBTest {

    /**
     * Tests the three distinct execution paths of {@code AbstractLocationConfigSourceLoader#tryClassPath}:
     * <ul>
     *   <li>normal successful loading</li>
     *   <li>IO exception handling (which should be wrapped in a {@code ConfigException})</li>
     *   <li>fallback handling when an {@code IllegalArgumentException} is thrown</li>
     * </ul>
     */
    @Test
    public void testTryClassPath() {
        final URI uri = URI.create("classpath:/test.test");

        /* -------------------------------------------------
         *  1. Successful loading – the overridden consumeAsPaths
         *     calls the consumer which in turn creates a dummy
         *     ConfigSource via getConfigSources(Path, int).
         * ------------------------------------------------- */
        TestLoader successLoader = new TestLoader(Behavior.SUCCESS);
        List<ConfigSource> successResult = successLoader.invokeTryClassPath(uri, 150, null);
        assertEquals("Exactly one ConfigSource should be returned on success", 1, successResult.size());
        assertEquals("dummy", successResult.get(0).getName());
        assertEquals(150, successResult.get(0).getOrdinal());

        /* -------------------------------------------------
         *  2. IOException branch – the method must wrap the
         *     IOException in a ConfigException (runtime exception)
         * ------------------------------------------------- */
        TestLoader ioExceptionLoader = new TestLoader(Behavior.IO_EXCEPTION);
        try {
            ioExceptionLoader.invokeTryClassPath(uri, 150, null);
            fail("Expected a runtime exception caused by IOException");
        } catch (RuntimeException e) {
            // ConfigMessages.msg.failedToLoadResource returns a ConfigException (RuntimeException)
            assertTrue("Exception message should contain the original cause",
                    e.getMessage().contains("simulated"));
        }

        /* -------------------------------------------------
         *  3. IllegalArgumentException branch – the loader should
         *     fall back to unknown‑protocol handling.
         * ------------------------------------------------- */
        TestLoader iaeLoader = new TestLoader(Behavior.ILLEGAL_ARGUMENT);
        List<ConfigSource> fallbackResult = iaeLoader.invokeTryClassPath(uri, 250, null);
        assertEquals("Fallback should produce exactly one ConfigSource", 1, fallbackResult.size());
        assertEquals("fallback", fallbackResult.get(0).getName());
        assertEquals(250, fallbackResult.get(0).getOrdinal());
    }

    /* ----------------------------------------------------------------------
     *  Helper types used by the test
     * ---------------------------------------------------------------------- */

    /** Behaviour that the overridden {@code consumeAsPaths} should exhibit. */
    private enum Behavior {
        SUCCESS,
        IO_EXCEPTION,
        ILLEGAL_ARGUMENT
    }

    /**
     * Minimal concrete subclass of {@link AbstractLocationConfigSourceLoader}
     * that overrides the protected hooks so that we can control the flow
     * of {@code tryClassPath} without touching the file system or the real
     * class‑loader.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        private final Behavior behavior;

        TestLoader(Behavior behavior) {
            this.behavior = behavior;
        }

        /** Expose the protected method for the test. */
        List<ConfigSource> invokeTryClassPath(URI uri, int ordinal, ClassLoader cl) {
            return super.tryClassPath(uri, ordinal, cl);
        }

        /* ------------------------------------------------------------------
         *  AbstractLocationConfigSourceLoader contract implementations
         * ------------------------------------------------------------------ */

        @Override
        protected String getFileExtension() {
            return ".test";
        }

        @Override
        protected List<ConfigSource> getConfigSources(Path path, int ordinal) {
            ConfigSource dummy = new ConfigSource() {
                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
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
                    return Collections.emptySet();
                }
            };
            return Collections.singletonList(dummy);
        }

        @Override
        protected void consumeAsPaths(ClassLoader classLoader, String path,
                                      ConfigSourcePathConsumer consumer) throws IOException {
            switch (behavior) {
                case SUCCESS:
                    // Simulate a successful discovery of a resource.
                    consumer.accept(Paths.get("dummy"));
                    break;
                case IO_EXCEPTION:
                    throw new IOException("simulated");
                case ILLEGAL_ARGUMENT:
                    throw new IllegalArgumentException("simulated");
                default:
                    throw new AssertionError("Unexpected behavior: " + behavior);
            }
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            ConfigSource fallback = new ConfigSource() {
                @Override
                public Map<String, String> getProperties() {
                    return Collections.emptyMap();
                }

                @Override
                public String getValue(String propertyName) {
                    return null;
                }

                @Override
                public String getName() {
                    return "fallback";
                }

                @Override
                public int getOrdinal() {
                    return ordinal;
                }

                @Override
                public Set<String> getPropertyNames() {
                    return Collections.emptySet();
                }
            };
            return Collections.singletonList(fallback);
        }
    }
}
