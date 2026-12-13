package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.Iterator;

import org.junit.Test;

/**
 * Unit tests for {@link SmallRyeConfigSources}.
 *
 * The tests create concrete implementations of the library interfaces
 * (instead of using mocks) and exercise the public behaviour of the
 * class, including:
 *
 * <ul>
 *   <li>the {@code negative()} flag</li>
 *   <li>value lookup via {@code getValue}</li>
 *   <li>name iteration via {@code iterateNames}</li>
 *   <li>the {@code ConfigValueConfigSourceWrapper.wrap} helper</li>
 * </ul>
 *
 * All objects are built using only the constructors and factory methods
 * that appear in the provided source code.
 */
public class SmallRyeConfigSourcesTest {

    /** Simple {@link ConfigSource} implementation used in the tests. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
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

    /** Simple {@link ConfigValueConfigSource} that delegates to a {@link SimpleConfigSource}. */
    private static class SimpleConfigValueConfigSource implements ConfigValueConfigSource {
        private final SimpleConfigSource delegate;

        SimpleConfigValueConfigSource(SimpleConfigSource delegate) {
            this.delegate = delegate;
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            String value = delegate.getValue(propertyName);
            if (value == null) {
                return null;
            }
            return ConfigValue.builder()
                    .withName(propertyName)
                    .withValue(value)
                    .withRawValue(value)
                    .withConfigSourceName(delegate.getName())
                    .withConfigSourceOrdinal(delegate.getOrdinal())
                    .build();
        }

