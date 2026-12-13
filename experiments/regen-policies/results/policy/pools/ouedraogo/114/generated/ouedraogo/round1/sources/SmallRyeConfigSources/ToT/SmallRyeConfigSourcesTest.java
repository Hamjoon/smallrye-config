package io.smallrye.config;

import static org.junit.Assert.*;

import java.util.*;
import java.util.Iterator;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigSources}.
 *
 * <p>All test helpers are written as inner classes so that no external library
 * (apart from JUnit) is required.  The helpers implement only the methods that
 * are needed for the tests and therefore stay faithful to the public API that
 * the production code uses.</p>
 */
public class SmallRyeConfigSourcesTest {

    /* ------------------------------------------------------------
     *  Helper implementations
     * ------------------------------------------------------------ */

    /** Minimal {@link ConfigSource} implementation used in the tests. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
        }

        @Override public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override public String getName() {
            return name;
        }

        @Override public int getOrdinal() {
            return ordinal;
        }

        @Override public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /** Minimal {@link SmallRyeConfig.ConfigSourceWithPriority} implementation. */
    private static class SimpleConfigSourceWithPriority extends SmallRyeConfig.ConfigSourceWithPriority {
        private final int priority;
        private final ConfigSource source;

        SimpleConfigSourceWithPriority(int priority, ConfigSource source) {
            this.priority = priority;
            this.source = source;
        }

        public int priority() {
            return priority;
        }

        public ConfigSource getSource() {
            return source;
        }

        @Override
        public int compareTo(SmallRyeConfig.ConfigSourceWithPriority o) {
            // Simple numeric comparison – sufficient for the tests.
            return Integer.compare(this.priority, ((SimpleConfigSourceWithPriority) o).priority);
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} implementation. */
    private static class SimpleInterceptorContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> nameIterator;
        private final ConfigValue fallbackValue;

        SimpleInterceptorContext(Iterator<String> nameIterator, ConfigValue fallbackValue) {
            this.nameIterator = nameIterator;
            this.fallbackValue = fallbackValue;
        }

