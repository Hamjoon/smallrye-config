package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactoryTest {

    /** Simple {@link ConfigSource} implementation used in the tests. */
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
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }
    }

    /** Minimal {@link ConfigValue} implementation – only the methods used by the factory are required. */
    private static class TestConfigValue implements ConfigValue {
        private final String value;
        private final int ordinal;

        TestConfigValue(String value, int ordinal) {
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
        public boolean isDefaultValue() {
            return false;
        }

        @Override
        public ConfigSource getConfigSource() {
            return null;
        }

        @Override
        public String toString() {
            return "TestConfigValue[value=" + value + ",ordinal=" + ordinal + "]";
        }
    }

    /** Minimal {@link ConfigSourceContext} implementation – returns the {@link ConfigValue} supplied at construction. */
    private static class TestConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue configValue;

        TestConfigSourceContext(ConfigValue configValue) {
            this.configValue = configValue;
        }

        @Override
        public ConfigValue getValue(String name) {
            // The factory always asks for SMALLRYE_CONFIG_LOCATIONS, ignore the name argument.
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
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that records the arguments
     * passed to {@code loadConfigSources(String[] locations, int ordinal)} and returns a predictable list.
     */
    private static class TestLocationConfigSourceFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            // Not used by the tests – return an empty array.
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used by the tests – return a dummy source.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Capture arguments for verification and return a list containing one dummy source per location.
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            List<ConfigSource> result = new ArrayList<>();
            for (String loc : locations) {
                result.add(new DummyConfigSource("source-for-" + loc, ordinal));
            }
            return result;
        }

        // expose the protected method for testing
        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    @Test
    public void testFailOnMissingFile_isTrue() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        assertTrue("failOnMissingFile should return true", factory.isFailOnMissingFile());
    }

    @Test
    public void testGetConfigSources_NoConfigValue_returnsEmpty() {
        // ConfigValue with a null value simulates the property not being present.
        ConfigValue value = new TestConfigValue(null, 100);
        ConfigSourceContext context = new TestConfigSourceContext(value);

        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        assertNotNull("Result should never be null", sources);
        assertThat("When no location is configured an empty iterable is expected",
                sources, is(emptyIterable()));
        assertNull("loadConfigSources should not have been called",
                factory.capturedLocations);
    }

    @Test
    public void testGetConfigSources_SingleLocation_isPassedCorrectly() {
        String location = "file:/tmp/config.properties";
        int ordinal = 200;
        ConfigValue value = new TestConfigValue(location, ordinal);
        ConfigSourceContext context = new TestConfigSourceContext(value);

        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        // Verify that the loader received the correct arguments
        assertArrayEquals("Single location should be passed as a one‑element array",
                new String[] { location }, factory.capturedLocations);
        assertEquals("Ordinal should be forwarded unchanged", ordinal, factory.capturedOrdinal);

        // Verify the returned iterable contains the dummy source created by the overridden method
        List<ConfigSource> sourceList = toList(sources);
        assertThat(sourceList, hasSize(1));
        assertThat(sourceList.get(0).getName(), is("source-for-" + location));
        assertThat(sourceList.get(0).getOrdinal(), is(ordinal));
    }

    @Test
    public void testGetConfigSources_MultipleLocations_areAllProcessed() {
        String locations = "file:/a.properties,classpath:/b.properties,jar:file:/c.jar!/config.properties";
        int ordinal = 300;
        ConfigValue value = new TestConfigValue(locations, ordinal);
        ConfigSourceContext context = new TestConfigSourceContext(value);

        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        // Expected split – the converter used by the factory splits on commas.
        String[] expectedArray = new String[] {
                "file:/a.properties",
                "classpath:/b.properties",
                "jar:file:/c.jar!/config.properties"
        };
        assertArrayEquals("All locations must be passed to loadConfigSources in order",
                expectedArray, factory.capturedLocations);
        assertEquals("Ordinal must be forwarded", ordinal, factory.capturedOrdinal);

        // The overridden loadConfigSources returns one dummy source per location.
        List<ConfigSource> sourceList = toList(sources);
        assertThat(sourceList, hasSize(expectedArray.length));
        for (int i = 0; i < expectedArray.length; i++) {
            assertThat(sourceList.get(i).getName(), is("source-for-" + expectedArray[i]));
            assertThat(sourceList.get(i).getOrdinal(), is(ordinal));
        }
    }

    @Test
    public void testGetConfigSources_EmptyString_isTreatedAsEmptyArray() {
        // An empty string should be converted to an empty array by the String[] converter.
        ConfigValue value = new TestConfigValue("", 400);
        ConfigSourceContext context = new TestConfigSourceContext(value);

        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(context);

        // The converter returns a zero‑length array → loadConfigSources receives an empty array.
        assertNotNull(factory.capturedLocations);
        assertEquals("Empty string should result in zero locations", 0, factory.capturedLocations.length);
        assertEquals("Ordinal should still be forwarded", 400, factory.capturedOrdinal);

        // Since loadConfigSources returns an empty list for an empty array, the result is empty.
        assertThat(toList(sources), is(empty()));
    }

    /** Helper to convert an {@link Iterable} to a {@link List} for easier assertions. */
    private static <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        for (T t : iterable) {
            list.add(t);
        }
        return list;
    }
}
