package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class ConfigurableConfigSourceTest {

    /* ---------- Helper implementations ---------- */

    /** Minimal ConfigSource used in tests that is NOT a ConfigurableConfigSource. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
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

    /** ConfigSourceFactory that supplies no priority (empty OptionalInt). */
    private static class NoPriorityFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;

        NoPriorityFactory(List<ConfigSource> sources) {
            this.sources = sources;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return sources;
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.empty();
        }
    }

    /** ConfigSourceFactory that supplies a defined priority. */
    private static class FixedPriorityFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final int priority;

        FixedPriorityFactory(List<ConfigSource> sources, int priority) {
            this.sources = sources;
            this.priority = priority;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return sources;
        }

        @Override
        public OptionalInt getPriority() {
            return OptionalInt.of(priority);
        }
    }

    /** Minimal ConfigSourceContext implementation – not used by the class under test but required for signatures. */
    private static class DummyContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /* ---------- Tests for public API ---------- */

    @Test
    public void testGetPropertiesReturnsEmptyMutableMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new NoPriorityFactory(Collections.emptyList()));
        Map<String, String> props = source.getProperties();

        assertNotNull("Properties map must not be null", props);
        assertTrue("Properties map must be empty initially", props.isEmpty());

        // Verify mutability
        props.put("key", "value");
        assertEquals("Map should contain the newly added entry", 1, props.size());
        assertEquals("value", props.get("key"));
    }

    @Test
    public void testGetPropertyNamesReturnsEmptyMutableSet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new NoPriorityFactory(Collections.emptyList()));
        Set<String> names = source.getPropertyNames();

        assertNotNull("Property names set must not be null", names);
        assertTrue("Property names set must be empty initially", names.isEmpty());

        // Verify mutability
        names.add("my.prop");
        assertEquals("Set should contain the newly added name", 1, names.size());
        assertTrue(names.contains("my.prop"));
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new NoPriorityFactory(Collections.emptyList()));
        assertNull("getValue should always return null", source.getValue("any.property"));
        assertNull("getValue should return null for null argument as well", source.getValue(null));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        ConfigSourceFactory factory = new NoPriorityFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Name must be the factory's class name",
                factory.getClass().getName(),
                source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        int expectedPriority = 250;
        ConfigSourceFactory factory = new FixedPriorityFactory(Collections.emptyList(), expectedPriority);
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal must equal the factory's supplied priority",
                expectedPriority,
                source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenNoPriority() {
        ConfigSourceFactory factory = new NoPriorityFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal must fall back to ConfigSource.DEFAULT_ORDINAL when factory provides no priority",
                ConfigSource.DEFAULT_ORDINAL,
                source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        ConfigSourceFactory factory = new NoPriorityFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame("getFactory should return the exact factory instance supplied at construction",
                factory,
                source.getFactory());
    }

    /* ---------- Tests for getConfigSources (recursive flattening) ---------- */

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // Leaf ConfigSource (non‑configurable)
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100, Collections.singletonMap("leaf.key", "leafValue"));

        // Inner factory returns the leaf source
        ConfigSourceFactory innerFactory = new NoPriorityFactory(Collections.singletonList(leaf));
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns the inner ConfigurableConfigSource
        ConfigSourceFactory outerFactory = new NoPriorityFactory(Collections.singletonList(innerConfigurable));
        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);

        // Execute the method under test
        List<ConfigSource> result = outerConfigurable.getConfigSources(new DummyContext());

        // Expect a single element list containing the leaf source (flattened)
        assertNotNull("Result list must not be null", result);
        assertEquals("Result list should contain exactly one ConfigSource", 1, result.size());
        assertSame("The flattened ConfigSource must be the original leaf source", leaf, result.get(0));
    }

    @Test
    public void testGetConfigSourcesHandlesMixedConfigurableAndRegularSources() {
        // Regular source A
        SimpleConfigSource sourceA = new SimpleConfigSource("A", 100, Collections.singletonMap("a", "1"));
        // Regular source B
        SimpleConfigSource sourceB = new SimpleConfigSource("B", 200, Collections.singletonMap("b", "2"));

        // Inner configurable that wraps sourceB
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(
                new NoPriorityFactory(Collections.singletonList(sourceB)));

        // Outer factory returns sourceA and the inner configurable
        ConfigSourceFactory outerFactory = new NoPriorityFactory(Arrays.asList(sourceA, innerConfigurable));
        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);

        List<ConfigSource> result = outerConfigurable.getConfigSources(new DummyContext());

        // Expected order: sourceA first, then sourceB (flattened)
        assertEquals("Result list should contain two ConfigSources", 2, result.size());
        assertSame("First element must be sourceA", sourceA, result.get(0));
        assertSame("Second element must be sourceB (flattened from inner configurable)", sourceB, result.get(1));
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyListWhenFactorySuppliesNone() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new NoPriorityFactory(Collections.emptyList()));
        List<ConfigSource> result = source.getConfigSources(new DummyContext());
        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty when factory provides no ConfigSources", result.isEmpty());
    }
}
