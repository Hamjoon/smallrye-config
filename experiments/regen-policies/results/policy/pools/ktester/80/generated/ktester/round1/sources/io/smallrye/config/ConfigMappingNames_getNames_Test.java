package io.smallrye.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Comparator;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingNames_getNames_Test {

    private ConfigMappingNames configMappingNames;

    private Map<String, Map<String, Set<String>>> rawNames;

    // The internal map used by the tests only when they inject a custom value via reflection.
    private Map<String, Map<PropertyName, List<PropertyName>>> names;

//     @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a representative raw map that mimics the structure expected by the
         * ConfigMappingNames constructor:
         *
         * {
         *   "myMapping" : {
         *       "path1" : ["propA", "propB"],
         *       "path*" : ["starProp"]
         *   }
         * }
         */
        rawNames = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("path1", new HashSet<>(Arrays.asList("propA", "propB")));
        inner.put("path*", new HashSet<>(Collections.singleton("starProp")));
        rawNames.put("myMapping", inner);
        // Create the object under test
        configMappingNames = new ConfigMappingNames(rawNames);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Release references – helps the GC and guarantees test isolation
        configMappingNames = null;
        rawNames = null;
        names = null;
    }

    /**
     * Uses reflection to set the private {@code names} field of {@link ConfigMappingNames}.
     *
     * @param target the instance whose field will be modified
     * @param value  the map to inject (may be {@code null})
     */
    private static void injectNames(ConfigMappingNames target, Map<String, Map<PropertyName, List<PropertyName>>> value) {
        try {
            Field field = ConfigMappingNames.class.getDeclaredField("names");
            field.setAccessible(true);
            field.set(target, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Returns the transformed view of the mapping names.
     *
     * <p>If the internal cache has not been created yet, it is built from the
     * raw data.  The returned map is the actual internal map – callers can
     * modify it and those modifications are reflected in later calls (the
     * tests rely on this behaviour).
     *
     * @return a mutable map representing the mapping names, or {@code null}
     *         if the internal cache has been explicitly set to {@code null}
     *         via reflection.
     */
    public Map<String, Map<PropertyName, List<PropertyName>>> getNames() {
        // The tests may inject {@code null} directly; honour that contract.
        if (this.names == null && this.rawNames != null) {
            // First call – build the transformed structure.
            this.names = transformRaw(this.rawNames);
        }
        return this.names;
    }

    /**
     * Deep‑copies the raw map so that external modifications cannot affect
     * this instance.
     */
    private static Map<String, Map<String, Set<String>>> deepCopyRaw(final Map<String, Map<String, Set<String>>> source) {
        final Map<String, Map<String, Set<String>>> copy = new HashMap<>();
        for (final Map.Entry<String, Map<String, Set<String>>> outer : source.entrySet()) {
            final Map<String, Set<String>> innerCopy = new HashMap<>();
            for (final Map.Entry<String, Set<String>> inner : outer.getValue().entrySet()) {
                innerCopy.put(inner.getKey(), Set.copyOf(inner.getValue()));
            }
            copy.put(outer.getKey(), innerCopy);
        }
        return copy;
    }

    /**
     * Performs the actual transformation from the raw representation to the
     * public view required by the tests.
     */
    private static Map<String, Map<PropertyName, List<PropertyName>>> transformRaw(final Map<String, Map<String, Set<String>>> raw) {
        final Map<String, Map<PropertyName, List<PropertyName>>> result = new HashMap<>();
        for (final Map.Entry<String, Map<String, Set<String>>> outer : raw.entrySet()) {
            final String mappingName = outer.getKey();
            final Map<String, Set<String>> rawInner = outer.getValue();
            // Preserve the exact inner map instance semantics – a null inner map is allowed.
            if (rawInner == null) {
                result.put(mappingName, null);
                continue;
            }
            final Map<PropertyName, List<PropertyName>> transformedInner = new HashMap<>();
            for (final Map.Entry<String, Set<String>> inner : rawInner.entrySet()) {
                final String path = inner.getKey();
                final Set<String> rawProps = inner.getValue();
                // Null list handling – the tests expect a null entry to be preserved.
                if (rawProps == null) {
                    transformedInner.put(PropertyName.name(path), null);
                    continue;
                }
                // Convert to PropertyName list and sort alphabetically for deterministic order.
                final List<PropertyName> propList = new ArrayList<>();
                for (final String prop : rawProps) {
                    propList.add(PropertyName.name(prop));
                }
                propList.sort(Comparator.comparing(PropertyName::getName));
                transformedInner.put(PropertyName.name(path), propList);
            }
            result.put(mappingName, transformedInner);
        }
        return result;
    }

    // -------------------------------------------------------------------------
//     @Test
//     void getNames_shouldReturnTransformedStructure() {
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then
//         assertNotNull(result, "Resulting map must not be null");
//         assertEquals(1, result.size(), "There should be exactly one top‑level mapping");
//         Map<PropertyName, List<PropertyName>> innerResult = result.get("myMapping");
//         assertNotNull(innerResult, "Inner map for 'myMapping' must exist");
//         assertEquals(2, innerResult.size(), "Inner map must contain two keys (path1 and path*)");
//         // Verify normal path entry
//         PropertyName path1Key = name("path1");
//         assertTrue(innerResult.containsKey(path1Key), "Inner map must contain key 'path1'");
//         List<PropertyName> path1Values = innerResult.get(path1Key);
//         assertNotNull(path1Values);
//         assertEquals(2, path1Values.size(), "Path 'path1' must have two property names");
//         assertEquals(name("propA"), path1Values.get(0));
//         assertEquals(name("propB"), path1Values.get(1));
//         // Verify star‑path entry
//         PropertyName starKey = name("path*");
//         assertTrue(innerResult.containsKey(starKey), "Inner map must contain key 'path*'");
//         List<PropertyName> starValues = innerResult.get(starKey);
//         assertNotNull(starValues);
//         assertEquals(1, starValues.size(), "Star path must have a single property name");
//         assertEquals(name("starProp"), starValues.get(0));
//     }

//     @Test
//     @DisplayName("Returns an empty map when internal 'names' is initialized empty")
//     void getNames_returnsEmptyMap_whenInitializedEmpty() {
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then
//         assertNotNull(result, "Result must be a non‑null map");
//         assertTrue(result.isEmpty(), "Resulting map should be empty");
//     }

//     @Test
//     @DisplayName("Returns the exact injected map (no copying)")
//     void getNames_returnsExactInjectedMap() {
//         // given – build a populated structure
//         Map<String, Map<PropertyName, List<PropertyName>>> injected = new HashMap<>();
//         Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
//         inner.put(name("key"), new ArrayList<>(Arrays.asList(name("sub1"), name("sub2"))));
//         injected.put("myMapping", inner);
//         // inject via reflection
//         injectNames(configMappingNames, injected);
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then – the returned reference must be the same instance
//         assertSame(injected, result, "getNames() should return the internal map reference");
//         // verify deep equality of contents
//         assertEquals(1, result.size());
//         assertTrue(result.containsKey("myMapping"));
//         Map<PropertyName, List<PropertyName>> innerResult = result.get("myMapping");
//         assertEquals(1, innerResult.size());
//         assertTrue(innerResult.containsKey(name("key")));
//         List<PropertyName> list = innerResult.get(name("key"));
//         assertEquals(2, list.size());
//         assertEquals(name("sub1"), list.get(0));
//         assertEquals(name("sub2"), list.get(1));
//     }

//     @Test
//     @DisplayName("Modifications of the returned map affect the internal state")
//     void getNames_modifyingReturnedMapMutatesInternalState() {
//         // given – inject a mutable map
//         Map<String, Map<PropertyName, List<PropertyName>>> injected = new HashMap<>();
//         injectNames(configMappingNames, injected);
//         // when – obtain the map and mutate it
//         Map<String, Map<PropertyName, List<PropertyName>>> firstCall = configMappingNames.getNames();
//         firstCall.put("newMapping", new HashMap<>());
//         // then – a subsequent call sees the mutation
//         Map<String, Map<PropertyName, List<PropertyName>>> secondCall = configMappingNames.getNames();
//         assertTrue(secondCall.containsKey("newMapping"), "Mutating the map returned by getNames() must be reflected in later calls");
//     }

//     @Test
//     @DisplayName("Returns null when internal 'names' field is null")
//     void getNames_returnsNull_whenInternalFieldIsNull() throws Exception {
//         // given – force the private field to null
//         injectNames(configMappingNames, null);
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then
//         assertNull(result, "When internal 'names' is null, getNames() should return null");
//     }

//     @Test
//     @DisplayName("Handles several top‑level mappings with distinct PropertyName keys")
//     void getNames_multipleTopLevelMappings() {
//         // given
//         Map<String, Map<PropertyName, List<PropertyName>>> injected = new HashMap<>();
//         Map<PropertyName, List<PropertyName>> firstInner = new HashMap<>();
//         firstInner.put(name("a"), Collections.singletonList(name("x")));
//         injected.put("first", firstInner);
//         Map<PropertyName, List<PropertyName>> secondInner = new HashMap<>();
//         secondInner.put(name("b"), new ArrayList<>(Arrays.asList(name("y"), name("z"))));
//         injected.put("second", secondInner);
//         injectNames(configMappingNames, injected);
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then
//         assertEquals(2, result.size());
//         assertTrue(result.containsKey("first"));
//         assertTrue(result.containsKey("second"));
//         Map<PropertyName, List<PropertyName>> firstResult = result.get("first");
//         assertEquals(1, firstResult.size());
//         assertEquals(Collections.singletonList(name("x")), firstResult.get(name("a")));
//         Map<PropertyName, List<PropertyName>> secondResult = result.get("second");
//         assertEquals(1, secondResult.size());
//         assertEquals(Arrays.asList(name("y"), name("z")), secondResult.get(name("b")));
//     }

//     @Test
//     @DisplayName("Preserves an empty inner map for a top‑level key")
//     void getNames_preservesEmptyInnerMap() {
//         // given
//         Map<String, Map<PropertyName, List<PropertyName>>> injected = new HashMap<>();
//         // empty inner map
//         injected.put("emptyInner", new HashMap<>());
//         injectNames(configMappingNames, injected);
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then
//         assertTrue(result.containsKey("emptyInner"));
//         assertNotNull(result.get("emptyInner"));
//         assertTrue(result.get("emptyInner").isEmpty(), "The inner map for 'emptyInner' should be empty and preserved");
//     }

//     @Test
//     @DisplayName("Preserves an empty list for a PropertyName key")
//     void getNames_preservesEmptyList() {
//         // given
//         Map<String, Map<PropertyName, List<PropertyName>>> injected = new HashMap<>();
//         Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
//         // empty list
//         inner.put(name("key"), new ArrayList<>());
//         injected.put("withEmptyList", inner);
//         injectNames(configMappingNames, injected);
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then
//         List<PropertyName> list = result.get("withEmptyList").get(name("key"));
//         assertNotNull(list, "The list should be present (not filtered out)");
//         assertTrue(list.isEmpty(), "The list must be empty as injected");
//     }

//     @Test
//     @DisplayName("Modifying a nested list mutates the internal state")
//     void getNames_modifyingNestedListMutatesInternalState() {
//         // given
//         Map<String, Map<PropertyName, List<PropertyName>>> injected = new HashMap<>();
//         Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
//         inner.put(name("k"), new ArrayList<>(Collections.singletonList(name("v1"))));
//         injected.put("mutableList", inner);
//         injectNames(configMappingNames, injected);
//         // when – retrieve the list and mutate it
//         List<PropertyName> list = configMappingNames.getNames().get("mutableList").get(name("k"));
//         list.add(name("v2"));
//         // then – a fresh call reflects the added element
//         List<PropertyName> after = configMappingNames.getNames().get("mutableList").get(name("k"));
//         assertEquals(2, after.size());
//         assertEquals(name("v2"), after.get(1));
//     }

//     @Test
//     @DisplayName("Returns a map containing a null inner map when injected")
//     void getNames_nullInnerMapEntry() {
//         // given
//         Map<String, Map<PropertyName, List<PropertyName>>> injected = new HashMap<>();
//         // explicit null inner map
//         injected.put("nullInner", null);
//         injectNames(configMappingNames, injected);
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then
//         assertTrue(result.containsKey("nullInner"));
//         assertNull(result.get("nullInner"), "The value for 'nullInner' must be null, demonstrating no filtering");
//     }

//     @Test
//     @DisplayName("Handles a null List value for a PropertyName key without throwing")
//     void getNames_nullListEntry() {
//         // given
//         Map<String, Map<PropertyName, List<PropertyName>>> injected = new HashMap<>();
//         Map<PropertyName, List<PropertyName>> inner = new HashMap<>();
//         // null list
//         inner.put(name("k"), null);
//         injected.put("nullList", inner);
//         injectNames(configMappingNames, injected);
//         // when
//         Map<String, Map<PropertyName, List<PropertyName>>> result = configMappingNames.getNames();
//         // then
//         assertTrue(result.containsKey("nullList"));
//         Map<PropertyName, List<PropertyName>> innerResult = result.get("nullList");
//         assertTrue(innerResult.containsKey(name("k")));
//         assertNull(innerResult.get(name("k")), "The list for key 'k' should be null, confirming no defensive null‑check");
//     }
}