package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Before;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    private SmallRyeConfig config;

    @Before
    public void setUp() {
        // Build a configuration with a handful of default values that will be used by the tests.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                // simple scalar values
                .withDefaultValue("simple.string", "hello")
                .withDefaultValue("simple.int", "42")
                // indexed array values
                .withDefaultValue("array[0]", "a")
                .withDefaultValue("array[1]", "b")
                // indexed list values (higher ordinal than comma‑separated fallback)
                .withDefaultValue("list[0]", "x")
                .withDefaultValue("list[1]", "y")
                // comma‑separated list fallback (lower ordinal)
                .withDefaultValue("list", "c,d")
                // map values
                .withDefaultValue("map.key1", "v1")
                .withDefaultValue("map.key2", "v2")
                // property used to test optional handling
                .withDefaultValue("present.prop", "present")
                // property that will be converted with a custom converter that throws
                .withDefaultValue("bad.prop", "bad");

        // Register a custom converter for String that throws IllegalArgumentException when the value is "bad"
        Converter<String> throwingConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                if ("bad".equals(value)) {
                    throw new IllegalArgumentException("cannot convert 'bad'");
                }
                return value;
            }
        };
        builder.withConverter(String.class, 100, throwingConverter);

        this.config = builder.build();
    }

    /*** 1. getValue – simple scalar conversion ***/
    @Test
    public void testGetValueSimpleString() {
        String value = config.getValue("simple.string", String.class);
        assertEquals("hello", value);
    }

    @Test
    public void testGetValueSimpleInt() {
        Integer value = config.getValue("simple.int", Integer.class);
        assertEquals(Integer.valueOf(42), value);
    }

    /*** 2. getValue – array handling (indexed properties) ***/
    @Test
    public void testGetValueArrayFromIndexedProperties() {
        String[] array = config.getValue("array", String[].class);
        assertArrayEquals(new String[]{"a", "b"}, array);
    }

    /*** 3. getValues – collection handling with indexed properties ***/
    @Test
    public void testGetValuesListFromIndexedProperties() {
        List<String> list = config.getValues("list", String.class);
        // indexed values have higher ordinal than the comma‑separated fallback, so we expect ["x","y"]
        assertEquals(Arrays.asList("x", "y"), list);
    }

    /*** 4. getValues – collection handling with comma‑separated fallback ***/
    @Test
    public void testGetValuesListFromCommaSeparatedWhenNoIndexed() {
        // remove indexed entries for a new property to force fallback
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("fallback.list", "c,d,e");
        SmallRyeConfig cfg = builder.build();

        List<String> list = cfg.getValues("fallback.list", String.class);
        assertEquals(Arrays.asList("c", "d", "e"), list);
    }

    /*** 5. getMapKeys – parsing of direct sub‑properties ***/
    @Test
    public void testGetMapKeys() {
        Map<String, String> keys = config.getMapKeys("map");
        assertEquals(2, keys.size());
        assertTrue(keys.containsKey("key1"));
        assertTrue(keys.containsKey("key2"));
        assertEquals("map.key1", keys.get("key1"));
        assertEquals("map.key2", keys.get("key2"));
    }

    /*** 6. getValues (map) – conversion of map entries ***/
    @Test
    public void testGetValuesMap() {
        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("v1", map.get("key1"));
        assertEquals("v2", map.get("key2"));
    }

    /*** 7. getOptionalValue – present vs absent ***/
    @Test
    public void testGetOptionalValuePresent() {
        Optional<String> opt = config.getOptionalValue("present.prop", String.class);
        assertTrue(opt.isPresent());
        assertEquals("present", opt.get());
    }

    @Test
    public void testGetOptionalValueAbsent() {
        Optional<String> opt = config.getOptionalValue("missing.prop", String.class);
        assertFalse(opt.isPresent());
    }

    /*** 8. convert – direct conversion without config lookup ***/
    @Test
    public void testConvertMethod() {
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
        assertNull(config.convert(null, Integer.class));
    }

    /*** 9. isPropertyPresent – true/false ***/
    @Test
    public void testIsPropertyPresent() {
        assertTrue(config.isPropertyPresent("simple.string"));
        assertFalse(config.isPropertyPresent("non.existent"));
    }

    /*** 10. unwrap – should return the config itself when asked for Config ***/
    @Test
    public void testUnwrapConfig() {
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    /*** 11. unwrap – unsupported type should throw ***/
    @Test(expected = IllegalStateException.class)
    public void testUnwrapUnsupported() {
        config.unwrap(String.class);
    }

    /*** 12. convertValue – custom converter throws IllegalArgumentException ***/
    @Test
    public void testConvertValueThrowsOnBadInput() {
        ConfigValue cv = ConfigValue.builder()
                .withName("bad.prop")
                .withValue("bad")
                .build();

        try {
            // The custom converter registered in setUp will throw an IllegalArgumentException
            config.convertValue(cv, config.requireConverter(String.class));
            fail("Expected IllegalArgumentException from converter");
        } catch (IllegalArgumentException e) {
            // Verify that the message contains the original cause text
            assertTrue(e.getMessage().contains("cannot convert 'bad'"));
        }
    }

    /*** 13. getIndexedProperties – verify correct ordering ***/
    @Test
    public void testGetIndexedPropertiesOrder() {
        List<String> indexed = config.getIndexedProperties("array");
        // The order should follow the index numbers
        assertEquals(Arrays.asList("array[0]", "array[1]"), indexed);
    }

    /*** 14. getIndexedPropertiesIndexes – verify indexes extraction ***/
    @Test
    public void testGetIndexedPropertiesIndexes() {
        List<Integer> indexes = config.getIndexedPropertiesIndexes("array");
        assertEquals(Arrays.asList(0, 1), indexes);
    }

    /*** 15. getRawValue – raw underlying string ***/
    @Test
    public void testGetRawValue() {
        String raw = config.getRawValue("simple.string");
        assertEquals("hello", raw);
        assertNull(config.getRawValue("nonexistent"));
    }

    /*** 16. getConfigMapping – when no mapping exists should throw ***/
    @Test(expected = NoSuchElementException.class)
    public void testGetConfigMappingNotFound() {
        // No mappings have been added to the builder, so any request must fail
        config.getConfigMapping(String.class);
    }
}
