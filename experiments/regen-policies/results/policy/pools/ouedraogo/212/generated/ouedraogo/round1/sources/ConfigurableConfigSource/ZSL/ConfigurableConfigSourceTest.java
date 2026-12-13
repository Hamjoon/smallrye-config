package io.smallrye.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import java.util.HashMap;
import java.util.HashSet;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigurableConfigSourceTest {

    /** Simple stub implementation of {@link ConfigSource}. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>();
            this.props.put("key-" + name, "value-" + name);
        }

        @Override
        public Map<String, String> getProperties() {
            return props;
        }

        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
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

    /** Simple stub implementation of {@link ConfigSourceFactory}. */
    private static class TestConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority;

        TestConfigSourceFactory(List<ConfigSource> sources, OptionalInt priority) {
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

    /** Minimal implementation of {@link ConfigSourceContext}. The methods are not used by the tests
     *  that depend on it, therefore they return null / empty values. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {

        @Override
        public ConfigValue getValue(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }

        // The default methods (getProfiles, getConfigSources) are sufficient for the tests.
    }

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty()));
        Map<String, String> props = source.getProperties();
        assertNotNull("Properties map must not be null", props);
        assertTrue("Properties map must be empty", props.isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty()));
        Set<String> names = source.getPropertyNames();
        assertNotNull("Property names set must not be null", names);
        assertTrue("Property names set must be empty", names.isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty()));
        assertNull("getValue should always return null", source.getValue("any.key"));
        assertNull("getValue should always return null even for null argument", source.getValue(null));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        TestConfigSourceFactory factory = new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Factory class name should be used as config source name",
                factory.getClass().getName(),
                source.getName());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        TestConfigSourceFactory factory = new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame("getFactory must return the exact instance passed to the constructor", factory, source.getFactory());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        int customPriority = 250;
        TestConfigSourceFactory factory = new TestConfigSourceFactory(Collections.emptyList(),
                OptionalInt.of(customPriority));
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal must reflect the factory's priority when it is present",
                customPriority,
                source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        TestConfigSourceFactory factory = new TestConfigSourceFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Ordinal must fall back to ConfigSource.DEFAULT_ORDINAL when factory priority is absent",
                ConfigSource.DEFAULT_ORDINAL,
                source.getOrdinal());
    }

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // Inner factory produces a single simple config source.
        SimpleConfigSource innerSimple = new SimpleConfigSource("inner", 300);
        TestConfigSourceFactory innerFactory = new TestConfigSourceFactory(
                Collections.singletonList(innerSimple),
                OptionalInt.empty());

        // A ConfigurableConfigSource that wraps the inner factory.
        ConfigurableConfigSource nestedConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns the nested ConfigurableConfigSource plus another simple source.
        SimpleConfigSource outerSimple = new SimpleConfigSource("outer", 400);
        TestConfigSourceFactory outerFactory = new TestConfigSourceFactory(
                List.of(nestedConfigurable, outerSimple),
                OptionalInt.empty());

        ConfigurableConfigSource outer = new ConfigurableConfigSource(outerFactory);
        List<ConfigSource> result = outer.getConfigSources(new SimpleConfigSourceContext());

        // Expect the inner simple source first (flattened), then the outer simple source.
        assertEquals("Flattened list should contain exactly two config sources", 2, result.size());
        assertSame("First element must be the inner simple config source", innerSimple, result.get(0));
        assertSame("Second element must be the outer simple config source", outerSimple, result.get(1));
    }

    @Test
    public void testGetConfigSourcesHandlesEmptyFactory() {
        TestConfigSourceFactory emptyFactory = new TestConfigSourceFactory(Collections.emptyList(),
                OptionalInt.empty());
        ConfigurableConfigSource source = new ConfigurableConfigSource(emptyFactory);
        List<ConfigSource> result = source.getConfigSources(new SimpleConfigSourceContext());
        assertTrue("Result should be empty when factory provides no config sources", result.isEmpty());
    }
}
