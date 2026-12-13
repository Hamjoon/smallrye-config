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

    /* ----------------------------------------------------------------------
     * Helper implementations – they are simple concrete classes that fulfil
     * the interfaces required by ConfigurableConfigSource.  No external
     * libraries or mocking frameworks are used.
     * ---------------------------------------------------------------------- */

    /** Minimal ConfigSource used in tests that are not interested in its behaviour. */
    static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;

        DummyConfigSource(String name, int ordinal) {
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

    /** Simple ConfigSourceFactory that returns a pre‑defined iterable and a
     *  configurable priority. */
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

    /** Minimal ConfigSourceContext – only the methods required by the
     *  factories are implemented; the rest throw UnsupportedOperationException. */
    static class DummyContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            throw new UnsupportedOperationException();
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
     * 1. Basic contract tests – empty collections and null return values.
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Map<String, String> props = source.getProperties();
        assertNotNull("Map must not be null", props);
        assertTrue("Map should be empty", props.isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Set<String> names = source.getPropertyNames();
        assertNotNull("Set must not be null", names);
        assertTrue("Set should be empty", names.isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull("getValue must always return null", source.getValue("any.key"));
    }

    /* ----------------------------------------------------------------------
     * 2. Name and ordinal handling.
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetNameReflectsFactoryClassName() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Factory class name should be used as source name",
                factory.getClass().getName(),
                source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal should come from factory priority", 250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal should fall back to ConfigSource.DEFAULT_ORDINAL",
                ConfigSource.DEFAULT_ORDINAL,
                source.getOrdinal());
    }

    /* ----------------------------------------------------------------------
     * 3. Accessor for the underlying factory.
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetFactoryReturnsOriginalInstance() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame("getFactory should return the same instance passed to the constructor", factory, source.getFactory());
    }

    /* ----------------------------------------------------------------------
     * 4. getConfigSources – flattening of nested ConfigurableConfigSource instances.
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableConfigSource() {
        // ----- inner (deep) factory producing a single simple ConfigSource -----
        DummyConfigSource leaf = new DummyConfigSource("leaf-source", 150);
        SimpleFactory leafFactory = new SimpleFactory(Collections.singletonList(leaf), OptionalInt.empty());
        ConfigurableConfigSource leafConfigurable = new ConfigurableConfigSource(leafFactory);

        // ----- middle factory returns the leaf ConfigurableConfigSource -----
        SimpleFactory middleFactory = new SimpleFactory(Collections.singletonList(leafConfigurable), OptionalInt.empty());

        // ----- top‑level factory returns two sources:
        //   1) a plain DummyConfigSource (top‑level)
        //   2) a ConfigurableConfigSource that itself wraps the middle factory
        DummyConfigSource top = new DummyConfigSource("top-source", 100);
        ConfigurableConfigSource middleConfigurable = new ConfigurableConfigSource(middleFactory);
        List<ConfigSource> topSources = Arrays.asList(top, middleConfigurable);
        SimpleFactory topFactory = new SimpleFactory(topSources, OptionalInt.empty());

        ConfigurableConfigSource underTest = new ConfigurableConfigSource(topFactory);
        List<ConfigSource> result = underTest.getConfigSources(new DummyContext());

        // Expected: top + leaf (the ConfigurableConfigSource instances themselves are removed)
        assertEquals("Result list size should be 2 (top + leaf)", 2, result.size());
        assertTrue("Result must contain the top level source", result.contains(top));
        assertTrue("Result must contain the leaf source", result.contains(leaf));
        // Ensure no ConfigurableConfigSource instances are present in the final list
        for (ConfigSource cs : result) {
            assertFalse("Result must not contain ConfigurableConfigSource instances",
                    cs instanceof ConfigurableConfigSource);
        }
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyListWhenFactoryProvidesNone() {
        SimpleFactory emptyFactory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = source.getConfigSources(new DummyContext());
        assertNotNull("Result list must not be null", result);
        assertTrue("Result list should be empty when factory returns no sources", result.isEmpty());
    }
}
