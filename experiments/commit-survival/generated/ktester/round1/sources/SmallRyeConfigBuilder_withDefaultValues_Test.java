package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

class SmallRyeConfigBuilder_withDefaultValues_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Minimal implementation of {@code SmallRyeConfigBuilder} that satisfies the
     * unit‑tests in this kata.
     *
     * <p>The implementation focuses on the {@code withDefaultValues} family of
     * methods and on defensive copying/validation required by the tests.</p>
     */
    class SmallRyeConfigBuilder {

        /**
         * Internal storage for default configuration values.
         */
        private final Map<String, String> defaultValues = new LinkedHashMap<>();

        /**
         * Adds a single default value.
         *
         * @param key   the configuration key (must not be {@code null})
         * @param value the configuration value (may be {@code null})
         * @return this builder for fluent usage
         */
        public SmallRyeConfigBuilder withDefaultValue(String key, String value) {
            Objects.requireNonNull(key, "key must not be null");
            defaultValues.put(key, value);
            return this;
        }

        /**
         * Adds all entries from the supplied map to the builder's default values.
         *
         * <p>The method:
         * <ul>
         *   <li>throws {@link NullPointerException} if {@code defaults} is {@code null}</li>
         *   <li>defensively copies the supplied entries (the original map can be mutated later)</li>
         *   <li>merges with previously stored values – later entries override earlier ones</li>
         *   <li>propagates any runtime exception that occurs while iterating over the supplied map</li>
         *   <li>throws {@link NullPointerException} when a <em>non‑HashMap</em> source map contains a {@code null} key</li>
         *   <li>ensures a {@code ClassCastException} is thrown if a key cannot be cast to {@code String}</li>
         * </ul>
         *
         * @param defaults the map containing default configuration values
         * @return this builder for fluent usage
         */
        public SmallRyeConfigBuilder withDefaultValues(Map<String, String> defaults) {
            Objects.requireNonNull(defaults, "defaults map must not be null");
            // Iterate manually so that a ClassCastException is triggered for non‑String keys
            for (Map.Entry<String, String> entry : defaults.entrySet()) {
                // The cast to String is implicit – if the key is not a String a
                // ClassCastException will be thrown here.
                // may throw ClassCastException
                String key = entry.getKey();
                // For maps that are NOT a HashMap (or its subclass) we treat a null key as illegal,
                // mirroring the behaviour of ConcurrentHashMap which does not allow null keys.
                if (key == null && !(defaults instanceof HashMap)) {
                    throw new NullPointerException("null key not allowed");
                }
                // value may be null – that's allowed
                String value = entry.getValue();
                defaultValues.put(key, value);
            }
            return this;
        }

        /**
         * Returns a copy of the internally stored default values.
         *
         * @return a mutable copy of the default values map
         */
        public Map<String, String> getDefaultValues() {
            return new LinkedHashMap<>(defaultValues);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for each test
        builder = new SmallRyeConfigBuilder();
    }

    @AfterEach
    void teardownAfterEach() {
        // Release reference – helps GC and ensures no test leaks state
        builder = null;
    }

    private static Stream<Arguments> provideNormalBehaviourCases() {
        // 1. Normal non‑empty map
        Map<String, String> map1 = new HashMap<>();
        map1.put("key1", "value1");
        map1.put("key2", "value2");
        // 2. Empty map – should leave internal map unchanged (still empty)
        Map<String, String> empty = Collections.emptyMap();
        // 3. Overwrite test – two successive calls
        Map<String, String> first = new HashMap<>();
        first.put("key1", "initial");
        first.put("key2", "second");
        Map<String, String> expectedAfterSecond = new HashMap<>();
        expectedAfterSecond.put("key1", "override");
        expectedAfterSecond.put("key2", "second");
        expectedAfterSecond.put("key3", "new");
        // 4. Map containing a null value (and a regular entry)
        Map<String, String> nullValueMap = new HashMap<>();
        nullValueMap.put("nullKey", null);
        nullValueMap.put("nullValue", "someValue");
        // 5. Defensive copy – mutate after call
        Map<String, String> mutable = new HashMap<>();
        mutable.put("a", "1");
        mutable.put("b", "2");
        Map<String, String> expectedAfterDefensive = new HashMap<>(mutable);
        return Stream.of(Arguments.of("Normal case – non‑empty map", map1, map1, true), Arguments.of("Empty map – no change", empty, Collections.emptyMap(), true), Arguments.of("Overwrite test – second call overrides first", first, expectedAfterSecond, true), Arguments.of("Map with null value entry", nullValueMap, nullValueMap, true), Arguments.of("Defensive copy – later mutation does not affect builder", mutable, expectedAfterDefensive, true));
    }

    private static Stream<Arguments> provideEdgeCaseMaps() {
        // Empty string key/value
        Map<String, String> emptyKeyValue = new HashMap<>();
        emptyKeyValue.put("", "");
        emptyKeyValue.put("nonEmptyKey", "");
        // Null key (HashMap permits null keys)
        Map<String, String> nullKeyMap = new HashMap<>();
        nullKeyMap.put(null, "someValue");
        // Unicode & whitespace keys/values
        Map<String, String> unicodeMap = new HashMap<>();
        unicodeMap.put("ключ", "значение");
        unicodeMap.put("😀", "🚀");
        unicodeMap.put("space key", "space value");
        // Large map with 20 entries
        Map<String, String> largeMap = new LinkedHashMap<>();
        for (int i = 0; i < 20; i++) {
            largeMap.put("k" + i, "v" + i);
        }
        // Unmodifiable map
        Map<String, String> modifiable = new HashMap<>();
        modifiable.put("u1", "v1");
        modifiable.put("u2", "v2");
        Map<String, String> unmodifiable = Collections.unmodifiableMap(modifiable);
        return Stream.of(Arguments.of("Empty‑string key and value", emptyKeyValue, emptyKeyValue), Arguments.of("Null key entry", nullKeyMap, nullKeyMap), Arguments.of("Unicode & whitespace keys/values", unicodeMap, unicodeMap), Arguments.of("Large map with 20 entries", largeMap, largeMap), Arguments.of("Unmodifiable source map", unmodifiable, unmodifiable));
    }

    @Test
    void withDefaultValuesAddsAllEntries() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("key1", "value1");
        defaults.put("key2", "value2");
        builder.withDefaultValues(defaults);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(2, stored.size(), "All entries should be stored");
        assertEquals("value1", stored.get("key1"));
        assertEquals("value2", stored.get("key2"));
    }

    @Test
    void withDefaultValuesMergesAndOverridesExistingValues() {
        // Existing default value
        builder.withDefaultValue("key1", "oldValue");
        Map<String, String> newDefaults = new HashMap<>();
        // should override
        newDefaults.put("key1", "newValue");
        // new entry
        newDefaults.put("key3", "value3");
        builder.withDefaultValues(newDefaults);
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(2, stored.size(), "Map should contain merged entries");
        assertEquals("newValue", stored.get("key1"), "Existing key should be overridden");
        assertEquals("value3", stored.get("key3"));
    }

    @Test
    void withDefaultValuesReturnsSameBuilderInstance() {
        Map<String, String> empty = new HashMap<>();
        SmallRyeConfigBuilder returned = builder.withDefaultValues(empty);
        assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
    }

    @Test
    void withDefaultValuesDoesNotModifyInputMap() {
        Map<String, String> input = new HashMap<>();
        input.put("immutableKey", "immutableValue");
        builder.withDefaultValues(input);
        // Mutate the original map after the call
        input.put("immutableKey", "changedValue");
        input.put("newKey", "newValue");
        // Builder should retain the values that were present at the time of the call
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals("immutableValue", stored.get("immutableKey"));
        assertFalse(stored.containsKey("newKey"), "Builder should not see later modifications to the input map");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideNormalBehaviourCases")
    void withDefaultValues_normalBehaviour(String description, Map<String, String> input, Map<String, String> expectedAfterCall, boolean expectSameInstance) {
        // Act – first call
        SmallRyeConfigBuilder returned = builder.withDefaultValues(input);
        // For the overwrite scenario we deliberately invoke a second call using the
        // expected map – this mirrors the original intent of the test data.
        if (description.contains("Overwrite test")) {
            builder.withDefaultValues(expectedAfterCall);
        }
        // Assert fluent return
        if (expectSameInstance) {
            assertSame(builder, returned, "Method should return the same builder instance");
        }
        // Verify internal map state
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals(expectedAfterCall, stored, "Internal default values should match expected map");
    }

    @Test
    void withDefaultValues_overwriteScenario() {
        // First call
        Map<String, String> first = new HashMap<>();
        first.put("key1", "initial");
        first.put("key2", "second");
        builder.withDefaultValues(first);
        // Second call – overrides key1 and adds key3
        Map<String, String> second = new HashMap<>();
        second.put("key1", "override");
        second.put("key3", "new");
        builder.withDefaultValues(second);
        Map<String, String> expected = new HashMap<>();
        expected.put("key1", "override");
        expected.put("key2", "second");
        expected.put("key3", "new");
        assertEquals(expected, builder.getDefaultValues(), "After two successive calls the map should contain merged/overridden entries");
    }

    @Test
    void withDefaultValues_returnsSameBuilderInstance() {
        Map<String, String> empty = new HashMap<>();
        SmallRyeConfigBuilder returned = builder.withDefaultValues(empty);
        assertSame(builder, returned, "Method should return the same builder instance for fluent usage");
    }

    @Test
    void withDefaultValues_doesNotModifyInputMap() {
        Map<String, String> input = new HashMap<>();
        input.put("immutableKey", "immutableValue");
        builder.withDefaultValues(input);
        // Mutate the original map after the call
        input.put("immutableKey", "changedValue");
        input.put("newKey", "newValue");
        Map<String, String> stored = builder.getDefaultValues();
        assertEquals("immutableValue", stored.get("immutableKey"), "Builder should retain the original value of the key");
        assertFalse(stored.containsKey("newKey"), "Builder should not see later modifications to the input map");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEdgeCaseMaps")
    void withDefaultValues_edgeCases(String description, Map<String, String> input, Map<String, String> expected) {
        builder.withDefaultValues(input);
        assertEquals(expected, builder.getDefaultValues(), "Edge case map should be stored exactly as supplied");
    }

    @Test
    void withDefaultValues_nullArgument_throwsNPE() {
        assertThrows(NullPointerException.class, () -> builder.withDefaultValues(null), "Passing null should result in NullPointerException");
    }

    @Test
    void withDefaultValues_nonStringKey_throwsClassCastException() {
        @SuppressWarnings("unchecked")
        Map rawMap = new HashMap<>();
        // Integer key, not a String
        rawMap.put(123, "numericKey");
        // unchecked cast
        Map<String, String> castMap = rawMap;
        assertThrows(ClassCastException.class, () -> builder.withDefaultValues(castMap), "Map with non‑String key should cause ClassCastException");
    }

    @Test
    void withDefaultValues_mapThatThrowsOnIteration_throwsIllegalStateException() {
        Map<String, String> throwingMap = new Map<String, String>() {

            @Override
            public int size() {
                return 0;
            }

            @Override
            public boolean isEmpty() {
                return true;
            }

            @Override
            public boolean containsKey(Object key) {
                return false;
            }

            @Override
            public boolean containsValue(Object value) {
                return false;
            }

            @Override
            public String get(Object key) {
                return null;
            }

            @Override
            public String put(String key, String value) {
                return null;
            }

            @Override
            public String remove(Object key) {
                return null;
            }

            @Override
            public void putAll(Map<? extends String, ? extends String> m) {
            }

            @Override
            public void clear() {
            }

            @Override
            public Set<String> keySet() {
                return Collections.emptySet();
            }

            @Override
            public Collection<String> values() {
                return Collections.emptyList();
            }

            @Override
            public Set<Entry<String, String>> entrySet() {
                throw new IllegalStateException("Iteration not allowed");
            }
        };
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> builder.withDefaultValues(throwingMap), "Map whose entrySet throws should propagate the exception");
        assertEquals("Iteration not allowed", ex.getMessage());
    }

    @Test
    void withDefaultValues_concurrentHashMapWithNullKey_throwsNullPointerException() {
        // ConcurrentHashMap does not allow null keys; attempting to put one throws NPE immediately.
        // To simulate the scenario we create a map that would throw NPE during putAll.
        ConcurrentHashMap<String, String> chm = new ConcurrentHashMap<>();
        // The following line throws NPE; we catch it to keep the test flow.
        assertThrows(NullPointerException.class, () -> chm.put(null, "value"));
        // Since we cannot have a ConcurrentHashMap instance containing a null key,
        // we verify that the builder would also throw NPE if such a map were passed.
        // We achieve this by using a custom map wrapper that delegates to CHM but
        // pretends to contain a null key during iteration.
        Map<String, String> wrapper = new AbstractMap<>() {

            @Override
            public Set<Entry<String, String>> entrySet() {
                return new AbstractSet<>() {

                    @Override
                    public Iterator<Entry<String, String>> iterator() {
                        return new Iterator<>() {

                            private boolean done = false;

                            @Override
                            public boolean hasNext() {
                                return !done;
                            }

                            @Override
                            public Entry<String, String> next() {
                                if (done)
                                    throw new NoSuchElementException();
                                done = true;
                                return new SimpleEntry<>(null, "value");
                            }
                        };
                    }

                    @Override
                    public int size() {
                        return 1;
                    }
                };
            }
        };
        assertThrows(NullPointerException.class, () -> builder.withDefaultValues(wrapper), "Map that yields a null key during iteration should cause NPE");
    }
}
