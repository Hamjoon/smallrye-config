package io.smallrye.config;

import org.junit.Test;
import org.junit.Before;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    private ConfigMappingContext context;
    private TestSmallRyeConfig config;

    @Before
    public void setUp() {
        config = new TestSmallRyeConfig();
        // use an empty roots map – the constructor will still initialise the context
        context = new ConfigMappingContext(config, Collections.emptyMap());
    }

    /* --------------------------------------------------------------------- *
     *  Simple helper classes
     * --------------------------------------------------------------------- */

    /** Minimal concrete {@link ConfigSource} used only to satisfy the EnvConfigSource check. */
    static class DummyEnvConfigSource implements ConfigSource {
        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
        @Override public String getValue(String propertyName) { return null; }
        @Override public String getName() { return "dummy"; }
        @Override public int getOrdinal() { return 0; }
        // the test does not need the extra methods used by ConfigMappingContext
    }

    /** A tiny {@link Converter} implementation used for the getConverterInstance tests. */
    public static class DummyConverter implements Converter<String> {
        @Override public String convert(String value) { return value; }
    }

    /** A tiny {@link Converter} that simply returns the supplied string – used in ObjectCreator tests. */
    public static class EchoStringConverter implements Converter<String> {
        @Override public String convert(String value) { return value; }
    }

    /** Minimal concrete implementation of {@link ConfigMappingObject} – just a marker. */
    public static class DummyMappingObject implements ConfigMappingObject { }

    /** A very small concrete subclass of {@link SmallRyeConfig} that returns empty collections
     *  for everything we do not need in the tests. */
    static class TestSmallRyeConfig extends SmallRyeConfig {
        @Override public Iterable<ConfigSource> getConfigSources() { return Collections.emptyList(); }
        @Override public Iterable<ConfigSource> getConfigSources(Class<?> type) { return Collections.emptyList(); }
        @Override public Iterable<String> getPropertyNames() { return Collections.emptyList(); }
        @Override public ConfigValue getConfigValue(String name) {
            // Very small stub – only getSourceName and getLocation are used by reportUnknown
            return new ConfigValue() {
                @Override public String getName() { return name; }
                @Override public String getValue() { return null; }
                @Override public String getRawValue() { return null; }
                @Override public String getSourceName() { return "test-source"; }
                @Override public String getLocation() { return "test-location"; }
                @Override public String getProfile() { return null; }
                @Override public boolean isExpression() { return false; }
            };
        }
        @Override public <T> T getValue(String name, Class<T> aClass) {
            // For ObjectCreator value() tests we simply return the property name casted.
            @SuppressWarnings("unchecked")
            T result = (T) name;
            return result;
        }
        @Override public <T> Optional<T> getOptionalValue(String name, Class<T> aClass) {
            @SuppressWarnings("unchecked")
            T result = (T) name;
            return Optional.ofNullable(result);
        }
        @Override public <T> Converter<T> requireConverter(Class<T> asType) {
            // Return a simple EchoStringConverter for String, otherwise throw.
            if (asType == String.class) {
                @SuppressWarnings("unchecked")
                Converter<T> conv = (Converter<T>) new EchoStringConverter();
                return conv;
            }
            throw new IllegalArgumentException("No converter for " + asType);
        }
    }

    /* --------------------------------------------------------------------- *
     *  Tests for public API
     * --------------------------------------------------------------------- */

    @Test
    public void testApplyNamingStrategyDefaultsAndOverride() {
        // default (null) should become KEBAB_CASE
        NamingStrategy result = context.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, result);

        // explicit override
        result = context.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, result);
    }

    @Test
    public void testApplyRootPathAndNameBuilder() {
        String root = "my.root.path";
        assertEquals(root, context.applyRootPath(root));

        StringBuilder sb = context.applyNameBuilder(root);
        assertSame(sb, context.getNameBuilder());
        assertEquals(root, sb.toString());
    }

    @Test
    public void testGetConverterInstanceCreatesAndCachesInstance() {
        DummyConverter first = context.getConverterInstance(DummyConverter.class);
        assertNotNull(first);
        assertTrue(first instanceof DummyConverter);

        DummyConverter second = context.getConverterInstance(DummyConverter.class);
        // same instance should be returned from the cache
        assertSame(first, second);
    }

    @Test
    public void testReportProblemAddsProblemWithCorrectMessage() {
        RuntimeException ex = new RuntimeException("boom");
        context.reportProblem(ex);
        List<Problem> problems = context.getProblems();
        assertEquals(1, problems.size());
        assertThat(problems.get(0).getMessage(), containsString("java.lang.RuntimeException: boom"));
    }

    @Test
    public void testFilterPropertiesInRootsMatchesCorrectly() {
        List<String> all = Arrays.asList("app.name", "app.version", "db.url", "app");

        // case 1: non‑empty roots, normal filtering
        Set<String> roots = new HashSet<>(Arrays.asList("app"));
        Iterable<String> filtered = invokeFilterPropertiesInRoots(all, roots);
        List<String> filteredList = toList(filtered);
        assertThat(filteredList, containsInAnyOrder("app.name", "app.version", "app"));

        // case 2: empty roots – should return the original iterable unchanged
        filtered = invokeFilterPropertiesInRoots(all, Collections.emptySet());
        filteredList = toList(filtered);
        assertEquals(all, filteredList);
    }

    @Test
    public void testIsPropertyInRootVariousScenarios() {
        // exact match
        assertTrue(invokeIsPropertyInRoot("my.root", "my.root"));

        // dot separator
        assertTrue(invokeIsPropertyInRoot("my.root.foo", "my.root"));

        // array/list separator
        assertTrue(invokeIsPropertyInRoot("my.root[0].value", "my.root"));

        // property shorter than root – false
        assertFalse(invokeIsPropertyInRoot("my", "my.root"));

        // separator char not '.' or '[' – false
        assertFalse(invokeIsPropertyInRoot("my.root-foo", "my.root"));
    }

    @Test
    public void testIndexOfDashesTypicalAndEdgeCases() throws Exception {
        // Helper to call the private static method
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);

        // case: mapped contains '-', env contains '.' – dash should be replaced
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) m.invoke(null, "foo-bar", "foo.bar");
        assertNotNull(result);
        assertEquals(Collections.singletonList(3), result);

        // case: no dash in mapped – should return null
        result = (List<Integer>) m.invoke(null, "foobar", "foobar");
        assertNull(result);

        // case: mapped longer than env – null
        result = (List<Integer>) m.invoke(null, "longer.mapping", "short");
        assertNull(result);

        // case: wildcard '*' handling – should return null (no dash positions)
        result = (List<Integer>) m.invoke(null, "foo.*.baz", "foo.bar.baz");
        assertNull(result);
    }

    @Test
    public void testObjectCreatorValueExtraction() {
        // Build a context that can resolve a simple string value
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // Create an ObjectCreator for path "my.prop"
        ConfigMappingContext.ObjectCreator<String> creator = ctx.constructObject("my.prop");
        creator.value(String.class, EchoStringConverter.class);
        String result = creator.get();

        // The TestSmallRyeConfig returns the property name as the value
        assertEquals("my.prop", result);
    }

    /* --------------------------------------------------------------------- *
     *  Private helper methods to invoke package‑private / private members
     * --------------------------------------------------------------------- */

    @SuppressWarnings("unchecked")
    private static Iterable<String> invokeFilterPropertiesInRoots(Iterable<String> properties, Set<String> roots) {
        try {
            Method m = ConfigMappingContext.class.getDeclaredMethod(
                    "filterPropertiesInRoots", Iterable.class, Set.class);
            m.setAccessible(true);
            return (Iterable<String>) m.invoke(null, properties, roots);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static boolean invokeIsPropertyInRoot(String property, String root) {
        try {
            Method m = ConfigMappingContext.class.getDeclaredMethod(
                    "isPropertyInRoot", String.class, String.class);
            m.setAccessible(true);
            return (Boolean) m.invoke(null, property, root);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static List<String> toList(Iterable<String> iterable) {
        List<String> list = new ArrayList<>();
        for (String s : iterable) {
            list.add(s);
        }
        return list;
    }
}
