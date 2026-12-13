package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.net.URL;
import java.util.*;

public class AbstractLocationConfigSourceFactoryTest {

    /* -------------------------------------------------------------
     *  Helper / Stub implementations for the library interfaces
     * ------------------------------------------------------------- */

    /** Minimal stub of {@link ConfigValue}. Only the methods used in the
     *  class under test are implemented. */
    private static class StubConfigValue implements ConfigValue {
        private final String value;
        private final int ordinal;

        StubConfigValue(String value, int ordinal) {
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

        // -----------------------------------------------------------------
        // The remaining methods of ConfigValue are not used by the SUT.
        // They are supplied only to satisfy the compiler.
        // -----------------------------------------------------------------
        @Override public String getName() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public String getKey() { return null; }
        @Override public String getLocation() { return null; }
        @Override public ConfigSource getConfigSource() { return null; }
        @Override public String toString() { return "StubConfigValue[value=" + value + ",ordinal=" + ordinal + "]"; }
    }

    /** Minimal stub of {@link ConfigSourceContext}. Returns a single
     *  {@link ConfigValue} for the requested name. */
    private static class StubConfigSourceContext implements ConfigSourceContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        StubConfigSourceContext put(String name, ConfigValue value) {
            values.put(name, value);
            return this;
        }

        @Override
        public ConfigValue getValue(String name) {
            return values.get(name);
        }

        // -----------------------------------------------------------------
        // The remaining methods of ConfigSourceContext are not used by the SUT.
        // -----------------------------------------------------------------
        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        @Override public List<String> getProfiles() { return Collections.emptyList(); }
        @Override public List<ConfigSource> getConfigSources() { return Collections.emptyList(); }
    }

    /** Simple {@link ConfigSource} implementation used by the test factory. */
    private static class DummyConfigSource implements ConfigSource {
        private final int ordinal;
        private final String name;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
        @Override public String getValue(String key) { return null; }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that
     * overrides the abstract members of {@link AbstractLocationConfigSourceLoader}
     * and also overrides {@code loadConfigSources(String[],int)} so the test can
     * verify the parameters received from {@code getConfigSources}.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        // captured arguments for verification
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not used in the tests – throw to make accidental usage obvious.
            throw new UnsupportedOperationException("loadConfigSource should not be called in these tests");
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // capture the arguments
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;

            // If there are no locations we simply return an empty list – this mirrors
            // the expected behaviour of the real implementation for an empty array.
            if (locations == null || locations.length == 0) {
                return Collections.emptyList();
            }

            // Produce a dummy ConfigSource per location (name = location)
            List<ConfigSource> list = new ArrayList<>();
            for (String loc : locations) {
                list.add(new DummyConfigSource(loc, ordinal));
            }
            return list;
        }

        /** Expose the protected {@code failOnMissingFile()} for testing. */
        boolean isFailOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    /* -------------------------------------------------------------
     *  1.  Public method list (extracted from the SUT)
     * -------------------------------------------------------------
     *
     *  - Iterable<ConfigSource> getConfigSources(ConfigSourceContext context)
     *  - OptionalInt getPriority()               (default method from ConfigSourceFactory)
     *
     *  The protected method {@code failOnMissingFile()} is also overridden
     *  and will be exercised via a subclass helper.
     */

    /* -------------------------------------------------------------
     *  2.  Basic functional test cases
     * ------------------------------------------------------------- */

    @Test
    public void testGetConfigSourcesWhenNoConfigValue() {
        TestFactory factory = new TestFactory();

        // Context that does NOT contain the SMALLRYE_CONFIG_LOCATIONS key
        StubConfigSourceContext context = new StubConfigSourceContext();

        Iterable<ConfigSource> result = factory.getConfigSources(context);
        assertNotNull("Result must never be null", result);
        assertFalse("Result should be empty when no config value is present", result.iterator().hasNext());
    }

    @Test
    public void testGetConfigSourcesWhenValueIsNull() {
        TestFactory factory = new TestFactory();

        // ConfigValue with a null string (simulates an explicit null entry)
        StubConfigValue cv = new StubConfigValue(null, 100);
        StubConfigSourceContext context = new StubConfigSourceContext()
                .put(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> result = factory.getConfigSources(context);
        assertNotNull(result);
        assertFalse("Result should be empty when ConfigValue.getValue() returns null", result.iterator().hasNext());
    }

    @Test
    public void testGetConfigSourcesSingleLocation() {
        TestFactory factory = new TestFactory();

        StubConfigValue cv = new StubConfigValue("classpath:my-config.properties", 250);
        StubConfigSourceContext context = new StubConfigSourceContext()
                .put(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> result = factory.getConfigSources(context);
        assertNotNull(result);

        // Verify that the overridden loadConfigSources received the correct arguments
        assertArrayEquals(new String[] { "classpath:my-config.properties" }, factory.capturedLocations);
        assertEquals(250, factory.capturedOrdinal);

        // The factory returns the dummy ConfigSource we created
        List<ConfigSource> list = toList(result);
        assertThat(list, hasSize(1));
        assertEquals("classpath:my-config.properties", list.get(0).getName());
        assertEquals(250, list.get(0).getOrdinal());
    }

    @Test
    public void testGetConfigSourcesMultipleCommaSeparatedLocations() {
        TestFactory factory = new TestFactory();

        StubConfigValue cv = new StubConfigValue("file:/a.properties, file:/b.properties ,file:/c.properties", 42);
        StubConfigSourceContext context = new StubConfigSourceContext()
                .put(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> result = factory.getConfigSources(context);
        assertNotNull(result);

        // Expected split (the converter trims whitespace)
        String[] expected = new String[] { "file:/a.properties", "file:/b.properties", "file:/c.properties" };
        assertArrayEquals(expected, factory.capturedLocations);
        assertEquals(42, factory.capturedOrdinal);

        List<ConfigSource> list = toList(result);
        assertThat(list, hasSize(3));
        for (int i = 0; i < expected.length; i++) {
            assertEquals(expected[i], list.get(i).getName());
            assertEquals(42, list.get(i).getOrdinal());
        }
    }

    @Test
    public void testGetConfigSourcesEmptyStringResultsInEmptyIterable() {
        TestFactory factory = new TestFactory();

        StubConfigValue cv = new StubConfigValue("", 5);
        StubConfigSourceContext context = new StubConfigSourceContext()
                .put(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS, cv);

        Iterable<ConfigSource> result = factory.getConfigSources(context);
        assertNotNull(result);
        assertFalse("Empty string should lead to an empty location array and thus an empty result",
                result.iterator().hasNext());

        // The overridden method should have received an empty array
        assertArrayEquals(new String[0], factory.capturedLocations);
        assertEquals(5, factory.capturedOrdinal);
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case / exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testFailOnMissingFileIsTrue() {
        TestFactory factory = new TestFactory();
        assertTrue("AbstractLocationConfigSourceFactory must fail on missing files", factory.isFailOnMissingFile());
    }

    @Test
    public void testGetPriorityReturnsEmptyOptional() {
        TestFactory factory = new TestFactory();
        assertFalse("Default getPriority() should be empty", factory.getPriority().isPresent());
    }

    /* -------------------------------------------------------------
     *  Utility method to materialise an Iterable into a List
     * ------------------------------------------------------------- */
    private static <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        for (T e : iterable) {
            list.add(e);
        }
        return list;
    }
}
