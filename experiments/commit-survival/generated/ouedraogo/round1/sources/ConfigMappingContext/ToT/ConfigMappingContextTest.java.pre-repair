package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.junit.Before;
import org.mockito.Mockito;

import java.util.*;
import java.util.function.IntFunction;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    private SmallRyeConfig config;

    @Before
    public void setUp() {
        config = Mockito.mock(SmallRyeConfig.class);
        // Default stubs for methods used in many tests
        Mockito.when(config.getPropertyNames()).thenReturn(Collections.emptyList());
        Mockito.when(config.requireConverter(Mockito.any())).thenAnswer(inv -> {
            Class<?> type = inv.getArgument(0);
            // simple identity converter for String and Integer
            if (type == String.class) {
                return (Converter<String>) v -> v;
            }
            if (type == Integer.class) {
                return (Converter<Integer>) Integer::valueOf;
            }
            throw new IllegalArgumentException("No converter for " + type);
        });
    }

    /*** Dummy mapping interface used for root registration tests ***/
    public interface DummyRoot extends ConfigMappingObject {}

    /*** Simple Converter implementation used for getConverterInstance tests ***/
    public static class DummyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /*** Converter whose constructor throws a RuntimeException wrapped in InvocationTargetException ***/
    public static class ThrowingConstructorConverter implements Converter<String> {
        public ThrowingConstructorConverter() {
            throw new RuntimeException("constructor failure");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /*** Converter with no public no‑arg constructor (triggers NoSuchMethodError) ***/
    public static class NoPublicCtorConverter implements Converter<String> {
        private NoPublicCtorConverter() {}
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /*** Minimal ConfigValue stub used in reportUnknown ***/
    public static class SimpleConfigValue implements ConfigValue {
        private final String sourceName;
        private final String location;

        public SimpleConfigValue(String sourceName, String location) {
            this.sourceName = sourceName;
            this.location = location;
        }

        @Override public String getName() { return null; }
        @Override public String getValue() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public String getSourceName() { return sourceName; }
        @Override public String getSourceOrdinal() { return null; }
        @Override public ConfigSource getConfigSource() { return null; }
        @Override public String getLocation() { return location; }
    }

    /*** Test that the constructor correctly registers a root mapping ***/
    @Test
    public void testConstructorRegistersRoot() {
        Map<String, List<Class<?>>> roots = new HashMap<>();
        roots.put("my.root", Collections.singletonList(DummyRoot.class));
        Map<String, Map<String, Set<String>>> names = new HashMap<>();

        ConfigMappingContext ctx = new ConfigMappingContext(config, roots, names);
        Map<Class<?>, Map<String, ConfigMappingObject>> rootMap = ctx.getRootsMap();

        assertTrue(rootMap.containsKey(DummyRoot.class));
        assertTrue(rootMap.get(DummyRoot.class).containsKey("my.root"));
        // The stored object must be an instance of ConfigMappingObject (generated via ConfigMappingLoader)
        assertNotNull(rootMap.get(DummyRoot.class).get("my.root"));
    }

    /*** Test applyNamingStrategy defaulting and overriding behavior ***/
    @Test
    public void testApplyNamingStrategy() {
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());

        // Initially null, applying null should set default KEBAB_CASE
        NamingStrategy result = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, result);

        // Override with a different strategy
        NamingStrategy overridden = ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, overridden);
    }

    /*** Test successful retrieval of a converter instance ***/
    @Test
    public void testGetConverterInstanceSuccess() {
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());
        Converter<String> conv = ctx.getConverterInstance(DummyStringConverter.class);
        assertNotNull(conv);
        assertEquals("test", conv.convert("test"));
    }

    /*** Test getConverterInstance propagates constructor RuntimeException ***/
    @Test(expected = RuntimeException.class)
    public void testGetConverterInstanceConstructorException() {
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());
        // The constructor throws RuntimeException, which should be re‑thrown
        ctx.getConverterInstance(ThrowingConstructorConverter.class);
    }

    /*** Test getConverterInstance throws NoSuchMethodError when no public no‑arg ctor ***/
    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstanceNoPublicCtor() {
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());
        ctx.getConverterInstance(NoPublicCtorConverter.class);
    }

    /*** Test reportProblem records a Problem with the correct message ***/
    @Test
    public void testReportProblemAddsProblem() {
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());
        RuntimeException ex = new IllegalArgumentException("boom");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertEquals("java.lang.IllegalArgumentException: boom", problems.get(0).getMessage());
    }

    /*** Tests for the static helper filterPropertiesInRoots ***/
    @Test
    public void testFilterPropertiesInRootsVariousScenarios() {
        List<String> props = Arrays.asList("a", "a.b", "a.b.c", "x.y", "z");
        Set<String> emptyRoots = Collections.emptySet();
        assertThat(ConfigMappingContext.filterPropertiesInRoots(props, emptyRoots), is((Iterable<String>) props));

        Set<String> rootAll = new HashSet<>(Collections.singletonList(""));
        assertThat(ConfigMappingContext.filterPropertiesInRoots(props, rootAll), is((Iterable<String>) props));

        Set<String> specificRoot = new HashSet<>(Collections.singletonList("a"));
        Iterable<String> filtered = ConfigMappingContext.filterPropertiesInRoots(props, specificRoot);
        List<String> expected = Arrays.asList("a", "a.b", "a.b.c");
        assertEquals(expected, toList(filtered));
    }

    /*** Helper to materialise an Iterable into a List ***/
    private static <T> List<T> toList(Iterable<T> iterable) {
        List<T> list = new ArrayList<>();
        iterable.forEach(list::add);
        return list;
    }

    /*** Tests for the static helper isPropertyInRoot ***/
    @Test
    public void testIsPropertyInRootExactMatch() {
        assertTrue(ConfigMappingContext.isPropertyInRoot("foo", "foo"));
    }

    @Test
    public void testIsPropertyInRootWithDotSeparator() {
        assertTrue(ConfigMappingContext.isPropertyInRoot("foo.bar", "foo"));
    }

    @Test
    public void testIsPropertyInRootWithBracketSeparator() {
        assertTrue(ConfigMappingContext.isPropertyInRoot("list[0]", "list"));
    }

    @Test
    public void testIsPropertyInRootNegativeCases() {
        assertFalse(ConfigMappingContext.isPropertyInRoot("foo", "foobar"));
        assertFalse(ConfigMappingContext.isPropertyInRoot("fooXbar", "foo"));
        assertFalse(ConfigMappingContext.isPropertyInRoot("foo", "fo"));
    }

    /*** Test reportUnknown correctly identifies unknown properties ***/
    @Test
    public void testReportUnknownDetectsUnmappedProperties() {
        // Prepare config mock
        List<String> allProps = Arrays.asList("app.name", "app.port", "unused.prop", "env.SOME_VAR");
        Mockito.when(config.getPropertyNames()).thenReturn(allProps);
        Mockito.when(config.getConfigValue("app.name"))
                .thenReturn(new SimpleConfigValue("file", "location1"));
        Mockito.when(config.getConfigValue("app.port"))
                .thenReturn(new SimpleConfigValue("file", "location2"));
        Mockito.when(config.getConfigValue("unused.prop"))
                .thenReturn(new SimpleConfigValue("file", "location3"));
        // Simulate EnvConfigSource name to be filtered out
        Mockito.when(config.getConfigValue("env.SOME_VAR"))
                .thenReturn(new SimpleConfigValue("EnvConfigSource", "envLocation"));

        // roots map with a single root "app"
        Map<String, List<Class<?>>> roots = new HashMap<>();
        roots.put("app", Collections.singletonList(DummyRoot.class));
        Map<String, Map<String, Set<String>>> names = new HashMap<>();

        ConfigMappingContext ctx = new ConfigMappingContext(config, roots, names);
        // Mark "app.name" as used by the mapping process
        ctx.getStringBuilder(); // just to touch the context
        ctx.getStringBuilder().append("app.name"); // dummy usage, real usage would be via ObjectCreator
        // Simulate that "app.name" was used
        // (the usedProperties set is package‑private; we can access via reflection)
        try {
            java.lang.reflect.Field usedField = ConfigMappingContext.class.getDeclaredField("usedProperties");
            usedField.setAccessible(true);
            Set<String> used = (Set<String>) usedField.get(ctx);
            used.add("app.name");
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // ignored paths: "unused.prop" (exact) and "env.**" (recursive)
        List<String> ignored = Arrays.asList("unused.prop", "env.**");
        ctx.reportUnknown(ignored);

        List<Problem> problems = ctx.getProblems();
        // Only "app.port" should be reported as unknown (not used, not ignored)
        assertEquals(1, problems.size());
        assertThat(problems.get(0).getMessage(),
                containsString("propertyDoesNotMapToAnyRoot(app.port"));
    }

    /*** Test ObjectCreator value handling ***/
    @Test
    public void testObjectCreatorValue() {
        // stub config to return a specific value
        Mockito.when(config.getValue("my.prop", String.class)).thenReturn("hello");
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());

        ObjectCreator<String> creator = ctx.constructObject("my.prop");
        creator.value(String.class, null); // use default converter (requireConverter)
        String result = creator.get();
        assertEquals("hello", result);
    }

    /*** Test ObjectCreator collection handling ***/
    @Test
    public void testObjectCreatorCollection() {
        // Simulate indexed properties: my.list[0], my.list[1]
        Mockito.when(config.getIndexedPropertiesIndexes("my.list"))
                .thenReturn(Arrays.asList(0, 1));
        Mockito.when(config.getValue("my.list[0]", String.class)).thenReturn("first");
        Mockito.when(config.getValue("my.list[1]", String.class)).thenReturn("second");
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap(), Collections.emptyMap());

        ObjectCreator<List<String>> creator = ctx.constructObject("my.list");
        creator.collection(List.class);
        List<String> list = creator.get();
        assertEquals(Arrays.asList("first", "second"), list);
    }

    /*** Test MapWithDefault returns default for missing keys ***/
    @Test
    public void testMapWithDefaultBehavior() {
        MapWithDefault<String, Integer> map = new MapWithDefault<>(42);
        map.put("a", 1);
        assertEquals(Integer.valueOf(1), map.get("a"));
        assertEquals(Integer.valueOf(42), map.get("missing"));
    }
}
