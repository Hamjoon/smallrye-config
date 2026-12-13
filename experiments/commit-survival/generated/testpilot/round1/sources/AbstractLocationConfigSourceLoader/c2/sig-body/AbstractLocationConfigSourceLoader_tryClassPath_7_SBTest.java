package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URI;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceLoader_tryClassPath_7_SBTest {

    /**
     * A minimal {@link ConfigSource} implementation used for the test.
     */
    private static final class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Concrete subclass exposing the protected {@code tryClassPath} method and
     * overriding the two hook methods used by it so that we can control the flow.
     */
    private static final class TestLoader extends AbstractLocationConfigSourceLoader {

        private final RuntimeException toThrow;
        private final List<ConfigSource> fallbackSources;

        TestLoader(RuntimeException toThrow, List<ConfigSource> fallbackSources) {
            this.toThrow = toThrow;
            this.fallbackSources = fallbackSources;
        }

        @Override
        protected void consumeAsPaths(ClassLoader classLoader, String path,
                                     ConfigSourcePathConsumer consumer) {
            // Simulate the failure mode required for the test.
            if (toThrow != null) {
                if (toThrow instanceof IOException) {
                    throw new RuntimeException(toThrow); // wrapped as unchecked for simplicity
                }
                if (toThrow instanceof IllegalArgumentException) {
                    throw (IllegalArgumentException) toThrow;
                }
            }
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            // Return the pre‑configured fallback list.
            return fallbackSources;
        }

        // The abstract methods required by AbstractLocationConfigSourceLoader that are not
        // relevant for this test can be left with dummy implementations.
        @Override
        protected String getFileExtension() {
            return "";
        }

        @Override
        protected List<ConfigSource> getConfigSources(URI uri, int ordinal, ClassLoader classLoader) {
            return Collections.emptyList();
        }
    }

    @Test
    public void testTryClassPath() {
        // Arrange: a URI that would normally be processed, an ordinal and a fallback source.
        URI uri = URI.create("classpath:/nonexistent.properties");
        int ordinal = 123;
        ConfigSource fallback = new DummyConfigSource("fallback-source", ordinal);
        TestLoader loader = new TestLoader(new IllegalArgumentException("bad protocol"), Collections.singletonList(fallback));

        // Act: invoke the protected method via the concrete subclass.
        List<ConfigSource> result = loader.tryClassPath(uri, ordinal, null);

        // Assert: the fallback list should be returned unchanged.
        assertNotNull("Result must not be null", result);
        assertEquals("Exactly one ConfigSource should be present", 1, result.size());
        ConfigSource cs = result.get(0);
        assertEquals("Fallback ConfigSource name must match", "fallback-source", cs.getName());
        assertEquals("Fallback ConfigSource ordinal must match", ordinal, cs.getOrdinal());
    }
}
