package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;

/**
 * Unit tests for {@link SmallRyeConfig}. The tests create a {@link SmallRyeConfig}
 * instance with a minimal set of {@link ConfigSource} objects so that the behaviour
 * of the public API can be verified without relying on the default configuration
 * sources shipped with SmallRye Config.
 *
 * The test class lives in the same package as {@link SmallRyeConfig} to be able
 * to call the package‑private constructor.
 */
public class SmallRyeConfigTest {

    /**
     * Very small {@link ConfigSource} implementation that simply returns the
     * values from a supplied {@link Map}.
     */
    static class DummyConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        DummyConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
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

    /**
     * Build a {@link SmallRyeConfig} with a single {@link DummyConfigSource}
     * containing the supplied properties. All default/discovered sources and
     * interceptors are disabled so that the configuration is completely
     * deterministic.
     */
    private SmallRyeConfig buildConfig(Map<String, String> properties) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false);

        DummyConfigSource source = new DummyConfigSource("test-source", 100, properties);
        builder.withSources(source);

        // The constructor of SmallRyeConfig is package‑private; we are in the same package.
        return new SmallRyeConfig(builder);
    }

    @Test
    public void testGetValueSimpleType() {
        Map<String, String> props = Map.of("my.int", "42");
        SmallRyeConfig config = buildConfig(props);

        int value = config.getValue("my.int", int.class);
        assertEquals(42, value);
    }

    @Test
    public void testGetValueArrayAndIndexedProperties() {
        Map<String, String> props = Map.of(
                "my.arr[0]", "a",
                "my.arr[1]", "b",
                "my.arr[2]", "c"
        );
        SmallRyeConfig config = buildConfig(props);

        String[] array = config.getValue("my.arr", String[].class);
        assertArrayEquals(new String[] { "a", "b", "c" }, array);
    }

    @Test
    public void testGetValuesListFromCommaSeparated() {
        Map<String, String> props = Map.of("numbers", "1,2,3,4");
        SmallRyeConfig config = buildConfig(props);

        List<Integer> list = config.getValues("numbers", Integer.class);
        assertThat(list, contains(1, 2, 3, 4));
    }

    @Test
    public void testGetValuesListFromIndexedProperties() {
        Map<String, String> props = Map.of(
                "my.list[0]", "x",
                "my.list[1]", "y",
                "my.list[2]", "z"
        );
        SmallRyeConfig config = buildConfig(props);

        List<String> list = config.getValues("my.list", String.class);
        assertThat(list, contains("x", "y", "z"));
    }

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        Map<String, String> props = Map.of(
                "my.list[0]", "zero",
                "my.list[2]", "two",
                "my.list[1]", "one"
        );
        SmallRyeConfig config = buildConfig(props);

        List<String> indexed = config.getIndexedProperties("my.list");
        assertThat(indexed, contains("my.list[0]", "my.list[1]", "my.list[2]"));

        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.list");
        assertThat(indexes, contains(0, 1, 2));
    }

    @Test
    public void testGetValuesMapSimple() {
        Map<String, String> props = Map.of(
                "my.map.key1", "10",
                "my.map.key2", "20",
                "my.map.key3", "30"
        );
        SmallRyeConfig config = buildConfig(props);

        Map<String, Integer> map = config.getValues("my.map", String.class, Integer.class);
        assertEquals(3, map.size());
        assertEquals(Integer.valueOf(10), map.get("key1"));
        assertEquals(Integer.valueOf(20), map.get("key2"));
        assertEquals(Integer.valueOf(30), map.get("key3"));
    }

    @Test
    public void testGetMapKeys() {
        Map<String, String> props = Map.of(
                "parent.child1", "v1",
                "parent.child2", "v2",
                "other.prop", "x"
        );
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> keys = config.getMapKeys("parent");
        assertThat(keys.keySet(), containsInAnyOrder("child1", "child2"));
        assertEquals("parent.child1", keys.get("child1"));
        assertEquals("parent.child2", keys.get("child2"));
    }

    @Test
    public void testGetOptionalValuePresentAndMissing() {
        Map<String, String> props = Map.of("present", "true");
        SmallRyeConfig config = buildConfig(props);

        Optional<Boolean> present = config.getOptionalValue("present", Boolean.class);
        assertTrue(present.isPresent());
        assertTrue(present.get());

        Optional<Integer> missing = config.getOptionalValue("missing", Integer.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testGetOptionalValuesList() {
        Map<String, String> props = Map.of("list", "a,b,c");
        SmallRyeConfig config = buildConfig(props);

        Optional<List<String>> opt = config.getOptionalValues("list", String.class);
        assertTrue(opt.isPresent());
        assertThat(opt.get(), contains("a", "b", "c"));
    }

    @Test
    public void testGetOptionalValuesIndexed() {
        Map<String, String> props = Map.of(
                "my.list[0]", "one",
                "my.list[1]", "two"
        );
        SmallRyeConfig config = buildConfig(props);

        Optional<List<String>> opt = config.getOptionalValues("my.list", String.class);
        assertTrue(opt.isPresent());
        assertThat(opt.get(), contains("one", "two"));
    }

    @Test
    public void testGetRawValueAndConfigValue() {
        Map<String, String> props = Map.of("raw.prop", "rawValue");
        SmallRyeConfig config = buildConfig(props);

        String raw = config.getRawValue("raw.prop");
        assertEquals("rawValue", raw);

        ConfigValue cv = config.getConfigValue("raw.prop");
        assertEquals("raw.prop", cv.getName());
        assertEquals("rawValue", cv.getValue());
    }

    @Test
    public void testConvertUtilityMethod() {
        Map<String, String> props = Map.of();
        SmallRyeConfig config = buildConfig(props);

        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);

        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testIsPropertyPresent() {
        Map<String, String> props = Map.of(
                "present.prop", "value",
                "empty.prop", ""
        );
        SmallRyeConfig config = buildConfig(props);

        assertTrue(config.isPropertyPresent("present.prop"));
        assertFalse(config.isPropertyPresent("empty.prop"));
        assertFalse(config.isPropertyPresent("nonexistent"));
    }

    @Test
    public void testGetConfigSourcesAndGetConfigSourceByName() {
        Map<String, String> props = Map.of("a", "1");
        SmallRyeConfig config = buildConfig(props);

        Iterable<ConfigSource> sources = config.getConfigSources();
        List<ConfigSource> list = new ArrayList<>();
        sources.forEach(list::add);
        assertEquals(1, list.size());
        assertEquals("test-source", list.get(0).getName());

        Optional<ConfigSource> opt = config.getConfigSource("test-source");
        assertTrue(opt.isPresent());
        assertEquals("test-source", opt.get().getName());

        assertFalse(config.getConfigSource("unknown").isPresent());
    }

    @Test
    public void testGetPropertyNamesAndLatestPropertyNames() {
        Map<String, String> props = Map.of(
                "prop.one", "1",
                "prop.two", "2"
        );
        SmallRyeConfig config = buildConfig(props);

        // The cached names should contain the two properties
        Iterable<String> cached = config.getPropertyNames();
        Set<String> cachedSet = new HashSet<>();
        cached.forEach(cachedSet::add);
        assertThat(cachedSet, containsInAnyOrder("prop.one", "prop.two"));

        // The latest view should be identical in this simple scenario
        Iterable<String> latest = config.getLatestPropertyNames();
        Set<String> latestSet = new HashSet<>();
        latest.forEach(latestSet::add);
        assertEquals(cachedSet, latestSet);
    }

    @Test
    public void testGetProfilesEmptyAndWithOneProfile() {
        // No profile set
        SmallRyeConfig configNoProfile = buildConfig(Map.of());
        assertTrue(configNoProfile.getProfiles().isEmpty());

        // Builder with a profile
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false)
                .withProfile("test");
        builder.withSources(new DummyConfigSource("src", 100, Map.of()));
        SmallRyeConfig configWithProfile = new SmallRyeConfig(builder);
        assertEquals(List.of("test"), configWithProfile.getProfiles());
    }

    @Test
    public void testUnwrapConfig() {
        SmallRyeConfig config = buildConfig(Map.of());
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRequireConverterMissing() {
        SmallRyeConfig config = buildConfig(Map.of());
        // There is no built‑in converter for java.time.LocalDate in this minimal setup
        config.requireConverter(java.time.LocalDate.class);
    }

    @Test
    public void testGetConverterOptional() {
        SmallRyeConfig config = buildConfig(Map.of());

        Optional<Converter<Integer>> opt = config.getConverter(Integer.class);
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(7), opt.get().convert("7"));
    }

    @Test
    public void testGetValueMissingPropertyThrows() {
        SmallRyeConfig config = buildConfig(Map.of());

        try {
            config.getValue("missing", String.class);
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            assertThat(e.getMessage(), containsString("missing"));
        }
    }

    @Test
    public void testGetValueEmptyStringThrows() {
        Map<String, String> props = Map.of("empty", "");
        SmallRyeConfig config = buildConfig(props);

        try {
            config.getValue("empty", String.class);
            fail("Expected NoSuchElementException for empty string");
        } catch (NoSuchElementException e) {
            assertThat(e.getMessage(), containsString("empty"));
        }
    }

    @Test
    public void testGetValueInvalidConversionThrows() {
        Map<String, String> props = Map.of("bad", "notANumber");
        SmallRyeConfig config = buildConfig(props);

        try {
            config.getValue("bad", Integer.class);
            fail("Expected IllegalArgumentException for conversion failure");
        } catch (IllegalArgumentException e) {
            // The message is built by ConfigMessages.msg.converterException(...)
            assertThat(e.getMessage(), containsString("bad"));
            assertThat(e.getMessage(), containsString("notANumber"));
        }
    }
}
