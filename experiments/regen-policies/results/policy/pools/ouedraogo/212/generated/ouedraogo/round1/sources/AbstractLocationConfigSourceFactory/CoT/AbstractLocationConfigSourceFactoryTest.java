package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactoryTest {

    /* -------------------------------------------------------------
     *  Helper classes – simple concrete implementations of the
     *  library interfaces required for testing.
     *  ------------------------------------------------------------- */

    /** Minimal {@link ConfigValue} implementation used in the tests. */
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

        // The remaining methods of ConfigValue are not required for the
        // behaviour exercised in AbstractLocationConfigSourceFactory.
        @Override public String getName() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public String getLocation() { return null; }
        @Override public boolean isExpression() { return false; }
    }

    /** Minimal {@link ConfigSourceContext} implementation. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        SimpleConfigSourceContext with(String name, ConfigValue value) {
            values.put(name, value);
            return this;
        }

        @Override
        public ConfigValue getValue(String name) {
            return values.get(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }

        // Default methods from the interface are sufficient for the tests.
    }

    /** Dummy {@link ConfigSource} – only the name is relevant. */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
        @Override public String getValue(String propertyName) { return null; }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return 0; }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} used
     * exclusively for testing.  It records the arguments passed to the
     * protected {@code loadConfigSources(String[] locations, int ordinal)} method
     * and returns a pre‑defined list of {@link ConfigSource}s.
     */
    private static class TestLocationConfigSourceFactory extends AbstractLocationConfigSourceFactory {
        // Captured arguments for verification
        String[] capturedLocations;
        int capturedOrdinal;

        // The list that will be returned from loadConfigSources
        List<ConfigSource> stubbedResult = new ArrayList<>();

        @Override
        protected String[] getFileExtensions() {
            // Not used in the current tests
            return new String[] { "properties", "yml", "yaml" };
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used in the current tests
            return new DummyConfigSource(url.toString());
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the arguments
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            // Return the stubbed list (may be empty)
            return stubbedResult;
        }
    }

    /* -------------------------------------------------------------
     *  1.  Public method list (extracted from the source)
     * -------------------------------------------------------------
     *
     *  - protected boolean failOnMissingFile()
     *  - public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context)
     */

    /* -------------------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void failOnMissingFile_shouldReturnTrue() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        assertTrue("failOnMissingFile() must return true as per contract", factory.failOnMissingFile());
    }

    @Test
    public void getConfigSources_whenNoValueProvided_returnsEmptyIterable() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        ConfigSourceContext ctx = new SimpleConfigSourceContext()
                .with(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, new SimpleConfigValue(null, 100));

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertNotNull(result);
        assertThat(result, is(emptyIterable()));
    }

    @Test
    public void getConfigSources_withSingleLocation_delegatesToLoadConfigSources() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        // Prepare a stubbed ConfigSource that the overridden loadConfigSources will return
        DummyConfigSource expectedSource = new DummyConfigSource("single-location");
        factory.stubbedResult = Collections.singletonList(expectedSource);

        ConfigSourceContext ctx = new SimpleConfigSourceContext()
                .with(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, new SimpleConfigValue("classpath:/myconfig.properties", 250));

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify delegation arguments
        assertArrayEquals(new String[] { "classpath:/myconfig.properties" }, factory.capturedLocations);
        assertEquals(250, factory.capturedOrdinal);

        // Verify the returned iterable contains the stubbed source
        List<ConfigSource> asList = new ArrayList<>();
        result.forEach(asList::add);
        assertThat(asList, contains(expectedSource));
    }

    @Test
    public void getConfigSources_withMultipleCommaSeparatedLocations_parsesAndDelegates() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        // Prepare a stub result (two dummy sources)
        DummyConfigSource source1 = new DummyConfigSource("loc1");
        DummyConfigSource source2 = new DummyConfigSource("loc2");
        factory.stubbedResult = Arrays.asList(source1, source2);

        // Input contains spaces and commas – the converter used by the class trims them.
        String locations = "classpath:/a.properties ,  file:/b.yaml,   http://example.com/c.json";
        ConfigSourceContext ctx = new SimpleConfigSourceContext()
                .with(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, new SimpleConfigValue(locations, 42));

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify that the array received by loadConfigSources matches the split input
        assertArrayEquals(
                new String[] {
                        "classpath:/a.properties",
                        "file:/b.yaml",
                        "http://example.com/c.json"
                },
                factory.capturedLocations);
        assertEquals(42, factory.capturedOrdinal);

        // Verify the iterable returned by the factory matches the stubbed list
        List<ConfigSource> asList = new ArrayList<>();
        result.forEach(asList::add);
        assertThat(asList, contains(source1, source2));
    }

    @Test
    public void getConfigSources_withEmptyString_returnsEmptyList() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        // The stubbed result will stay empty – we are interested in the delegation call.
        ConfigSourceContext ctx = new SimpleConfigSourceContext()
                .with(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, new SimpleConfigValue("", 5));

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // The converter turns an empty string into an empty array; the factory should therefore
        // forward an empty array to loadConfigSources.
        assertArrayEquals(new String[0], factory.capturedLocations);
        assertEquals(5, factory.capturedOrdinal);

        // The returned iterable must be empty.
        List<ConfigSource> asList = new ArrayList<>();
        result.forEach(asList::add);
        assertTrue(asList.isEmpty());
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = RuntimeException.class)
    public void getConfigSources_whenLoadConfigSourcesThrows_exceptionPropagates() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory() {
            @Override
            protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
                // Simulate a failure inside the protected method
                throw new RuntimeException("simulated failure");
            }
        };

        ConfigSourceContext ctx = new SimpleConfigSourceContext()
                .with(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, new SimpleConfigValue("some:location", 10));

        // The call must propagate the RuntimeException
        factory.getConfigSources(ctx);
    }

    @Test
    public void getConfigSources_whenContextReturnsNullConfigValue_returnsEmptyIterable() {
        // This situation should not happen in normal usage but we verify graceful handling.
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        ConfigSourceContext ctx = new ConfigSourceContext() {
            @Override public ConfigValue getValue(String name) { return null; }
            @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertNotNull(result);
        assertThat(result, is(emptyIterable()));
    }
}
