package io.smallrye.config;

import static java.util.Collections.emptyIterator;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

/**
 * Unit tests for {@link SmallRyeConfigSources}.
 *
 * The tests build small concrete implementations of the required
 * {@link ConfigSource}, {@link ConfigSourceInterceptorContext} and
 * {@link SmallRyeConfig.ConfigSourceWithPriority} interfaces/classes
 * – no mocking frameworks are used, complying with the instruction
 * “construct real objects … instead of mocking”.
 */
public class SmallRyeConfigSourcesTest {

    /* ----------------------------------------------------------------------
     * Helper concrete implementations
     * ---------------------------------------------------------------------- */

    /** Simple {@link ConfigSource} that holds a mutable map of properties. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props = new HashMap<>();

        SimpleConfigSource(String name, int ordinal, Map<String, String> initial) {
            this.name = name;
            this.ordinal = ordinal;
            if (initial != null) {
                this.props.putAll(initial);
            }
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

        void put(String key, String value) {
            props.put(key, value);
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue fallbackValue;
        private final Iterator<String> nameIterator;

        SimpleContext(ConfigValue fallbackValue, Iterator<String> nameIterator) {
            this.fallbackValue = fallbackValue;
            this.nameIterator = nameIterator != null ? nameIterator : emptyIterator();
        }

        @Override
        public ConfigValue proceed(String name) {
            // In real usage this would delegate to the next interceptor.
            // For the test we simply return the pre‑configured fallback.
            return fallbackValue;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not used in these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameIterator;
        }
    }

    /** Factory for {@link SmallRyeConfig.ConfigSourceWithPriority} instances.
     *  The real class has a public constructor (ConfigSource source, int priority).
     *  We rely on that signature – it exists in the actual SmallRye library. */
    private static SmallRyeConfig.ConfigSourceWithPriority withPriority(ConfigSource source, int priority) {
        return new SmallRyeConfig.ConfigSourceWithPriority(source, priority);
    }

