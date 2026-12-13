package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.Converters;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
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
     * Concrete factory that records the arguments passed to {@code loadConfigSources}
     * and returns a deterministic {@link ConfigSource} list.
     */
    static class TestFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;
        ConfigSource returnedSource = Mockito.mock(ConfigSource.class);

        @Override
        protected Iterable<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // Return a simple list containing the mocked ConfigSource
            return Collections.singletonList(returnedSource);
        }
    }

    @Test
    public void testGetConfigSources() {
        // Mock the ConfigSourceContext and the ConfigValue it returns
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        ConfigValue configValue = Mockito.mock(ConfigValue.class);

        // The factory looks up the constant key defined in the abstract class
        Mockito.when(context.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(configValue);
        // Provide a comma‑separated list of locations and an explicit ordinal
        Mockito.when(configValue.getValue()).thenReturn("loc1,loc2");
        Mockito.when(configValue.getConfigSourceOrdinal()).thenReturn(123);

        // Instantiate the concrete test factory
        TestFactory factory = new TestFactory();

        // Invoke the method under test
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Verify that the returned iterable contains exactly the mocked ConfigSource
        List<ConfigSource> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertThat("Result should contain exactly one ConfigSource", resultList, hasSize(1));
        assertSame("Returned ConfigSource should be the one supplied by loadConfigSources",
                   factory.returnedSource, resultList.get(0));

        // Verify that loadConfigSources received the correctly split locations
        assertArrayEquals("Locations should be split on commas", new String[]{"loc1", "loc2"},
                          factory.capturedLocations);

        // Verify that the ordinal was propagated correctly
        assertEquals("Ordinal should be forwarded unchanged", 123, factory.capturedOrdinal);
    }
}
