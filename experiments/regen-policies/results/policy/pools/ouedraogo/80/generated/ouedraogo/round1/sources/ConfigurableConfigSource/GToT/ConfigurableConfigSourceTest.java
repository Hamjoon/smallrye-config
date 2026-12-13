package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSourceTest {

    /* -------------------------------------------------
     * Helper stub implementations used by the tests
     * ------------------------------------------------- */

    /** Minimal ConfigSource implementation that returns a fixed name, ordinal and a map of properties. */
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
            return new HashMap<>(properties);
        }

        @Override
        public Set<String> getPropertyNames() {
            return new HashSet<>(properties.keySet());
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

    /** Minimal ConfigSourceContext – only the methods required by the factories are needed. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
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

    /** Simple ConfigSourceFactory that can be configured with a list of ConfigSources and an optional priority. */
    private static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority;

        SimpleConfigSourceFactory(List<ConfigSource> sources, OptionalInt priority) {
            this.sources = sources;
            this.priority = priority;
        }

        SimpleConfigSourceFactory(List<ConfigSource> sources) {
            this(sources, OptionalInt.empty());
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

    /* -------------------------------------------------
     * 1. Tests for getProperties()
     * ------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyMutableMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        Map<String, String> props1 = source.getProperties();
        Map<String, String> props2 = source.getProperties();

        // Should be empty initially
        assertTrue(props1.isEmpty());

        // Each call must return a new instance (mutating one must not affect the other)
        props1.put("key", "value");
        assertFalse(props1.isEmpty());
        assertTrue(props2.isEmpty());
    }

    /* -------------------------------------------------
     * 2. Tests for getPropertyNames()
     * ------------------------------------------------- */

    @Test
    public void testGetPropertyNamesReturnsEmptyMutableSet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        Set<String> names1 = source.getPropertyNames();
        Set<String> names2 = source.getPropertyNames();

        assertTrue(names1.isEmpty());

        names1.add("someName");
        assertFalse(names1.isEmpty());
        assertTrue(names2.isEmpty());
    }

    /* -------------------------------------------------
     * 3. Tests for getValue(String)
     * ------------------------------------------------- */

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        assertNull(source.getValue("any.property"));
        assertNull(source.getValue(null)); // null argument is allowed – still returns null
    }

    /* -------------------------------------------------
     * 4. Tests for getName()
     * ------------------------------------------------- */

    @Test
    public void testGetNameReflectsFactoryClassName() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(factory.getClass().getName(), source.getName());
    }

    /* -------------------------------------------------
     * 5. Tests for getOrdinal()
     * ------------------------------------------------- */

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        SimpleConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList(), OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        SimpleConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // ConfigSource.DEFAULT_ORDINAL is defined in the MicroProfile ConfigSource interface (value 100)
        assertEquals(ConfigSource.DEFAULT_ORDINAL, source.getOrdinal());
    }

    /* -------------------------------------------------
     * 6. Tests for getFactory() (package‑private)
     * ------------------------------------------------- */

    @Test
    public void testGetFactoryReturnsSameInstanceProvidedInConstructor() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // getFactory() is package‑private, we can call it from the same package
        assertSame(factory, source.getFactory());
    }

    /* -------------------------------------------------
     * 7. Tests for getConfigSources(ConfigSourceContext)
     * ------------------------------------------------- */

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // innermost simple source
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100, Collections.singletonMap("k", "v"));

        // inner ConfigurableConfigSource whose factory returns the leaf
        ConfigurableConfigSource inner = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Collections.singletonList(leaf)));

        // outer factory returns the inner ConfigurableConfigSource
        SimpleConfigSourceFactory outerFactory = new SimpleConfigSourceFactory(
                Collections.singletonList(inner));

        ConfigurableConfigSource outer = new ConfigurableConfigSource(outerFactory);

        List<ConfigSource> result = outer.getConfigSources(new SimpleConfigSourceContext());

        // The result must contain the leaf only (flattened)
        assertThat(result, hasSize(1));
        assertSame(leaf, result.get(0));
    }

    @Test
    public void testGetConfigSourcesHandlesMixedList() {
        SimpleConfigSource simple = new SimpleConfigSource("simple", 200, Collections.emptyMap());
        ConfigurableConfigSource nested = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Collections.singletonList(simple)));

        // Factory returns a mix of a plain ConfigSource and a ConfigurableConfigSource
        SimpleConfigSourceFactory factory = new SimpleConfigSourceFactory(
                Arrays.asList(simple, nested));

        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);

        List<ConfigSource> result = source.getConfigSources(new SimpleConfigSourceContext());

        // Expected order: first the plain source, then the flattened result of the nested one (which is the same simple source)
        assertThat(result, hasSize(2));
        assertSame(simple, result.get(0));
        assertSame(simple, result.get(1));
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyListWhenFactoryProvidesNone() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Collections.emptyList()));
        List<ConfigSource> result = source.getConfigSources(new SimpleConfigSourceContext());
        assertTrue(result.isEmpty());
    }
}
