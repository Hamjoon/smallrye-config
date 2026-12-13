package io.smallrye.config;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.net.URI;
import java.net.URL;
import java.util.*;
import java.io.IOException;

import org.mockito.Mockito;

/**
 * Unit tests for {@link AbstractLocationConfigSourceFactory}.
 *
 * The tests verify:
 * <ul>
 *   <li>the {@code failOnMissingFile()} implementation always returns {@code true}</li>
 *   <li>the handling of a missing {@code SMALLRYE_CONFIG_LOCATIONS} value (empty result)</li>
 *   <li>the correct conversion of a comma‑separated location string into a {@code String[]} and the
 *       propagation of the ordinal to {@code loadConfigSources}</li>
 * </ul>
 *
 * No external libraries of SmallRye are mocked – only {@link ConfigValue} (a concrete class) is
 * mocked with Mockito because the rule permits mocking concrete classes.  All other SmallRye
 * interfaces are implemented with simple concrete test helpers.
 */
public class AbstractLocationConfigSourceFactoryTest {

    /** Simple {@link ConfigSource} implementation used by the test factory. */
    private static final class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = Collections.emptyMap();
        }

        @Override public Map<String, String> getProperties() { return properties; }
        @Override public String getValue(String propertyName) { return null; }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
    }

    /** Minimal {@link ConfigSourceContext} implementation used by the tests. */
    private static final class TestConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue value;

        TestConfigSourceContext(ConfigValue value) {
            this.value = value;
        }

        @Override
        public ConfigValue getValue(String name) {
            // The factory only asks for {@code SMALLRYE_CONFIG_LOCATIONS}
            return value;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        // The default methods from the interface are sufficient for the tests.
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that records the arguments
     * passed to {@code loadConfigSources(String[], int)} and returns a deterministic list.
     */
    private static final class TestFactory extends AbstractLocationConfigSourceFactory {
        // Captured arguments for verification
        String[] capturedLocations;
        int capturedOrdinal;

        // A dummy list that will be returned from the overridden method
        private final List<ConfigSource> dummyResult = Collections.singletonList(
                new DummyConfigSource("dummy", 0));

        @Override
        protected String[] getFileExtensions() {
            return new String[] { "properties" };
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) throws IOException {
            // Not used in these tests
            return null;
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the parameters for the assertions
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            return dummyResult;
        }

        // Helper to expose the protected method for the test
        boolean isFailOnMissingFile() {
            return super.failOnMissingFile();
        }
    }

    private TestFactory factory;

    @Before
    public void setUp() {
        factory = new TestFactory();
    }

    /** The factory must always fail when a configured location file is missing. */
    @Test
    public void failOnMissingFileShouldReturnTrue() {
        assertTrue("failOnMissingFile() must return true", factory.isFailOnMissingFile());
    }

    /** When the configuration property {@code SMALLRYE_CONFIG_LOCATIONS} is not present, an empty
     * iterable must be returned. */
    @Test
    public void getConfigSourcesWhenValueIsNullReturnsEmpty() {
        // Mock ConfigValue to return {@code null} for getValue()
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockValue.getValue()).thenReturn(null);
        // The ordinal is irrelevant for this path – any value is acceptable
        Mockito.when(mockValue.getConfigSourceOrdinal()).thenReturn(0);

        ConfigSourceContext ctx = new TestConfigSourceContext(mockValue);

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);
        assertNotNull("Result must never be null", result);
        assertThat("Result should be empty when the config value is null",
                result, iterableWithSize(0));
    }

    /**
     * When a comma‑separated list of locations is supplied, the factory must:
     * <ol>
     *   <li>split the string into a {@code String[]} (trimming whitespace)</li>
     *   <li>forward the array and the source ordinal to {@code loadConfigSources}</li>
     *   <li>return whatever {@code loadConfigSources} produces</li>
     * </ol>
     */
    @Test
    public void getConfigSourcesParsesLocationsAndPassesOrdinal() {
        // Prepare a ConfigValue that contains two locations separated by a comma and some spaces
        ConfigValue mockValue = Mockito.mock(ConfigValue.class);
        Mockito.when(mockValue.getValue()).thenReturn("file:/a.properties,  file:/b.properties");
        Mockito.when(mockValue.getConfigSourceOrdinal()).thenReturn(123);

        ConfigSourceContext ctx = new TestConfigSourceContext(mockValue);

        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify that the factory delegated to our overridden loadConfigSources method
        assertArrayEquals("Locations must be split and trimmed",
                new String[] { "file:/a.properties", "file:/b.properties" },
                factory.capturedLocations);
        assertEquals("Ordinal must be forwarded unchanged", 123, factory.capturedOrdinal);

        // The result should be exactly the dummy list returned by the overridden method
        assertSame("Returned iterable must be the one produced by loadConfigSources",
                factory.dummyResult, result);
    }
}
