package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Tests the default implementation of {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}.
 * The test provides a concrete anonymous subclass that supplies two synthetic locations and creates
 * mock {@link ConfigSource} instances for them. The returned {@link Iterable} is then verified for size,
 * order and the properties of the created config sources.
 */
public class AbstractLocationConfigSourceFactory_getConfigSources_2_STest {

    @Test
    public void testGetConfigSources() {
        // Mock the context – the default implementation does not use it for this test
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);

        // Concrete factory that defines two locations and creates mock ConfigSource objects
        AbstractLocationConfigSourceFactory factory = new AbstractLocationConfigSourceFactory() {
            @Override
            protected Iterable<String> getLocations(ConfigSourceContext ctx) {
                // Two dummy locations
                return Arrays.asList("a.properties", "b.properties");
            }

            @Override
            protected ConfigSource createConfigSource(String location, int ordinal) {
                // Create a mock ConfigSource that reports its name and ordinal
                ConfigSource cs = Mockito.mock(ConfigSource.class);
                Mockito.when(cs.getName()).thenReturn("source-" + location);
                Mockito.when(cs.getOrdinal()).thenReturn(ordinal);
                return cs;
            }

            @Override
            protected int getOrdinal() {
                // All created sources will have this ordinal
                return 100;
            }
        };

        // Invoke the method under test
        Iterable<ConfigSource> iterable = factory.getConfigSources(context);

        // Materialise the iterable for easier assertions
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // Verify that both locations resulted in a ConfigSource
        assertEquals("Two config sources should be returned", 2, sources.size());

        // Verify ordering and properties of the created ConfigSource objects
        assertThat(sources.get(0).getName(), Matchers.is("source-a.properties"));
        assertThat(sources.get(1).getName(), Matchers.is("source-b.properties"));
        assertThat(sources.get(0).getOrdinal(), Matchers.is(100));
        assertThat(sources.get(1).getOrdinal(), Matchers.is(100));
    }
}
