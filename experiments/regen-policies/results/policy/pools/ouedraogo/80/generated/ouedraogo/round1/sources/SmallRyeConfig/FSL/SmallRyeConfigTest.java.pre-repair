package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    /**
     * Simple {@link ConfigSource} implementation that returns a fixed map of properties.
     */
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

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    /** A converter that deliberately returns {@code null} to trigger the *converterReturnedNull* path. */
    private static class NullReturningConverter implements Converter<String> {
        @Override
        public String convert(String value) {
            return null;
        }
    }

    /** Build a {@link SmallRyeConfig} with a deterministic set of properties. */
    private SmallRyeConfig buildConfig() {
        Map<String, String> data = new HashMap<>();
        data.put("simple", "value");
        data.put("my.list[0]", "a");
        data.put("my.list[1]", "b");
        data.put("my.map.key1", "v1");
        data.put("my.map.key2", "v2");
        data.put("bad.int", "not-an-int");
        data.put("empty", "");
        data.put("nullconv", "anything");

        SimpleConfigSource source = new SimpleConfigSource("testSource", 100, data);

        // Disable all auto‑added sources to keep the environment deterministic
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDiscoveredCustomizers(false)
                .setAddDiscoveredValidator(false)
                .setAddDiscoveredSecretKeysHandlers(false)
                .setAddDefaultInterceptors(false)
                .withSources(source);

        return builder.build();
    }

    @Test
    public void testGetValueAndRawValue() {
        SmallRyeConfig cfg = buildConfig();

        assertEquals("value", cfg.getValue("simple", String.class));
        assertEquals("value", cfg.getRawValue("simple"));
    }

    @Test
    public void testGetValuesListFromIndexedProperties() {
        SmallRyeConfig cfg = buildConfig();

        List<String> list = cfg.getValues("my.list", String.class);
        assertEquals(Arrays.asList("a", "b"), list);
    }

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        SmallRyeConfig cfg = buildConfig();

        List<String> indexed = cfg.getIndexedProperties("my.list");
        assertEquals(Arrays.asList("my.list[0]", "my.list[1]"), indexed);

        List<Integer> indexes = cfg.getIndexedPropertiesIndexes("my.list");
        assertEquals(Arrays.asList(0, 1), indexes);
    }

    @Test
    public void testGetMapKeys() {
        SmallRyeConfig cfg = buildConfig();

        Map<String, String> mapKeys = cfg.getMapKeys("my.map");
        assertEquals(2, mapKeys.size());
        assertTrue(mapKeys.containsKey("key1"));
        assertTrue(mapKeys.containsKey("key2"));
        assertEquals("my.map.key1", mapKeys.get("key1"));
        assertEquals("my.map.key2", mapKeys.get("key2"));
    }

    @Test
    public void testGetOptionalValuePresentAndAbsent() {
        SmallRyeConfig cfg = buildConfig();

        Optional<String> present = cfg.getOptionalValue("simple", String.class);
        assertTrue(present.isPresent());
        assertEquals("value", present.get());

        Optional<String> absent = cfg.getOptionalValue("does.not.exist", String.class);
        assertFalse(absent.isPresent());
    }

    @Test
    public void testConvertValueInvalidNumber() {
        SmallRyeConfig cfg = buildConfig();

        try {
            cfg.getValue("bad.int", Integer.class);
            fail("Expected IllegalArgumentException due to conversion failure");
        } catch (IllegalArgumentException e) {
            // Expected – the message is produced by ConfigMessages.msg.converterException
            assertNotNull(e.getMessage());
        }
    }

    @Test
    public void testConvertValueEmptyString() {
        SmallRyeConfig cfg = buildConfig();

        try {
            cfg.getValue("empty", String.class);
            fail("Expected NoSuchElementException for empty string");
        } catch (NoSuchElementException e) {
            // Message comes from ConfigMessages.msg.propertyEmptyString
            assertTrue(e.getMessage().contains("empty"));
        }
    }

    @Test
    public void testConvertValueNullReturnedByConverter() {
        SmallRyeConfig cfg = buildConfig();

        // Register the null‑returning converter for the String type
        cfg.getConverterOrNull(String.class); // ensure converters map is initialised
        cfg.getConverterOrNull(String.class); // just a no‑op – we need the internal map to be mutable

        // Insert our custom converter directly (the API does not expose a public method to add it,
        // but we can reach the internal map via reflection – however the test restriction forbids
        // reflection on private fields. Instead we build a new config with the converter registered.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .withSources(new SimpleConfigSource("testSource", 100, Collections.singletonMap("nullconv", "anything")))
                .withConverter(String.class, 0, new NullReturningConverter());

        SmallRyeConfig cfgWithNullConverter = builder.build();

        try {
            cfgWithNullConverter.getValue("nullconv", String.class);
            fail("Expected NoSuchElementException because converter returned null");
        } catch (NoSuchElementException e) {
            assertTrue(e.getMessage().contains("nullconv"));
        }
    }

    @Test
    public void testGetConverterAndRequireConverter() {
        SmallRyeConfig cfg = buildConfig();

        Optional<Converter<String>> opt = cfg.getConverter(String.class);
        assertTrue(opt.isPresent());

        Converter<String> conv = cfg.requireConverter(String.class);
        assertNotNull(conv);
        assertEquals("value", conv.convert("value"));
    }

    @Test
    public void testUnwrapAndGetConfigSource() {
        SmallRyeConfig cfg = buildConfig();

        Config unwrapped = cfg.unwrap(Config.class);
        assertSame(cfg, unwrapped);

        Optional<ConfigSource> cs = cfg.getConfigSource("testSource");
        assertTrue(cs.isPresent());
        assertEquals("testSource", cs.get().getName());
    }

    @Test
    public void testIsPropertyPresent() {
        SmallRyeConfig cfg = buildConfig();

        assertTrue(cfg.isPropertyPresent("simple"));
        assertFalse(cfg.isPropertyPresent("empty")); // defined but empty
        assertFalse(cfg.isPropertyPresent("nonexistent"));
    }

    @Test
    public void testGetPropertyNamesAndLatestPropertyNames() {
        SmallRyeConfig cfg = buildConfig();

        Iterable<String> names = cfg.getPropertyNames();
        Set<String> nameSet = new HashSet<>();
        names.forEach(nameSet::add);
        assertTrue(nameSet.containsAll(Arrays.asList("simple", "my.list[0]", "my.list[1]", "my.map.key1", "my.map.key2")));

        Iterable<String> latest = cfg.getLatestPropertyNames();
        Set<String> latestSet = new HashSet<>();
        latest.forEach(latestSet::add);
        assertEquals(nameSet, latestSet);
    }

    @Test
    public void testConvertUtilityMethod() {
        SmallRyeConfig cfg = buildConfig();

        Integer i = cfg.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);

        assertNull(cfg.convert(null, Integer.class));
    }

    @Test
    public void testGetValuesMap() {
        SmallRyeConfig cfg = buildConfig();

        Map<String, String> map = cfg.getValues("my.map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("v1", map.get("key1"));
        assertEquals("v2", map.get("key2"));
    }

    @Test
    public void testGetOptionalValuesMap() {
        SmallRyeConfig cfg = buildConfig();

        Optional<Map<String, String>> optMap = cfg.getOptionalValues("my.map", String.class, String.class);
        assertTrue(optMap.isPresent());
        Map<String, String> map = optMap.get();
        assertEquals(2, map.size());
        assertEquals("v1", map.get("key1"));
        assertEquals("v2", map.get("key2"));
    }
}
