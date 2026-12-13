package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.OptionalInt;
import java.util.Iterator;

import static org.junit.Assert.*;

public class ConfigurableConfigSourceTest {

    // -------------------------------------------------------------------------
    // Minimal concrete implementations of library interfaces – not mocks
    // -------------------------------------------------------------------------
    static class SimpleConfigSource implements ConfigSource {
        private final String name;

        SimpleConfigSource(String name) {
            this.name = name;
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
            return 0;
        }
    }

    static class SimpleFactory implements ConfigSourceFactory {
        private final Iterable<ConfigSource> sources;
        private final OptionalInt priority;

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

    // -------------------------------------------------------------------------
    // Tests for the trivial methods
    // -------------------------------------------------------------------------

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        Map<String, String> props = source.getProperties();
        assertNotNull(props);
        assertTrue("Properties map should be empty", props.isEmpty());
        assertTrue(props instanceof HashMap);
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        Set<String> names = source.getPropertyNames();
        assertNotNull(names);
        assertTrue("Property names set should be empty", names.isEmpty());
        assertTrue(names instanceof HashSet);
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertNull(source.getValue("any.key"));
        assertNull(source.getValue(""));
        assertNull(source.getValue(null));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        class DummyFactory implements ConfigSourceFactory {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.empty();
            }
        }
        ConfigSourceFactory factory = new DummyFactory();
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(DummyFactory.class.getName(), source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenFactoryHasNoPriority() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(ConfigSource.DEFAULT_ORDINAL, source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsTheSameInstance() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame(factory, source.getFactory());
    }

    // -------------------------------------------------------------------------
    // Tests for the recursive getConfigSources method
    // -------------------------------------------------------------------------

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // leaf (non‑configurable) source
        SimpleConfigSource leaf = new SimpleConfigSource("leaf");

        // factory that produces the leaf
        SimpleFactory leafFactory = new SimpleFactory(Collections.singletonList(leaf), OptionalInt.empty());

        // inner ConfigurableConfigSource that wraps leafFactory
        ConfigurableConfigSource inner = new ConfigurableConfigSource(leafFactory);

        // outer factory returns the inner ConfigurableConfigSource
        SimpleFactory outerFactory = new SimpleFactory(Collections.singletonList(inner), OptionalInt.empty());

        ConfigurableConfigSource outer = new ConfigurableConfigSource(outerFactory);

        List<ConfigSource> result = outer.getConfigSources(new SimpleContext());

        // Expect a single flattened leaf source
        assertEquals(1, result.size());
        assertSame(leaf, result.get(0));
    }

    @Test
    public void testGetConfigSourcesHandlesMixedConfigurableAndRegularSources() {
        SimpleConfigSource regularA = new SimpleConfigSource("regularA");
        SimpleConfigSource regularB = new SimpleConfigSource("regularB");

        // inner configurable that yields regularB
        ConfigurableConfigSource inner = new ConfigurableConfigSource(
                new SimpleFactory(Collections.singletonList(regularB), OptionalInt.empty()));

        // outer factory returns regularA and the inner configurable
        SimpleFactory outerFactory = new SimpleFactory(
                Arrays.asList(regularA, inner), OptionalInt.empty());

        ConfigurableConfigSource outer = new ConfigurableConfigSource(outerFactory);

        List<ConfigSource> result = outer.getConfigSources(new SimpleContext());

        // Expected order: regularA, then regularB (flattened)
        assertEquals(2, result.size());
        assertSame(regularA, result.get(0));
        assertSame(regularB, result.get(1));
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyListWhenFactoryProvidesNone() {
        ConfigSourceFactory emptyFactory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = source.getConfigSources(new SimpleContext());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }
}
