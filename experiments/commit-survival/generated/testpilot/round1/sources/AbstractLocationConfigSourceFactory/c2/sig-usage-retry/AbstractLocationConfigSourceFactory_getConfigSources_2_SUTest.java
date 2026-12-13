package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URL;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import static org.mockito.Mockito.*;

public class AbstractLocationConfigSourceFactory_getConfigSources_2_SUTest {

    /**
     * Verifies that {@link AbstractLocationConfigSourceFactory#getConfigSources(ConfigSourceContext)}
     * correctly reads the location property, splits it, delegates to the concrete
     * {@code toConfigSources(String)} implementation and returns the combined
     * {@link ConfigSource}s.
     */
    @Test
    public void testGetConfigSources() {
        // ----- arrange -------------------------------------------------------
        // Mock the ConfigSourceContext and the ConfigValue it returns
        ConfigSourceContext context = mock(ConfigSourceContext.class);
        ConfigValue configValue = mock(ConfigValue.class);
        when(context.getValue("my.locations")).thenReturn(configValue);
        // Simulate a property value containing two locations, separated by a comma
        when(configValue.getValue()).thenReturn("locA , locB");

        // Create a concrete factory that simply creates a ConfigSource whose name
        // equals the location string it receives.
        TestFactory factory = new TestFactory("my.locations", 250);

        // ----- act -----------------------------------------------------------
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // ----- assert ---------------------------------------------------------
        // Convert the Iterable to a List for easier assertions
        List<ConfigSource> sources = new ArrayList<>();
        result.forEach(sources::add);

        assertThat("Two ConfigSources must be produced", sources, iterableWithSize(2));
        // Verify that the names of the produced ConfigSources match the locations
        assertThat(sources, containsInAnyOrder(
                hasProperty("name", equalTo("locA")),
                hasProperty("name", equalTo("locB"))
        ));

        // Ensure the factory asked the context for the correct property name
        verify(context).getValue("my.locations");
        // No other interactions should have happened
        verifyNoMoreInteractions(context, configValue);
    }

    /**
     * Minimal concrete implementation of {@link AbstractLocationConfigSourceFactory}
     * used solely for the unit‑test. It creates a {@link SimpleConfigSource}
     * whose {@code getName()} returns the supplied location string.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        TestFactory(String propertyName, int defaultOrdinal) {
            super(); // the current superclass has a no‑arg constructor
            // initialise the private fields of the superclass via reflection
            try {
                java.lang.reflect.Field nameField = AbstractLocationConfigSourceFactory.class
                        .getDeclaredField("propertyName");
                nameField.setAccessible(true);
                nameField.set(this, propertyName);

                java.lang.reflect.Field ordField = AbstractLocationConfigSourceFactory.class
                        .getDeclaredField("defaultOrdinal");
                ordField.setAccessible(true);
                ordField.set(this, defaultOrdinal);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }

        @Override
        protected Iterable<ConfigSource> toConfigSources(String location) {
            // In a real factory this would read a file/URL etc.; here we just
            // return a dummy ConfigSource whose name is the location string.
            return Collections.singletonList(new SimpleConfigSource(location, getDefaultOrdinal()));
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // This method is not exercised by the test, but must be provided.
            // Return a dummy ConfigSource that uses the URL string as its name.
            return new SimpleConfigSource(url.toString(), ordinal);
        }

        // Helper to expose the default ordinal to the inner ConfigSource
        private int getDefaultOrdinal() {
            try {
                java.lang.reflect.Field f = AbstractLocationConfigSourceFactory.class
                        .getDeclaredField("defaultOrdinal");
                f.setAccessible(true);
                return (int) f.get(this);
            } catch (Exception e) {
                throw new IllegalStateException(e);
            }
        }
    }

    /**
     * Very small {@link ConfigSource} implementation used by the test factory.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String key) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
        }
    }
}
