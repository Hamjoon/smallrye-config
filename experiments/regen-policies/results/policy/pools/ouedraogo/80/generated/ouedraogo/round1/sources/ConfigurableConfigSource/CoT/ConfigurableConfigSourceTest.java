package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigValue;


import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceFactory;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSourceTest {

    /* -------------------------------------------------------------
     *  Helper / stub implementations used only for testing purposes
     * ------------------------------------------------------------- */

    /**
     * Minimal {@link ConfigSource} implementation that returns fixed values.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = props != null ? new HashMap<>(props) : Collections.emptyMap();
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

    /**
     * Minimal {@link ConfigSourceContext} implementation – only the methods
     * required by the tests are implemented.
     */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        private final Map<String, ConfigValue> values = new HashMap<>();

        @Override
        public ConfigValue getValue(String name) {
            return values.get(name);
        }

        @Override
        public Iterator<String> iterateNames() {
            return values.keySet().iterator();
        }

        // Default methods from the interface are inherited unchanged.
    }

    /**
     * Simple {@link ConfigSourceFactory} that can be configured with:
     * <ul>
     *   <li>a list of ConfigSource instances to be returned from {@code getConfigSources}</li>
     *   <li>an optional priority (ordinal)</li>
     * </ul>
     */
    private static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority; // may be empty

        SimpleConfigSourceFactory(List<ConfigSource> sources, OptionalInt priority) {
            this.sources = sources != null ? sources : Collections.emptyList();
            this.priority = priority;
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
            // The context is not used for this simple stub.
            return sources;
        }

        @Override
        public OptionalInt getPriority() {
            return priority;
        }
    }

    /* -------------------------------------------------------------
     *  1. List of public methods (including signatures) of ConfigurableConfigSource
     * ------------------------------------------------------------- */
    // public ConfigurableConfigSource(ConfigSourceFactory factory)
    // public Map<String,String> getProperties()
    // public Set<String> getPropertyNames()
    // public String getValue(String propertyName)
    // public String getName()
    // public int getOrdinal()

    /* -------------------------------------------------------------
     *  2. Basic tests for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorAndFactoryRetention() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(null, OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // The package‑private getter allows us to verify the factory is stored.
        assertSame(factory, source.getFactory());
    }

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(null, OptionalInt.empty()));
        Map<String, String> props = source.getProperties();
        assertNotNull(props);
        assertTrue(props.isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(null, OptionalInt.empty()));
        Set<String> names = source.getPropertyNames();
        assertNotNull(names);
        assertTrue(names.isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new SimpleConfigSourceFactory(null, OptionalInt.empty()));
        assertNull(source.getValue("any.key"));
        assertNull(source.getValue(""));
        assertNull(source.getValue(null));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(null, OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(factory.getClass().getName(), source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityIfPresent() {
        // factory supplies a specific priority
        int explicitOrdinal = 250;
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(
                null,
                OptionalInt.of(explicitOrdinal));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(explicitOrdinal, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultIfPriorityAbsent() {
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(null, OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        // ConfigSource.DEFAULT_ORDINAL is defined by the MP Config spec (100)
        assertEquals(ConfigSource.DEFAULT_ORDINAL, source.getOrdinal());
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case / exception handling tests
     * ------------------------------------------------------------- */

    @Test
    public void testGetOrdinalHandlesNegativePriority() {
        // Although negative ordinals are unusual, the implementation simply returns the value.
        int negativeOrdinal = -10;
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(null, OptionalInt.of(negativeOrdinal));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals(negativeOrdinal, source.getOrdinal());
    }

    @Test
    public void testGetNameWhenFactoryIsAnonymousClass() {
        ConfigSourceFactory anonymousFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }
        };
        ConfigurableConfigSource source = new ConfigurableConfigSource(anonymousFactory);
        // Anonymous class name contains "$"
        assertThat(source.getName(), containsString("$"));
    }

    /* -------------------------------------------------------------
     *  4. Tests for the package‑private getConfigSources method,
     *     especially the recursion handling of nested ConfigurableConfigSource
     * ------------------------------------------------------------- */

    @Test
    public void testGetConfigSourcesFlatList() {
        // Two ordinary ConfigSource instances
        ConfigSource cs1 = new SimpleConfigSource("cs1", 100, null);
        ConfigSource cs2 = new SimpleConfigSource("cs2", 200, null);
        ConfigSourceFactory factory = new SimpleConfigSourceFactory(Arrays.asList(cs1, cs2), OptionalInt.empty());

        ConfigurableConfigSource outer = new ConfigurableConfigSource(factory);
        List<ConfigSource> result = outer.getConfigSources(new SimpleConfigSourceContext());

        assertThat(result, contains(cs1, cs2));
    }

    @Test
    public void testGetConfigSourcesRecursivelyUnwrapsNestedConfigurableConfigSource() {
        // Inner ConfigurableConfigSource that itself wraps two real sources
        ConfigSource innerReal1 = new SimpleConfigSource("innerReal1", 300, null);
        ConfigSource innerReal2 = new SimpleConfigSource("innerReal2", 400, null);
        ConfigSourceFactory innerFactory = new SimpleConfigSourceFactory(
                Arrays.asList(innerReal1, innerReal2),
                OptionalInt.empty());
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns a mixture of a plain source and the inner ConfigurableConfigSource
        ConfigSource outerPlain = new SimpleConfigSource("outerPlain", 150, null);
        ConfigSourceFactory outerFactory = new SimpleConfigSourceFactory(
                Arrays.asList(outerPlain, innerConfigurable),
                OptionalInt.empty());

        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);
        List<ConfigSource> collected = outerConfigurable.getConfigSources(new SimpleConfigSourceContext());

        // Expected order: outerPlain, then innerReal1, then innerReal2
        assertThat(collected, contains(outerPlain, innerReal1, innerReal2));
    }

    @Test
    public void testGetConfigSourcesHandlesEmptyFactoryIterable() {
        ConfigSourceFactory emptyFactory = new SimpleConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = source.getConfigSources(new SimpleConfigSourceContext());
        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    public void testGetConfigSourcesWithFactoryReturningNullIterable() {
        // Defensive test: a factory that (incorrectly) returns null.
        ConfigSourceFactory faultyFactory = new ConfigSourceFactory() {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return null; // simulate bad implementation
            }

            @Override
            public OptionalInt getPriority() {
                return OptionalInt.empty();
            }
        };
        ConfigurableConfigSource source = new ConfigurableConfigSource(faultyFactory);
        try {
            source.getConfigSources(new SimpleConfigSourceContext());
            fail("Expected NullPointerException when factory returns null iterable");
        } catch (NullPointerException npe) {
            // Expected – the code iterates over a null reference.
        }
    }
}
