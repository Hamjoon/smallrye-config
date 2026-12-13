package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.Converters;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 */
public class AbstractLocationConfigSourceFactory_getConfigSources_2_SBUTest {

    /**
     * Verifies that:
     * <ul>
     *   <li>When the configuration value is {@code null} the factory returns an empty iterable.</li>
     *   <li>When the configuration value is a comma‑separated list the factory delegates to
     *       {@code loadConfigSources} with the correctly converted array and the ordinal supplied by the
     *       {@link ConfigValue}.</li>
     * </ul>
     */
    @Test
    public void testGetConfigSources() {
        // -----------------------------------------------------------------
        // Arrange – a concrete subclass that records the arguments passed to
        // loadConfigSources and returns a dummy ConfigSource.
        // -----------------------------------------------------------------
        class TestFactory extends AbstractLocationConfigSourceFactory {
            List<String> capturedLocations = Collections.emptyList();
            int capturedOrdinal = -1;

            @Override
            protected Iterable<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
                capturedLocations = Arrays.asList(locations);
                capturedOrdinal = ordinal;
                // Return a single mock ConfigSource so the caller can see a non‑empty result.
                ConfigSource dummy = Mockito.mock(ConfigSource.class);
                return Collections.singletonList(dummy);
            }
        }

        TestFactory factory = new TestFactory();

        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigValue configValue = Mockito.mock(ConfigValue.class);

        // -----------------------------------------------------------------
        // Scenario 1 – the configuration value is null → empty result.
        // -----------------------------------------------------------------
        Mockito.when(configValue.getValue()).thenReturn(null);
        Mockito.when(context.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(configValue);

        Iterable<ConfigSource> resultWhenNull = factory.getConfigSources(context);
        assertThat("Result should be empty when the config value is null",
                resultWhenNull, Matchers.iterableWithSize(0));

        // -----------------------------------------------------------------
        // Scenario 2 – a non‑null, comma‑separated value.
        // -----------------------------------------------------------------
        Mockito.reset(configValue, context);
        Mockito.when(configValue.getValue()).thenReturn("locA,locB");
        Mockito.when(configValue.getConfigSourceOrdinal()).thenReturn(250);
        Mockito.when(context.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(configValue);

        Iterable<ConfigSource> resultWhenPresent = factory.getConfigSources(context);
        assertThat("Result should contain the dummy ConfigSource",
                resultWhenPresent, Matchers.iterableWithSize(1));

        // Verify that the conversion produced the expected array.
        assertEquals("The locations passed to loadConfigSources are incorrect",
                Arrays.asList("locA", "locB"), factory.capturedLocations);
        // Verify that the ordinal from ConfigValue is forwarded.
        assertEquals("The ordinal passed to loadConfigSources is incorrect",
                250, factory.capturedOrdinal);
    }
}
