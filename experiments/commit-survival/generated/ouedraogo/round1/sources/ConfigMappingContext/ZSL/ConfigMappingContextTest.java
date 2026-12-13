package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    /* ----------------------------------------------------------------------
     * Helper classes used only by the tests
     * ---------------------------------------------------------------------- */

    /** Minimal {@link ConfigValue} implementation – only the methods used by the SUT are provided. */
    static final class TestConfigValue implements ConfigValue {
        private final String sourceName;
        private final String location;

        TestConfigValue(String sourceName, String location) {
            this.sourceName = sourceName;
            this.location = location;
        }

        @Override
        public String getName() { return null; }

        @Override
        public String getValue() { return null; }

        @Override
        public String getRawValue() { return null; }

        @Override
        public String getSourceName() { return sourceName; }

        @Override
        public ConfigSource getConfigSource() { return null; }

        @Override
        public String getLocation() { return location; }

        @Override
        public boolean isConverted() { return false; }
    }

    /** Simple {@link Converter} that just returns the supplied string (or casts it). */
    static final class IdentityConverter<T> implements Converter<T> {
        @Override
        public T convert(String value) {
            @SuppressWarnings("unchecked")
            T t = (T) value;
            return t;
        }
    }

    /** A {@link Converter} without a no‑arg constructor – used to trigger NoSuchMethodError. */
    static final class NoDefaultCtorConverter implements Converter<String> {
        private final String dummy;

        public NoDefaultCtorConverter(String dummy) {
            this.dummy = dummy;
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /** Minimal stub of {@link SmallRyeConfig}.  Only the operations required by the tests are overridden. */
    static class StubSmallRyeConfig extends SmallRyeConfig {
        private final Map<String, String> values = new HashMap<>();
        private final Map<String, List<Integer>> indexedIndexes = new HashMap<>();
        private final Map<String, List<String>> indexedProperties = new HashMap<>();
        private final Map<String, Map<String, String>> mapKeys = new HashMap<>();

        StubSmallRyeConfig() { super(); }

        void setValue(String name, String value) {
            values.put(name, value);
        }

        void setIndexed(String name, List<Integer> indexes, List<String> properties) {
            indexedIndexes.put(name, indexes);
            indexedProperties.put(name, properties);
        }

        void setMapKeys(String name, Map<String, String> keys) {
            mapKeys.put(name, keys);
        }

        @Override
        public Iterable<String> getPropertyNames() {
            return values.keySet();
        }

        @Override
        public ConfigValue getConfigValue(String name) {
            // source name that is **not** EnvConfigSource.NAME (the constant is unknown here)
            return new TestConfigValue("test-source", "test-location");
        }

        @Override
        public <T> Converter<T> requireConverter(Class<T> asType) {
            // return a very simple identity converter for every type
            @SuppressWarnings("unchecked")
            Converter<T> conv = (Converter<T>) new IdentityConverter<>();
            return conv;
        }

        @Override
        public <T> T getValue(String name, Converter<T> converter) {
            String v = values.get(name);
            return v == null ? null : converter.convert(v);
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) {
            return Optional.ofNullable(getValue(name, converter));
        }

        @Override
        public List<Integer> getIndexedPropertiesIndexes(String property) {
            return indexedIndexes.getOrDefault(property, Collections.emptyList());
        }

        @Override
        public List<String> getIndexedProperties(String property) {
            return indexedProperties.getOrDefault(property, Collections.emptyList());
        }

        @Override
        public Map<String, String> getMapKeys(String name) {
            return mapKeys.getOrDefault(name, Collections.emptyMap());
        }
    }

    /** Very small stub of the static ConfigMappingLoader used by ConfigMappingContext.
     *  It simply returns a dynamic proxy implementing the requested interface. */
    public static class ConfigMappingLoader {
        public static <T> T configMappingObject(Class<T> interfaceType, ConfigMappingContext ctx) {
            // The generated mapping objects only need to be instances of the interface;
            // returning a proxy that does nothing is sufficient for the tests.
            return java.lang.reflect.Proxy.newProxyInstance(
                    interfaceType.getClassLoader(),
                    new Class<?>[]{interfaceType},
                    (proxy, method, args) -> null);
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for the public API of ConfigMappingContext
     * ---------------------------------------------------------------------- */

    @Test
    public void testApplyNamingStrategyDefaultsAndOverrides() {
        StubSmallRyeConfig config = new StubSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        // initially null -> default KEBAB_CASE
        NamingStrategy defaultStrategy = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, defaultStrategy);

        // explicit override
        NamingStrategy newStrategy = ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, newStrategy);

        // subsequent null should keep the previously set strategy (SNAKE_CASE)
        NamingStrategy keptStrategy = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.SNAKE_CASE, keptStrategy);
    }

    @Test
    public void testGetConverterInstanceCreatesAndCachesInstances() {
        StubSmallRyeConfig config = new StubSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        // First call creates a new instance
        Converter<String> conv1 = ctx.getConverterInstance(IdentityConverter.class);
        assertNotNull(conv1);
        assertTrue(conv1 instanceof IdentityConverter);

        // Second call returns the same cached instance
        Converter<String> conv2 = ctx.getConverterInstance(IdentityConverter.class);
        assertSame(conv1, conv2);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstanceHandlesMissingNoArgConstructor() {
        StubSmallRyeConfig config = new StubSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        // This converter does not have a public no‑arg constructor → NoSuchMethodError
        ctx.getConverterInstance(NoDefaultCtorConverter.class);
    }

    @Test
    public void testReportProblemAddsProblem() {
        StubSmallRyeConfig config = new StubSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        RuntimeException ex = new IllegalArgumentException("boom");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertThat(problems.get(0).getMessage(), containsString("boom"));
    }

    @Test
    public void testFilterPropertiesInRoots() {
        // Prepare a set of property names
        List<String> allProps = Arrays.asList(
                "app.name",
                "app.port",
                "db.url",
                "db.user",
                "unrelated"
        );

        // Roots contain "app" and "db"
        Set<String> roots = new HashSet<>(Arrays.asList("app", "db"));

        // Directly invoke the private static method via reflection
        Iterable<String> filtered = invokeFilterPropertiesInRoots(allProps, roots);
        List<String> result = new ArrayList<>();
        filtered.forEach(result::add);

        // "unrelated" must be filtered out
        assertEquals(4, result.size());
        assertThat(result, containsInAnyOrder("app.name", "app.port", "db.url", "db.user"));
    }

    @Test
    public void testIsPropertyInRoot() {
        // Exact match
        assertTrue(invokeIsPropertyInRoot("foo", "foo"));

        // Property is a child (dot)
        assertTrue(invokeIsPropertyInRoot("foo.bar", "foo"));
        assertTrue(invokeIsPropertyInRoot("foo[0]", "foo"));

        // Not a child
        assertFalse(invokeIsPropertyInRoot("foobar", "foo"));
        assertFalse(invokeIsPropertyInRoot("fo", "foo"));
    }

    @Test
    public void testReportUnknownDetectsUnmappedProperties() {
        StubSmallRyeConfig config = new StubSmallRyeConfig();
        // Declare two properties – one that will be used, one that will stay unknown
        config.setValue("root.prop1", "value1");
        config.setValue("root.prop2", "value2");

        // Build a context with a single root path "root"
        Map<String, List<Class<?>>> roots = new HashMap<>();
        roots.put("root", Collections.singletonList(DummyRoot.class));

        ConfigMappingContext ctx = new ConfigMappingContext(config, roots, Collections.emptyMap());

        // Simulate that "root.prop1" has been used by the mapping process
        // (the ObjectCreator.value() method would normally add it to usedProperties)
        // We can access the field via reflection for the purpose of the test.
        addUsedProperty(ctx, "root.prop1");

        // No ignored paths
        ctx.reportUnknown(Collections.emptyList());

        // One problem should be reported for the unknown "root.prop2"
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertThat(problems.get(0).getMessage(), containsString("root.prop2"));
    }

    @Test
    public void testConstructRootDelegatesToConstructGroup() {
        StubSmallRyeConfig config = new StubSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        // Dummy interface extending ConfigMappingObject
        DummyRoot root = ctx.constructRoot(DummyRoot.class);
        assertNotNull(root);
    }

    @Test
    public void testObjectCreatorValueRetrievesConfiguredValue() {
        StubSmallRyeConfig config = new StubSmallRyeConfig();
        config.setValue("my.prop", "hello");

        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        ObjectCreator<String> creator = ctx.constructObject("my.prop");
        creator.value(String.class, null); // use default converter (identity)
        String result = creator.get();

        assertEquals("hello", result);
    }

    @Test
    public void testObjectCreatorOptionalValueReturnsEmptyWhenMissing() {
        StubSmallRyeConfig config = new StubSmallRyeConfig(); // no value set

        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        ObjectCreator<Optional<String>> creator = ctx.constructObject("missing.prop");
        creator.optionalValue(String.class, null);
        Optional<String> result = creator.get();

        assertFalse(result.isPresent());
    }

    /* ----------------------------------------------------------------------
     * Utility methods used by the tests
     * ---------------------------------------------------------------------- */

    /** Dummy mapping interface – only needed to satisfy the generic bound. */
    interface DummyRoot extends ConfigMappingObject { }

    private static Iterable<String> invokeFilterPropertiesInRoots(Iterable<String> props, Set<String> roots) {
        try {
            java.lang.reflect.Method m = ConfigMappingContext.class
                    .getDeclaredMethod("filterPropertiesInRoots", Iterable.class, Set.class);
            m.setAccessible(true);
            @SuppressWarnings("unchecked")
            Iterable<String> result = (Iterable<String>) m.invoke(null, props, roots);
            return result;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean invokeIsPropertyInRoot(String property, String root) {
        try {
            java.lang.reflect.Method m = ConfigMappingContext.class
                    .getDeclaredMethod("isPropertyInRoot", String.class, String.class);
            m.setAccessible(true);
            return (boolean) m.invoke(null, property, root);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Adds a property name to the private usedProperties set via reflection. */
    private static void addUsedProperty(ConfigMappingContext ctx, String prop) {
        try {
            java.lang.reflect.Field f = ConfigMappingContext.class.getDeclaredField("usedProperties");
            f.setAccessible(true);
            @SuppressWarnings("unchecked")
            Set<String> set = (Set<String>) f.get(ctx);
            set.add(prop);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
