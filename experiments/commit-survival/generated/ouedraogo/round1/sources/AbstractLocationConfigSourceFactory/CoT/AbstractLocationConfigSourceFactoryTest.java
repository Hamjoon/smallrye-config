package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactoryTest {

    /* ------------------------------------------------------------
     * Helper / Dummy implementations used only for the tests
     * ------------------------------------------------------------ */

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

        // the remaining methods of ConfigValue are not needed for the tests
        @Override public String getName() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public boolean isDefaultValue() { return false; }
    }

    /** Minimal {@link ConfigSource} implementation used in the tests. */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
        @Override public String getValue(String propertyName) { return null; }
        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
    }

    /** Minimal {@link ConfigSourceContext} implementation used in the tests. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        SimpleConfigSourceContext withValue(String name, ConfigValue value) {
            values.put(name, value);
            return this;
        }

        @Override
        public ConfigValue getValue(String name) {
            return values.get(name);
        }

        // The remaining methods are not required for the tests
        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        @Override public List<String> getProfiles() { return Collections.emptyList(); }
        @Override public List<ConfigSource> getConfigSources() { return Collections.emptyList(); }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that
     * overrides the abstract methods and also records the parameters passed to
     * {@code loadConfigSources(String[], int)} so that the tests can assert on
     * them.
     */
    private static class TestableFactory extends AbstractLocationConfigSourceFactory {

        // Records for verification
        final AtomicReference<String[]> capturedLocations = new AtomicReference<>();
        final AtomicReference<Integer> capturedOrdinal = new AtomicReference<>();

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used in the tests – return a dummy source if ever called
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Capture the arguments for later assertions
            capturedLocations.set(locations);
            capturedOrdinal.set(ordinal);

            // Return a list containing a single DummyConfigSource per location
            List<ConfigSource> list = new ArrayList<>();
            for (String loc : locations) {
                list.add(new DummyConfigSource("source-for-" + loc, ordinal));
            }
            return list;
        }

        /** Expose the protected {@code failOnMissingFile()} for testing. */
        public boolean exposedFailOnMissingFile() {
            return failOnMissingFile();
        }
    }

    /* ------------------------------------------------------------
     * 1. List public methods of AbstractLocationConfigSourceFactory
     * ------------------------------------------------------------ */

    /**
     * Public methods (including signatures) of {@code AbstractLocationConfigSourceFactory}:
     *
     * <ul>
     *   <li>{@code public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context)}</li>
     *   <li>{@code public default OptionalInt getPriority() }  // inherited from ConfigSourceFactory (default method)</li>
     * </ul>
     */

    /* ------------------------------------------------------------
     * 2. Basic functionality tests
     * ------------------------------------------------------------ */

    @Test
    public void testFailOnMissingFileIsTrue() {
        TestableFactory factory = new TestableFactory();
        assertTrue("failOnMissingFile should return true", factory.exposedFailOnMissingFile());
    }

    @Test
    public void testGetConfigSourcesWhenNoConfigValue() {
        TestableFactory factory = new TestableFactory();

        // Context that does NOT contain the SMALLRYE_CONFIG_LOCATIONS key
        SimpleConfigSourceContext context = new SimpleConfigSourceContext();

        Iterable<ConfigSource> result = factory.getConfigSources(context);
        assertNotNull(result);
        assertThat(result, is(emptyIterable()));
    }

    @Test
    public void testGetConfigSourcesWhenValueIsNull() {
        TestableFactory factory = new TestableFactory();

        // ConfigValue with a null string value
        SimpleConfigValue cv = new SimpleConfigValue(null, 100);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext()
                .withValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> result = factory.getConfigSources(context);
        assertNotNull(result);
        assertThat(result, is(emptyIterable()));
        // ensure that loadConfigSources was never invoked
        assertNull(factory.capturedLocations.get());
        assertNull(factory.capturedOrdinal.get());
    }

    @Test
    public void testGetConfigSourcesWithSingleLocation() {
        TestableFactory factory = new TestableFactory();

        SimpleConfigValue cv = new SimpleConfigValue("file:/tmp/app.properties", 200);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext()
                .withValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> sources = factory.getConfigSources(context);
        assertNotNull(sources);

        // Verify that the loader received the correct arguments
        String[] captured = factory.capturedLocations.get();
        assertNotNull("loadConfigSources should have been called", captured);
        assertArrayEquals(new String[] { "file:/tmp/app.properties" }, captured);
        assertEquals(Integer.valueOf(200), factory.capturedOrdinal.get());

        // Verify that the iterable contains exactly one DummyConfigSource with the expected name
        List<ConfigSource> list = new ArrayList<>();
        sources.forEach(list::add);
        assertEquals(1, list.size());
        ConfigSource cs = list.get(0);
        assertEquals("source-for-file:/tmp/app.properties", cs.getName());
        assertEquals(200, cs.getOrdinal());
    }

    @Test
    public void testGetConfigSourcesWithMultipleLocations() {
        TestableFactory factory = new TestableFactory();

        SimpleConfigValue cv = new SimpleConfigValue("classpath:/a.properties,classpath:/b.properties", 300);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext()
                .withValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> sources = factory.getConfigSources(context);
        assertNotNull(sources);

        // Verify captured arguments
        String[] captured = factory.capturedLocations.get();
        assertNotNull(captured);
        assertArrayEquals(new String[] { "classpath:/a.properties", "classpath:/b.properties" }, captured);
        assertEquals(Integer.valueOf(300), factory.capturedOrdinal.get());

        // Verify that we receive two DummyConfigSource objects
        List<ConfigSource> list = new ArrayList<>();
        sources.forEach(list::add);
        assertEquals(2, list.size());
        assertThat(list, containsInAnyOrder(
                hasProperty("name", is("source-for-classpath:/a.properties")),
                hasProperty("name", is("source-for-classpath:/b.properties"))
        ));
    }

    /* ------------------------------------------------------------
     * 3. Edge‑case / exception handling tests
     * ------------------------------------------------------------ */

    @Test
    public void testGetConfigSourcesWithEmptyStringValue() {
        TestableFactory factory = new TestableFactory();

        // An empty string should be converted to an empty array -> no sources
        SimpleConfigValue cv = new SimpleConfigValue("", 400);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext()
                .withValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> sources = factory.getConfigSources(context);
        assertNotNull(sources);

        // The loader receives an empty array (length 0)
        String[] captured = factory.capturedLocations.get();
        assertNotNull(captured);
        assertEquals(0, captured.length);
        assertEquals(Integer.valueOf(400), factory.capturedOrdinal.get());

        // Resulting iterable should be empty
        List<ConfigSource> list = new ArrayList<>();
        sources.forEach(list::add);
        assertTrue(list.isEmpty());
    }

    @Test
    public void testGetConfigSourcesIgnoresWhitespaceAroundLocations() {
        TestableFactory factory = new TestableFactory();

        // Value contains spaces and blank entries
        SimpleConfigValue cv = new SimpleConfigValue("  file:/a , , file:/b  ", 500);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext()
                .withValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> sources = factory.getConfigSources(context);
        assertNotNull(sources);

        // Expect the converter to trim entries and keep empty strings as elements
        String[] captured = factory.capturedLocations.get();
        assertNotNull(captured);
        // The exact behaviour of the `newArrayConverter` is to split on commas and
        // keep empty tokens; trimming is performed by the converter implementation.
        // For the purpose of this test we assert that we receive three entries,
        // the middle one being an empty string.
        assertEquals(3, captured.length);
        assertEquals("file:/a", captured[0]);
        assertEquals("", captured[1]);          // the empty token between the commas
        assertEquals("file:/b", captured[2]);

        // Verify that the resulting sources list contains two real sources (the empty token yields a source with an empty name)
        List<ConfigSource> list = new ArrayList<>();
        sources.forEach(list::add);
        assertEquals(3, list.size());
        assertThat(list, hasItem(hasProperty("name", is("source-for-"))));
    }

    @Test(expected = NullPointerException.class)
    public void testGetConfigSourcesThrowsWhenContextIsNull() {
        TestableFactory factory = new TestableFactory();
        // According to the contract, a NullPointerException is the natural result
        // when the provided context argument is null (the method dereferences it).
        factory.getConfigSources(null);
    }
}
