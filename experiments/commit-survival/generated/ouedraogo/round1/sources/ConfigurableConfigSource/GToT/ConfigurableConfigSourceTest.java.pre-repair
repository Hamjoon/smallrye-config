package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import java.util.*;
import java.util.OptionalInt;
import static org.junit.Assert.*;

public class ConfigurableConfigSourceTest {

    /* -------------------------------------------------------------
       Helper concrete implementations (see discussion above)
       ------------------------------------------------------------- */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> map;

        SimpleConfigSource(String name, int ordinal, Map<String, String> map) {
            this.name = name;
            this.ordinal = ordinal;
            this.map = new HashMap<>(map);
        }

        @Override public Map<String, String> getProperties() { return Collections.unmodifiableMap(map); }
        @Override public Set<String> getPropertyNames() { return Collections.unmodifiableSet(map.keySet()); }
        @Override public String getValue(String propertyName) { return map.get(propertyName); }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
    }

    static class SimpleConfigSourceContext implements ConfigSourceContext {
        @Override public ConfigValue getValue(String name) { return null; }
        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        @Override public List<String> getProfiles() { return Collections.emptyList(); }
        @Override public List<ConfigSource> getConfigSources() { return Collections.emptyList(); }
    }

    static class TestFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority;

        TestFactory(List<ConfigSource> sources, OptionalInt priority) {
            this.sources = sources;
            this.priority = priority;
        }

        @Override public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return sources;
        }

        @Override public OptionalInt getPriority() {
            return priority;
        }
    }

    /* -------------------------------------------------------------
       1. Constructor & getFactory()
       ------------------------------------------------------------- */
    @Test
    public void constructor_shouldStoreFactory() {
        ConfigSourceFactory factory = new TestFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        assertSame("Factory returned by getFactory() must be the same instance passed to the constructor",
                factory, cs.getFactory());
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullFactory_shouldThrowNPE() {
        new ConfigurableConfigSource(null);
    }

    /* -------------------------------------------------------------
       2. getProperties()
       ------------------------------------------------------------- */
    @Test
    public void getProperties_returnsNewEmptyMapEachCall() {
        ConfigSourceFactory factory = new TestFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        Map<String, String> first = cs.getProperties();
        Map<String, String> second = cs.getProperties();

        assertTrue("First call must return an empty map", first.isEmpty());
        assertTrue("Second call must return an empty map", second.isEmpty());
        assertNotSame("Each call must return a new map instance", first, second);

        // Modifying the first map must not affect the second one
        first.put("key", "value");
        assertTrue("Modification of the first map must not affect the second", second.isEmpty());
    }

    /* -------------------------------------------------------------
       3. getPropertyNames()
       ------------------------------------------------------------- */
    @Test
    public void getPropertyNames_returnsNewEmptySetEachCall() {
        ConfigSourceFactory factory = new TestFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        Set<String> first = cs.getPropertyNames();
        Set<String> second = cs.getPropertyNames();

        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());
        assertNotSame(first, second);

        first.add("someName");
        assertTrue("Second set must stay empty after first set is modified", second.isEmpty());
    }

    /* -------------------------------------------------------------
       4. getValue(String)
       ------------------------------------------------------------- */
    @Test
    public void getValue_alwaysReturnsNull() {
        ConfigSourceFactory factory = new TestFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        assertNull(cs.getValue("anyProperty"));
        assertNull(cs.getValue(null));
    }

    /* -------------------------------------------------------------
       5. getName()
       ------------------------------------------------------------- */
    @Test
    public void getName_returnsFactoryClassName() {
        ConfigSourceFactory factory = new TestFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        assertEquals(factory.getClass().getName(), cs.getName());
    }

    /* -------------------------------------------------------------
       6. getOrdinal()
       ------------------------------------------------------------- */
    @Test
    public void getOrdinal_usesFactoryPriorityWhenPresent() {
        ConfigSourceFactory factory = new TestFactory(Collections.emptyList(), OptionalInt.of(250));
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        assertEquals(250, cs.getOrdinal());
    }

    @Test
    public void getOrdinal_fallsBackToDefaultWhenFactoryHasNoPriority() {
        ConfigSourceFactory factory = new TestFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        // ConfigSource.DEFAULT_ORDINAL is defined in the MicroProfile API (normally 100)
        int expected = ConfigSource.DEFAULT_ORDINAL;
        assertEquals(expected, cs.getOrdinal());
    }

    /* -------------------------------------------------------------
       7. getConfigSources(ConfigSourceContext)
       ------------------------------------------------------------- */
    @Test
    public void getConfigSources_returnsEmptyListWhenFactorySuppliesNone() {
        ConfigSourceFactory factory = new TestFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        List<ConfigSource> result = cs.getConfigSources(new SimpleConfigSourceContext());

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void getConfigSources_flattenSimpleSources() {
        SimpleConfigSource a = new SimpleConfigSource("A", 100, Collections.singletonMap("a", "1"));
        SimpleConfigSource b = new SimpleConfigSource("B", 200, Collections.singletonMap("b", "2"));
        ConfigSourceFactory factory = new TestFactory(Arrays.asList(a, b), OptionalInt.empty());

        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        List<ConfigSource> result = cs.getConfigSources(new SimpleConfigSourceContext());

        assertEquals(2, result.size());
        assertSame(a, result.get(0));
        assertSame(b, result.get(1));
    }

    @Test
    public void getConfigSources_recursivelyFlattensNestedConfigurableConfigSource() {
        // Inner configurable source that itself wraps two simple sources
        SimpleConfigSource inner1 = new SimpleConfigSource("inner1", 100, Collections.singletonMap("i1", "v1"));
        SimpleConfigSource inner2 = new SimpleConfigSource("inner2", 100, Collections.singletonMap("i2", "v2"));
        ConfigSourceFactory innerFactory = new TestFactory(Arrays.asList(inner1, inner2), OptionalInt.empty());
        ConfigurableConfigSource nestedConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns a normal source + the nested configurable source
        SimpleConfigSource outer = new SimpleConfigSource("outer", 300, Collections.singletonMap("o", "v"));
        ConfigSourceFactory outerFactory = new TestFactory(Arrays.asList(outer, nestedConfigurable), OptionalInt.empty());

        ConfigurableConfigSource cs = new ConfigurableConfigSource(outerFactory);
        List<ConfigSource> result = cs.getConfigSources(new SimpleConfigSourceContext());

        // Expected order: outer, inner1, inner2
        assertEquals(3, result.size());
        assertSame(outer, result.get(0));
        assertSame(inner1, result.get(1));
        assertSame(inner2, result.get(2));
    }

    @Test
    public void getConfigSources_handlesDeepRecursion() {
        // Build a three‑level nesting: level3 -> level2 -> level1 -> leaf
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 10, Collections.singletonMap("k","v"));
        ConfigurableConfigSource level1 = new ConfigurableConfigSource(
                new TestFactory(Collections.singletonList(leaf), OptionalInt.empty()));
        ConfigurableConfigSource level2 = new ConfigurableConfigSource(
                new TestFactory(Collections.singletonList(level1), OptionalInt.empty()));
        ConfigurableConfigSource level3 = new ConfigurableConfigSource(
                new TestFactory(Collections.singletonList(level2), OptionalInt.empty()));

        // Top‑most factory returns only the level3 configurable source
        ConfigurableConfigSource top = new ConfigurableConfigSource(
                new TestFactory(Collections.singletonList(level3), OptionalInt.empty()));

        List<ConfigSource> result = top.getConfigSources(new SimpleConfigSourceContext());

        // The result must contain only the leaf (all wrappers are stripped)
        assertEquals(1, result.size());
        assertSame(leaf, result.get(0));
    }
}
