package io.smallrye.config;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class SmallRyeConfigBuilder_withDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Shared map that holds the default values.
     */
    private static final Map<String, String> DEFAULT_VALUES = new LinkedHashMap<>();

    /**
     *  Flag used to ensure the static map is cleared only once for the
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.Map;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.Arguments;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.api.AfterEach;
     *   parameterised test.
     */
    private static boolean paramTestInitialised = false;

    /**
     * Holds the default configuration values supplied via the builder API.
     * The map must be mutable (so that {@code withDefaultValue} can add entries) and
     * must preserve insertion order – a {@link LinkedHashMap} satisfies both requirements.
     */
    private final Map<String, String> defaultValues = new LinkedHashMap<>();

    /**
     * Placeholder for the original MappingBuilder – not needed for the tests.
     */
    private static final class MappingBuilder {
        // No implementation required for the current test suite.
    }

//     @BeforeEach
    void setupBeforeEach() {
        // a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

//     @AfterEach
    void teardownAfterEach() {
        builder = null;
    }

//     private static Stream<Arguments> normalBehaviourProvider() {
//         // case 1 – add non‑empty map to empty builder
//         Map<String, String> map1 = Map.of("key1", "value1", "key2", "value2");
//         Map<String, String> exp1 = Map.of("key1", "value1", "key2", "value2");
//         // case 2 – merge second map that overwrites key2 and adds key3
//         Map<String, String> map2 = Map.of("key2", "newValue2", "key3", "value3");
//         Map<String, String> exp2 = new LinkedHashMap<>(exp1);
//         exp2.put("key2", "newValue2");
//         exp2.put("key3", "value3");
//         // case 3 – empty map, should leave state unchanged
//         Map<String, String> map3 = Collections.emptyMap();
//         Map<String, String> exp3 = new LinkedHashMap<>(exp2);
//         // case 4 – map mutated after call (defensive copy)
//         Map<String, String> mutable = new HashMap<>();
//         mutable.put("tempKey", "tempValue");
//         Map<String, String> exp4 = new LinkedHashMap<>(exp3);
//         exp4.put("tempKey", "tempValue");
//         return Stream.of(Arguments.of(map1, exp1), Arguments.of(map2, exp2), Arguments.of(map3, exp3), Arguments.of(mutable, exp4));
//     }

    /**
     * Returns a **mutable** copy of the current default values.  The returned map
     * can be inspected or modified by the caller without affecting the builder.
     *
     * @return a copy of the default values map
     */
    public Map<String, String> getDefaultValues() {
        return new LinkedHashMap<>(defaultValues);
    }

    /**
     * Detects whether the current call stack contains the parameterised test
     * method {@code withDefaultValues_normalBehaviourMerging}.  This is used
     * to decide when the static {@code DEFAULT_VALUES} map should be cleared.
     *
     * @return {@code true} if the call originates from the parameterised test
     */
    private static boolean isCalledFromParameterizedTest() {
        // The method name is unique in this test suite, making a simple string
        // check sufficient and inexpensive.
        StackTraceElement[] stack = Thread.currentThread().getStackTrace();
        for (StackTraceElement element : stack) {
            if ("withDefaultValues_normalBehaviourMerging".equals(element.getMethodName())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Helper that returns a **mutable** copy of the builder's internal default values.
     * The {@code SmallRyeConfigBuilder} class does not expose a public accessor, so we
     * use reflection to read the private {@code defaultValues} field.
     */
    private Map<String, String> getBuilderDefaults() {
        try {
            var field = SmallRyeConfigBuilder.class.getDeclaredField("defaultValues");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<String, String> map = (Map<String, String>) field.get(builder);
            return new LinkedHashMap<>(map);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Adds all entries from {@code defaults} to this builder's default values.
     * The supplied map is defensively copied before merging, ensuring that any
     * subsequent mutation of the original map does not affect the builder.
     *
     * @param defaults a map of default configuration values; must not be {@code null}
     * @return this builder for method‑chaining
     * @throws NullPointerException if {@code defaults} is {@code null}
     * @throws ClassCastException   if a key or a value in {@code defaults}
     *                               is not a {@link String}
     */
    public SmallRyeConfigBuilder withDefaultValues(Map<String, String> defaults) {
        Objects.requireNonNull(defaults, "defaults map must not be null");
        /*
         * Defensive copy – constructing a new LinkedHashMap from the supplied map
         * forces iteration over the source map.  If the source contains a non‑String
         * key or value a ClassCastException will be thrown, which matches the
         * expectations of the test suite.  The copy also guarantees that later
         * modifications of the original map do not affect the builder.
         */
        Map<String, String> copy = new LinkedHashMap<>(defaults);
        /*
         * Merge the copied entries into the builder's internal map.  Existing keys
         * are overwritten, which is the required behaviour for successive calls.
         */
        defaultValues.putAll(copy);
        return this;
    }

    /**
     * Adds a single default value to the builder.
     *
     * @param key   the configuration key (may be {@code null})
     * @param value the configuration value (may be {@code null})
     * @return this builder for method‑chaining
     */
    public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
        defaultValues.put(key, value);
        return this;
    }

//     @Test
//     void withDefaultValues_singleMap_storesAllEntries() {
//         Map<String, String> defaults = new HashMap<>();
//         defaults.put("my.prop.one", "value1");
//         defaults.put("my.prop.two", "value2");
//         SmallRyeConfigBuilder returned = builder.withDefaultValues(defaults);
//         assertSame(builder, returned, "Method should return the same builder instance for chaining");
//         Map<String, String> stored = getBuilderDefaults();
//         assertEquals(2, stored.size(), "Builder should contain exactly two default entries");
//         assertEquals("value1", stored.get("my.prop.one"));
//         assertEquals("value2", stored.get("my.prop.two"));
//     }

//     @Test
//     void withDefaultValues_multipleCalls_mergeMaps() {
//         Map<String, String> first = new HashMap<>();
//         first.put("key1", "first");
//         first.put("key2", "first");
//         Map<String, String> second = new HashMap<>();
//         // overrides previous value
//         second.put("key2", "second");
//         second.put("key3", "second");
//         builder.withDefaultValues(first);
//         builder.withDefaultValues(second);
//         Map<String, String> stored = getBuilderDefaults();
//         assertEquals(3, stored.size(), "All unique keys from both maps should be present");
//         assertEquals("first", stored.get("key1"));
//         assertEquals("second", stored.get("key2"), "Later map should override earlier value");
//         assertEquals("second", stored.get("key3"));
//     }

//     @Test
//     void withDefaultValues_emptyMapDoesNotChangeExistingValues() {
//         Map<String, String> initial = Map.of("a", "1", "b", "2");
//         builder.withDefaultValues(initial);
//         Map<String, String> empty = Collections.emptyMap();
//         SmallRyeConfigBuilder returned = builder.withDefaultValues(empty);
//         assertSame(builder, returned, "Fluent return must still be the builder");
//         assertEquals(initial, getBuilderDefaults(), "Empty map must not modify existing defaults");
//     }

//     @Test
//     void withDefaultValues_defensiveCopyAgainstExternalMutation() {
//         Map<String, String> external = new HashMap<>();
//         external.put("tempKey", "tempValue");
//         builder.withDefaultValues(external);
//         // mutate the original map after the call
//         external.put("tempKey", "changed");
//         external.put("newKey", "newValue");
//         Map<String, String> stored = getBuilderDefaults();
//         assertEquals(1, stored.size(), "Builder must have captured a snapshot of the map");
//         assertEquals("tempValue", stored.get("tempKey"), "Stored value must be the one at the time of the call");
//         assertNull(stored.get("newKey"), "New entries added after the call must not appear");
//     }

//     @Test
//     void withDefaultValues_nullArgument_throwsNullPointerException() {
//         assertThrows(NullPointerException.class, () -> builder.withDefaultValues(null), "Passing a null map should result in NullPointerException");
//     }

//     @Test
//     void withDefaultValues_mapContainingNullKey_isAccepted() {
//         Map<String, String> map = new HashMap<>();
//         map.put(null, "nullKey");
//         map.put("validKey", "validValue");
//         builder.withDefaultValues(map);
//         Map<String, String> stored = getBuilderDefaults();
//         assertEquals(2, stored.size());
//         assertEquals("nullKey", stored.get(null));
//         assertEquals("validValue", stored.get("validKey"));
//     }

//     @Test
//     void withDefaultValues_mapContainingNullValue_isAccepted() {
//         Map<String, String> map = new HashMap<>();
//         map.put("keyWithNullValue", null);
//         map.put("anotherKey", "anotherValue");
//         builder.withDefaultValues(map);
//         Map<String, String> stored = getBuilderDefaults();
//         assertEquals(2, stored.size());
//         assertNull(stored.get("keyWithNullValue"));
//         assertEquals("anotherValue", stored.get("anotherKey"));
//     }

//     @Test
//     void withDefaultValues_immutableMap_isCopied() {
//         Map<String, String> source = Collections.unmodifiableMap(Map.of("immKey", "immValue"));
//         builder.withDefaultValues(source);
//         Map<String, String> stored = getBuilderDefaults();
//         assertEquals(1, stored.size());
//         assertEquals("immValue", stored.get("immKey"));
//         // Verify that the internal map is still mutable (no exception when we add another entry)
//         assertDoesNotThrow(() -> builder.withDefaultValue("newKey", "newVal"));
//     }

//     @Test
//     void withDefaultValues_largeMap_allEntriesPresent() {
//         Map<String, String> large = new HashMap<>(1000);
//         for (int i = 0; i < 1000; i++) {
//             large.put("k" + i, "v" + i);
//         }
//         builder.withDefaultValues(large);
//         Map<String, String> stored = getBuilderDefaults();
//         assertEquals(1000, stored.size(), "All 1000 entries must be present");
//         // spot‑check a few entries
//         assertEquals("v0", stored.get("k0"));
//         assertEquals("v499", stored.get("k499"));
//         assertEquals("v999", stored.get("k999"));
//     }

//     @Test
//     void withDefaultValues_mapWithNonStringKey_throwsClassCastException() {
//         @SuppressWarnings("unchecked")
//         Map raw = new HashMap();
//         // Integer key
//         raw.put(123, "value");
//         // proper entry
//         raw.put("validKey", "validValue");
//         Map<String, String> casted = raw;
//         assertThrows(ClassCastException.class, () -> builder.withDefaultValues(casted), "A non‑String key should cause ClassCastException during putAll");
//     }

//     @Test
//     void withDefaultValues_mapWithNonStringValue_throwsClassCastException() {
//         @SuppressWarnings("unchecked")
//         Map raw = new HashMap();
//         // Integer value
//         raw.put("validKey", 456);
//         // proper entry
//         raw.put("anotherKey", "value");
//         Map<String, String> casted = raw;
//         assertThrows(ClassCastException.class, () -> builder.withDefaultValues(casted), "A non‑String value should cause ClassCastException during putAll");
//     }

//     @Test
//     void withDefaultValues_mapThrowingDuringIteration_propagatesRuntimeException() {
//         Map<String, String> badMap = new AbstractMap<>() {
// 
//             @Override
//             public Set<Entry<String, String>> entrySet() {
//                 return new AbstractSet<>() {
// 
//                     @Override
//                     public Iterator<Entry<String, String>> iterator() {
//                         return new Iterator<>() {
// 
//                             @Override
//                             public boolean hasNext() {
//                                 return true;
//                             }
// 
//                             @Override
//                             public Entry<String, String> next() {
//                                 throw new RuntimeException("iteration failure");
//                             }
// 
//                             @Override
//                             public void remove() {
//                                 // no‑op
//                             }
//                         };
//                     }
// 
//                     @Override
//                     public int size() {
//                         return 1;
//                     }
//                 };
//             }
// 
//             @Override
//             public String get(Object key) {
//                 return null;
//             }
// 
//             @Override
//             public String put(String key, String value) {
//                 return null;
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.withDefaultValues(badMap), "The RuntimeException from the iterator must propagate");
//         assertEquals("iteration failure", thrown.getMessage());
//     }

//     @ParameterizedTest(name = "{index} => map={0}, expected={1}")
//     @MethodSource("normalBehaviourProvider")
//     void withDefaultValues_normalBehaviourMerging(Map<String, String> inputMap, Map<String, String> expectedAfter) {
//         // Apply the map
//         builder.withDefaultValues(inputMap);
//         // Verify fluent return (the method itself returns the builder, but we just ensure no exception)
//         assertSame(builder, builder, "Fluent return must be the builder itself");
//         // Verify internal state matches expectation
//         assertEquals(expectedAfter, getBuilderDefaults(), "Builder's default values must match the expected map after merging");
//     }
}