package io.smallrye.config;
import io.smallrye.config.ConfigValue;


import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class ConfigurableConfigSourceTest {

    // ------------------------------------------------------------------------
    // Simple stub implementations used only for testing
    // ------------------------------------------------------------------------

    /** Minimal {@link ConfigSource} implementation. */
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /** Minimal {@link ConfigSourceContext} implementation – methods are not used by the
     *  class under test, so they return harmless defaults. */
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

    /** Minimal {@link ConfigSourceFactory} implementation that allows us to control
     *  the iterable of {@link ConfigSource}s and the optional priority. */
    private static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final Iterable<ConfigSource> sources;
        private final OptionalInt priority; // empty means “no priority”

        SimpleConfigSourceFactory(Iterable<ConfigSource> sources, OptionalInt priority) {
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

    // ------------------------------------------------------------------------
    // Tests for the trivial pass‑through methods
    // ------------------------------------------------------------------------

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        assertTrue(cs.getProperties().isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        assertTrue(cs.getPropertyNames().isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        assertNull(cs.getValue("any.key"));
    }

    // ------------------------------------------------------------------------
    // Tests for name and ordinal handling
    // ------------------------------------------------------------------------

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
        assertEquals(MyFactory.class.getName(), cs.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.of(250)   // explicit priority
        );
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        assertEquals(250, cs.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.empty()   // no priority supplied
        );
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        // ConfigSource.DEFAULT_ORDINAL is defined by the MicroProfile Config API (value 100)
        assertEquals(ConfigSource.DEFAULT_ORDINAL, cs.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        assertSame(factory, cs.getFactory());
    }

    // ------------------------------------------------------------------------
    // Tests for recursive flattening of ConfigurableConfigSource instances
    // ------------------------------------------------------------------------

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // Leaf config sources (non‑configurable)
        SimpleConfigSource leaf1 = new SimpleConfigSource("leaf1", 100, Collections.singletonMap("a", "1"));
        SimpleConfigSource leaf2 = new SimpleConfigSource("leaf2", 100, Collections.singletonMap("b", "2"));

        // Inner ConfigurableConfigSource that wraps leaf2
        SimpleConfigSourceFactory innerFactory = new SimpleConfigSourceFactory(
                Collections.singletonList(leaf2),
                OptionalInt.empty()
        );
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns leaf1 and the inner ConfigurableConfigSource
        List<ConfigSource> outerList = new ArrayList<>();
        outerList.add(leaf1);
        outerList.add(innerConfigurable);
        SimpleConfigSourceFactory outerFactory = new SimpleConfigSourceFactory(
                outerList,
                OptionalInt.empty()
        );

        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);
        ConfigSourceContext context = new SimpleConfigSourceContext();

        List<ConfigSource> result = outerConfigurable.getConfigSources(context);

        // Expect the result list to contain leaf1 and leaf2, in the order they appear after flattening
        assertEquals(2, result.size());
        assertTrue(result.contains(leaf1));
        assertTrue(result.contains(leaf2));
        // Ensure no ConfigurableConfigSource instances remain in the result
        for (ConfigSource cs : result) {
            assertFalse(cs instanceof ConfigurableConfigSource);
        }
    }

    @Test
    public void testGetConfigSourcesHandlesEmptyIterableGracefully() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);
        ConfigSourceContext context = new SimpleConfigSourceContext();

        List<ConfigSource> result = cs.getConfigSources(context);
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
