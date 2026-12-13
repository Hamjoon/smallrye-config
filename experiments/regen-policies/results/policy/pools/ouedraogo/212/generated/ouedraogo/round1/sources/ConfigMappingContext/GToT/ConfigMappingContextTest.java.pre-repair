package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContextTest {

    /* --------------------------------------------------------------
     * Helper classes used in the tests
     * -------------------------------------------------------------- */

    // Simple converter used for normal flow tests
    public static class StringToIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // Converter without a public no‑arg constructor → InstantiationError
    public static class NoDefaultCtorConverter implements Converter<String> {
        public NoDefaultCtorConverter(int dummy) {}
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter with a private no‑arg constructor → IllegalAccessError
    public static class PrivateCtorConverter implements Converter<String> {
        private PrivateCtorConverter() {}
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Converter whose constructor throws a checked exception → wrapped in UndeclaredThrowableException
    public static class ThrowingCtorConverter implements Converter<String> {
        public ThrowingCtorConverter() throws Exception {
            throw new Exception("constructor failure");
        }
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // Minimal interface used for constructGroup / constructMapping tests
    public interface DummyMapping {
        // no methods – the loader will create a proxy instance
    }

    /* --------------------------------------------------------------
     * Basic public API tests
     * -------------------------------------------------------------- */

    @Test
    public void testApplyPrefixUpdatesNameBuilder() {
        SmallRyeConfig config = new SmallRyeConfig();               // default constructor is available in the library
        MappingBuilder builder = new MappingBuilder();               // empty builder – no mappings
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        ctx.applyPrefix("my.prefix");
        assertEquals("my.prefix", ctx.getNameBuilder().toString());
    }

    @Test
    public void testApplyNamingStrategyChangesStrategy() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        // default is KEBAB_CASE
        assertSame(NamingStrategy.KEBAB_CASE, ctx.propertyName().apply("myProp"));

        ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertSame(NamingStrategy.SNAKE_CASE, ctx.propertyName().apply("myProp"));
    }

    @Test
    public void testApplyNamingStrategyIgnoresNull() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        ctx.applyNamingStrategy(null); // should keep default
        assertSame(NamingStrategy.KEBAB_CASE, ctx.propertyName().apply("myProp"));
    }

    @Test
    public void testApplyBeanStyleGettersEnablesBeanStyle() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        ctx.applyBeanStyleGetters(true);
        // bean style adds a transformation that strips “get”/“is”
        Function<String, String> fn = ctx.propertyName();
        assertEquals("value", fn.apply("getValue"));
        assertEquals("active", fn.apply("isActive"));
    }

    @Test
    public void testApplyBeanStyleGettersIgnoresNull() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        ctx.applyBeanStyleGetters(null); // should keep default (false)
        Function<String, String> fn = ctx.propertyName();
        assertEquals("getValue", fn.apply("getValue"));
    }

    @Test
    public void testGetConverterInstanceReturnsSameInstance() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        Converter<Integer> conv1 = ctx.getConverterInstance(StringToIntegerConverter.class);
        Converter<Integer> conv2 = ctx.getConverterInstance(StringToIntegerConverter.class);
        assertSame(conv1, conv2);
    }

    @Test(expected = InstantiationError.class)
    public void testGetConverterInstanceNoDefaultConstructor() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);
        ctx.getConverterInstance(NoDefaultCtorConverter.class);
    }

    @Test(expected = IllegalAccessError.class)
    public void testGetConverterInstancePrivateConstructor() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);
        ctx.getConverterInstance(PrivateCtorConverter.class);
    }

    @Test(expected = UndeclaredThrowableException.class)
    public void testGetConverterInstanceConstructorThrowsCheckedException() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);
        ctx.getConverterInstance(ThrowingCtorConverter.class);
    }

    @Test
    public void testReportProblemAddsProblem() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        RuntimeException ex = new RuntimeException("boom");
        ctx.reportProblem(ex);
        List<ConfigValidationException.Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("boom"));
    }

    @Test
    public void testConstructGroupCreatesObject() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        DummyMapping mapping = ctx.constructGroup(DummyMapping.class);
        assertNotNull(mapping);
    }

    /* --------------------------------------------------------------
     * Tests for private static utility methods via reflection
     * -------------------------------------------------------------- */

    @Test
    public void testIndexOfDashesSimpleMatch() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) m.invoke(null, "foo.bar", "foo-bar");
        // expected dash at position 3 (zero‑based) in "foo-bar"
        assertEquals(Collections.singletonList(3), result);
    }

    @Test
    public void testIndexOfDashesNoMatchReturnsNull() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        Object result = m.invoke(null, "foo.bar", "foobar");
        assertNull(result);
    }

    @Test
    public void testIsPropertyInRootExactMatch() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        Boolean match = (Boolean) m.invoke(null, "my.prop", "my.prop");
        assertTrue(match);
    }

    @Test
    public void testIsPropertyInRootPrefixMatch() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        Boolean match = (Boolean) m.invoke(null, "my.prop.sub", "my.prop");
        assertTrue(match);
    }

    @Test
    public void testIsPropertyInRootNegative() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        Boolean match = (Boolean) m.invoke(null, "other.prop", "my.prop");
        assertFalse(match);
    }

    /* --------------------------------------------------------------
     * Edge‑case tests for ObjectCreator (basic flow)
     * -------------------------------------------------------------- */

    @Test
    public void testObjectCreatorValueCreatesCorrectResult() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        // Simulate a property that returns an Integer
        // We use a tiny custom Converter that just parses the string
        class IntConverter implements Converter<Integer> {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        }

        // Register the converter in the config (requireConverter will fallback to our getConverterInstance)
        // For the purpose of this test we rely on the default behavior of SmallRyeConfig which will
        // not find a value; therefore we just test that the ObjectCreator pipeline runs without NPE.
        ObjectCreator<Integer> creator = ctx.new ObjectCreator<>("test.prop");
        creator.value(Integer.class, IntConverter.class);
        // No actual property – get() will be null
        assertNull(creator.get());
    }

    @Test
    public void testObjectCreatorMapWithDefaultSuppliesDefault() {
        SmallRyeConfig config = new SmallRyeConfig();
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        // Use a simple default class (String) for the map values
        ObjectCreator<Map<String, String>> creator = ctx.new ObjectCreator<>("dummy");
        creator.map(String.class, null, null, Collections.emptyList(), String.class);
        Map<String, String> result = creator.get();
        // As there are no real properties, the map will be empty but must be a MapWithDefault instance
        assertTrue(result instanceof MapWithDefault);
    }

    @Test
    public void testMapWithDefaultReturnsDefaultWhenMissingKey() {
        MapWithDefault<String, Integer> map = new ConfigMappingContext.MapWithDefault<>(42);
        assertEquals(Integer.valueOf(42), map.get("missing"));
        map.put("present", 7);
        assertEquals(Integer.valueOf(7), map.get("present"));
    }
}
