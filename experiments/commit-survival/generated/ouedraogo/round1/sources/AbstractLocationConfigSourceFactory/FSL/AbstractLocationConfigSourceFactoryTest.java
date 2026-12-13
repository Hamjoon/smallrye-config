package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.net.URI;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactoryTest {

    /** Simple {@link ConfigValue} implementation used only for the tests. */
    private static final class SimpleConfigValue implements ConfigValue {
        private final String value;
        private final int ordinal;

        SimpleConfigValue(String value, int ordinal) {
            this.value = value;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String getConfigSourceName() {
            return "test-source";
        }

        @Override
        public int getConfigSourceOrdinal() {
            return ordinal;
        }

        @Override
        public String toString() {
            return "SimpleConfigValue[value=" + value + ", ordinal=" + ordinal + "]";
        }
    }

    /** Simple {@link ConfigSourceContext} implementation used only for the tests. */
    private static final class SimpleConfigSourceContext implements ConfigSourceContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        SimpleConfigSourceContext put(String name, ConfigValue value) {
            values.put(name, value);
            return this;
        }

        @Override
        public ConfigValue getValue(String name) {
            return values.getOrDefault(name, new SimpleConfigValue(null, 0));
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }

        // default methods from the interface are fine – we do not need to override them for these tests
    }

    /** Minimal {@link ConfigSource} implementation – just enough for assertions. */
    private static final class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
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
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String toString() {
            return "DummyConfigSource[name=" + name + ", ordinal=" + ordinal + "]";
        }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} used only for testing.
     * It records the arguments with which {@code loadConfigSources(String[],int)} is invoked
     * and returns a predictable {@link ConfigSource} list.
     */
    private static final class TestFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            // not used in these tests
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // not used in these tests – throw to make failures obvious
            throw new UnsupportedOperationException("loadConfigSource should not be called in these tests");
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // capture the parameters for later verification
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // return a deterministic list so the test can assert on the result
            return Collections.singletonList(new DummyConfigSource("test-source", ordinal));
        }
    }

    @Test
    public void whenNoLocationConfigured_thenEmptyIterableReturned() {
        // Arrange – a context that does **not** contain SMALLRYE_CONFIG_LOCATIONS
        SimpleConfigSourceContext context = new SimpleConfigSourceContext();

        TestFactory factory = new TestFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Assert – the iterable must be empty and no delegation to loadConfigSources must have happened
        assertNotNull("Result must never be null", result);
        assertFalse("Result should be empty when the property is absent", result.iterator().hasNext());
        assertNull("No locations should have been captured", factory.capturedLocations);
    }

    @Test
    public void whenSingleLocationConfigured_thenDelegatesCorrectly() {
        // Arrange – a context with a single, well‑formed location string
        String location = "file:/tmp/config.properties";
        int ordinal = 200;
        SimpleConfigSourceContext context = new SimpleConfigSourceContext()
                .put(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS,
                        new SimpleConfigValue(location, ordinal));

        TestFactory factory = new TestFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Assert – the factory must have delegated to loadConfigSources with the exact values
        assertNotNull(factory.capturedLocations);
        assertArrayEquals("The location array must contain exactly the supplied string",
                new String[]{location}, factory.capturedLocations);
        assertEquals("Ordinal must be forwarded unchanged", ordinal, factory.capturedOrdinal);

        // The returned iterable must be the list produced by the overridden method
        List<ConfigSource> expected = Collections.singletonList(new DummyConfigSource("test-source", ordinal));
        assertThat(result, is(expected));
    }

    @Test
    public void whenMultipleCommaSeparatedLocationsConfigured_thenArrayIsParsedCorrectly() {
        // Arrange – a comma‑separated string with surrounding whitespace
        String rawValue = "  uri1 ,uri2,   uri3  ";
        int ordinal = 42;
        SimpleConfigSourceContext context = new SimpleConfigSourceContext()
                .put(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS,
                        new SimpleConfigValue(rawValue, ordinal));

        TestFactory factory = new TestFactory();

        // Act
        factory.getConfigSources(context);

        // Assert – the converter used inside the class splits on commas and trims whitespace.
        // The exact behaviour of `newArrayConverter` is that it splits on commas and trims each element.
        // We therefore expect three entries without surrounding blanks.
        assertNotNull("Captured locations must not be null", factory.capturedLocations);
        assertEquals("Three locations must have been parsed", 3, factory.capturedLocations.length);
        assertArrayEquals("Locations must be trimmed and ordered",
                new String[]{"uri1", "uri2", "uri3"},
                factory.capturedLocations);
        assertEquals("Ordinal must be propagated", ordinal, factory.capturedOrdinal);
    }

    @Test
    public void whenLocationValueIsNull_thenEmptyIterableReturned() {
        // Arrange – the property exists but its value is explicitly null
        SimpleConfigSourceContext context = new SimpleConfigSourceContext()
                .put(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS,
                        new SimpleConfigValue(null, 0));

        TestFactory factory = new TestFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Assert
        assertNotNull(result);
        assertFalse("Result should be empty when the property value is null", result.iterator().hasNext());
        assertNull("No locations should have been captured", factory.capturedLocations);
    }
}
