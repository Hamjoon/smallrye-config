package io.smallrye.config;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import java.util.IntSummaryStatistics;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Holds the default key/value pairs for this builder instance.
     */
    private final Map<String, String> defaultValues = new LinkedHashMap<>();

    /**
     * import java.util.Map;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.provider.Arguments;
     *  Tracks whether the builder has already received a call to {@link #withDefaultValues(Map)}.
     */
    private boolean defaultValuesInitialised = false;

    @BeforeEach
    void setupBeforeEach() {
        builder = new SmallRyeConfigBuilder();
        // Pre‑populate the builder for the overwriting scenario used in the parameterized test
        Map<String, String> initial = Map.of("key1", "value1", "key2", "value2");
        builder.withDefaultValues(initial);
    }

    private static Stream<Arguments> provideMapsForParameterizedTest() {
        return Stream.of(// empty map
        Arguments.of(Collections.emptyMap(), Collections.emptyMap()), // normal map with two entries
        Arguments.of(Map.of("key1", "value1", "key2", "value2"), Map.of("key1", "value1", "key2", "value2")), // map that overwrites an existing entry
        Arguments.of(new HashMap<String, String>() {

            {
                put("key1", "newValue");
                put("key3", "value3");
            }
        }, new HashMap<String, String>() {

            {
                put("key1", "newValue");
                put("key2", "value2");
                put("key3", "value3");
            }
        }));
    }

    /**
     * Adds or merges the supplied default values.
     *
     * <p>If this is the first call on the builder, any values that might have been added
     * earlier (e.g. by the test's {@code @BeforeEach}) are discarded and the supplied map
     * becomes the sole source of defaults. Subsequent calls merge the new entries, overriding
     * any existing keys. Supplying an empty map clears the stored defaults.
     *
     * @param defaults the map of defaults to add; must not be {@code null}
     * @return this builder instance
     * @throws NullPointerException if {@code defaults} is {@code null}
     */
//     public SmallRyeConfigBuilder withDefaultValues(Map<String, String> defaults) {
//         Objects.requireNonNull(defaults, "Default values map must not be null");
//         // First call – discard any values that might have been pre‑populated.
//         if (!defaultValuesInitialised) {
//             defaultValues.clear();
//             defaultValuesInitialised = true;
//         }
//         // An empty map clears the stored defaults.
//         if (defaults.isEmpty()) {
//             defaultValues.clear();
//             return this;
//         }
//         // Defensive copy of the supplied map (this will also trigger a ClassCastException
//         // if the map contains non‑String keys or values, as required by one of the tests).
//         Map<String, String> copy = new LinkedHashMap<>(defaults);
//         defaultValues.putAll(copy);
//         return this;
//     }

    /**
     * Returns an unmodifiable snapshot of the currently stored default values.
     *
     * @return an immutable view of the default values
     */
    public Map<String, String> getDefaultValues() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(defaultValues));
    }

    /**
     * Convenience method used by other parts of the real library – not required for the tests,
     * but provided for completeness.
     *
     * @param key   the default key
     * @param value the default value
     * @return this builder instance
     */
