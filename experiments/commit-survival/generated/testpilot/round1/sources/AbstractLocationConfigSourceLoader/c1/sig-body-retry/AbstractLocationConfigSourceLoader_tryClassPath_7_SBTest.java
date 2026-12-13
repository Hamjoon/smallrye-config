package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.file.Path;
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
         *  1. Successful loading – the custom ClassLoader returns a
         *     dummy URL which is turned into a Path and passed to
         *     getConfigSources(Path, int). The dummy ConfigSource
         *     created by the loader is returned.
         * ------------------------------------------------- */
        TestLoader loader = new TestLoader();
        List<ConfigSource> successResult = loader.invokeTryClassPath(uri, 150, new SuccessClassLoader());
        assertEquals("Exactly one ConfigSource should be returned on success", 1, successResult.size());
        assertEquals("dummy", successResult.get(0).getName());
        assertEquals(150, successResult.get(0).getOrdinal());

        /* -------------------------------------------------
         *  2. IOException branch – the method must wrap the
         *     IOException in a ConfigException (runtime exception)
         * ------------------------------------------------- */
        try {
            loader.invokeTryClassPath(uri, 150, new IOExceptionClassLoader());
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
        List<ConfigSource> fallbackResult = loader.invokeTryClassPath(uri, 250, new IAEClassLoader());
        assertEquals("Fallback should produce exactly one ConfigSource", 1, fallbackResult.size());
        assertEquals("fallback", fallbackResult.get(0).getName());
        assertEquals(250, fallbackResult.get(0).getOrdinal());
    }

    /* ----------------------------------------------------------------------
     *  Helper types used by the test
     * ---------------------------------------------------------------------- */

    /**
     * Minimal concrete subclass of {@link AbstractLocationConfigSourceLoader}
     * that provides the required abstract implementations.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        /** Expose the protected method for the test. */
        List<ConfigSource> invokeTryClassPath(URI uri, int ordinal, ClassLoader cl) {
            return super.tryClassPath(uri, ordinal, cl);
        }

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

    /**
     * ClassLoader that simulates a successful resource discovery.
     */
    private static class SuccessClassLoader extends ClassLoader {
        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            // Return a single file URL; the loader does not actually read the file.
            return Collections.enumeration(Collections.singletonList(new URL("file:/dummy")));
        }
    }

    /**
     * ClassLoader that throws an {@link IOException} when resources are requested.
     */
    private static class IOExceptionClassLoader extends ClassLoader {
        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw new IOException("simulated");
        }
    }

    /**
     * ClassLoader that throws an {@link IllegalArgumentException} when resources are requested.
     */
    private static class IAEClassLoader extends ClassLoader {
        @Override
        public Enumeration<URL> getResources(String name) throws IOException {
            throw new IllegalArgumentException("simulated");
        }
    }
}
