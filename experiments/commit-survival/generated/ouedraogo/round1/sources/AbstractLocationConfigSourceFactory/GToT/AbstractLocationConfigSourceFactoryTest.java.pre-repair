package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.net.URI;
import java.io.IOException;

/**
 * JUnit‑4 test suite for {@link AbstractLocationConfigSourceFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extraction.</li>
 *   <li>Basic functional verification of {@code failOnMissingFile()} and {@code getConfigSources(...)}.</li>
 *   <li>Edge‑case handling when the configuration property is missing, empty or contains several locations.</li>
 *   <li>Verification that the ordinal supplied by {@link ConfigValue#getConfigSourceOrdinal()} is propagated.</li>
 * </ul>
 *
 * No external mocking frameworks are used – all collaborators are simple concrete
 * implementations created inside the test suite (as required by the task
 * description).
 */
public class AbstractLocationConfigSourceFactoryTest {

    /** Simple {@link ConfigSource} implementation used by the test factory. */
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
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }
    }

    /** Minimal {@link ConfigValue} implementation required for the tests. */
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

    /** Very small {@link ConfigSourceContext} implementation that returns a single {@link ConfigValue}. */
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
     * Concrete test subclass of {@link AbstractLocationConfigSourceFactory}.
     *
     * <p>Only the abstract methods that are required for compilation are overridden.
     * The {@code loadConfigSources(String[] locations, int ordinal)} method is also
     * overridden so that we can observe the arguments passed by {@code getConfigSources}
     * and return a deterministic result.</p>
     */
    private static class TestLocationConfigSourceFactory extends AbstractLocationConfigSourceFactory {

        /** Captured arguments for verification in the test cases. */
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            // No file extensions are needed for the tests.
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) throws IOException {
            // Not exercised in the current tests – return a dummy source.
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Capture arguments so that the test can assert them.
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;

            // Return a list containing one dummy ConfigSource per location.
            List<ConfigSource> list = new ArrayList<>();
            for (String loc : locations) {
                list.add(new DummyConfigSource("source-" + loc, ordinal));
            }
            return list;
        }

        /** Expose the protected {@code failOnMissingFile()} for testing. */
        public boolean isFailOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    // ----------------------------------------------------------------------
    // 1.  Public method signatures (extracted for documentation / sanity)
    // ----------------------------------------------------------------------
    //   boolean failOnMissingFile()
    //   Iterable<ConfigSource> getConfigSources(ConfigSourceContext)
    // ----------------------------------------------------------------------

    @Test
    public void failOnMissingFile_shouldReturnTrue() {
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();
        assertTrue("failOnMissingFile must return true as per contract", factory.isFailOnMissingFile());
    }

    @Test
    public void getConfigSources_whenPropertyIsMissing_returnsEmptyIterable() {
        // ConfigValue with a null value simulates the property being absent.
        SimpleConfigValue value = new SimpleConfigValue(null, 100);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext(value);
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(context);
        assertNotNull(result);
        assertThat(result, is(emptyIterable()));
    }

    @Test
    public void getConfigSources_withSingleLocation_delegatesCorrectly() {
        SimpleConfigValue value = new SimpleConfigValue("file:/tmp/config.properties", 200);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext(value);
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Verify that the factory delegated to loadConfigSources with the correct parameters.
        assertArrayEquals(new String[] { "file:/tmp/config.properties" }, factory.capturedLocations);
        assertEquals(200, factory.capturedOrdinal);

        // Verify that the returned iterable contains exactly one ConfigSource with the expected name.
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertThat(list, hasSize(1));
        assertThat(list.get(0).getName(), is("source-file:/tmp/config.properties"));
        assertThat(list.get(0).getOrdinal(), is(200));
    }

    @Test
    public void getConfigSources_withMultipleCommaSeparatedLocations_delegatesCorrectly() {
        String locations = "file:/tmp/a.properties,classpath:/b.properties,jar:file:/c.jar!/config.properties";
        SimpleConfigValue value = new SimpleConfigValue(locations, 300);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext(value);
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Expected split by commas (the conversion performed by Converters.newArrayConverter).
        String[] expected = new String[] {
                "file:/tmp/a.properties",
                "classpath:/b.properties",
                "jar:file:/c.jar!/config.properties"
        };
        assertArrayEquals(expected, factory.capturedLocations);
        assertEquals(300, factory.capturedOrdinal);

        // Verify the returned iterable contains a ConfigSource for each location.
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertThat(list, hasSize(3));
        for (int i = 0; i < expected.length; i++) {
            assertThat(list.get(i).getName(), is("source-" + expected[i]));
            assertThat(list.get(i).getOrdinal(), is(300));
        }
    }

    @Test
    public void getConfigSources_withEmptyStringValue_returnsEmptyIterable() {
        // An empty string should be converted to an empty array, leading to an empty result.
        SimpleConfigValue value = new SimpleConfigValue("", 400);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext(value);
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // The overridden method should receive an empty array.
        assertArrayEquals(new String[0], factory.capturedLocations);
        assertEquals(400, factory.capturedOrdinal);

        // The iterable must be empty.
        assertThat(result, is(emptyIterable()));
    }

    // ----------------------------------------------------------------------
    // Additional edge‑case: malformed location string (e.g., leading/trailing commas)
    // ----------------------------------------------------------------------
    @Test
    public void getConfigSources_withTrailingComma_ignoresEmptyElement() {
        // The conversion logic should trim empty entries caused by a trailing comma.
        SimpleConfigValue value = new SimpleConfigValue("file:/tmp/a.properties,", 500);
        SimpleConfigSourceContext context = new SimpleConfigSourceContext(value);
        TestLocationConfigSourceFactory factory = new TestLocationConfigSourceFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Expected array contains only the non‑empty element.
        assertArrayEquals(new String[] { "file:/tmp/a.properties" }, factory.capturedLocations);
        assertEquals(500, factory.capturedOrdinal);
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertThat(list, hasSize(1));
        assertThat(list.get(0).getName(), is("source-file:/tmp/a.properties"));
    }
}
