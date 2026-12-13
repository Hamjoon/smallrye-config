package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

/**
 * Tests for {@link SmallRyeConfigSources}.
 */
public class SmallRyeConfigSourcesTest {

    /* ----------------------------------------------------------------------
     * Helper classes
     * ---------------------------------------------------------------------- */

    /** Minimal {@link ConfigSource} implementation backed by a map. */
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

    /** A {@link ConfigSource} that also implements {@link ConfigValueConfigSource}. */
    private static class ConfigValueConfigSourceImpl implements ConfigValueConfigSource {
        private final SimpleConfigSource delegate;

        ConfigValueConfigSourceImpl(SimpleConfigSource delegate) {
            this.delegate = delegate;
        }

        @Override
        public ConfigValue getConfigValue(String propertyName) {
            // Delegate to the wrapper logic – we simply reuse the wrapper implementation.
            return SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(delegate).getConfigValue(propertyName);
        }

        @Override
        public Map<String, ConfigValue> getConfigValueProperties() {
            return SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(delegate).getConfigValueProperties();
        }

        // Default methods from ConfigSource are forwarded to the delegate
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

    /** Minimal {@link SmallRyeConfig.ConfigSourceWithPriority} implementation. */
    private static class DummyConfigSourceWithPriority extends SmallRyeConfig.ConfigSourceWithPriority {
        private final ConfigSource source;
        private final int priority;

        DummyConfigSourceWithPriority(ConfigSource source, int priority) {
            this.source = source;
            this.priority = priority;
        }

        @Override
        public int priority() {
            return priority;
        }

        @Override
        public ConfigSource getSource() {
            return source;
        }

        @Override
        public int compareTo(SmallRyeConfig.ConfigSourceWithPriority other) {
            return Integer.compare(this.priority, other.priority());
        }
    }

