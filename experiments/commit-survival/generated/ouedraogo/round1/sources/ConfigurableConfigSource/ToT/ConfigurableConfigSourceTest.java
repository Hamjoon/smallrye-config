package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableConfigSource}.
 *
 * The tests use only the public contracts shown in the problem statement.
 * No external mocking frameworks are used – concrete test doubles are
 * provided as inner classes.
 */
public class ConfigurableConfigSourceTest {

    /* --------------------------------------------------------------------- */
    /*  Test doubles                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal {@link ConfigSource} implementation used in the tests.
     */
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

    /**
     * Simple {@link ConfigSourceFactory} implementation.
     */
    private static class SimpleFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority; // may be empty

        SimpleFactory(List<ConfigSource> sources, OptionalInt priority) {
            this.sources = sources;
            this.priority = priority;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            // The context is not needed for these tests.
            return sources;
        }

        @Override
        public OptionalInt getPriority() {
            return priority;
        }
    }

    /**
     * Very small {@link ConfigSourceContext} stub – only the methods required
     * by the API are implemented, returning empty / null values.
     */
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

    /* --------------------------------------------------------------------- */
    /*  Tests for the public API                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource subject = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Map<String, String> props = subject.getProperties();
        assertNotNull(props);
        assertTrue("Expected empty map", props.isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource subject = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        Set<String> names = subject.getPropertyNames();
        assertNotNull(names);
        assertTrue("Expected empty set", names.isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource subject = new ConfigurableConfigSource(new SimpleFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull("getValue should always return null", subject.getValue("any.key"));
        assertNull("getValue should return null for null argument as well", subject.getValue(null));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource subject = new ConfigurableConfigSource(factory);
        assertEquals("Factory class name must be returned", SimpleFactory.class.getName(), subject.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.of(250));
        ConfigurableConfigSource subject = new ConfigurableConfigSource(factory);
        assertEquals(250, subject.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource subject = new ConfigurableConfigSource(factory);
        // ConfigSource.DEFAULT_ORDINAL is defined in the MicroProfile API (value 100)
        assertEquals(ConfigSource.DEFAULT_ORDINAL, subject.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsTheSameInstance() {
        SimpleFactory factory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource subject = new ConfigurableConfigSource(factory);
        assertSame("getFactory must return the same instance passed to the constructor", factory, subject.getFactory());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for the recursive getConfigSources method                     */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetConfigSourcesFlattensSingleLevel() {
        // A non‑Configurable ConfigSource returned by the factory.
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100, Collections.singletonMap("k", "v"));
        SimpleFactory leafFactory = new SimpleFactory(Collections.singletonList(leaf), OptionalInt.empty());

        ConfigurableConfigSource subject = new ConfigurableConfigSource(leafFactory);
        List<ConfigSource> result = subject.getConfigSources(new SimpleContext());

        assertThat(result, contains(leaf));
    }

    @Test
    public void testGetConfigSourcesRecursivelyFlattensNestedConfigurableSources() {
        // Level 2 leaf
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100, Collections.singletonMap("deep", "value"));
        SimpleFactory leafFactory = new SimpleFactory(Collections.singletonList(leaf), OptionalInt.empty());

        // Level 1 ConfigurableConfigSource wrapping leafFactory
        ConfigurableConfigSource level1 = new ConfigurableConfigSource(leafFactory);
        SimpleFactory level1Factory = new SimpleFactory(Collections.singletonList(level1), OptionalInt.empty());

        // Top‑level ConfigurableConfigSource wrapping level1Factory
        ConfigurableConfigSource top = new ConfigurableConfigSource(level1Factory);
        SimpleFactory topFactory = new SimpleFactory(Collections.singletonList(top), OptionalInt.empty());

        ConfigurableConfigSource subject = new ConfigurableConfigSource(topFactory);
        List<ConfigSource> result = subject.getConfigSources(new SimpleContext());

        // The result must contain only the *leaf* ConfigSource, in order.
        assertThat("Flattened list must contain exactly one element", result, hasSize(1));
        assertSame("The element must be the original leaf", leaf, result.get(0));
    }

    @Test
    public void testGetConfigSourcesMixesConfigurableAndPlainSources() {
        // Plain source A
        SimpleConfigSource a = new SimpleConfigSource("A", 100, Collections.emptyMap());

        // Plain source B (will be nested inside a ConfigurableConfigSource)
        SimpleConfigSource b = new SimpleConfigSource("B", 200, Collections.emptyMap());
        SimpleFactory bFactory = new SimpleFactory(Collections.singletonList(b), OptionalInt.empty());
        ConfigurableConfigSource nested = new ConfigurableConfigSource(bFactory);

        // Top factory returns A and the nested ConfigurableConfigSource
        SimpleFactory topFactory = new SimpleFactory(Arrays.asList(a, nested), OptionalInt.empty());

        ConfigurableConfigSource subject = new ConfigurableConfigSource(topFactory);
        List<ConfigSource> result = subject.getConfigSources(new SimpleContext());

        // Expected order: A, then B (flattened)
        assertThat(result, contains(a, b));
    }

    @Test
    public void testGetConfigSourcesWithEmptyFactoryReturnsEmptyList() {
        SimpleFactory emptyFactory = new SimpleFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource subject = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = subject.getConfigSources(new SimpleContext());
        assertTrue("Result should be empty when factory provides no sources", result.isEmpty());
    }

    @Test
    public void testGetConfigSourcesDoesNotModifyOriginalFactoryList() {
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 100, Collections.emptyMap());
        SimpleFactory leafFactory = new SimpleFactory(Collections.singletonList(leaf), OptionalInt.empty());

        ConfigurableConfigSource subject = new ConfigurableConfigSource(leafFactory);
        List<ConfigSource> before = new ArrayList<>();
        leafFactory.getConfigSources(new SimpleContext()).forEach(before::add);

        // invoke method under test
        subject.getConfigSources(new SimpleContext());

        // Ensure the factory's iterable was not altered
        List<ConfigSource> after = new ArrayList<>();
        leafFactory.getConfigSources(new SimpleContext()).forEach(after::add);
        assertEquals("Factory iterable must remain unchanged", before, after);
    }
}
