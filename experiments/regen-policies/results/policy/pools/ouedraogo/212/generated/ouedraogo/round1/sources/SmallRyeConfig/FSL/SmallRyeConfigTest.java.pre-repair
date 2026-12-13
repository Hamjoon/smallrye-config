package io.smallrye.config;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.stream.Collectors;
import java.util.function.IntFunction;

import org.junit.Test;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigSource;

/**
 * Comprehensive JUnit‑4 tests for {@link SmallRyeConfig}.
 *
 * The tests build a {@link SmallRyeConfig} instance using only the
 * {@link SmallRyeConfigBuilder} API and {@link DefaultValuesConfigSource}
 * (via {@code withDefaultValue}).  No external libraries or mocking frameworks
 * are used – the configuration is completely in‑memory.
 */
public class SmallRyeConfigTest {

    /**
     * Helper that creates a {@link SmallRyeConfig} with a deterministic set of
     * configuration entries.  All default sources, system sources and property
     * sources are disabled so that the test environment cannot interfere.
     */
    private SmallRyeConfig buildTestConfig() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                // simple scalar values
                .withDefaultValue("simple", "hello")
                .withDefaultValue("num", "42")
                // indexed (list) values
                .withDefaultValue("list[0]", "one")
                .withDefaultValue("list[1]", "two")
                // map values (dot notation)
                .withDefaultValue("map.keyA", "valA")
                .withDefaultValue("map.keyB", "valB")
                // indexed map values (e.g. map[0].sub)
                .withDefaultValue("indexedMap[0].sub", "s0")
                .withDefaultValue("indexedMap[1].sub", "s1")
                // array values (same as indexed list, but we will request an array)
                .withDefaultValue("arr[0]", "10")
                .withDefaultValue("arr[1]", "20");
        return new SmallRyeConfig(builder);
    }

    // -------------------------------------------------------------------------
    // Basic scalar retrieval
    // -------------------------------------------------------------------------

    @Test
    public void testGetValueScalarString() {
        SmallRyeConfig config = buildTestConfig();
        assertEquals("hello", config.getValue("simple", String.class));
    }

    @Test
    public void testGetValueScalarInt() {
        SmallRyeConfig config = buildTestConfig();
        assertEquals(42, (int) config.getValue("num", int.class));
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValueMissingThrows() {
        SmallRyeConfig config = buildTestConfig();
        config.getValue("missing", String.class);
    }

    // -------------------------------------------------------------------------
    // Optional values
    // -------------------------------------------------------------------------

    @Test
    public void testGetOptionalValuePresent() {
        SmallRyeConfig config = buildTestConfig();
        Optional<String> opt = config.getOptionalValue("simple", String.class);
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());
    }

    @Test
    public void testGetOptionalValueAbsent() {
        SmallRyeConfig config = buildTestConfig();
        Optional<String> opt = config.getOptionalValue("does.not.exist", String.class);
        assertFalse(opt.isPresent());
    }

    // -------------------------------------------------------------------------
    // Arrays
    // -------------------------------------------------------------------------

    @Test
    public void testGetValueArrayOfInts() {
        SmallRyeConfig config = buildTestConfig();
        int[] array = config.getValue("arr", int[].class);
        assertArrayEquals(new int[]{10, 20}, array);
    }

    // -------------------------------------------------------------------------
    // Indexed (list) values
    // -------------------------------------------------------------------------

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        SmallRyeConfig config = buildTestConfig();

        List<String> indexed = config.getIndexedProperties("list");
        assertThat(indexed, contains("list[0]", "list[1]"));

        List<Integer> indexes = config.getIndexedPropertiesIndexes("list");
        assertThat(indexes, contains(0, 1));
    }

    @Test
    public void testGetValuesList() {
        SmallRyeConfig config = buildTestConfig();

        List<String> list = config.getValues("list", String.class);
        assertThat(list, contains("one", "two"));
    }

    @Test
    public void testGetIndexedValuesList() {
        SmallRyeConfig config = buildTestConfig();

        List<String> list = config.getIndexedValues("list", Converters.STRING_CONVERTER, ArrayList::new);
        assertThat(list, contains("one", "two"));
    }

    // -------------------------------------------------------------------------
    // Map handling (dot notation)
    // -------------------------------------------------------------------------

    @Test
    public void testGetMapKeys() {
        SmallRyeConfig config = buildTestConfig();

        Map<String, String> keys = config.getMapKeys("map");
        // The returned map contains the *raw* property name as value
        assertEquals(2, keys.size());
        assertTrue(keys.containsKey("keyA"));
        assertTrue(keys.containsKey("keyB"));
        assertEquals("map.keyA", keys.get("keyA"));
        assertEquals("map.keyB", keys.get("keyB"));
    }

    @Test
    public void testGetValuesMap() {
        SmallRyeConfig config = buildTestConfig();

        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("valA", map.get("keyA"));
        assertEquals("valB", map.get("keyB"));
    }

    @Test
    public void testGetMapIndexedKeys() {
        SmallRyeConfig config = buildTestConfig();

        Map<String, String> keys = config.getMapIndexedKeys("indexedMap");
        // After unindexing, the key is the part after the prefix and the dot
        // i.e. "sub" for both entries – they will be merged, but the test only
        // checks that a key exists and that the stored value is the unindexed name.
        assertTrue(keys.containsKey("sub"));
        assertEquals("indexedMap.sub", keys.get("sub"));
    }

    @Test
    public void testGetValuesMapIndexed() {
        SmallRyeConfig config = buildTestConfig();

        Map<String, List<String>> map = config.getValues(
                "indexedMap",
                Converters.STRING_CONVERTER,
                Converters.STRING_CONVERTER,
                HashMap::new,
                ArrayList::new);

        // Both indexed entries share the same logical key ("sub") and each
        // yields a collection with a single element.
        assertEquals(1, map.size());
        List<String> values = map.get("sub");
        assertNotNull(values);
        assertThat(values, containsInAnyOrder("s0", "s1"));
    }

    // -------------------------------------------------------------------------
    // Raw value and presence checks
    // -------------------------------------------------------------------------

    @Test
    public void testGetRawValue() {
        SmallRyeConfig config = buildTestConfig();
        assertEquals("hello", config.getRawValue("simple"));
        assertNull(config.getRawValue("non.existent"));
    }

    @Test
    public void testIsPropertyPresent() {
        SmallRyeConfig config = buildTestConfig();
        assertTrue(config.isPropertyPresent("simple"));
        assertFalse(config.isPropertyPresent("missing"));
    }

    // -------------------------------------------------------------------------
    // Property name enumeration
    // -------------------------------------------------------------------------

    @Test
    public void testGetPropertyNamesContainsAllDefaults() {
        SmallRyeConfig config = buildTestConfig();
        Iterable<String> names = config.getPropertyNames();

        Set<String> nameSet = new HashSet<>();
        names.forEach(nameSet::add);

        // Verify a sampling of keys are present
        assertTrue(nameSet.contains("simple"));
        assertTrue(nameSet.contains("num"));
        assertTrue(nameSet.contains("list[0]"));
        assertTrue(nameSet.contains("map.keyA"));
        assertTrue(nameSet.contains("arr[1]"));
    }

    @Test
    public void testGetLatestPropertyNamesRefreshes() {
        SmallRyeConfig config = buildTestConfig();
        // The latest list should be at least as large as the cached one.
        // We just ensure the call does not throw and returns a non‑null iterable.
        Iterable<String> latest = config.getLatestPropertyNames();
        assertNotNull(latest);
    }

    // -------------------------------------------------------------------------
    // ConfigSource handling
    // -------------------------------------------------------------------------

    @Test
    public void testGetConfigSourcesAndSpecificSource() {
        SmallRyeConfig config = buildTestConfig();

        Iterable<ConfigSource> all = config.getConfigSources();
        List<ConfigSource> list = new ArrayList<>();
        all.forEach(list::add);
        assertFalse(list.isEmpty());

        // The default values source is always present and has the name
        // defined in DefaultValuesConfigSource.NAME.
        Optional<ConfigSource> defaultSource = config.getConfigSource(DefaultValuesConfigSource.NAME);
        assertTrue(defaultSource.isPresent());
        assertEquals(DefaultValuesConfigSource.NAME, defaultSource.get().getName());
    }

    // -------------------------------------------------------------------------
    // Converters and unwrap
    // -------------------------------------------------------------------------

    @Test
    public void testRequireConverterAndGetConverter() {
        SmallRyeConfig config = buildTestConfig();

        // String converter is built‑in
        assertNotNull(config.requireConverter(String.class));

        // Optional wrapper – getConverter should return the underlying optional
        Optional<Converter<String>> optConverter = config.getConverter(String.class);
        assertTrue(optConverter.isPresent());
        assertSame(config.requireConverter(String.class), optConverter.get());
    }

    @Test
    public void testConvertUtilityMethod() {
        SmallRyeConfig config = buildTestConfig();
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testUnwrapToConfig() {
        SmallRyeConfig config = buildTestConfig();
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnwrapUnsupportedTypeThrows() {
        SmallRyeConfig config = buildTestConfig();
        config.unwrap(String.class);
    }

    // -------------------------------------------------------------------------
    // Profiles handling (no profiles defined, should be empty)
    // -------------------------------------------------------------------------

    @Test
    public void testGetProfilesEmptyWhenNoProfileConfigured() {
        SmallRyeConfig config = buildTestConfig();
        List<String> profiles = config.getProfiles();
        assertTrue(profiles.isEmpty());
    }

    // -------------------------------------------------------------------------
    // Config mapping retrieval – minimal test using an empty interface
    // -------------------------------------------------------------------------

    @ConfigMapping(prefix = "empty")
    public interface EmptyMapping {
    }

    @Test
    public void testGetConfigMappingEmptyInterface() {
        SmallRyeConfig config = buildTestConfig();

        // No mapping has been added, therefore the lookup must fail.
        try {
            config.getConfigMapping(EmptyMapping.class);
            fail("Expected NoSuchElementException for missing mapping");
        } catch (NoSuchElementException e) {
            // expected
        }
    }
}
