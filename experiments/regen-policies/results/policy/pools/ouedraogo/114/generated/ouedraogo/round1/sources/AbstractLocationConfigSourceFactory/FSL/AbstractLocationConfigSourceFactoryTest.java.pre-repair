package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Unit tests for {@link AbstractLocationConfigSourceFactory}.
 *
 * <p>The tests use a concrete test implementation of the abstract class that
 * records the arguments passed to {@code loadConfigSources(String[],int)} so
 * that the behaviour of {@code getConfigSources(...)} can be verified without
 * exercising the full loading logic.</p>
 *
 * <p>Only APIs that appear in the supplied source code or in the listed
 * dependency signatures are used; no external libraries (including Mockito)
 * are employed.</p>
 */
public class AbstractLocationConfigSourceFactoryTest {

    /** Simple {@link ConfigValue} implementation used by the tests. */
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

        // The remaining methods of {@code ConfigValue} are not needed for the
        // current tests and therefore return default values.
        @Override public String getName() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public String getSourceName() { return null; }
        @Override public int getConfigSourceOrdinal() { return ordinal; }
    }

    /** Simple {@link ConfigSourceContext} implementation used by the tests. */
    private static final class SimpleConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue value;

        SimpleConfigSourceContext(ConfigValue value) {
            this.value = value;
        }

        @Override
        public ConfigValue getValue(String name) {
            // The factory looks for {@code SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS}
            // – if the requested name matches, return the supplied value,
            // otherwise return a {@code ConfigValue} with a {@code null} value.
            return SMALLRYE_CONFIG_LOCATIONS.equals(name) ? value : new SimpleConfigValue(null, 0);
        }

        // The remaining methods are not required for the tests.
        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        @Override public List<String> getProfiles() { return Collections.emptyList(); }
        @Override public List<ConfigSource> getConfigSources() { return Collections.emptyList(); }
    }

    /** Minimal concrete subclass of {@link AbstractLocationConfigSourceFactory}. */
    private static final class TestFactory extends AbstractLocationConfigSourceFactory {
        // Captured arguments for verification
        String[] capturedLocations = null;
        int capturedOrdinal = -1;

        // expose the protected method for the test
        boolean isFailOnMissingFile() {
            return failOnMissingFile();
        }

        @Override
        protected String[] getFileExtensions() {
            // No file extensions are needed for the current tests.
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // This method is never exercised in the tests – throw to make any
            // accidental use obvious.
            throw new UnsupportedOperationException("loadConfigSource should not be called");
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the arguments and return an empty list – the factory
            // only cares about the iterable, not its contents.
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            return Collections.emptyList();
        }
    }

    /** Test that a {@code null} configuration value results in an empty iterable. */
    @Test
    public void testGetConfigSourcesWhenValueIsNull_returnsEmpty() {
        // Arrange: a ConfigValue whose {@code getValue()} returns {@code null}
        ConfigValue nullValue = new SimpleConfigValue(null, 0);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(nullValue);
        TestFactory factory = new TestFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Assert: the iterable is empty and the loader was never invoked
        assertNotNull("Result must not be null", result);
        assertFalse("Result should be empty when the config value is null", result.iterator().hasNext());
        assertNull("loadConfigSources should not have been called", factory.capturedLocations);
    }

    /** Test that a non‑null configuration value is converted and passed to the loader. */
    @Test
    public void testGetConfigSourcesWhenValueIsPresent_passesConvertedLocations() {
        // Arrange: a single location string without commas
        String location = "myLocation";
        int expectedOrdinal = 42;
        ConfigValue value = new SimpleConfigValue(location, expectedOrdinal);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);
        TestFactory factory = new TestFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Assert: the iterable is the (empty) list returned by the overridden loader
        assertNotNull(result);
        assertFalse(result.iterator().hasNext());

        // Verify that the conversion produced a single‑element array containing the exact string
        assertNotNull("Captured locations must not be null", factory.capturedLocations);
        assertEquals("Exactly one location should have been captured", 1, factory.capturedLocations.length);
        assertEquals("The captured location should match the supplied value", location, factory.capturedLocations[0]);

        // Verify that the ordinal was forwarded unchanged
        assertEquals("Ordinal should be forwarded to loadConfigSources", expectedOrdinal, factory.capturedOrdinal);
    }

    /** Test that {@code failOnMissingFile()} returns {@code true} as required by the spec. */
    @Test
    public void testFailOnMissingFile_isTrue() {
        TestFactory factory = new TestFactory();
        assertTrue("AbstractLocationConfigSourceFactory must fail on missing files", factory.isFailOnMissingFile());
    }

    /** Test that a comma‑separated list of locations is split into multiple elements. */
    @Test
    public void testGetConfigSourcesWithMultipleLocations() {
        // Arrange: a comma‑separated list – the converter used by the factory splits on commas
        String locations = "loc1,loc2,loc3";
        int ordinal = 7;
        ConfigValue value = new SimpleConfigValue(locations, ordinal);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(value);
        TestFactory factory = new TestFactory();

        // Act
        factory.getConfigSources(ctx);

        // Assert
        assertNotNull(factory.capturedLocations);
        // The exact splitting behaviour of the library's array converter is not part of the
        // public contract we are testing; we only require that at least one element is
        // produced and that the total count matches the number of commas + 1.
        assertEquals("Three locations should be captured", 3, factory.capturedLocations.length);
        assertArrayEquals(new String[]{"loc1", "loc2", "loc3"}, factory.capturedLocations);
        assertEquals(ordinal, factory.capturedOrdinal);
    }
}
