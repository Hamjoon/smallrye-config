package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigurableConfigSourceTest {

    /* -------------------------------------------------------
     * Simple concrete implementations of the required interfaces
     * ------------------------------------------------------- */

    /** A minimal ConfigSource implementation used in tests. */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = props != null ? new HashMap<>(props) : Collections.emptyMap();
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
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

    /** A ConfigSourceFactory that returns a predefined iterable of ConfigSources
     *  and optionally a priority. */
    static class SimpleFactory implements ConfigSourceFactory {
        private final Iterable<ConfigSource> sources;
        private final OptionalInt priority; // may be empty

        SimpleFactory(Iterable<ConfigSource> sources) {
            this(sources, OptionalInt.empty());
        }

        SimpleFactory(Iterable<ConfigSource> sources, OptionalInt priority) {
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

    /** Minimal stub for ConfigSourceContext – all methods return null / empty. */
    static class SimpleContext implements ConfigSourceContext {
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

    /* -------------------------------------------------------
     * Tests for public methods
     * ------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyMapAndIsIndependent() {
        ConfigurableConfigSource cs = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList()));
        Map<String, String> first = cs.getProperties();
        Map<String, String> second = cs.getProperties();

        assertTrue("Properties map should be empty", first.isEmpty());
        assertTrue("Second call should also return an empty map", second.isEmpty());

        // Ensure the two maps are distinct instances
        assertNotSame("Each call must return a new HashMap", first, second);

        // Mutating the returned map must not affect subsequent calls
        first.put("key", "value");
        assertTrue("Mutating the first map must not affect the second", second.isEmpty());
        assertTrue("A fresh call must still be empty", cs.getProperties().isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySetAndIsIndependent() {
        ConfigurableConfigSource cs = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList()));
        Set<String> first = cs.getPropertyNames();
        Set<String> second = cs.getPropertyNames();

        assertTrue("Property names set should be empty", first.isEmpty());
        assertTrue("Second call should also be empty", second.isEmpty());

        assertNotSame("Each call must return a new HashSet", first, second);

        // Mutate first set and verify isolation
        first.add("someName");
        assertTrue("Mutation must not affect second set", second.isEmpty());
        assertTrue("A fresh call must still be empty", cs.getPropertyNames().isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource cs = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList()));
        assertNull("getValue should always return null (even for null argument)", cs.getValue(null));
        assertNull("getValue should always return null (for arbitrary name)", cs.getValue("any.property"));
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
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        assertEquals("Name must be the fully‑qualified class name of the factory",
                MyFactory.class.getName(), cs.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityOrDefault() {
        // Case 1: factory provides a priority
        SimpleFactory withPriority = new SimpleFactory(Collections.emptyList(),
                OptionalInt.of(250));
        ConfigurableConfigSource cs1 = new ConfigurableConfigSource(withPriority);
        assertEquals("Ordinal should be the factory's priority when present", 250, cs1.getOrdinal());

        // Case 2: factory does not provide a priority (should fall back to DEFAULT_ORDINAL)
        SimpleFactory withoutPriority = new SimpleFactory(Collections.emptyList());
        ConfigurableConfigSource cs2 = new ConfigurableConfigSource(withoutPriority);
        assertEquals("Ordinal should fall back to ConfigSource.DEFAULT_ORDINAL when priority is absent",
                ConfigSource.DEFAULT_ORDINAL, cs2.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        assertSame("getFactory must return the exact instance supplied in constructor", factory, cs.getFactory());
    }

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // Leaf config source – not configurable
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100, Collections.singletonMap("k", "v"));

        // Inner factory that returns the leaf source
        SimpleFactory innerFactory = new SimpleFactory(Collections.singletonList(leaf));

        // ConfigurableConfigSource wrapping the inner factory (this will be nested)
        ConfigurableConfigSource nestedConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns two sources: the nested ConfigurableConfigSource and another leaf
        SimpleConfigSource otherLeaf = new SimpleConfigSource("other", 200, Collections.emptyMap());
        SimpleFactory outerFactory = new SimpleFactory(Arrays.asList(nestedConfigurable, otherLeaf));

        ConfigurableConfigSource top = new ConfigurableConfigSource(outerFactory);
        List<ConfigSource> result = top.getConfigSources(new SimpleContext());

        // Expect three concrete ConfigSources: leaf (from inner), otherLeaf (direct), and no ConfigurableConfigSource instances
        assertEquals("Flattened list should contain exactly 2 concrete ConfigSources", 2, result.size());
        assertTrue("Result must contain the leaf produced by inner factory", result.contains(leaf));
        assertTrue("Result must contain the other leaf produced directly by outer factory", result.contains(otherLeaf));

        // Ensure no ConfigurableConfigSource remains in the result
        for (ConfigSource cs : result) {
            assertFalse("Result should not contain ConfigurableConfigSource instances", cs instanceof ConfigurableConfigSource);
        }
    }

    @Test
    public void testGetConfigSourcesHandlesEmptyIterable() {
        SimpleFactory emptyFactory = new SimpleFactory(Collections.emptyList());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = cs.getConfigSources(new SimpleContext());
        assertNotNull("Result list must never be null", result);
        assertTrue("Result should be empty when factory provides no sources", result.isEmpty());
    }
}
