package io.smallrye.config;

import io.smallrye.config.ConfigMappingContext.ObjectCreator;
import io.smallrye.config.ConfigMapping.NamingStrategy;
import io.smallrye.config.ConfigValidationException.Problem;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.*;

import static org.junit.Assert.*;

public class ConfigMappingContextTest {

    /* ----------------------------------------------------------------------
     * Simple stub implementations required for the tests
     * ---------------------------------------------------------------------- */

    /** Very small ConfigValue implementation – only the methods used by the tests are provided. */
    static class SimpleConfigValue implements ConfigValue {
        private final String sourceName;
        private final String location;

        SimpleConfigValue(String sourceName, String location) {
            this.sourceName = sourceName;
            this.location = location;
        }

        @Override public String getName() { return null; }
        @Override public String getValue() { return null; }
        @Override public String getSourceName() { return sourceName; }
        @Override public int getOrdinal() { return 0; }
        @Override public String getLocation() { return location; }
    }

    /** Minimal ConfigSource – only the name is needed for EnvConfigSource checks. */
    static class DummyConfigSource implements ConfigSource {
        private final String name;

        DummyConfigSource(String name) {
            this.name = name;
        }

        @Override public Map<String, String> getProperties() { return Collections.emptyMap(); }
        @Override public String getValue(String propertyName) { return null; }
        @Override public String getName() { return name; }
        @Override public int getOrdinal() { return 0; }
    }

    /** A very small Stub of SmallRyeConfig. */
    static class StubConfig extends SmallRyeConfig {
        final Map<String, String> values = new HashMap<>();
        final Set<String> propertyNames = new HashSet<>();
        final Map<String, SimpleConfigValue> configValues = new HashMap<>();
        final Map<String, List<Integer>> indexedIndexes = new HashMap<>();

        @Override public Iterable<String> getPropertyNames() {
            return propertyNames;
        }

        @Override public ConfigValue getConfigValue(String name) {
            return configValues.get(name);
        }

        @Override public <T> Converter<T> requireConverter(Class<T> type) {
            // a very simple identity converter for String, Integer, etc.
            return (Converter<T>) (value -> {
                if (type == String.class) {
                    return type.cast(value);
                }
                if (type == Integer.class) {
                    return type.cast(Integer.valueOf(value));
                }
                // fallback – just cast
                return type.cast(value);
            });
        }

        @Override public List<String> getIndexedProperties(String property) {
            // not used by the tests
            return Collections.emptyList();
        }

        @Override public List<Integer> getIndexedPropertiesIndexes(String property) {
            return indexedIndexes.getOrDefault(property, Collections.emptyList());
        }

        @Override public Map<String, String> getMapKeys(String name) {
            return Collections.emptyMap();
        }

        @Override public List<String> getProfiles() {
            return Collections.emptyList();
        }

        @Override public Iterable<ConfigSource> getConfigSources() {
            return Collections.emptyList();
        }

        @Override public Iterable<ConfigSource> getConfigSources(Class<?> type) {
            // No EnvConfigSource in the stub – matchPropertiesWithEnv will be a no‑op
            return Collections.emptyList();
        }
    }

    /* ----------------------------------------------------------------------
     * Helper to create a fresh context for each test
     * ---------------------------------------------------------------------- */
    private ConfigMappingContext newContext() {
        StubConfig config = new StubConfig();
        return new ConfigMappingContext(config, new HashMap<>());
    }

    /* ----------------------------------------------------------------------
     * Tests for public API (applyNamingStrategy, applyRootPath, applyNameBuilder)
     * ---------------------------------------------------------------------- */
    @Test
    public void testApplyNamingStrategyDefaultsAndOverride() {
        ConfigMappingContext ctx = newContext();

        // first call with null → default KEBAB_CASE
        NamingStrategy defaultStrategy = ctx.applyNamingStrategy(null);
        assertEquals(NamingStrategy.KEBAB_CASE, defaultStrategy);

        // override with a concrete strategy
        NamingStrategy snake = ctx.applyNamingStrategy(NamingStrategy.SNAKE_CASE);
        assertEquals(NamingStrategy.SNAKE_CASE, snake);
    }

    @Test
    public void testApplyRootPathAndNameBuilder() {
        ConfigMappingContext ctx = newContext();

        String root = "my.root.path";
        assertEquals(root, ctx.applyRootPath(root));

        // nameBuilder should contain exactly the root after applyNameBuilder
        StringBuilder sb = ctx.applyNameBuilder(root);
        assertEquals(root, sb.toString());
        assertSame(sb, ctx.getNameBuilder());
    }

