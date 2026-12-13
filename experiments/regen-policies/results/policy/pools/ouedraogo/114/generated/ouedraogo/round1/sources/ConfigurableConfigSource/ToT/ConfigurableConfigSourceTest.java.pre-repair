package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.OptionalInt;
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSourceTest {

    /* -------------------------------------------------
     * Helper implementations used instead of mocks
     * ------------------------------------------------- */

    /** Minimal {@link ConfigSource} implementation used in tests. */
    static final class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        DummyConfigSource(String name, int ordinal, Map<String, String> properties) {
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

    /** Minimal {@link ConfigSourceFactory} implementation used in tests. */
    static final class SimpleFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority; // empty means use default

        SimpleFactory(List<ConfigSource> sources, OptionalInt priority) {
            this.sources = new ArrayList<>(sources);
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

    /** Minimal {@link ConfigSourceContext} implementation – not used by the class under test
     *  but required for the factory method signature. */
    static final class DummyContext implements ConfigSourceContext {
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

    /* -------------------------------------------------
     * Tests for public API
     * ------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyMutableMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Map<String, String> props1 = source.getProperties();
        Map<String, String> props2 = source.getProperties();

        // each call returns a new, empty map
        assertTrue(props1.isEmpty());
        assertTrue(props2.isEmpty());
        assertNotSame(props1, props2);

        // map is mutable (as required by the signature)
        props1.put("key", "value");
        assertEquals("value", props1.get("key"));
    }

    @Test
    public void testGetPropertyNamesReturnsEmptyMutableSet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Set<String> names1 = source.getPropertyNames();
        Set<String> names2 = source.getPropertyNames();

        assertTrue(names1.isEmpty());
        assertTrue(names2.isEmpty());
        assertNotSame(names1, names2);

        // set is mutable
        names1.add("someName");
        assertTrue(names1.contains("someName"));
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull(source.getValue("any.property"));
        assertNull(source.getValue(""));
        assertNull(source.getValue(null));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(factory.getClass().getName(), source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        SimpleFactory factoryWithPriority = new SimpleFactory(Collections.emptyList(), OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factoryWithPriority);
        assertEquals(250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        SimpleFactory factoryWithoutPriority = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factoryWithoutPriority);
        // ConfigSource.DEFAULT_ORDINAL is defined in the MP Config API (value 100)
        assertEquals(ConfigSource.DEFAULT_ORDINAL, source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame(factory, source.getFactory());
    }

    /* -------------------------------------------------
     * Tests for the private helper getConfigSources (exposed via package‑private visibility)
     * ------------------------------------------------- */

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // leaf sources – not ConfigurableConfigSource
        DummyConfigSource leafA = new DummyConfigSource("leafA", 100, Collections.singletonMap("a", "1"));
        DummyConfigSource leafB = new DummyConfigSource("leafB", 200, Collections.singletonMap("b", "2"));

        // inner ConfigurableConfigSource that returns leafA and leafB
        SimpleFactory innerFactory = new SimpleFactory(Arrays.asList(leafA, leafB), OptionalInt.empty());
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // outer factory returns a mix of a plain source and the inner ConfigurableConfigSource
        DummyConfigSource plain = new DummyConfigSource("plain", 150, Collections.singletonMap("c", "3"));
        SimpleFactory outerFactory = new SimpleFactory(Arrays.asList(plain, innerConfigurable), OptionalInt.empty());
        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);

        // invoke the package‑private method
        List<ConfigSource> result = outerConfigurable.getConfigSources(new DummyContext());

        // Expected order: plain, leafA, leafB
        assertThat(result, contains(plain, leafA, leafB));
        assertEquals(3, result.size());
    }

    @Test
    public void testGetConfigSourcesHandlesDeepRecursion() {
        // Build a three‑level nesting: level3 -> leaf, level2 -> level3, level1 -> level2
        DummyConfigSource leaf = new DummyConfigSource("leaf", 300, Collections.singletonMap("x", "y"));

        SimpleFactory level3Factory = new SimpleFactory(Collections.singletonList(leaf), OptionalInt.empty());
        ConfigurableConfigSource level3 = new ConfigurableConfigSource(level3Factory);

        SimpleFactory level2Factory = new SimpleFactory(Collections.singletonList(level3), OptionalInt.empty());
        ConfigurableConfigSource level2 = new ConfigurableConfigSource(level2Factory);

        SimpleFactory level1Factory = new SimpleFactory(Collections.singletonList(level2), OptionalInt.empty());
        ConfigurableConfigSource level1 = new ConfigurableConfigSource(level1Factory);

        List<ConfigSource> result = level1.getConfigSources(new DummyContext());

        // The recursion should unwind to a single leaf
        assertThat(result, contains(leaf));
        assertEquals(1, result.size());
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyWhenFactoryYieldsNone() {
        SimpleFactory emptyFactory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = source.getConfigSources(new DummyContext());
        assertTrue(result.isEmpty());
    }
}
