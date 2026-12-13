package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMappingContext.MapWithDefault;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappingContextTest {

    /* ----------------------------------------------------------------------
     * Helper classes – very small stubs that mimic the behaviour we need.
     * ---------------------------------------------------------------------- */

    /** Minimal ConfigValue implementation used only for `reportUnknown`. */
    static class SimpleConfigValue implements ConfigValue {
        private final String sourceName;
        private final String location;

        SimpleConfigValue(String sourceName, String location) {
            this.sourceName = sourceName;
            this.location = location;
        }

        @Override public String getName() { return null; }
        @Override public String getValue() { return null; }
        @Override public String getRawValue() { return null; }
        @Override public String getSourceName() { return sourceName; }
        @Override public int getSourceOrdinal() { return 0; }
        @Override public ConfigSource getConfigSource() { return null; }
        @Override public String getLocation() { return location; }
    }

    /** Very small ConfigSource used only for the Env‑source handling inside the constructor. */
    static class EnvConfigSource implements ConfigSource {
        static final String NAME = "EnvConfigSource";

        private final Set<String> propertyNames = new HashSet<>();

        EnvConfigSource(Set<String> names) {
            propertyNames.addAll(names);
        }

        Set<String> getPropertyNames() {
            return propertyNames;
        }

        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
        @Override public String getValue(String s) { return null; }
        @Override public String getName() { return NAME; }
        @Override public int getOrdinal() { return 0; }
    }

    /** Simple String‑converter used by the tests. */
    public static class StringConverter implements Converter<String> {
        @Override public String convert(String value) { return value; }
    }

    /** Stub implementation of SmallRyeConfig that stores values in a map. */
    static class FakeSmallRyeConfig extends SmallRyeConfig {
        private final Map<String, String> values = new HashMap<>();
        private final Map<String, SimpleConfigValue> configValues = new HashMap<>();
        private final Set<ConfigSource> sources = new HashSet<>();

        FakeSmallRyeConfig addValue(String name, String value) {
            values.put(name, value);
            configValues.put(name, new SimpleConfigValue("mySource", "location:" + name));
            return this;
        }

        FakeSmallRyeConfig addEnvSource(Set<String> envNames) {
            sources.add(new EnvConfigSource(envNames));
            return this;
        }

        @Override
        public Iterable<String> getPropertyNames() {
            return values.keySet();
        }

        @Override
        public ConfigValue getConfigValue(String name) {
            return configValues.get(name);
        }

        @Override
        public <T> T getValue(String name, Converter<T> converter) {
            String raw = values.get(name);
            return raw == null ? null : converter.convert(raw);
        }

        @Override
        public <T> T getValue(String name, Class<T> propertyType) {
            // not used in the tests
            return null;
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Converter<T> converter) {
            return Optional.ofNullable(getValue(name, converter));
        }

        @Override
        public <T> Optional<T> getOptionalValue(String name, Class<T> aClass) {
            // not used
            return Optional.empty();
        }

        @Override
        public Iterable<ConfigSource> getConfigSources(Class<?> type) {
            if (type == EnvConfigSource.class) {
                return sources;
            }
            return Collections.emptyList();
        }

        @Override
        public List<String> getProfiles() {
            return Collections.emptyList();
        }

        @Override
        public List<Integer> getIndexedPropertiesIndexes(String property) {
            // Very simple implementation: look for "[n]" patterns.
            List<Integer> indexes = new ArrayList<>();
            int pos = property.indexOf('[');
            while (pos != -1) {
                int end = property.indexOf(']', pos);
                if (end != -1) {
                    try {
                        indexes.add(Integer.parseInt(property.substring(pos + 1, end)));
                    } catch (NumberFormatException ignored) { }
                    pos = property.indexOf('[', end);
                } else {
                    break;
                }
            }
            return indexes;
        }

        @Override
        public List<String> getIndexedProperties(String property) {
            // Not needed for the tests – return empty list.
            return Collections.emptyList();
        }

        @Override
        public Map<String, String> getMapKeys(String name) {
            // Not needed – return empty.
            return Collections.emptyMap();
        }

        @Override
        public Map<String, String> getMapIndexedKeys(String name) {
            return Collections.emptyMap();
        }

        @Override
        public <T> Converter<T> requireConverter(Class<T> asType) {
            // Only String is required in the tests.
            if (asType == String.class) {
                @SuppressWarnings("unchecked")
                Converter<T> c = (Converter<T>) new StringConverter();
                return c;
            }
            throw new IllegalArgumentException("Unsupported converter type");
        }
    }

    /** Minimal stub for ConfigMappingNames – the implementation is never inspected in the tests. */
    static class DummyConfigMappingNames extends ConfigMappingNames {
        private final Map<String, Map<PropertyName, List<PropertyName>>> dummy = new HashMap<>();

        DummyConfigMappingNames() { }

        @Override
        public Map<String, Map<PropertyName, List<PropertyName>>> getNames() {
            return dummy;
        }
    }

    /* ----------------------------------------------------------------------
     * Tests for the public API.
     * ---------------------------------------------------------------------- */

    @Test
    public void testApplyNamingStrategyAndRootPath() {
        FakeSmallRyeConfig config = new FakeSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // default naming strategy is KEBAB_CASE
        assertEquals(ConfigMapping.NamingStrategy.KEBAB_CASE, ctx.applyNamingStrategy(null));

        // set a different strategy
        ctx.applyNamingStrategy(ConfigMapping.NamingStrategy.SNAKE_CASE);
        assertEquals(ConfigMapping.NamingStrategy.SNAKE_CASE, ctx.applyNamingStrategy(null));

        // root path handling
        assertEquals("my.root", ctx.applyRootPath("my.root"));
        assertEquals("my.root", ctx.applyRootPath("ignored"));
        // nameBuilder reflects the last call to applyNameBuilder
        ctx.applyNameBuilder("my.root");
        assertEquals("my.root", ctx.getNameBuilder().toString());
    }

    @Test
    public void testConverterInstanceCaching() {
        FakeSmallRyeConfig config = new FakeSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // first call creates a new instance
        Converter<String> c1 = ctx.getConverterInstance(StringConverter.class);
        assertNotNull(c1);
        assertTrue(c1 instanceof StringConverter);

        // second call returns the cached instance
        Converter<String> c2 = ctx.getConverterInstance(StringConverter.class);
        assertSame(c1, c2);
    }

    @Test
    public void testReportAndRetrieveProblems() {
        FakeSmallRyeConfig config = new FakeSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        RuntimeException ex = new RuntimeException("boom");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertEquals("java.lang.RuntimeException: boom", problems.get(0).getMessage());
    }

    @Test
    public void testReportUnknownAddsProblemsForUnmatchedProperties() {
        FakeSmallRyeConfig config = new FakeSmallRyeConfig()
                .addValue("foo", "1")
                .addValue("bar", "2");
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // No properties have been marked as used, and we pass an empty ignored list.
        ctx.reportUnknown(Collections.emptyList());

        List<Problem> problems = ctx.getProblems();
        // Two problems – one for each property.
        assertThat(problems, hasSize(2));
        Set<String> messages = new HashSet<>();
        for (Problem p : problems) {
            messages.add(p.getMessage());
        }
        assertTrue(messages.stream().anyMatch(m -> m.contains("foo")));
        assertTrue(messages.stream().anyMatch(m -> m.contains("bar")));
    }

    @Test
    public void testObjectCreatorValueAndOptionalValue() {
        FakeSmallRyeConfig config = new FakeSmallRyeConfig()
                .addValue("my.prop", "hello")
                .addValue("opt.prop", "world");
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // Create an ObjectCreator for a root path – we will only use the value() method.
        ObjectCreator<String> creator = ctx.constructObject("my.prop")
                .value(String.class, StringConverter.class);

        // The root should be the value returned by the config.
        assertEquals("hello", creator.get());

        // Optional value test
        ObjectCreator<Optional<String>> optCreator = ctx.constructObject("opt.prop")
                .optionalValue(String.class, StringConverter.class);
        Optional<String> opt = optCreator.get();
        assertTrue(opt.isPresent());
        assertEquals("world", opt.get());
    }

    @Test
    public void testObjectCreatorCollectionAndOptionalCollection() {
        // Simulate indexed properties: my.list[0], my.list[1]
        FakeSmallRyeConfig config = new FakeSmallRyeConfig()
                .addValue("my.list[0]", "a")
                .addValue("my.list[1]", "b")
                .addValue("my.optlist[0]", "x");
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());

        // Collection
        ObjectCreator<List<String>> collCreator = ctx.constructObject("my.list")
                .collection(List.class);
        List<String> list = collCreator.get();
        assertThat(list, contains("a", "b"));

        // Optional collection – when indexes exist it should return a populated Optional
        ObjectCreator<Optional<List<String>>> optCollCreator = ctx.constructObject("my.optlist")
                .optionalCollection(List.class);
        Optional<List<String>> optList = optCollCreator.get();
        assertTrue(optList.isPresent());
        assertThat(optList.get(), contains("x"));
    }

    @Test
    public void testIndexOfDashesLogicViaReflection() throws Exception {
        Method method = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        method.setAccessible(true);

        // Simple match – no dash replacement needed
        assertNull(method.invoke(null, "foo.bar", "foo.bar"));

        // One dash to replace
        // mapped: "foo-bar.baz", env: "foo.bar.baz" -> dash at position 3
        @SuppressWarnings("unchecked")
        List<Integer> result = (List<Integer>) method.invoke(null, "foo-bar.baz", "foo.bar.baz");
        assertEquals(Collections.singletonList(3), result);
    }

    @Test
    public void testFilterPropertiesInRootsAndIsPropertyInRootViaReflection() throws Exception {
        Method filterMethod = ConfigMappingContext.class.getDeclaredMethod(
                "filterPropertiesInRoots", Iterable.class, Set.class);
        filterMethod.setAccessible(true);
        Method isInRootMethod = ConfigMappingContext.class.getDeclaredMethod(
                "isPropertyInRoot", String.class, String.class);
        isInRootMethod.setAccessible(true);

        List<String> allProps = Arrays.asList("a.b", "a.c", "x.y", "z");
        Set<String> roots = new HashSet<>(Arrays.asList("a", "x"));

        @SuppressWarnings("unchecked")
        Iterable<String> filtered = (Iterable<String>) filterMethod.invoke(null, allProps, roots);
        List<String> filteredList = new ArrayList<>();
        filtered.forEach(filteredList::add);
        assertThat(filteredList, containsInAnyOrder("a.b", "a.c", "x.y"));

        // isPropertyInRoot edge cases
        assertTrue((Boolean) isInRootMethod.invoke(null, "foo", "foo"));
        assertTrue((Boolean) isInRootMethod.invoke(null, "foo.bar", "foo"));
        assertFalse((Boolean) isInRootMethod.invoke(null, "foo", "foo.bar"));
        assertFalse((Boolean) isInRootMethod.invoke(null, "foo[0]", "foo"));
    }

    @Test
    public void testMapWithDefaultBehaviour() {
        MapWithDefault<String, Integer> map = new ConfigMappingContext.MapWithDefault<>("default");
        // No entry – returns default
        assertEquals("default", map.get("missing"));
        // Put a value – overrides default
        map.put("key", 42);
        assertEquals(Integer.valueOf(42), map.get("key"));
    }

    @Test
    public void testGetRootsMapIsEmptyWhenNoRootsProvided() {
        FakeSmallRyeConfig config = new FakeSmallRyeConfig();
        ConfigMappingContext ctx = new ConfigMappingContext(config, Collections.emptyMap());
        assertTrue(ctx.getRootsMap().isEmpty());
    }
}
