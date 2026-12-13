package io.smallrye.config;
import io.smallrye.config.ConfigValidationException.Problem;


import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.function.*;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ConfigMappingContext}.
 */
public class ConfigMappingContextTest {

    /* ---------------------------------------------------------------------- */
    /* Helper classes used in the tests                                        */
    /* ---------------------------------------------------------------------- */

    /**
     * Simple {@link Converter} implementation that just returns the supplied
     * string value.
     */
    public static class DummyStringConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter with a private constructor – used to trigger
     * {@link IllegalAccessError}.
     */
    public static class PrivateConstructorConverter implements Converter<String> {
        private PrivateConstructorConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter whose no‑arg constructor throws a runtime exception – used to
     * trigger the {@link RuntimeException} path.
     */
    public static class ThrowingConverter implements Converter<String> {
        public ThrowingConverter() {
            throw new IllegalStateException("boom");
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter without a no‑arg constructor – used to trigger the
     * {@link NoSuchMethodError} path.
     */
    public static class NoDefaultConstructorConverter implements Converter<String> {
        public NoDefaultConstructorConverter(String ignored) {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Very small {@link ConfigSource} implementation that mimics the
     * {@code EnvConfigSource}. Only the methods used by {@code ConfigMappingContext}
     * are implemented.
     */
    public static class SimpleEnvConfigSource implements ConfigSource {
        private final Set<String> propertyNames = new HashSet<>();

        SimpleEnvConfigSource(String... names) {
            Collections.addAll(propertyNames, names);
        }

        Set<String> getPropertyNames() {
            return propertyNames;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.emptyMap();
        }

        @Override
        public String getValue(String propertyName) {
            return null;
        }

        @Override
        public String getName() {
            return EnvConfigSource.NAME;
        }

        @Override
        public int getOrdinal() {
            return 0;
        }
    }

    /**
     * Minimal {@link ConfigValue} implementation required by
     * {@code reportProblem} and {@code reportUnknown}.
     */
    public static class SimpleConfigValue implements ConfigValue {
        private final String sourceName;
        private final String location;

        SimpleConfigValue(String sourceName, String location) {
            this.sourceName = sourceName;
            this.location = location;
        }

        @Override
        public String getName() {
            return "";
        }

        @Override
        public String getValue() {
            return "";
        }

        @Override
        public String getRawValue() {
            return "";
        }

        @Override
        public String getSourceName() {
            return sourceName;
        }

        @Override
        public String getLocation() {
            return location;
        }

        @Override
        public boolean isSecret() {
            return false;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Factory methods for a mocked {@link SmallRyeConfig}                      */
    /* ---------------------------------------------------------------------- */

    private SmallRyeConfig mockConfig() {
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // Default behaviours
        Mockito.when(config.getConfigSources(Mockito.any()))
                .thenReturn(Collections.emptyList());
        Mockito.when(config.getConfigSources())
                .thenReturn(Collections.emptyList());
        Mockito.when(config.getPropertyNames())
                .thenReturn(Collections.emptyList());
        Mockito.when(config.getProfiles())
                .thenReturn(Collections.emptyList());

        // Simple converters
        Mockito.when(config.requireConverter(String.class))
                .thenReturn(new DummyStringConverter());

        return config;
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for the public API                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testApplyNamingStrategy_DefaultAndExplicit() {
        SmallRyeConfig config = mockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // default (null) should set KEBAB_CASE
        assertEquals(NamingStrategy.KEBAB_CASE, ctx.applyNamingStrategy(null));

        // explicit strategy should replace the default
        assertEquals(NamingStrategy.SNAKE_CASE,
                ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE));
    }

    @Test
    public void testApplyRootPathAndNameBuilder() {
        SmallRyeConfig config = mockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        String root = "my.root";
        assertEquals(root, ctx.applyRootPath(root));

        StringBuilder sb = ctx.applyNameBuilder(root);
        assertEquals(root, sb.toString());

        // Changing the builder should not affect the stored rootPath
        sb.append(".extra");
        assertEquals(root, ctx.applyRootPath(root));
    }

    @Test
    public void testReportProblemAddsProblem() {
        SmallRyeConfig config = mockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        RuntimeException ex = new RuntimeException("something went wrong");
        ctx.reportProblem(ex);

        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertThat(problems.get(0).getMessage(), containsString("something went wrong"));
    }

    @Test
    public void testGetConverterInstance_CachesInstances() {
        SmallRyeConfig config = mockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        Converter<String> first = ctx.getConverterInstance(DummyStringConverter.class);
        Converter<String> second = ctx.getConverterInstance(DummyStringConverter.class);

        assertSame(first, second);
    }

    @Test(expected = IllegalAccessError.class)
    public void testGetConverterInstance_PrivateConstructor() {
        SmallRyeConfig config = mockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        ctx.getConverterInstance(PrivateConstructorConverter.class);
    }

    @Test(expected = IllegalStateException.class)
    public void testGetConverterInstance_ConstructorThrowsRuntimeException() {
        SmallRyeConfig config = mockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // The constructor throws IllegalStateException; the context should re‑throw it.
        ctx.getConverterInstance(ThrowingConverter.class);
    }

    @Test(expected = NoSuchMethodError.class)
    public void testGetConverterInstance_NoDefaultConstructor() {
        SmallRyeConfig config = mockConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        ctx.getConverterInstance(NoDefaultConstructorConverter.class);
    }

    @Test
    public void testIndexOfDashesVariousScenarios() {
        // Simple dash conversion
        List<Integer> dashes = invokeIndexOfDashes("foo-bar", "foo.bar");
        assertEquals(Arrays.asList(3), dashes);

        // No dash required
        assertNull(invokeIndexOfDashes("foo.bar", "foo.bar"));

        // Mixed dash and dot, multiple dashes
        List<Integer> multi = invokeIndexOfDashes("a-b.c-d", "a.b.c.d");
        assertEquals(Arrays.asList(1, 5), multi);

        // Mismatch length -> null
        assertNull(invokeIndexOfDashes("longer", "short"));
    }

    @Test
    public void testFilterPropertiesInRootsAndIsPropertyInRoot() {
        Set<String> roots = new HashSet<>(Arrays.asList("app", "service"));
        List<String> allProps = Arrays.asList(
                "app.name",
                "app.name.detail",
                "service.port",
                "service",
                "unrelated.value");

        Iterable<String> filtered = invokeFilterPropertiesInRoots(allProps, roots);
        List<String> filteredList = new ArrayList<>();
        filtered.forEach(filteredList::add);

        assertThat(filteredList, containsInAnyOrder(
                "app.name",
                "app.name.detail",
                "service.port",
                "service"));
    }

    @Test
    public void testObjectCreatorValueAndOptionalValue() {
        // Prepare a mock config that returns a known value for a property
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Mockito.when(config.requireConverter(String.class))
                .thenReturn(new DummyStringConverter());
        Mockito.when(config.getValue("my.prop", DummyStringConverter.class))
                .thenReturn("hello");
        Mockito.when(config.getOptionalValue("my.prop", DummyStringConverter.class))
                .thenReturn(Optional.of("world"));
        Mockito.when(config.getPropertyNames())
                .thenReturn(Collections.singleton("my.prop"));

        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // Create an ObjectCreator for the path "my.prop"
        ConfigMappingContext.ObjectCreator<String> creator = ctx.constructObject("my.prop");
        creator.value(String.class, null);
        String value = creator.get();
        assertEquals("hello", value);

        // Reset and test optionalValue
        ConfigMappingContext.ObjectCreator<Optional<String>> optCreator = ctx.constructObject("my.prop");
        optCreator.optionalValue(String.class, null);
        Optional<String> opt = optCreator.get();
        assertTrue(opt.isPresent());
        assertEquals("world", opt.get());
    }

    @Test
    public void testObjectCreatorCollectionAndOptionalCollection() {
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        // Simulate indexed properties my.list[0] = "a", my.list[1] = "b"
        Mockito.when(config.getIndexedPropertiesIndexes("my.list"))
                .thenReturn(Arrays.asList(0, 1));
        Mockito.when(config.getValue("my.list[0]", DummyStringConverter.class))
                .thenReturn("a");
        Mockito.when(config.getValue("my.list[1]", DummyStringConverter.class))
                .thenReturn("b");
        Mockito.when(config.requireConverter(String.class))
                .thenReturn(new DummyStringConverter());
        Mockito.when(config.getPropertyNames())
                .thenReturn(Collections.emptyList());

        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // List collection
        ConfigMappingContext.ObjectCreator<List<String>> creator = ctx.constructObject("my.list");
        creator.collection(List.class);
        List<String> list = creator.get();
        assertEquals(Arrays.asList("a", "b"), list);

        // Optional collection (empty indexes -> Optional.empty)
        Mockito.when(config.getIndexedPropertiesIndexes("empty.list"))
                .thenReturn(Collections.emptyList());
        ConfigMappingContext.ObjectCreator<Optional<List<String>>> optCreator = ctx.constructObject("empty.list");
        optCreator.optionalCollection(List.class);
        Optional<List<String>> opt = optCreator.get();
        assertFalse(opt.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /* Reflection helpers for private static methods                           */
    /* ---------------------------------------------------------------------- */

    @SuppressWarnings("unchecked")
    private List<Integer> invokeIndexOfDashes(String mapped, String env) {
        try {
            java.lang.reflect.Method m = ConfigMappingContext.class
                    .getDeclaredMethod("indexOfDashes", String.class, String.class);
            m.setAccessible(true);
            return (List<Integer>) m.invoke(null, mapped, env);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private Iterable<String> invokeFilterPropertiesInRoots(Iterable<String> props, Set<String> roots) {
        try {
            java.lang.reflect.Method m = ConfigMappingContext.class
                    .getDeclaredMethod("filterPropertiesInRoots", Iterable.class, Set.class);
            m.setAccessible(true);
            return (Iterable<String>) m.invoke(null, props, roots);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