        @Override
        public Map<String, ConfigValue> getConfigValueProperties() {
            Map<String, ConfigValue> result = new LinkedHashMap<>();
            for (String key : delegate.getPropertyNames()) {
                result.put(key, getConfigValue(key));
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

    /** Minimal {@link ConfigSourceInterceptorContext} implementation for the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> nameIterator;
        private final ConfigValue fallbackValue;

        SimpleContext(Iterator<String> nameIterator, ConfigValue fallbackValue) {
            this.nameIterator = nameIterator;
            this.fallbackValue = fallbackValue;
        }

        @Override
        public ConfigValue proceed(String name) {
            // Return the fallback value (used when no source knows the name)
            return fallbackValue;
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not required for these tests");
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameIterator;
        }
    }

    /** Helper to create a {@link ConfigValue} used as a fallback. */
    private ConfigValue fallback(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withRawValue(value)
                .withConfigSourceName("fallback")
                .withConfigSourceOrdinal(0)
                .build();
    }

    @Test
    public void testNegativeFlagIsReturnedCorrectly() {
        // Build a SmallRyeConfigSources with the negative flag set to true.
        SmallRyeConfigSources source = new SmallRyeConfigSources(Collections.emptyList(), true);
        assertTrue("negative() should return true when constructed with true", source.negative());

        // And with false.
        SmallRyeConfigSources source2 = new SmallRyeConfigSources(Collections.emptyList(), false);
        assertFalse("negative() should return false when constructed with false", source2.negative());
    }

    @Test
    public void testGetValueFoundInConfigSource() throws Exception {
        // Prepare a config source that knows the property "my.prop".
        Map<String, String> props = new LinkedHashMap<>();
        props.put("my.prop", "myValue");
        SimpleConfigSource raw = new SimpleConfigSource("test-source", 100, props);
        SimpleConfigValueConfigSource cvs = new SimpleConfigValueConfigSource(raw);

        // Use reflection to inject the config source into SmallRyeConfigSources (bypassing the
        // ConfigSourceWithPriority filtering logic which is not the focus of this test).
        SmallRyeConfigSources target = new SmallRyeConfigSources(Collections.emptyList(), false);
        java.lang.reflect.Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(target, Collections.singletonList(cvs));

        // Context that would return a fallback value if the source does not contain the name.
        SimpleContext ctx = new SimpleContext(Collections.emptyIterator(), fallback("my.prop", "fallback"));

        ConfigValue result = target.getValue(ctx, "my.prop");
        assertNotNull("Result must not be null when the source contains the property", result);
        assertEquals("my.prop", result.getName());
        assertEquals("myValue", result.getValue());
        assertEquals("test-source", result.getConfigSourceName());
        assertEquals(100, result.getConfigSourceOrdinal());
        // Position should be 0 because it is the first (and only) source in the list.
        assertEquals(0, result.getConfigSourcePosition());
    }

    @Test
    public void testGetValueFallsBackWhenNotPresent() throws Exception {
        // No config sources at all.
        SmallRyeConfigSources target = new SmallRyeConfigSources(Collections.emptyList(), false);

        // Context that supplies a fallback ConfigValue.
        ConfigValue fallback = fallback("unknown.prop", "fallbackValue");
        SimpleContext ctx = new SimpleContext(Collections.emptyIterator(), fallback);

        ConfigValue result = target.getValue(ctx, "unknown.prop");
        assertSame("When no source knows the name, the fallback from context must be returned",
                fallback, result);
    }

    @Test
    public void testIterateNamesCombinesContextAndSources() throws Exception {
        // Context provides one name.
        List<String> ctxNames = Arrays.asList("ctxProp1", "ctxProp2");
        SimpleContext ctx = new SimpleContext(ctxNames.iterator(), fallback("any", "fallback"));

        // Config source provides two additional names.
        Map<String, String> sourceProps = new LinkedHashMap<>();
        sourceProps.put("srcPropA", "A");
        sourceProps.put("srcPropB", "B");
        SimpleConfigSource raw = new SimpleConfigSource("src", 200, sourceProps);
        SimpleConfigValueConfigSource cvs = new SimpleConfigValueConfigSource(raw);

        SmallRyeConfigSources target = new SmallRyeConfigSources(Collections.emptyList(), false);
        java.lang.reflect.Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(target, Collections.singletonList(cvs));

        Iterator<String> iterator = target.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        // The iterator must first return the context‑provided names, then the source names,
        // preserving the order of each individual collection.
        List<String> expected = new ArrayList<>();
        expected.addAll(ctxNames);
        expected.addAll(sourceProps.keySet()); // LinkedHashMap keeps insertion order

        assertEquals("All names from context and source must be present and ordered correctly",
                expected, collected);
    }

    @Test
    public void testIterateNamesStopsWhenBothIteratorsAreExhausted() throws Exception {
        // Empty context iterator.
        SimpleContext ctx = new SimpleContext(Collections.emptyIterator(), fallback("any", "fallback"));

        // Empty config source.
        SimpleConfigSource raw = new SimpleConfigSource("empty", 0, Collections.emptyMap());
        SimpleConfigValueConfigSource cvs = new SimpleConfigValueConfigSource(raw);

        SmallRyeConfigSources target = new SmallRyeConfigSources(Collections.emptyList(), false);
        java.lang.reflect.Field field = SmallRyeConfigSources.class.getDeclaredField("configSources");
        field.setAccessible(true);
        field.set(target, Collections.singletonList(cvs));

        Iterator<String> iterator = target.iterateNames(ctx);
        assertFalse("Iterator must report no elements when both context and source are empty", iterator.hasNext());
    }

    @Test
    public void testWrapperReturnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Create a config source that already implements ConfigValueConfigSource.
        SimpleConfigSource raw = new SimpleConfigSource("already", 10, Collections.singletonMap("k", "v"));
        SimpleConfigValueConfigSource already = new SimpleConfigValueConfigSource(raw);

        ConfigValueConfigSource wrapped = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(already);
        assertSame("wrap() must return the same instance when the argument already implements ConfigValueConfigSource",
                already, wrapped);
    }

    @Test
    public void testWrapperCreatesWrapperForPlainConfigSource() {
        // Plain ConfigSource that does NOT implement ConfigValueConfigSource.
        SimpleConfigSource raw = new SimpleConfigSource("plain", 5, Collections.singletonMap("plainKey", "plainValue"));

        ConfigValueConfigSource wrapped = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(raw);
        assertNotNull("wrap() must return a non‑null wrapper for a plain ConfigSource", wrapped);
        assertTrue("Returned object must be an instance of ConfigValueConfigSourceWrapper",
                wrapped instanceof SmallRyeConfigSources.ConfigValueConfigSourceWrapper);

        // Verify that the wrapper correctly delegates getConfigValue().
        ConfigValue cv = wrapped.getConfigValue("plainKey");
        assertNotNull("Wrapper should provide a ConfigValue for an existing property", cv);
        assertEquals("plainKey", cv.getName());
        assertEquals("plainValue", cv.getValue());
        assertEquals("plain", cv.getConfigSourceName());
        assertEquals(5, cv.getConfigSourceOrdinal());
    }
}
