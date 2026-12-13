package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

/**
 * Tests for {@link SmallRyeConfigSources}.
 *
 * The tests create concrete implementations of the required MicroProfile and SmallRye
 * interfaces (ConfigSource, ConfigSourceInterceptorContext, ConfigSourceWithPriority, …)
 * instead of using mocks, as required by the task description.
 */
public class SmallRyeConfigSourcesTest {

    // ----------------------------------------------------------------------
    // Helper implementations
    // ----------------------------------------------------------------------

    /** Minimal {@link ConfigSource} implementation used in the tests. */
    static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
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

    /** Minimal {@link SmallRyeConfig.ConfigSourceWithPriority} implementation. */
    static class SimpleConfigSourceWithPriority extends SmallRyeConfig.ConfigSourceWithPriority {
        private final ConfigSource source;
        private final int priority;

        SimpleConfigSourceWithPriority(ConfigSource source, int priority) {
            this.source = source;
            this.priority = priority;
        }

        public ConfigSource getSource() {
            return source;
        }

        public int priority() {
            return priority;
        }

        @Override
        public int compareTo(SmallRyeConfig.ConfigSourceWithPriority other) {
            return Integer.compare(this.priority, other.priority());
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} implementation. */
    static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue fallbackValue;
        private final Iterator<String> nameIterator;

        SimpleContext(ConfigValue fallbackValue, Iterator<String> nameIterator) {
            this.fallbackValue = fallbackValue;
            this.nameIterator = nameIterator;
        }

        @Override
        public ConfigValue proceed(String name) {
            // Return the pre‑constructed fallback value (may be null)
            return fallbackValue;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the current tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return nameIterator;
        }
    }

    // ----------------------------------------------------------------------
    // Tests for the constructor filtering logic
    // ----------------------------------------------------------------------

    @Test
    public void constructorFiltersPositivePrioritiesWhenNegativeIsFalse() {
        ConfigSource src = new SimpleConfigSource("posSrc", 100, Map.of("p", "v"));
        SimpleConfigSourceWithPriority withPrio = new SimpleConfigSourceWithPriority(src, 10); // positive

        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                List.of(withPrio), false);

