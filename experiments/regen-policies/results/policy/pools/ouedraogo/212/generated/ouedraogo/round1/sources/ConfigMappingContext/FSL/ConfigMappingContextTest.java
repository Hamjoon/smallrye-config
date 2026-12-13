package io.smallrye.config;
import io.smallrye.config.ConfigValidationException.Problem;


import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigMappings.ConfigClass;
import io.smallrye.config.SmallRyeConfigBuilder.MappingBuilder;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;
import java.util.function.IntFunction;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    /* ----------------------------------------------------------------------
     * Helper classes
     * ---------------------------------------------------------------------- */

    /** Simple ConfigValue implementation used in tests */
    private static class SimpleConfigValue implements ConfigValue {
        private final String name;
        private final String sourceName;
        private final String location;

        SimpleConfigValue(String name, String sourceName, String location) {
            this.name = name;
            this.sourceName = sourceName;
            this.location = location;
        }

        @Override public String getName() { return name; }
        @Override public String getValue() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public String getSourceName() { return sourceName; }
        @Override public ConfigSource getSource() { return null; }
        @Override public String getLocation() { return location; }
    }

    /** Very small Converter that returns the supplied string unchanged */
    public static class IdentityStringConverter implements Converter<String> {
        @Override public String convert(String value) { return value; }
    }

    /** Converter with a no‑arg constructor used to test reflection‑based instantiation */
    public static class NoArgIntegerConverter implements Converter<Integer> {
        @Override public Integer convert(String value) { return Integer.valueOf(value); }
    }

    /** Minimal ConfigValidator used by the context – does nothing */
    private static class NoOpValidator {
        public void validateMapping(Class<?> type, String prefix, Object instance) {
            // no validation – used only to keep the constructor happy
        }
    }

    /** Test‑double for SmallRyeConfig providing only the operations required by the tests */
    private static class TestSmallRyeConfig extends SmallRyeConfig {
        private final Map<String, String> values = new HashMap<>();
        private final Map<String, SimpleConfigValue> configValues = new HashMap<>();

        TestSmallRyeConfig withValue(String name, String value) {
            values.put(name, value);
            configValues.put(name, new SimpleConfigValue(name, null, "test-location"));
            return this;
        }

        @Override
        public Iterable<String> getPropertyNames() {
            return values.keySet();
        }

        @Override
        public <T> T getValue(String name, Class<T> propertyType) {
            Object v = values.get(name);
            return propertyType.cast(v);
        }

        @Override
        public <T> T getValue(String name, Converter<T> converter) {
            String raw = values.get(name);
            return raw == null ? null : converter.convert(raw);
        }

        @Override
        public ConfigValue getConfigValue(String name) {
            return configValues.get(name);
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
        public <T> Converter<T> requireConverter(Class<T> asType) {
            // identity converter for String, simple Integer for Integer
            if (asType == String.class) {
                @SuppressWarnings("unchecked")
                Converter<T> c = (Converter<T>) new IdentityStringConverter();
                return c;
            }
            if (asType == Integer.class) {
                @SuppressWarnings("unchecked")
                Converter<T> c = (Converter<T>) new NoArgIntegerConverter();
                return c;
            }
            throw new IllegalArgumentException("Unsupported type");
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Class<T> propertyType) {
            return Optional.ofNullable(getValue(name, propertyType));
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) {
            return Optional.ofNullable(getValue(name, converter));
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(Class<?> type) {
            return Collections.emptyList(); // no EnvConfigSource for our tests
        }

        // expose a no‑op validator
        public NoOpValidator getConfigValidator() {
            return new NoOpValidator();
        }
    }

    /** Dummy mapping interface – used only to have a class token for the context */
    public interface DummyMapping {}

    /** Simple implementation of DummyMapping – not used directly */
    public static class DummyMappingImpl implements DummyMapping {}

    /* ----------------------------------------------------------------------
     * Tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testApplyPrefixAndNameBuilder() {
        ConfigMappingContext ctx = new ConfigMappingContext(new TestSmallRyeConfig(), new MappingBuilder());
        ctx.applyPrefix("my.prefix");
        assertEquals("my.prefix", ctx.getNameBuilder().toString());
    }

    @Test
    public void testNamingStrategyAndBeanStyleGetters() {
        ConfigMappingContext ctx = new ConfigMappingContext(new TestSmallRyeConfig(), new MappingBuilder());

        // default is KEBAB_CASE, beanStyleGetters = false
        assertEquals("my-prop", ctx.propertyName().apply("myProp"));

        // enable bean‑style getters and keep KEBAB_CASE
        ctx.applyBeanStyleGetters(true);
        assertEquals("my-prop", ctx.propertyName().apply("getMyProp"));
        assertEquals("my-prop", ctx.propertyName().apply("isMyProp"));

        // switch to VERBATIM – dash conversion should stop
        ctx.applyNamingStrategy(NamingStrategy.VERBATIM);
        assertEquals("myProp", ctx.propertyName().apply("myProp"));
        assertEquals("myProp", ctx.propertyName().apply("getMyProp"));
    }

    @Test
    public void testReportProblemAndGetProblems() {
        ConfigMappingContext ctx = new ConfigMappingContext(new TestSmallRyeConfig(), new MappingBuilder());
        RuntimeException ex = new RuntimeException("boom");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertThat(problems, hasSize(1));
        assertEquals("java.lang.RuntimeException: boom", problems.get(0).getMessage());
    }

    @Test
    public void testGetMappingsWithInstance() {
        MappingBuilder builder = new MappingBuilder();
        ConfigClass cfg = ConfigClass.configClass(DummyMapping.class, "my.prefix");
        builder.mappingInstance(cfg, new DummyMappingImpl());

        ConfigMappingContext ctx = new ConfigMappingContext(new TestSmallRyeConfig(), builder);
        Map<Class<?>, Map<String, Object>> mappings = ctx.getMappings();
        assertTrue(mappings.containsKey(DummyMapping.class));
        assertEquals("my.prefix", mappings.get(DummyMapping.class).keySet().iterator().next());
        assertTrue(mappings.get(DummyMapping.class).get("my.prefix") instanceof DummyMappingImpl);
    }

    @Test
    public void testReportUnknownAddsProblemForUnusedProperty() {
        TestSmallRyeConfig config = new TestSmallRyeConfig()
                .withValue("unused.prop", "value");

        ConfigMappingContext ctx = new ConfigMappingContext(config, new MappingBuilder());
        // No mappings, no ignored paths – the property is truly unknown
        ctx.reportUnknown(Collections.emptySet());

        List<Problem> problems = ctx.getProblems();
        assertThat(problems, hasSize(1));
        assertThat(problems.get(0).getMessage(),
                containsString("propertyDoesNotMapToAnyRoot"));
    }

    @Test
    public void testIndexOfDashesMatchesAndReturnsPositions() throws Exception {
        Method method = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        method.setAccessible(true);

        // mapped: foo-bar   env: foo.bar  → dash at position 3 (0‑based)
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) method.invoke(null, "foo-bar", "foo.bar");
        assertEquals(Collections.singletonList(3), result);

        // no match – should return null
        assertNull(method.invoke(null, "foo", "bar"));
    }

    @Test
    public void testIsPropertyInRootLogic() throws Exception {
        Method method = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        method.setAccessible(true);

        assertTrue((Boolean) method.invoke(null, "foo", "foo"));
        assertTrue((Boolean) method.invoke(null, "foo.bar.baz", "foo.bar"));
        assertFalse((Boolean) method.invoke(null, "fooBar", "foo"));
        assertFalse((Boolean) method.invoke(null, "foo.barX", "foo.bar"));
    }

    @Test
    public void testGetConverterInstanceCreatesNewInstance() {
        ConfigMappingContext ctx = new ConfigMappingContext(new TestSmallRyeConfig(), new MappingBuilder());
        Converter<Integer> conv = ctx.getConverterInstance(NoArgIntegerConverter.class);
        assertNotNull(conv);
        assertEquals(Integer.valueOf(10), conv.convert("10"));
    }

    @Test
    public void testObjectCreatorValueRetrieval() {
        TestSmallRyeConfig config = new TestSmallRyeConfig()
                .withValue("my.prop", "hello");

        ConfigMappingContext ctx = new ConfigMappingContext(config, new MappingBuilder());

        ObjectCreator<String> creator = new ConfigMappingContext.ObjectCreator<>("my.prop");
        creator.value(String.class, IdentityStringConverter.class);
        String result = creator.get();
        assertEquals("hello", result);
    }

    @Test
    public void testObjectCreatorCollection() {
        TestSmallRyeConfig config = new TestSmallRyeConfig()
                .withValue("list[0]", "a")
                .withValue("list[1]", "b");

        // stub methods for indexed properties
        config = new TestSmallRyeConfig() {
            @Override public List<Integer> getIndexedPropertiesIndexes(String property) {
                if ("list".equals(property)) {
                    return Arrays.asList(0, 1);
                }
                return Collections.emptyList();
            }
            @Override public String getValue(String name, Converter<String> converter) {
                if ("list[0]".equals(name)) return converter.convert("a");
                if ("list[1]".equals(name)) return converter.convert("b");
                return null;
            }
        }.withValue("list[0]", "a").withValue("list[1]", "b");

        ConfigMappingContext ctx = new ConfigMappingContext(config, new MappingBuilder());

        ObjectCreator<List<String>> creator = new ConfigMappingContext.ObjectCreator<>("list");
        creator.collection(List.class);
        List<String> result = creator.get();
        assertThat(result, contains("a", "b"));
    }

    @Test
    public void testMapWithDefaultProvidesDefaultWhenMissing() {
        MapWithDefault<String, Integer> map = new ConfigMappingContext.MapWithDefault<>(42);
        map.put("one", 1);
        assertEquals(Integer.valueOf(1), map.get("one"));
        assertEquals(Integer.valueOf(42), map.get("missing"));
    }
}
