package io.smallrye.config;

import static org.junit.Assert.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

/**
 * JUnit‑4 test suite for {@link SmallRyeConfig}.
 *
 * <p>The tests cover the most frequently used public API methods, a selection of
 * normal use cases, edge cases and the exception handling paths required by the
 * specification.</p>
 *
 * <p>All objects are created through the public constructors / factory methods
 * that belong to the library – no mocking frameworks are used.</p>
 */
public class SmallRyeConfigTest {

    /**
     * Helper that builds a {@link SmallRyeConfig} instance populated with a few
     * deterministic default values.  The builder is configured to use only the
     * built‑in default sources / interceptors so the test does not depend on
     * external environment variables.
     */
    private SmallRyeConfig buildTestConfig() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .addDefaultSources()               // system properties, env, etc.
                .addDefaultInterceptors()
                // explicit default values – these end up in the “default values” source
                .withDefaultValue("int.prop", "42")
                .withDefaultValue("list.prop[0]", "a")
                .withDefaultValue("list.prop[1]", "b")
                .withDefaultValue("map.key1", "v1")
                .withDefaultValue("map.key2", "v2")
                .withDefaultValue("empty.prop", "")
                .withDefaultValue("null.prop", "something");

        return (SmallRyeConfig) builder.build();
    }

    /* ---------------------------------------------------------------------- */
    /*  Basic value retrieval – happy path                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getValue_simpleInteger() {
        SmallRyeConfig config = buildTestConfig();
        Integer value = config.getValue("int.prop", Integer.class);
        assertEquals(Integer.valueOf(42), value);
    }

    @Test
    public void getValues_listFromIndexedProperties() {
        SmallRyeConfig config = buildTestConfig();
        List<String> values = config.getValues("list.prop", String.class);
        assertEquals(Arrays.asList("a", "b"), values);
    }

    @Test
    public void getIndexedProperties_returnsSortedList() {
        SmallRyeConfig config = buildTestConfig();
        List<String> indexed = config.getIndexedProperties("list.prop");
        assertEquals(Arrays.asList("list.prop[0]", "list.prop[1]"), indexed);
    }

    @Test
    public void getMapKeys_returnsDirectSubProperties() {
        SmallRyeConfig config = buildTestConfig();
        Map<String, String> mapKeys = config.getMapKeys("map");
        // keys are the suffix after the prefix "map."
        assertEquals(2, mapKeys.size());
        assertTrue(mapKeys.containsKey("key1"));
        assertTrue(mapKeys.containsKey("key2"));
        assertEquals("map.key1", mapKeys.get("key1"));
        assertEquals("map.key2", mapKeys.get("key2"));
    }

    @Test
    public void getValues_mapFromDirectSubProperties() {
        SmallRyeConfig config = buildTestConfig();
        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("v1", map.get("key1"));
        assertEquals("v2", map.get("key2"));
    }

    @Test
    public void optionalValue_present() {
        SmallRyeConfig config = buildTestConfig();
        Optional<String> opt = config.getOptionalValue("int.prop", String.class);
        assertTrue(opt.isPresent());
        assertEquals("42", opt.get());
    }

    @Test
    public void optionalValue_absent() {
        SmallRyeConfig config = buildTestConfig();
        Optional<String> opt = config.getOptionalValue("does.not.exist", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    public void rawValue_returnsUnderlyingString() {
        SmallRyeConfig config = buildTestConfig();
        String raw = config.getRawValue("int.prop");
        assertEquals("42", raw);
    }

    @Test
    public void isPropertyPresent_detectsExistingAndMissingProperties() {
        SmallRyeConfig config = buildTestConfig();
        assertTrue(config.isPropertyPresent("int.prop"));
        assertFalse(config.isPropertyPresent("missing.prop"));
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge cases – missing property, empty string, null conversion          */
    /* ---------------------------------------------------------------------- */

    @Test(expected = NoSuchElementException.class)
    public void getValue_missingProperty_throws() {
        SmallRyeConfig config = buildTestConfig();
        config.getValue("no.such.prop", String.class);
    }

    @Test
    public void convertValue_emptyString_throwsNoSuchElementException() {
        SmallRyeConfig config = buildTestConfig();
        ConfigValue cv = ConfigValue.builder().withName("empty.prop").withValue("").build();
        try {
            config.convertValue(cv, config.requireConverter(Integer.class));
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            // The message is produced by ConfigMessages.msg.propertyEmptyString(...)
            assertTrue(e.getMessage().contains("empty.prop"));
        }
    }

    @Test
    public void convertValue_converterThrowsIllegalArgumentException() {
        SmallRyeConfig config = buildTestConfig();

        // a converter that deliberately throws IllegalArgumentException
        class BadConverter implements Converter<Integer> {
            public Integer convert(String value) {
                throw new IllegalArgumentException("bad conversion");
            }
        }

        ConfigValue cv = ConfigValue.builder().withName("bad.prop").withValue("xyz").build();
        try {
            config.convertValue(cv, new BadConverter());
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("bad conversion"));
        }
    }

    @Test
    public void convertValue_converterReturnsNull_throwsNoSuchElementException() {
        SmallRyeConfig config = buildTestConfig();

        class NullReturningConverter implements Converter<String> {
            public String convert(String value) {
                return null;
            }
        }

        ConfigValue cv = ConfigValue.builder().withName("null.prop").withValue("something").build();
        try {
            config.convertValue(cv, new NullReturningConverter());
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            assertTrue(e.getMessage().contains("null.prop"));
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Optional collections – indexed fallback                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void optionalValues_indexedFallback() {
        SmallRyeConfig config = buildTestConfig();
        Optional<List<String>> opt = config.getOptionalValues("list.prop", String.class, ArrayList::new);
        assertTrue(opt.isPresent());
        assertEquals(Arrays.asList("a", "b"), opt.get());
    }

    @Test
    public void optionalValues_indexedEmptyCollection_returnsEmptyOptional() {
        SmallRyeConfig config = buildTestConfig();
        // property exists but is empty – we simulate by not defining any indexed entries
        Optional<List<String>> opt = config.getOptionalValues("nonexistent.list", String.class, ArrayList::new);
        assertFalse(opt.isPresent());
    }

    /* ---------------------------------------------------------------------- */
    /*  Direct conversion helper – convert(String,Class)                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void convert_helper_convertsStringToInteger() {
        SmallRyeConfig config = buildTestConfig();
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
    }

    @Test
    public void convert_helper_nullInput_returnsNull() {
        SmallRyeConfig config = buildTestConfig();
        assertNull(config.convert(null, Integer.class));
    }

    /* ---------------------------------------------------------------------- */
    /*  getConfigSources & getPropertyNames sanity checks                     */
    /* ---------------------------------------------------------------------- */

    @Test
    public void getConfigSources_isNotEmpty() {
        SmallRyeConfig config = buildTestConfig();
        Iterable<org.eclipse.microprofile.config.spi.ConfigSource> sources = config.getConfigSources();
        assertNotNull(sources);
        boolean atLeastOne = false;
        for (org.eclipse.microprofile.config.spi.ConfigSource src : sources) {
            atLeastOne = true;
            break;
        }
        assertTrue("There should be at least one ConfigSource", atLeastOne);
    }

    @Test
    public void getPropertyNames_containsDefinedDefaults() {
        SmallRyeConfig config = buildTestConfig();
        Iterable<String> names = config.getPropertyNames();
        Set<String> nameSet = new HashSet<>();
        for (String n : names) {
            nameSet.add(n);
        }
        assertTrue(nameSet.contains("int.prop"));
        assertTrue(nameSet.contains("list.prop[0]"));
        assertTrue(nameSet.contains("map.key1"));
    }

    /* ---------------------------------------------------------------------- */
    /*  unwrap – only Config.class is supported                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void unwrap_toConfig_returnsSelf() {
        SmallRyeConfig config = buildTestConfig();
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = IllegalStateException.class)
    public void unwrap_unsupportedClass_throws() {
        SmallRyeConfig config = buildTestConfig();
        config.unwrap(String.class);
    }
}
