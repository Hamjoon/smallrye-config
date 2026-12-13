package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.HashMap;
import java.util.Optional;
import java.util.function.IntFunction;
import java.util.function.Function;
import org.eclipse.microprofile.config.spi.ConfigSource;
// import java.util.function.Converter;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_4_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // A default config used by the first few tests – individual tests can replace it.
        config = new SmallRyeConfigBuilder().withSources(config("my.prop.1", "10", "my.prop.2", "20", "my.prop.3", "30")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the config instance for GC; not strictly required but keeps the pattern clear.
        config = null;
    }

    /**
     * Builds a {@link SmallRyeConfig} that contains the supplied key/value pairs.
     * The var‑args must be an even number of {@code String}s: key1, value1, key2, value2, …
     */
    private SmallRyeConfig buildConfig(String... keyValues) {
        return new SmallRyeConfigBuilder().withSources(config(keyValues)).build();
    }

    /**
     * Convenience method to create a {@link Converter} from a lambda.
     */
//     private <T> Converter<T> converter(java.util.function.Function<String, T> fn) {
//         return fn::apply;
//     }

    /**
     * Helper that creates a {@link ConfigSource} from an array of key/value strings.
     */
    private ConfigSource config(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Odd number of arguments – must be key/value pairs");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        // Simple ConfigSource implementation based on the supplied map.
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                // The default ordinal used by SmallRye Config for test sources.
                return 100;
            }
        };
    }

    @Test
    void getValuesWithExplicitConverters_returnsCorrectMap() {
        // Obtain converters for Integer keys and values.
        Converter<Integer> keyConverter = config.getConverter(Integer.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        // Invoke the focal method.
        Map<Integer, Integer> result = config.getValues("my.prop", keyConverter, valueConverter);
        // Verify the map contains the expected entries.
        assertEquals(3, result.size(), "Map should contain three entries");
        assertEquals(10, result.get(1));
        assertEquals(20, result.get(2));
        assertEquals(30, result.get(3));
    }

    @Test
    void getValuesWhenPropertyMissing_throwsNoSuchElementException() {
        // Use a property name that does not exist in the config source.
        String missingProperty = "non.existent";
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(NoSuchElementException.class, () -> config.getValues(missingProperty, keyConv, valConv), "Calling getValues on a missing property should throw NoSuchElementException");
    }

    @Test
    void getValuesWithStringConverters_returnsStringKeyMap() {
        // Populate a new config instance that uses string keys and integer values.
        SmallRyeConfig stringKeyConfig = new SmallRyeConfigBuilder().withSources(config("my.map.one", "100", "my.map.two", "200")).build();
        Converter<String> keyConv = stringKeyConfig.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = stringKeyConfig.getConverter(Integer.class).orElseThrow();
        Map<String, Integer> map = stringKeyConfig.getValues("my.map", keyConv, valConv);
        assertEquals(2, map.size());
        assertEquals(100, map.get("one"));
        assertEquals(200, map.get("two"));
    }

    @Test
    void typicalCase_stringKeyIntegerValue() {
        // "app.map" = "one=1,two=2"
        SmallRyeConfig cfg = buildConfig("app.map", "one=1,two=2");
        Converter<String> keyConv = converter(String::trim);
        Converter<Integer> valConv = converter(Integer::valueOf);
        Map<String, Integer> map = cfg.getValues("app.map", keyConv, valConv);
        assertEquals(Map.of("one", 1, "two", 2), map);
    }

    @Test
    void emptyProperty_returnsEmptyMap() {
        SmallRyeConfig cfg = buildConfig("app.empty", "");
        Converter<String> keyConv = converter(String::trim);
        // identity
        Converter<String> valConv = converter(s -> s);
        Map<String, String> map = cfg.getValues("app.empty", keyConv, valConv);
        assertTrue(map.isEmpty(), "Empty property must yield an empty map");
    }

    @Test
    void missingProperty_throwsNoSuchElementException() {
        // no entries at all
        SmallRyeConfig cfg = buildConfig();
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("app.missing", keyConv, valConv));
    }

    @Test
    void nullPropertyName_throwsNullPointerException() {
        SmallRyeConfig cfg = buildConfig("some.prop", "a=b");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(NullPointerException.class, () -> cfg.getValues(null, keyConv, valConv));
    }

    @Test
    void nullKeyConverter_throwsNullPointerException() {
        SmallRyeConfig cfg = buildConfig("app.map", "one=1");
        Converter<String> valConv = converter(String::trim);
        assertThrows(NullPointerException.class, () -> cfg.getValues("app.map", null, valConv));
    }

    @Test
    void nullValueConverter_throwsNullPointerException() {
        SmallRyeConfig cfg = buildConfig("app.map", "one=1");
        Converter<String> keyConv = converter(String::trim);
        assertThrows(NullPointerException.class, () -> cfg.getValues("app.map", keyConv, (Converter<String>) null));
    }

    @Test
    void invalidKey_nonNumericKey_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.invalidKey", "alpha=hello");
        Converter<Integer> keyConv = converter(Integer::valueOf);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.invalidKey", keyConv, valConv));
    }

    @Test
    void invalidValue_nonNumericValue_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.invalidValue", "one=xyz");
        Converter<String> keyConv = converter(String::trim);
        Converter<Integer> valConv = converter(Integer::valueOf);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.invalidValue", keyConv, valConv));
    }

    @Test
    void duplicateKeys_lastOneWins() {
        SmallRyeConfig cfg = buildConfig("app.duplicate", "key=first,key=second");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        Map<String, String> map = cfg.getValues("app.duplicate", keyConv, valConv);
        assertEquals(1, map.size());
        assertEquals("second", map.get("key"));
    }

    @Test
    void indexedMap_allIndexesPresent() {
        SmallRyeConfig cfg = buildConfig("app.indexed[0]", "zero", "app.indexed[1]", "one", "app.indexed[2]", "two");
        Converter<Integer> keyConv = converter(Integer::valueOf);
        Converter<String> valConv = converter(s -> s);
        Map<Integer, String> map = cfg.getValues("app.indexed", keyConv, valConv);
        assertEquals(Map.of(0, "zero", 1, "one", 2, "two"), map);
    }

    @Test
    void spacesAreTrimmedBeforeConversion() {
        SmallRyeConfig cfg = buildConfig("app.map.spaces", "one = 1 , two = 2");
        Converter<String> keyConv = converter(String::trim);
        Converter<Integer> valConv = converter(s -> Integer.valueOf(s.trim()));
        Map<String, Integer> map = cfg.getValues("app.map.spaces", keyConv, valConv);
        assertEquals(Map.of("one", 1, "two", 2), map);
    }

    @Test
    void duplicateSources_higherOrdinalWins() {
        // first source (lower ordinal)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources(config("app.map.duplicateSources", "key=first")).// second source (higher ordinal) – added later
        withSources(config("app.map.duplicateSources", "key=second"));
        SmallRyeConfig cfg = builder.build();
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        Map<String, String> map = cfg.getValues("app.map.duplicateSources", keyConv, valConv);
        assertEquals(Map.of("key", "second"), map);
    }

    @Test
    void keyConverterReturnsNull_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.map.nullKey", "null=value");
        Converter<String> keyConv = converter(s -> "null".equals(s) ? null : s);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.map.nullKey", keyConv, valConv));
    }

    @Test
    void valueConverterReturnsNull_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.map.nullValue", "key=null");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> "null".equals(s) ? null : s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.map.nullValue", keyConv, valConv));
    }

    @Test
    void indexedMapWithGaps_ignoresMissingIndexes() {
        SmallRyeConfig cfg = buildConfig("app.indexed.gapped[0]", "zero", "app.indexed.gapped[2]", "two");
        Converter<Integer> keyConv = converter(Integer::valueOf);
        Converter<String> valConv = converter(s -> s);
        Map<Integer, String> map = cfg.getValues("app.indexed.gapped", keyConv, valConv);
        assertEquals(Map.of(0, "zero", 2, "two"), map);
    }

    @Test
    void indexedMapWithNegativeIndex() {
        SmallRyeConfig cfg = buildConfig("app.indexed.negative[-1]", "neg");
        Converter<Integer> keyConv = converter(Integer::valueOf);
        Converter<String> valConv = converter(s -> s);
        Map<Integer, String> map = cfg.getValues("app.indexed.negative", keyConv, valConv);
        assertEquals(Map.of(-1, "neg"), map);
    }

    @Test
    void trailingComma_isIgnored() {
        SmallRyeConfig cfg = buildConfig("app.map.trailingComma", "one=1,two=2,");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        Map<String, String> map = cfg.getValues("app.map.trailingComma", keyConv, valConv);
        assertEquals(Map.of("one", "1", "two", "2"), map);
    }

    @Test
    void emptyKey_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.map.emptyKey", "=value");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.map.emptyKey", keyConv, valConv));
    }

    @Test
    void emptyPropertyName_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("", "some=thing");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("", keyConv, valConv));
    }

    @Test
    void malformed_missingEquals_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.malformed.missingEquals", "one=1,two");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.malformed.missingEquals", keyConv, valConv));
    }

    @Test
    void malformed_extraEquals_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.malformed.extraEquals", "one=1=extra");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.malformed.extraEquals", keyConv, valConv));
    }

    @Test
    void malformed_leadingComma_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.malformed.leadingComma", ",one=1,two=2");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.malformed.leadingComma", keyConv, valConv));
    }

    @Test
    void malformed_consecutiveCommas_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.malformed.consecutiveCommas", "one=1,,two=2");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.malformed.consecutiveCommas", keyConv, valConv));
    }

    @Test
    void malformed_whitespaceKey_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.malformed.whitespaceKey", "   =value");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.malformed.whitespaceKey", keyConv, valConv));
    }

    @Test
    void malformed_keyConverterThrows_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.malformed.keyConverterThrows", "bad=1");
        Converter<String> keyConv = converter(s -> {
            if ("bad".equals(s)) {
                throw new RuntimeException("boom");
            }
            return s;
        });
        Converter<String> valConv = converter(s -> s);
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.malformed.keyConverterThrows", keyConv, valConv));
    }

    @Test
    void malformed_valueConverterThrows_throwsIllegalArgumentException() {
        SmallRyeConfig cfg = buildConfig("app.malformed.valueConverterThrows", "key=bad");
        Converter<String> keyConv = converter(String::trim);
        Converter<String> valConv = converter(s -> {
            if ("bad".equals(s)) {
                throw new IllegalStateException("oops");
            }
            return s;
        });
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("app.malformed.valueConverterThrows", keyConv, valConv));
    }
}