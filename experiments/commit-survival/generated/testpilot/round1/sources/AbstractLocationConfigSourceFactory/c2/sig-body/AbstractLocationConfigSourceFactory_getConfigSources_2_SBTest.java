package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

/**
 * Tests for {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 */
public class AbstractLocationConfigSourceFactory_getConfigSources_2_SBTest {

    /**
     * A concrete factory that records the arguments passed to {@code loadConfigSources}
     * and returns a predictable {@link ConfigSource} list.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;
        final ConfigSource dummySource = Mockito.mock(ConfigSource.class);

        @Override
        protected Iterable<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // Return a single dummy ConfigSource so the caller can see something non‑empty.
            List<ConfigSource> list = new ArrayList<>();
            list.add(dummySource);
            return list;
        }
    }

    @Test
    public void testGetConfigSources() {
        // --------------------------------------------------------------------
        // 1. When the configuration value is null we must get an empty iterable.
        // --------------------------------------------------------------------
        ConfigSourceContext ctxNull = Mockito.mock(ConfigSourceContext.class);
        ConfigValue cvNull = Mockito.mock(ConfigValue.class);
        Mockito.when(ctxNull.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(cvNull);
        Mockito.when(cvNull.getValue()).thenReturn(null); // simulate missing locations

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> resultNull = factory.getConfigSources(ctxNull);
        assertThat("Result should be empty when locations value is null", resultNull, is(emptyIterable()));

        // --------------------------------------------------------------------
        // 2. When a non‑null value is supplied we must receive the locations
        //    converted to a String[] and the ordinal passed through.
        // --------------------------------------------------------------------
        ConfigSourceContext ctxNonNull = Mockito.mock(ConfigSourceContext.class);
        ConfigValue cvNonNull = Mockito.mock(ConfigValue.class);
        Mockito.when(ctxNonNull.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(cvNonNull);
        // Provide a comma‑separated list – the built‑in array converter splits on commas.
        Mockito.when(cvNonNull.getValue()).thenReturn("locA, locB");
        Mockito.when(cvNonNull.getConfigSourceOrdinal()).thenReturn(123);

        // Re‑use the same factory instance to keep the test simple.
        Iterable<ConfigSource> resultNonNull = factory.getConfigSources(ctxNonNull);

        // Verify that loadConfigSources was invoked with the expected arguments.
        assertArrayEquals("Locations should be split and trimmed", new String[] { "locA", "locB" },
                          factory.capturedLocations);
        assertEquals("Ordinal should be forwarded from ConfigValue", 123, factory.capturedOrdinal);

        // Verify that the returned iterable contains the dummy ConfigSource we supplied.
        List<ConfigSource> asList = new ArrayList<>();
        resultNonNull.forEach(asList::add);
        assertThat("Result should contain exactly the dummy ConfigSource", asList,
                   contains(factory.dummySource));
    }
}