    /** Convenience method to build a {@link ConfigValue} with the required fields. */
    private static ConfigValue buildConfigValue(String name, String value, String sourceName, int sourceOrdinal) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withRawValue(value)
                .withConfigSourceName(sourceName)
                .withConfigSourceOrdinal(sourceOrdinal)
                .build();
    }

    /* ----------------------------------------------------------------------
     * 1.  Test public method signatures (implicit – compilation guarantees them)
     * ---------------------------------------------------------------------- */

    // No explicit test – the presence of the following @Test methods proves that
    // the public API (getValue, iterateNames, negative) is reachable.

    /* ----------------------------------------------------------------------
     * 2.  Basic functional tests for each public method
     * ---------------------------------------------------------------------- */

    @Test
    public void testNegativeFlagAccessor() {
        SmallRyeConfigSources pos = new SmallRyeConfigSources(Collections.emptyList(), false);
        SmallRyeConfigSources neg = new SmallRyeConfigSources(Collections.emptyList(), true);
        assertFalse(pos.negative());
        assertTrue(neg.negative());
    }

    @Test
    public void testGetValueFoundInFirstConfigSource() {
        // config source 0 contains the property
        SimpleConfigSource cs0 = new SimpleConfigSource("cs0", 100, Map.of("my.prop", "value0"));
        SimpleConfigSource cs1 = new SimpleConfigSource("cs1", 200, Map.of("my.prop", "value1"));

        List<SmallRyeConfig.ConfigSourceWithPriority> list = List.of(
                withPriority(cs0, 0),   // priority 0 → matches negative == false
                withPriority(cs1, 0));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);

        // fallback should never be used
        SimpleContext ctx = new SimpleContext(buildConfigValue("my.prop", "fallback", "fallbackSrc", 0), null);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        assertEquals("value0", result.getValue());
        // position should be 0 because it came from the first config source
        assertEquals(0, result.getConfigSourcePosition());
        // source name/ordinal are taken from the underlying ConfigSource
        assertEquals("cs0", result.getConfigSourceName());
        assertEquals(100, result.getConfigSourceOrdinal());
    }

    @Test
    public void testGetValueFoundInSecondConfigSource() {
        // first source does NOT contain the property, second does
        SimpleConfigSource cs0 = new SimpleConfigSource("cs0", 100, Map.of("other.prop", "ignored"));
        SimpleConfigSource cs1 = new SimpleConfigSource("cs1", 200, Map.of("my.prop", "value1"));

        List<SmallRyeConfig.ConfigSourceWithPriority> list = List.of(
                withPriority(cs0, 0),
                withPriority(cs1, 0));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);

        SimpleContext ctx = new SimpleContext(buildConfigValue("my.prop", "fallback", "fallbackSrc", 0), null);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        assertEquals("value1", result.getValue());
        // position should be 1 because it came from the second config source
        assertEquals(1, result.getConfigSourcePosition());
        assertEquals("cs1", result.getConfigSourceName());
        assertEquals(200, result.getConfigSourceOrdinal());
    }

    @Test
    public void testGetValueNotFoundFallsBackToContext() {
        SimpleConfigSource cs0 = new SimpleConfigSource("cs0", 100, Map.of("a", "1"));
        List<SmallRyeConfig.ConfigSourceWithPriority> list = List.of(withPriority(cs0, 0));

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);

        ConfigValue fallback = buildConfigValue("my.prop", "fallback", "fallbackSrc", 0);
        SimpleContext ctx = new SimpleContext(fallback, null);

        ConfigValue result = interceptor.getValue(ctx, "my.prop");

        assertSame(fallback, result);
    }

    @Test
    public void testIterateNamesCombinesContextAndConfigSources() {
        // Context supplies two names
        Iterator<String> ctxNames = List.of("c1", "c2").iterator();
        SimpleContext ctx = new SimpleContext(null, ctxNames);

        // Config source supplies three names
        SimpleConfigSource cs = new SimpleConfigSource("cs", 100, Map.of(
                "cs1", "v1",
                "cs2", "v2",
                "cs3", "v3"));
        List<SmallRyeConfig.ConfigSourceWithPriority> list = List.of(withPriority(cs, 0));
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Expected order: context names first, then config‑source names
        List<String> expected = List.of("c1", "c2", "cs1", "cs2", "cs3");
        assertEquals(expected, collected);
    }

    @Test
    public void testIterateNamesWhenBothAreEmpty() {
        SimpleContext ctx = new SimpleContext(null, emptyIterator());
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(Collections.emptyList(), false);
        Iterator<String> it = interceptor.iterateNames(ctx);
        assertFalse(it.hasNext());
    }

    /* ----------------------------------------------------------------------
     * 3.  Edge‑case and exception‑handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testNegativeConstructorFiltersCorrectly() {
        // Two sources, one with negative priority, one positive.
        SimpleConfigSource pos = new SimpleConfigSource("positive", 100, Map.of("p", "v"));
        SimpleConfigSource neg = new SimpleConfigSource("negative", 200, Map.of("n", "v"));

        // Simulate a ConfigSourceWithPriority that returns a negative priority for `neg`
        SmallRyeConfig.ConfigSourceWithPriority posPrio = withPriority(pos, 10);
        SmallRyeConfig.ConfigSourceWithPriority negPrio = withPriority(neg, -5);

        // negative == true → we keep only the source whose priority < 0
        SmallRyeConfigSources interceptorNeg = new SmallRyeConfigSources(List.of(posPrio, negPrio), true);
        // negative == false → we keep only the source whose priority >= 0
        SmallRyeConfigSources interceptorPos = new SmallRyeConfigSources(List.of(posPrio, negPrio), false);

        // Verify that each interceptor sees only the expected source
        SimpleContext ctx = new SimpleContext(null, emptyIterator());

        ConfigValue resultNeg = interceptorNeg.getValue(ctx, "n");
        assertNotNull(resultNeg);
        assertEquals("n", resultNeg.getName());
        assertEquals("v", resultNeg.getValue());

        ConfigValue resultPos = interceptorPos.getValue(ctx, "p");
        assertNotNull(resultPos);
        assertEquals("p", resultPos.getName());
        assertEquals("v", resultPos.getValue());

        // The opposite look‑ups must fall back to the context (null in our case)
        ConfigValue missingNeg = interceptorNeg.getValue(ctx, "p");
        assertNull(missingNeg);
        ConfigValue missingPos = interceptorPos.getValue(ctx, "n");
        assertNull(missingPos);
    }

    @Test
    public void testWrapperDoesNotWrapAlreadyConfigValueConfigSource() {
        // Create a ConfigSource that already implements ConfigValueConfigSource
        ConfigValueConfigSource already = new ConfigValueConfigSource() {
            @Override public ConfigValue getConfigValue(String propertyName) { return null; }
            @Override public Map<String, ConfigValue> getConfigValueProperties() { return Map.of(); }
            @Override public String getValue(String propertyName) { return null; }
            @Override public Set<String> getPropertyNames() { return Set.of(); }
            @Override public String getName() { return "wrapped"; }
            @Override public int getOrdinal() { return 0; }
            @Override public Map<String, String> getProperties() { return Map.of(); }
        };

        ConfigValueConfigSource result = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(already);
        // Should be the same instance, not a new wrapper
        assertSame(already, result);
    }

    @Test
    public void testWrapperCreatesWrapperForPlainConfigSource() {
        SimpleConfigSource source = new SimpleConfigSource("plain", 123, Map.of("x", "y"));
        ConfigValueConfigSource wrapped = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);
        assertNotNull(wrapped);
        assertEquals("plain", wrapped.getName());
        assertEquals(123, wrapped.getOrdinal());

        ConfigValue cv = wrapped.getConfigValue("x");
        assertNotNull(cv);
        assertEquals("x", cv.getName());
        assertEquals("y", cv.getValue());
    }

    @Test
    public void testGetValueHandlesNullFromConfigSourceGracefully() {
        // Config source returns null for the requested key
        SimpleConfigSource cs = new SimpleConfigSource("cs", 100, Map.of("some.other", "val"));
        List<SmallRyeConfig.ConfigSourceWithPriority> list = List.of(withPriority(cs, 0));
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);

        ConfigValue fallback = buildConfigValue("missing", "fallback", "fallbackSrc", 0);
        SimpleContext ctx = new SimpleContext(fallback, null);

        ConfigValue result = interceptor.getValue(ctx, "missing");
        // Since the source returned null, we should get the fallback
        assertSame(fallback, result);
    }

    @Test
    public void testIterateNamesSkipsEmptyConfigSource() {
        // Context provides one name, config source provides none
        SimpleContext ctx = new SimpleContext(null, List.of("cOnly").iterator());

        SimpleConfigSource emptyCs = new SimpleConfigSource("empty", 100, Collections.emptyMap());
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                List.of(withPriority(emptyCs, 0)), false);

        Iterator<String> it = interceptor.iterateNames(ctx);
        assertTrue(it.hasNext());
        assertEquals("cOnly", it.next());
        assertFalse(it.hasNext());
    }

    /* ----------------------------------------------------------------------
     * 4.  Helper methods (if any) – already defined above
     * ---------------------------------------------------------------------- */
}
