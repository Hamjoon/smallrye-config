package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceLoader;
import io.smallrye.config.ConfigSource;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;
import org.hamcrest.Matchers;

import java.net.URL;
import java.util.Collections;
import java.util.Enumeration;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code loadConfigSources(String, int, ClassLoader)} method of
 * {@link AbstractLocationConfigSourceLoader}.
 */
public class AbstractLocationConfigSourceLoader_loadConfigSources_3_STest {

    @Test
    public void testLoadConfigSources() throws Exception {
        // ----- Arrange -------------------------------------------------------
        // Mock a ClassLoader that will return a single URL for the given location.
        ClassLoader mockClassLoader = Mockito.mock(ClassLoader.class);
        URL dummyUrl = new URL("file:/dummy.properties");
        Enumeration<URL> resources = Collections.enumeration(Collections.singletonList(dummyUrl));
        Mockito.when(mockClassLoader.getResources("my-location")).thenReturn(resources);

        // Create a concrete loader that implements the abstract getConfigSource method.
        AbstractLocationConfigSourceLoader loader = new AbstractLocationConfigSourceLoader() {
            @Override
            protected ConfigSource getConfigSource(URL url, int ordinal) {
                // Very small ConfigSource implementation that records the ordinal.
                return new ConfigSource() {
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
                        return "test-source-" + ordinal;
                    }

                    @Override
                    public int getOrdinal() {
                        return ordinal;
                    }
                };
            }
        };

        // ----- Act -----------------------------------------------------------
        List<ConfigSource> result = loader.loadConfigSources("my-location", 777, mockClassLoader);

        // ----- Assert ---------------------------------------------------------
        // Exactly one ConfigSource should be returned.
        assertThat(result, Matchers.hasSize(1));

        ConfigSource cs = result.get(0);
        // The ConfigSource should expose the ordinal we passed.
        assertEquals(777, cs.getOrdinal());
        // The name should reflect the ordinal (as defined in the anonymous implementation).
        assertEquals("test-source-777", cs.getName());
    }
}
