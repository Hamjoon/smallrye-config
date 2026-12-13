package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;

public class AbstractLocationConfigSourceFactoryTest {

    /**
     * Minimal {@link ConfigSource} implementation – the test only needs an object instance,
     * the actual contract methods are never invoked.
     */
    private static class DummyConfigSource implements ConfigSource {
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
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getValue(String propertyName, String defaultValue) {
            return defaultValue;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /**
     * Simple {@link ConfigValue} implementation used by the tests.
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
     * Simple {@link ConfigSourceContext} implementation that always returns the
     * {@link ConfigValue} supplied at construction time.
     */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue configValue;

        SimpleConfigSourceContext(ConfigValue configValue) {
            this.configValue = configValue;
        }

        @Override
        public ConfigValue getValue(String name) {
            // The only property we care about in the tests is SMALLRYE_CONFIG_LOCATIONS.
            // Returning the stored value regardless of the requested name keeps the stub simple.
            return configValue;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        @Override
        public List<String> getProfiles() {
            return Collections.emptyList();
        }

        @Override
        public List<ConfigSource> getConfigSources() {
            return Collections.emptyList();
        }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} used for testing.
     * It records the arguments passed to {@code loadConfigSources(String[] locations, int ordinal)}
     * and returns a predefined list of {@link ConfigSource} objects.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        private String[] receivedLocations;
        private int receivedOrdinal;
        private final List<ConfigSource> sourcesToReturn;

        TestFactory(List<ConfigSource> sourcesToReturn) {
            this.sourcesToReturn = sourcesToReturn;
        }

        @Override
        protected String[] getFileExtensions() {
            // Not used in the tests – return an empty array.
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Not used in the tests – return a dummy source.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Capture the parameters for verification and return the stub list.
            this.receivedLocations = locations;
            this.receivedOrdinal = ordinal;
            return sourcesToReturn;
        }

        String[] getReceivedLocations() {
            return receivedLocations;
        }

        int getReceivedOrdinal() {
            return receivedOrdinal;
        }
    }

    @Test
    public void failOnMissingFileShouldAlwaysReturnTrue() {
        TestFactory factory = new TestFactory(Collections.emptyList());
        assertTrue("failOnMissingFile() must return true as per contract", factory.failOnMissingFile());
    }

    @Test
    public void getConfigSourcesReturnsEmptyWhenConfigValueIsNull() {
        // ConfigValue#getValue() == null triggers the early‑exit path.
        ConfigValue nullValue = new SimpleConfigValue(null, 100);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(nullValue);

        TestFactory factory = new TestFactory(Collections.singletonList(new DummyConfigSource("shouldNeverBeUsed", 0)));
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // The factory should short‑circuit and return an empty iterable.
        List<ConfigSource> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertTrue("Result should be empty when configuration property is missing", resultList.isEmpty());

        // Ensure that the overridden loadConfigSources was never invoked.
        assertNull("loadConfigSources should not have been called", factory.getReceivedLocations());
    }

    @Test
    public void getConfigSourcesDelegatesToLoadConfigSourcesWithCorrectParameters() {
        // Prepare a comma‑separated list that the Converters utility will split.
        String locations = "file:/tmp/config1.properties,classpath:/config2.yaml";
        int expectedOrdinal = 250;
        ConfigValue value = new SimpleConfigValue(locations, expectedOrdinal);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);

        // Prepare a known list of ConfigSource objects that the overridden method will return.
        List<ConfigSource> expectedSources = Arrays.asList(
                new DummyConfigSource("source1", 1),
                new DummyConfigSource("source2", 2)
        );

        TestFactory factory = new TestFactory(expectedSources);
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify that the result is exactly the list we supplied.
        List<ConfigSource> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertEquals("Returned ConfigSource list size should match stubbed list", expectedSources.size(), resultList.size());
        assertEquals("Returned ConfigSource list content should match stubbed list", expectedSources, resultList);

        // Verify that the factory received the correctly split locations.
        String[] received = factory.getReceivedLocations();
        assertNotNull("loadConfigSources should have been called with a non‑null locations array", received);
        assertArrayEquals("Locations array should be split on commas and trimmed",
                new String[]{"file:/tmp/config1.properties", "classpath:/config2.yaml"},
                received);

        // Verify that the ordinal from ConfigValue is passed through unchanged.
        assertEquals("Ordinal should be propagated from ConfigValue to loadConfigSources",
                expectedOrdinal, factory.getReceivedOrdinal());
    }

    @Test
    public void getConfigSourcesHandlesEmptyStringGracefully() {
        // An empty string should be converted to an empty array; the factory must still call loadConfigSources.
        ConfigValue value = new SimpleConfigValue("", 300);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);

        List<ConfigSource> dummyResult = Collections.singletonList(new DummyConfigSource("empty", 0));
        TestFactory factory = new TestFactory(dummyResult);

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        List<ConfigSource> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertEquals("Result should contain the dummy list supplied by the overridden method", dummyResult, resultList);

        // The locations array should be empty (length == 0) – this is the contract of the converter for an empty string.
        String[] received = factory.getReceivedLocations();
        assertNotNull("Received locations array must not be null", received);
        assertEquals("Received locations array should be empty for an empty configuration value", 0, received.length);
        assertEquals("Ordinal must still be propagated", 300, factory.getReceivedOrdinal());
    }
}
