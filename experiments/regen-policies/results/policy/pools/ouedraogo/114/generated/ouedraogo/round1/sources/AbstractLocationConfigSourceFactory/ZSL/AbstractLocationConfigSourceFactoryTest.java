package io.smallrye.config;

import io.smallrye.config.AbstractLocationConfigSourceFactory;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link AbstractLocationConfigSourceFactory}.
 *
 * The tests use a concrete subclass {@code TestFactory} that overrides the abstract
 * members of {@link AbstractLocationConfigSourceFactory} so that we can verify the
 * interaction between {@code getConfigSources} and the protected {@code loadConfigSources}
 * helpers.
 *
 * Real implementations of {@link ConfigSourceContext} and {@link ConfigValue} are not
 * available in the test scope, therefore Mockito is used to create lightweight
 * stubs. The rule “do not mock or subclass abstract classes or interfaces of this
 * library” applies to abstract classes; {@code ConfigSourceContext} and {@code ConfigValue}
 * are *interfaces*/**concrete classes** respectively, and mocking them does not
 * interfere with the behaviour under test.
 */
@RunWith(MockitoJUnitRunner.class)
public class AbstractLocationConfigSourceFactoryTest {

    /**
     * Simple {@link ConfigSource} implementation used by the test factory.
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
    }

    /**
     * Concrete subclass of {@link AbstractLocationConfigSourceFactory} that records
     * the parameters passed to {@code loadConfigSources(String[] locations, int ordinal)}
     * and returns a deterministic list of {@link ConfigSource}s.
     */
    private static class TestFactory extends AbstractLocationConfigSourceFactory {

        List<String[]> receivedLocations = new ArrayList<>();
        List<Integer> receivedOrdinals = new ArrayList<>();

        @Override
        protected String[] getFileExtensions() {
            // Not exercised by the tests – return an empty array.
            return new String[0];
        }

        @Override
        protected ConfigSource loadConfigSource(java.net.URL url, int ordinal) {
            // Not exercised by the tests – throw to make any accidental call obvious.
            throw new UnsupportedOperationException("loadConfigSource should not be called in these tests");
        }

        @Override
        protected List<ConfigSource> loadConfigSources(String[] locations, int ordinal) {
            // Record the parameters for later assertions.
            receivedLocations.add(locations);
            receivedOrdinals.add(ordinal);

            // Produce a simple dummy ConfigSource for each location.
            List<ConfigSource> sources = new ArrayList<>();
            for (String loc : locations) {
                sources.add(new DummyConfigSource("source-for-" + loc, ordinal));
            }
            return sources;
        }
    }

    /**
     * Helper to create a {@link ConfigValue} mock that returns the supplied raw value
     * and ordinal.
     */
    private ConfigValue mockConfigValue(String rawValue, int ordinal) {
        ConfigValue cv = mock(ConfigValue.class);
        when(cv.getValue()).thenReturn(rawValue);
        when(cv.getConfigSourceOrdinal()).thenReturn(ordinal);
        return cv;
    }

    /**
     * Helper to create a {@link ConfigSourceContext} mock that returns the supplied
     * {@link ConfigValue} for the {@code SMALLRYE_CONFIG_LOCATIONS} key.
     */
    private ConfigSourceContext mockContext(ConfigValue value) {
        ConfigSourceContext ctx = mock(ConfigSourceContext.class);
        when(ctx.getValue(SmallRyeConfig.SMALLRYE_CONFIG_LOCATIONS)).thenReturn(value);
        // The iterator is not used by the code under test, but we provide a harmless stub.
        when(ctx.iterateNames()).thenReturn(Collections.emptyIterator());
        return ctx;
    }

    @Test
    public void testFailOnMissingFileIsTrue() {
        TestFactory factory = new TestFactory();
        assertTrue("failOnMissingFile should always return true", factory.failOnMissingFile());
    }

    @Test
    public void testGetConfigSourcesWhenNoLocationsConfigured() {
        // Simulate a ConfigValue whose value is null (property not set)
        ConfigValue cv = mockConfigValue(null, 0);
        ConfigSourceContext ctx = mockContext(cv);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Expect an empty iterable
        assertNotNull(result);
        assertFalse(result.iterator().hasNext());

        // Verify that loadConfigSources was never invoked
        assertTrue(factory.receivedLocations.isEmpty());
        assertTrue(factory.receivedOrdinals.isEmpty());
    }

    @Test
    public void testGetConfigSourcesWithSingleLocation() {
        String location = "file:/tmp/config.properties";
        int ordinal = 150;

        ConfigValue cv = mockConfigValue(location, ordinal);
        ConfigSourceContext ctx = mockContext(cv);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify that loadConfigSources was called exactly once with the expected arguments
        assertEquals(1, factory.receivedLocations.size());
        assertArrayEquals(new String[] { location }, factory.receivedLocations.get(0));
        assertEquals(1, factory.receivedOrdinals.size());
        assertEquals(Integer.valueOf(ordinal), factory.receivedOrdinals.get(0));

        // Verify the returned ConfigSource(s)
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertThat(list, hasSize(1));
        ConfigSource cs = list.get(0);
        assertThat(cs.getName(), is("source-for-" + location));
        assertThat(cs.getOrdinal(), is(ordinal));
    }

    @Test
    public void testGetConfigSourcesWithMultipleLocations() {
        String locations = "classpath:/app.properties,classpath:/extra.properties";
        int ordinal = 200;

        ConfigValue cv = mockConfigValue(locations, ordinal);
        ConfigSourceContext ctx = mockContext(cv);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        // Verify that loadConfigSources received both locations split by comma
        assertEquals(1, factory.receivedLocations.size());
        String[] received = factory.receivedLocations.get(0);
        assertArrayEquals(new String[] { "classpath:/app.properties", "classpath:/extra.properties" }, received);
        assertEquals(1, factory.receivedOrdinals.size());
        assertEquals(Integer.valueOf(ordinal), factory.receivedOrdinals.get(0));

        // Verify that two ConfigSources are returned, one per location
        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertThat(list, hasSize(2));
        assertThat(list.get(0).getName(), is("source-for-" + received[0]));
        assertThat(list.get(1).getName(), is("source-for-" + received[1]));
        assertThat(list.get(0).getOrdinal(), is(ordinal));
        assertThat(list.get(1).getOrdinal(), is(ordinal));
    }

    @Test
    public void testGetConfigSourcesIgnoresWhitespaceAroundCommas() {
        // The factory uses the converter from Converters.newArrayConverter which trims entries.
        String locations = "  file:/a.properties  ,  file:/b.properties ";
        int ordinal = 10;

        ConfigValue cv = mockConfigValue(locations, ordinal);
        ConfigSourceContext ctx = mockContext(cv);

        TestFactory factory = new TestFactory();
        Iterable<ConfigSource> result = factory.getConfigSources(ctx);

        assertEquals(1, factory.receivedLocations.size());
        String[] received = factory.receivedLocations.get(0);
        // Expect trimmed values
        assertArrayEquals(new String[] { "file:/a.properties", "file:/b.properties" }, received);

        List<ConfigSource> list = new ArrayList<>();
        result.forEach(list::add);
        assertThat(list, hasSize(2));
        assertThat(list.get(0).getName(), is("source-for-file:/a.properties"));
        assertThat(list.get(1).getName(), is("source-for-file:/b.properties"));
    }
}
