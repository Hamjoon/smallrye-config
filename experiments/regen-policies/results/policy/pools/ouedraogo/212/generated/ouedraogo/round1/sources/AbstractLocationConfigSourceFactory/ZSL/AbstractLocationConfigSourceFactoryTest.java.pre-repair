package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactoryTest {

    /**
     * Minimal {@link ConfigValue} implementation used only for the tests.
     */
    private static class SimpleConfigValue implements ConfigValue {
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
        public String getRawValue() {
            return value;
        }

        @Override
        public int getConfigSourceOrdinal() {
            return ordinal;
        }

        @Override
        public ConfigSource getConfigSource() {
            return null;
        }
    }

    /**
     * Minimal {@link ConfigSourceContext} implementation that returns a single {@link ConfigValue}
     * for the name {@link SmallRyeConfig#SMALLRYE_CONFIG_LOCATIONS}.
     */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue configValue;

        SimpleConfigSourceContext(ConfigValue configValue) {
            this.configValue = configValue;
        }

        @Override
        public ConfigValue getValue(String name) {
            if (SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS.equals(name)) {
                return configValue;
            }
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Dummy {@link ConfigSource} used to verify that the factory returns the expected objects.
     */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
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
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that
     * records the arguments passed to {@code loadConfigSources(String[] locations, int ordinal)}
     * and returns a deterministic list of {@link ConfigSource}s.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used in these tests.
            return null;
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the parameters for verification.
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;

            // Return a list containing a single dummy ConfigSource.
            List<ConfigSource> list = new ArrayList<>();
            list.add(new DummyConfigSource("test-source", ordinal));
            return list;
        }
    }

    @Test
    public void testFailOnMissingFileIsTrue() {
        TestFactory factory = new TestFactory();
        assertTrue("failOnMissingFile should return true", factory.failOnMissingFile());
    }

    @Test
    public void testGetConfigSourcesWhenValueIsNullReturnsEmpty() {
        // ConfigValue with a null string value.
        ConfigValue nullValue = new SimpleConfigValue(null, 100);
        ConfigSourceContext context = new SimpleConfigSourceContext(nullValue);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // The result must be empty.
        assertNotNull(result);
        assertFalse("Iterable should be empty when config value is null", result.iterator().hasNext());
    }

    @Test
    public void testGetConfigSourcesParsesLocationsAndPassesOrdinal() {
        // Provide a comma‑separated list of locations.
        String locations = "classpath:/config1.properties, file:/tmp/config2.yaml";
        int expectedOrdinal = 250;

        ConfigValue value = new SimpleConfigValue(locations, expectedOrdinal);
        ConfigSourceContext context = new SimpleConfigSourceContext(value);

        TestFactory factory = new TestFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Verify that the overridden loadConfigSources was invoked with the correct parameters.
        assertNotNull("Captured locations must not be null", factory.capturedLocations);
        assertEquals("Two locations should be parsed", 2, factory.capturedLocations.length);
        // The converter used by the factory trims whitespace, so we compare the raw strings after trimming.
        assertThat(factory.capturedLocations, arrayContaining("classpath:/config1.properties", "file:/tmp/config2.yaml"));
        assertEquals("Ordinal should be passed through", expectedOrdinal, factory.capturedOrdinal);

        // Verify that the returned iterable contains the dummy ConfigSource we supplied.
        assertNotNull("Resulting iterable must not be null", result);
        Iterator<ConfigSource> it = result.iterator();
        assertTrue("Result should contain at least one ConfigSource", it.hasNext());
        ConfigSource cs = it.next();
        assertEquals("test-source", cs.getName());
        assertEquals(expectedOrdinal, cs.getOrdinal());
        assertFalse("No more ConfigSources should be present", it.hasNext());
    }
}
