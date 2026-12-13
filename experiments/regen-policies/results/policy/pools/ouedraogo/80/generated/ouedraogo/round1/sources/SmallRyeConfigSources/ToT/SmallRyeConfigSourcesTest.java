package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigValueConfigSource;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigSources}.
 *
 * The tests cover:
 * <ul>
 *   <li>Construction with the {@code negative} flag and priority filtering.</li>
 *   <li>The {@code getValue} resolution order and the correct population of {@link ConfigValue}
 *       metadata (source position).</li>
 *   <li>The {@code iterateNames} aggregation logic.</li>
 *   <li>The {@code negative()} accessor.</li>
 *   <li>The {@code ConfigValueConfigSourceWrapper.wrap} factory method.</li>
 * </ul>
 *
 * Simple concrete implementations of {@link ConfigSource} and {@link ConfigSourceInterceptorContext}
 * are provided inside the test class – they are pure Java objects, not mocks or subclasses of
 * any abstract class from the library.
 */
public class SmallRyeConfigSourcesTest {

    /* --------------------------------------------------------------------- *
     *  Simple helper implementations
     * --------------------------------------------------------------------- */

    /**
     * Minimal {@link ConfigSource} implementation backed by a map.
     */
    private static final class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new LinkedHashMap<>(props); // keep insertion order for predictability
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

    /**
     * Minimal {@link ConfigSourceInterceptorContext} implementation.
     * <p>
     * {@code proceed(name)} returns a fallback {@link ConfigValue} whose value is the string
     * {@code "fallback:" + name}. {@code iterateNames()} returns an iterator over the supplied
     * collection.
     */
    private static final class SimpleContext implements ConfigSourceInterceptorContext {
        private final Collection<String> extraNames;

        SimpleContext(Collection<String> extraNames) {
            this.extraNames = extraNames;
        }

        @Override
        public ConfigValue proceed(String name) {
            return ConfigValue.builder()
                    .withName(name)
                    .withValue("fallback:" + name)
                    .withRawValue("fallback:" + name)
                    .withConfigSourceName("fallback")
                    .withConfigSourceOrdinal(0)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in these tests.
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return extraNames.iterator();
        }
    }

    /**
     * Helper to create a {@link SmallRyeConfig.ConfigSourceWithPriority} instance.
     * The real library supplies a public constructor {@code ConfigSourceWithPriority(ConfigSource source,
     * int priority)} – we rely on that signature.
     */
    private static SmallRyeConfig.ConfigSourceWithPriority withPriority(ConfigSource source, int priority) {
        return new SmallRyeConfig.ConfigSourceWithPriority(source, priority);
    }

    /* --------------------------------------------------------------------- *
     *  Test cases
     * --------------------------------------------------------------------- */

