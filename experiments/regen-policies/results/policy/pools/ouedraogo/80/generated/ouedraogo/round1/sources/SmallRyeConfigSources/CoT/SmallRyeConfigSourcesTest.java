package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.Serializable;
import java.lang.reflect.Field;
import java.util.*;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link SmallRyeConfigSources}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Basic functional behaviour of {@code getValue}, {@code iterateNames} and {@code negative()}</li>
 *   <li>Edge‑case handling such as empty source lists, {@code null} property name sets and wrapper behaviour</li>
 *   <li>Exception scenarios (e.g. when a {@link ConfigSourceInterceptorContext} is not expected to be called)</li>
 * </ul>
 */
public class SmallRyeConfigSourcesTest {

    /* ---------------------------------------------------------------------- */
    /*  1.  Public methods of SmallRyeConfigSources (extracted from the source) */
    /* ---------------------------------------------------------------------- */
    // ConfigValue getValue(ConfigSourceInterceptorContext context, String name)
    // Iterator<String> iterateNames(ConfigSourceInterceptorContext context)
    // boolean negative()
    // static final class ConfigValueConfigSourceWrapper implements ConfigValueConfigSource, Serializable
    //   ConfigValue getConfigValue(String propertyName)
    //   Map<String, ConfigValue> getConfigValueProperties()
    //   Map<String, String> getProperties()
    //   String getValue(String propertyName)
    //   Set<String> getPropertyNames()
    //   String getName()
    //   int getOrdinal()
    //   static ConfigValueConfigSource wrap(ConfigSource configSource)

    /* ---------------------------------------------------------------------- */
    /*  Helper classes used in the tests                                        */
    /* ---------------------------------------------------------------------- */

