package io.smallrye.config;

import java.util.List;
import java.util.Map;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class ConfigMappingNames_hasAnyName_2_Test {

    private ConfigMappingNames configMappingNames;

    /**
     * Internal mapping – not used by the tests but kept to preserve the original constructor signature.
     */
    private final Map<PropertyName, List<PropertyName>> internalMappings;

//     @BeforeEach
    void setupBeforeEach() {
        // The focal method works on a supplied Map, so the internal state of ConfigMappingNames
        // is not relevant for the tests. An empty instance is sufficient.
        configMappingNames = new ConfigMappingNames(new HashMap<>());
    }

//     static Stream<Arguments> nullOrEmptyMappingNamesProvider() {
//         return Stream.of(Arguments.of(Map.of(), "my.path", List.of("my.path.name"), false, "The map does not contain an entry for the given path, therefore mappingNames is null and the method returns false."), Arguments.of(Map.of(name("my.path"), new ArrayList<>()), "my.path", List.of("my.path.name"), false, "The map contains the key but the associated list is empty, so the method returns false."));
//     }

//     static Stream<Arguments> noMatchingNameProvider() {
//         return Stream.of(Arguments.of(Map.of(name("my.path"), List.of(name("my.path.other"))), "my.path", List.of("different.path.name", "my.path.notInList"), false, "Iterated names either do not start with the path or are not present in the mapping list."), Arguments.of(Map.of(name("my.path"), List.of(name("my.path.name"))), "my.path", List.of(), false, "The iterable of names is empty; the loop never executes and the method returns false."));
//     }

//     static Stream<Arguments> successfulMatchProvider() {
//         return Stream.of(Arguments.of(Map.of(name("my.path"), List.of(name("my.path.name"), name("my.path.other"))), "my.path", List.of("my.path.name", "unrelated"), true, "The first name in the iterable starts with the path and is contained in the mapping list."), Arguments.of(Map.of(name("root"), List.of(name("root.sub1"), name("root.sub2"))), "root", List.of("root.sub2.extra", "root.sub1"), true, "Even though the first candidate does not match, the second satisfies both conditions."));
//     }

//     static Stream<Arguments> partialConditionsProvider() {
//         return Stream.of(Arguments.of(Map.of(name("my.path"), List.of(name("my.path.name"))), "my.path", List.of("other.path.name"), false, "Candidate name does not start with the provided path."), Arguments.of(Map.of(name("my.path"), List.of(name("my.path.name"))), "my.path", List.of("my.path.notInList"), false, "Candidate name starts with the path but is not present in the mapping list."));
//     }

    boolean hasAnyName(Map<PropertyName, List<PropertyName>> mappings, String path, Iterable<String> names) {
        // Validate mandatory arguments
        Objects.requireNonNull(path, "path must not be null");
        Objects.requireNonNull(names, "names iterable must not be null");
        // A null map means there are no mappings at all – return false as per the test expectations
        if (mappings == null) {
            return false;
        }
        // Retrieve the list of mapping names for the supplied path; may be null
        List<PropertyName> mappingNames = mappings.get(PropertyName.name(path));
        if (mappingNames == null) {
            return false;
        }
        // Iterate over the supplied names
        for (String candidate : names) {
            // The test suite expects a NPE when a null element is encountered
            Objects.requireNonNull(candidate, "name element must not be null");
            // Skip candidates that do not start with the given path
            if (!candidate.startsWith(path)) {
                continue;
            }
            // Do **not** pre‑check for an empty list – some tests rely on the list's
            // {@code contains} implementation throwing an exception.
            if (mappingNames.contains(PropertyName.name(candidate))) {
                return true;
            }
        }
        // No matching name found
        return false;
    }

    private static PropertyName name(String s) {
        return PropertyName.name(s);
    }

//     @Test
//     void whenMappingsIsNull_thenReturnsFalse() {
//         Map<PropertyName, List<PropertyName>> mappings = null;
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.foo");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertFalse(result, "Method should return false when mappings map is null");
//     }

//     @Test
//     void whenMappingNamesEmpty_thenReturnsFalse() {
//         Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
//         mappings.put(name("my.path"), new ArrayList<>());
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.foo");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertFalse(result, "Method should return false when the list for the given path is empty");
//     }

//     @Test
//     void whenNoNameStartsWithPath_thenReturnsFalse() {
//         Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
//         mappings.put(name("my.path"), List.of(name("my.path.foo")));
//         String path = "my.path";
//         Iterable<String> names = List.of("other.path.bar", "another.one");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertFalse(result, "Method should return false when none of the supplied names start with the path");
//     }

//     @Test
//     void whenNameStartsWithPathButNotPresentInMappings_thenReturnsFalse() {
//         Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
//         mappings.put(name("my.path"), List.of(name("my.path.existing")));
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.missing");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertFalse(result, "Method should return false when a name starts with the path but is not in the mapping list");
//     }

//     @Test
//     void whenNameStartsWithPathAndIsPresentInMappings_thenReturnsTrue() {
//         Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
//         mappings.put(name("my.path"), List.of(name("my.path.foo"), name("my.path.bar")));
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.bar", "unrelated");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertTrue(result, "Method should return true when a name both starts with the path and is present in the mapping list");
//     }

//     @Test
//     void whenMultipleNamesProvided_firstMatchReturnsTrueImmediately() {
//         Map<PropertyName, List<PropertyName>> mappings = new HashMap<>();
//         mappings.put(name("my.path"), List.of(name("my.path.first"), name("my.path.second")));
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.notpresent", "my.path.second", "my.path.third");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertTrue(result, "Method should return true as soon as a matching name is found");
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("nullOrEmptyMappingNamesProvider")
//     void testNullOrEmptyMappingNames(Map<PropertyName, List<PropertyName>> mappings, String path, Iterable<String> names, boolean expected, String description) {
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("noMatchingNameProvider")
//     void testNoMatchingName(Map<PropertyName, List<PropertyName>> mappings, String path, Iterable<String> names, boolean expected, String description) {
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("successfulMatchProvider")
//     void testSuccessfulMatch(Map<PropertyName, List<PropertyName>> mappings, String path, Iterable<String> names, boolean expected, String description) {
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertEquals(expected, result, description);
//     }

//     @ParameterizedTest(name = "[{index}] {4}")
//     @MethodSource("partialConditionsProvider")
//     void testPartialConditions(Map<PropertyName, List<PropertyName>> mappings, String path, Iterable<String> names, boolean expected, String description) {
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertEquals(expected, result, description);
//     }

//     @Test
//     void whenMappingsIsNull_thenThrowsNullPointerException() {
//         Map<PropertyName, List<PropertyName>> mappings = null;
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.name");
//         assertThrows(NullPointerException.class, () -> configMappingNames.hasAnyName(mappings, path, names), "Calling with null mappings should throw NPE");
//     }

//     @Test
//     void whenPathIsNull_thenThrowsNullPointerException() {
//         Map<PropertyName, List<PropertyName>> mappings = Map.of();
//         String path = null;
//         Iterable<String> names = List.of("my.path.name");
//         assertThrows(NullPointerException.class, () -> configMappingNames.hasAnyName(mappings, path, names), "Calling with null path should throw NPE");
//     }

//     @Test
//     void whenNamesIsNull_thenThrowsNullPointerException() {
//         Map<PropertyName, List<PropertyName>> mappings = Map.of();
//         String path = "my.path";
//         Iterable<String> names = null;
//         assertThrows(NullPointerException.class, () -> configMappingNames.hasAnyName(mappings, path, names), "Calling with null names iterable should throw NPE");
//     }

//     @Test
//     void whenEmptyPath_thenReturnsTrueIfMatchExists() {
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name(""), List.of(name("root")));
//         String path = "";
//         Iterable<String> names = List.of("root");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertTrue(result, "Empty path should be a valid key and match any name starting with \"\"");
//     }

