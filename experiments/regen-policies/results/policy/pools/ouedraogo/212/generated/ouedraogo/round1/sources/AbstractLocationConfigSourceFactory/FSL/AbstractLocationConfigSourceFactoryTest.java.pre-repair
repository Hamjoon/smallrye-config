package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.net.URL;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.OptionalInt;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

/**
 * Tests for {@link AbstractLocationConfigSourceFactory}.
 *
 * The tests use a concrete subclass that overrides the abstract methods
 * and the protected {@code loadConfigSources(String[],int)} method so that
 * we can verify the interaction without touching the real file‑system or class‑path.
 */
public class AbstractLocationConfigSourceFactoryTest {

    /**
     * Minimal {@link ConfigValue} implementation required for the tests.
     */
    private static class TestConfigValue implements ConfigValue {
        private final String name;
        private final String value;
        private final int ordinal;

        TestConfigValue(String name, String value, int ordinal) {
            this.name = name;
            this.value = value;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public String getSourceName() {
            return "test-source";
        }

        @Override
        public int getSourceOrdinal() {
            return ordinal;
        }

        @Override
        public int getConfigSourceOrdinal() {
            return ordinal;
        }
    }

    /**
     * Minimal {@link ConfigSourceContext} implementation required for the tests.
     */
    private static class TestConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue configValue;

        TestConfigSourceContext(ConfigValue configValue) {
            this.configValue = configValue;
        }

        @Override
        public ConfigValue getValue(String name) {
            // Only the SMALLRYE_CONFIG_LOCATIONS name is used by the factory.
            if (SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS.equals(name)) {
                return configValue;
            }
            return null;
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
     * Very small {@link ConfigSource} implementation used to verify that the
     * factory returns the objects we expect.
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
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} used for testing.
     *
     * It records the arguments received by {@code loadConfigSources(String[],int)}
     * and returns a deterministic {@link ConfigSource} list.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            // Not used in the overridden loadConfigSources.
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not used in the overridden loadConfigSources.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the arguments for verification.
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;

            // Produce a simple list containing one DummyConfigSource per location.
            List<ConfigSource> list = new ArrayList<>();
            for (String loc : locations) {
                list.add(new DummyConfigSource("source-for-" + loc, ordinal));
            }
            return list;
        }
    }

    /** Verify that {@code failOnMissingFile()} always returns {@code true}. */
    @Test
    public void testFailOnMissingFile() {
        TestFactory factory = new TestFactory();
        assertTrue("failOnMissingFile should be true", factory.failOnMissingFile());
    }

    /** When the configuration property is missing (null value) the factory must return an empty iterable. */
    @Test
    public void testGetConfigSourcesWhenValueIsNull() {
        // ConfigValue with a null value (simulates missing property)
        ConfigValue nullValue = new TestConfigValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, null, 0);
        ConfigSourceContext ctx = new TestConfigSourceContext(nullValue);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);

        assertNotNull(sources);
        assertThat(sources, iterableWithSize(0));
    }

    /** When a single location is supplied the factory must delegate to {@code loadConfigSources} with the correct arguments. */
    @Test
    public void testGetConfigSourcesWithSingleLocation() {
        String location = "classpath:/my-config.properties";
        ConfigValue value = new TestConfigValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, location, 123);
        ConfigSourceContext ctx = new TestConfigSourceContext(value);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);

        // Verify that the protected method received the expected data.
        assertNotNull("captured locations should not be null", factory.capturedLocations);
        assertArrayEquals("factory should receive exactly the supplied location",
                new String[] { location }, factory.capturedLocations);
        assertEquals("factory should receive the ordinal from ConfigValue", 123, factory.capturedOrdinal);

        // Verify that the returned iterable contains the dummy sources created by the overridden method.
        List<ConfigSource> sourceList = new ArrayList<>();
        sources.forEach(sourceList::add);
        assertThat(sourceList, iterableWithSize(1));
        assertEquals("source-for-" + location, sourceList.get(0).getName());
        assertEquals(123, sourceList.get(0).getOrdinal());
    }

    /** When multiple comma‑separated locations are supplied the factory must split them correctly and forward the array. */
    @Test
    public void testGetConfigSourcesWithMultipleLocations() {
        String locations = "file:/tmp/a.properties,classpath:/b.properties,uri:/c";
        ConfigValue value = new TestConfigValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, locations, 5);
        ConfigSourceContext ctx = new TestConfigSourceContext(value);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);

        // The converter used by the factory splits on commas and trims whitespace.
        assertNotNull(factory.capturedLocations);
        assertArrayEquals(new String[] { "file:/tmp/a.properties", "classpath:/b.properties", "uri:/c" },
                factory.capturedLocations);
        assertEquals(5, factory.capturedOrdinal);

        // The overridden loadConfigSources creates one DummyConfigSource per location.
        List<ConfigSource> list = new ArrayList<>();
        sources.forEach(list::add);
        assertThat(list, iterableWithSize(3));
        assertEquals("source-for-file:/tmp/a.properties", list.get(0).getName());
        assertEquals("source-for-classpath:/b.properties", list.get(1).getName());
        assertEquals("source-for-uri:/c", list.get(2).getName());
        // All sources share the same ordinal supplied by the ConfigValue.
        for (ConfigSource cs : list) {
            assertEquals(5, cs.getOrdinal());
        }
    }

    /** The factory implements {@link ConfigSourceFactory#getPriority()} and should return {@link OptionalInt#empty()}. */
    @Test
    public void testGetPriorityIsEmpty() {
        TestFactory factory = new TestFactory();
        OptionalInt priority = factory.getPriority();
        assertFalse("priority should be empty", priority.isPresent());
    }
}