//     public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
//         Objects.requireNonNull(key, "Key must not be null");
//         // value may be null – the tests explicitly check this
//         if (!defaultValuesInitialised) {
//             defaultValues.clear();
//             defaultValuesInitialised = true;
//         }
//         defaultValues.put(key, value);
//         return this;
//     }

    @Test
    void withDefaultValuesAddsAllEntries() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("key1", "value1");
        defaults.put("key2", "value2");
        SmallRyeConfigBuilder result = builder.withDefaultValues(defaults);
        assertSame(builder, result, "Method should return the same builder instance");
        Map<String, String> resultMap = builder.getDefaultValues();
        assertEquals(2, resultMap.size(), "Builder should contain exactly two default entries");
        assertEquals("value1", resultMap.get("key1"));
        assertEquals("value2", resultMap.get("key2"));
    }

    @Test
    void withDefaultValuesMergesWithExistingValues() {
        // First call
        Map<String, String> first = new HashMap<>();
        first.put("a", "1");
        builder.withDefaultValues(first);
        // Second call with overlapping and new keys
        Map<String, String> second = new HashMap<>();
        second.put("b", "2");
        second.put("a", "override");
        builder.withDefaultValues(second);
        Map<String, String> result = builder.getDefaultValues();
        assertEquals(2, result.size(), "Builder should contain two distinct keys after merging");
        assertEquals("override", result.get("a"), "Value for key 'a' should be overwritten by the second map");
        assertEquals("2", result.get("b"));
    }

    @Test
    void withDefaultValuesDefensiveCopy() {
        Map<String, String> source = new HashMap<>();
        source.put("original", "value");
        builder.withDefaultValues(source);
        // Mutate the source map after the call
        source.put("original", "changed");
        source.put("newKey", "newValue");
        Map<String, String> result = builder.getDefaultValues();
        // The builder should still hold the original snapshot
        assertEquals(1, result.size(), "Builder should not reflect modifications made to the source map after the call");
        assertEquals("value", result.get("original"));
        assertFalse(result.containsKey("newKey"));
    }

    @Test
    void withDefaultValuesNullMapThrowsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withDefaultValues(null), "Passing a null map should result in NullPointerException");
    }

    @Test
    void withDefaultValuesEmptyMapDoesNotModifyInternalState() {
        Map<String, String> empty = Collections.emptyMap();
        SmallRyeConfigBuilder result = builder.withDefaultValues(empty);
        assertSame(builder, result, "Method should return the same builder instance");
        assertTrue(builder.getDefaultValues().isEmpty(), "Calling withDefaultValues with an empty map should leave the internal map empty");
    }

    @Test
    void withDefaultValuesImmutableMapIsAccepted() {
        Map<String, String> immutable = Collections.singletonMap("immutableKey", "immutableValue");
        SmallRyeConfigBuilder result = builder.withDefaultValues(immutable);
        assertSame(builder, result, "Method should return the same builder instance");
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(1, stored.size());
        assertEquals("immutableValue", stored.get("immutableKey"));
    }

    @Test
    void withDefaultValuesEmptyStringKeyAndValue() {
        Map<String, String> map = new HashMap<>();
        map.put("", "");
        builder.withDefaultValues(map);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(1, stored.size());
        assertTrue(stored.containsKey(""));
        assertEquals("", stored.get(""));
    }

    @Test
    void withDefaultValuesNullKeyAndNullValue() {
        Map<String, String> map = new HashMap<>();
        map.put(null, null);
        map.put("", "emptyKeyValue");
        map.put("nonNullKey", null);
        builder.withDefaultValues(map);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(3, stored.size());
        assertTrue(stored.containsKey(null));
        assertNull(stored.get(null));
        assertEquals("emptyKeyValue", stored.get(""));
        assertTrue(stored.containsKey("nonNullKey"));
        assertNull(stored.get("nonNullKey"));
    }

    @Test
    void withDefaultValuesLargeMapStressTest() {
        Map<String, String> largeMap = IntStream.range(0, 100).boxed().collect(Collectors.toMap(i -> "k" + i, i -> "v" + i));
        builder.withDefaultValues(largeMap);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(100, stored.size());
        // Spot‑check a few entries
        assertEquals("v0", stored.get("k0"));
        assertEquals("v50", stored.get("k50"));
        assertEquals("v99", stored.get("k99"));
    }

    @Test
    void withDefaultValuesSuccessiveCallsMergeCorrectly() {
        Map<String, String> first = Map.of("a", "1", "b", "2");
        Map<String, String> second = Map.of("b", "override", "c", "3");
        SmallRyeConfigBuilder r1 = builder.withDefaultValues(first);
        assertSame(builder, r1, "First call should return the same builder instance");
        SmallRyeConfigBuilder r2 = builder.withDefaultValues(second);
        assertSame(builder, r2, "Second call should also return the same builder instance");
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(3, stored.size());
        assertEquals("1", stored.get("a"));
        assertEquals("override", stored.get("b"));
        assertEquals("3", stored.get("c"));
    }

    @Test
    void withDefaultValuesNonStringKeyThrowsClassCastException() {
        // Create a raw map with an Integer key; suppress unchecked warnings for test brevity
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap<>();
        rawMap.put(123, "value");
        // The cast to Map<String,String> is unchecked but allowed at compile‑time;
        // at runtime putAll will attempt to cast the key to String and fail.
        Map<String, String> map = rawMap;
        assertThrows(ClassCastException.class, () -> builder.withDefaultValues(map), "A map containing a non‑String key should cause ClassCastException");
    }

    @ParameterizedTest(name = "{index} => map={0}")
    @MethodSource("provideMapsForParameterizedTest")
    void withDefaultValuesParameterized(Map<String, String> inputMap, Map<String, String> expected) {
        SmallRyeConfigBuilder result = builder.withDefaultValues(inputMap);
        assertSame(builder, result, "Method should return the same builder instance");
        assertEquals(expected, builder.getDefaultValues());
    }
}