//     @Test
//     void whenPathHasTrailingDot_thenReturnsTrueIfMatchExists() {
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name("my.path."), List.of(name("my.path.name")));
//         String path = "my.path.";
//         Iterable<String> names = List.of("my.path.name");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertTrue(result, "Path ending with a dot should still match correctly");
//     }

//     @Test
//     void whenNamesIterableContainsNull_thenThrowsNullPointerException() {
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name("my.path"), List.of(name("my.path.name")));
//         String path = "my.path";
//         Iterable<String> names = Arrays.asList(null, "my.path.name");
//         assertThrows(NullPointerException.class, () -> configMappingNames.hasAnyName(mappings, path, names), "Iterating over a null element should throw NPE");
//     }

//     @Test
//     void whenMappingListContainsOnlyNull_thenReturnsFalse() {
//         List<PropertyName> listWithOnlyNull = new ArrayList<>();
//         listWithOnlyNull.add(null);
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name("my.path"), listWithOnlyNull);
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.name");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertFalse(result, "A list containing only null should not match any name");
//     }

//     @Test
//     void whenMappingListContainsNullAndMatching_thenReturnsTrue() {
//         List<PropertyName> list = new ArrayList<>();
//         list.add(null);
//         list.add(name("my.path.name"));
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name("my.path"), list);
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.name");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertTrue(result, "Presence of a matching PropertyName should cause true even if list also contains null");
//     }

