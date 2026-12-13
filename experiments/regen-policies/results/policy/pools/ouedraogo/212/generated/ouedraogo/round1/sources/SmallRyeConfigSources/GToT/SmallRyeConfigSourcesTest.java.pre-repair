package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.*;

public class SmallRyeConfigSourcesTest {

    /** -----------------------------------------------------------------------
     *  Helper stub implementations used for the tests
     *  ---------------------------------------------------------------------*/

    /** Minimal {@link ConfigSourceInterceptorContext} implementation that returns
     *  a pre‑configured {@link ConfigValue} from {@code proceed()} and an iterator
     *  over a supplied collection of property names from {@code iterateNames()}.
     */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final ConfigValue proceedValue;
        private final Iterator<String> nameIterator;

        TestContext(ConfigValue proceedValue, Collection<String> names) {
            this.proceedValue = proceedValue;
            this.nameIterator = names.iterator();
        }

        @Override
        public ConfigValue proceed(String name) {
            return proceedValue;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not used in tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameIterator;
        }
    }

    /** Simple {@link ConfigValueConfigSource} that works on an in‑memory {@code Map}.
     *  It returns a {@link ConfigValue} built from the stored value when the
     *  requested property is present.
     */
    private static class SimpleConfigSource implements ConfigValueConfigSource, Serializable {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new LinkedHashMap<>(properties); // keep insertion order for iteration tests
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            String value = properties.get(propertyName);
            if (value == null) {
                return null;
            }
            return ConfigValue.builder()
                    .withName(propertyName)
                    .withValue(value)
                    .withRawValue(value)
                    .withConfigSourceName(name)
                    .withConfigSourceOrdinal(ordinal)
                    .build();
        }

        @Override
        public Map<String, ConfigValue> getConfigValueProperties() {
            // For the purpose of the tests we do not need a full implementation.
            // Returning an empty map is sufficient.
            return Collections.emptyMap();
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
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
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

    /** -----------------------------------------------------------------------
     *  1️⃣  Constructor & basic flag handling
     *  ---------------------------------------------------------------------*/

    @Test
    public void constructorWithEmptyListCreatesEmptyConfigSources() throws Exception {
        List<SmallRyeConfig.ConfigSourceWithPriority> empty = Collections.emptyList();
        SmallRyeConfigSources sources = new SmallRyeConfigSources(empty, false);

        // Use reflection to verify that the internal list is empty
        Field f = SmallRyeConfigSources.class.getDeclaredField("configSources");
        f.setAccessible(true);
        List<?> internal = (List<?>) f.get(sources);
        assertTrue("internal configSources list should be empty", internal.isEmpty());
    }

    @Test
    public void negativeFlagIsReturnedCorrectly() {
        List<SmallRyeConfig.ConfigSourceWithPriority> empty = Collections.emptyList();
        SmallRyeConfigSources positive = new SmallRyeConfigSources(empty, false);
        SmallRyeConfigSources negative = new SmallRyeConfigSources(empty, true);

        assertFalse(positive.negative());
        assertTrue(negative.negative());
    }

    /** -----------------------------------------------------------------------
     *  2️⃣  getValue – delegation when no wrapped source matches
     *  ---------------------------------------------------------------------*/

    @Test
    public void getValueDelegatesToContextWhenNoConfigSourceMatches() {
        // Prepare a ConfigValue that the context will return
        ConfigValue expected = ConfigValue.builder()
                .withName("missing")
                .withValue("fallback")
                .withConfigSourceName("fallbackSource")
                .withConfigSourceOrdinal(0)
                .build();

        TestContext context = new TestContext(expected, Collections.emptyList());

        // Create SmallRyeConfigSources with an empty source list
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(Collections.emptyList(), false);

        ConfigValue result = interceptor.getValue(context, "any.property");
        assertEquals("Should return the value supplied by the context", expected, result);
    }

    /** -----------------------------------------------------------------------
     *  3️⃣  getValue – returns value from the first matching wrapped source
     *  ---------------------------------------------------------------------*/

    @Test
    public void getValueReturnsValueFromFirstMatchingConfigSource() throws Exception {
        // Source 0 contains the property
        SimpleConfigSource source0 = new SimpleConfigSource("source0", 100,
                Collections.singletonMap("my.prop", "value0"));
        // Source 1 also contains the property but should never be consulted
        SimpleConfigSource source1 = new SimpleConfigSource("source1", 200,
                Collections.singletonMap("my.prop", "value1"));

        // Wrap the sources (the wrapper implements ConfigValueConfigSource)
        ConfigValueConfigSource wrapped0 = ConfigValueConfigSourceWrapper.wrap(source0);
        ConfigValueConfigSource wrapped1 = ConfigValueConfigSourceWrapper.wrap(source1);

        // Build a SmallRyeConfigSources instance with an *empty* constructor list
        // and then inject our prepared list via reflection.
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(Collections.emptyList(), false);
        Field f = SmallRyeConfigSources.class.getDeclaredField("configSources");
        f.setAccessible(true);
        f.set(interceptor, Arrays.asList(wrapped0, wrapped1));

        // Context that would return a fallback value (should never be used)
        ConfigValue fallback = ConfigValue.builder()
                .withName("my.prop")
                .withValue("fallback")
                .withConfigSourceName("fallback")
                .withConfigSourceOrdinal(-1)
                .build();
        TestContext context = new TestContext(fallback, Collections.emptyList());

        ConfigValue result = interceptor.getValue(context, "my.prop");

        // Verify that the value comes from source0 and that the position is set to 0
        assertEquals("value0", result.getValue());
        assertEquals("source0", result.getConfigSourceName());
        assertEquals(0, result.getConfigSourcePosition());
    }

    /** -----------------------------------------------------------------------
     *  4️⃣  iterateNames – delegation when there are no wrapped sources
     *  ---------------------------------------------------------------------*/

    @Test
    public void iterateNamesDelegatesWhenNoWrappedSources() {
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(Collections.emptyList(), false);
        List<String> ctxNames = Arrays.asList("a", "b", "c");
        TestContext context = new TestContext(null, ctxNames);

        Iterator<String> iterator = interceptor.iterateNames(context);
        List<String> collected = new ArrayList<>();
        iterator.forEachRemaining(collected::add);

        assertEquals(ctxNames, collected);
    }

    /** -----------------------------------------------------------------------
     *  5️⃣  iterateNames – returns names from wrapped sources before context names
     *  ---------------------------------------------------------------------*/

    @Test
    public void iterateNamesReturnsNamesFromWrappedSourcesThenContext() throws Exception {
        SimpleConfigSource source = new SimpleConfigSource("src", 100,
                new LinkedHashMap<String, String>() {{
                    put("x", "1");
                    put("y", "2");
                }});
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(source);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(Collections.emptyList(), false);
        Field f = SmallRyeConfigSources.class.getDeclaredField("configSources");
        f.setAccessible(true);
        f.set(interceptor, Collections.singletonList(wrapped));

        // Context supplies names that are *not* present in the source
        TestContext context = new TestContext(null, Arrays.asList("z"));

        Iterator<String> iterator = interceptor.iterateNames(context);
        List<String> collected = new ArrayList<>();
        iterator.forEachRemaining(collected::add);

        // Expected order: names from the source (in insertion order), then the context name
        assertEquals(Arrays.asList("x", "y", "z"), collected);
    }

    /** -----------------------------------------------------------------------
     *  6️⃣  ConfigValueConfigSourceWrapper.wrap – returns same instance if already a ConfigValueConfigSource
     *  ---------------------------------------------------------------------*/

    @Test
    public void wrapperReturnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        SimpleConfigSource source = new SimpleConfigSource("src", 100, Collections.emptyMap());
        ConfigValueConfigSource already = ConfigValueConfigSourceWrapper.wrap(source); // first wrap creates wrapper
        ConfigValueConfigSource result = ConfigValueConfigSourceWrapper.wrap(already); // second wrap should return the same

        assertSame("Wrapper should return the original ConfigValueConfigSource instance", already, result);
    }

    /** -----------------------------------------------------------------------
     *  7️⃣  ConfigValueConfigSourceWrapper.wrap – creates a wrapper for a plain ConfigSource
     *  ---------------------------------------------------------------------*/

    @Test
    public void wrapperCreatesWrapperForSimpleConfigSource() {
        // SimpleConfigSource implements ConfigValueConfigSource already; however we can use a
        // ConfigSource that does *not* implement ConfigValueConfigSource to test the branch.
        // Since ConfigSource is an interface from MicroProfile, we create an anonymous class.
        ConfigSource plain = new ConfigSource() {
            @Override public String getValue(String propertyName) { return null; }
            @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
            @Override public String getName() { return "plain"; }
            @Override public int getOrdinal() { return 0; }
        };

        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(plain);
        assertNotNull("Wrapper should not be null", wrapped);
        assertEquals("plain", wrapped.getName());
        assertEquals(0, wrapped.getOrdinal());
    }

    /** -----------------------------------------------------------------------
     *  8️⃣  ConfigValueConfigSourceWrapper.getConfigValue – returns ConfigValue when property exists
     *  ---------------------------------------------------------------------*/

    @Test
    public void wrapperGetConfigValueProducesConfigValueWhenPresent() {
        Map<String, String> props = Collections.singletonMap("prop", "val");
        SimpleConfigSource source = new SimpleConfigSource("wrappedSrc", 123, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        ConfigValue cv = wrapper.getConfigValue("prop");
        assertNotNull(cv);
        assertEquals("prop", cv.getName());
        assertEquals("val", cv.getValue());
        assertEquals("wrappedSrc", cv.getConfigSourceName());
        assertEquals(123, cv.getConfigSourceOrdinal());
    }

    @Test
    public void wrapperGetConfigValueReturnsNullWhenAbsent() {
        SimpleConfigSource source = new SimpleConfigSource("wrappedSrc", 123, Collections.emptyMap());
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        assertNull("Should return null when property is not present", wrapper.getConfigValue("missing"));
    }

    /** -----------------------------------------------------------------------
     *  9️⃣  Delegated getters (getName, getOrdinal, getPropertyNames, getValue, getProperties)
     *  ---------------------------------------------------------------------*/

    @Test
    public void wrapperDelegatesAllSimpleGettersCorrectly() {
        Map<String, String> props = new LinkedHashMap<>();
        props.put("k1", "v1");
        props.put("k2", "v2");
        SimpleConfigSource source = new SimpleConfigSource("mySrc", 777, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        assertEquals("mySrc", wrapper.getName());
        assertEquals(777, wrapper.getOrdinal());
        assertEquals(props.keySet(), wrapper.getPropertyNames());
        assertEquals("v1", wrapper.getValue("k1"));
        assertEquals(props, wrapper.getProperties());
    }
}
