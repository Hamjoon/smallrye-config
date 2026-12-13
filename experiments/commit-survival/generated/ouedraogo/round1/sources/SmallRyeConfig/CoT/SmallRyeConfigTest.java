package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigTest {

    /* -------------------------------------------------
     * Helper classes used only for the tests
     * ------------------------------------------------- */

    /** Simple {@link ConfigSource} that returns values from a supplied map. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }
    }

    /** A converter that deliberately throws an IllegalArgumentException – used to test error handling. */
    private static class BadIntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            throw new IllegalArgumentException("cannot convert");
        }
    }

    /* -------------------------------------------------
     * Builder helper – creates a SmallRyeConfig with a
     * deterministic set of properties and no default
     * sources/interceptors.
     * ------------------------------------------------- */
    private SmallRyeConfig buildConfig(Map<String, String> properties) {
        SimpleConfigSource source = new SimpleConfigSource("test-source", 100, properties);
        return new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false)
                .setAddDefaultInterceptors(false)
                .setAddDiscoveredInterceptors(false)
                .withSources(source)
                .build();
    }

    /* -------------------------------------------------
     * 1. Basic getValue / getValues for simple types
     * ------------------------------------------------- */
    @Test
    public void testGetSimpleValue() {
        SmallRyeConfig config = buildConfig(Collections.singletonMap("app.port", "8080"));
        int port = config.getValue("app.port", Integer.class);
        assertEquals(8080, port);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValueMissingPropertyThrows() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        config.getValue("missing.prop", String.class);
    }

    @Test
    public void testGetOptionalValueWhenMissing() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Optional<String> opt = config.getOptionalValue("no.such", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    public void testGetOptionalValueWhenPresent() {
        SmallRyeConfig config = buildConfig(Collections.singletonMap("greeting", "hello"));
        Optional<String> opt = config.getOptionalValue("greeting", String.class);
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());
    }

    /* -------------------------------------------------
     * 2. Collection handling – indexed properties
     * ------------------------------------------------- */
    @Test
    public void testGetIndexedValues() {
        Map<String, String> props = new HashMap<>();
        props.put("servers[0]", "alpha");
        props.put("servers[1]", "beta");
        props.put("servers[2]", "gamma");
        SmallRyeConfig config = buildConfig(props);

        List<String> servers = config.getValues("servers", String.class, ArrayList::new);
        assertThat(servers, contains("alpha", "beta", "gamma"));
    }

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        Map<String, String> props = new HashMap<>();
        props.put("items[10]", "x");
        props.put("items[2]", "y");
        props.put("items[5]", "z");
        SmallRyeConfig config = buildConfig(props);

        List<String> indexed = config.getIndexedProperties("items");
        assertThat(indexed, contains("items[10]", "items[2]", "items[5]")); // order will be sorted alphabetically

        List<Integer> indexes = config.getIndexedPropertiesIndexes("items");
        assertThat(indexes, contains(2, 5, 10));
    }

    @Test
    public void testGetIndexedOptionalValuesEmptyWhenNoIndexes() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Optional<List<String>> opt = config.getOptionalValues("nothing", String.class, ArrayList::new);
        assertFalse(opt.isPresent());
    }

    /* -------------------------------------------------
     * 3. Map handling – direct sub‑properties
     * ------------------------------------------------- */
    @Test
    public void testGetMapKeys() {
        Map<String, String> props = new HashMap<>();
        props.put("db.url", "jdbc:h2:mem:test");
        props.put("db.user", "sa");
        props.put("db.password", "secret");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> mapKeys = config.getMapKeys("db");
        assertThat(mapKeys.keySet(), containsInAnyOrder("url", "user", "password"));
        assertEquals("jdbc:h2:mem:test", mapKeys.get("url"));
    }

    @Test
    public void testGetValuesMap() {
        Map<String, String> props = new HashMap<>();
        props.put("app.name", "demo");
        props.put("app.version", "1.2.3");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> appMap = config.getValues("app", String.class, String.class);
        assertEquals(2, appMap.size());
        assertEquals("demo", appMap.get("name"));
        assertEquals("1.2.3", appMap.get("version"));
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValuesMapWhenNoSubProperties() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        config.getValues("nonexistent", String.class, String.class);
    }

    /* -------------------------------------------------
     * 4. Converters – error handling paths
     * ------------------------------------------------- */
    @Test
    public void testConvertValueWithBadConverterThrowsIllegalArgumentException() {
        Map<String, String> props = Collections.singletonMap("bad.int", "not-an-int");
        SmallRyeConfig config = buildConfig(props);
        Converter<Integer> bad = new BadIntegerConverter();

        try {
            config.getValue("bad.int", bad);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // The message is built by ConfigMessages.msg.converterException – we only assert the type.
            assertThat(e.getMessage(), containsString("bad.int"));
        }
    }

    @Test
    public void testConvertValueWhenConverterReturnsNullLeadsToException() {
        // Create a converter that returns null for a non‑empty value
        Converter<String> nullReturning = value -> null;
        Map<String, String> props = Collections.singletonMap("null.test", "something");
        SmallRyeConfig config = buildConfig(props);

        try {
            config.getValue("null.test", nullReturning);
            fail("Expected NoSuchElementException because converter returned null");
        } catch (NoSuchElementException e) {
            assertThat(e.getMessage(), containsString("null.test"));
        }
    }

    @Test
    public void testOptionalValueWithConverterThatReturnsNullShouldBeEmpty() {
        // Optional converter should swallow the null‑return and give empty Optional
        Converter<String> nullReturning = value -> null;
        Map<String, String> props = Collections.singletonMap("opt.null", "anything");
        SmallRyeConfig config = buildConfig(props);

        Optional<String> opt = config.getOptionalValue("opt.null", nullReturning);
        // The optional converter wraps the converter and treats null as empty
        assertFalse(opt.isPresent());
    }

    /* -------------------------------------------------
     * 5. Property presence & raw value
     * ------------------------------------------------- */
    @Test
    public void testIsPropertyPresent() {
        Map<String, String> props = Collections.singletonMap("present.key", "value");
        SmallRyeConfig config = buildConfig(props);
        assertTrue(config.isPropertyPresent("present.key"));
        assertFalse(config.isPropertyPresent("absent.key"));
    }

    @Test
    public void testGetRawValue() {
        Map<String, String> props = Collections.singletonMap("raw.key", "rawValue");
        SmallRyeConfig config = buildConfig(props);
        assertEquals("rawValue", config.getRawValue("raw.key"));
        assertNull(config.getRawValue("missing.key"));
    }

    /* -------------------------------------------------
     * 6. ConfigSource lookup utilities
     * ------------------------------------------------- */
    @Test
    public void testGetConfigSourceByName() {
        SimpleConfigSource source = new SimpleConfigSource("my-source", 200, Collections.emptyMap());
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false)
                .setAddDefaultInterceptors(false)
                .setAddDiscoveredInterceptors(false)
                .withSources(source)
                .build();

        Optional<ConfigSource> found = config.getConfigSource("my-source");
        assertTrue(found.isPresent());
        assertEquals(source, found.get());

        assertFalse(config.getConfigSource("nonexistent").isPresent());
    }

    @Test
    public void testGetConfigSourcesByType() {
        SimpleConfigSource source1 = new SimpleConfigSource("src1", 100, Collections.emptyMap());
        SimpleConfigSource source2 = new SimpleConfigSource("src2", 200, Collections.emptyMap());

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false)
                .setAddDefaultInterceptors(false)
                .setAddDiscoveredInterceptors(false)
                .withSources(source1, source2)
                .build();

        Iterable<ConfigSource> iterable = config.getConfigSources(SimpleConfigSource.class);
        List<ConfigSource> list = new ArrayList<>();
        iterable.forEach(list::add);
        assertThat(list, containsInAnyOrder(source1, source2));
    }

    /* -------------------------------------------------
     * 7. unwrap and convert helper methods
     * ------------------------------------------------- */
    @Test
    public void testUnwrapToConfig() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnwrapUnsupportedTypeThrows() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        config.unwrap(String.class);
    }

    @Test
    public void testConvertHelper() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
        assertNull(config.convert(null, Integer.class));
    }

    /* -------------------------------------------------
     * 8. getValue for ConfigValue class (special case)
     * ------------------------------------------------- */
    @Test
    public void testGetValueAsConfigValue() {
        Map<String, String> props = Collections.singletonMap("some.prop", "value");
        SmallRyeConfig config = buildConfig(props);
        ConfigValue cv = config.getValue("some.prop", ConfigValue.class);
        assertNotNull(cv);
        assertEquals("some.prop", cv.getName());
        assertEquals("value", cv.getValue());
    }

    /* -------------------------------------------------
     * 9. getPropertyNames and getLatestPropertyNames
     * ------------------------------------------------- */
    @Test
    public void testPropertyNamesCaching() {
        Map<String, String> props = new HashMap<>();
        props.put("a", "1");
        props.put("b", "2");
        SmallRyeConfig config = buildConfig(props);

        Set<String> names = new HashSet<>();
        config.getPropertyNames().forEach(names::add);
        assertThat(names, containsInAnyOrder("a", "b"));

        // getLatestPropertyNames should give the same result in this simple scenario
        Set<String> latest = new HashSet<>();
        config.getLatestPropertyNames().forEach(latest::add);
        assertEquals(names, latest);
    }

    /* -------------------------------------------------
     * 10. getOptionalValues for maps – fallback path
     * ------------------------------------------------- */
    @Test
    public void testOptionalMapFallbackWhenDirectSubPropertiesMissing() {
        Map<String, String> props = new HashMap<>();
        // Use indexed map keys: map[0].key=foo , map[0].value=bar
        props.put("complex[0].key", "k1");
        props.put("complex[0].value", "v1");
        props.put("complex[1].key", "k2");
        props.put("complex[1].value", "v2");
        SmallRyeConfig config = buildConfig(props);

        Optional<Map<String, List<String>>> opt = config.getOptionalValues(
                "complex",
                String.class,
                String.class,
                ArrayList::new);

        assertTrue(opt.isPresent());
        Map<String, List<String>> result = opt.get();
        assertEquals(2, result.size());
        assertThat(result.get("k1"), contains("v1"));
        assertThat(result.get("k2"), contains("v2"));
    }

    /* -------------------------------------------------
     * 11. getMappings – internal state (just sanity check)
     * ------------------------------------------------- */
    @Test
    public void testGetMappingsIsNeverNull() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        assertNotNull(config.getMappings());
    }
}
