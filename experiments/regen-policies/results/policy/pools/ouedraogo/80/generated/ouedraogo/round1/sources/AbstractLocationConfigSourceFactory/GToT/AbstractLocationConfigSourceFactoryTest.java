package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.IOException;
import java.net.URI;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactoryTest {

    /** Simple stub implementation of {@link ConfigValue}. */
    private static class SimpleConfigValue implements ConfigValue {
        private final String value;
        private final int ordinal;

        SimpleConfigValue(String value, int ordinal) {
            this.value = value;
            this.ordinal = ordinal;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public int getConfigSourceOrdinal() {
            return ordinal;
        }

        // the remaining methods of ConfigValue are not used by the code under test
        @Override public String getName() { return SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS; }
        @Override public String getRawValue() { return value; }
        @Override public String getKey() { return SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS; }
        @Override public String getSourceName() { return "test-source"; }
        @Override public String getSourceOrdinal() { return Integer.toString(ordinal); }
    }

    /** Simple stub implementation of {@link ConfigSourceContext}. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue configValue;

        SimpleConfigSourceContext(ConfigValue configValue) {
            this.configValue = configValue;
        }

        @Override
        public ConfigValue getValue(String name) {
            // only the constant SMALLRYE_CONFIG_LOCATIONS is ever queried
            if (SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS.equals(name)) {
                return configValue;
            }
            return null;
        }

        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        @Override public List<String> getProfiles() { return Collections.emptyList(); }
        @Override public List<ConfigSource> getConfigSources() { return Collections.emptyList(); }
    }

    /** Very small {@link ConfigSource} implementation used by the test factory. */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
        @Override public String getValue(String propertyName) { return null; }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that implements the
     * abstract methods with very simple behaviour suitable for unit testing.
     */
    private static class TestLocationConfigSourceFactory extends AbstractLocationConfigSourceFactory {

        @Override
        protected String[] getFileExtensions() {
            // No file‑extension handling required for the tests
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) throws IOException {
            // Return a dummy ConfigSource that records the URL string
            return new DummyConfigSource(url.toString(), ordinal);
        }

        /**
         * Override the batch‑loader to avoid any filesystem or class‑path access.
         * It simply creates a {@link DummyConfigSource} for every supplied location string.
         */
        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            List<ConfigSource> result = new ArrayList<>();
            for (String loc : locations) {
                // treat the location string as a URL; malformed strings are still turned into a dummy source
                result.add(new DummyConfigSource(loc, ordinal));
            }
            return result;
        }
    }

    /** Helper to build a factory instance used by all tests. */
    private TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

    @Test
    public void testGetConfigSourcesWhenValueIsNull_returnsEmpty() {
        ConfigValue cv = new SimpleConfigValue(null, 100);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(cv);

        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);
        assertNotNull(sources);
        assertThat(sources, is(empty()));
    }

    @Test
    public void testGetConfigSourcesSingleLocation() {
        ConfigValue cv = new SimpleConfigValue("file:/tmp/config.properties", 200);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(cv);

        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);
        assertNotNull(sources);
        List<ConfigSource> list = toList(sources);
        assertThat(list, hasSize(1));
        assertThat(list.get(0).getName(), is("file:/tmp/config.properties"));
        assertThat(list.get(0).getOrdinal(), is(200));
    }

    @Test
    public void testGetConfigSourcesMultipleLocations() {
        ConfigValue cv = new SimpleConfigValue("file:/tmp/a.properties, file:/tmp/b.properties", 300);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(cv);

        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);
        List<ConfigSource> list = toList(sources);
        assertThat(list, hasSize(2));
        assertThat(list.get(0).getName(), is("file:/tmp/a.properties"));
        assertThat(list.get(1).getName(), is("file:/tmp/b.properties"));
        assertThat(list.get(0).getOrdinal(), is(300));
        assertThat(list.get(1).getOrdinal(), is(300));
    }

    @Test
    public void testGetConfigSourcesEmptyString_isTreatedAsOneEmptyLocation() {
        ConfigValue cv = new SimpleConfigValue("", 400);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(cv);

        Iterable<ConfigSource> sources = factory.getConfigSources(ctx);
        List<ConfigSource> list = toList(sources);
        // The converter turns an empty string into a single‑element array containing the empty string
        assertThat(list, hasSize(1));
        assertThat(list.get(0).getName(), is(""));
        assertThat(list.get(0).getOrdinal(), is(400));
    }

    @Test
    public void testFailOnMissingFile_isTrue() {
        // The method is protected; we can call it via a subclass instance
        assertTrue(factory.failOnMissingFile());
    }

    /** Utility to materialise an {@link Iterable} into a {@link List}. */
    private static List<ConfigSource> toList(Iterable<ConfigSource> iterable) {
        List<ConfigSource> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }
}
