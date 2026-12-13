package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link SmallRyeConfigSources}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public methods {@code getValue}, {@code iterateNames} and {@code negative}</li>
 *   <li>Filtering based on the {@code negative} flag and source priority</li>
 *   <li>Fallback to {@link ConfigSourceInterceptorContext#proceed(String)}</li>
 *   <li>Iterator behaviour when context iterator is empty or when a source returns no property names</li>
 *   <li>{@link SmallRyeConfigSources.ConfigValueConfigSourceWrapper#wrap(ConfigSource)} handling of already‑wrapped sources</li>
 * </ul>
 */
public class SmallRyeConfigSourcesTest {

    /** Simple mutable {@link ConfigSource} implementation used in the tests. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props = new LinkedHashMap<>();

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
    }

    /** Dummy {@link ConfigValueConfigSource} used to test the {@code wrap} method. */
    private static class DummyConfigValueConfigSource implements ConfigValueConfigSource {
        private final ConfigSource delegate;

        DummyConfigValueConfigSource(ConfigSource delegate) {
            this.delegate = delegate;
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            // delegate to the underlying ConfigSource for simplicity
            String v = delegate.getValue(propertyName);
            if (v == null) {
                return null;
            }
            return ConfigValue.builder()
                    .withName(propertyName)
                    .withValue(v)
                    .withRawValue(v)
                    .withConfigSourceName(delegate.getName())
                    .withConfigSourceOrdinal(delegate.getOrdinal())
                    .build();
        }

        @Override
        public Map<String, ConfigValue> getConfigValueProperties() {
            Map<String, ConfigValue> result = new LinkedHashMap<>();
            for (Map.Entry<String, String> e : delegate.getProperties().entrySet()) {
                result.put(e.getKey(), ConfigValue.builder()
                        .withName(e.getKey())
                        .withValue(e.getValue())
                        .withRawValue(e.getValue())
                        .withConfigSourceName(delegate.getName())
                        .withConfigSourceOrdinal(delegate.getOrdinal())
                        .build());
            }
            return result;
        }

        @Override
        public Map<String, String> getProperties() {
            return delegate.getProperties();
        }

        @Override
        public String getValue(String propertyName) {
            return delegate.getValue(propertyName);
        }

        @Override
        public Set<String> getPropertyNames() {
            return delegate.getPropertyNames();
        }

        @Override
        public String getName() {
            return delegate.getName();
        }

        @Override
        public int getOrdinal() {
            return delegate.getOrdinal();
        }
    }

    private ConfigSourceInterceptorContext mockContext;

    @Before
    public void setUp() {
        mockContext = Mockito.mock(ConfigSourceInterceptorContext.class);
    }

    /** -----------------------------------------------------------------------
     *  List of public methods in SmallRyeConfigSources (including inherited ones)
     *  -----------------------------------------------------------------------
     *  1. ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
     *  2. Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
     *  3. boolean negative()               // package‑private, but visible to tests in same package
     *  4. static ConfigValueConfigSource wrap(ConfigSource configSource)   // inner class
     * ----------------------------------------------------------------------- */

    /** ------------------------  BASIC FUNCTIONALITY TESTS ------------------------ */

    @Test
    public void testGetValue_FoundInFirstSource() {
        // source contains the key
        Map<String, String> props = new LinkedHashMap<>();
        props.put("my.key", "firstValue");
        SimpleConfigSource source = new SimpleConfigSource("source1", 100, props);
        SmallRyeConfig.ConfigSourceWithPriority cw = new SmallRyeConfig.ConfigSourceWithPriority(source, 100);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.singletonList(cw), false);

        // context.proceed should NOT be called, but we set a dummy return just in case
        ConfigValue fallback = ConfigValue.builder().withName("my.key").withValue("fallback").build();
        Mockito.when(mockContext.proceed("my.key")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(mockContext, "my.key");

        assertNotNull(result);
        assertEquals("my.key", result.getName());
        assertEquals("firstValue", result.getValue());
        // position should be 0 because it is the first (and only) source in the list
        assertEquals(0, result.getConfigSourcePosition());

        // verify that proceed was never invoked
        Mockito.verify(mockContext, Mockito.never()).proceed(Mockito.anyString());
    }

    @Test
    public void testGetValue_NotFoundFallsBackToContext() {
        SimpleConfigSource source = new SimpleConfigSource("source1", 100, Collections.emptyMap());
        SmallRyeConfig.ConfigSourceWithPriority cw = new SmallRyeConfig.ConfigSourceWithPriority(source, 100);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.singletonList(cw), false);

        ConfigValue fallback = ConfigValue.builder()
                .withName("missing.key")
                .withValue("fallbackValue")
                .build();
        Mockito.when(mockContext.proceed("missing.key")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(mockContext, "missing.key");

        assertSame(fallback, result);
        Mockito.verify(mockContext, Mockito.times(1)).proceed("missing.key");
    }

    @Test
    public void testNegativeFlag_IncludesNegativePrioritySources() {
        // source with negative priority
        SimpleConfigSource negSource = new SimpleConfigSource("negSource", 200,
                Collections.singletonMap("neg.key", "negValue"));
        SmallRyeConfig.ConfigSourceWithPriority cwNeg = new SmallRyeConfig.ConfigSourceWithPriority(negSource, -10);

        // source with positive priority (should be ignored when negative==true)
        SimpleConfigSource posSource = new SimpleConfigSource("posSource", 200,
                Collections.singletonMap("pos.key", "posValue"));
        SmallRyeConfig.ConfigSourceWithPriority cwPos = new SmallRyeConfig.ConfigSourceWithPriority(posSource, 10);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Arrays.asList(cwNeg, cwPos), true); // negative flag = true

        // context fallback (should not be used for the key present in negative source)
        ConfigValue fallback = ConfigValue.builder().withName("neg.key").withValue("fallback").build();
        Mockito.when(mockContext.proceed("neg.key")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(mockContext, "neg.key");

        assertNotNull(result);
        assertEquals("neg.key", result.getName());
        assertEquals("negValue", result.getValue());
        assertEquals(0, result.getConfigSourcePosition()); // first (and only) matching source
        Mockito.verify(mockContext, Mockito.never()).proceed(Mockito.anyString());
        // verify that the negative flag is indeed true
        assertTrue(interceptor.negative());
    }

    @Test
    public void testNegativeFlag_ExcludesNegativePrioritySources() {
        // source with negative priority – should be filtered out because negative flag is false
        SimpleConfigSource negSource = new SimpleConfigSource("negSource", 200,
                Collections.singletonMap("neg.key", "negValue"));
        SmallRyeConfig.ConfigSourceWithPriority cwNeg = new SmallRyeConfig.ConfigSourceWithPriority(negSource, -5);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.singletonList(cwNeg), false); // negative flag = false

        ConfigValue fallback = ConfigValue.builder()
                .withName("neg.key")
                .withValue("fallbackValue")
                .build();
        Mockito.when(mockContext.proceed("neg.key")).thenReturn(fallback);

        ConfigValue result = interceptor.getValue(mockContext, "neg.key");

        assertSame(fallback, result);
        Mockito.verify(mockContext, Mockito.times(1)).proceed("neg.key");
        assertFalse(interceptor.negative());
    }

    /** ------------------------  ITERATE NAMES TESTS ------------------------ */

    @Test
    public void testIterateNames_ComposesContextAndSources() {
        // Context iterator returns one name
        Iterator<String> ctxIter = Collections.singletonList("ctxOnly").iterator();
        Mockito.when(mockContext.iterateNames()).thenReturn(ctxIter);

        // Source with two property names
        Map<String, String> srcProps = new LinkedHashMap<>();
        srcProps.put("src.one", "v1");
        srcProps.put("src.two", "v2");
        SimpleConfigSource source = new SimpleConfigSource("src", 100, srcProps);
        SmallRyeConfig.ConfigSourceWithPriority cw = new SmallRyeConfig.ConfigSourceWithPriority(source, 100);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.singletonList(cw), false);

        Iterator<String> it = interceptor.iterateNames(mockContext);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Expected order: context name first, then source property names in iteration order
        assertThat(collected, contains("ctxOnly", "src.one", "src.two"));
    }

    @Test
    public void testIterateNames_SkipsEmptyOrNullPropertyNames() {
        // Context iterator is empty
        Mockito.when(mockContext.iterateNames()).thenReturn(Collections.emptyIterator());

        // Source that returns null property names
        ConfigSource nullNamesSource = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
            @Override public String getValue(String propertyName) { return null; }
            @Override public String getName() { return "nullNames"; }
            @Override public int getOrdinal() { return 0; }
            @Override public Set<String> getPropertyNames() { return null; }
        };
        SmallRyeConfig.ConfigSourceWithPriority cw = new SmallRyeConfig.ConfigSourceWithPriority(nullNamesSource, 0);

        // Source that returns an empty set
        ConfigSource emptySetSource = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
            @Override public String getValue(String propertyName) { return null; }
            @Override public String getName() { return "emptySet"; }
            @Override public int getOrdinal() { return 0; }
            @Override public Set<String> getPropertyNames() { return Collections.emptySet(); }
        };
        SmallRyeConfig.ConfigSourceWithPriority cw2 = new SmallRyeConfig.ConfigSourceWithPriority(emptySetSource, 0);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Arrays.asList(cw, cw2), false);

        Iterator<String> it = interceptor.iterateNames(mockContext);
        assertFalse(it.hasNext()); // nothing to iterate
    }

    /** ------------------------  WRAP METHOD TESTS ------------------------ */

    @Test
    public void testWrap_ReturnsSameInstanceIfAlreadyConfigValueConfigSource() {
        SimpleConfigSource source = new SimpleConfigSource("src", 1, Collections.singletonMap("a", "b"));
        DummyConfigValueConfigSource already = new DummyConfigValueConfigSource(source);
        ConfigValueConfigSource result = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(already);
        // Should be the same instance, not a new wrapper
        assertSame(already, result);
    }

    @Test
    public void testWrap_WrapsPlainConfigSource() {
        SimpleConfigSource source = new SimpleConfigSource("plain", 10,
                Collections.singletonMap("k", "v"));
        ConfigValueConfigSource wrapped = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);
        assertNotNull(wrapped);
        // The returned object must implement ConfigValueConfigSource
        assertTrue(wrapped instanceof SmallRyeConfigSources.ConfigValueConfigSourceWrapper);
        // Verify delegation works
        ConfigValue cv = wrapped.getConfigValue("k");
        assertNotNull(cv);
        assertEquals("k", cv.getName());
        assertEquals("v", cv.getValue());
        assertEquals(source.getName(), cv.getConfigSourceName());
        assertEquals(source.getOrdinal(), cv.getConfigSourceOrdinal());
    }

    /** ------------------------  EDGE CASES FOR getValue ------------------------ */

    @Test
    public void testGetValue_MultipleSources_FirstMatchWins() {
        // First source has the key
        SimpleConfigSource src1 = new SimpleConfigSource("src1", 100,
                Collections.singletonMap("dup.key", "value1"));
        // Second source also has the same key but with a different value
        SimpleConfigSource src2 = new SimpleConfigSource("src2", 200,
                Collections.singletonMap("dup.key", "value2"));

        SmallRyeConfig.ConfigSourceWithPriority cw1 = new SmallRyeConfig.ConfigSourceWithPriority(src1, 100);
        SmallRyeConfig.ConfigSourceWithPriority cw2 = new SmallRyeConfig.ConfigSourceWithPriority(src2, 200);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Arrays.asList(cw1, cw2), false);

        ConfigValue result = interceptor.getValue(mockContext, "dup.key");

        assertEquals("value1", result.getValue());
        assertEquals(0, result.getConfigSourcePosition()); // first source wins
    }

    @Test
    public void testGetValue_ContextProceedReturnsNull() {
        SimpleConfigSource source = new SimpleConfigSource("src", 100, Collections.emptyMap());
        SmallRyeConfig.ConfigSourceWithPriority cw = new SmallRyeConfig.ConfigSourceWithPriority(source, 100);
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Collections.singletonList(cw), false);

        // Simulate context.proceed returning null (unlikely but possible)
        Mockito.when(mockContext.proceed("unknown")).thenReturn(null);

        ConfigValue result = interceptor.getValue(mockContext, "unknown");
        assertNull(result);
        Mockito.verify(mockContext, Mockito.times(1)).proceed("unknown");
    }

    /** ------------------------  EDGE CASES FOR iterateNames ------------------------ */

    @Test
    public void testIterateNames_RecursivelySkipsEmptySources() {
        // Context iterator empty
        Mockito.when(mockContext.iterateNames()).thenReturn(Collections.emptyIterator());

        // First source returns empty set
        SimpleConfigSource emptySource = new SimpleConfigSource("empty", 0, Collections.emptyMap());
        SmallRyeConfig.ConfigSourceWithPriority cwEmpty = new SmallRyeConfig.ConfigSourceWithPriority(emptySource, 0);

        // Second source returns real properties
        Map<String, String> props = new LinkedHashMap<>();
        props.put("real.key", "realValue");
        SimpleConfigSource realSource = new SimpleConfigSource("real", 0, props);
        SmallRyeConfig.ConfigSourceWithPriority cwReal = new SmallRyeConfig.ConfigSourceWithPriority(realSource, 0);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                Arrays.asList(cwEmpty, cwReal), false);

        Iterator<String> it = interceptor.iterateNames(mockContext);
        assertTrue(it.hasNext());
        assertEquals("real.key", it.next());
        assertFalse(it.hasNext());
    }

    /** ------------------------  SERIALIZATION CHECK (sanity) ------------------------ */

    @Test
    public void testConfigValueConfigSourceWrapper_isSerializable() {
        SimpleConfigSource source = new SimpleConfigSource("serial", 5,
                Collections.singletonMap("s", "v"));
        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(source);
        assertTrue(wrapper instanceof java.io.Serializable);
    }
}
