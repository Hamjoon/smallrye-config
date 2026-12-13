package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;
import java.util.function.Function;

import static org.junit.Assert.*;

public class ConfigMappingContextTest {

    /* ----------------------------------------------------------------------
     * Helper classes used in the tests
     * ---------------------------------------------------------------------- */

    /** Minimal ConfigValidator used by the dummy config implementation. */
    public static class DummyValidator {
        public void validateMapping(Class<?> type, String prefix, Object mapping) {
            // No‑op – validation is not part of these unit tests
        }
    }

    /** A very small concrete implementation of SmallRyeConfig that returns empty data
     *  and provides a dummy ConfigValidator. */
    public static class DummySmallRyeConfig extends SmallRyeConfig {
        private final Map<String, String> values = new HashMap<>();

        public DummySmallRyeConfig withValue(String name, String value) {
            values.put(name, value);
            return this;
        }

        @Override
        public Iterable<String> getPropertyNames() {
            return values.keySet();
        }

        @Override
        public List<String> getIndexedProperties(String property) {
            return Collections.emptyList();
        }

        @Override
        public List<Integer> getIndexedPropertiesIndexes(String property) {
            return Collections.emptyList();
        }

        @Override
        public <T> T getValue(String name, Class<T> propertyType) {
            Object v = values.get(name);
            return propertyType.cast(v);
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Class<T> propertyType) {
            return Optional.ofNullable(getValue(name, propertyType));
        }

        @Override
        public ConfigValue getConfigValue(String name) {
            return null; // not needed for the current tests
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(Class<?> type) {
            return Collections.emptyList();
        }

        @Override
        public List<String> getProfiles() {
            return Collections.emptyList();
        }

        public DummyValidator getConfigValidator() {
            return new DummyValidator();
        }
    }

    /** Simple Converter implementation used for the happy‑path test. */
    public static class DummyStringConverter implements Converter<String> {
        public DummyStringConverter() {}
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /** Converter without a public no‑arg constructor – triggers NoSuchMethodError. */
    public static class NoDefaultConstructorConverter implements Converter<String> {
        private NoDefaultConstructorConverter(String ignored) {}
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /** Abstract converter – triggers InstantiationError. */
    public static abstract class AbstractStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /** Converter whose constructor throws a RuntimeException – triggers that exception to be re‑thrown. */
    public static class ThrowingConstructorConverter implements Converter<String> {
        public ThrowingConstructorConverter() {
            throw new IllegalStateException("boom");
        }
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /* ----------------------------------------------------------------------
     * 1.  Extraction of public method signatures (for documentation purposes)
     * ---------------------------------------------------------------------- */

    // The public API of ConfigMappingContext that is exercised by the tests:
    //   <T> T constructGroup(Class<T> interfaceType)
    //   <T> Converter<T> getConverterInstance(Class<? extends Converter<? extends T>> converterType)
    //   void applyPrefix(String prefix)
    //   void applyNamingStrategy(NamingStrategy namingStrategy)
    //   void applyBeanStyleGetters(Boolean beanStyleGetters)
    //   Function<String,String> propertyName()
    //   StringBuilder getNameBuilder()
    //   void reportProblem(RuntimeException problem)
    //   // package‑private getters (exposed via reflection in tests if needed)
    //   List<Problem> getProblems()
    //   Map<Class<?>,Map<String,Object>> getMappings()

    /* ----------------------------------------------------------------------
     * 2.  Basic functionality tests
     * ---------------------------------------------------------------------- */

    private ConfigMappingContext createEmptyContext() {
        DummySmallRyeConfig config = new DummySmallRyeConfig();
        MappingBuilder builder = new MappingBuilder(); // empty builder – no mappings, no ignored paths
        return new ConfigMappingContext(config, builder);
    }

    @Test
    public void testApplyPrefixUpdatesNameBuilder() {
        ConfigMappingContext ctx = createEmptyContext();
        ctx.applyPrefix("my.prefix");
        assertEquals("my.prefix", ctx.getNameBuilder().toString());
    }

    @Test
    public void testApplyNamingStrategyChangesStrategy() {
        ConfigMappingContext ctx = createEmptyContext();
        // default is KEBAB_CASE – switch to VERBATIM
        ctx.applyNamingStrategy(NamingStrategy.VERBATIM);
        Function<String, String> fn = ctx.propertyName();
        assertEquals("unchanged", fn.apply("unchanged"));
        // null argument must be ignored – strategy stays VERBATIM
        ctx.applyNamingStrategy(null);
        assertSame(NamingStrategy.VERBATIM, fn);
    }

