package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Constructor;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ConfigMappingNames_get_Test {

    private ConfigMappingNames configMappingNames;

    /**
     * Builds a {@code ConfigMappingNames} instance that contains:
     * <ul>
     *   <li>for mapping key {@code "myMapping"} an exact property {@code "exact.prop"} that maps to
     *   {@code "valueA"} and {@code "valueB"}.</li>
     *   <li>for the same mapping key a wildcard property {@code "wild.*"} that maps to {@code "wildValue"}.</li>
     * </ul>
     */
    @BeforeEach
    void setupBeforeEach() {
        // outer map: mapping name -> inner map (property pattern -> set of property names)
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("exact.prop", new HashSet<>(Arrays.asList("valueA", "valueB")));
        inner.put("wild.*", new HashSet<>(Collections.singletonList("wildValue")));
        outer.put("myMapping", inner);
        configMappingNames = new ConfigMappingNames(outer);
    }

    @AfterEach
    void teardownAfterEach() {
        // No external resources to clean up for this test class
        configMappingNames = null;
    }

    /**
     * Utility to convert a var‑args list of strings into a {@code Set<PropertyName>}.
     */
    private static Set<PropertyName> toPropertyNameSet(String... values) {
        Set<PropertyName> set = new HashSet<>(values.length);
        for (String v : values) {
            set.add(new PropertyName(v));
        }
        return set;
    }

    private static Stream<Arguments> exactMappingProvider() {
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("propA", new HashSet<>(Arrays.asList("valA1", "valA2")));
        outer.put("myMapping", inner);
        return Stream.of(Arguments.of("Exact mapping without wildcard (names map only)", outer, "myMapping", "propA", toStaticPropertyNameSet("valA1", "valA2")));
    }

    private static Stream<Arguments> wildcardMappingProvider() {
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("prop*", new HashSet<>(Arrays.asList("valW1", "valW2")));
        outer.put("myMapping", inner);
        return Stream.of(Arguments.of("Wildcard mapping (anys map only)", outer, "myMapping", "prop*", toStaticPropertyNameSet("valW1", "valW2")));
    }

    private static Stream<Arguments> exactOverridesWildcardProvider() {
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("propA", new HashSet<>(Collections.singletonList("valExact")));
        inner.put("prop*", new HashSet<>(Collections.singletonList("valWildcard")));
        outer.put("myMapping", inner);
        return Stream.of(Arguments.of("Exact entry overrides wildcard entry", outer, "myMapping", "propA", toStaticPropertyNameSet("valExact")));
    }

    /**
     * Static version of {@link #toPropertyNameSet(String...)} usable from static
     * {@code MethodSource} factories.
     */
    private static Set<PropertyName> toStaticPropertyNameSet(String... values) {
        Set<PropertyName> set = new HashSet<>(values.length);
        for (String v : values) {
            set.add(new PropertyName(v));
        }
        return set;
    }

    /**
     * Injects a pre‑populated {@code names} map directly into a {@link ConfigMappingNames}
     * instance via reflection. Used for the "null Names object in outer map" test.
     */
//     private static void injectNamesField(ConfigMappingNames target, Map<String, ConfigMappingNames.Names> map) {
//         try {
//             java.lang.reflect.Field field = ConfigMappingNames.class.getDeclaredField("names");
//             field.setAccessible(true);
//             field.set(target, map);
//         } catch (Exception e) {
//             throw new RuntimeException("Failed to inject names field", e);
//         }
//     }

    @Test
    void get_exactProperty_returnsCorrespondingSet() {
        // given
        String mapping = "myMapping";
        String name = "exact.prop";
        // when
        Set<PropertyName> result = configMappingNames.get(mapping, name);
        // then
        assertNotNull(result, "Result should not be null for an exact match");
        Set<PropertyName> expected = toPropertyNameSet("valueA", "valueB");
        assertEquals(expected, result, "Exact property mapping did not return the expected set");
    }

    @Test
    void get_wildcardProperty_returnsCorrespondingSet() {
        // given
        String mapping = "myMapping";
        String name = "wild.*";
        // when
        Set<PropertyName> result = configMappingNames.get(mapping, name);
        // then
        assertNotNull(result, "Result should not be null for a wildcard match");
        Set<PropertyName> expected = toPropertyNameSet("wildValue");
        assertEquals(expected, result, "Wildcard property mapping did not return the expected set");
    }

    @Test
    void get_unknownProperty_returnsNull() {
        // given
        String mapping = "myMapping";
        String name = "non.existent";
        // when
        Set<PropertyName> result = configMappingNames.get(mapping, name);
        // then
        assertNull(result, "Result should be null when the property name is not present");
    }

    @Test
    void get_unknownMapping_returnsNull() {
        // given
        String mapping = "unknownMapping";
        String name = "any";
        // when
        Set<PropertyName> result = configMappingNames.get(mapping, name);
        // then
        assertNull(result, "Result should be null when the mapping key is not present");
    }

    /* ---- Exact mapping without wildcard ---- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exactMappingProvider")
    void get_exactMapping_withoutWildcard(String description, Map<String, Map<String, Set<String>>> outer, String mapping, String name, Set<PropertyName> expected) {
        ConfigMappingNames cmn = new ConfigMappingNames(outer);
        Set<PropertyName> result = cmn.get(mapping, name);
        assertEquals(expected, result, description);
    }

    /* ---- Wildcard mapping (anys map only) ---- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("wildcardMappingProvider")
    void get_wildcardMapping_onlyAny(String description, Map<String, Map<String, Set<String>>> outer, String mapping, String name, Set<PropertyName> expected) {
        ConfigMappingNames cmn = new ConfigMappingNames(outer);
        Set<PropertyName> result = cmn.get(mapping, name);
        assertEquals(expected, result, description);
    }

    /* ---- Exact entry overrides wildcard entry ---- */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("exactOverridesWildcardProvider")
    void get_exactOverridesWildcard(String description, Map<String, Map<String, Set<String>>> outer, String mapping, String name, Set<PropertyName> expected) {
        ConfigMappingNames cmn = new ConfigMappingNames(outer);
        Set<PropertyName> result = cmn.get(mapping, name);
        assertEquals(expected, result, description);
    }

    /* ---- Missing outer mapping leads to NullPointerException ---- */
    @Test
    void get_missingOuterMapping_throwsNPE() {
        ConfigMappingNames cmn = new ConfigMappingNames(Collections.emptyMap());
        assertThrows(NullPointerException.class, () -> cmn.get("nonExistingMapping", "anyName"), "Missing outer mapping should cause NPE");
    }

    /* ---- Missing name returns null ---- */
    @Test
    void get_missingName_returnsNull() {
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("propA", new HashSet<>(Collections.singletonList("valA")));
        outer.put("myMapping", inner);
        ConfigMappingNames cmn = new ConfigMappingNames(outer);
        assertNull(cmn.get("myMapping", "unknownProp"), "Lookup of a non‑existent name must return null");
    }

    /* ---- Empty Names map returns null ---- */
    @Test
    void get_emptyInnerNames_returnsNull() {
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        // inner map is empty
        outer.put("emptyMapping", Collections.emptyMap());
        ConfigMappingNames cmn = new ConfigMappingNames(outer);
        assertNull(cmn.get("emptyMapping", "anyProp"), "Lookup on an empty inner Names map must return null");
    }

    /* ---- Null parameters cause NullPointerException ---- */
    @Test
    void get_nullMappingArgument_throwsNPE() {
        ConfigMappingNames cmn = new ConfigMappingNames(Collections.singletonMap("myMapping", Collections.singletonMap("propA", Collections.singleton("valA"))));
        assertThrows(NullPointerException.class, () -> cmn.get(null, "propA"), "Passing null as mapping argument must throw NPE");
    }

    @Test
    void get_nullNameArgument_throwsNPE() {
        ConfigMappingNames cmn = new ConfigMappingNames(Collections.singletonMap("myMapping", Collections.singletonMap("propA", Collections.singleton("valA"))));
        assertThrows(NullPointerException.class, () -> cmn.get("myMapping", null), "Passing null as name argument must throw NPE");
    }

    /* ---- Null internal map leads to NullPointerException ---- */
    @Test
    void constructor_nullInternalMap_throwsNPE() throws Exception {
        // The constructor is package‑private; we obtain it via reflection.
        Constructor<ConfigMappingNames> ctor = ConfigMappingNames.class.getDeclaredConstructor(Map.class);
        ctor.setAccessible(true);
        assertThrows(NullPointerException.class, () -> ctor.newInstance((Object) null), "Passing null as the outer map to the constructor must throw NPE");
    }

    /* ---- Null Names object in outer map leads to NullPointerException ---- */
    @Test
    void get_nullNamesObjectInOuterMap_throwsNPE() {
        Map<String, Object> outer = new HashMap<>();
        // deliberately null value
        outer.put("myMapping", null);
        // Build ConfigMappingNames via the public constructor (empty map) and then inject the malformed map.
        ConfigMappingNames cmn = new ConfigMappingNames(new HashMap<>());
        injectNamesField(cmn, outer);
        assertThrows(NullPointerException.class, () -> cmn.get("myMapping", "anyProp"), "Null Names object in outer map must cause NPE");
    }

    /* ---- Null key in inner map leads to NullPointerException ---- */
    @Test
    void constructor_nullKeyInInnerMap_throwsNPE() {
        Map<String, Set<String>> inner = new HashMap<>();
        // null key
        inner.put(null, new HashSet<>(Collections.singletonList("val")));
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("myMapping", inner);
        assertThrows(NullPointerException.class, () -> new ConfigMappingNames(outer), "Null key inside the inner map must cause NPE during construction");
    }

    /* ---- Null value set in inner map leads to NullPointerException ---- */
    @Test
    void constructor_nullValueSetInInnerMap_throwsNPE() {
        Map<String, Set<String>> inner = new HashMap<>();
        // null value set
        inner.put("propA", null);
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("myMapping", inner);
        assertThrows(NullPointerException.class, () -> new ConfigMappingNames(outer), "Null value set inside inner map must cause NPE during construction");
    }

    /* ---- Null element inside value set leads to NullPointerException ---- */
    @Test
    void constructor_nullElementInValueSet_throwsNPE() {
        Set<String> values = new HashSet<>(Arrays.asList("val1", null));
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("propA", values);
        Map<String, Map<String, Set<String>>> outer = new HashMap<>();
        outer.put("myMapping", inner);
        assertThrows(NullPointerException.class, () -> new ConfigMappingNames(outer), "Null element inside a value set must cause NPE during construction");
    }
}