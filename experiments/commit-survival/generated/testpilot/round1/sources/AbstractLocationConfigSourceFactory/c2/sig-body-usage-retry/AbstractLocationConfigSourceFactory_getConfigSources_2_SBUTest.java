package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.hasSize;

/**
 * Tests {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 */
public class AbstractLocationConfigSourceFactory_getConfigSources_2_SBUTest {

    /**
     * Concrete implementation that records the arguments passed to {@code loadConfigSources}
     * and returns a deterministic {@link ConfigSource} collection.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // Return a single dummy ConfigSource so the caller can receive a non‑empty iterable.
            ConfigSource dummy = Mockito.mock(ConfigSource.class);
            return Collections.singletonList(dummy);
        }

        // AbstractLocationConfigSourceLoader (the superclass of AbstractLocationConfigSourceFactory)
        // also declares this abstract method, so we provide a trivial implementation.
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not needed for this test – return null.
            return null;
        }
    }

    @Test
    public void testGetConfigSources() {
        // ----- arrange -------------------------------------------------------
        // Mock a ConfigValue that contains a comma‑separated list of locations
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(configValue.getValue()).thenReturn("loc1,loc2");
        Mockito.when(configValue.getConfigSourceOrdinal()).thenReturn(42);

        // Mock the ConfigSourceContext to return the above ConfigValue for the expected key
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        // The constant is defined in the factory as "smallrye.config.locations"
        Mockito.when(context.getValue("smallrye.config.locations"))
               .thenReturn(configValue);

        TestFactory factory = new TestFactory();

        // ----- act -----------------------------------------------------------
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // ----- assert --------------------------------------------------------
        // Result must be the iterable returned by our overridden loadConfigSources
        assertNotNull("Resulting iterable must not be null", result);
        List<ConfigSource> resultList = StreamSupport.stream(result.spliterator(), false)
                                                     .collect(Collectors.toList());
        assertThat("Resulting list should contain exactly one ConfigSource", resultList, hasSize(1));

        // Verify that loadConfigSources received the correctly split locations and ordinal
        assertArrayEquals("Locations should be split on commas",
                          new String[]{"loc1", "loc2"},
                          factory.capturedLocations);
        assertEquals("Ordinal should be propagated from ConfigValue", 42, factory.capturedOrdinal);
    }
}