    /* ----------------------------------------------------------------------
     * Tests for private static indexOfDashes (via reflection)
     * ---------------------------------------------------------------------- */
    @Test
    public void testIndexOfDashes_NoDashNeeded() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        // identical strings – no dash conversion required → null
        Object result = m.invoke(null, "foo.bar-baz", "foo.bar-baz");
        assertNull(result);
    }

    @Test
    public void testIndexOfDashes_DashRequired() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        // mapped uses dash, env uses dot → dash must be inserted at dot position (index 7)
        @SuppressWarnings("unchecked")
        List<Integer> indexes = (List<Integer>) m.invoke(null,
                "foo.bar-baz",          // mappedProperty
                "foo.bar.baz");         // envProperty
        assertNotNull(indexes);
        assertEquals(Collections.singletonList(7), indexes);
    }

    @Test
    public void testIndexOfDashes_MappedLongerThanEnv() throws Exception {
        Method m = ConfigMappingContext.class.getDeclaredMethod("indexOfDashes", String.class, String.class);
        m.setAccessible(true);
        // mapped longer → null
        Object result = m.invoke(null, "very.long.mapped.property", "short");
        assertNull(result);
    }

    /* ----------------------------------------------------------------------
     * Test problem reporting
     * ---------------------------------------------------------------------- */
    @Test
    public void testReportProblemAddsProblem() {
        ConfigMappingContext ctx = newContext();
        RuntimeException ex = new IllegalArgumentException("boom");
        ctx.reportProblem(ex);
        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("boom"));
    }

    /* ----------------------------------------------------------------------
     * Test reportUnknown – a property that does not belong to any root should become a problem
     * ---------------------------------------------------------------------- */
    @Test
    public void testReportUnknownAddsProblemForUnmappedProperty() {
        // Prepare a stub config with a single property that is NOT an Env source
        StubConfig config = new StubConfig();
        config.propertyNames.add("some.unmapped");
        config.configValues.put("some.unmapped",
                new SimpleConfigValue("mySource", "myLocation"));

        ConfigMappingContext ctx = new ConfigMappingContext(config, new HashMap<>());

        // No ignored paths, no used properties – the property should be reported
        ctx.reportUnknown(Collections.emptyList());

        List<Problem> problems = ctx.getProblems();
        assertEquals(1, problems.size());
        assertTrue(problems.get(0).getMessage().contains("some.unmapped"));
    }

    /* ----------------------------------------------------------------------
     * Tests for ObjectCreator – value, collection and optionalCollection
     * ---------------------------------------------------------------------- */
    @Test
    public void testObjectCreatorValueRetrievesString() {
        StubConfig config = new StubConfig();
        config.propertyNames.add("my.prop");
        config.values.put("my.prop", "hello");
        // Simple ConfigValue – source name is irrelevant for value()
        config.configValues.put("my.prop", new SimpleConfigValue("source", "loc"));

        ConfigMappingContext ctx = new ConfigMappingContext(config, new HashMap<>());
        ObjectCreator<String> creator = ctx.constructObject("my.prop")
                .value(String.class, null);

        String result = creator.get();
        assertEquals("hello", result);
        // usedProperties should now contain the property name
        assertTrue(ctx.getRootsMap().isEmpty()); // just a sanity check that roots map is still empty
        assertTrue(ctx.usedProperties.contains("my.prop"));
    }

    @Test
    public void testObjectCreatorCollectionCollectsValues() {
        StubConfig config = new StubConfig();
        config.propertyNames.add("list.prop");
        // Simulate indexed properties 0 and 1
        config.indexedIndexes.put("list.prop", Arrays.asList(0, 1));
        config.values.put("list.prop[0]", "a");
        config.values.put("list.prop[1]", "b");
        config.configValues.put("list.prop[0]", new SimpleConfigValue("src", "loc"));
        config.configValues.put("list.prop[1]", new SimpleConfigValue("src", "loc"));

        ConfigMappingContext ctx = new ConfigMappingContext(config, new HashMap<>());

        ObjectCreator<List<String>> creator = ctx.constructObject("list.prop")
                .collection(List.class);

        List<String> list = creator.get();
        assertNotNull(list);
        assertEquals(2, list.size());
        assertTrue(list.containsAll(Arrays.asList("a", "b")));
    }

    @Test
    public void testObjectCreatorOptionalCollectionEmpty() {
        StubConfig config = new StubConfig();
        // No indexed entries for "empty.prop"
        config.propertyNames.add("empty.prop");
        config.indexedIndexes.put("empty.prop", Collections.emptyList());

        ConfigMappingContext ctx = new ConfigMappingContext(config, new HashMap<>());

        ObjectCreator<Optional<List<String>>> creator = ctx.constructObject("empty.prop")
                .optionalCollection(List.class);

        Optional<List<String>> optional = creator.get();
        assertNotNull(optional);
        assertFalse(optional.isPresent());
    }
}
