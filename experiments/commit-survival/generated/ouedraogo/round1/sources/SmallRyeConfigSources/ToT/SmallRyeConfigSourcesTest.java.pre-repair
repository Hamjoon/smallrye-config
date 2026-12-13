package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.Serializable;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link SmallRyeConfigSources} and its inner {@link ConfigValueConfigSourceWrapper}.
 *
 * The tests deliberately avoid any mocking frameworks and build concrete {@link ConfigSource}
 * implementations that are sufficient for exercising the logic of the class under test.
 */
public class SmallRyeConfigSourcesTest {

    /** Simple {@link ConfigSource} implementation used throughout the tests. */
    private static final class SimpleConfigSource implements ConfigSource, Serializable {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            // Defensive copy – the class under test must not be able to modify the original map.
            this.properties = new LinkedHashMap<>(properties);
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} – the implementation is not used by the class under test. */
    private static final class DummyContext implements ConfigSourceInterceptorContext, Serializable {
        @Override public ConfigValue proceed(String name) { return null; }
        @Override public ConfigValue restart(String name) { return null; }
        @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
    }

    /** Helper that creates a {@link SmallRyeConfig.ConfigSourceWithPriority} instance. */
    private SmallRyeConfig.ConfigSourceWithPriority priority(ConfigSource source, int priority) {
        // The public constructor of ConfigSourceWithPriority is not shown in the excerpt,
        // but the library provides one that takes a ConfigSource and its priority.
        // We rely on that constructor being available.
        return new SmallRyeConfig.ConfigSourceWithPriority(source, priority);
    }

