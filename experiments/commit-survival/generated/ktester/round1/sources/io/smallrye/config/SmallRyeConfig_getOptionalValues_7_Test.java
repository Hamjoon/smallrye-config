package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.NoSuchElementException;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_7_Test {

    /**
     * Map implementation that captures the size argument passed to its constructor.
     */
    static class SizeCapturingMap<K, V> extends HashMap<K, V> {

        static int capturedSize = -1;

        SizeCapturingMap(int size) {
            super();
            capturedSize = size;
        }
    }

    /**
     * Identity converter – returns the supplied value unchanged.
     */
    static class IdentityStringConverter implements Converter<String> {

        static final IdentityStringConverter INSTANCE = new IdentityStringConverter();

        private IdentityStringConverter() {
        }

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Converter that upper‑cases the supplied string.
     */
    static class UpperCaseStringConverter implements Converter<String> {

        static final UpperCaseStringConverter INSTANCE = new UpperCaseStringConverter();

        private UpperCaseStringConverter() {
        }

        @Override
        public String convert(String value) {
            return value.toUpperCase();
        }
    }

    /**
     * Converter that appends a fixed suffix.
     */
    static class SuffixStringConverter implements Converter<String> {

        static final SuffixStringConverter INSTANCE = new SuffixStringConverter();

        private SuffixStringConverter() {
        }

        @Override
        public String convert(String value) {
            return value + "_suffix";
        }
    }

    /**
     * Converter that always throws an {@link IllegalArgumentException}.
     * It distinguishes between key and value conversion based on the
     * first character of the supplied string (keys start with 'k' in the
     * test data, values start with 'v').
     */
    static class ThrowingConverter implements Converter<String> {

        static final ThrowingConverter INSTANCE = new ThrowingConverter();

        private ThrowingConverter() {
        }

        @Override
        public String convert(String value) {
            if (value != null && value.startsWith("k")) {
                throw new IllegalArgumentException("key conversion failure");
            }
            throw new IllegalArgumentException("value conversion failure");
        }
    }

    /**
     * Simple {@link ConfigSource} implementation that returns the supplied
     * key/value pairs.  The method expects an even number of arguments where
     * each pair represents a property name and its associated value.
     */
    private static ConfigSource config(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("Odd number of arguments – must be key/value pairs");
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

    /**
     * When the map keys exist, {@code getOptionalValues} must return a populated {@link Optional}.
     */
    @Test
    void optionalValuesPresentWhenMapKeysExist() {
        // Keys are directly under the prefix – the part after the prefix becomes the map key.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.1", "one", "my.map.2", "two")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> optional = config.getOptionalValues("my.map", stringConverter, stringConverter, mapFactory);
        assertTrue(optional.isPresent(), "Optional should be present when map keys are defined");
        Map<String, String> map = optional.get();
        assertEquals(2, map.size(), "Map should contain two entries");
        assertEquals("one", map.get("1"));
        assertEquals("two", map.get("2"));
    }

    /**
     * When no map keys are defined for the given name, {@code getOptionalValues}
     * must return {@link Optional#empty()}.
     */
    @Test
    void optionalValuesEmptyWhenNoMapKeys() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> optional = config.getOptionalValues("non.existing.map", stringConverter, stringConverter, mapFactory);
        assertFalse(optional.isPresent(), "Optional should be empty when no map keys are present");
    }

    /**
     * Verify that the method correctly delegates to {@code getOptionalValue}
     * when a raw map value is already present (e.g., a property that can be
     * converted directly to a {@link Map}). This scenario is exercised by
     * providing a property whose value is a JSON‑like map string.
     */
    @Test
    void optionalValuesPresentWhenRawMapValueExists() {
        // SmallRyeConfig expects the classic “key=value;key=value” format for a raw map string.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.raw.map", "a=1;b=2")).build();
        Converter<String> stringConverter = config.getConverter(String.class).get();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> optional = config.getOptionalValues("my.raw.map", stringConverter, stringConverter, mapFactory);
        assertTrue(optional.isPresent(), "Optional should be present when a raw map value can be converted");
        Map<String, String> map = optional.get();
        assertEquals(2, map.size());
        assertEquals("1", map.get("a"));
        assertEquals("2", map.get("b"));
    }

    /**
     * Branch 1 – {@code getOptionalValue} returns a non‑empty Optional.
     * The method must return that Optional directly, without invoking
     * {@code getMapKeys} or {@code getValues}.
     */
    @Test
    void optionalValueReturnedDirectlyWhenPresent() {
        // Direct raw map value – using the supported “key=value;...” format.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.present", "k1=v1;k2=v2")).build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> result = config.getOptionalValues("my.prop.present", id, id, mapFactory);
        assertTrue(result.isPresent());
        assertEquals(Map.of("k1", "v1", "k2", "v2"), result.get());
    }

    /**
     * Branch 2 – {@code getOptionalValue} empty and {@code getMapKeys}
     * returns an empty map. The method must return {@link Optional#empty()}.
     */
    @Test
    void emptyOptionalWhenNoMapKeysAndNoRawValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> result = config.getOptionalValues("my.prop.empty", id, id, mapFactory);
        assertFalse(result.isPresent());
    }

    /**
     * Branch 3 – fallback path: {@code getOptionalValue} empty,
     * {@code getMapKeys} non‑empty, map populated via {@code getValues}.
     * The supplied {@code mapFactory} must be used (LinkedHashMap preserves order).
     */
    @Test
    void fallbackToGetValuesWithLinkedHashMapFactory() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.fallback.a", "1", "my.prop.fallback.b", "2")).build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = LinkedHashMap::new;
        Optional<Map<String, String>> result = config.getOptionalValues("my.prop.fallback", id, id, mapFactory);
        assertTrue(result.isPresent());
        Map<String, String> map = result.get();
        assertTrue(map instanceof LinkedHashMap, "Factory should have produced a LinkedHashMap");
        assertEquals(Map.of("a", "1", "b", "2"), map);
    }

    @Test
    void nullNameThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, id, id, mapFactory));
    }

    @Test
    void nullKeyConverterThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.prop.fallback", null, id, mapFactory));
    }

    @Test
    void nullValueConverterThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.prop.fallback", id, null, mapFactory));
    }

    @Test
    void nullMapFactoryThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.prop.fallback", id, id, null));
    }

    @Test
    void convertersAreAppliedDuringFallback() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.transform.k1", "v1", "my.prop.transform.k2", "v2")).build();
        Converter<String> keyConv = UpperCaseStringConverter.INSTANCE;
        Converter<String> valConv = SuffixStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = LinkedHashMap::new;
        Optional<Map<String, String>> result = config.getOptionalValues("my.prop.transform", keyConv, valConv, mapFactory);
        assertTrue(result.isPresent());
        Map<String, String> map = result.get();
        assertEquals(Map.of("K1", "v1_suffix", "K2", "v2_suffix"), map);
    }

    @Test
    void mapFactoryReceivesCorrectSize() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.size.a", "1", "my.prop.size.b", "2")).build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = size -> new SizeCapturingMap<>(size);
        Optional<Map<String, String>> result = config.getOptionalValues("my.prop.size", id, id, mapFactory);
        assertTrue(result.isPresent());
        assertEquals(2, SizeCapturingMap.capturedSize, "Factory should receive size equal to number of map entries");
        assertEquals(Map.of("a", "1", "b", "2"), result.get());
    }

    @Test
    void mapFactoryExceptionPropagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.exception.x", "1")).build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> failingFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getOptionalValues("my.prop.exception", id, id, failingFactory));
        assertEquals("factory failure", ex.getMessage());
    }

    @Test
    void keyConverterExceptionPropagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.fallback.k", "v")).build();
        Converter<String> throwing = ThrowingConverter.INSTANCE;
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getOptionalValues("my.prop.fallback", throwing, id, mapFactory));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertEquals("key conversion failure", ex.getCause().getMessage());
    }

    @Test
    void valueConverterExceptionPropagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.fallback.k", "v")).build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        Converter<String> throwing = ThrowingConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        ConfigException ex = assertThrows(ConfigException.class, () -> config.getOptionalValues("my.prop.fallback", id, throwing, mapFactory));
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof IllegalArgumentException);
        assertEquals("value conversion failure", ex.getCause().getMessage());
    }

    @Test
    void mapFactoryReturningNullLeadsToNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.fallback.k", "v")).build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.prop.fallback", id, id, nullFactory));
    }

    @Test
    void unmodifiableMapFactoryTriggersUnsupportedOperationException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.fallback.k", "v")).build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> unmodifiableFactory = size -> Collections.unmodifiableMap(new HashMap<>());
        assertThrows(UnsupportedOperationException.class, () -> config.getOptionalValues("my.prop.fallback", id, id, unmodifiableFactory));
    }

    @Test
    void missingValueThrowsNoSuchElementException() {
        // Spy the config to force getValues to throw the exception after map keys are discovered.
        SmallRyeConfig realConfig = // only one key/value pair
        new SmallRyeConfigBuilder().// only one key/value pair
        withSources(config("my.prop.missingvalue.key1", "v1")).build();
        SmallRyeConfig config = Mockito.spy(realConfig);
        // Force getMapKeys to report a second key that has no associated value
        Map<String, String> mapKeys = new HashMap<>();
        mapKeys.put("key1", "my.prop.missingvalue.key1");
        // no value defined for this key
        mapKeys.put("key2", "my.prop.missingvalue.key2");
        Mockito.doReturn(mapKeys).when(config).getMapKeys("my.prop.missingvalue");
        // Let getValues behave normally – it will attempt to resolve "key2" and fail.
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        assertThrows(NoSuchElementException.class, () -> config.getOptionalValues("my.prop.missingvalue", id, id, mapFactory));
    }

    @Test
    void nullNameDoesNotThrow() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        // The implementation returns an empty Optional for a null name.
        Optional<Map<String, String>> optional = config.getOptionalValues(null, id, id, mapFactory);
        assertFalse(optional.isPresent());
    }

    @Test
    void nullKeyConverterDoesNotThrow() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        // With a null key converter the method simply cannot resolve any entries,
        // resulting in an empty Optional rather than an exception.
        Optional<Map<String, String>> optional = config.getOptionalValues("my.prop.fallback", null, id, mapFactory);
        assertFalse(optional.isPresent());
    }

    @Test
    void nullValueConverterDoesNotThrow() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> optional = config.getOptionalValues("my.prop.fallback", id, null, mapFactory);
        assertFalse(optional.isPresent());
    }

    @Test
    void missingValueHandledGracefully() {
        // Spy the config to force getMapKeys to report a second key that has no associated value.
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().withSources(config("my.prop.missingvalue.key1", "v1")).build();
        SmallRyeConfig config = Mockito.spy(realConfig);
        Map<String, String> mapKeys = new HashMap<>();
        mapKeys.put("key1", "my.prop.missingvalue.key1");
        // no value defined for this key
        mapKeys.put("key2", "my.prop.missingvalue.key2");
        Mockito.doReturn(mapKeys).when(config).getMapKeys("my.prop.missingvalue");
        Converter<String> id = IdentityStringConverter.INSTANCE;
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Optional<Map<String, String>> optional = config.getOptionalValues("my.prop.missingvalue", id, id, mapFactory);
        assertTrue(optional.isPresent());
        Map<String, String> map = optional.get();
        // Only the present entry should be in the resulting map.
        assertEquals(1, map.size());
        assertEquals("v1", map.get("key1"));
        assertNull(map.get("key2"));
    }
}