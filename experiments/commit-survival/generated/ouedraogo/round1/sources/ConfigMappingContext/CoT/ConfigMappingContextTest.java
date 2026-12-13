package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContextTest {

    /* -------------------------------------------------
     * Helper classes used only for the test suite
     * ------------------------------------------------- */

    /** Minimal stub of SmallRyeConfig – only the constructor is needed for the tests
     *  that do not touch any config‑related behaviour. All other methods throw
     *  UnsupportedOperationException to make accidental usage obvious. */
    private static class MinimalConfig extends SmallRyeConfig {
        public MinimalConfig() {
            // SmallRyeConfig has a public no‑arg constructor in the real library.
        }

        @Override public <T> List<T> getValues(String name, Class<T> propertyType) { throw new UnsupportedOperationException(); }
        @Override public <T, C extends Collection<T>> C getValues(String name, Class<T> itemClass, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public <T, C extends Collection<T>> C getValues(String name, Converter<T> converter, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public <T, C extends Collection<T>> C getIndexedValues(String name, Converter<T> converter, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public List<String> getIndexedProperties(String property) { throw new UnsupportedOperationException(); }
        @Override public List<Integer> getIndexedPropertiesIndexes(String property) { throw new UnsupportedOperationException(); }
        @Override public <K, V> Map<K, V> getValues(String name, Class<K> keyClass, Class<V> valueClass) { throw new UnsupportedOperationException(); }
        @Override public <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter) { throw new UnsupportedOperationException(); }
        @Override public <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, java.util.function.IntFunction<Map<K, V>> mapFactory) { throw new UnsupportedOperationException(); }
        @Override public <K, V, C extends Collection<V>> Map<K, C> getValues(String name, Class<K> keyClass, Class<V> valueClass, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public <K, V, C extends Collection<V>> Map<K, C> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, java.util.function.IntFunction<Map<K, C>> mapFactory, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getMapKeys(String name) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getMapIndexedKeys(String name) { throw new UnsupportedOperationException(); }
        @Override public <T> T getValue(String name, Class<T> aClass) { throw new UnsupportedOperationException(); }
        @Override public <T> T getValue(String name, Converter<T> converter) { throw new UnsupportedOperationException(); }
        @Override public <T> T convertValue(ConfigValue configValue, Converter<T> converter) { throw new UnsupportedOperationException(); }
        @Override public ConfigValue getConfigValue(String name) { throw new UnsupportedOperationException(); }
        @Override public String getRawValue(String name) { throw new UnsupportedOperationException(); }
        @Override public <T> Optional<T> getOptionalValue(String name, Class<T> aClass) { throw new UnsupportedOperationException(); }
        @Override public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) { throw new UnsupportedOperationException(); }
        @Override public <T> Optional<List<T>> getOptionalValues(String propertyName, Class<T> propertyType) { throw new UnsupportedOperationException(); }
        @Override public <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Class<T> itemClass, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Converter<T> converter, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public <T, C extends Collection<T>> Optional<C> getIndexedOptionalValues(String name, Converter<T> converter, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public <K, V> Optional<Map<K, V>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass) { throw new UnsupportedOperationException(); }
        @Override public <K, V> Optional<Map<K, V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter) { throw new UnsupportedOperationException(); }
        @Override public <K, V> Optional<Map<K, V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, java.util.function.IntFunction<Map<K, V>> mapFactory) { throw new UnsupportedOperationException(); }
        @Override public <K, V, C extends Collection<V>> Optional<Map<K, C>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public <K, V, C extends Collection<V>> Optional<Map<K, C>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, java.util.function.IntFunction<Map<K, C>> mapFactory, java.util.function.IntFunction<C> collectionFactory) { throw new UnsupportedOperationException(); }
        @Override public <T> T getConfigMapping(Class<T> type) { throw new UnsupportedOperationException(); }
        @Override public <T> T getConfigMapping(Class<T> type, String prefix) { throw new UnsupportedOperationException(); }
        @Override public Iterable<String> getPropertyNames() { return Collections.emptyList(); }
        @Override public Iterable<String> getLatestPropertyNames() { throw new UnsupportedOperationException(); }
        @Override public boolean isPropertyPresent(String name) { throw new UnsupportedOperationException(); }
        @Override public Iterable<ConfigSource> getConfigSources() { throw new UnsupportedOperationException(); }
        @Override public Iterable<ConfigSource> getConfigSources(Class<?> type) { throw new UnsupportedOperationException(); }
        @Override public Optional<ConfigSource> getConfigSource(String name) { throw new UnsupportedOperationException(); }
        @Override public <T> T convert(String value, Class<T> asType) { throw new UnsupportedOperationException(); }
        @Override public <T> Converter<T> getConverter$$bridge(Class<T> asType) { throw new UnsupportedOperationException(); }
        @Override public <T> Optional<Converter<T>> getConverter(Class<T> asType) { throw new UnsupportedOperationException(); }
        @Override public <T> Converter<T> requireConverter(Class<T> asType) { throw new UnsupportedOperationException(); }
        @Override public <T> T unwrap(Class<T> type) { throw new UnsupportedOperationException(); }
        @Override public List<String> getProfiles() { throw new UnsupportedOperationException(); }
        @Override public ConfigSource getDefaultValues() { throw new UnsupportedOperationException(); }
    }

    /** Simple Converter implementation that just returns the string it receives. */
    public static class IdentityStringConverter implements Converter<String> {
        public IdentityStringConverter() {}
        @Override public String convert(String value) { return value; }
    }

    /** Converter with a private no‑arg constructor – used to trigger IllegalAccessError. */
    public static class PrivateCtorConverter implements Converter<String> {
        private PrivateCtorConverter() {}
        @Override public String convert(String value) { return value; }
    }

    /** Converter that only has a constructor with arguments – used to trigger NoSuchMethodError. */
    public static class NoNoArgCtorConverter implements Converter<String> {
        public NoNoArgCtorConverter(String dummy) {}
        @Override public String convert(String value) { return value; }
    }

    /** Converter whose constructor throws a RuntimeException – used to trigger the cause‑rethrow logic. */
    public static class ThrowingCtorConverter implements Converter<String> {
        public ThrowingCtorConverter() {
            throw new RuntimeException("constructor failure");
        }
        @Override public String convert(String value) { return value; }
    }

    /** Dummy mapping interface – required only because the constructor of ConfigMappingContext
     *  expects a map of root types. It is never instantiated in the tests that use an empty roots map. */
    public interface DummyRoot extends ConfigMappingObject {}

    /* -------------------------------------------------
     * 1.  Public method signatures (extracted)
     * ------------------------------------------------- */

    // <T> T constructRoot(Class<T> interfaceType)
    // <T> T constructGroup(Class<T> interfaceType)
    // <T> ObjectCreator<T> constructObject(String path)
    // <T> Converter<T> getConverterInstance(Class<? extends Converter<? extends T>> converterType)
    // NamingStrategy applyNamingStrategy(NamingStrategy namingStrategy)
    // StringBuilder getStringBuilder()
    // void reportProblem(RuntimeException problem)
    // List<Problem> getProblems()
    // Map<Class<?>, Map<String, ConfigMappingObject>> getRootsMap()

    /* -------------------------------------------------
     * 2.  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testGetStringBuilderReturnsSameInstance() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        StringBuilder sb1 = ctx.getStringBuilder();
        StringBuilder sb2 = ctx.getStringBuilder();

        assertSame("StringBuilder should be the same instance on repeated calls", sb1, sb2);
    }

    @Test
    public void testApplyNamingStrategyWithNonNullValue() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        // set a known strategy first
        ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, ctx.applyNamingStrategy(NamingStrategy.VERBATIM));

        // verify that the method returns the newly set strategy
        assertEquals(NamingStrategy.VERBATIM, ctx.applyNamingStrategy(NamingStrategy.VERBATIM));
    }

    @Test
    public void testApplyNamingStrategyWithNullWhenNoPriorStrategy() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        // No prior strategy – passing null should initialise to KEBAB_CASE (the default)
        NamingStrategy result = ctx.applyNamingStrategy(null);
        assertEquals("Default naming strategy should be KEBAB_CASE", NamingStrategy.KEBAB_CASE, result);
    }

    @Test
    public void testReportProblemAddsProblem() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        RuntimeException ex = new RuntimeException("something went wrong");
        ctx.reportProblem(ex);

        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("something went wrong"));
    }

    @Test
    public void testGetRootsMapInitiallyEmpty() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = ctx.getRootsMap();
        assertTrue("Roots map should be empty when constructed with no roots", rootsMap.isEmpty());
    }

    @Test
    public void testConstructObjectCreatesObjectCreator() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        ObjectCreator<String> creator = ctx.constructObject("some.path");
        assertNotNull("ObjectCreator instance should not be null", creator);
    }

    /* -------------------------------------------------
     * 3.  Edge‑case and exception handling tests for getConverterInstance
     * ------------------------------------------------- */

    @Test
    public void testGetConverterInstanceReturnsSameInstanceForRepeatedCalls() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        Converter<String> first = ctx.getConverterInstance(IdentityStringConverter.class);
        Converter<String> second = ctx.getConverterInstance(IdentityStringConverter.class);
        assertSame("Subsequent calls with the same converter class should return the cached instance", first, second);
    }

    @Test(expected = IllegalAccessError.class)
    public void testGetConverterInstanceIllegalAccessErrorWhenConstructorIsPrivate() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        ctx.getConverterInstance(PrivateCtorConverter.class);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstanceNoSuchMethodErrorWhenNoNoArgConstructor() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        ctx.getConverterInstance(NoNoArgCtorConverter.class);
    }

    @Test(expected = RuntimeException.class)
    public void testGetConverterInstanceRethrowsConstructorExceptionCause() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        // The constructor throws RuntimeException("constructor failure").
        // getConverterInstance should unwrap the InvocationTargetException and re‑throw the cause.
        ctx.getConverterInstance(ThrowingCtorConverter.class);
    }

    /* -------------------------------------------------
     * 4.  Additional sanity checks for MapWithDefault
     * ------------------------------------------------- */

    @Test
    public void testMapWithDefaultReturnsDefaultWhenKeyMissing() {
        MapWithDefault<String, Integer> map = new MapWithDefault<>(42);
        map.put("present", 1);
        assertEquals(Integer.valueOf(1), map.get("present"));
        assertEquals(Integer.valueOf(42), map.get("missing"));
    }

    @Test
    public void testMapWithDefaultDoesNotOverrideExistingKey() {
        MapWithDefault<String, String> map = new MapWithDefault<>("default");
        map.put("key", "value");
        assertEquals("value", map.get("key"));
        // even after putting null explicitly, the default should be returned
        map.put("key", null);
        assertNull(map.get("key")); // HashMap semantics – explicit null stays null
        assertEquals("default", map.get("anotherMissing"));
    }
}