        // The internal list must contain exactly one source (wrapped)
        assertEquals(1, getInternalListSize(sources));
        assertFalse(sources.negative());
    }

    @Test
    public void constructorFiltersNegativePrioritiesWhenNegativeIsTrue() {
        ConfigSource src = new SimpleConfigSource("negSrc", 200, Map.of("x", "y"));
        SimpleConfigSourceWithPriority withPrio = new SimpleConfigSourceWithPriority(src, -5); // negative

        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                List.of(withPrio), true);

        assertEquals(1, getInternalListSize(sources));
        assertTrue(sources.negative());
    }

    @Test
    public void constructorExcludesMismatchingPriorities() {
        ConfigSource srcPos = new SimpleConfigSource("pos", 1, Map.of());
        ConfigSource srcNeg = new SimpleConfigSource("neg", 2, Map.of());

        SimpleConfigSourceWithPriority pos = new SimpleConfigSourceWithPriority(srcPos, 1);
        SimpleConfigSourceWithPriority neg = new SimpleConfigSourceWithPriority(srcNeg, -1);

        // negative == false, only positive priority should survive
        SmallRyeConfigSources positiveOnly = new SmallRyeConfigSources(
                List.of(pos, neg), false);
        assertEquals(1, getInternalListSize(positiveOnly));
        assertFalse(positiveOnly.negative());

        // negative == true, only negative priority should survive
        SmallRyeConfigSources negativeOnly = new SmallRyeConfigSources(
                List.of(pos, neg), true);
        assertEquals(1, getInternalListSize(negativeOnly));
        assertTrue(negativeOnly.negative());
    }

    // ----------------------------------------------------------------------
    // Tests for getValue(...)
    // ----------------------------------------------------------------------

    @Test
    public void getValueReturnsConfigValueFromFirstMatchingSource() {
        // Source 0 – will contain the searched key
        ConfigSource source0 = new SimpleConfigSource("src0", 100,
                Map.of("my.key", "value0"));
        SimpleConfigSourceWithPriority cswp0 = new SimpleConfigSourceWithPriority(source0, 10);

        // Source 1 – also contains the key but must be ignored because 0 wins
        ConfigSource source1 = new SimpleConfigSource("src1", 200,
                Map.of("my.key", "value1"));
        SimpleConfigSourceWithPriority cswp1 = new SimpleConfigSourceWithPriority(source1, 20);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                List.of(cswp0, cswp1), false);

        // Context that would return a fallback value (should not be used)
        ConfigValue fallback = ConfigValue.builder()
                .withName("my.key")
                .withValue("fallback")
                .withRawValue("fallback")
                .withConfigSourceName("fallbackSrc")
                .withConfigSourceOrdinal(0)
                .build();
        SimpleContext ctx = new SimpleContext(fallback, Collections.emptyIterator());

        ConfigValue result = interceptor.getValue(ctx, "my.key");

        // Verify that the value comes from source0 and that the position is 0
        assertNotNull(result);
        assertEquals("my.key", result.getName());
        assertEquals("value0", result.getValue());
        assertEquals("src0", result.getConfigSourceName());
        assertEquals(100, result.getConfigSourceOrdinal());
        assertEquals(0, result.getConfigSourcePosition());
    }

    @Test
    public void getValueDelegatesToContextWhenNoSourceHasTheKey() {
        ConfigSource src = new SimpleConfigSource("src", 50, Map.of("other.key", "other"));
        SimpleConfigSourceWithPriority cswp = new SimpleConfigSourceWithPriority(src, 5);
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                List.of(cswp), false);

        ConfigValue fallback = ConfigValue.builder()
                .withName("missing.key")
                .withValue("fallback")
                .withRawValue("fallback")
                .withConfigSourceName("fallbackSrc")
                .withConfigSourceOrdinal(0)
                .build();
        SimpleContext ctx = new SimpleContext(fallback, Collections.emptyIterator());

        ConfigValue result = interceptor.getValue(ctx, "missing.key");

        // Must be exactly the fallback value returned by the context
        assertSame(fallback, result);
    }

    // ----------------------------------------------------------------------
    // Tests for iterateNames(...)
    // ----------------------------------------------------------------------

    @Test
    public void iterateNamesReturnsUnionOfAllSourceNamesAndContextNames() {
        ConfigSource srcA = new SimpleConfigSource("srcA", 10,
                Map.of("a1", "v1", "common", "cA"));
        ConfigSource srcB = new SimpleConfigSource("srcB", 20,
                Map.of("b1", "v2", "common", "cB"));
        SimpleConfigSourceWithPriority cswpA = new SimpleConfigSourceWithPriority(srcA, 1);
        SimpleConfigSourceWithPriority cswpB = new SimpleConfigSourceWithPriority(srcB, 2);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(
                List.of(cswpA, cswpB), false);

        // Context iterator supplies two extra names, one of which duplicates a source name
        Iterator<String> ctxIter = List.of("b1", "c3").iterator();
        SimpleContext ctx = new SimpleContext(null, ctxIter);

        Set<String> names = new HashSet<>();
        interceptor.iterateNames(ctx).forEachRemaining(names::add);

        // Expected union
        Set<String> expected = Set.of("a1", "b1", "common", "c3");
        assertEquals(expected, names);
    }

    // ----------------------------------------------------------------------
    // Tests for ConfigValueConfigSourceWrapper
    // ----------------------------------------------------------------------

    @Test
    public void wrapperReturnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Create a dummy ConfigValueConfigSource (not a plain ConfigSource)
        ConfigValueConfigSource dummy = new ConfigValueConfigSource() {
            @Override
            public ConfigValue getConfigValue(String propertyName) {
                return null;
            }

            @Override
            public Map<String, ConfigValue> getConfigValueProperties() {
                return Collections.emptyMap();
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }

            @Override
            public String getName() {
                return "dummy";
            }

            @Override
            public int getOrdinal() {
                return 0;
            }
        };

        ConfigValueConfigSource wrapped = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(dummy);
        assertSame(dummy, wrapped);
    }

    @Test
    public void wrapperDelegatesToUnderlyingConfigSource() {
        Map<String, String> props = Map.of(
                "k1", "v1",
                "k2", "v2"
        );
        SimpleConfigSource src = new SimpleConfigSource("wrappedSrc", 123, props);

        ConfigValueConfigSource wrapper = SmallRyeConfigSources.ConfigValueConfigSourceWrapper.wrap(src);

        // getName / getOrdinal
        assertEquals("wrappedSrc", wrapper.getName());
        assertEquals(123, wrapper.getOrdinal());

        // getValue
        assertEquals("v1", wrapper.getValue("k1"));
        assertNull(wrapper.getValue("nonexistent"));

        // getPropertyNames
        assertThat(wrapper.getPropertyNames(), containsInAnyOrder("k1", "k2"));

        // getConfigValue – must contain the source information
        ConfigValue cv = wrapper.getConfigValue("k2");
        assertNotNull(cv);
        assertEquals("k2", cv.getName());
        assertEquals("v2", cv.getValue());
        assertEquals("wrappedSrc", cv.getConfigSourceName());
        assertEquals(123, cv.getConfigSourceOrdinal());
    }

    // ----------------------------------------------------------------------
    // Utility to access the private List inside SmallRyeConfigSources
    // ----------------------------------------------------------------------
    private static int getInternalListSize(SmallRyeConfigSources src) {
        try {
            var field = SmallRyeConfigSources.class.getDeclaredField("configSources");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<ConfigValueConfigSource> list = (List<ConfigValueConfigSource>) field.get(src);
            return list.size();
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Unable to access internal list", e);
        }
    }
}
