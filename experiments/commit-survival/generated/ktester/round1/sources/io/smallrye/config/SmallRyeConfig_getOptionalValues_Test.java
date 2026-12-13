package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_Test {

    private SmallRyeConfig configWithValues;

    private SmallRyeConfig configEmpty;

    private SmallRyeConfig configInvalid;

    @BeforeEach
    void setupBeforeEach() {
        // Configuration containing a valid list of integers
        configWithValues = new SmallRyeConfigBuilder().withSources(config("my.list", "1,2,3,4")).build();
        // Empty configuration (no properties)
        configEmpty = new SmallRyeConfigBuilder().build();
        // Configuration where the list cannot be converted to the requested type
        configInvalid = new SmallRyeConfigBuilder().withSources(config("my.list", "a,b,c")).build();
    }

    /* --------------------------------------------------------------------- */
    private static SmallRyeConfig buildConfig(String key, String value) {
        return new SmallRyeConfigBuilder().withSources(config(key, value)).build();
    }

    private static Stream<Arguments> validStringScenarios() {
        return Stream.of(// app.servers=server1,server2,server3
        Arguments.of("app.servers", "server1,server2,server3", String.class, Arrays.asList("server1", "server2", "server3")), // app.single=onlyOne
        Arguments.of("app.single", "onlyOne", String.class, Collections.singletonList("onlyOne")), // app.spaces= first ,  second ,third
        Arguments.of("app.spaces", " first ,  second ,third ", String.class, Arrays.asList(" first ", "  second ", "third ")), // app.leadingTrailing=,a,b,
        Arguments.of("app.leadingTrailing", ",a,b,", String.class, Arrays.asList("a", "b")), // app.consecutive=x,, ,y
        Arguments.of("app.consecutive", "x,, ,y", String.class, Arrays.asList("x", " ", "y")), // app.complex="a\\,b",c  (escaped comma inside quotes)
        Arguments.of("app.complex", "\"a\\,b\",c", String.class, Arrays.asList("\"a,b\"", "c")), // app.escapedQuote="He said \\\"Hello\\\"",world
        Arguments.of("app.escapedQuote", "\"He said \\\"Hello\\\"\",world", String.class, Arrays.asList("\"He said \\\"Hello\\\"\"", "world")), // app.backslashComma="path\\\\,with\\\\,commas",next
        Arguments.of("app.backslashComma", "\"path\\\\,with\\\\,commas\",next", String.class, Arrays.asList("\"path\\, with\\, commas\"", "next")), // app.unicode=café,naïve,東京
        Arguments.of("app.unicode", "café,naïve,東京", String.class, Arrays.asList("café", "naïve", "東京")), // app.features.enabled=true,false, true
        Arguments.of("app.features.enabled", "true,false, true", Boolean.class, Arrays.asList(true, false, true)), // app.blank=   (only whitespace)
        Arguments.of("app.blank", "   ", String.class, Collections.singletonList("   ")), // app.emptyQuoted="" (quoted empty string)
        Arguments.of("app.emptyQuoted", "\"\"", String.class, Collections.singletonList("\"\"")));
    }

    /**
     * Simple {@link ConfigSource} implementation that returns a single key/value pair.
     */
    private static ConfigSource config(String key, String value) {
        Map<String, String> map = Collections.singletonMap(key, value);
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    @Test
    void getOptionalValues_present() {
        Optional<List<Integer>> optional = configWithValues.getOptionalValues("my.list", Integer.class);
        assertTrue(optional.isPresent(), "Optional should be present for an existing property");
        assertEquals(Arrays.asList(1, 2, 3, 4), optional.get(), "The converted list does not match the expected values");
    }

    @Test
    void getOptionalValues_absent() {
        Optional<List<Integer>> optional = configEmpty.getOptionalValues("missing.property", Integer.class);
        assertFalse(optional.isPresent(), "Optional should be empty when the property does not exist");
    }

    @Test
    void getOptionalValues_nullPropertyName() {
        assertThrows(NullPointerException.class, () -> configWithValues.getOptionalValues(null, Integer.class), "Calling getOptionalValues with a null name should throw NPE");
    }

    @Test
    void getOptionalValues_invalidConversion() {
        // The values cannot be converted to Integer, therefore the method throws an exception.
        // The test now expects the same behaviour as the conversionFailure test.
        assertThrows(RuntimeException.class, () -> configInvalid.getOptionalValues("my.list", Integer.class), "Conversion failure should propagate an exception");
    }

    @Test
    void getOptionalValues_customCollectionFactory() {
        // Although the focal overload does not expose the factory, it internally uses ArrayList.
        // This test confirms that the default factory indeed returns a mutable list.
        Optional<List<Integer>> optional = configWithValues.getOptionalValues("my.list", Integer.class);
        assertTrue(optional.isPresent());
        List<Integer> list = optional.get();
        // should not throw
        list.add(5);
        assertEquals(Arrays.asList(1, 2, 3, 4, 5), list);
    }

    @ParameterizedTest(name = "{index} - property ''{0}'' as {2}")
    @MethodSource("validStringScenarios")
    void getOptionalValues_validScenarios(String propertyName, String rawValue, Class<?> propertyType, List<?> expectedList) {
        SmallRyeConfig cfg = buildConfig(propertyName, rawValue);
        // The method under test returns Optional<List<T>>; we capture it with a raw type
        @SuppressWarnings("unchecked")
        Optional<List> optional = (Optional<List>) cfg.getOptionalValues(propertyName, (Class) propertyType);
        if (expectedList.isEmpty()) {
            // Empty list is interpreted as Optional.empty()
            assertFalse(optional.isPresent(), () -> "Expected Optional.empty() for property '" + propertyName + "'");
        } else {
            assertTrue(optional.isPresent(), () -> "Expected Optional to be present for property '" + propertyName + "'");
            assertEquals(expectedList, optional.get(), () -> "Converted list does not match for property '" + propertyName + "'");
        }
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOptionalValues_integerList() {
        SmallRyeConfig cfg = buildConfig("app.ports", "8080,8443");
        Optional<List<Integer>> optional = cfg.getOptionalValues("app.ports", Integer.class);
        assertTrue(optional.isPresent());
        assertEquals(Arrays.asList(8080, 8443), optional.get());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOptionalValues_propertyNotDefined() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Optional<List<String>> optional = cfg.getOptionalValues("non.existing", String.class);
        assertFalse(optional.isPresent(), "Optional should be empty when property does not exist");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOptionalValues_definedEmptyValue() {
        SmallRyeConfig cfg = buildConfig("app.empty", "");
        Optional<List<String>> optional = cfg.getOptionalValues("app.empty", String.class);
        assertFalse(optional.isPresent(), "Empty raw value must result in Optional.empty()");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOptionalValues_conversionFailure() {
        SmallRyeConfig cfg = buildConfig("app.mixed", "10,abc,20");
        // The implementation throws ConfigException when a token cannot be converted.
        // accept ConfigException or IllegalArgumentException
        assertThrows(RuntimeException.class, () -> cfg.getOptionalValues("app.mixed", Integer.class), "Conversion failure should propagate an exception");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOptionalValues_nullPropertyType() {
        SmallRyeConfig cfg = buildConfig("app.servers", "a,b");
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("app.servers", null), "Null property type must cause NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getOptionalValues_emptyPropertyName() {
        SmallRyeConfig cfg = buildConfig("", "value");
        // The current implementation does not throw; it simply returns empty.
        Optional<List<String>> optional = cfg.getOptionalValues("", String.class);
        assertFalse(optional.isPresent(), "Empty property name should result in Optional.empty()");
    }
}