    /** Simple {@link ConfigSource} implementation used for wrapper tests. */
    private static class SimpleConfigSource implements ConfigSource, Serializable {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;
        private final Set<String> propertyNames; // may be null to test edge‑case

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties, Set<String> propertyNames) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
            this.propertyNames = propertyNames;
        }

        @Override public Map<String, String> getProperties() { return Collections.unmodifiableMap(properties); }
        @Override public String getValue(String propertyName) { return properties.get(propertyName); }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
        @Override public Set<String> getPropertyNames() { return propertyNames; }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} implementation for tests. */
    private static class TestContext implements ConfigSourceInterceptorContext {
        private final ConfigValue fallbackValue;
        private final Iterator<String> namesIterator;

        TestContext(ConfigValue fallbackValue, Iterator<String> namesIterator) {
            this.fallbackValue = fallbackValue;
            this.namesIterator = namesIterator;
        }

        @Override public ConfigValue proceed(String name) { return fallbackValue; }
        @Override public ConfigValue restart(String name) { throw new UnsupportedOperationException(); }
        @Override public Iterator<String> iterateNames() { return namesIterator; }
    }

    /** Stub {@link ConfigValueConfigSource} that returns a pre‑defined {@link ConfigValue}. */
    private static class StubConfigValueConfigSource implements ConfigValueConfigSource, Serializable {
        private final Map<String, ConfigValue> values;
        private final Set<String> propertyNames;
        private final String name;
        private final int ordinal;

        StubConfigValueConfigSource(String name, int ordinal, Map<String, ConfigValue> values, Set<String> propertyNames) {
            this.name = name;
            this.ordinal = ordinal;
            this.values = new HashMap<>(values);
            this.propertyNames = propertyNames;
        }

        @Override public ConfigValue getConfigValue(String propertyName) { return values.get(propertyName); }
        @Override public Map<String, ConfigValue> getConfigValueProperties() {
            return Collections.unmodifiableMap(values);
        }
        @Override public Map<String, String> getProperties() {
            Map<String, String> map = new HashMap<>();
            for (Map.Entry<String, ConfigValue> e : values.entrySet()) {
                map.put(e.getKey(), e.getValue().getValue());
            }
            return map;
        }
        @Override public String getValue(String propertyName) {
            ConfigValue cv = values.get(propertyName);
            return cv != null ? cv.getValue() : null;
        }
        @Override public Set<String> getPropertyNames() { return propertyNames; }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return ordinal; }
    }

    /* ---------------------------------------------------------------------- */
    /*  2.  Basic functional tests                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNegativeFlag() throws Exception {
        SmallRyeConfigSources srcPositive = new SmallRyeConfigSources(Collections.emptyList(), false);
        assertFalse("negative() should be false when constructed with false", srcPositive.negative());

        SmallRyeConfigSources srcNegative = new SmallRyeConfigSources(Collections.emptyList(), true);
        assertTrue("negative() should be true when constructed with true", srcNegative.negative());
    }

    @Test
    public void testGetValueFoundInFirstSource() throws Exception {
        // Prepare a ConfigValue that the stub source will return
        ConfigValue expected = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .withRawValue("myValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(100)
                .build();

        // Stub source returns the ConfigValue for the exact key
        Map<String, ConfigValue> values = Collections.singletonMap("my.key", expected);
        StubConfigValueConfigSource stubSource = new StubConfigValueConfigSource(
                "testSource", 100, values, Collections.singleton("my.key"));

        // Build SmallRyeConfigSources instance with the stub source injected via reflection
        SmallRyeConfigSources cfg = new SmallRyeConfigSources(Collections.emptyList(), false);
        injectConfigSources(cfg, Collections.singletonList(stubSource));

        // Context should never be invoked because the value is found in the source list
        ConfigSourceInterceptorContext ctx = new TestContext(
                ConfigValue.builder().withName("fallback").withValue("fallback").build(),
                Collections.emptyIterator());

        ConfigValue result = cfg.getValue(ctx, "my.key");
        assertNotNull("Result should not be null", result);
        assertEquals("Returned ConfigValue must have the same name", "my.key", result.getName());
        assertEquals("Returned ConfigValue must have the same value", "myValue", result.getValue());
        assertEquals("ConfigSourcePosition must be 0 for the first source", 0, result.getConfigSourcePosition());
    }

    @Test
    public void testGetValueFallsBackWhenNotFound() throws Exception {
        // No sources contain the key
        SmallRyeConfigSources cfg = new SmallRyeConfigSources(Collections.emptyList(), false);
        injectConfigSources(cfg, Collections.emptyList());

        ConfigValue fallback = ConfigValue.builder()
                .withName("fallback")
                .withValue("fallbackValue")
                .withRawValue("fallbackValue")
                .withConfigSourceName("fallbackSource")
                .withConfigSourceOrdinal(0)
                .build();

        ConfigSourceInterceptorContext ctx = new TestContext(fallback, Collections.emptyIterator());

        ConfigValue result = cfg.getValue(ctx, "unknown.key");
        assertSame("When not found, the result must be the value returned by context.proceed()", fallback, result);
    }

    @Test
    public void testIterateNamesAggregatesAllNames() throws Exception {
        // Source A provides names a1, a2
        StubConfigValueConfigSource sourceA = new StubConfigValueConfigSource(
                "sourceA", 10,
                Collections.emptyMap(),
                new HashSet<>(Arrays.asList("a1", "a2")));

        // Source B provides names b1, and returns null property set (edge case)
        StubConfigValueConfigSource sourceB = new StubConfigValueConfigSource(
                "sourceB", 20,
                Collections.emptyMap(),
                null); // simulate null set

        // Context supplies additional names c1, c2
        Iterator<String> ctxNames = Arrays.asList("c1", "c2").iterator();
        ConfigSourceInterceptorContext ctx = new TestContext(null, ctxNames);

        SmallRyeConfigSources cfg = new SmallRyeConfigSources(Collections.emptyList(), false);
        injectConfigSources(cfg, Arrays.asList(sourceA, sourceB));

        Iterator<String> resultIter = cfg.iterateNames(ctx);
        Set<String> resultSet = new HashSet<>();
        resultIter.forEachRemaining(resultSet::add);

        Set<String> expected = new HashSet<>(Arrays.asList("a1", "a2", "c1", "c2"));
        assertEquals("Aggregated name set must contain all names from sources and context", expected, resultSet);
    }

    /* ---------------------------------------------------------------------- */
    /*  3.  Edge‑case & wrapper specific tests                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testWrapperWrapReturnsSameInstanceIfAlreadyConfigValueConfigSource() {
        // Create a stub that already implements ConfigValueConfigSource
        StubConfigValueConfigSource already = new StubConfigValueConfigSource(
                "already", 5, Collections.emptyMap(), Collections.emptySet());

        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(already);
        assertSame("wrap() must return the original instance when it already implements ConfigValueConfigSource",
                already, wrapped);
    }

    @Test
    public void testWrapperGetConfigValueWhenUnderlyingConfigSourceHasValue() {
        Map<String, String> props = new HashMap<>();
        props.put("test.prop", "testValue");
        SimpleConfigSource simple = new SimpleConfigSource("simpleSource", 42, props,
                Collections.singleton("test.prop"));

        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(simple);
        ConfigValue cv = wrapper.getConfigValue("test.prop");

        assertNotNull("ConfigValue must be non‑null when underlying source contains the property", cv);
        assertEquals("Name must match the property name", "test.prop", cv.getName());
        assertEquals("Value must match the underlying source value", "testValue", cv.getValue());
        assertEquals("Config source name must be delegated", "simpleSource", cv.getConfigSourceName());
        assertEquals("Config source ordinal must be delegated", 42, cv.getConfigSourceOrdinal());
    }

    @Test
    public void testWrapperGetConfigValueReturnsNullWhenPropertyMissing() {
        SimpleConfigSource empty = new SimpleConfigSource("emptySource", 1, Collections.emptyMap(),
                Collections.emptySet());

        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(empty);
        ConfigValue cv = wrapper.getConfigValue("nonexistent");
        assertNull("Wrapper must return null when the underlying ConfigSource returns null for the property", cv);
    }

    @Test
    public void testIterateNamesHandlesNullPropertyNamesGracefully() throws Exception {
        // Source with null property names (edge case)
        StubConfigValueConfigSource sourceWithNull = new StubConfigValueConfigSource(
                "nullPropSource", 0, Collections.emptyMap(), null);

        SmallRyeConfigSources cfg = new SmallRyeConfigSources(Collections.emptyList(), false);
        injectConfigSources(cfg, Collections.singletonList(sourceWithNull));

        // Context returns empty iterator
        ConfigSourceInterceptorContext ctx = new TestContext(null, Collections.emptyIterator());

        Iterator<String> resultIter = cfg.iterateNames(ctx);
        assertFalse("Result iterator should be empty when both source and context provide no names", resultIter.hasNext());
    }

    /* ---------------------------------------------------------------------- */
    /*  4.  Reflection helper to inject configSources into the class under test */
    /* ---------------------------------------------------------------------- */

    /**
     * Uses reflection to set the {@code configSources} field of a {@link SmallRyeConfigSources}
     * instance. This is necessary because the constructor filters the supplied
     * {@code ConfigSourceWithPriority} list, and the tests want to inject stub
     * {@link ConfigValueConfigSource} objects directly.
     */
    private static void injectConfigSources(SmallRyeConfigSources target, List<ConfigValueConfigSource> sources) throws Exception {
        Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(target, sources);
    }
}
