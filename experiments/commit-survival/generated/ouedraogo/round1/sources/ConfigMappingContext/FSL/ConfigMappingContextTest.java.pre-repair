package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContextTest {

    // ------------------------------------------------------------------------
    // Helper classes used by the tests
    // ------------------------------------------------------------------------

    /** Minimal {@link ConfigValue} implementation required by the tests. */
    private static class DummyConfigValue implements ConfigValue {
        private final String sourceName;
        private final String location;

        DummyConfigValue(String sourceName, String location) {
            this.sourceName = sourceName;
            this.location = location;
        }

        @Override public String getName() { return null; }
        @Override public String getValue() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public String getSourceName() { return sourceName; }
        @Override public ConfigSource getConfigSource() { return null; }
        @Override public String getLocation() { return location; }
        @Override public boolean isConverted() { return false; }
        @Override public <T> T getValue(Class<T> type) { return null; }
    }

    /** Simple {@link Converter} that returns the supplied string unchanged. */
    public static class DummyStringConverter implements Converter<String> {
        public DummyStringConverter() {}
        @Override public String convert(String value) { return value; }
    }

    /** Converter without a public no‑arg constructor – used to trigger NoSuchMethodError. */
    public static class NoNoArgConverter implements Converter<String> {
        private NoNoArgConverter() {}
        @Override public String convert(String value) { return value; }
    }

    /** Minimal {@link SmallRyeConfig} implementation that supplies only the methods used in the tests. */
    private static class MinimalConfig extends SmallRyeConfig {
        @Override public Iterable<String> getPropertyNames() { return Collections.emptyList(); }
        @Override public ConfigValue getConfigValue(String name) {
            return new DummyConfigValue("dummy-source", "dummy-location");
        }
        @Override public <T> Converter<T> requireConverter(Class<T> asType) {
            // Only support String for the purpose of the test.
            if (asType == String.class) {
                @SuppressWarnings("unchecked")
                Converter<T> conv = (Converter<T>) new DummyStringConverter();
                return conv;
            }
            throw new IllegalArgumentException("Unsupported type");
        }
        @Override public <T> T getValue(String name, Converter<T> converter) { return null; }
        @Override public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) { return Optional.empty(); }
        @Override public List<String> getIndexedProperties(String property) { return Collections.emptyList(); }
        @Override public List<Integer> getIndexedPropertiesIndexes(String property) { return Collections.emptyList(); }
        @Override public Map<String, String> getMapKeys(String name) { return Collections.emptyMap(); }
    }

    // ------------------------------------------------------------------------
    // Tests for public behaviour
    // ------------------------------------------------------------------------

    @Test
    public void testApplyNamingStrategyDefaults() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        // When no strategy has been set, passing null should select the default (KEBAB_CASE)
        NamingStrategy defaultStrategy = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, defaultStrategy);

        // Providing an explicit strategy overrides the current one
        NamingStrategy verbatim = ctx.applyNamingStrategy(NamingStrategy.VERBATIM);
        assertEquals(NamingStrategy.VERBATIM, verbatim);
    }

    @Test
    public void testGetConverterInstanceCaching() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        // First call creates a new instance
        Converter<String> first = ctx.getConverterInstance(DummyStringConverter.class);
        assertNotNull(first);
        assertTrue(first instanceof DummyStringConverter);

        // Second call returns the same cached instance
        Converter<String> second = ctx.getConverterInstance(DummyStringConverter.class);
        assertSame(first, second);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstanceNoPublicNoArgConstructor() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        // This should raise NoSuchMethodError because the converter lacks a public no‑arg ctor
        ctx.getConverterInstance(NoNoArgConverter.class);
    }

    @Test
    public void testReportProblemAndGetProblems() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        RuntimeException ex = new RuntimeException("boom");
        ctx.reportProblem(ex);

        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("boom"));
    }

    @Test
    public void testGetRootsMapIsInitiallyEmptyWhenNoRootsProvided() {
        ConfigMappingContext ctx = new ConfigMappingContext(new MinimalConfig(),
                Collections.emptyMap(),
                Collections.emptyMap());

        Map<Class<?>, Map<String, ConfigMappingObject>> roots = ctx.getRootsMap();
        assertTrue(roots.isEmpty());
    }

    // ------------------------------------------------------------------------
    // Tests for private static utility methods via reflection
    // ------------------------------------------------------------------------

    @SuppressWarnings("unchecked")
    private static Iterable<String> invokeFilterPropertiesInRoots(Iterable<String> props, Set<String> roots) throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("filterPropertiesInRoots", Iterable.class, Set.class);
        m.setAccessible(true);
        return (Iterable<String>) m.invoke(null, props, roots);
    }

    @SuppressWarnings("unchecked")
    private static boolean invokeIsPropertyInRoot(String property, String root) throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("isPropertyInRoot", String.class, String.class);
        m.setAccessible(true);
        return (boolean) m.invoke(null, property, root);
    }

    @Test
    public void testFilterPropertiesInRootsWithEmptyRootsReturnsAll() throws Exception {
        List<String> props = Arrays.asList("a", "b.c", "d[0]");
        Set<String> roots = Collections.emptySet();

        Iterable<String> result = invokeFilterPropertiesInRoots(props, roots);
        assertEquals(props, new ArrayList<>(result));
    }

    @Test
    public void testFilterPropertiesInRootsWithWildcardRoot() throws Exception {
        List<String> props = Arrays.asList("x", "y.z");
        Set<String> roots = new HashSet<>(Collections.singletonList(""));

        Iterable<String> result = invokeFilterPropertiesInRoots(props, roots);
        assertEquals(props, new ArrayList<>(result));
    }

    @Test
    public void testFilterPropertiesInRootsMatchesCorrectly() throws Exception {
        List<String> props = Arrays.asList(
                "app.host",
                "app.port",
                "app.db.url",
                "other.value",
                "app"
        );
        Set<String> roots = new HashSet<>(Collections.singletonList("app"));

        Iterable<String> result = invokeFilterPropertiesInRoots(props, roots);
        List<String> expected = Arrays.asList(
                "app.host",
                "app.port",
                "app.db.url",
                "app"
        );
        assertEquals(expected, new ArrayList<>(result));
    }

    @Test
    public void testIsPropertyInRootExactMatch() throws Exception {
        assertTrue(invokeIsPropertyInRoot("foo", "foo"));
    }

    @Test
    public void testIsPropertyInRootWithDotSeparator() throws Exception {
        assertTrue(invokeIsPropertyInRoot("foo.bar", "foo"));
        assertTrue(invokeIsPropertyInRoot("foo[0]", "foo"));
    }

    @Test
    public void testIsPropertyInRootNegativeCases() throws Exception {
        // Property shorter than root
        assertFalse(invokeIsPropertyInRoot("fo", "foo"));

        // Same length but different
        assertFalse(invokeIsPropertyInRoot("foobar", "foo"));

        // Correct prefix but next char is not '.' or '['
        assertFalse(invokeIsPropertyInRoot("fooXbar", "foo"));
    }

    // ------------------------------------------------------------------------
    // Tests for ObjectCreator basic behaviours (value & optionalValue)
    // ------------------------------------------------------------------------

    @Test
    public void testObjectCreatorValueRetrievesFromConfig() {
        // Prepare a MinimalConfig that returns a known value for a specific property
        MinimalConfig config = new MinimalConfig() {
            @Override public <T> T getValue(String name, Converter<T> converter) {
                if ("my.prop".equals(name) && converter instanceof DummyStringConverter) {
                    @SuppressWarnings("unchecked")
                    T v = (T) "hello";
                    return v;
                }
                return null;
            }

            @Override public <T> Converter<T> requireConverter(Class<T> asType) {
                if (asType == String.class) {
                    @SuppressWarnings("unchecked")
                    Converter<T> conv = (Converter<T>) new DummyStringConverter();
                    return conv;
                }
                throw new IllegalArgumentException();
            }
        };

        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        ObjectCreator<String> creator = ctx.new ObjectCreator<>("my.prop");
        creator.value(String.class, DummyStringConverter.class);
        String result = creator.get();
        assertEquals("hello", result);
    }

    @Test
    public void testObjectCreatorOptionalValueReturnsEmptyWhenMissing() {
        MinimalConfig config = new MinimalConfig() {
            @Override public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) {
                return Optional.empty();
            }

            @Override public <T> Converter<T> requireConverter(Class<T> asType) {
                @SuppressWarnings("unchecked")
                Converter<T> conv = (Converter<T>) new DummyStringConverter();
                return conv;
            }
        };

        ConfigMappingContext ctx = new ConfigMappingContext(config,
                Collections.emptyMap(),
                Collections.emptyMap());

        ObjectCreator<Optional<String>> creator = ctx.new ObjectCreator<>("missing.prop");
        creator.optionalValue(String.class, DummyStringConverter.class);
        Optional<String> opt = creator.get();
        assertFalse(opt.isPresent());
    }

    // ------------------------------------------------------------------------
    // Tests for MapWithDefault behaviour (used indirectly by ObjectCreator)
    // ------------------------------------------------------------------------

    @Test
    public void testMapWithDefaultReturnsDefaultWhenKeyMissing() {
        MapWithDefault<String, Integer> map = new ConfigMappingContext.MapWithDefault<>(42);
        map.put("one", 1);
        assertEquals(Integer.valueOf(1), map.get("one"));
        // Missing key should return the default value (42)
        assertEquals(Integer.valueOf(42), map.get("missing"));
    }
}
