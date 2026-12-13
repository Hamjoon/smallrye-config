package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static io.smallrye.config.SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS;

/**
 * Unit tests for {@link AbstractLocationConfigSourceFactory}.
 * <p>
 * The tests use a concrete subclass that overrides the abstract methods
 * in order to observe the interaction between {@code getConfigSources}
 * and the {@code loadConfigSources(String[],int)} helper defined in
 * {@link AbstractLocationConfigSourceLoader}.
 * </p>
 */
public class AbstractLocationConfigSourceFactoryTest {

    /**
     * Minimal {@link ConfigValue} implementation used for the tests.
     */
    private static class TestConfigValue implements ConfigValue {
        private final String value;
        private final int ordinal;

        TestConfigValue(String value, int ordinal) {
            this.value = value;
            this.ordinal = ordinal;
        }

        @Override
        public String getName() {
            return SMALLRYE_CONFIG_LOCATIONS;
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
        public int getConfigSourceOrdinal() {
            return ordinal;
        }

        @Override
        public String getConfigSourceName() {
            return "test-source";
        }

        @Override
        public ClassLoader getConfigSourceClassLoader() {
            return Thread.currentThread().getContextClassLoader();
        }
    }

    /**
     * Minimal {@link ConfigSourceContext} implementation that returns a
     * pre‑configured {@link TestConfigValue} for the name
     * {@code SMALLRYE_CONFIG_LOCATIONS}.
     */
    private static class TestConfigSourceContext implements ConfigSourceContext {
        private final ConfigValue configValue;

        TestConfigSourceContext(ConfigValue configValue) {
            this.configValue = configValue;
        }

        @Override
        public ConfigValue getValue(String name) {
            if (SMALLRYE_CONFIG_LOCATIONS.equals(name)) {
                return configValue;
            }
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Very small {@link ConfigSource} implementation that simply
     * exposes a name and an ordinal.
     */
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
        public java.util.Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }
    }

    /**
     * Concrete factory used only for testing.  It records the arguments
     * passed to {@code loadConfigSources(String[],int)} so that the test
     * can assert that the conversion performed by {@code getConfigSources}
     * is correct.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        String[] capturedLocations;
        int capturedOrdinal;
        boolean loadConfigSourcesCalled = false;
        List<ConfigSource> stubResult = Collections.emptyList();

        @Override
        protected String[] getFileExtensions() {
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not used in these tests.
            return null;
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            this.loadConfigSourcesCalled = true;
            this.capturedLocations = locations;
            this.capturedOrdinal = ordinal;
            return stubResult;
        }
    }

    /** 
     * When the configuration property {@code SMALLRYE_CONFIG_LOCATIONS}
     * is missing (i.e. its value is {@code null}), the factory must
     * return an empty {@link Iterable}.
     */
    @Test
    public void testGetConfigSourcesWhenValueIsNullReturnsEmpty() {
        // Arrange
        TestFactory factory = new TestFactory();
        ConfigValue nullValue = new TestConfigValue(null, 100);
        ConfigSourceContext context = new TestConfigSourceContext(nullValue);

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Assert
        assertFalse("Factory should not call loadConfigSources when value is null",
                factory.loadConfigSourcesCalled);
        assertNotNull("Result must not be null", result);
        assertFalse("Result should be empty", result.iterator().hasNext());
    }

    /**
     * When a single location is supplied, the factory must forward the
     * correctly parsed array (containing exactly that location) and the
     * supplied ordinal to {@code loadConfigSources}.
     */
    @Test
    public void testGetConfigSourcesWithSingleLocation() {
        // Arrange
        TestFactory factory = new TestFactory();
        String location = "file:/tmp/app.properties";
        int expectedOrdinal = 200;
        ConfigValue value = new TestConfigValue(location, expectedOrdinal);
        ConfigSourceContext context = new TestConfigSourceContext(value);

        // Prepare a stub ConfigSource that the overridden method will return
        DummyConfigSource dummy = new DummyConfigSource("dummy", expectedOrdinal);
        factory.stubResult = Collections.singletonList(dummy);

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Assert that the loader was invoked exactly once with the expected arguments
        assertTrue("loadConfigSources should have been called", factory.loadConfigSourcesCalled);
        assertNotNull("Captured locations must not be null", factory.capturedLocations);
        assertArrayEquals("Exactly one location should be passed", new String[]{location}, factory.capturedLocations);
        assertEquals("Ordinal must be propagated unchanged", expectedOrdinal, factory.capturedOrdinal);

        // Verify that the iterable returned by the factory contains the stub ConfigSource
        List<ConfigSource> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertEquals("Factory should return the list supplied by loadConfigSources", 1, resultList.size());
        assertSame("Returned ConfigSource must be the stub we supplied", dummy, resultList.get(0));
    }

    /**
     * When multiple comma‑separated locations are supplied, the factory
     * must split them, trim whitespace, and forward the resulting array
     * to {@code loadConfigSources}.
     */
    @Test
    public void testGetConfigSourcesWithMultipleLocations() {
        // Arrange
        TestFactory factory = new TestFactory();
        String locations = "classpath:/config1.properties , file:/opt/config2.yaml,  http://example.com/conf";
        int expectedOrdinal = 300;
        ConfigValue value = new TestConfigValue(locations, expectedOrdinal);
        ConfigSourceContext context = new TestConfigSourceContext(value);

        // Stub result – two dummy sources just to prove that the factory returns what the loader returns
        DummyConfigSource cs1 = new DummyConfigSource("cs1", expectedOrdinal);
        DummyConfigSource cs2 = new DummyConfigSource("cs2", expectedOrdinal);
        factory.stubResult = new ArrayList<>();
        factory.stubResult.add(cs1);
        factory.stubResult.add(cs2);

        // Act
        Iterable<ConfigSource> result = factory.getConfigSources(context);

        // Assert that the loader received the correctly split array
        assertTrue("loadConfigSources must be called", factory.loadConfigSourcesCalled);
        assertNotNull("Captured locations must not be null", factory.capturedLocations);
        assertArrayEquals(
                "Factory must split the comma‑separated string into three entries",
                new String[]{
                        "classpath:/config1.properties",
                        "file:/opt/config2.yaml",
                        "http://example.com/conf"
                },
                factory.capturedLocations);
        assertEquals("Ordinal must be passed unchanged", expectedOrdinal, factory.capturedOrdinal);

        // Verify that the iterable returned by the factory contains the stub list
        List<ConfigSource> resultList = new ArrayList<>();
        result.forEach(resultList::add);
        assertEquals("Factory should return exactly the stub list size", 2, resultList.size());
        assertTrue("Result must contain cs1", resultList.contains(cs1));
        assertTrue("Result must contain cs2", resultList.contains(cs2));
    }
}
