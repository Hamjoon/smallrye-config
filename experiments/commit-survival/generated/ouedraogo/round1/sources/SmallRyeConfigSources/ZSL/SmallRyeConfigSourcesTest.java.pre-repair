package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfigSourcesTest {

    /* -------------------------------------------------------------
     * Helper classes
     * ------------------------------------------------------------- */

    /** Simple {@link ConfigSource} implementation used for testing. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = Objects.requireNonNull(name);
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

    /** Minimal {@link ConfigSourceInterceptorContext} implementation – the
     *  tests never invoke its methods, so they simply throw. */
    private static class DummyContext implements ConfigSourceInterceptorContext {
        @Override public ConfigValue proceed(String name) { throw new UnsupportedOperationException(); }
        @Override public ConfigValue restart(String name) { throw new UnsupportedOperationException(); }
        @Override public Iterator<String> iterateNames() { throw new UnsupportedOperationException(); }
    }

    /* -------------------------------------------------------------
     * Tests for SmallRyeConfigSources (getValue & iterateNames)
     * ------------------------------------------------------------- */

    @Test
    public void testGetValueRespectsSourceOrderAndSetsPosition() throws Exception {
        // source A – lower priority (will be index 0)
        Map<String, String> propsA = new HashMap<>();
        propsA.put("keyA", "valueA");
        SimpleConfigSource sourceA = new SimpleConfigSource("sourceA", 100, propsA);
        ConfigValueConfigSource wrapperA = ConfigValueConfigSourceWrapper.wrap(sourceA);

        // source B – higher priority (will be index 1)
        Map<String, String> propsB = new HashMap<>();
        propsB.put("keyB", "valueB");
        SimpleConfigSource sourceB = new SimpleConfigSource("sourceB", 200, propsB);
        ConfigValueConfigSource wrapperB = ConfigValueConfigSourceWrapper.wrap(sourceB);

        // Build SmallRyeConfigSources with an *empty* constructor list
        SmallRyeConfigSources sut = new SmallRyeConfigSources(Collections.emptyList());

        // Inject our custom list via reflection (the field is final)
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<ConfigValueConfigSource> list = (List<ConfigValueConfigSource>) field.get(sut);
        // Replace the empty list with our own
        List<ConfigValueConfigSource> custom = new ArrayList<>(Arrays.asList(wrapperA, wrapperB));
        field.set(sut, custom);

        ConfigSourceInterceptorContext ctx = new DummyContext();

        // Query a key that exists only in sourceB – should return position 1
        ConfigValue cvB = sut.getValue(ctx, "keyB");
        assertNotNull("ConfigValue for keyB must not be null", cvB);
        assertEquals("keyB", cvB.getName());
        assertEquals("valueB", cvB.getValue());
        assertEquals("sourceB", cvB.getConfigSourceName());
        assertEquals(200, cvB.getConfigSourceOrdinal());
        assertEquals(1, cvB.getConfigSourcePosition());

        // Query a key that exists only in sourceA – should return position 0
        ConfigValue cvA = sut.getValue(ctx, "keyA");
        assertNotNull("ConfigValue for keyA must not be null", cvA);
        assertEquals(0, cvA.getConfigSourcePosition());

        // Query a non‑existent key – should return null
        assertNull(sut.getValue(ctx, "missing"));
    }

    @Test
    public void testIterateNamesReturnsUnionOfAllPropertyNames() throws Exception {
        Map<String, String> propsA = new HashMap<>();
        propsA.put("alpha", "1");
        propsA.put("common", "A");
        SimpleConfigSource sourceA = new SimpleConfigSource("A", 100, propsA);
        ConfigValueConfigSource wrapperA = ConfigValueConfigSourceWrapper.wrap(sourceA);

        Map<String, String> propsB = new HashMap<>();
        propsB.put("beta", "2");
        propsB.put("common", "B"); // duplicate name, should appear only once in the union
        SimpleConfigSource sourceB = new SimpleConfigSource("B", 200, propsB);
        ConfigValueConfigSource wrapperB = ConfigValueConfigSourceWrapper.wrap(sourceB);

        SmallRyeConfigSources sut = new SmallRyeConfigSources(Collections.emptyList());

        // Inject the two wrappers
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(sut, Arrays.asList(wrapperA, wrapperB));

        ConfigSourceInterceptorContext ctx = new DummyContext();

        Iterator<String> it = sut.iterateNames(ctx);
        Set<String> names = new HashSet<>();
        it.forEachRemaining(names::add);

        assertEquals("Union size should be 3 (alpha, beta, common)", 3, names.size());
        assertTrue(names.containsAll(Arrays.asList("alpha", "beta", "common")));
    }

    /* -------------------------------------------------------------
     * Tests for ConfigValueConfigSourceWrapper
     * ------------------------------------------------------------- */

    @Test
    public void testWrapReturnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Create a wrapper explicitly
        SimpleConfigSource raw = new SimpleConfigSource("raw", 123, Collections.singletonMap("k", "v"));
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(raw);
        // Pass the wrapper again – should get the same instance back
        ConfigValueConfigSource again = ConfigValueConfigSourceWrapper.wrap(wrapper);
        assertSame("wrap should return the original instance when already a ConfigValueConfigSource",
                wrapper, again);
    }

    @Test
    public void testGetConfigValueProvidesFullyPopulatedConfigValue() {
        Map<String, String> props = new HashMap<>();
        props.put("myKey", "myValue");
        SimpleConfigSource raw = new SimpleConfigSource("mySource", 777, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(raw);

        ConfigValue cv = wrapper.getConfigValue("myKey");
        assertNotNull(cv);
        assertEquals("myKey", cv.getName());
        assertEquals("myValue", cv.getValue());
        assertEquals("myValue", cv.getRawValue());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(777, cv.getConfigSourceOrdinal());
    }

    @Test
    public void testGetConfigValueReturnsNullWhenPropertyMissing() {
        SimpleConfigSource raw = new SimpleConfigSource("empty", 0, Collections.emptyMap());
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(raw);
        assertNull("Missing property should yield null ConfigValue", wrapper.getConfigValue("none"));
    }

    @Test
    public void testGetConfigValuePropertiesMapReflectsUnderlyingProperties() {
        Map<String, String> props = new LinkedHashMap<>();
        props.put("p1", "v1");
        props.put("p2", "v2");
        SimpleConfigSource raw = new SimpleConfigSource("src", 10, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(raw);

        Map<String, ConfigValue> map = wrapper.getConfigValueProperties();
        assertNotNull(map);
        assertEquals(2, map.size());

        ConfigValue cv1 = map.get("p1");
        assertNotNull(cv1);
        assertEquals("p1", cv1.getName());
        assertEquals("v1", cv1.getValue());

        ConfigValue cv2 = map.get("p2");
        assertNotNull(cv2);
        assertEquals("p2", cv2.getName());
        assertEquals("v2", cv2.getValue());

        // Ensure the map reflects the source name & ordinal
        assertEquals("src", cv1.getConfigSourceName());
        assertEquals(10, cv1.getConfigSourceOrdinal());
    }

    @Test
    public void testDelegateMethodsReturnUnderlyingValues() {
        Map<String, String> props = new HashMap<>();
        props.put("x", "y");
        SimpleConfigSource raw = new SimpleConfigSource("delegateSrc", 55, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(raw);

        // getProperties
        assertSame("getProperties should return the underlying map",
                raw.getProperties(), wrapper.getProperties());

        // getValue (string)
        assertEquals("y", wrapper.getValue("x"));

        // getPropertyNames
        assertEquals(raw.getPropertyNames(), wrapper.getPropertyNames());

        // getName
        assertEquals("delegateSrc", wrapper.getName());

        // getOrdinal
        assertEquals(55, wrapper.getOrdinal());
    }
}
