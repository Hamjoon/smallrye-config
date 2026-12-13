package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    /**
     * A minimal {@link ConfigSource} implementation that simply returns the supplied map.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final Map<String, String> properties;
        private final int ordinal;

        SimpleConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.properties = new HashMap<>(properties);
            this.ordinal = ordinal;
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
     * Helper method to build a {@link SmallRyeConfig} with only the supplied properties.
     */
    private SmallRyeConfig buildConfig(Map<String, String> props) {
        SimpleConfigSource source = new SimpleConfigSource("test-source", props, 100);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                // turn off everything that would add extra default/discovered sources or interceptors
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false)
                .setAddDefaultInterceptors(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDiscoveredConverters(false);
        return builder.build();
    }

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        Map<String, String> props = new HashMap<>();
        props.put("my.prop[0]", "zero");
        props.put("my.prop[2]", "two");
        props.put("my.prop[1]", "one");
        // non‑indexed property – should be ignored
        props.put("my.prop", "ignored");
        SmallRyeConfig config = buildConfig(props);

        List<String> indexed = config.getIndexedProperties("my.prop");
        assertEquals(Arrays.asList("my.prop[0]", "my.prop[1]", "my.prop[2]"), indexed);

        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.prop");
        assertEquals(Arrays.asList(0, 1, 2), indexes);
    }

    @Test
    public void testGetIndexedValuesSuccess() {
        Map<String, String> props = new HashMap<>();
        props.put("numbers[0]", "10");
        props.put("numbers[1]", "20");
        SmallRyeConfig config = buildConfig(props);
        List<Integer> values = config.getValues("numbers", Integer.class, ArrayList::new);
        assertEquals(Arrays.asList(10, 20), values);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetIndexedValuesWhenMissing() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        // This should throw because there is no indexed property named "missing"
        config.getIndexedValues("missing", Integer.class, ArrayList::new);
    }

    @Test
    public void testGetMapKeysAndMapIndexedKeys() {
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "v1");
        props.put("my.map.key2", "v2");
        // indexed map style: my.map[0].key = value
        props.put("my.map[0].key", "v0");
        props.put("my.map[1].key", "v1i");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> direct = config.getMapKeys("my.map");
        assertEquals(2, direct.size());
        assertTrue(direct.containsKey("key1"));
        assertTrue(direct.containsKey("key2"));

        Map<String, String> indexed = config.getMapIndexedKeys("my.map");
        assertEquals(2, indexed.size());
        assertTrue(indexed.containsKey("key"));
        // the values of the map are the *unindexed* property names (e.g. "my.map.key")
        assertTrue(indexed.containsValue("my.map.key"));
    }

    @Test
    public void testGetValuesMap() {
        Map<String, String> props = new HashMap<>();
        props.put("servers.host1", "localhost");
        props.put("servers.host2", "127.0.0.1");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> map = config.getValues("servers", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("localhost", map.get("host1"));
        assertEquals("127.0.0.1", map.get("host2"));
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValuesMapWhenMissing() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        config.getValues("does.not.exist", String.class, String.class);
    }

    @Test
    public void testGetRawValueAndIsPropertyPresent() {
        Map<String, String> props = new HashMap<>();
        props.put("present.prop", "value");
        SmallRyeConfig config = buildConfig(props);

        assertEquals("value", config.getRawValue("present.prop"));
        assertNull(config.getRawValue("missing.prop"));

        assertTrue(config.isPropertyPresent("present.prop"));
        assertFalse(config.isPropertyPresent("missing.prop"));
    }

    @Test
    public void testGetConfigSourceByName() {
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        SimpleConfigSource source = new SimpleConfigSource("my-test-source", props, 100);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false);
        SmallRyeConfig config = builder.build();

        Optional<ConfigSource> opt = config.getConfigSource("my-test-source");
        assertTrue(opt.isPresent());
        assertEquals(source, opt.get());

        assertFalse(config.getConfigSource("non‑existent").isPresent());
    }

    @Test
    public void testConvertValueSuccessAndFailure() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // successful conversion
        ConfigValue cv = ConfigValue.builder().withName("int.prop").withValue("123").build();
        Integer result = config.convertValue(cv, config.requireConverter(Integer.class));
        assertEquals(Integer.valueOf(123), result);

        // conversion failure – the Integer converter will throw IllegalArgumentException,
        // which should be wrapped into a ConfigMessages.msg.converterException()
        ConfigValue bad = ConfigValue.builder().withName("bad.int").withValue("not-an-int").build();
        try {
            config.convertValue(bad, config.requireConverter(Integer.class));
            fail("Expected IllegalArgumentException wrapped in ConfigMessages");
        } catch (IllegalArgumentException e) {
            // expected – message comes from ConfigMessages.msg.converterException
            assertTrue(e.getMessage().contains("bad.int"));
        }

        // missing value – should raise NoSuchElementException
        ConfigValue missing = ConfigValue.builder().withName("missing.int").build(); // value == null
        try {
            config.convertValue(missing, config.requireConverter(Integer.class));
            fail("Expected NoSuchElementException for missing value");
        } catch (NoSuchElementException e) {
            assertTrue(e.getMessage().contains("missing.int"));
        }
    }

    @Test
    public void testOptionalValueBehaviour() {
        Map<String, String> props = new HashMap<>();
        props.put("present", "hello");
        SmallRyeConfig config = buildConfig(props);

        Optional<String> present = config.getOptionalValue("present", String.class);
        assertTrue(present.isPresent());
        assertEquals("hello", present.get());

        Optional<String> missing = config.getOptionalValue("missing", String.class);
        assertFalse(missing.isPresent());

        // optional collection – present indexed values
        props.put("list[0]", "a");
        props.put("list[1]", "b");
        config = buildConfig(props);
        Optional<List<String>> optList = config.getOptionalValues("list", String.class, ArrayList::new);
        assertTrue(optList.isPresent());
        assertEquals(Arrays.asList("a", "b"), optList.get());

        // optional collection – missing altogether
        Optional<List<String>> optEmpty = config.getOptionalValues("no.list", String.class, ArrayList::new);
        assertFalse(optEmpty.isPresent());
    }

    @Test
    public void testUnwrapAndProfiles() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // unwrap to Config should return the same instance
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);

        // profiles are empty when we do not add any profile interceptor
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
    }

    @Test
    public void testConvertUtilityMethod() {
        Map<String, String> props = new HashMap<>();
        SmallRyeConfig config = buildConfig(props);

        // convert non‑null string
        Integer i = config.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), i);

        // convert null should give null
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testGetPropertyNamesAndLatestPropertyNames() {
        Map<String, String> props = new HashMap<>();
        props.put("alpha", "1");
        props.put("beta", "2");
        SmallRyeConfig config = buildConfig(props);

        // The cached property names should contain both entries
        Iterable<String> names = config.getPropertyNames();
        Set<String> nameSet = new HashSet<>();
        names.forEach(nameSet::add);
        assertTrue(nameSet.containsAll(Arrays.asList("alpha", "beta")));

        // The latest property names should return the same set in this simple scenario
        Iterable<String> latest = config.getLatestPropertyNames();
        Set<String> latestSet = new HashSet<>();
        latest.forEach(latestSet::add);
        assertEquals(nameSet, latestSet);
    }

    @Test
    public void testGetConfigMappingThrowsWhenMissing() {
        // No mappings are registered – calling getConfigMapping must throw
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        try {
            config.getConfigMapping(String.class);
            fail("Expected NoSuchElementException because no mapping is registered");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    // ----------------------------------------------------------------------
    // Helper to silence the unused import warning for ConfigMessages (used indirectly)
    // ----------------------------------------------------------------------
    @SuppressWarnings("unused")
    private static final ConfigMessages MSG = ConfigMessages.msg;
}
