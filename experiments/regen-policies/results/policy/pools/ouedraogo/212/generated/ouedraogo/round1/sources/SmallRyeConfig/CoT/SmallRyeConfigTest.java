package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigTest {

    /* ----------------------------------------------------------------------
     * Helper to build a SmallRyeConfig with the supplied default values.
     * ---------------------------------------------------------------------- */
    private SmallRyeConfig buildConfig(Map<String, String> defaults) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValues(defaults)
                // Disable all automatic sources / converters / interceptors – we only want the defaults we set.
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false);
        return builder.build();
    }

    /* ----------------------------------------------------------------------
     * Simple ConfigSource implementation used for a few tests.
     * ---------------------------------------------------------------------- */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> values;

        SimpleConfigSource(String name, int ordinal, Map<String, String> values) {
            this.name = name;
            this.ordinal = ordinal;
            this.values = new HashMap<>(values);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(values);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(values.keySet());
        }

        @Override
        public String getValue(String propertyName) {
            return values.get(propertyName);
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

    /* ----------------------------------------------------------------------
     * 1. Basic getValue / getOptionalValue tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValueAndOptionalValue() {
        Map<String, String> defaults = Map.of(
                "int.prop", "42",
                "str.prop", "hello"
        );
        SmallRyeConfig config = buildConfig(defaults);

        // getValue with Class
        Integer intValue = config.getValue("int.prop", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        // getOptionalValue – present
        Optional<String> optStr = config.getOptionalValue("str.prop", String.class);
        assertTrue(optStr.isPresent());
        assertEquals("hello", optStr.get());

        // getOptionalValue – missing
        Optional<String> missing = config.getOptionalValue("does.not.exist", String.class);
        assertFalse(missing.isPresent());
    }

    /* ----------------------------------------------------------------------
     * 2. Collection handling – indexed properties and comma‑separated fallback
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValuesCollection() {
        Map<String, String> defaults = Map.of(
                "list[0]", "alpha",
                "list[1]", "beta",
                "list[2]", "gamma"
        );
        SmallRyeConfig config = buildConfig(defaults);

        // getValues using the overload that takes a Class and a collection factory
        List<String> values = config.getValues("list", String.class, ArrayList::new);
        assertThat(values, contains("alpha", "beta", "gamma"));

        // getIndexedProperties should return the raw indexed property names
        List<String> indexedNames = config.getIndexedProperties("list");
        assertThat(indexedNames, contains("list[0]", "list[1]", "list[2]"));
    }

    /* ----------------------------------------------------------------------
     * 3. Map handling – direct sub‑properties
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetValuesMap() {
        Map<String, String> defaults = Map.of(
                "map.key1", "value1",
                "map.key2", "value2"
        );
        SmallRyeConfig config = buildConfig(defaults);

        // Map via Class converters
        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));

        // getMapKeys should give us the raw key strings and the full property name
        Map<String, String> mapKeys = config.getMapKeys("map");
        assertEquals(2, mapKeys.size());
        assertTrue(mapKeys.containsKey("key1"));
        assertTrue(mapKeys.containsKey("key2"));
        assertEquals("map.key1", mapKeys.get("key1"));
        assertEquals("map.key2", mapKeys.get("key2"));
    }

    /* ----------------------------------------------------------------------
     * 4. Property presence detection
     * ---------------------------------------------------------------------- */
    @Test
    public void testIsPropertyPresent() {
        Map<String, String> defaults = Map.of(
                "present.prop", "something",
                "empty.prop", ""
        );
        SmallRyeConfig config = buildConfig(defaults);

        assertTrue(config.isPropertyPresent("present.prop"));
        // Empty string does NOT count as “present” according to the Javadoc
        assertFalse(config.isPropertyPresent("empty.prop"));
        assertFalse(config.isPropertyPresent("missing.prop"));
    }

    /* ----------------------------------------------------------------------
     * 5. ConfigSource lookup by name
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetConfigSourceByName() {
        Map<String, String> sourceValues = Map.of(
                "foo", "bar"
        );
        SimpleConfigSource simple = new SimpleConfigSource("mySimpleSource", 200, sourceValues);

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(simple)
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false);

        SmallRyeConfig config = builder.build();

        Optional<ConfigSource> found = config.getConfigSource("mySimpleSource");
        assertTrue(found.isPresent());
        assertEquals("mySimpleSource", found.get().getName());

        Optional<ConfigSource> missing = config.getConfigSource("nonexistent");
        assertFalse(missing.isPresent());
    }

    /* ----------------------------------------------------------------------
     * 6. convertValue edge cases
     * ---------------------------------------------------------------------- */
    @Test
    public void testConvertValueNullValueThrowsNoSuchElementException() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        ConfigValue cv = ConfigValue.builder()
                .withName("missing.prop")
                .build(); // no value set – value == null

        try {
            config.convertValue(cv, Converters.INTEGER_CONVERTER);
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            assertThat(e.getMessage(), containsString("missing.prop"));
        }
    }

    @Test
    public void testConvertValueEmptyStringThrowsPropertyEmptyString() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        ConfigValue cv = ConfigValue.builder()
                .withName("empty.prop")
                .withValue("")
                .build();

        try {
            config.convertValue(cv, Converters.STRING_CONVERTER);
            fail("Expected NoSuchElementException for empty string");
        } catch (NoSuchElementException e) {
            // The message is produced by ConfigMessages.msg.propertyEmptyString(...)
            assertThat(e.getMessage(), containsString("empty.prop"));
        }
    }

    @Test
    public void testConvertValueInvalidConversionThrowsIllegalArgumentException() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        ConfigValue cv = ConfigValue.builder()
                .withName("bad.int")
                .withValue("not-an-int")
                .build();

        try {
            config.convertValue(cv, Converters.INTEGER_CONVERTER);
            fail("Expected IllegalArgumentException for bad conversion");
        } catch (IllegalArgumentException e) {
            // The message should contain the property name and the bad value
            assertThat(e.getMessage(), containsString("bad.int"));
            assertThat(e.getMessage(), containsString("not-an-int"));
        }
    }

    /* ----------------------------------------------------------------------
     * 7. getRawValue – direct access to the underlying string
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetRawValue() {
        Map<String, String> defaults = Map.of(
                "raw.prop", "rawValue"
        );
        SmallRyeConfig config = buildConfig(defaults);

        assertEquals("rawValue", config.getRawValue("raw.prop"));
        assertNull(config.getRawValue("does.not.exist"));
    }

    /* ----------------------------------------------------------------------
     * 8. getIndexedPropertiesIndexes – verify numeric indexes extraction
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetIndexedPropertiesIndexes() {
        Map<String, String> defaults = Map.of(
                "nums[0]", "zero",
                "nums[2]", "two",
                "nums[5]", "five"
        );
        SmallRyeConfig config = buildConfig(defaults);

        List<Integer> indexes = config.getIndexedPropertiesIndexes("nums");
        // The indexes should be sorted because they are stored in a TreeMap internally
        assertEquals(Arrays.asList(0, 2, 5), indexes);
    }

    /* ----------------------------------------------------------------------
     * 9. getProfiles – with no profiles configured the list should be empty
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetProfilesEmpty() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        List<String> profiles = config.getProfiles();
        assertTrue(profiles.isEmpty());
    }

    /* ----------------------------------------------------------------------
     * 10. unwrap – Config can be unwrapped to Config.class, other types throw
     * ---------------------------------------------------------------------- */
    @Test
    public void testUnwrap() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);

        try {
            config.unwrap(String.class);
            fail("Expected IllegalStateException for unsupported unwrap type");
        } catch (IllegalStateException e) {
            // Expected – message generated by ConfigMessages.msg.getTypeNotSupportedForUnwrapping(...)
            assertThat(e.getMessage(), containsString("String"));
        }
    }

    /* ----------------------------------------------------------------------
     * 11. getConfigMapping – basic happy‑path (no actual mapping classes are used
     *      in this test suite, we just verify that a missing mapping raises the
     *      expected exception).
     * ---------------------------------------------------------------------- */
    @Test
    public void testGetConfigMappingMissingMappingThrows() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // Use a dummy interface annotated with @ConfigMapping – we do not have the annotation
        // class available in the test classpath, so we simply request a random class.
        try {
            config.getConfigMapping(List.class);
            fail("Expected NoSuchElementException because no mapping exists");
        } catch (NoSuchElementException e) {
            assertThat(e.getMessage(), containsString("java.util.List"));
        }
    }
}
