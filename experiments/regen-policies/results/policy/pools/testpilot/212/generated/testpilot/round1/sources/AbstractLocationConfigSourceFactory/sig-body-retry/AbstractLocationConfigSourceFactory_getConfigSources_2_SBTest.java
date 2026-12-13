package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Collections;

/**
 * Tests for {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 */
public class AbstractLocationConfigSourceFactory_getConfigSources_2_SBTest {

    /**
     * A concrete factory that records the arguments passed to {@code loadConfigSources}
     * and returns an empty list (the actual ConfigSources are irrelevant for this test).
     */
    static class TestFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected Iterable<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // Return an empty list – the test only cares about the arguments.
            return Collections.emptyList();
        }
    }

    @Test
    public void testGetConfigSources() {
        // -----------------------------------------------------------------
        // Arrange – common mocks
        // -----------------------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        Mockito.when(context.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(configValue);

        TestFactory factory = new TestFactory();

        // -----------------------------------------------------------------
        // 1) When the configuration value is null → empty iterable
        // -----------------------------------------------------------------
        Mockito.when(configValue.getValue()).thenReturn(null);
        // ordinal is irrelevant when value is null, but we stub it anyway
        Mockito.when(configValue.getConfigSourceOrdinal()).thenReturn(0);

        Iterable<ConfigSource> resultWhenNull = factory.getConfigSources(context);
        assertThat("Result should be empty when the config value is null",
                resultWhenNull, Matchers.iterableWithSize(0));

        // -----------------------------------------------------------------
        // 2) When a non‑null value is supplied → loadConfigSources is invoked
        // -----------------------------------------------------------------
        // Reset captured fields
        factory.capturedLocations = null;
        factory.capturedOrdinal = -1;

        // Simulate a comma‑separated list of locations and a specific ordinal
        Mockito.when(configValue.getValue()).thenReturn("locA,locB,locC");
        Mockito.when(configValue.getConfigSourceOrdinal()).thenReturn(123);

        Iterable<ConfigSource> resultWhenPresent = factory.getConfigSources(context);
        // The overridden loadConfigSources returns an empty list, so we expect it as well
        assertThat("Result should be the list returned by loadConfigSources (empty here)",
                resultWhenPresent, Matchers.iterableWithSize(0));

        // Verify that loadConfigSources received the correctly split locations
        assertNotNull("Captured locations must not be null", factory.capturedLocations);
        assertEquals("Three locations should have been parsed", 3, factory.capturedLocations.length);
        assertArrayEquals("Locations must be split correctly",
                new String[] { "locA", "locB", "locC" }, factory.capturedLocations);

        // Verify that the ordinal was propagated correctly
        assertEquals("Ordinal should be propagated to loadConfigSources", 123, factory.capturedOrdinal);
    }
}
