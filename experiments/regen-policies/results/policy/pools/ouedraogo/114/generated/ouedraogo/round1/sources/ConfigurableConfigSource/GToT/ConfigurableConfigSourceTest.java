package io.smallrye.config;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;


import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.ConfigSourceContext;
import org.eclipse.microprofile.config.spi.ConfigValue;
import org.junit.Test;

import java.util.*;
import java.util.OptionalInt;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigurableConfigSourceTest {

    /* -----------------------------------------------------------
     * Helper implementations used by the tests
     * ----------------------------------------------------------- */

    /** Minimal ConfigSource implementation that is NOT a ConfigurableConfigSource. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    /** Minimal ConfigSourceContext implementation – only the methods required by the factory are needed. */
    private static class SimpleConfigSourceContext implements ConfigSourceContext {
        @Override
        public ConfigValue getValue(String name) {
            return null; // not used in the current tests
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator(); // not used
        }

        @Override
        public List<String> getProfiles() {
            return Collections.emptyList(); // default implementation
        }

        @Override
        public List<ConfigSource> getConfigSources() {
            return Collections.emptyList(); // default implementation
        }
    }

    /** Helper factory that can be configured with a list of ConfigSources and an optional priority. */
    private static class TestConfigSourceFactory implements ConfigSourceFactory {
        private final List<ConfigSource> sources;
        private final OptionalInt priority; // empty means use default ordinal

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

    /* -----------------------------------------------------------
     * 1. getProperties()
     * ----------------------------------------------------------- */
    @Test
    public void testGetPropertiesReturnsEmptyMapAndIsNewInstanceEachCall() {
        ConfigurableConfigSource cs = new ConfigurableConfigSource(new TestConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.empty()));

        Map<String, String> first = cs.getProperties();
        Map<String, String> second = cs.getProperties();

        assertTrue("Properties map should be empty", first.isEmpty());
        assertTrue("Second call should also return an empty map", second.isEmpty());
        assertNotSame("Each call must return a new map instance", first, second);
    }

    /* -----------------------------------------------------------
     * 2. getPropertyNames()
     * ----------------------------------------------------------- */
    @Test
    public void testGetPropertyNamesReturnsEmptySetAndIsNewInstanceEachCall() {
        ConfigurableConfigSource cs = new ConfigurableConfigSource(new TestConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.empty()));

        Set<String> first = cs.getPropertyNames();
        Set<String> second = cs.getPropertyNames();

        assertTrue("Property names set should be empty", first.isEmpty());
        assertTrue("Second call should also return an empty set", second.isEmpty());
        assertNotSame("Each call must return a new set instance", first, second);
    }

    /* -----------------------------------------------------------
     * 3. getValue(String)
     * ----------------------------------------------------------- */
    @Test
    public void testGetValueAlwaysReturnsNullEvenForNullOrNonNullKey() {
        ConfigurableConfigSource cs = new ConfigurableConfigSource(new TestConfigSourceFactory(
                Collections.emptyList(),
                OptionalInt.empty()));

        assertNull("getValue(null) must return null", cs.getValue(null));
        assertNull("getValue(\"anyKey\") must return null", cs.getValue("anyKey"));
    }

    /* -----------------------------------------------------------
     * 4. getName()
     * ----------------------------------------------------------- */
    @Test
    public void testGetNameReturnsFactoryClassName() {
        ConfigSourceFactory factory = new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        assertEquals("Factory class name should be used as config source name",
                factory.getClass().getName(),
                cs.getName());
    }

    /* -----------------------------------------------------------
     * 5. getOrdinal()
     * ----------------------------------------------------------- */
    @Test
    public void testGetOrdinalUsesFactoryPriorityWhenPresent() {
        OptionalInt priority = OptionalInt.of(250);
        ConfigSourceFactory factory = new TestConfigSourceFactory(Collections.emptyList(), priority);
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        assertEquals("Ordinal must match factory priority when present", priority.getAsInt(), cs.getOrdinal());
    }

    @Test
    public void testGetOrdinalFallsBackToDefaultWhenPriorityAbsent() {
        ConfigSourceFactory factory = new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        // ConfigSource interface defines DEFAULT_ORDINAL = 100
        int expected = ConfigSource.DEFAULT_ORDINAL;
        assertEquals("Ordinal must fall back to DEFAULT_ORDINAL when factory priority is empty",
                expected, cs.getOrdinal());
    }

    /* -----------------------------------------------------------
     * 6. getFactory() – package‑private accessor
     * ----------------------------------------------------------- */
    @Test
    public void testGetFactoryReturnsTheFactorySuppliedInConstructor() {
        ConfigSourceFactory factory = new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty());
        ConfigurableConfigSource cs = new ConfigurableConfigSource(factory);

        assertSame("getFactory() should return the exact instance passed to the constructor",
                factory, cs.getFactory());
    }

    /* -----------------------------------------------------------
     * 7. getConfigSources(ConfigSourceContext)
     * ----------------------------------------------------------- */
    @Test
    public void testGetConfigSourcesFlattensNestedConfigurableSources() {
        // Inner configurable source that itself contains a simple source
        SimpleConfigSource leaf = new SimpleConfigSource("leaf", 200, Collections.singletonMap("k", "v"));
        ConfigurableConfigSource innerConfigurable = new ConfigurableConfigSource(
                new TestConfigSourceFactory(
                        Collections.singletonList(leaf),
                        OptionalInt.empty()));

        // Outer factory returns a mix of a simple source and the inner configurable source
        SimpleConfigSource other = new SimpleConfigSource("other", 150, Collections.emptyMap());
        ConfigurableConfigSource outerConfigurable = new ConfigurableConfigSource(
                new TestConfigSourceFactory(
                        Arrays.asList(other, innerConfigurable),
                        OptionalInt.empty()));

        List<ConfigSource> result = outerConfigurable.getConfigSources(new SimpleConfigSourceContext());

        // Expect both 'other' and 'leaf' to appear, but NOT the inner ConfigurableConfigSource itself
        assertThat(result, containsInAnyOrder(other, leaf));
        assertThat("Result size must be 2", result, hasSize(2));
    }

    @Test
    public void testGetConfigSourcesReturnsEmptyListWhenFactoryProvidesNone() {
        ConfigurableConfigSource cs = new ConfigurableConfigSource(
                new TestConfigSourceFactory(Collections.emptyList(), OptionalInt.empty()));

        List<ConfigSource> result = cs.getConfigSources(new SimpleConfigSourceContext());

        assertNotNull("Result must never be null", result);
        assertTrue("Result must be empty when factory provides no sources", result.isEmpty());
    }
}
