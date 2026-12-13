package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.*;
import java.lang.reflect.Method;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Tests the protected {@code loadConfigSources(String[],int)} method of
 * {@link AbstractLocationConfigSourceLoader}. The test verifies that the
 * two‑argument overload correctly delegates to the three‑argument overload that
 * receives the context {@link ClassLoader}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_4_SBTest {

    /**
     * Simple {@link ConfigSource} implementation used by the test loader.
     */
    private static class DummyConfigSource implements ConfigSource {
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
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    /**
     * Concrete subclass that overrides the three‑argument {@code loadConfigSources}
     * method so we can observe the delegation performed by the two‑argument method.
     */
    private static class TestLoader extends AbstractLocationConfigSourceLoader {
        List<ConfigSource> capturedSources = null;
        ClassLoader capturedClassLoader = null;

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal, ClassLoader classLoader) {
            // Record the arguments for later verification
            this.capturedClassLoader = classLoader;
            this.capturedSources = new ArrayList<>();
            for (String loc : locations) {
                this.capturedSources.add(new DummyConfigSource(loc, ordinal));
            }
            return this.capturedSources;
        }
    }

    @Test
    public void testLoadConfigSources() throws Exception {
        // Arrange
        TestLoader loader = new TestLoader();
        String[] locations = new String[] { "location1.properties", "location2.yaml" };
        int ordinal = 150;

        // Use reflection to invoke the protected two‑argument method
        Method method = AbstractLocationConfigSourceLoader.class
                .getDeclaredMethod("loadConfigSources", String[].class, int.class);
        method.setAccessible(true);

        // Act
        @SuppressWarnings("unchecked")
        List<ConfigSource> result = (List<ConfigSource>) method.invoke(loader, locations, ordinal);

        // Assert that the result is exactly the list produced by the overridden three‑arg method
        assertNotNull("Result must not be null", result);
        assertEquals("Result size must match number of locations", locations.length, result.size());

        // Verify each DummyConfigSource contains the expected data
        for (int i = 0; i < locations.length; i++) {
            ConfigSource cs = result.get(i);
            assertEquals("ConfigSource name must match location", locations[i], cs.getName());
            assertEquals("ConfigSource ordinal must match supplied ordinal", ordinal, cs.getOrdinal());
        }

        // Verify that the three‑argument overload was called with a non‑null ClassLoader
        assertNotNull("Captured ClassLoader must not be null", loader.capturedClassLoader);
        // The captured sources list should be the same instance returned by the method
        assertSame("Returned list must be the same instance created by the overload",
                loader.capturedSources, result);
    }
}
