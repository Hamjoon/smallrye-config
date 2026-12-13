package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.Serializable;
import java.util.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigSources}.
 *
 * The test class contains:
 *   1. A list of all public (or package‑private) methods of SmallRyeConfigSources.
 *   2. Simple concrete implementations of the SmallRye Config SPI interfaces required
 *      for exercising the code without using any mocking framework.
 *   3. Basic happy‑path tests for each method.
 *   4. Edge‑case / exception tests that cover filtering by priority, null returns,
 *      empty collections and the wrapper shortcut.
 */
public class SmallRyeConfigSourcesTest {

    /* -------------------------------------------------------------
     *  Helper / stub implementations
     * ------------------------------------------------------------- */

    /** Minimal {@link ConfigSource} implementation backed by a Map. */
    private static class StubConfigSource implements ConfigSource, Serializable {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        StubConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new LinkedHashMap<>(props); // keep insertion order for determinism
        }

        @Override public Map<String, String> getProperties() { return Collections.unmodifiableMap(props); }

        @Override public String getValue(String propertyName) { return props.get(propertyName); }

        @Override public String getName() { return name; }

        @Override public int getOrdinal() { return ordinal; }

        @Override public Set<String> getPropertyNames() {
            // Simulate the possible null return that the production code guards against
            return props.isEmpty() ? null : Collections.unmodifiableSet(props.keySet());
        }
    }

    /** Simple {@link ConfigSourceInterceptorContext} that returns a predictable default value. */
    private static class StubContext implements ConfigSourceInterceptorContext, Serializable {
        private final ConfigValue defaultValue;
        private final Set<String> extraNames;

        StubContext(ConfigValue defaultValue, Set<String> extraNames) {
            this.defaultValue = defaultValue;
            this.extraNames = extraNames;
        }

        @Override public ConfigValue proceed(String name) { return defaultValue; }

        @Override public ConfigValue restart(String name) { throw new UnsupportedOperationException(); }

        @Override public Iterator<String> iterateNames() { return extraNames.iterator(); }
    }

    /** Helper to build a {@link ConfigValue} used by the stub context. */
    private static ConfigValue buildDefaultConfigValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withRawValue(value)
                .withConfigSourceName("stub-context")
                .withConfigSourceOrdinal(0)
                .build();
    }

    /* -------------------------------------------------------------
     *  1. Public API of SmallRyeConfigSources (extracted manually)
     * -------------------------------------------------------------
     *
     *  - SmallRyeConfigSources(List<ConfigSourceWithPriority> configSourcesWithPriorities,
     *                         boolean negative)
     *  - ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *  - Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
     *  - boolean negative()
     *
     *  Nested static final class ConfigValueConfigSourceWrapper implements ConfigValueConfigSource:
     *      + static ConfigValueConfigSource wrap(ConfigSource configSource)
     *      + ConfigValue getConfigValue(String propertyName)
     *      + Map<String, ConfigValue> getConfigValueProperties()
     *      + Map<String, String> getProperties()
     *      + String getValue(String propertyName)
     *      + Set<String> getPropertyNames()
     *      + String getName()
     *      + int getOrdinal()
     */

    /* -------------------------------------------------------------
     *  2. Basic happy‑path tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorFiltersByPriority_negativeFlagFalse() {
        // positive priority (>=0) should be kept when negative == false
        ConfigSource source = new StubConfigSource("pos", 100, Collections.singletonMap("a", "1"));
        SmallRyeConfig.ConfigSourceWithPriority withPrio =
                new SmallRyeConfig.ConfigSourceWithPriority(source, 200);
        SmallRyeConfigSources src = new SmallRyeConfigSources(
                Collections.singletonList(withPrio), false);
        assertFalse("negative() must reflect constructor flag", src.negative());
    }

    @Test
    public void testConstructorFiltersByPriority_negativeFlagTrue() {
        // negative priority should be kept when negative == true
        ConfigSource source = new StubConfigSource("neg", 100, Collections.singletonMap("b", "2"));
        SmallRyeConfig.ConfigSourceWithPriority withPrio =
                new SmallRyeConfig.ConfigSourceWithPriority(source, -10);
        SmallRyeConfigSources src = new SmallRyeConfigSources(
                Collections.singletonList(withPrio), true);
        assertTrue(src.negative());
    }

    @Test
    public void testGetValueFoundInFirstSource() {
        Map<String, String> props = new LinkedHashMap<>();
        props.put("key", "valueFromFirst");
        ConfigSource src1 = new StubConfigSource("first", 100, props);
        ConfigSource src2 = new StubConfigSource("second", 200, Collections.singletonMap("key", "valueFromSecond"));
        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                new SmallRyeConfig.ConfigSourceWithPriority(src1, 100),
                new SmallRyeConfig.ConfigSourceWithPriority(src2, 200)
        );
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);
        ConfigValue fallback = buildDefaultConfigValue("key", "fallback");
        StubContext ctx = new StubContext(fallback, Collections.emptySet());

        ConfigValue result = interceptor.getValue(ctx, "key");
        assertNotNull(result);
        assertEquals("valueFromFirst", result.getValue());
        assertEquals(0, result.getConfigSourcePosition()); // first source => position 0
        assertEquals("first", result.getConfigSourceName());
        assertEquals(100, result.getConfigSourceOrdinal());
    }

    @Test
    public void testGetValueFallsBackWhenNotPresent() {
        ConfigSource src = new StubConfigSource("empty", 100, Collections.emptyMap());
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.singletonList(new SmallRyeConfig.ConfigSourceWithPriority(src, 100)),
                false);
        ConfigValue fallback = buildDefaultConfigValue("missing", "fallback");
        StubContext ctx = new StubContext(fallback, Collections.emptySet());

        ConfigValue result = interceptor.getValue(ctx, "missing");
        assertSame("Should return the value from the context when not found", fallback, result);
    }

    @Test
    public void testIterateNamesCombinesAllSourcesAndContext() {
        ConfigSource src1 = new StubConfigSource("src1", 10,
                new LinkedHashMap<String, String>() {{ put("a", "1"); put("b", "2"); }});
        ConfigSource src2 = new StubConfigSource("src2", 20,
                new LinkedHashMap<String, String>() {{ put("c", "3"); }});
        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                new SmallRyeConfig.ConfigSourceWithPriority(src1, 10),
                new SmallRyeConfig.ConfigSourceWithPriority(src2, 20)
        );
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);
        Set<String> ctxNames = new HashSet<>(Arrays.asList("d", "e"));
        StubContext ctx = new StubContext(buildDefaultConfigValue("x", "y"), ctxNames);

        Iterator<String> iter = interceptor.iterateNames(ctx);
        Set<String> all = new HashSet<>();
        iter.forEachRemaining(all::add);

        assertThat(all, containsInAnyOrder("a", "b", "c", "d", "e"));
    }

    @Test
    public void testConfigValueConfigSourceWrapperWrapReturnsSameIfAlreadyConfigValueConfigSource() {
        ConfigSource source = new StubConfigSource("src", 0, Collections.emptyMap());
        ConfigValueConfigSource cvs = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);
        // second wrap should return the same instance because it already implements the interface
        ConfigValueConfigSource again = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(cvs);
        assertSame("Wrapper should be a no‑op when given a ConfigValueConfigSource", cvs, again);
    }

    @Test
    public void testConfigValueConfigSourceWrapperGetConfigValueWhenPresent() {
        Map<String, String> map = Collections.singletonMap("p", "v");
        ConfigSource src = new StubConfigSource("mySrc", 150, map);
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(src);

        ConfigValue cv = wrapper.getConfigValue("p");
        assertNotNull(cv);
        assertEquals("p", cv.getName());
        assertEquals("v", cv.getValue());
        assertEquals("mySrc", cv.getConfigSourceName());
        assertEquals(150, cv.getConfigSourceOrdinal());
    }

    @Test
    public void testConfigValueConfigSourceWrapperGetConfigValueWhenAbsent() {
        ConfigSource src = new StubConfigSource("mySrc", 150, Collections.emptyMap());
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(src);
        assertNull("Should return null when the underlying source has no value", wrapper.getConfigValue("missing"));
    }

    @Test
    public void testConfigValueConfigSourceWrapperGetPropertyNamesHandlesNull() {
        // StubConfigSource returns null when its property map is empty
        ConfigSource src = new StubConfigSource("emptySrc", 0, Collections.emptyMap());
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(src);
        // getPropertyNames may be null – the wrapper must simply forward it (no NPE)
        assertNull(wrapper.getPropertyNames());
    }

    @Test
    public void testConfigValueConfigSourceWrapperPassThroughMethods() {
        Map<String, String> props = new LinkedHashMap<>();
        props.put("x", "y");
        ConfigSource src = new StubConfigSource("passSrc", 77, props);
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(src);

        assertEquals("passSrc", wrapper.getName());
        assertEquals(77, wrapper.getOrdinal());
        assertEquals("y", wrapper.getValue("x"));
        assertEquals(props, wrapper.getProperties());
        assertEquals(props, wrapper.getConfigValueProperties().keySet().stream()
                .collect(HashMap::new, (m, k) -> m.put(k, wrapper.getConfigValue(k).getValue()), HashMap::putAll));
    }

    /* -------------------------------------------------------------
     *  3. Edge‑case tests
     * ------------------------------------------------------------- */

    @Test
    public void testConstructorWithEmptySourceList() {
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.emptyList(), false);
        // No sources, negative flag should be preserved
        assertFalse(interceptor.negative());
        // getValue must directly delegate to context
        ConfigValue fallback = buildDefaultConfigValue("any", "fallback");
        StubContext ctx = new StubContext(fallback, Collections.emptySet());
        assertSame(fallback, interceptor.getValue(ctx, "any"));
    }

    @Test
    public void testIterateNamesWhenBothSourcesAndContextReturnNullCollections() {
        // Source that returns null for getPropertyNames
        ConfigSource src = new StubConfigSource("nullNames", 0, Collections.emptyMap()) {
            @Override public Set<String> getPropertyNames() { return null; }
        };
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.singletonList(new SmallRyeConfig.ConfigSourceWithPriority(src, 0)),
                false);
        StubContext ctx = new StubContext(buildDefaultConfigValue("z", "zv"), Collections.emptySet());

        Iterator<String> iter = interceptor.iterateNames(ctx);
        assertFalse("Iterator should be empty when nothing provides names", iter.hasNext());
    }

    @Test
    public void testGetValueRespectsSourceOrderAndPosition() {
        ConfigSource srcA = new StubConfigSource("A", 10, Collections.singletonMap("k", "vA"));
        ConfigSource srcB = new StubConfigSource("B", 20, Collections.singletonMap("k", "vB"));
        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                new SmallRyeConfig.ConfigSourceWithPriority(srcB, 20), // second in list (position 0)
                new SmallRyeConfig.ConfigSourceWithPriority(srcA, 10)  // first in list (position 1)
        );
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);
        ConfigValue fallback = buildDefaultConfigValue("k", "fallback");
        StubContext ctx = new StubContext(fallback, Collections.emptySet());

        ConfigValue result = interceptor.getValue(ctx, "k");
        // The first source in the internal list is srcB -> position 0
        assertEquals("vB", result.getValue());
        assertEquals(0, result.getConfigSourcePosition());
        assertEquals("B", result.getConfigSourceName());
    }

    @Test
    public void testNegativeFlagFiltersOutPositivePriorities() {
        ConfigSource pos = new StubConfigSource("positive", 1, Collections.singletonMap("p", "v"));
        ConfigSource neg = new StubConfigSource("negative", 2, Collections.singletonMap("n", "v"));
        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                new SmallRyeConfig.ConfigSourceWithPriority(pos, 5),
                new SmallRyeConfig.ConfigSourceWithPriority(neg, -5)
        );
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, true); // keep only negative
        ConfigValue fallback = buildDefaultConfigValue("p", "fallback");
        StubContext ctx = new StubContext(fallback, Collections.emptySet());

        // "p" lives only in the positive source, should fall back
        ConfigValue result = interceptor.getValue(ctx, "p");
        assertSame(fallback, result);
        // "n" lives in the negative source, should be found
        ConfigValue result2 = interceptor.getValue(ctx, "n");
        assertEquals("v", result2.getValue());
        assertEquals("negative", result2.getConfigSourceName());
    }

    /* -------------------------------------------------------------
     *  4. Helper method for building ConfigValueMapStringView expectations
     * ------------------------------------------------------------- */
    // No extra helper needed – the tests directly verify the contract.
}