    /**
     * Verify that the constructor respects the {@code negative} flag.
     * <p>
     * Two sources are supplied: one with a negative priority and one with a positive priority.
     * When {@code negative == true} only the negative‑priority source must be retained.
     */
    @Test
    public void testConstructorNegativeFiltering() {
        // source A – negative priority
        SimpleConfigSource sourceNeg = new SimpleConfigSource("neg", 100,
                Collections.singletonMap("key.neg", "negValue"));
        // source B – positive priority
        SimpleConfigSource sourcePos = new SimpleConfigSource("pos", 200,
                Collections.singletonMap("key.pos", "posValue"));

        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                withPriority(sourceNeg, -5),
                withPriority(sourcePos, 10)
        );

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, true); // negative == true

        // The negative source should provide the value; the positive one must be ignored.
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyList());
        ConfigValue value = interceptor.getValue(ctx, "key.neg");
        assertNotNull("Value from negative source must be present", value);
        assertThat(value.getValue(), is("negValue"));
        assertThat(value.getConfigSourceName(), is("neg"));
        assertThat(value.getConfigSourcePosition(), is(0)); // first (and only) source

        // A key that exists only in the positive source must fall back to the context.
        ConfigValue fallback = interceptor.getValue(ctx, "key.pos");
        assertNotNull(fallback);
        assertThat(fallback.getValue(), is("fallback:key.pos"));
        assertThat(fallback.getConfigSourceName(), is("fallback"));
    }

    /**
     * Verify that {@code getValue} returns the first matching source and that the
     * {@link ConfigValue} reports the correct source position.
     */
    @Test
    public void testGetValueResolutionOrder() {
        // Two sources both containing the same key; source0 should win.
        SimpleConfigSource source0 = new SimpleConfigSource("src0", 100,
                Collections.singletonMap("common.key", "value0"));
        SimpleConfigSource source1 = new SimpleConfigSource("src1", 200,
                Collections.singletonMap("common.key", "value1"));

        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                withPriority(source0, 0),
                withPriority(source1, 0)
        );

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);
        ConfigSourceInterceptorContext ctx = new SimpleContext(Collections.emptyList());

        ConfigValue result = interceptor.getValue(ctx, "common.key");
        assertNotNull(result);
        assertThat(result.getValue(), is("value0"));
        assertThat(result.getConfigSourceName(), is("src0"));
        assertThat(result.getConfigSourcePosition(), is(0));
    }

    /**
     * Verify that {@code iterateNames} aggregates property names from all wrapped
     * config sources and also from the underlying context.
     */
    @Test
    public void testIterateNamesAggregation() {
        SimpleConfigSource sourceA = new SimpleConfigSource("A", 100,
                new LinkedHashMap<String, String>() {{
                    put("a.one", "1");
                    put("a.two", "2");
                }});
        SimpleConfigSource sourceB = new SimpleConfigSource("B", 200,
                Collections.singletonMap("b.one", "1"));

        List<SmallRyeConfig.ConfigSourceWithPriority> list = Arrays.asList(
                withPriority(sourceA, 1),
                withPriority(sourceB, 1)
        );

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(list, false);
        // Context contributes an extra name that does not exist in any source
        ConfigSourceInterceptorContext ctx = new SimpleContext(Arrays.asList("extra.key"));

        Iterator<String> iterator = interceptor.iterateNames(ctx);
        Set<String> names = new HashSet<>();
        iterator.forEachRemaining(names::add);

        // Expected names: all from sources + the extra one from the context
        Set<String> expected = new HashSet<>(Arrays.asList(
                "a.one", "a.two", "b.one", "extra.key"));
        assertEquals(expected, names);
    }

    /**
     * Simple accessor test for the {@code negative()} method.
     */
    @Test
    public void testNegativeAccessor() {
        SmallRyeConfigSources negTrue = new SmallRyeConfigSources(
                Collections.emptyList(), true);
        SmallRyeConfigSources negFalse = new SmallRyeConfigSources(
                Collections.emptyList(), false);
        assertTrue(negTrue.negative());
        assertFalse(negFalse.negative());
    }

    /**
     * Verify the behaviour of {@link ConfigValueConfigSourceWrapper#wrap}.
     * <p>
     * When the supplied {@link ConfigSource} already implements {@link ConfigValueConfigSource},
     * the same instance must be returned. Otherwise a new wrapper instance is created.
     */
    @Test
    public void testWrapperFactoryMethod() {
        // 1. Pass a ConfigSource that does NOT implement ConfigValueConfigSource → wrapper created.
        SimpleConfigSource plainSource = new SimpleConfigSource("plain", 100,
                Collections.singletonMap("k", "v"));
        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(plainSource);
        assertNotNull(wrapped);
        assertNotSame(plainSource, wrapped);
        // The wrapper should delegate correctly.
        ConfigValue cv = wrapped.getConfigValue("k");
        assertNotNull(cv);
        assertThat(cv.getValue(), is("v"));
        assertThat(cv.getConfigSourceName(), is("plain"));

        // 2. Pass an instance that already implements ConfigValueConfigSource.
        // The wrapper itself implements the interface, so we use it directly.
        ConfigValueConfigSource already = new ConfigValueConfigSourceWrapper(plainSource) {
            // No extra behaviour – just a subclass to prove identity handling.
        };
        ConfigValueConfigSource result = ConfigValueConfigSourceWrapper.wrap(already);
        // The factory must return the original instance unchanged.
        assertSame(already, result);
    }

    /**
     * Additional sanity check: ensure that a {@link ConfigValueConfigSourceWrapper}
     * correctly forwards {@link ConfigSource#getOrdinal()} and {@link ConfigSource#getName()}.
     */
    @Test
    public void testWrapperDelegation() {
        SimpleConfigSource source = new SimpleConfigSource("mySource", 123,
                Collections.singletonMap("foo", "bar"));
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        assertThat(wrapper.getName(), is("mySource"));
        assertThat(wrapper.getOrdinal(), is(123));
        assertThat(wrapper.getValue("foo"), is("bar"));
        assertThat(wrapper.getPropertyNames(), contains("foo"));
    }
}
