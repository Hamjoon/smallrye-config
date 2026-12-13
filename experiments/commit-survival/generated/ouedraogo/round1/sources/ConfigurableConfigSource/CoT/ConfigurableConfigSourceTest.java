package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class ConfigurableConfigSourceTest {

    /* ----------------------------------------------------------------------
     * Helper stub implementations
     * ---------------------------------------------------------------------- */

    /** Simple ConfigSource that returns fixed values */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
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

    /** Simple ConfigSourceFactory that returns a predefined iterable and an optional priority */
    static class SimpleFactory implements ConfigSourceFactory {
        private final Iterable<ConfigSource> sources;
        private final OptionalInt priority;   // may be empty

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

    /** Minimal ConfigSourceContext – only the methods required by the stubs are used */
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

    /* ----------------------------------------------------------------------
     * Public methods of ConfigurableConfigSource (extracted)
     *
     *  public ConfigurableConfigSource(ConfigSourceFactory factory)
     *  public Map<String,String> getProperties()
     *  public Set<String> getPropertyNames()
     *  public String getValue(String propertyName)
     *  public String getName()
     *  public int getOrdinal()
     * ---------------------------------------------------------------------- */

    /** 1. Constructor – null factory should throw NPE (as per typical contract) */
    @Test(expected = NullPointerException.class)
    public void constructor_nullFactory_throwsNPE() {
        new ConfigurableConfigSource(null);
    }

    /** 2. getName() should return the concrete factory class name */
    @Test
    public void getName_returnsFactoryClassName() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(factory.getClass().getName(), source.getName());
    }

    /** 3. getOrdinal() – when factory provides a priority */
    @Test
    public void getOrdinal_withFactoryPriority_returnsPriority() {
        int expected = 250;
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.of(expected));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(expected, source.getOrdinal());
    }

    /** 4. getOrdinal() – when factory does NOT provide a priority, default is used */
    @Test
    public void getOrdinal_withoutFactoryPriority_returnsDefault() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // ConfigSource.DEFAULT_ORDINAL is defined as 100 in the MicroProfile spec
        int defaultOrdinal = ConfigSource.DEFAULT_ORDINAL;
        assertEquals(defaultOrdinal, source.getOrdinal());
    }

    /** 5. getValue(String) always returns null in the current implementation */
    @Test
    public void getValue_alwaysReturnsNull() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertNull(source.getValue("any.key"));
        assertNull(source.getValue(""));
        assertNull(source.getValue(null));
    }

    /** 6. getProperties() returns an empty map (new HashMap each call) */
    @Test
    public void getProperties_returnsEmptyMap() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        Map<String, String> props = source.getProperties();
        assertTrue(props.isEmpty());
        // Ensure a new instance is created each time (mutating one does not affect the other)
        props.put("k", "v");
        assertTrue(source.getProperties().isEmpty());
    }

    /** 7. getPropertyNames() returns an empty set */
    @Test
    public void getPropertyNames_returnsEmptySet() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        Set<String> names = source.getPropertyNames();
        assertTrue(names.isEmpty());
    }

    /** 8. getConfigSources – should flatten nested ConfigurableConfigSource instances */
    @Test
    public void getConfigSources_flattensNestedConfigurableSources() {
        // Inner simple source that will be returned
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100, Collections.emptyMap());

        // Inner ConfigurableConfigSource that itself returns the leaf
        ConfigSourceFactory innerFactory = new SimpleFactory(
                Collections.singletonList(leaf), OptionalInt.empty());
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns a mix: one regular source and the inner ConfigurableConfigSource
        SimpleConfigSource regular = new SimpleConfigSource("regular", 200, Collections.emptyMap());
        ConfigSourceFactory outerFactory = new SimpleFactory(
                Arrays.asList(regular, innerConfigurable), OptionalInt.empty());

        ConfigurableConfigSource outer = new ConfigurableConfigSource(outerFactory);

        List<ConfigSource> result = outer.getConfigSources(new SimpleContext());

        // Expect both regular and leaf (flattened) – total 2 items
        assertEquals(2, result.size());
        assertTrue(result.contains(regular));
        assertTrue(result.contains(leaf));
        // The inner ConfigurableConfigSource itself must NOT appear in the final list
        assertFalse(result.contains(innerConfigurable));
    }

    /** 9. getConfigSources – empty iterable from factory yields empty list */
    @Test
    public void getConfigSources_emptyIterable_returnsEmptyList() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        List<ConfigSource> result = source.getConfigSources(new SimpleContext());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    /** 10. getFactory() – package‑private accessor returns the exact factory instance */
    @Test
    public void getFactory_returnsProvidedFactory() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // Because the test class is in the same package, we can call the package‑private method
        assertSame(factory, source.getFactory());
    }
}