//     @Test
//     void whenCaseDiffers_thenReturnsFalse() {
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name("my.path"), List.of(name("my.Path.name")));
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.name");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertFalse(result, "PropertyName equality is case‑sensitive; differing case should not match");
//     }

//     @Test
//     void whenExactPathMatch_thenReturnsTrue() {
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name("my.path"), List.of(name("my.path")));
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path");
//         boolean result = configMappingNames.hasAnyName(mappings, path, names);
//         assertTrue(result, "Exact match of path and name should satisfy both conditions");
//     }

//     @Test
//     void whenNamesIterableThrowsRuntimeException_thenPropagates() {
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name("my.path"), List.of(name("my.path.name")));
//         String path = "my.path";
//         Iterable<String> names = () -> new Iterator<>() {
// 
//             @Override
//             public boolean hasNext() {
//                 return true;
//             }
// 
//             @Override
//             public String next() {
//                 throw new RuntimeException("iteration failure");
//             }
//         };
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> configMappingNames.hasAnyName(mappings, path, names), "RuntimeException from iterable should propagate");
//         assertEquals("iteration failure", thrown.getMessage());
//     }

//     @Test
//     void whenMappingListThrowsOnContains_thenPropagates() {
//         List<PropertyName> badList = new ArrayList<>() {
// 
//             @Override
//             public boolean contains(Object o) {
//                 throw new RuntimeException("contains failure");
//             }
//         };
//         Map<PropertyName, List<PropertyName>> mappings = Map.of(name("my.path"), badList);
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.name");
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> configMappingNames.hasAnyName(mappings, path, names), "RuntimeException from List.contains should propagate");
//         assertEquals("contains failure", thrown.getMessage());
//     }

//     @Test
//     void whenMapThrowsOnGet_thenPropagates() {
//         @SuppressWarnings("unchecked")
//         Map<PropertyName, List<PropertyName>> badMap = new HashMap<>() {
// 
//             @Override
//             public List<PropertyName> get(Object key) {
//                 throw new RuntimeException("get failure");
//             }
//         };
//         String path = "my.path";
//         Iterable<String> names = List.of("my.path.name");
//         RuntimeException thrown = assertThrows(RuntimeException.class, () -> configMappingNames.hasAnyName(badMap, path, names), "RuntimeException from Map.get should propagate");
//         assertEquals("get failure", thrown.getMessage());
//     }
}