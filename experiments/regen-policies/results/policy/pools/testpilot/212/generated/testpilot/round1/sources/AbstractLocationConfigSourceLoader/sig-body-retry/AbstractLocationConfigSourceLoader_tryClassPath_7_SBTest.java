package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.net.URI;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link AbstractLocationConfigSourceLoader#tryClassPath(URI, int, ClassLoader)}.
 */
public class AbstractLocationConfigSourceLoader_tryClassPath_7_SBTest {

    /**
     * Simple {@link ConfigSource} implementation used for the fallback test.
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
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }
    }

    /**
     * Concrete loader that overrides the two protected hooks used by {@code tryClassPath}.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {

        private final boolean triggerIllegalArgument;
        private final List<ConfigSource> fallbackResult = new ArrayList<>();

        TestLoader(boolean triggerIllegalArgument) {
            this.triggerIllegalArgument = triggerIllegalArgument;
            // prepare a dummy config source that the fallback will return
            fallbackResult.add(new DummyConfigSource("fallback-source", 123));
        }

        @Override
        protected void consumeAsPaths(ClassLoader classLoader, String path,
                                      ConfigSourceClassPathConsumer consumer) throws java.io.IOException {
            if (triggerIllegalArgument) {
                // Simulate the situation where the URI uses an unknown protocol
                throw new IllegalArgumentException("unsupported protocol");
            }
            // Normal case – do nothing, leaving the supplied list empty.
        }

        @Override
        protected List<ConfigSource> fallbackToUnknownProtocol(URI uri, int ordinal, ClassLoader classLoader) {
            // Return the prepared dummy list so the test can verify the fallback path.
            return fallbackResult;
        }
    }

    @Test
    public void testTryClassPath() throws Exception {
        // ---------- Normal path – no exception, empty result ----------
        TestLoader normalLoader = new TestLoader(false);
        URI goodUri = new URI("classpath:/some/resource.properties");
        List<ConfigSource> normalResult = normalLoader.tryClassPath(goodUri, 200, null);
        assertThat("Result should be empty when consumeAsPaths does nothing", normalResult, Matchers.empty());

        // ---------- IllegalArgumentException path – fallback is used ----------
        TestLoader badLoader = new TestLoader(true);
        URI badUri = new URI("classpath:/bad/resource.properties");
        List<ConfigSource> fallbackResult = badLoader.tryClassPath(badUri, 300, null);
        assertThat("Fallback should be invoked and return a non‑empty list", fallbackResult,
                Matchers.not(Matchers.empty()));
        assertEquals("Exactly one ConfigSource should be returned by the fallback", 1, fallbackResult.size());
        ConfigSource cs = fallbackResult.get(0);
        assertEquals("fallback-source", cs.getName());
        assertEquals(123, cs.getOrdinal());
    }
}
