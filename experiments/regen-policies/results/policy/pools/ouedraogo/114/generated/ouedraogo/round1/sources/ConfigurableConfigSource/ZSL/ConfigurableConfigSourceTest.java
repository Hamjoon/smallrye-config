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
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSourceTest {

    /** Simple {@link ConfigSource} implementation used in tests. */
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

    /** Minimal {@link ConfigSourceContext} stub – methods are not used by the class under test. */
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

    /** Basic {@link ConfigSourceFactory} implementation allowing us to control the returned sources and priority. */
    private static class SimpleConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority;

        SimpleConfigSourceFactory(List<ConfigSource> sources, OptionalInt priority) {
            this.sources = sources;
            this.priority = priority;
        }

        SimpleConfigSourceFactory(List<ConfigSource> sources) {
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

    @Test
    public void testGetPropertiesReturnsEmptyMap() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        Map<String, String> props = source.getProperties();
        assertNotNull(props);
        assertTrue("Properties map should be empty", props.isEmpty());
    }

    @Test
    public void testGetPropertyNamesReturnsEmptySet() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        Set<String> names = source.getPropertyNames();
        assertNotNull(names);
        assertTrue("Property names set should be empty", names.isEmpty());
    }

    @Test
    public void testGetValueAlwaysReturnsNull() {
        ConfigurableConfigSource source = new ConfigurableConfigSource(new SimpleConfigSourceFactory(Collections.emptyList()));
        assertNull("getValue should always return null", source.getValue("any.key"));
    }

    @Test
    public void testGetNameReflectsFactoryClassName() {
        class DummyFactory implements ConfigSourceFactory {
            @Override
            public Iterable<ConfigSource> getConfigSources(ConfigSourceContext context) {
                return Collections.emptyList();
            }
        }
        ConfigSourceFactory factory = new DummyFactory();
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertEquals("Factory class name should be used as config source name",
                DummyFactory.class.getName(),
                source.getName());
    }

    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        SimpleConfigSourceFactory factoryWithPriority = new SimpleConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.of(250)
        );
        ConfigurableConfigSource source = new ConfigurableConfigSource(factoryWithPriority);
        assertEquals(250, source.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        SimpleConfigSourceFactory factoryWithoutPriority = new SimpleConfigSourceFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factoryWithoutPriority);
        // ConfigSource.DEFAULT_ORDINAL is defined by the MP Config spec (normally 100)
        assertEquals(ConfigSource.DEFAULT_ORDINAL, source.getOrdinal());
    }

    @Test
    public void testGetFactoryReturnsSameInstance() {
        SimpleConfigSourceFactory factory = new SimpleConfigSourceFactory(Collections.emptyList());
        ConfigurableConfigSource source = new ConfigurableConfigSource(factory);
        assertSame("getFactory should return the original factory instance", factory, source.getFactory());
    }

    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // Plain config source that will appear in the final list
        SimpleConfigSource plainOuter = new SimpleConfigSource("plainOuter", 200, Collections.emptyMap());

        // Inner plain config source (to be returned by the inner ConfigurableConfigSource)
        SimpleConfigSource plainInner = new SimpleConfigSource("plainInner", 150, Collections.emptyMap());

        // Inner factory returns a single plain config source
        SimpleConfigSourceFactory innerFactory = new SimpleConfigSourceFactory(
                Collections.singletonList(plainInner)
        );

        // Inner ConfigurableConfigSource wrapping the inner factory
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(innerFactory);

        // Outer factory returns the inner ConfigurableConfigSource and then a plain config source
        SimpleConfigSourceFactory outerFactory = new SimpleConfigSourceFactory(
                Arrays.asList(innerConfigurable, plainOuter)
        );

        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(outerFactory);

        // Execute the method under test
        List<ConfigSource> result = outerConfigurable.getConfigSources(new SimpleConfigSourceContext());

        // Verify that the result contains only the plain sources, in the order they were discovered
        assertThat(result, contains(plainInner, plainOuter));
        // Ensure no ConfigurableConfigSource instances are present in the result
        for (ConfigSource cs : result) {
            assertFalse(cs instanceof ConfigurableConfigSource);
        }
    }
}
