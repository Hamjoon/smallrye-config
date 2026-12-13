package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Unit tests for {@link SmallRyeConfigSources} and its inner
 * {@link SmallRyeConfigSources.ConfigValueConfigSourceWrapper}.
 *
 * The tests use a tiny concrete {@link ConfigSource} implementation that
 * stores its data in a {@link Map}.  No mocking frameworks are used – objects
 * are created through their public constructors or factory methods only.
 */
public class SmallRyeConfigSourcesTest {

    /** --------------------------------------------------------------------
     *  Helper ConfigSource implementation used by the tests.
     *  ----------------------------------------------------------------- */
    private static final class SimpleConfigSource implements ConfigSource {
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /** --------------------------------------------------------------------
     *  1.  Tests for SmallRyeConfigSources#getValue(...)
     *  ----------------------------------------------------------------- */
    @Test
    public void getValue_foundInFirstSource_returnsConfigValueWithCorrectPosition() {
        // source with a single property
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "value1");
        SimpleConfigSource source = new SimpleConfigSource("source1", 100, props);

        // wrap the source in ConfigSourceWithPriority (priority is irrelevant for the test)
        SmallRyeConfig.ConfigSourceWithPriority withPrio =
                new SmallRyeConfig.ConfigSourceWithPriority(source, 100);

        SmallRyeConfigSources cfgSources = new SmallRyeConfigSources(
                Collections.singletonList(withPrio));

        // use a dummy interceptor context – the implementation does not use it
        ConfigSourceInterceptorContext dummyContext = new ConfigSourceInterceptorContext() {
            public ConfigValue proceed(String name) { return null; }
            public ConfigValue restart(String name) { return null; }
            public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };

        ConfigValue result = cfgSources.getValue(dummyContext, "my.prop");

        assertNotNull("ConfigValue must be returned when property exists", result);
        assertEquals("my.prop", result.getName());
        assertEquals("value1", result.getValue());
        // position is set by SmallRyeConfigSources (0 for the first source)
        assertEquals(0, result.getConfigSourcePosition());
        // source name/ordinal must be propagated from the underlying ConfigSource
        assertEquals("source1", result.getConfigSourceName());
        assertEquals(100, result.getConfigSourceOrdinal());
    }

    @Test
    public void getValue_propertyNotPresent_returnsNull() {
        SimpleConfigSource source = new SimpleConfigSource("empty", 200, Collections.emptyMap());
        SmallRyeConfig.ConfigSourceWithPriority withPrio =
                new SmallRyeConfig.ConfigSourceWithPriority(source, 200);
        SmallRyeConfigSources cfgSources = new SmallRyeConfigSources(
                Collections.singletonList(withPrio));

        ConfigSourceInterceptorContext dummyContext = new ConfigSourceInterceptorContext() {
            public ConfigValue proceed(String name) { return null; }
            public ConfigValue restart(String name) { return null; }
            public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };

        ConfigValue result = cfgSources.getValue(dummyContext, "missing.prop");
        assertNull("When the property does not exist, getValue must return null", result);
    }

    /** --------------------------------------------------------------------
     *  2.  Tests for SmallRyeConfigSources#iterateNames(...)
     *  ----------------------------------------------------------------- */
    @Test
    public void iterateNames_collectsNamesFromAllSources_andEliminatesDuplicates() {
        Map<String, String> p1 = new HashMap<>();
        p1.put("a", "1");
        p1.put("b", "2");
        SimpleConfigSource s1 = new SimpleConfigSource("s1", 100, p1);

        Map<String, String> p2 = new HashMap<>();
        p2.put("b", "22"); // duplicate key
        p2.put("c", "3");
        SimpleConfigSource s2 = new SimpleConfigSource("s2", 200, p2);

        List<SmallRyeConfig.ConfigSourceWithPriority> list = new ArrayList<>();
        list.add(new SmallRyeConfig.ConfigSourceWithPriority(s1, 100));
        list.add(new SmallRyeConfig.ConfigSourceWithPriority(s2, 200));

        SmallRyeConfigSources cfgSources = new SmallRyeConfigSources(list);

        ConfigSourceInterceptorContext dummyContext = new ConfigSourceInterceptorContext() {
            public ConfigValue proceed(String name) { return null; }
            public ConfigValue restart(String name) { return null; }
            public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };

        Iterator<String> it = cfgSources.iterateNames(dummyContext);
        Set<String> names = new HashSet<>();
        it.forEachRemaining(names::add);

        assertThat(names, containsInAnyOrder("a", "b", "c"));
    }