    /** -----------------------------------------------------------------------
     *  Tests for SmallRyeConfigSources#getValue(...)
     *  -------------------------------------------------------------------- */
    @Test
    public void getValue_returnsFirstNonNullConfigValue_andSetsPosition() {
        // source0 does NOT contain the property
        ConfigSource source0 = new SimpleConfigSource("source0", 100,
                Collections.singletonMap("other", "value0"));
        // source1 DOES contain the property
        ConfigSource source1 = new SimpleConfigSource("source1", 200,
                Collections.singletonMap("my.prop", "found"));

        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                priority(source0, 100),
                priority(source1, 200));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list);

        ConfigValue result = interceptor.getValue(new DummyContext(), "my.prop");

        assertNotNull("ConfigValue must be found", result);
        assertEquals("my.prop", result.getName());
        assertEquals("found", result.getValue());
        // The wrapper should propagate the underlying ConfigSource name/ordinal
        assertEquals("source1", result.getConfigSourceName());
        assertEquals(200, result.getConfigSourceOrdinal());
        // Position reflects the index inside the internal list (source1 is at index 1)
        assertEquals(1, result.getConfigSourcePosition());
    }

    @Test
    public void getValue_returnsNullWhenNoSourceHasProperty() {
        ConfigSource source = new SimpleConfigSource("empty", 100, Collections.emptyMap());
        List<SmallRyeConfig.ConfigSourceWithPriority> list = Collections.singletonList(
                priority(source, 100));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list);

        ConfigValue result = interceptor.getValue(new DummyContext(), "missing");
        assertNull("No ConfigValue should be returned when property is absent", result);
    }

    /** -----------------------------------------------------------------------
     *  Tests for SmallRyeConfigSources#iterateNames(...)
     *  -------------------------------------------------------------------- */
    @Test
    public void iterateNames_collectsAllDistinctPropertyNames() {
        ConfigSource sourceA = new SimpleConfigSource("A", 10,
                new LinkedHashMap<String, String>() {{
                    put("a.one", "1");
                    put("common", "A");
                }});
        ConfigSource sourceB = new SimpleConfigSource("B", 20,
                new LinkedHashMap<String, String>() {{
                    put("b.one", "1");
                    put("common", "B");
                }});

        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                priority(sourceA, 10),
                priority(sourceB, 20));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list);
        Iterator<String> iterator = interceptor.iterateNames(new DummyContext());

        Set<String> names = new HashSet<>();
        iterator.forEachRemaining(names::add);

        assertThat(names, containsInAnyOrder("a.one", "b.one", "common"));
        assertEquals(3, names.size());
    }

    /** -----------------------------------------------------------------------
     *  Tests for ConfigValueConfigSourceWrapper#wrap(...)
     *  -------------------------------------------------------------------- */
    @Test
    public void wrap_returnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Create a ConfigValueConfigSource directly (no wrapping needed)
        ConfigSource source = new SimpleConfigSource("raw", 0,
                Collections.singletonMap("x", "y"));
        ConfigValueConfigSource raw = ConfigValueConfigSourceWrapper.wrap(source);
        // Wrap again – should return the same instance because it already implements the marker interface
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(raw);
        assertSame("wrap should return the original instance when it already implements ConfigValueConfigSource",
                raw, wrapped);
    }

    @Test
    public void wrap_createsWrapperWhenGivenPlainConfigSource() {
        ConfigSource source = new SimpleConfigSource("plain", 0,
                Collections.singletonMap("p", "v"));
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(source);
        assertNotNull("Wrapper must be created", wrapped);
        assertTrue("Result must be an instance of ConfigValueConfigSourceWrapper",
                wrapped instanceof ConfigValueConfigSourceWrapper);
    }

    /** -----------------------------------------------------------------------
     *  Tests for ConfigValueConfigSourceWrapper instance methods
     *  -------------------------------------------------------------------- */
    @Test
    public void wrapper_getConfigValue_producesCorrectConfigValue() {
        Map<String, String> props = Collections.singletonMap("my.key", "my.value");
        ConfigSource source = new SimpleConfigSource("mySource", 123, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        ConfigValue cv = wrapper.getConfigValue("my.key");
        assertNotNull(cv);
        assertEquals("my.key", cv.getName());
        assertEquals("my.value", cv.getValue());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(123, cv.getConfigSourceOrdinal());
    }

    @Test
    public void wrapper_getConfigValue_returnsNullWhenPropertyMissing() {
        ConfigSource source = new SimpleConfigSource("emptySource", 0, Collections.emptyMap());
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        ConfigValue cv = wrapper.getConfigValue("does.not.exist");
        assertNull(cv);
    }

    @Test
    public void wrapper_getConfigValueProperties_returnsMapWithConfigValues() {
        Map<String, String> props = new LinkedHashMap<>();
        props.put("alpha", "A");
        props.put("beta", "B");
        ConfigSource source = new SimpleConfigSource("propSource", 77, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        Map<String, ConfigValue> map = wrapper.getConfigValueProperties();

        assertEquals(2, map.size());
        ConfigValue cvAlpha = map.get("alpha");
        assertNotNull(cvAlpha);
        assertEquals("alpha", cvAlpha.getName());
        assertEquals("A", cvAlpha.getValue());
        assertEquals("propSource", cvAlpha.getConfigSourceName());
        assertEquals(77, cvAlpha.getConfigSourceOrdinal());

        ConfigValue cvBeta = map.get("beta");
        assertNotNull(cvBeta);
        assertEquals("beta", cvBeta.getName());
        assertEquals("B", cvBeta.getValue());
    }

    @Test
    public void wrapper_delegatesGetPropertiesGetValueGetPropertyNames() {
        Map<String, String> props = new LinkedHashMap<>();
        props.put("k1", "v1");
        props.put("k2", "v2");
        ConfigSource source = new SimpleConfigSource("delegated", 55, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        // getProperties()
        assertEquals(props, wrapper.getProperties());

        // getValue()
        assertEquals("v1", wrapper.getValue("k1"));
        assertNull(wrapper.getValue("nonexistent"));

        // getPropertyNames()
        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), wrapper.getPropertyNames());
    }

    @Test
    public void wrapper_exposesUnderlyingNameAndOrdinal() {
        ConfigSource source = new SimpleConfigSource("underlying", 999, Collections.emptyMap());
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);
        assertEquals("underlying", wrapper.getName());
        assertEquals(999, wrapper.getOrdinal());
    }
}
