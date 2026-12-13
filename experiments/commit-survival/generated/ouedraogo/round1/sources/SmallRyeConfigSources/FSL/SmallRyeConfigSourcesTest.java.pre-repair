package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;

public class SmallRyeConfigSourcesTest {

    /**
     * Simple {@link ConfigSource} implementation used for testing.
     */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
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
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    /**
     * Helper method to create a {@link SmallRyeConfig.ConfigSourceWithPriority}
     * instance. The real library provides a public constructor
     * {@code ConfigSourceWithPriority(ConfigSource source, int priority)}.
     */
    private SmallRyeConfig.ConfigSourceWithPriority wrap(ConfigSource source, int priority) {
        return new SmallRyeConfig.ConfigSourceWithPriority(source, priority);
    }

    @Test
    public void testGetValueRespectsPriorityAndPosition() {
        // First source (higher priority, position 0)
        Map<String, String> props1 = new HashMap<>();
        props1.put("common", "valueFromFirst");
        props1.put("onlyInFirst", "first");
        SimpleConfigSource cs1 = new SimpleConfigSource("firstSource", 300, props1);

        // Second source (lower priority, position 1)
        Map<String, String> props2 = new HashMap<>();
        props2.put("common", "valueFromSecond");
        props2.put("onlyInSecond", "second");
        SimpleConfigSource cs2 = new SimpleConfigSource("secondSource", 200, props2);

        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                wrap(cs1, cs1.getOrdinal()),
                wrap(cs2, cs2.getOrdinal())
        );

        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);

        // key present in first source – should be returned with position 0
        ConfigValue cv1 = sources.getValue(null, "common");
        assertNotNull(cv1);
        assertEquals("common", cv1.getName());
        assertEquals("valueFromFirst", cv1.getValue());
        assertEquals("firstSource", cv1.getConfigSourceName());
        assertEquals(300, cv1.getConfigSourceOrdinal());
        assertEquals(0, cv1.getConfigSourcePosition());

        // key present only in second source – should be returned with position 1
        ConfigValue cv2 = sources.getValue(null, "onlyInSecond");
        assertNotNull(cv2);
        assertEquals("onlyInSecond", cv2.getName());
        assertEquals("second", cv2.getValue());
        assertEquals("secondSource", cv2.getConfigSourceName());
        assertEquals(200, cv2.getConfigSourceOrdinal());
        assertEquals(1, cv2.getConfigSourcePosition());

        // unknown key – should return null
        assertNull(sources.getValue(null, "doesNotExist"));
    }

    @Test
    public void testIterateNamesReturnsUnionOfAllNames() {
        Map<String, String> propsA = new HashMap<>();
        propsA.put("a", "1");
        propsA.put("b", "2");

        Map<String, String> propsB = new HashMap<>();
        propsB.put("b", "override");
        propsB.put("c", "3");

        SimpleConfigSource csA = new SimpleConfigSource("sourceA", 100, propsA);
        SimpleConfigSource csB = new SimpleConfigSource("sourceB", 200, propsB);

        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                wrap(csA, csA.getOrdinal()),
                wrap(csB, csB.getOrdinal())
        );

        SmallRyeConfigSources sources = new SmallRyeConfigSources(list);

        Set<String> expected = new HashSet<>(Arrays.asList("a", "b", "c"));
        Set<String> actual = new HashSet<>();
        Iterator<String> it = sources.iterateNames(null);
        while (it.hasNext()) {
            actual.add(it.next());
        }

        assertEquals(expected, actual);
    }

    @Test
    public void testConfigValueConfigSourceWrapperDirectWrapReturnsSameInstance() {
        // Create a ConfigValueConfigSource implementation (by extending the wrapper)
        ConfigSource cs = new SimpleConfigSource("wrapped", 400, Collections.singletonMap("k", "v"));
        ConfigValueConfigSource cvs = new SmallRyeConfigSources.ConfigValueConfigSourceWrapper(cs);

        // Wrapping an object that already implements ConfigValueConfigSource should return it unchanged
        ConfigValueConfigSource result = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(cvs);
        assertSame(cvs, result);
    }

    @Test
    public void testConfigValueConfigSourceWrapperProvidesConfigValue() {
        Map<String, String> props = new HashMap<>();
        props.put("testKey", "testValue");
        SimpleConfigSource cs = new SimpleConfigSource("testSource", 123, props);

        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(cs);
        ConfigValue cv = wrapper.getConfigValue("testKey");

        assertNotNull(cv);
        assertEquals("testKey", cv.getName());
        assertEquals("testValue", cv.getValue());
        assertEquals("testValue", cv.getRawValue());
        assertEquals("testSource", cv.getConfigSourceName());
        assertEquals(123, cv.getConfigSourceOrdinal());

        // property not present -> null
        assertNull(wrapper.getConfigValue("missing"));
    }

    @Test
    public void testWrapperExposesUnderlyingConfigSourceMethods() {
        Map<String, String> props = new HashMap<>();
        props.put("x", "y");
        SimpleConfigSource cs = new SimpleConfigSource("underlying", 555, props);

        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(cs);

        // getProperties()
        assertEquals(props, wrapper.getProperties());

        // getValue()
        assertEquals("y", wrapper.getValue("x"));
        assertNull(wrapper.getValue("nonexistent"));

        // getName() and getOrdinal()
        assertEquals("underlying", wrapper.getName());
        assertEquals(555, wrapper.getOrdinal());

        // getPropertyNames()
        assertEquals(Collections.singleton("x"), wrapper.getPropertyNames());
    }
}
