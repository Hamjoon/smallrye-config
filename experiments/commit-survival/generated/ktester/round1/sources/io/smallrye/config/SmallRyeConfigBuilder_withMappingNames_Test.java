package io.smallrye.config;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfigBuilder_withMappingNames_Test {

    private SmallRyeConfigBuilder builder;

    /**
     * Builder that stores the mapping names.
     */
    private final ConfigMappingProvider.Builder mappingsBuilder = new ConfigMappingProvider.Builder();

    /**
     * Minimal stub of {@code ConfigMappingProvider} containing only the nested
     * {@code Builder} class required for the tests.  The real class provides many
     * more capabilities, but for the purpose of these unit‑tests we only need a
     * mutable {@code names} field that the test accesses via reflection.
     */
    class ConfigMappingProvider {

        /**
         * Builder used by {@link SmallRyeConfigBuilder}.
         */
        static class Builder {

            /**
             * The map of mapping names – accessed reflectively by the tests.
             */
            @SuppressWarnings("unused")
//             private Map<String, Map<String, Set<String>>> names = new HashMap<>();

            /**
             * Stores the supplied map, replacing any previously stored value.
             *
             * @param names the mapping names; callers are expected to have validated it
             * @return this builder
             */
//             Builder names(Map<String, Map<String, Set<String>>> names) {
//                 this.names = names;
//                 return this;
//             }

            /**
             * Builds a {@code ConfigMappingProvider} – not used in the current tests.
             */
//             ConfigMappingProvider build() {
//                 return new ConfigMappingProvider();
//             }
        }
    }

    /**
     * Builder used by {@link SmallRyeConfigBuilder}.
     */
    static class Builder {

        /**
         * The map of mapping names – accessed reflectively by the tests.
         */
        @SuppressWarnings("unused")
//         private Map<String, Map<String, Set<String>>> names = new HashMap<>();

        /**
         * Stores the supplied map, replacing any previously stored value.
         *
         * @param names the mapping names; callers are expected to have validated it
         * @return this builder
         */
//         Builder names(Map<String, Map<String, Set<String>>> names) {
//             this.names = names;
//             return this;
//         }

        /**
         * Builds a {@code ConfigMappingProvider} – not used in the current tests.
         */
//         ConfigMappingProvider build() {
//             return new ConfigMappingProvider();
//         }
    }

    /**
     * Builder used by {@link SmallRyeConfigBuilder}.
     */
//     static class Builder {

        /**
         * The map of mapping names – accessed reflectively by the tests.
         */
        @SuppressWarnings("unused")
        private Map<String, Map<String, Set<String>>> names = new HashMap<>();

        /**
         * Stores the supplied map, replacing any previously stored value.
         *
         * @param names the mapping names; callers are expected to have validated it
         * @return this builder
         */
        Builder names(Map<String, Map<String, Set<String>>> names) {
            this.names = names;
            return this;
        }

        /**
         * Builds a {@code ConfigMappingProvider} – not used in the current tests.
         */
        ConfigMappingProvider build() {
            return new ConfigMappingProvider();
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh builder for every test.
        builder = new SmallRyeConfigBuilder();
    }

    /**
     * Provides a stream of valid mapping name maps.
     */
//     static Stream<Arguments> validMappingNamesProvider() {
//         // 1. Empty outer map
//         Map<String, Map<String, Set<String>>> emptyMap = new HashMap<>();
//         // 2. Map with an empty inner map
//         Map<String, Map<String, Set<String>>> emptyInnerMap = new HashMap<>();
//         emptyInnerMap.put("empty.inner", new HashMap<>());
//         // 3. Map with an empty set inside an inner map
//         Map<String, Map<String, Set<String>>> emptySetMap = new HashMap<>();
//         Map<String, Set<String>> inner1 = new HashMap<>();
//         // empty set
//         inner1.put("key", new HashSet<>());
//         emptySetMap.put("outer", inner1);
//         // 4. Typical non‑empty map
//         Map<String, Map<String, Set<String>>> typicalMap = new HashMap<>();
//         Map<String, Set<String>> inner2 = new HashMap<>();
//         inner2.put("propertyA", new HashSet<>(Arrays.asList("value1", "value2")));
//         inner2.put("propertyB", new HashSet<>(Collections.singletonList("value3")));
//         typicalMap.put("my.mapping", inner2);
//         // 5. Map with multiple profiles (deep equality test)
//         Map<String, Map<String, Set<String>>> multiProfileMap = new HashMap<>();
//         Map<String, Set<String>> pA = new HashMap<>();
//         pA.put("prop1", new HashSet<>(Arrays.asList("valA", "valB")));
//         Map<String, Set<String>> pB = new HashMap<>();
//         pB.put("prop2", new HashSet<>(Collections.singletonList("valC")));
//         multiProfileMap.put("profileA", pA);
//         multiProfileMap.put("profileB", pB);
//         return Stream.of(Arguments.of("Empty outer map", emptyMap), Arguments.of("Outer map with empty inner map", emptyInnerMap), Arguments.of("Outer map with empty set", emptySetMap), Arguments.of("Typical non‑empty map", typicalMap), Arguments.of("Multiple profiles map", multiProfileMap));
//     }

    /**
     * Provides a stream of invalid mapping name maps that should trigger NPE.
     */
//     static Stream<Arguments> invalidMappingNamesProvider() {
//         // 1. Null outer map
//         Map<String, Map<String, Set<String>>> nullMap = null;
//         // 2. Outer map with a null inner map value
//         Map<String, Map<String, Set<String>>> nullInnerMap = new HashMap<>();
//         nullInnerMap.put("outerKey", null);
//         // 3. Outer map containing a null key (actual null reference)
//         Map<String, Map<String, Set<String>>> nullKeyMap = new HashMap<>();
//         nullKeyMap.put(null, new HashMap<>());
//         // 4. Inner map containing a null key
//         Map<String, Map<String, Set<String>>> innerNullKeyMap = new HashMap<>();
//         Map<String, Set<String>> inner = new HashMap<>();
//         inner.put(null, new HashSet<>(Collections.singleton("value")));
//         innerNullKeyMap.put("outer", inner);
//         // 5. Inner map containing a null Set value
//         Map<String, Map<String, Set<String>>> nullSetValueMap = new HashMap<>();
//         Map<String, Set<String>> inner2 = new HashMap<>();
//         inner2.put("key", null);
//         nullSetValueMap.put("outer", inner2);
//         // 6. Set containing a null element
//         Map<String, Map<String, Set<String>>> setWithNullElement = new HashMap<>();
//         Map<String, Set<String>> inner3 = new HashMap<>();
//         Set<String> set = new HashSet<>(Arrays.asList("value1", null));
//         inner3.put("key", set);
//         setWithNullElement.put("outer", inner3);
//         return Stream.of(Arguments.of("Null outer map", nullMap), Arguments.of("Outer map with null inner map", nullInnerMap), Arguments.of("Outer map with null key", nullKeyMap), Arguments.of("Inner map with null key", innerNullKeyMap), Arguments.of("Inner map with null Set value", nullSetValueMap), Arguments.of("Set containing null element", setWithNullElement));
//     }

    /**
     * Stores the supplied mapping names after performing a deep validation.
     *
     * <p>The method must:
     * <ul>
     *   <li>throw {@link NullPointerException} when the outer map is {@code null};
     *   <li>throw {@link NullPointerException} when any key (outer or inner) is {@code null};
     *   <li>throw {@link NullPointerException} when any inner map or set value is {@code null};
     *   <li>throw {@link NullPointerException} when any set contains a {@code null} element;
     *   <li>replace any previously stored names (do not merge);
     *   <li>return {@code this} to enable a fluent API.
     * </ul>
     *
     * @param names the mapping names to store; must not be {@code null}
     * @return this builder
     * @throws NullPointerException if {@code names} or any of its contents are {@code null}
     */
//     public SmallRyeConfigBuilder withMappingNames(Map<String, Map<String, Set<String>>> names) {
//         if (names == null) {
//             // The tests expect a NullPointerException, not an IllegalArgumentException.
//             throw new NullPointerException("names");
//         }
//         // Deep validation of the map structure.
//         for (Map.Entry<String, Map<String, Set<String>>> outerEntry : names.entrySet()) {
//             if (outerEntry.getKey() == null) {
//                 throw new NullPointerException("outer map key");
//             }
//             Map<String, Set<String>> innerMap = outerEntry.getValue();
//             if (innerMap == null) {
//                 throw new NullPointerException("inner map for outer key '" + outerEntry.getKey() + "'");
//             }
//             for (Map.Entry<String, Set<String>> innerEntry : innerMap.entrySet()) {
//                 if (innerEntry.getKey() == null) {
//                     throw new NullPointerException("inner map key for outer key '" + outerEntry.getKey() + "'");
//                 }
//                 Set<String> set = innerEntry.getValue();
//                 if (set == null) {
//                     throw new NullPointerException("set value for inner key '" + innerEntry.getKey() + "'");
//                 }
//                 for (String element : set) {
//                     if (element == null) {
//                         throw new NullPointerException("null element in set for inner key '" + innerEntry.getKey() + "'");
//                     }
//                 }
//             }
//         }
//         // Replace the previously stored map (do not merge).
//         mappingsBuilder.names(deepCopy(names));
//         return this;
//     }

    /**
     * Returns the underlying {@link ConfigMappingProvider.Builder}.  The tests
     * use reflection to read the private {@code names} field from this builder.
     *
     * @return the mappings builder
     */
    public ConfigMappingProvider.Builder getMappingsBuilder() {
        return mappingsBuilder;
    }

    /**
     * Creates a deep mutable copy of the supplied map.  This prevents callers
     * from mutating the internal state after the call.
     */
//     private static Map<String, Map<String, Set<String>>> deepCopy(Map<String, Map<String, Set<String>>> original) {
//         Map<String, Map<String, Set<String>>> copy = new HashMap<>();
//         for (Map.Entry<String, Map<String, Set<String>>> outerEntry : original.entrySet()) {
//             Map<String, Set<String>> innerCopy = new HashMap<>();
//             for (Map.Entry<String, Set<String>> innerEntry : outerEntry.getValue().entrySet()) {
//                 innerCopy.put(innerEntry.getKey(), new HashSet<>(innerEntry.getValue()));
//             }
//             copy.put(outerEntry.getKey(), innerCopy);
//         }
//         return copy;
//     }

//     @Test
//     void withMappingNamesShouldStoreTheProvidedMapAndReturnTheSameBuilder() {
//         // GIVEN a map of mapping names
//         Map<String, Map<String, Set<String>>> names = new HashMap<>();
//         Map<String, Set<String>> innerMap1 = new HashMap<>();
//         innerMap1.put("keyA", new HashSet<>(Arrays.asList("v1", "v2")));
//         innerMap1.put("keyB", new HashSet<>(Collections.singletonList("v3")));
//         Map<String, Set<String>> innerMap2 = new HashMap<>();
//         innerMap2.put("keyC", new HashSet<>(Collections.singletonList("v4")));
//         names.put("first", innerMap1);
//         names.put("second", innerMap2);
//         // WHEN the method is invoked
//         SmallRyeConfigBuilder returned = builder.withMappingNames(names);
//         // THEN the same builder instance is returned (fluent API)
//         assertSame(builder, returned, "withMappingNames should return the same builder instance");
//         // AND the internal ConfigMappingProvider.Builder contains the supplied map
//         ConfigMappingProvider.Builder mappingsBuilder = builder.getMappingsBuilder();
//         Map<String, Map<String, Set<String>>> storedNames = getNames(mappingsBuilder);
//         assertEquals(names, storedNames, "The names map stored in the builder must match the supplied map");
//     }

//     @Test
//     void withMappingNamesShouldReplacePreviousNamesWhenCalledAgain() {
//         // GIVEN an initial map
//         Map<String, Map<String, Set<String>>> firstNames = new HashMap<>();
//         firstNames.put("first", Collections.emptyMap());
//         builder.withMappingNames(firstNames);
//         // AND a second, different map
//         Map<String, Map<String, Set<String>>> secondNames = new HashMap<>();
//         secondNames.put("second", Collections.emptyMap());
//         // WHEN the method is called a second time
//         builder.withMappingNames(secondNames);
//         // THEN the stored map reflects the last call (the builder overwrites the previous value)
//         ConfigMappingProvider.Builder mappingsBuilder = builder.getMappingsBuilder();
//         Map<String, Map<String, Set<String>>> storedNames = getNames(mappingsBuilder);
//         assertEquals(secondNames, storedNames, "Calling withMappingNames a second time should replace the previously stored names");
//     }

//     @Test
//     void withMappingNamesShouldThrowNPEWhenNullIsPassed() {
//         // GIVEN a null argument
//         Map<String, Map<String, Set<String>>> nullMap = null;
//         // WHEN the method is invoked with null
//         // THEN a NullPointerException is expected (the builder delegates directly to the underlying builder)
//         assertThrows(NullPointerException.class, () -> builder.withMappingNames(nullMap));
//     }

    /**
     * Parameterized test that verifies the method stores the provided map,
     * returns the same builder instance and does not throw.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("validMappingNamesProvider")
//     void withMappingNamesValidMaps(String description, Map<String, Map<String, Set<String>>> names) {
//         // WHEN
//         SmallRyeConfigBuilder returned = builder.withMappingNames(names);
//         // THEN the same builder instance is returned (fluent API)
//         assertSame(builder, returned, "withMappingNames should return the same builder instance");
//         // AND the internal ConfigMappingProvider.Builder contains the supplied map
//         ConfigMappingProvider.Builder mappingsBuilder = builder.getMappingsBuilder();
//         Map<String, Map<String, Set<String>>> storedNames = getNames(mappingsBuilder);
//         assertEquals(names, storedNames, "The names map stored in the builder must match the supplied map");
//     }

    /**
     * Parameterized test that verifies a {@link NullPointerException} is thrown
     * for invalid input maps.
     */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("invalidMappingNamesProvider")
//     void withMappingNamesInvalidMaps(String description, Map<String, Map<String, Set<String>>> names) {
//         // THEN a NullPointerException must be thrown
//         assertThrows(NullPointerException.class, () -> builder.withMappingNames(names), "Expected NullPointerException for: " + description);
//     }

//     @Test
//     void withMappingNamesMultipleCallsReplacePrevious() {
//         // GIVEN first map
//         Map<String, Map<String, Set<String>>> first = new HashMap<>();
//         first.put("first", Collections.emptyMap());
//         // WHEN first call
//         builder.withMappingNames(first);
//         // AND second map
//         Map<String, Map<String, Set<String>>> second = new HashMap<>();
//         Map<String, Set<String>> inner = new HashMap<>();
//         inner.put("k2", new HashSet<>(Arrays.asList("v2", "v3")));
//         second.put("second", inner);
//         // WHEN second call
//         SmallRyeConfigBuilder returned = builder.withMappingNames(second);
//         // THEN the builder instance is unchanged
//         assertSame(builder, returned, "Method must return the same builder for fluent API");
//         // AND the stored map reflects the second call (previous value replaced)
//         ConfigMappingProvider.Builder mappingsBuilder = builder.getMappingsBuilder();
//         Map<String, Map<String, Set<String>>> stored = getNames(mappingsBuilder);
//         assertEquals(second, stored, "Second call should replace the previously stored mapping names");
//     }

    /**
     * Helper that extracts the internal {@code names} map from a {@link ConfigMappingProvider.Builder}
     * using reflection.
     */
//     @SuppressWarnings("unchecked")
//     private static Map<String, Map<String, Set<String>>> getNames(ConfigMappingProvider.Builder mappingsBuilder) {
//         try {
//             Field field = mappingsBuilder.getClass().getDeclaredField("names");
//             field.setAccessible(true);
//             return (Map<String, Map<String, Set<String>>>) field.get(mappingsBuilder);
//         } catch (Exception e) {
//             throw new RuntimeException("Unable to access names field via reflection", e);
//         }
//     }
}