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
import java.util.Iterator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSourceTest {

    /* ----------------------------------------------------------------------
     * Helper / stub implementations
     * ---------------------------------------------------------------------- */

    /** A minimal {@link ConfigSource} implementation that returns fixed values. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(props);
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

    /** A stub {@link ConfigSourceContext}. Only the methods exercised by the SUT are needed. */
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

    /** Simple {@link ConfigSourceFactory} that returns a supplied iterable and an optional priority. */
    private static class SimpleFactory implements ConfigSourceFactory {
        private final Iterable<ConfigSource> configSources;
        private final OptionalInt priority; // may be empty

        SimpleFactory(Iterable<ConfigSource> configSources, OptionalInt priority) {
            this.configSources = configSources;
            this.priority = priority;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            return configSources;
        }

        @Override
        public OptionalInt getPriority() {
            return priority;
        }
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (including signatures) of ConfigurableConfigSource
     * ---------------------------------------------------------------------- */
    // public ConfigurableConfigSource(ConfigSourceFactory factory)
    // public Map<String,String> getProperties()
    // public Set<String> getPropertyNames()
    // public String getValue(String propertyName)
    // public String getName()
    // public int getOrdinal()

    /* ----------------------------------------------------------------------
     * Basic functional tests
     * ---------------------------------------------------------------------- */

    @Test
    public void constructor_shouldStoreFactory() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame("Factory returned by getFactory() must be the same instance passed to the constructor",
                factory, source.getFactory());
    }

    @Test
    public void getName_shouldReturnFactoryClassName() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(factory.getClass().getName(), source.getName());
    }

    @Test
    public void getOrdinal_withPriorityProvided_shouldReturnThatPriority() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(250, source.getOrdinal());
    }

    @Test
    public void getOrdinal_withoutPriority_shouldReturnDefaultOrdinal() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // ConfigSource interface defines DEFAULT_ORDINAL; use it for comparison
        assertEquals(ConfigSource.DEFAULT_ORDINAL, source.getOrdinal());
    }

    @Test
    public void getProperties_shouldReturnEmptyMapAndNeverBeSameInstance() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Map<String, String> first = source.getProperties();
        Map<String, String> second = source.getProperties();

        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());
        assertNotSame("Each call should return a new map instance", first, second);
    }

    @Test
    public void getPropertyNames_shouldReturnEmptySetAndNeverBeSameInstance() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Set<String> first = source.getPropertyNames();
        Set<String> second = source.getPropertyNames();

        assertTrue(first.isEmpty());
        assertTrue(second.isEmpty());
        assertNotSame("Each call should return a new set instance", first, second);
    }

    @Test
    public void getValue_alwaysReturnsNull_evenForNonNullKey() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull(source.getValue("any.key"));
    }

    @Test
    public void getValue_withNullArgumentShouldReturnNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull(source.getValue(null));
    }

    /* ----------------------------------------------------------------------
     * Edge‑case / recursion tests for getConfigSources (package‑private)
     * ---------------------------------------------------------------------- */

    @Test
    public void getConfigSources_flatListReturnedByFactory_isPreserved() {
        SimpleConfigSource cs1 = new SimpleConfigSource("source1", 100, Collections.emptyMap());
        SimpleConfigSource cs2 = new SimpleConfigSource("source2", 200, Collections.emptyMap());

        ConfigSourceFactory factory = new SimpleFactory(Arrays.asList(cs1, cs2), OptionalInt.empty());

        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        List<ConfigSource> result = source.getConfigSources(new SimpleConfigSourceContext());

        assertThat(result, contains(cs1, cs2));
    }

    @Test
    public void getConfigSources_nestedConfigurableSources_areFlattened() {
        // innermost simple source
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 300, Collections.emptyMap());

        // inner ConfigurableConfigSource that returns the leaf
        ConfigSourceFactory innerFactory = new SimpleFactory(Collections.singletonList(leaf), OptionalInt.empty());
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // outer factory returns the inner configurable *and* another simple source
        SimpleConfigSource other = new SimpleConfigSource("other", 400, Collections.emptyMap());
        ConfigSourceFactory outerFactory = new SimpleFactory(Arrays.asList(innerConfigurable, other), OptionalInt.empty());

        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);
        List<ConfigSource> result = outerConfigurable.getConfigSources(new SimpleConfigSourceContext());

        // Expect the leaf and the other source, in that order
        assertThat(result, contains(leaf, other));
    }

    @Test
    public void getConfigSources_deeplyNestedConfigurableSources_areAllFlattenedInOrder() {
        // leaf sources
        SimpleConfigSource leafA = new SimpleConfigSource("leafA", 10, Collections.emptyMap());
        SimpleConfigSource leafB = new SimpleConfigSource("leafB", 20, Collections.emptyMap());

        // level 2 configurable (contains leafA)
        ConfigurableConfigSource level2 = new ConfigurableConfigSource(
                new SimpleFactory(Collections.singletonList(leafA), OptionalInt.empty()));

        // level 1 configurable (contains level2 and leafB)
        ConfigurableConfigSource level1 = new ConfigurableConfigSource(
                new SimpleFactory(Arrays.asList(level2, leafB), OptionalInt.empty()));

        // top‑level factory returns only level1
        ConfigurableConfigSource top = new ConfigurableConfigSource(
                new SimpleFactory(Collections.singletonList(level1), OptionalInt.empty()));

        List<ConfigSource> result = top.getConfigSources(new SimpleConfigSourceContext());

        // Expected order: leafA, leafB
        assertThat(result, contains(leafA, leafB));
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks
     * ---------------------------------------------------------------------- */

    @Test
    public void getFactory_isPackagePrivateButAccessibleWithinSamePackage() {
        ConfigSourceFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // Direct call – compilation succeeds because test class is in the same package
        assertSame(factory, source.getFactory());
    }
}
