package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 */
public class AbstractLocationConfigSourceFactory_getConfigSources_2_SBUTest {

    @Test
    public void testGetConfigSources() {
        /* -------------------------------------------------
         *  1. When the configuration value is missing we must
         *     obtain an empty iterable and never call
         *     loadConfigSources().
         * ------------------------------------------------- */
        ConfigSourceContext emptyContext = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(emptyContext.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(null);

        AbstractLocationConfigSourceFactory emptyFactory = new AbstractLocationConfigSourceFactory() {
            @Override
            protected Iterable<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
                fail("loadConfigSources must not be invoked when the config value is absent");
                return null; // unreachable
            }
        };

        Iterable<ConfigSource> emptyResult = emptyFactory.getConfigSources(emptyContext);
        assertNotNull(emptyResult);
        assertFalse("Result should be empty when no config value is present", emptyResult.iterator().hasNext());

        /* -------------------------------------------------
         *  2. When a value is present we expect the factory to
         *     convert it to a String[] and forward it together
         *     with the ordinal to loadConfigSources().
         * ------------------------------------------------- */
        ConfigSourceContext ctx = Mockito.mock(ConfigSourceContext.class);
        ConfigValue cv = Mockito.mock(ConfigValue.class);
        Mockito.when(cv.getValue()).thenReturn("foo,bar");
        Mockito.when(cv.getConfigSourceOrdinal()).thenReturn(250);
        Mockito.when(ctx.getValue(AbstractLocationConfigSourceFactory.SMALLRYE_CONFIG_LOCATIONS))
               .thenReturn(cv);

        ConfigSource mockSource = Mockito.mock(ConfigSource.class);
        List<ConfigSource> expected = Collections.singletonList(mockSource);

        AbstractLocationConfigSourceFactory factory = new AbstractLocationConfigSourceFactory() {
            @Override
            protected Iterable<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
                // Verify that the conversion produced the expected array
                assertArrayEquals(new String[]{"foo", "bar"}, locations);
                // Verify that the ordinal from ConfigValue is propagated
                assertEquals(250, ordinal);
                // Return a deterministic iterable for the test
                return expected;
            }
        };

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertNotNull(result);
        // The returned iterable must contain exactly the mock source we supplied
        assertThat(result, containsInAnyOrder(mockSource));
    }
}
