package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractLocationConfigSourceFactoryTest {

    /**
     * Minimal concrete implementation of the abstract factory.
     * <p>
     * The implementation supplies:
     * <ul>
     *   <li>no file extensions (empty array)</li>
     *   <li>a dummy {@link ConfigSource} for {@code loadConfigSource}</li>
     *   <li>overridden {@code loadConfigSources(String[],int)} that records the received arguments
     *       and returns a list containing a single dummy {@link ConfigSource}.</li>
     * </ul>
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {
        // Captured arguments for verification
        String[] capturedLocations;
        int capturedOrdinal;

        @Override
        protected String[] getFileExtensions() {
            // No special extensions needed for the test
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Return a simple ConfigSource that reports its name and ordinal
            return new ConfigSource() {
                @Override
                public String getName() {
                    return "test-source-" + url;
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
                public int getOrdinal() {
                    return ordinal;
                }
            };
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the arguments so the test can assert on them
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;

            // Produce a deterministic dummy ConfigSource for each location
            List<ConfigSource> result = new ArrayList<>();
            for (String loc : locations) {
                result.add(new ConfigSource() {
                    @Override
                    public String getName() {
                        return "dummy-" + loc;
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
                    public int getOrdinal() {
                        return ordinal;
                    }
                });
            }
            return result;
        }

        // The other overloads are not needed for the tests and therefore inherit the default behaviour.
    }

    /**
     * Simple {@link ConfigSourceContext} implementation that returns a pre‑configured {@link ConfigValue}.
     * No other methods are required for the tests.
     */
    private static class SimpleContext implements ConfigSourceContext {
        private final ConfigValue value;

        SimpleContext(ConfigValue value) {
            this.value = value;
        }

        @Override
        public ConfigValue getValue(String name) {
            // The factory only asks for {@code SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS}
            return value;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Minimal {@link ConfigValue} implementation matching the constructor used by the
     * {@code SmallRyeConfig} code‑base (value, name, sourceOrdinal, configSourceOrdinal).
     */
    private static class SimpleConfigValue extends ConfigValue {
        private final String value;
        private final int configSourceOrdinal;

        SimpleConfigValue(String value, int configSourceOrdinal) {
            // The superclass constructor is protected; the concrete fields are set via the super call.
            super(value, null, 0, configSourceOrdinal);
            this.value = value;
            this.configSourceOrdinal = configSourceOrdinal;
        }

        @Override
        public String getValue() {
            return value;
        }

        @Override
        public int getConfigSourceOrdinal() {
            return configSourceOrdinal;
        }
    }

    @Test
    public void getConfigSources_returnsEmptyWhenNoLocationDefined() {
        // Arrange: a ConfigValue whose underlying string is null
        ConfigValue nullValue = new SimpleConfigValue(null, 0);
        ConfigSourceContext ctx = new SimpleContext(nullValue);
        TestFactory factory = new TestFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Assert
        assertNotNull("Result must never be null", result);
        assertThat(result, is(emptyIterable()));
    }

    @Test
    public void getConfigSources_delegatesToLoadConfigSourcesWithCorrectParameters() {
        // Arrange: a comma‑separated list of locations and a specific ordinal
        String locations = "classpath:/app.properties, file:/etc/app.properties";
        int expectedOrdinal = 250;
        ConfigValue value = new SimpleConfigValue(locations, expectedOrdinal);
        ConfigSourceContext ctx = new SimpleContext(value);
        TestFactory factory = new TestFactory();

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Assert that the factory recorded the correct arguments
        assertNotNull("Captured locations must not be null", factory.capturedLocations);
        assertArrayEquals("Locations must be split on commas and trimmed",
                new String[] { "classpath:/app.properties", " file:/etc/app.properties" },
                factory.capturedLocations);
        assertEquals("Ordinal must be forwarded unchanged", expectedOrdinal, factory.capturedOrdinal);

        // The returned iterable must contain one dummy ConfigSource per supplied location
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertThat(list, hasSize(2));
        assertThat(list.get(0).getName(), containsString("classpath:/app.properties"));
        assertThat(list.get(1).getName(), containsString("file:/etc/app.properties"));
        assertThat(list.get(0).getOrdinal(), is(expectedOrdinal));
        assertThat(list.get(1).getOrdinal(), is(expectedOrdinal));
    }
}
