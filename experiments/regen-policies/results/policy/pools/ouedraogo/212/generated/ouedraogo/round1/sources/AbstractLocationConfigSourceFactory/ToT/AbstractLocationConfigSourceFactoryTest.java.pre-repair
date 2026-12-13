package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicReference;
import java.net.URI;
import java.io.IOException;

/**
 * Unit tests for {@link AbstractLocationConfigSourceFactory}.
 *
 * <p>The tests use a concrete subclass that overrides the abstract members
 * of {@link AbstractLocationConfigSourceLoader} so that we can focus on the
 * behaviour of {@code AbstractLocationConfigSourceFactory#getConfigSources}
 * without dealing with the real file‑system, class‑path or HTTP loading
 * logic.</p>
 */
public class AbstractLocationConfigSourceFactoryTest {

    /* --------------------------------------------------------------------- */
    /* Helper implementations                                                */
    /* --------------------------------------------------------------------- */

    /** Simple {@link ConfigValue} implementation used in the tests. */
    private static final class SimpleConfigValue implements ConfigValue {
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

        // The remaining methods of ConfigValue are not needed for the
        // current test suite and therefore return default values.
        @Override public String getName() { return null; }
        @Override public String getSourceName() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public boolean isDefaultValue() { return false; }
        @Override public boolean isSecret() { return false; }
    }

    /** Simple {@link ConfigSource} implementation used in the tests. */
    private static final class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override public String getName() { return name; }

        @Override public int getOrdinal() { return ordinal; }

        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }

        @Override public String getValue(String propertyName) { return null; }
    }

    /** Minimal {@link ConfigSourceContext} that returns a single {@link ConfigValue}. */
    private static final class SimpleConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue value;

        SimpleConfigSourceContext(ConfigValue value) {
            this.value = value;
        }

        @Override public ConfigValue getValue(String name) {
            // The factory only looks for SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS,
            // so we ignore the key and always return the supplied value.
            return value;
        }

        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }

        // Default methods from the interface are fine as‑is.
    }

    /**
     * Concrete test subclass of {@link AbstractLocationConfigSourceFactory}.
     *
     * <p>It overrides the abstract methods of {@link AbstractLocationConfigSourceLoader}
     * and also the {@code loadConfigSources(String[],int)} overload so that we can
     * capture the arguments passed by {@code getConfigSources} and return a deterministic
     * list of {@link ConfigSource} objects.</p>
     */
    private static final class TestFactory extends AbstractLocationConfigSourceFactory {
        // Captured arguments for verification
        final AtomicReference<String[]> capturedLocations = new AtomicReference<>();
        final AtomicReference<Integer> capturedOrdinal = new AtomicReference<>();

        @Override
        protected String[] getFileExtensions() {
            // Not used in the tests
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) throws IOException {
            // Not used in the tests
            return new DummyConfigSource(url.toString(), ordinal);
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Capture the parameters so the test can assert them
            capturedLocations.set(locations);
            capturedOrdinal.set(ordinal);
            // Return a deterministic list containing a single dummy source
            return Collections.singletonList(new DummyConfigSource("test-source", ordinal));
        }

        // The other overloads are not required for this test suite.
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    /** The factory must always fail on a missing file (as documented). */
    @Test
    public void testFailOnMissingFileIsTrue() {
        TestFactory factory = new TestFactory();
        assertTrue("failOnMissingFile() should return true", factory.failOnMissingFile());
    }

    /**
     * When the configuration property {@code SMALLRYE_CONFIG_LOCATIONS} is not
     * defined (i.e. {@link ConfigValue#getValue()} returns {@code null}),
     * the factory must return an empty iterable.
     */
    @Test
    public void testGetConfigSourcesReturnsEmptyWhenNoValue() {
        ConfigValue emptyValue = new SimpleConfigValue(null, 0);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(emptyValue);
        TestFactory factory = new TestFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertNotNull("Result must never be null", result);
        assertFalse("Result should be empty when no value is provided", result.iterator().hasNext());
    }

    /**
     * When a comma‑separated list of locations is supplied the factory must
     * convert the string into a {@code String[]} and forward it together with
     * the ordinal to {@code loadConfigSources(String[],int)}.
     *
     * <p>This test verifies:</p>
     * <ul>
     *   <li>Correct splitting of the CSV string (including trimming).</li>
     *   <li>The ordinal from {@link ConfigValue#getConfigSourceOrdinal()} is passed unchanged.</li>
     *   <li>The iterable returned by {@code getConfigSources} is exactly the list produced by the overridden method.</li>
     * </ul>
     */
    @Test
    public void testGetConfigSourcesParsesLocationsAndForwardsOrdinal() {
        // "uri1, uri2" contains a space after the comma – the loader must trim it.
        String csv = "uri1, uri2";
        int expectedOrdinal = 150;
        ConfigValue value = new SimpleConfigValue(csv, expectedOrdinal);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);
        TestFactory factory = new TestFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify that the overridden loadConfigSources was invoked with the right arguments
        String[] captured = factory.capturedLocations.get();
        assertNotNull("Locations array must have been captured", captured);
        assertArrayEquals("CSV must be split into two entries", new String[] { "uri1", "uri2" }, captured);
        assertEquals("Ordinal must be forwarded unchanged", Integer.valueOf(expectedOrdinal), factory.capturedOrdinal.get());

        // Verify that the result of getConfigSources() is the list we returned from the overridden method
        List<ConfigSource> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertEquals("Result list size must match the dummy list size", 1, resultList.size());
        assertEquals("Dummy source name must be as defined", "test-source", resultList.get(0).getName());
        assertEquals("Ordinal of dummy source must be the forwarded ordinal", expectedOrdinal, resultList.get(0).getOrdinal());
    }

    /**
     * Edge case: an empty string (i.e. the property is defined but contains no
     * characters) should be treated as “no locations”. The converter used in
     * the production code turns an empty string into a zero‑length array, so
     * the overridden {@code loadConfigSources(String[],int)} receives an empty
     * array.
     */
    @Test
    public void testGetConfigSourcesWithEmptyString() {
        ConfigValue value = new SimpleConfigValue("", 42);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);
        TestFactory factory = new TestFactory();

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        String[] captured = factory.capturedLocations.get();
        assertNotNull("Captured locations must not be null", captured);
        assertEquals("Empty string should result in an empty locations array", 0, captured.length);
        assertEquals("Ordinal must still be forwarded", Integer.valueOf(42), factory.capturedOrdinal.get());

        // The dummy list is still returned – this is acceptable for the contract.
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertEquals("Result should contain the dummy source", 1, list.size());
    }
}