    @Test
    public void testApplyBeanStyleGettersToggle() {
        ConfigMappingContext ctx = createEmptyContext();
        // default is false
        assertFalse(getPrivateBeanStyleFlag(ctx));
        ctx.applyBeanStyleGetters(Boolean.TRUE);
        assertTrue(getPrivateBeanStyleFlag(ctx));
        // null argument must be ignored
        ctx.applyBeanStyleGetters(null);
        assertTrue(getPrivateBeanStyleFlag(ctx));
    }

    @Test
    public void testPropertyNameFunctionWithoutBeanStyle() {
        ConfigMappingContext ctx = createEmptyContext();
        ctx.applyNamingStrategy(NamingStrategy.VERBATIM);
        ctx.applyBeanStyleGetters(Boolean.FALSE);
        Function<String, String> fn = ctx.propertyName();
        assertEquals("my-prop", fn.apply("my-prop")); // VERBATIM does not change the string
    }

    @Test
    public void testPropertyNameFunctionWithBeanStyle() {
        ConfigMappingContext ctx = createEmptyContext();
        ctx.applyNamingStrategy(NamingStrategy.VERBATIM);
        ctx.applyBeanStyleGetters(Boolean.TRUE);
        Function<String, String> fn = ctx.propertyName();
        // Bean style should strip the "get" prefix and lower‑case the first character
        assertEquals("fooBar", fn.apply("getFooBar"));
        assertEquals("active", fn.apply("isActive"));
        // Non‑getter names are left untouched by the bean style part
        assertEquals("plain", fn.apply("plain"));
    }

    @Test
    public void testReportProblemAddsProblem() {
        ConfigMappingContext ctx = createEmptyContext();
        RuntimeException ex = new RuntimeException("test problem");
        ctx.reportProblem(ex);
        List<ConfigValidationException.Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertEquals("java.lang.RuntimeException: test problem", problems.get(0).getMessage());
    }

    @Test
    public void testGetMappingsInitiallyEmpty() {
        ConfigMappingContext ctx = createEmptyContext();
        assertTrue(ctx.getMappings().isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 3.  Edge‑case & exception handling tests for getConverterInstance()
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetConverterInstanceHappyPath() {
        ConfigMappingContext ctx = createEmptyContext();
        Converter<String> conv = ctx.getConverterInstance(DummyStringConverter.class);
        assertNotNull(conv);
        assertEquals("value", conv.convert("value"));
    }

    @Test(expected = InstantiationError.class)
    public void testGetConverterInstanceInstantiationError() {
        ConfigMappingContext ctx = createEmptyContext();
        // Abstract class → InstantiationException → InstantiationError
        ctx.getConverterInstance(AbstractStringConverter.class);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstanceNoSuchMethodError() {
        ConfigMappingContext ctx = createEmptyContext();
        // No public no‑arg constructor → NoSuchMethodException → NoSuchMethodError
        ctx.getConverterInstance(NoDefaultConstructorConverter.class);
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterInstanceConstructorThrowsRuntimeException() {
        ConfigMappingContext ctx = createEmptyContext();
        // Constructor throws IllegalStateException → should be re‑thrown
        ctx.getConverterInstance(ThrowingConstructorConverter.class);
    }

    /* ----------------------------------------------------------------------
     * 4.  Tests for the inner ObjectCreator class (basic usage)
     * ---------------------------------------------------------------------- */

    @Test
    public void testObjectCreatorValueRetrieval() {
        DummySmallRyeConfig config = new DummySmallRyeConfig()
                .withValue("my.prop", "hello");
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        ObjectCreator<String> creator = ctx.new ObjectCreator<>("my.prop");
        creator.value(String.class, null); // null converter → use config.requireConverter (which we inherit)
        String result = creator.get();
        assertEquals("hello", result);
    }

    @Test
    public void testObjectCreatorGroupCreatesNestedGroup() {
        // Create a dummy config that returns a value for a nested property
        DummySmallRyeConfig config = new DummySmallRyeConfig()
                .withValue("group.nested", "nestedValue");
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        // Define a simple interface to be used as a group – we can reuse ConfigMappingContext itself
        // because constructGroup only needs a class token; we will use ConfigMappingContext as a dummy.
        ObjectCreator<ConfigMappingContext> creator = ctx.new ObjectCreator<>("group");
        creator.group(ConfigMappingContext.class);
        ConfigMappingContext nested = creator.get();
        assertNotNull(nested);
        // Verify that the name builder was correctly restored after group creation
        assertEquals("", ctx.getNameBuilder().toString());
    }

    /* ----------------------------------------------------------------------
     * 5.  Utility methods used by the tests (reflection helpers)
     * ---------------------------------------------------------------------- */

    /** Accesses the private beanStyleGetters flag via reflection. */
    private static boolean getPrivateBeanStyleFlag(ConfigMappingContext ctx) {
        try {
            java.lang.reflect.Field f = ConfigMappingContext.class.getDeclaredField("beanStyleGetters");
            f.setAccessible(true);
            return f.getBoolean(ctx);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
