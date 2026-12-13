package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.OptionalInt;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableConfigSource}.
 *
 * <p>
 * The tests use only the public API that appears in the supplied source files.
 * No external mocking frameworks are used – concrete test doubles are provided
 * as private static classes inside the test file.
 * </p>
 */
public class ConfigurableConfigSourceTest {

    /* --------------------------------------------------------------------- *
     *  Helper test doubles
     * --------------------------------------------------------------------- */

    /** Simple {@link ConfigSource} implementation used in the tests. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.emptySet();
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

    /** Minimal {@link ConfigSourceFactory} implementation that returns a
     *  predefined iterable of {@link ConfigSource}s and an optional priority. */
    private static class TestConfigSourceFactory implements ConfigSourceFactory {
        private final Iterable<ConfigSource> sources;
        private final OptionalInt priority;

        TestConfigSourceFactory(Iterable<ConfigSource> sources, OptionalInt priority) {
            this.sources = sources;
            this.priority = priority;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return sources;
        }

        @Override
        public OptionalInt getPriority() {
            return priority;
        }
    }

    /** Minimal {@link ConfigSourceContext} implementation – only needed as a
     *  placeholder because {@link ConfigurableConfigSource#getConfigSources}
     *  forwards the argument to the factory. */
    private static class DummyConfigSourceContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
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

    /* --------------------------------------------------------------------- *
     *  Tests for the simple delegating methods
     * --------------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty()));
        Map<String, String> props = source.getProperties();
        assertNotNull("Properties map must never be null", props);
        assertTrue("Properties map must be empty", props.isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty()));
        Set<String> names = source.getPropertyNames();
        assertNotNull("Property names set must never be null", names);
        assertTrue("Property names set must be empty", names.isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull("getValue should always return null", source.getValue("any.key"));
        assertNull("getValue should return null for null argument as well", source.getValue(null));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        class MyFactory implements ConfigSourceFactory {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }
        }
        ConfigSourceFactory factory = new MyFactory();
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Factory class name must be used as ConfigSource name",
                MyFactory.class.getName(),
                source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        ConfigSourceFactory factory = new TestConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal must equal the supplied priority", 250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        ConfigSourceFactory factory = new TestConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal must fall back to ConfigSource.DEFAULT_ORDINAL",
                ConfigSource.DEFAULT_ORDINAL,
                source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        ConfigSourceFactory factory = new TestConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame("getFactory must return the exact instance supplied to the constructor",
                factory,
                source.getFactory());
    }

    /* --------------------------------------------------------------------- *
     *  Tests for the recursive getConfigSources logic
     * --------------------------------------------------------------------- */

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // Leaf source – not configurable
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100);

        // Inner factory returns the leaf source
        ConfigSourceFactory innerFactory = new TestConfigSourceFactory(
                Collections.singletonList(leaf),
                OptionalInt.of(150));

        // Inner ConfigurableConfigSource (wraps innerFactory)
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns the inner configurable source
        ConfigSourceFactory outerFactory = new TestConfigSourceFactory(
                Collections.singletonList(innerConfigurable),
                OptionalInt.of(200));

        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);

        List<ConfigSource> result = outerConfigurable.getConfigSources(new DummyConfigSourceContext());

        // Expect a single element – the leaf source, because the inner configurable
        // should be recursively expanded.
        assertThat(result, hasSize(1));
        assertSame("The flattened list must contain the original leaf source",
                leaf,
                result.get(0));
    }

    @Test
    public void testGetConfigSourcesHandlesMixedList() {
        SimpleConfigSource leaf1 = new SimpleConfigSource("leaf1", 100);
        SimpleConfigSource leaf2 = new SimpleConfigSource("leaf2", 110);

        // First configurable wraps leaf1
        ConfigurableConfigSource cfg1 = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.singletonList(leaf1), OptionalInt.empty()));

        // Second configurable wraps leaf2
        ConfigurableConfigSource cfg2 = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.singletonList(leaf2), OptionalInt.empty()));

        // Outer factory returns: leaf1 (via cfg1), a plain source, and leaf2 (via cfg2)
        SimpleConfigSource plain = new SimpleConfigSource("plain", 120);
        ConfigSourceFactory outerFactory = new TestConfigSourceFactory(
                Arrays.asList(cfg1, plain, cfg2),
                OptionalInt.empty());

        ConfigurableConfigSource outer = new ConfigurableConfigSource(outerFactory);

        List<ConfigSource> result = outer.getConfigSources(new DummyConfigSourceContext());

        // Expected order: leaf1, plain, leaf2
        assertThat(result, contains(leaf1, plain, leaf2));
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyWhenFactoryProvidesNone() {
        ConfigSourceFactory emptyFactory = new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = source.getConfigSources(new DummyConfigSourceContext());
        assertTrue("Result must be empty when factory returns no sources", result.isEmpty());
    }

    @Test
    public void testGetConfigSourcesDoesNotModifyOriginalIterable() {
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100);
        List<ConfigSource> mutableList = new ArrayList<>();
        mutableList.add(leaf);

        ConfigSourceFactory factory = new TestConfigSourceFactory(mutableList, OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);

        // Call getConfigSources – it should create a new list internally.
        List<ConfigSource> result = source.getConfigSources(new DummyConfigSourceContext());

        // Mutate the original list after the call
        mutableList.clear();

        // The result must still contain the original leaf source.
        assertThat(result, contains(leaf));
    }
}
