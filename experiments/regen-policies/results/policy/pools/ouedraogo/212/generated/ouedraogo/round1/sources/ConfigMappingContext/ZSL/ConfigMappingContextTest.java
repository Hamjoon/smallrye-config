package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    /** -----------------------------------------------------------------------
     *  Helper converter classes used to test getConverterInstance()
     * ----------------------------------------------------------------------- */

    // simple successful converter
    public static class StringToIntConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    // abstract converter – instantiation should fail with InstantiationError
    public static abstract class AbstractStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    // constructor throws a runtime exception – should be re‑thrown unchanged
    public static class RuntimeExceptionThrowingConverter implements Converter<String> {
        public RuntimeExceptionThrowingConverter() {
            throw new IllegalStateException("boom");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    // constructor throws a checked exception – should be wrapped in UndeclaredThrowableException
    public static class CheckedExceptionThrowingConverter implements Converter<String> {
        public CheckedExceptionThrowingConverter() throws IOException {
            throw new IOException("checked");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    // no public zero‑arg constructor – should result in NoSuchMethodError
    public static class NoDefaultConstructorConverter implements Converter<String> {
        public NoDefaultConstructorConverter(String ignored) {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /** -----------------------------------------------------------------------
     *  Minimal config interface used for MappingBuilder
     * ----------------------------------------------------------------------- */
    public interface DummyConfig {
        String getValue();
    }

    /** -----------------------------------------------------------------------
     *  Helper to create a ConfigMappingContext with a mocked SmallRyeConfig
     * ----------------------------------------------------------------------- */
    private ConfigMappingContext createContextWithMockedConfig(Set<String> ignoredPaths,
                                                             Set<ConfigClass> mappings,
                                                             Map<ConfigClass, Object> mappingInstances,
                                                             Iterable<String> propertyNames,
                                                             Map<String, ConfigValue> configValues) {

        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        // env source handling – we do not need any EnvConfigSource for the tests
        Mockito.when(config.getConfigSources(Mockito.any(Class.class))).thenReturn(Collections.emptyList());

        // property name iteration
        Mockito.when(config.getPropertyNames()).thenReturn(propertyNames);
        // config value lookup
        for (Map.Entry<String, ConfigValue> e : configValues.entrySet()) {
            Mockito.when(config.getConfigValue(e.getKey())).thenReturn(e.getValue());
        }

        // required for value conversion inside ObjectCreator
        Mockito.when(config.requireConverter(Mockito.any())).thenAnswer(invocation -> {
            Class<?> type = invocation.getArgument(0);
            // simple converters for Integer and String
            if (type == Integer.class) {
                return (Converter<Integer>) (value -> Integer.valueOf((String) value));
            }
            if (type == String.class) {
                return (Converter<String>) (value -> (String) value);
            }
            throw new IllegalArgumentException("No simple converter for " + type);
        });

        // MappingBuilder setup
        MappingBuilder builder = new MappingBuilder();
        // Populate mappings and instances via reflection (the real API uses the builder's
        // public methods, but they are not visible in the stub – we use the internal maps)
        // The test only needs the internal collections, so we set them directly.
        // In the real library these methods exist; here we rely on reflection to be safe.
        try {
            java.lang.reflect.Field fMappings = MappingBuilder.class.getDeclaredField("mappings");
            fMappings.setAccessible(true);
            fMappings.set(builder, new HashSet<>(mappings));

            java.lang.reflect.Field fInstances = MappingBuilder.class.getDeclaredField("instances");
            fInstances.setAccessible(true);
            fInstances.set(builder, new HashMap<>(mappingInstances));

            java.lang.reflect.Field fIgnored = MappingBuilder.class.getDeclaredField("ignoredPaths");
            fIgnored.setAccessible(true);
            fIgnored.set(builder, new HashSet<>(ignoredPaths));
        } catch (Exception e) {
            // If the real library provides proper public methods, we could call them.
            // For the purpose of this test we assume the above reflective hack works.
        }

        return new ConfigMappingContext(config, builder);
    }

    /** -----------------------------------------------------------------------
     *  Tests for getConverterInstance – successful path
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetConverterInstanceSuccess() throws Exception {
        ConfigMappingContext ctx = createContextWithMockedConfig(
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList(),
                Collections.emptyMap());

        Converter<Integer> conv = ctx.getConverterInstance(StringToIntConverter.class);
        assertNotNull(conv);
        assertEquals(Integer.valueOf(42), conv.convert("42"));
    }

    /** -----------------------------------------------------------------------
     *  Tests for getConverterInstance – InstantiationError (abstract class)
     * ----------------------------------------------------------------------- */
    @Test(expected = InstantiationError.class)
    public void testGetConverterInstanceAbstractClass() {
        ConfigMappingContext ctx = createContextWithMockedConfig(
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList(),
                Collections.emptyMap());

        ctx.getConverterInstance(AbstractStringConverter.class);
    }

    /** -----------------------------------------------------------------------
     *  Tests for getConverterInstance – RuntimeException from constructor
     * ----------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testGetConverterInstanceRuntimeExceptionFromCtor() {
        ConfigMappingContext ctx = createContextWithMockedConfig(
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList(),
                Collections.emptyMap());

        ctx.getConverterInstance(RuntimeExceptionThrowingConverter.class);
    }

    /** -----------------------------------------------------------------------
     *  Tests for getConverterInstance – Checked exception wrapped
     * ----------------------------------------------------------------------- */
    @Test
    public void testGetConverterInstanceCheckedExceptionWrapped() {
        ConfigMappingContext ctx = createContextWithMockedConfig(
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList(),
                Collections.emptyMap());

        try {
            ctx.getConverterInstance(CheckedExceptionThrowingConverter.class);
            fail("Expected UndeclaredThrowableException");
        } catch (UndeclaredThrowableException e) {
            assertTrue(e.getCause() instanceof IOException);
            assertEquals("checked", e.getCause().getMessage());
        }
    }

    /** -----------------------------------------------------------------------
     *  Tests for getConverterInstance – NoSuchMethodError
     * ----------------------------------------------------------------------- */
    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstanceNoDefaultConstructor() {
        ConfigMappingContext ctx = createContextWithMockedConfig(
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList(),
                Collections.emptyMap());

        ctx.getConverterInstance(NoDefaultConstructorConverter.class);
    }

    /** -----------------------------------------------------------------------
     *  Tests for applyPrefix, applyNamingStrategy, applyBeanStyleGetters and propertyName()
     * ----------------------------------------------------------------------- */
    @Test
    public void testPrefixAndNamingStrategy() {
        ConfigMappingContext ctx = createContextWithMockedConfig(
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList(),
                Collections.emptyMap());

        ctx.applyPrefix("my.prefix");
        assertEquals("my.prefix", ctx.getNameBuilder().toString());

        // default naming strategy is KEBAB_CASE
        assertEquals(NamingStrategy.KEBAB_CASE, ctx.propertyName().apply("myValue"));
        // change strategy
        ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals("my_value", ctx.propertyName().apply("myValue"));

        // bean style getters
        ctx.applyBeanStyleGetters(true);
        Function<String, String> beanFn = ctx.propertyName();
        // "getFooBar" -> "fooBar" (then snake case)
        assertEquals("foo_bar", beanFn.apply("getFooBar"));
    }

    /** -----------------------------------------------------------------------
     *  Tests for reportProblem()
     * ----------------------------------------------------------------------- */
    @Test
    public void testReportProblemAddsProblem() {
        ConfigMappingContext ctx = createContextWithMockedConfig(
                Collections.emptySet(),
                Collections.emptySet(),
                Collections.emptyMap(),
                Collections.emptyList(),
                Collections.emptyMap());

        RuntimeException ex = new IllegalArgumentException("bad");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertEquals("java.lang.IllegalArgumentException: bad", problems.get(0).toString());
    }

    /** -----------------------------------------------------------------------
     *  Tests for reportUnknown – unknown property under a known prefix
     * ----------------------------------------------------------------------- */
    @Test
    public void testReportUnknownDetectsUnmappedProperty() {
        // Prepare a ConfigValue mock
        ConfigValue cv = Mockito.mock(ConfigValue.class);
        Mockito.when(cv.getSourceName()).thenReturn("someSource");
        Mockito.when(cv.getLocation()).thenReturn("location(1)");

        // Property names: one used, one ignored, one under prefix "app"
        List<String> propertyNames = Arrays.asList("app.port", "ignored.prop", "unrelated");
        Map<String, ConfigValue> configValueMap = new HashMap<>();
        configValueMap.put("app.port", cv);

        // MappingBuilder with a single mapping having prefix "app"
        ConfigClass cfgClass = ConfigClass.configClass(DummyConfig.class, "app");
        Set<ConfigClass> mappings = Collections.singleton(cfgClass);
        Map<ConfigClass, Object> instances = Collections.emptyMap();

        ConfigMappingContext ctx = createContextWithMockedConfig(
                Collections.singleton("ignored.prop"),
                mappings,
                instances,
                propertyNames,
                configValueMap);

        // invoke reportUnknown
        ctx.reportUnknown(Collections.singleton("ignored.prop"));

        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("app.port"));
    }

    /** -----------------------------------------------------------------------
     *  Tests for ObjectCreator – simple value extraction
     * ----------------------------------------------------------------------- */
    @Test
    public void testObjectCreatorValue() {
        // Mock config to return a value for "my.value"
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(config.requireConverter(Integer.class)).thenReturn((Converter<Integer>) Integer::valueOf);
        Mockito.when(config.getValue(Mockito.eq("my.value"), Mockito.any())).thenReturn(123);

        // Minimal MappingBuilder (no mappings)
        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        ObjectCreator<Integer> creator = new ObjectCreator<>("my");
        creator.value(Integer.class, null);
        Integer result = creator.get();
        assertEquals(Integer.valueOf(123), result);
    }

    /** -----------------------------------------------------------------------
     *  Tests for ObjectCreator – collection handling
     * ----------------------------------------------------------------------- */
    @Test
    public void testObjectCreatorCollection() {
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        // indexed property indexes for "list"
        Mockito.when(config.getIndexedPropertiesIndexes("list")).thenReturn(Arrays.asList(0, 1));
        // values for each indexed entry
        Mockito.when(config.getValue("list[0]", String.class)).thenReturn("zero");
        Mockito.when(config.getValue("list[1]", String.class)).thenReturn("one");

        // The config must also be able to supply a converter for String (used by collection)
        Mockito.when(config.requireConverter(String.class)).thenReturn((Converter<String>) s -> s);

        MappingBuilder builder = new MappingBuilder();
        ConfigMappingContext ctx = new ConfigMappingContext(config, builder);

        ObjectCreator<List<String>> creator = new ObjectCreator<>("list");
        creator.collection(List.class);
        List<String> list = creator.get();
        assertThat(list, contains("zero", "one"));
    }

    /** -----------------------------------------------------------------------
     *  Tests for private static method indexOfDashes via reflection
     * ----------------------------------------------------------------------- */
    @Test
    public void testIndexOfDashesMatchesExpected() throws Exception {
        java.lang.reflect.Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        // Example from javadoc: mapped property "foo.*.baz", env property "foo.bar.baz"
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) m.invoke(null, "foo.*.baz", "foo.bar.baz");
        // The dash is at position of '.' between foo and bar (index 3)
        assertEquals(Collections.singletonList(3), result);
    }

    /** -----------------------------------------------------------------------
     *  Tests for private static method isPropertyInRoot via reflection
     * ----------------------------------------------------------------------- */
    @Test
    public void testIsPropertyInRoot() throws Exception {
        java.lang.reflect.Method m = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        // true cases
        assertTrue((Boolean) m.invoke(null, "app", "app"));
        assertTrue((Boolean) m.invoke(null, "app.port", "app"));
        // false cases
        assertFalse((Boolean) m.invoke(null, "app", "app.port"));
        assertFalse((Boolean) m.invoke(null, "appX", "app"));
    }

    /** -----------------------------------------------------------------------
     *  Tests for MapWithDefault – default value handling
     * ----------------------------------------------------------------------- */
    @Test
    public void testMapWithDefaultProvidesDefault() {
        MapWithDefault<String, Integer> map = new ConfigMappingContext.MapWithDefault<>("default");
        map.put("one", 1);
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals("default", map.get("missing"));
    }
}
