package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.io.Serializable;
import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigTest {

    /**
     * A minimal {@link ConfigSource} implementation used only for testing.
     */
    private static class SimpleConfigSource implements ConfigSource, Serializable {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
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
     * Helper to build a {@link SmallRyeConfig} instance with a single {@link SimpleConfigSource}
     * containing the supplied properties. All default/discovered sources and interceptors are
     * disabled so the test environment is deterministic.
     */
    private SmallRyeConfig buildConfig(Map<String, String> props) {
        SimpleConfigSource source = new SimpleConfigSource("test-source", 100, props);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false);
        return builder.build();
    }

    @Test
    public void testGetValueAndRawValue() {
        Map<String, String> props = new HashMap<>();
        props.put("app.port", "8080");
        SmallRyeConfig config = buildConfig(props);

        // getValue with explicit type
        Integer port = config.getValue("app.port", Integer.class);
        assertEquals(Integer.valueOf(8080), port);

        // raw value should be the original string
        assertEquals("8080", config.getRawValue("app.port"));
    }

    @Test
    public void testOptionalValuePresentAndAbsent() {
        Map<String, String> props = new HashMap<>();
        props.put("feature.enabled", "true");
        SmallRyeConfig config = buildConfig(props);

        Optional<Boolean> present = config.getOptionalValue("feature.enabled", Boolean.class);
        assertTrue(present.isPresent());
        assertTrue(present.get());

        Optional<String> absent = config.getOptionalValue("missing.prop", String.class);
        assertFalse(absent.isPresent());
    }

    @Test
    public void testIndexedPropertiesAndValues() {
        Map<String, String> props = new HashMap<>();
        props.put("servers[0]", "server-a");
        props.put("servers[1]", "server-b");
        props.put("servers[10]", "server-c");
        SmallRyeConfig config = buildConfig(props);

        List<String> indexed = config.getIndexedProperties("servers");
        assertThat(indexed, contains("servers[0]", "servers[1]", "servers[10]"));

        List<Integer> indexes = config.getIndexedPropertiesIndexes("servers");
        assertThat(indexes, contains(0, 1, 10));

        List<String> values = config.getValues("servers", String.class, ArrayList::new);
        assertThat(values, contains("server-a", "server-b", "server-c"));
    }

    @Test
    public void testMapKeysAndMapValues() {
        Map<String, String> props = new HashMap<>();
        props.put("db.username", "admin");
        props.put("db.password", "secret");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> mapKeys = config.getMapKeys("db");
        assertEquals(2, mapKeys.size());
        assertTrue(mapKeys.containsKey("username"));
        assertTrue(mapKeys.containsKey("password"));
        assertEquals("db.username", mapKeys.get("username"));
        assertEquals("db.password", mapKeys.get("password"));

        Map<String, String> map = config.getValues("db", String.class, String.class);
        assertEquals("admin", map.get("username"));
        assertEquals("secret", map.get("password"));
    }

    @Test
    public void testMapIndexedKeysAndValues() {
        Map<String, String> props = new HashMap<>();
        props.put("servers[0].host", "host0");
        props.put("servers[0].port", "9000");
        props.put("servers[1].host", "host1");
        props.put("servers[1].port", "9001");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> indexedKeys = config.getMapIndexedKeys("servers");
        // Keys are the unindexed prefix (e.g., "servers.host", "servers.port")
        assertThat(indexedKeys.keySet(), containsInAnyOrder("host", "port"));
        // Verify that the map of collections is built correctly
        Map<String, List<String>> map = config.getValues("servers", String.class, String.class,
                HashMap::new, ArrayList::new);
        assertEquals(Arrays.asList("host0", "host1"), map.get("host"));
        assertEquals(Arrays.asList("9000", "9001"), map.get("port"));
    }

    @Test
    public void testOptionalValuesCollectionAndIndexed() {
        Map<String, String> props = new HashMap<>();
        props.put("list[0]", "a");
        props.put("list[1]", "b");
        SmallRyeConfig config = buildConfig(props);

        Optional<List<String>> optValues = config.getOptionalValues("list", String.class, ArrayList::new);
        assertTrue(optValues.isPresent());
        assertThat(optValues.get(), contains("a", "b"));

        // Missing collection should return empty optional
        Optional<List<String>> missing = config.getOptionalValues("missing", String.class, ArrayList::new);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testOptionalMapValues() {
        Map<String, String> props = new HashMap<>();
        props.put("svc.timeout", "30");
        props.put("svc.retries", "3");
        SmallRyeConfig config = buildConfig(props);

        Optional<Map<String, Integer>> optMap = config.getOptionalValues("svc", String.class, Integer.class);
        assertTrue(optMap.isPresent());
        Map<String, Integer> map = optMap.get();
        assertEquals(Integer.valueOf(30), map.get("timeout"));
        assertEquals(Integer.valueOf(3), map.get("retries"));
    }

    @Test
    public void testIsPropertyPresent() {
        Map<String, String> props = new HashMap<>();
        props.put("present.prop", "value");
        props.put("empty.prop", "");
        SmallRyeConfig config = buildConfig(props);

        assertTrue(config.isPropertyPresent("present.prop"));
        assertFalse(config.isPropertyPresent("empty.prop"));
        assertFalse(config.isPropertyPresent("missing.prop"));
    }

    @Test
    public void testGetConfigSourcesAndLookupByName() {
        Map<String, String> props = Collections.singletonMap("key", "val");
        SmallRyeConfig config = buildConfig(props);

        Iterable<ConfigSource> sources = config.getConfigSources();
        List<String> names = new ArrayList<>();
        for (ConfigSource cs : sources) {
            names.add(cs.getName());
        }
        assertTrue(names.contains("test-source"));

        Optional<ConfigSource> found = config.getConfigSource("test-source");
        assertTrue(found.isPresent());
        assertEquals("test-source", found.get().getName());

        Optional<ConfigSource> notFound = config.getConfigSource("nonexistent");
        assertFalse(notFound.isPresent());
    }

    @Test
    public void testDefaultValuesConfigSourceIsPresent() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        assertNotNull(config.getDefaultValues());
    }

    @Test
    public void testConvertUtilityMethod() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testRequireConverterAndGetConverterOrNull() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // Built‑in converter for Integer should be available
        Converter<Integer> intConv = config.requireConverter(Integer.class);
        assertNotNull(intConv);
        assertEquals(Integer.valueOf(42), intConv.convert("42"));

        // Primitive type should also resolve via wrapper
        Converter<Integer> primConv = config.requireConverter(int.class);
        assertNotNull(primConv);
        assertEquals(Integer.valueOf(7), primConv.convert("7"));

        // Unknown type should throw the expected exception
        try {
            config.requireConverter(UUID.class);
            fail("Expected IllegalArgumentException for unknown converter");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testUnwrapAndProfiles() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // unwrap to Config should succeed
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);

        // unwrap to unrelated type should throw
        try {
            config.unwrap(String.class);
            fail("Expected ConfigMessages.msg.getTypeNotSupportedForUnwrapping");
        } catch (RuntimeException e) {
            // The exact exception type is defined in ConfigMessages; we only assert that an exception is thrown.
        }

        // No profiles defined -> empty list
        List<String> profiles = config.getProfiles();
        assertTrue(profiles.isEmpty());
    }

    @Test
    public void testGetPropertyNamesAndLatestPropertyNames() {
        Map<String, String> props = new HashMap<>();
        props.put("alpha", "1");
        props.put("beta", "2");
        SmallRyeConfig config = buildConfig(props);

        // Cached property names
        Iterable<String> cached = config.getPropertyNames();
        List<String> cachedList = new ArrayList<>();
        cached.forEach(cachedList::add);
        assertThat(cachedList, containsInAnyOrder("alpha", "beta"));

        // Latest (should be the same in this simple case)
        Iterable<String> latest = config.getLatestPropertyNames();
        List<String> latestList = new ArrayList<>();
        latest.forEach(latestList::add);
        assertThat(latestList, containsInAnyOrder("alpha", "beta"));
    }

    @Test
    public void testGetConfigMappingThrowsWhenMissing() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        class Dummy {}

        try {
            config.getConfigMapping(Dummy.class);
            fail("Expected NoSuchElementException because no mapping is defined");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testGetOptionalValuesMapWhenDirectKeysExist() {
        Map<String, String> props = new HashMap<>();
        props.put("cache.size", "256");
        props.put("cache.eviction", "LRU");
        SmallRyeConfig config = buildConfig(props);

        Optional<Map<String, String>> opt = config.getOptionalValues("cache", String.class, String.class);
        assertTrue(opt.isPresent());
        Map<String, String> map = opt.get();
        assertEquals("256", map.get("size"));
        assertEquals("LRU", map.get("eviction"));
    }

    @Test
    public void testGetOptionalValuesMapIndexedFallback() {
        Map<String, String> props = new HashMap<>();
        props.put("servers[0].host", "h0");
        props.put("servers[1].host", "h1");
        SmallRyeConfig config = buildConfig(props);

        // No direct keys under "servers", so it should fall back to indexed map
        Optional<Map<String, List<String>>> opt = config.getOptionalValues("servers", String.class, String.class,
                HashMap::new, ArrayList::new);
        assertTrue(opt.isPresent());
        Map<String, List<String>> map = opt.get();
        assertEquals(Arrays.asList("h0", "h1"), map.get("host"));
    }
}
