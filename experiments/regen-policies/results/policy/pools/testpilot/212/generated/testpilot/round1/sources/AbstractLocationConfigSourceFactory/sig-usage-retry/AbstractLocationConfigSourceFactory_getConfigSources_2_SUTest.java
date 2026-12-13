package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactory_getConfigSources_2_SUTest {

    /**
     * Concrete implementation of {@link AbstractLocationConfigSourceFactory} used only for testing.
     * It exposes the location property name {@code test.locations} and creates a simple mock
     * {@link ConfigSource} whose {@code getName()} returns a string derived from the URL.
     */
    static class TestLocationFactory extends AbstractLocationConfigSourceFactory {
        @Override
        protected String getLocationPropertyName() {
            return "test.locations";
        }

        /**
         * The abstract method defined in {@link AbstractLocationConfigSourceFactory}'s superclass
         * {@link io.smallrye.config.AbstractLocationConfigSourceLoader} must be implemented.
         * For the purpose of this test we ignore the supplied {@code ordinal} and always return
         * a mock {@link ConfigSource} with a deterministic name and ordinal.
         */
        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            ConfigSource mock = Mockito.mock(ConfigSource.class);
            Mockito.when(mock.getName()).thenReturn("source-" + url);
            // Use the supplied ordinal (or any fixed value) – the test expects 100
            Mockito.when(mock.getOrdinal()).thenReturn(100);
            return mock;
        }
    }

    @Test
    public void testGetConfigSources() {
        // ----- arrange ---------------------------------------------------------
        // Mock the ConfigValue that will be returned from the context
        ConfigValue configValue = Mockito.mock(ConfigValue.class);
        // Two valid file URLs separated by a comma
        String locationString = "file:/tmp/one.properties,file:/tmp/two.properties";
        Mockito.when(configValue.getValue()).thenReturn(locationString);

        // Mock the ConfigSourceContext to return the above ConfigValue for the expected key
        ConfigSourceContext context = Mockito.mock(ConfigSourceContext.class);
        Mockito.when(context.getValue("test.locations")).thenReturn(configValue);

        // Instantiate the concrete factory under test
        TestLocationFactory factory = new TestLocationFactory();

        // ----- act -------------------------------------------------------------
        Iterable<ConfigSource> iterable = factory.getConfigSources(context);
        List<ConfigSource> sources = new ArrayList<>();
        iterable.forEach(sources::add);

        // ----- assert ----------------------------------------------------------
        assertEquals("Exactly two ConfigSource instances should be produced", 2, sources.size());

        // Verify that each ConfigSource has the expected name derived from its URL
        assertEquals("source-file:/tmp/one.properties", sources.get(0).getName());
        assertEquals("source-file:/tmp/two.properties", sources.get(1).getName());

        // Ensure the ordinal returned by the mock is the one we set (100)
        assertEquals(100, sources.get(0).getOrdinal());
        assertEquals(100, sources.get(1).getOrdinal());

        // Verify interaction with the context – getValue should be called exactly once
        Mockito.verify(context, Mockito.times(1)).getValue("test.locations");
        // Verify that the ConfigValue's getValue() method was consulted
        Mockito.verify(configValue, Mockito.times(1)).getValue();
    }
}
