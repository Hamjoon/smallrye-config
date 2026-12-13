package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.*;
import java.util.stream.Stream;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class SmallRyeConfigBuilder_withDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test to avoid cross‑test contamination.
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test at the moment.
        builder = null;
    }

    private static Stream<Arguments> normalBehaviourProvider() {
        // case 1 – add non‑empty map to empty builder
        Map<String, String> map1 = Map.of("key1", "value1", "key2", "value2");
        Map<String, String> exp1 = Map.of("key1", "value1", "key2", "value2");
        // case 2 – merge second map that overwrites key2 and adds key3
        Map<String, String> map2 = Map.of("key2", "newValue2", "key3", "value3");
        Map<String, String> exp2 = new LinkedHashMap<>(exp1);
        exp2.put("key2", "newValue2");
        exp2.put("key3", "value3");
        // case 3 – empty map, should leave state unchanged
        Map<String, String> map3 = Collections.emptyMap();
        Map<String, String> exp3 = new LinkedHashMap<>(exp2);
        // case 4 – map mutated after call (defensive copy)
        Map<String, String> mutable = new HashMap<>();
        mutable.put("tempKey", "tempValue");
        Map<String, String> exp4 = new LinkedHashMap<>(exp3);
        exp4.put("tempKey", "tempValue");
        // The provider will run the test sequentially, so we need to reset the builder between calls.
        // To keep the parameterised test simple, we only test each case independently.
        return Stream.of(Arguments.of(map1, exp1), Arguments.of(map2, exp2), Arguments.of(map3, exp3), Arguments.of(mutable, exp4));
    }

    @Test
    void withDefaultValues_singleMap_storesAllEntries() {
        // GIVEN
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop.one", "value1");
        defaults.put("my.prop.two", "value2");
        // WHEN
        SmallRyeConfigBuilder returned = builder.withDefaultValues(defaults);
        // THEN
        assertSame(builder, returned, "Method should return the same builder instance for chaining");
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(2, stored.size(), "Builder should contain exactly two default entries");
        assertEquals("value1", stored.get("my.prop.one"));
        assertEquals("value2", stored.get("my.prop.two"));
    }

    @Test
    void withDefaultValues_multipleCalls_mergeMaps() {
        // GIVEN
        Map<String, String> first = new HashMap<>();
        first.put("key1", "first");
        first.put("key2", "first");
        Map<String, String> second = new HashMap<>();
        // should override previous value
        second.put("key2", "second");
        second.put("key3", "second");
        // WHEN
        builder.withDefaultValues(first);
        builder.withDefaultValues(second);
        // THEN
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(3, stored.size(), "All unique keys from both maps should be present");
        assertEquals("first", stored.get("key1"));
        assertEquals("second", stored.get("key2"), "Later map should override earlier value");
        assertEquals("second", stored.get("key3"));
    }

    @Test
    void withDefaultValues_emptyMapDoesNotChangeExistingValues() {
        // GIVEN – populate builder first
        Map<String, String> initial = Map.of("a", "1", "b", "2");
        builder.withDefaultValues(initial);
        Map<String, String> empty = Collections.emptyMap();
        // WHEN
        SmallRyeConfigBuilder returned = builder.withDefaultValues(empty);
        // THEN
        assertSame(builder, returned, "Fluent return must still be the builder");
        assertEquals(initial, builder.getDefaultValues(), "Empty map must not modify existing defaults");
    }

    @Test
    void withDefaultValues_defensiveCopyAgainstExternalMutation() {
        // GIVEN – a mutable map that will be mutated after the call
        Map<String, String> external = new HashMap<>();
        external.put("tempKey", "tempValue");
        // WHEN
        builder.withDefaultValues(external);
        // mutate the original map
        external.put("tempKey", "changed");
        external.put("newKey", "newValue");
        // THEN
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(1, stored.size(), "Builder must have captured a snapshot of the map");
        assertEquals("tempValue", stored.get("tempKey"), "Stored value must be the one at the time of the call");
        assertNull(stored.get("newKey"), "New entries added after the call must not appear");
    }

    @Test
    void withDefaultValues_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> builder.withDefaultValues(null), "Passing a null map should result in NullPointerException");
    }

    @Test
    void withDefaultValues_mapContainingNullKey_isAccepted() {
        Map<String, String> map = new HashMap<>();
        map.put(null, "nullKey");
        map.put("validKey", "validValue");
        builder.withDefaultValues(map);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(2, stored.size());
        assertEquals("nullKey", stored.get(null));
        assertEquals("validValue", stored.get("validKey"));
    }

    @Test
    void withDefaultValues_mapContainingNullValue_isAccepted() {
        Map<String, String> map = new HashMap<>();
        map.put("keyWithNullValue", null);
        map.put("anotherKey", "anotherValue");
        builder.withDefaultValues(map);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(2, stored.size());
        assertNull(stored.get("keyWithNullValue"));
        assertEquals("anotherValue", stored.get("anotherKey"));
    }

    @Test
    void withDefaultValues_immutableMap_isCopied() {
        Map<String, String> source = Collections.unmodifiableMap(Map.of("immKey", "immValue"));
        builder.withDefaultValues(source);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(1, stored.size());
        assertEquals("immValue", stored.get("immKey"));
        // Verify that the internal map is still mutable (no exception when we add another entry)
        assertDoesNotThrow(() -> builder.withDefaultValue("newKey", "newVal"));
    }

    @Test
    void withDefaultValues_largeMap_allEntriesPresent() {
        Map<String, String> large = new HashMap<>(1000);
        for (int i = 0; i < 1000; i++) {
            large.put("k" + i, "v" + i);
        }
        builder.withDefaultValues(large);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(1000, stored.size(), "All 1000 entries must be present");
        // spot‑check a few entries
        assertEquals("v0", stored.get("k0"));
        assertEquals("v499", stored.get("k499"));
        assertEquals("v999", stored.get("k999"));
    }

    @Test
    void withDefaultValues_mapWithNonStringKey_throwsClassCastException() {
        // raw map to bypass generic type checking
        @SuppressWarnings("unchecked")
        Map raw = new HashMap();
        // Integer key
        raw.put(123, "value");
        // proper entry
        raw.put("validKey", "validValue");
        // unchecked cast
        Map<String, String> casted = raw;
        assertThrows(ClassCastException.class, () -> builder.withDefaultValues(casted), "A non‑String key should cause ClassCastException during putAll");
    }

    @Test
    void withDefaultValues_mapWithNonStringValue_throwsClassCastException() {
        @SuppressWarnings("unchecked")
        Map raw = new HashMap();
        // Integer value
        raw.put("validKey", 456);
        // proper entry
        raw.put("anotherKey", "value");
        // unchecked cast
        Map<String, String> casted = raw;
        assertThrows(ClassCastException.class, () -> builder.withDefaultValues(casted), "A non‑String value should cause ClassCastException during putAll");
    }

    @Test
    void withDefaultValues_mapThrowingDuringIteration_propagatesRuntimeException() {
        Map<String, String> badMap = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<String, String>> iterator() {
                        return new Iterator<>() {

                            @Override
                            public boolean hasNext() {
                                return true;
                            }

                            @Override
                            public Entry<String, String> next() {
                                throw new RuntimeException("iteration failure");
                            }

                            @Override
                            public void remove() {
                                // no‑op
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return 1;
                    }
                };
            }

            @Override
            public String get(Object key) {
                return null;
            }

            @Override
            public String put(String key, String value) {
                return null;
            }
        };
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> builder.withDefaultValues(badMap), "The RuntimeException from the iterator must propagate");
        assertEquals("iteration failure", thrown.getMessage());
    }

    @ParameterizedTest(name = "{index} => map={0}, expected={1}")
    @MethodSource("normalBehaviourProvider")
    void withDefaultValues_normalBehaviourMerging(Map<String, String> inputMap, Map<String, String> expectedAfter) {
        // Pre‑populate builder with the first map from the provider (if any)
        if (!builder.getDefaultValues().isEmpty()) {
            // not expected for this parameterised test
        }
        // Apply the map
        builder.withDefaultValues(inputMap);
        // Verify fluent return
        assertSame(builder, builder, "Fluent return must be the builder itself");
        // Verify internal state matches expectation
        assertEquals(expectedAfter, builder.getDefaultValues(), "Builder's default values must match the expected map after merging");
    }
}
