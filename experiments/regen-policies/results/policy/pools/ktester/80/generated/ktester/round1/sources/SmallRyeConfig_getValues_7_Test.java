package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.NoSuchElementException;
import org.mockito.Mockito;
import org.junit.jupiter.api.extension.ExtendWith;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_7_Test {

    /**
     * Identity converter for {@link String}.
     */
    private static final Converter<String> STRING_IDENTITY = value -> value;

    /**
     * Converter that lower‑cases the incoming string.
     */
    private static final class LowerCaseConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value.toLowerCase();
        }
    }

    /**
     * Converter that adds a fixed prefix to the incoming string.
     */
    private static final class PrefixAddingConverter implements Converter<String> {

        private final String prefix;

        PrefixAddingConverter(String prefix) {
            this.prefix = prefix;
        }

        @Override
        public String convert(String value) {
            return prefix + value;
        }
    }

    /**
     * Converter that always throws a {@link RuntimeException} with the supplied message.
     */
    private static final class ThrowingConverter<T> implements Converter<T> {

        private final String message;

        ThrowingConverter(String message) {
            this.message = message;
        }

        @Override
        public T convert(String value) {
            throw new RuntimeException(message);
        }
    }

    /**
     * Helper that builds a {@link ConfigSource} from an even number of key/value strings.
     */
    private static ConfigSource config(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String key) {
                return map.get(key);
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

    /**
     * Verify that the fallback path (using {@code getMapKeys}) correctly builds a map
     * when individual indexed properties are present.
     */
    @Test
    void getValues_fallbackFromMapKeys_success() {
        // Arrange
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.key1", "10", "my.map.key2", "20")).build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        // Act
        Map<String, Integer> result = config.getValues("my.map", keyConverter, valueConverter, (IntFunction<Map<String, Integer>>) size -> new HashMap<>(size));
        // Assert
        assertEquals(2, result.size(), "Result map should contain two entries");
        assertEquals(Integer.valueOf(10), result.get("key1"));
        assertEquals(Integer.valueOf(20), result.get("key2"));
    }

    /**
     * Verify that a {@link NoSuchElementException} is thrown when the requested map
     * does not exist and there are no map keys to fallback to.
     */
    @Test
    void getValues_missingProperty_throwsNoSuchElementException() {
        // Arrange
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        // Act & Assert
        NoSuchElementException thrown = assertThrows(NoSuchElementException.class, () -> {
            config.getValues("non.existent.map", keyConverter, valueConverter, (IntFunction<Map<String, Integer>>) HashMap::new);
        });
        assertTrue(thrown.getMessage().contains("non.existent.map"), "Exception message should contain the missing property name");
    }

    /* --------------------------------------------------------------------- *
     *  1. Direct conversion success (no exception)
     * --------------------------------------------------------------------- */
    @Test
    void getValues_directConversion_success() {
        // Arrange
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
        SmallRyeConfig config = Mockito.spy(realConfig);
        Map<String, String> expectedMap = new HashMap<>();
        expectedMap.put("a", "1");
        expectedMap.put("b", "2");
        // Stub the overload that takes a Converter
        Mockito.doReturn(expectedMap).when(config).getValue(Mockito.eq("my.map"), (Converter<Map<String, String>>) Mockito.any());
        // Act
        Map<String, String> result = config.getValues("my.map", STRING_IDENTITY, STRING_IDENTITY, (IntFunction<Map<String, String>>) HashMap::new);
        // Assert
        assertEquals(expectedMap, result, "The map returned by the direct conversion path should match the stubbed value");
    }

    /* --------------------------------------------------------------------- *
     *  4. Map keys present – build map from indexed keys (identity converters)
     * --------------------------------------------------------------------- */
    @Test
    void getValues_mapKeysPresent_buildMap_success() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("indexed.map.key1", "val1", "indexed.map.key2", "val2")).build();
        Map<String, String> result = config.getValues("indexed.map", STRING_IDENTITY, STRING_IDENTITY, (IntFunction<Map<String, String>>) size -> new HashMap<>(size));
        assertEquals(2, result.size());
        assertEquals("val1", result.get("key1"));
        assertEquals("val2", result.get("key2"));
    }

    /* --------------------------------------------------------------------- *
     *  5. Key conversion failure propagates exception
     * --------------------------------------------------------------------- */
    @Test
    void getValues_keyConversionFailure_propagatesException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("indexed.map.k1", "v1", "indexed.map.k2", "v2")).build();
        Converter<String> badKeyConverter = new ThrowingConverter<>("badKey");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            config.getValues("indexed.map", badKeyConverter, STRING_IDENTITY, (IntFunction<Map<String, String>>) HashMap::new);
        });
        assertEquals("badKey", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  6. Value conversion failure propagates exception
     * --------------------------------------------------------------------- */
    @Test
    void getValues_valueConversionFailure_propagatesException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("indexed.map.k1", "v1", "indexed.map.k2", "v2")).build();
        Converter<String> badValueConverter = new ThrowingConverter<>("badValue");
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> {
            config.getValues("indexed.map", STRING_IDENTITY, badValueConverter, (IntFunction<Map<String, String>>) HashMap::new);
        });
        assertEquals("badValue", thrown.getMessage());
    }

    /* --------------------------------------------------------------------- *
     *  7. Unmodifiable mapFactory causes UnsupportedOperationException
     * --------------------------------------------------------------------- */
    @Test
    void getValues_unmodifiableMapFactory_throwsUnsupportedOperationException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("indexed.map.k1", "v1")).build();
        IntFunction<Map<String, String>> unmodifiableFactory = size -> Collections.unmodifiableMap(new HashMap<>(size));
        UnsupportedOperationException thrown = assertThrows(UnsupportedOperationException.class, () -> {
            config.getValues("indexed.map", STRING_IDENTITY, STRING_IDENTITY, unmodifiableFactory);
        });
        assertNotNull(thrown);
    }

    /* --------------------------------------------------------------------- *
     *  8. Duplicate keys after conversion – last entry wins
     * --------------------------------------------------------------------- */
    @Test
    void getValues_duplicateKeysAfterConversion_lastEntryWins() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("indexed.map.A", "val1", "indexed.map.a", "val2")).build();
        Map<String, String> result = config.getValues("indexed.map", new LowerCaseConverter(), STRING_IDENTITY, (IntFunction<Map<String, String>>) HashMap::new);
        assertEquals(1, result.size(), "Only one key should remain after conversion");
        assertEquals("val2", result.get("a"), "The second entry should overwrite the first");
    }

    /* --------------------------------------------------------------------- *
     *  9. Null mapFactory leads to NullPointerException
     * --------------------------------------------------------------------- */
    @Test
    void getValues_nullMapFactory_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.key", "value")).build();
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> {
            config.getValues("my.map", STRING_IDENTITY, STRING_IDENTITY, null);
        });
        assertNotNull(thrown);
    }

    /* --------------------------------------------------------------------- *
     * 10. Null keyConverter leads to NullPointerException
     * --------------------------------------------------------------------- */
    @Test
    void getValues_nullKeyConverter_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.key", "value")).build();
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> {
            config.getValues("my.map", null, STRING_IDENTITY, (IntFunction<Map<String, String>>) HashMap::new);
        });
        assertNotNull(thrown);
    }

    /* --------------------------------------------------------------------- *
     * 11. MapFactory size zero but mapKeys non‑empty – map still populated
     * --------------------------------------------------------------------- */
    @Test
    void getValues_mapFactoryZeroSize_mapPopulated() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("indexed.map.k1", "v1", "indexed.map.k2", "v2")).build();
        Map<String, String> result = config.getValues("indexed.map", STRING_IDENTITY, STRING_IDENTITY, size -> new HashMap<>(0));
        assertEquals(2, result.size());
        assertEquals("v1", result.get("k1"));
        assertEquals("v2", result.get("k2"));
    }

    /* --------------------------------------------------------------------- *
     * 12. Value conversion using custom Converter class (prefix adding)
     * --------------------------------------------------------------------- */
    @Test
    void getValues_customValueConverter_prefixAdded() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("indexed.map.k1", "v1", "indexed.map.k2", "v2")).build();
        Converter<String> prefixConverter = new PrefixAddingConverter("pre-");
        Map<String, String> result = config.getValues("indexed.map", STRING_IDENTITY, prefixConverter, (IntFunction<Map<String, String>>) HashMap::new);
        assertEquals(2, result.size());
        assertEquals("pre-v1", result.get("k1"));
        assertEquals("pre-v2", result.get("k2"));
    }

    /* --------------------------------------------------------------------- *
     * 13. Null name parameter leads to NullPointerException
     * --------------------------------------------------------------------- */
    @Test
    void getValues_nullName_throwsNullPointerException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("any.key", "value")).build();
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> {
            config.getValues(null, STRING_IDENTITY, STRING_IDENTITY, (IntFunction<Map<String, String>>) HashMap::new);
        });
        assertNotNull(thrown);
    }
}