    /** Simple {@link ConfigSourceInterceptorContext} implementation used in the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> nameIterator;
        private final ConfigValue fallbackValue;

        SimpleContext(Iterable<String> names, ConfigValue fallbackValue) {
            this.nameIterator = names.iterator();
            this.fallbackValue = fallbackValue;
        }

        @Override
        public ConfigValue proceed(String name) {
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

    /* ----------------------------------------------------------------------
     * Tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testConstructorFiltersByPriority_negativeFlagTrue() {
        // negative flag = true → only config sources with priority < 0 are kept
        SimpleConfigSource negativeSource = new SimpleConfigSource("neg", 100, Map.of("a", "1"));
        SimpleConfigSource positiveSource = new SimpleConfigSource("pos", 100, Map.of("b", "2"));

        List<SmallRyeConfig.ConfigSourceWithPriority> list = List.of(
                new DummyConfigSourceWithPriority(negativeSource, -10),
                new DummyConfigSourceWithPriority(positiveSource, 10));

        SmallRyeConfigSources sources = new SmallRyeConfigSources(list, true);

        // The internal list should contain only the negative source
        assertThat(sources.negative(), is(true));
        // Use reflection to inspect the private field (allowed in test code)
        List<?> internal = getInternalConfigSources(sources);
        assertThat(internal, hasSize(1));
        ConfigValueConfigSource kept = (ConfigValueConfigSource) internal.get(0);
        assertEquals("neg", kept.getName());
    }

    @Test
    public void testConstructorFiltersByPriority_negativeFlagFalse() {
        // negative flag = false → only config sources with priority >= 0 are kept
        SimpleConfigSource negativeSource = new SimpleConfigSource("neg", 100, Map.of("a", "1"));
        SimpleConfigSource zeroSource = new SimpleConfigSource("zero", 100, Map.of("c", "3"));
        SimpleConfigSource positiveSource = new SimpleConfigSource("pos", 100, Map.of("b", "2"));

        List<SmallRyeConfig.ConfigSourceWithPriority> list = List.of(
                new DummyConfigSourceWithPriority(negativeSource, -5),
                new DummyConfigSourceWithPriority(zeroSource, 0),
                new DummyConfigSourceWithPriority(positiveSource, 7));

        SmallRyeConfigSources sources = new SmallRyeConfigSources(list, false);

        assertThat(sources.negative(), is(false));
        List<?> internal = getInternalConfigSources(sources);
        // zero and positive should be present (both >= 0)
        assertThat(internal, hasSize(2));
        Set<String> names = new HashSet<>();
        for (Object o : internal) {
            names.add(((ConfigValueConfigSource) o).getName());
        }
        assertThat(names, containsInAnyOrder("zero", "pos"));
    }

    @Test
    public void testGetValueFoundInFirstSource() {
        // Config source that contains the key
        SimpleConfigSource source = new SimpleConfigSource("first", 100,
                Map.of("my.key", "found"));
        DummyConfigSourceWithPriority withPrio = new DummyConfigSourceWithPriority(source, 5);
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(List.of(withPrio), false);

        // Context that would return a fallback value if called
        ConfigValue fallback = ConfigValue.builder()
                .withName("my.key")
                .withValue("fallback")
                .withConfigSourceName("fallback")
                .withConfigSourceOrdinal(0)
                .build();
        SimpleContext ctx = new SimpleContext(Collections.emptyList(), fallback);

        ConfigValue result = interceptor.getValue(ctx, "my.key");
        assertNotNull(result);
        // Value must come from the ConfigSource, not the fallback
        assertEquals("found", result.getValue());
        // Position must be 0 because it is the first (and only) source in the chain
        assertEquals(0, result.getConfigSourcePosition());
        // The source name must be the name of the underlying source
        assertEquals("first", result.getConfigSourceName());
    }

    @Test
    public void testGetValueDelegatesWhenNotFound() {
        // Empty source (does not contain the key)
        SimpleConfigSource empty = new SimpleConfigSource("empty", 100, Map.of());
        DummyConfigSourceWithPriority withPrio = new DummyConfigSourceWithPriority(empty, 5);
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(List.of(withPrio), false);

        ConfigValue fallback = ConfigValue.builder()
                .withName("missing")
                .withValue("fallback")
                .withConfigSourceName("fallback")
                .withConfigSourceOrdinal(0)
                .build();
        SimpleContext ctx = new SimpleContext(Collections.emptyList(), fallback);

        ConfigValue result = interceptor.getValue(ctx, "missing");
        // Since the source does not have the key, the context's proceed result is returned
        assertSame(fallback, result);
    }

    @Test
    public void testIterateNamesCombinesContextAndSources() {
        // Context supplies two names
        SimpleContext ctx = new SimpleContext(List.of("ctx1", "ctx2"), null);

        // First ConfigSource supplies three names
        SimpleConfigSource source1 = new SimpleConfigSource("src1", 100,
                Map.of("s1", "v1", "s2", "v2", "s3", "v3"));
        DummyConfigSourceWithPriority withPrio1 = new DummyConfigSourceWithPriority(source1, 1);

        // Second ConfigSource supplies no names (empty property set)
        SimpleConfigSource source2 = new SimpleConfigSource("src2", 100, Collections.emptyMap());
        DummyConfigSourceWithPriority withPrio2 = new DummyConfigSourceWithPriority(source2, 2);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                List.of(withPrio1, withPrio2), false);

        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (it.hasNext()) {
            collected.add(it.next());
        }

        // Expected order: context names first, then source1 names (iteration order of LinkedHashMap)
        List<String> expected = List.of("ctx1", "ctx2", "s1", "s2", "s3");
        assertEquals(expected, collected);
    }

    @Test
    public void testIterateNamesStopsWhenAllIteratorsExhausted() {
        SimpleContext ctx = new SimpleContext(Collections.emptyList(), null);
        SimpleConfigSource source = new SimpleConfigSource("src", 100, Collections.emptyMap());
        DummyConfigSourceWithPriority withPrio = new DummyConfigSourceWithPriority(source, 1);
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(List.of(withPrio), false);

        Iterator<String> it = interceptor.iterateNames(ctx);
        assertFalse(it.hasNext());
    }

    @Test
    public void testConfigValueConfigSourceWrapperWrapAlreadyConfigValueSource() {
        SimpleConfigSource base = new SimpleConfigSource("base", 100, Map.of("k", "v"));
        ConfigValueConfigSource already = new ConfigValueConfigSourceImpl(base);

        ConfigValueConfigSource wrapped = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(already);
        // Should return the same instance because it already implements ConfigValueConfigSource
        assertSame(already, wrapped);
    }

    @Test
    public void testConfigValueConfigSourceWrapperWrapNormalConfigSource() {
        SimpleConfigSource base = new SimpleConfigSource("base", 200, Map.of("k", "v"));
        ConfigValueConfigSource wrapped = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(base);

        assertNotNull(wrapped);
        assertEquals("base", wrapped.getName());
        assertEquals(200, wrapped.getOrdinal());

        // getConfigValue must return a ConfigValue reflecting the underlying data
        ConfigValue cv = wrapped.getConfigValue("k");
        assertNotNull(cv);
        assertEquals("k", cv.getName());
        assertEquals("v", cv.getValue());
        assertEquals("base", cv.getConfigSourceName());
        assertEquals(200, cv.getConfigSourceOrdinal());
    }

    /* ----------------------------------------------------------------------
     * Utility to access the private field 'configSources' for assertions.
     * ---------------------------------------------------------------------- */
    @SuppressWarnings("unchecked")
    private static List<ConfigValueConfigSource> getInternalConfigSources(SmallRyeConfigSources interceptor) {
        try {
            java.lang.reflect.Field f = SmallRyeConfigSources.class.getDeclaredField("configSources");
            f.setAccessible(true);
            return (List<ConfigValueConfigSource>) f.get(interceptor);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
