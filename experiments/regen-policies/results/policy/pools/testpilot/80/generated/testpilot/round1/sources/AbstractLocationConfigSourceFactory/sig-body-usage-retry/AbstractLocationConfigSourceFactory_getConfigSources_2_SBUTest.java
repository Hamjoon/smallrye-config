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
import java.util.Collection;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactory_getConfigSources_2_SBUTest {

    @Test
    public void testGetConfigSources() {
        // -------------------------------------------------
        // Mock the ConfigSourceContext and the ConfigValue it returns
        // -------------------------------------------------
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        // The constant is package‑private in the production code, so we use its literal value here
        Mockito.when(context.getValue("smallrye.config.locations"))
               .thenReturn(configValue);

        // -------------------------------------------------
        // Scenario 1 – a non‑null location string should be split,
        // the ordinal should be passed through, and the result of
        // loadConfigSources should be returned unchanged.
        // -------------------------------------------------
        Mockito.when(configValue.getValue()).thenReturn("locA,locB");
        Mockito.when(configValue.getConfigSourceOrdinal()).thenReturn(250);

        ConfigSource dummySource = Mockito.mock(ConfigSource.class);
        List<ConfigSource> expectedSources = Collections.singletonList(dummySource);

        AbstractLocationConfigSourceFactory factory = new AbstractLocationConfigSourceFactory() {
            @Override
            protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
                // Verify that the locations have been split correctly and the ordinal is forwarded
                assertArrayEquals(new String[]{"locA", "locB"}, locations);
                assertEquals(250, ordinal);
                return expectedSources;
            }

            // The abstract superclass also requires this method; a simple stub is sufficient for the test
            @Override
            protected ConfigSource loadConfigSource(URL url, int ordinal) {
                return null;
            }
        };

        List<ConfigSource> actualSources = factory.getConfigSources(context);
        assertSame("The iterable returned by getConfigSources should be the one from loadConfigSources",
                expectedSources, actualSources);

        // -------------------------------------------------
        // Scenario 2 – a null value should result in an empty list
        // -------------------------------------------------
        Mockito.when(configValue.getValue()).thenReturn(null);
        List<ConfigSource> emptyResult = factory.getConfigSources(context);
        assertTrue("When the config value is null the result must be empty",
                ((Collection<?>) emptyResult).isEmpty());
    }
}
