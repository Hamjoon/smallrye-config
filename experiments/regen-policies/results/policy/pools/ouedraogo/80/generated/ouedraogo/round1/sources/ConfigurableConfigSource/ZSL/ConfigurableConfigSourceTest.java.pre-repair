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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSourceTest {

    /* -----------------------------------------------------------
     * Helper implementations – these are simple concrete classes
     * that implement the library interfaces without using any
     * external mocking framework.
     * ----------------------------------------------------------- */

    /** Simple {@link ConfigSource} used in tests. */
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
    }

    /** Simple {@link ConfigSourceFactory} used in tests. */
    private static class SimpleFactory implements ConfigSourceFactory {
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

    /** Minimal {@link ConfigSourceContext} – not used by the class under test. */
    private static class SimpleContext implements ConfigSourceContext {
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

    /* -----------------------------------------------------------
     * Tests for the simple delegation methods
     * ----------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Map<String, String> props = source.getProperties();
        assertNotNull("Properties map must not be null", props);
        assertTrue("Properties map must be empty", props.isEmpty());

        // Ensure a fresh empty map is returned each call
        props.put("key", "value");
        Map<String, String> secondCall = source.getProperties();
        assertTrue("Second call must return a new empty map", secondCall.isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Set<String> names = source.getPropertyNames();
        assertNotNull("Property names set must not be null", names);
        assertTrue("Property names set must be empty", names.isEmpty());

        // Mutate the returned set and verify it does not affect subsequent calls
        names.add("someName");
        Set<String> secondCall = source.getPropertyNames();
        assertTrue("Second call must return a new empty set", secondCall.isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull("getValue must always return null", source.getValue("any.key"));
        assertNull("getValue must always return null for another key", source.getValue("another.key"));
    }

    @Test
    public void testGetNameUsesFactoryClassName() {
        class MyFactory implements ConfigSourceFactory {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }
        }

        ConfigSourceFactory factory = new MyFactory();
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Factory class name should be used as config source name",
                MyFactory.class.getName(),
                source.getName());
    }

    @Test
    public void testGetOrdinalWithExplicitPriority() {
        SimpleFactory factoryWithPriority = new SimpleFactory(Collections.emptyList(), OptionalInt.of(250));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factoryWithPriority);
        assertEquals("Ordinal should reflect factory's explicit priority", 250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenNoPriority() {
        SimpleFactory factoryWithoutPriority = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factoryWithoutPriority);
        assertEquals("Ordinal should fall back to ConfigSource.DEFAULT_ORDINAL",
                ConfigSource.DEFAULT_ORDINAL,
                source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame("getFactory should return the exact instance passed to the constructor", factory, source.getFactory());
    }

    /* -----------------------------------------------------------
     * Tests for recursive getConfigSources handling
     * ----------------------------------------------------------- */

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // leaf regular config sources
        SimpleConfigSource leaf1 = new SimpleConfigSource("leaf1", 100, Collections.emptyMap());
        SimpleConfigSource leaf2 = new SimpleConfigSource("leaf2", 100, Collections.emptyMap());

        // inner factory that returns leaf2
        SimpleFactory innerFactory = new SimpleFactory(
                Collections.singletonList(leaf2),
                OptionalInt.empty()
        );
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // outer factory returns inner ConfigurableConfigSource and leaf1
        SimpleFactory outerFactory = new SimpleFactory(
                Arrays.asList(innerConfigurable, leaf1),
                OptionalInt.empty()
        );
        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);

        List<ConfigSource> result = outerConfigurable.getConfigSources(new SimpleContext());

        // Expected flattening order: leaf2 (from inner) then leaf1 (from outer)
        assertThat("Result list size", result, hasSize(2));
        assertThat("Result contains leaf2 and leaf1 (any order)",
                result,
                containsInAnyOrder(leaf2, leaf1));
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyListWhenFactoryProvidesNone() {
        SimpleFactory emptyFactory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = source.getConfigSources(new SimpleContext());
        assertTrue("Result should be an empty list", result.isEmpty());
    }
}
