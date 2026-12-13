package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSourceTest {

    /* ----------------------------------------------------------------------
     * Helper / dummy implementations
     * ---------------------------------------------------------------------- */

    /** Simple ConfigSource that returns fixed values. */
    private static class DummyConfigSource implements ConfigSource {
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

    /** Factory that can be configured with a list of ConfigSources and an optional priority. */
    private static class SimpleFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority;

        SimpleFactory(List<ConfigSource> sources, OptionalInt priority) {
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

    /** Minimal ConfigSourceContext – not used by the current tests, but required for the API. */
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

    /* ----------------------------------------------------------------------
     * 1. Public method signatures (extracted for documentation)
     * ---------------------------------------------------------------------- */
    // public Map<String,String> getProperties()
    // public Set<String> getPropertyNames()
    // public String getValue(String propertyName)
    // public String getName()
    // public int getOrdinal()

    /* ----------------------------------------------------------------------
     * Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNotNull(source.getProperties());
        assertTrue(source.getProperties().isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNotNull(source.getPropertyNames());
        assertTrue(source.getPropertyNames().isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull(source.getValue("any.key"));
        assertNull(source.getValue(null)); // edge case: null argument
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(factory.getClass().getName(), source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // ConfigSource.DEFAULT_ORDINAL is defined in the MP Config API (usually 100)
        assertEquals(ConfigSource.DEFAULT_ORDINAL, source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame(factory, source.getFactory());
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / recursive tests for getConfigSources (package‑private)
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConfigSourcesReturnsEmptyListWhenFactoryProvidesNone() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        List<ConfigSource> result = source.getConfigSources(new DummyContext());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // innermost dummy source
        DummyConfigSource leaf = new DummyConfigSource("leaf", 300, Collections.singletonMap("k", "v"));

        // ConfigurableConfigSource that wraps the leaf
        ConfigurableConfigSource middle = new ConfigurableConfigSource(
                new SimpleFactory(Collections.singletonList(leaf), OptionalInt.empty()));

        // Top‑level factory returns the "middle" ConfigurableConfigSource plus another independent source
        DummyConfigSource other = new DummyConfigSource("other", 200, Collections.emptyMap());

        SimpleFactory topFactory = new SimpleFactory(
                Arrays.asList(middle, other), OptionalInt.empty());

        ConfigurableConfigSource top = new ConfigurableConfigSource(topFactory);

        List<ConfigSource> flattened = top.getConfigSources(new DummyContext());

        // Expected order: leaf (extracted from middle), other
        assertThat(flattened, containsInAnyOrder(leaf, other));
        assertEquals(2, flattened.size());
    }

    @Test
    public void testGetConfigSourcesHandlesMixedConfigurableAndPlainSources() {
        DummyConfigSource plain1 = new DummyConfigSource("plain1", 100, Collections.emptyMap());
        DummyConfigSource plain2 = new DummyConfigSource("plain2", 110, Collections.emptyMap());

        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(
                new SimpleFactory(Collections.singletonList(plain2), OptionalInt.empty()));

        SimpleFactory factory = new SimpleFactory(
                Arrays.asList(plain1, innerConfigurable), OptionalInt.empty());

        ConfigurableConfigSource root = new ConfigurableConfigSource(factory);

        List<ConfigSource> result = root.getConfigSources(new DummyContext());

        // Should contain plain1 and plain2, with plain2 extracted from the nested ConfigurableConfigSource
        assertThat(result, containsInAnyOrder(plain1, plain2));
        assertEquals(2, result.size());
    }

    /* ----------------------------------------------------------------------
     * Additional edge‑case: factory returning null iterable (should be handled gracefully)
     * ---------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testGetConfigSourcesThrowsWhenFactoryReturnsNullIterable() {
        ConfigSourceFactory badFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return null; // illegal per contract – we expect NPE when iterated
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.empty();
            }
        };
        ConfigurableConfigSource source = new ConfigurableConfigSource(badFactory);
        // This call will trigger the NPE inside the for‑each loop
        source.getConfigSources(new DummyContext());
    }
}