        @Override
        public ConfigValue proceed(String name) {
            // Return the fallback value (could be null – tests decide).
            return fallbackValue;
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

    /* ------------------------------------------------------------
     *  Tests for the public behaviour of SmallRyeConfigSources
     * ------------------------------------------------------------ */

    @Test
    public void testConstructorFiltersByNegativeFlag() {
        // Config source with negative priority
        ConfigSource negativeSource = new SimpleConfigSource("neg", 100,
                Collections.singletonMap("key", "negValue"));
        // Config source with positive priority
        ConfigSource positiveSource = new SimpleConfigSource("pos", 200,
                Collections.singletonMap("key", "posValue"));

        List<SmallRyeConfig.ConfigSourceWithPriority> sources = Arrays.asList(
                new SimpleConfigSourceWithPriority(-10, negativeSource),
                new SimpleConfigSourceWithPriority(10, positiveSource));

        // negative == true → only the source with priority < 0 is kept
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(sources, true);
        assertTrue("negative flag must be true", interceptor.negative());

        // The interceptor should find the value from the negative source.
        ConfigSourceInterceptorContext ctx = new SimpleInterceptorContext(
                Collections.emptyIterator(),
                ConfigValue.builder().withName("key").withValue("fallback").build());

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull(result);
        assertEquals("negValue", result.getValue());
        assertEquals(0, result.getConfigSourcePosition()); // first (and only) source
    }

    @Test
    public void testGetValueReturnsFirstMatchAndSetsPosition() {
        // Two sources both contain the same key; the first one should win.
        ConfigSource first = new SimpleConfigSource("first", 100,
                Collections.singletonMap("my.prop", "firstValue"));
        ConfigSource second = new SimpleConfigSource("second", 200,
                Collections.singletonMap("my.prop", "secondValue"));

        List<SmallRyeConfig.ConfigSourceWithPriority> sources = Arrays.asList(
                new SimpleConfigSourceWithPriority(0, first),
                new SimpleConfigSourceWithPriority(0, second));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(sources, false);

        ConfigSourceInterceptorContext ctx = new SimpleInterceptorContext(
                Collections.emptyIterator(),
                ConfigValue.builder().withName("my.prop").withValue("fallback").build());

        ConfigValue cv = interceptor.getValue(ctx, "my.prop");
        assertNotNull(cv);
        assertEquals("firstValue", cv.getValue());
        assertEquals("first", cv.getConfigSourceName());
        assertEquals(0, cv.getConfigSourcePosition()); // position of the first source
    }

    @Test
    public void testGetValueDelegatesWhenNoSourceHasTheProperty() {
        ConfigSource empty = new SimpleConfigSource("empty", 100, Collections.emptyMap());

        List<SmallRyeConfig.ConfigSourceWithPriority> sources = Collections.singletonList(
                new SimpleConfigSourceWithPriority(0, empty));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(sources, false);

        ConfigValue fallback = ConfigValue.builder()
                .withName("missing")
                .withValue("fallbackValue")
                .build();

        ConfigSourceInterceptorContext ctx = new SimpleInterceptorContext(
                Collections.emptyIterator(),
                fallback);

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertSame("When no source provides the property, context.proceed must be returned",
                fallback, result);
    }

    @Test
    public void testIterateNamesMergesContextAndConfigSources() {
        // Context iterator yields "a"
        Iterator<String> ctxIter = Arrays.asList("a").iterator();

        // Config source yields "b" and "c"
        ConfigSource cs = new SimpleConfigSource("cs", 100,
                new HashMap<String, String>() {{
                    put("b", "valB");
                    put("c", "valC");
                }});
        List<SmallRyeConfig.ConfigSourceWithPriority> sources = Collections.singletonList(
                new SimpleConfigSourceWithPriority(0, cs));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(sources, false);
        ConfigSourceInterceptorContext ctx = new SimpleInterceptorContext(ctxIter, null);

        Iterator<String> merged = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (merged.hasNext()) {
            collected.add(merged.next());
        }

        // Expected order: first all names from context, then from the config source
        assertEquals(Arrays.asList("a", "b", "c"), collected);
    }

    @Test
    public void testIterateNamesHandlesEmptyIteratorsGracefully() {
        // Both context and config source are empty.
        ConfigSource emptySource = new SimpleConfigSource("empty", 0, Collections.emptyMap());
        List<SmallRyeConfig.ConfigSourceWithPriority> sources = Collections.singletonList(
                new SimpleConfigSourceWithPriority(0, emptySource));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(sources, false);
        ConfigSourceInterceptorContext ctx = new SimpleInterceptorContext(
                Collections.emptyIterator(),
                null);

        Iterator<String> it = interceptor.iterateNames(ctx);
        assertFalse("Iterator must report no elements", it.hasNext());
    }

    @Test
    public void testNegativeFlagAccessor() {
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.emptyList(),
                true);
        assertTrue(interceptor.negative());

        interceptor = new SmallRyeConfigSources(
                Collections.emptyList(),
                false);
        assertFalse(interceptor.negative());
    }

    @Test
    public void testWrapperWrapReturnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Create a ConfigValueConfigSource directly (via wrapper) and ensure wrap is idempotent.
        ConfigSource cs = new SimpleConfigSource("src", 123, Collections.emptyMap());
        ConfigValueConfigSource wrapped = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(cs);
        // wrapped is already a ConfigValueConfigSource, so a second wrap returns the same object.
        ConfigValueConfigSource twice = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(wrapped);
        assertSame("wrap must return the original instance when already a ConfigValueConfigSource",
                wrapped, twice);
    }

    @Test
    public void testWrapperGetConfigValueCreatesCorrectConfigValue() {
        Map<String, String> props = new HashMap<>();
        props.put("my.key", "myValue");
        ConfigSource cs = new SimpleConfigSource("mySource", 42, props);

        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(cs);
        ConfigValue cv = wrapper.getConfigValue("my.key");
        assertNotNull(cv);
        assertEquals("my.key", cv.getName());
        assertEquals("myValue", cv.getValue());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(42, cv.getConfigSourceOrdinal());
    }

    @Test
    public void testWrapperExposesUnderlyingPropertiesAndNames() {
        Map<String, String> props = new HashMap<>();
        props.put("k1", "v1");
        props.put("k2", "v2");
        ConfigSource cs = new SimpleConfigSource("sourceX", 7, props);

        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(cs);

        // getProperties()
        assertEquals(props, wrapper.getProperties());

        // getPropertyNames()
        assertEquals(new HashSet<>(Arrays.asList("k1", "k2")), wrapper.getPropertyNames());

        // getName() and getOrdinal()
        assertEquals("sourceX", wrapper.getName());
        assertEquals(7, wrapper.getOrdinal());
    }
}
