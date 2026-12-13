package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.net.URI;
import java.net.URL;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactoryTest {

    /** A very small stub implementation of {@link ConfigSource}. */
    private static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /** Simple mutable implementation of {@link ConfigValue}. */
    private static class SimpleConfigValue extends ConfigValue {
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
    }

    /** Simple mutable implementation of {@link ConfigSourceContext}. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue configValue;

        SimpleConfigSourceContext(ConfigValue configValue) {
            this.configValue = configValue;
        }

        @Override
        public ConfigValue getValue(String name) {
            // The factory only asks for SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS,
            // so we ignore the name and just return the stored value.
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
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that
     * overrides the abstract methods and also intercepts the {@code loadConfigSources}
     * call so that the test can verify the parameters received.
     */
    private static class TestableFactory extends AbstractLocationConfigSourceFactory {
        String[] capturedLocations;
        int capturedOrdinal;
        final List<ConfigSource> stubResult = Collections.singletonList(
                new DummyConfigSource("stub-source", 999));

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(URL url, int ordinal) {
            // Not used in these tests
            return null;
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Capture the arguments for assertions and return a known list.
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            return stubResult;
        }
    }

    /** -----------------------------------------------------------------------
     *  Public method list extraction (for documentation purposes)
     *  -----------------------------------------------------------------------
     *  public Iterable<ConfigSource> getConfigSources(final ConfigSourceContext context)
     */

    /** Test that a {@code null} value for the config key results in an empty Iterable. */
    @Test
    public void testGetConfigSourcesWhenValueIsNull() {
        // Arrange
        ConfigValue nullValue = new SimpleConfigValue(null, 0);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(nullValue);
        TestableFactory factory = new TestableFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Assert
        assertNotNull("Result must never be null", result);
        assertThat("Result should be empty when configuration value is null",
                result, iterableWithSize(0));
        // The protected loadConfigSources(String[],int) must NOT have been called.
        assertNull("loadConfigSources should not be invoked when value is null",
                factory.capturedLocations);
    }

    /** Test that a single location string is correctly split and forwarded. */
    @Test
    public void testGetConfigSourcesSingleLocation() {
        // Arrange
        ConfigValue cv = new SimpleConfigValue("classpath:/my-config.properties", 123);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(cv);
        TestableFactory factory = new TestableFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Assert
        assertThat("Factory must forward a single location as a one‑element array",
                factory.capturedLocations, arrayContaining("classpath:/my-config.properties"));
        assertEquals("Ordinal must be forwarded unchanged", 123, factory.capturedOrdinal);
        assertThat("Result must contain the stub ConfigSource returned by the overridden method",
                result, iterableWithSize(1));
        ConfigSource only = result.iterator().next();
        assertEquals("stub-source", only.getName());
        assertEquals(999, only.getOrdinal());
    }

    /** Test that a comma‑separated list of locations is correctly parsed. */
    @Test
    public void testGetConfigSourcesMultipleLocations() {
        // Arrange
        String csv = "file:/etc/app.properties, classpath:/default.properties ,http://example.com/conf.yaml";
        ConfigValue cv = new SimpleConfigValue(csv, 200);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(cv);
        TestableFactory factory = new TestableFactory();

        // Act
        factory.getConfigSources(ctx);

        // Assert
        assertArrayEquals("Array must contain three trimmed entries",
                new String[] {
                        "file:/etc/app.properties",
                        "classpath:/default.properties",
                        "http://example.com/conf.yaml"
                },
                factory.capturedLocations);
        assertEquals(200, factory.capturedOrdinal);
    }

    /** Edge case: empty string should result in an empty array and therefore an empty Iterable. */
    @Test
    public void testGetConfigSourcesEmptyString() {
        // Arrange
        ConfigValue cv = new SimpleConfigValue("", 50);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(cv);
        TestableFactory factory = new TestableFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Assert
        // According to SmallRye's `newArrayConverter`, an empty string yields an empty array.
        assertNotNull(factory.capturedLocations);
        assertEquals("Empty string should produce zero locations", 0, factory.capturedLocations.length);
        assertThat("Result must be empty because no locations were supplied",
                result, iterableWithSize(0));
    }

    /** Edge case: leading/trailing commas produce empty tokens – they must be ignored by the factory. */
    @Test
    public void testGetConfigSourcesLeadingTrailingCommas() {
        // Arrange
        String csv = ",classpath:/a.properties,,file:/b.properties,";
        ConfigValue cv = new SimpleConfigValue(csv, 75);
        ConfigSourceContext ctx = new SimpleConfigSourceContext(cv);
        TestableFactory factory = new TestableFactory();

        // Act
        factory.getConfigSources(ctx);

        // Assert
        // The converter trims empty entries, so we expect only the two real locations.
        assertArrayEquals("Empty tokens caused by leading/trailing commas should be ignored",
                new String[] { "classpath:/a.properties", "file:/b.properties" },
                factory.capturedLocations);
        assertEquals(75, factory.capturedOrdinal);
    }

    /** Verify that the overridden `failOnMissingFile` method always returns true. */
    @Test
    public void testFailOnMissingFileIsTrue() {
        TestableFactory factory = new TestableFactory();
        // The method is protected, but we can access it via reflection for the test.
        try {
            java.lang.reflect.Method m = AbstractLocationConfigSourceLoader.class
                    .getDeclaredMethod("failOnMissingFile");
            m.setAccessible(true);
            boolean result = (boolean) m.invoke(factory);
            assertTrue("failOnMissingFile must return true", result);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }
}