    @Test
    public void iterateNames_sourceReturnsNullPropertyNames_isHandledGracefully() {
        // ConfigSource whose getPropertyNames returns null (edge case)
        ConfigSource nullNamesSource = new ConfigSource() {
            public Map<String, String> getProperties() { return Collections.emptyMap(); }
            public String getValue(String propertyName) { return null; }
            public String getName() { return "nullNames"; }
            public int getOrdinal() { return 0; }
            public Set<String> getPropertyNames() { return null; }
        };

        SmallRyeConfig.ConfigSourceWithPriority withPrio =
                new SmallRyeConfig.ConfigSourceWithPriority(nullNamesSource, 0);
        SmallRyeConfigSources cfgSources = new SmallRyeConfigSources(
                Collections.singletonList(withPrio));

        ConfigSourceInterceptorContext dummyContext = new ConfigSourceInterceptorContext() {
            public ConfigValue proceed(String name) { return null; }
            public ConfigValue restart(String name) { return null; }
            public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };

        Iterator<String> it = cfgSources.iterateNames(dummyContext);
        assertFalse("Iterator should be empty when all sources return null property names", it.hasNext());
    }

    /** --------------------------------------------------------------------
     *  3.  Tests for ConfigValueConfigSourceWrapper
     *  ----------------------------------------------------------------- */
    @Test
    public void wrapper_getConfigValue_returnsConfigValueWithAllMetadata() {
        Map<String, String> map = new HashMap<>();
        map.put("key", "val");
        SimpleConfigSource source = new SimpleConfigSource("wrapped", 450, map);

        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);
        ConfigValue cv = wrapper.getConfigValue("key");

        assertNotNull(cv);
        assertEquals("key", cv.getName());
        assertEquals("val", cv.getValue());
        assertEquals("wrapped", cv.getConfigSourceName());
        assertEquals(450, cv.getConfigSourceOrdinal());
    }

    @Test
    public void wrapper_getConfigValue_missingProperty_returnsNull() {
        SimpleConfigSource source = new SimpleConfigSource("empty", 0, Collections.emptyMap());
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);
        assertNull(wrapper.getConfigValue("does-not-exist"));
    }

    @Test
    public void wrapper_getConfigValueProperties_returnsViewMap() {
        Map<String, String> data = new HashMap<>();
        data.put("x", "1");
        data.put("y", "2");
        SimpleConfigSource source = new SimpleConfigSource("viewSource", 123, data);

        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);
        Map<String, ConfigValue> view = wrapper.getConfigValueProperties();

        assertThat(view.keySet(), containsInAnyOrder("x", "y"));
        assertEquals("1", view.get("x").getValue());
        assertEquals("2", view.get("y").getValue());
        // verify that the view reflects source metadata
        assertEquals("viewSource", view.get("x").getConfigSourceName());
        assertEquals(123, view.get("x").getConfigSourceOrdinal());
    }

    @Test
    public void wrapper_wrap_returnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Create a wrapper first
        SimpleConfigSource source = new SimpleConfigSource("orig", 10, Collections.emptyMap());
        ConfigValueConfigSource firstWrap = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);
        // Wrap the wrapper again – should return the same instance
        ConfigValueConfigSource secondWrap = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(firstWrap);
        assertSame("wrap() must return the original instance if it already implements ConfigValueConfigSource",
                firstWrap, secondWrap);
    }

    @Test
    public void wrapper_getters_delegateToUnderlyingConfigSource() {
        Map<String, String> map = new HashMap<>();
        map.put("p", "v");
        SimpleConfigSource source = new SimpleConfigSource("delegate", 777, map);
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);

        assertEquals("delegate", wrapper.getName());
        assertEquals(777, wrapper.getOrdinal());
        assertEquals("v", wrapper.getValue("p"));
        assertEquals(map, wrapper.getProperties());
        assertEquals(Collections.singleton("p"), wrapper.getPropertyNames());
    }

    /** --------------------------------------------------------------------
     *  4.  Edge‑case: ConfigSource returns null map from getProperties()
     *  ----------------------------------------------------------------- */
    @Test
    public void wrapper_getConfigValueProperties_handlesNullPropertiesMapGracefully() {
        ConfigSource nullMapSource = new ConfigSource() {
            public Map<String, String> getProperties() { return null; }
            public String getValue(String propertyName) { return null; }
            public String getName() { return "nullMap"; }
            public int getOrdinal() { return 0; }
            public Set<String> getPropertyNames() { return null; }
        };

        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(nullMapSource);
        // The view map should be empty, not throw NPE
        Map<String, ConfigValue> view = wrapper.getConfigValueProperties();
        assertTrue("View map must be empty when underlying source returns null properties", view.isEmpty());
    }
}
