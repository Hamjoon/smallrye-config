package io.smallrye.config;

import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.OptionalInt;

/**
 * Unit tests for {@link ConfigurableConfigSource}.
 *
 * The tests use only concrete implementations created inside this file
 * (no external mocking of library interfaces) and cover every public
 * method of the class.
 */
public class ConfigurableConfigSourceTest {

    // ------------------------------------------------------------------------
    // Helper concrete implementations
    // ------------------------------------------------------------------------

    /** Simple {@link ConfigSource} implementation that returns fixed values. */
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

    /** Simple {@link ConfigSourceFactory} implementation used in tests. */
    private static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final Iterable<ConfigSource> sources;
        private final OptionalInt priority;

        SimpleConfigSourceFactory(Iterable<ConfigSource> sources, OptionalInt priority) {
            this.sources = sources;
            this.priority = priority;
        }

        SimpleConfigSourceFactory(Iterable<ConfigSource> sources) {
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

    /** Minimal {@link ConfigSourceContext} implementation – not used by the class under test. */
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

    // ------------------------------------------------------------------------
    // Tests for the simple delegating methods
    // ------------------------------------------------------------------------

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        Map<String, String> props = source.getProperties();
        assertNotNull("Map must never be null", props);
        assertTrue("Map must be empty", props.isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        Set<String> names = source.getPropertyNames();
        assertNotNull("Set must never be null", names);
        assertTrue("Set must be empty", names.isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        assertNull("getValue should always return null", source.getValue("any.key"));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Factory class name must be used as config source name",
                factory.getClass().getName(),
                source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList(),
                OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal must reflect factory's supplied priority", 250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenNoPriority() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // ConfigSource.DEFAULT_ORDINAL is defined in the MP Config API (normally 100)
        int expectedDefault = ConfigSource.DEFAULT_ORDINAL;
        assertEquals("Ordinal must fall back to ConfigSource.DEFAULT_ORDINAL", expectedDefault, source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsExactInstanceProvided() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame("getFactory must return the same instance passed to constructor", factory, source.getFactory());
    }

    // ------------------------------------------------------------------------
    // Tests for getConfigSources – recursion and flattening logic
    // ------------------------------------------------------------------------

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // Leaf config sources
        ConfigSource leafA = new SimpleConfigSource("leafA", 100, Collections.singletonMap("a", "1"));
        ConfigSource leafB = new SimpleConfigSource("leafB", 200, Collections.singletonMap("b", "2"));
        ConfigSource leafC = new SimpleConfigSource("leafC", 300, Collections.singletonMap("c", "3"));

        // Inner ConfigurableConfigSource that wraps leafB and leafC
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Arrays.asList(leafB, leafC)));

        // Outer factory returns: leafA, inner ConfigurableConfigSource, and another leaf (leafA again for diversity)
        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Arrays.asList(leafA, innerConfigurable)));

        // The instance under test is the outer ConfigurableConfigSource.
        List<ConfigSource> result = outerConfigurable.getConfigSources(new SimpleConfigSourceContext());

        // Expected order: leafA, leafB, leafC (flattened)
        assertThat("Result list must contain exactly three ConfigSource objects", result, hasSize(3));
        assertThat("First element must be leafA", result.get(0).getName(), is("leafA"));
        assertThat("Second element must be leafB", result.get(1).getName(), is("leafB"));
        assertThat("Third element must be leafC", result.get(2).getName(), is("leafC"));
    }

    @Test
    public void testGetConfigSourcesHandlesMultipleNestedConfigurableSources() {
        // Create a chain: outer -> middle -> inner -> leaf
        ConfigSource leaf = new SimpleConfigSource("leaf", 400, Collections.emptyMap());

        ConfigurableConfigSource inner = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Collections.singletonList(leaf)));

        ConfigurableConfigSource middle = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Collections.singletonList(inner)));

        ConfigurableConfigSource outer = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Collections.singletonList(middle)));

        List<ConfigSource> result = outer.getConfigSources(new SimpleConfigSourceContext());

        assertThat("Flattened list must contain exactly one leaf ConfigSource", result, hasSize(1));
        assertThat("The leaf ConfigSource must be present", result.get(0).getName(), is("leaf"));
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyListWhenFactoryProvidesNone() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(Collections.emptyList()));
        List<ConfigSource> result = source.getConfigSources(new SimpleConfigSourceContext());
        assertNotNull("Result must never be null", result);
        assertTrue("Result must be empty when factory returns no sources", result.isEmpty());
    }
}
