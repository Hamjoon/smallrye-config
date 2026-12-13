package io.smallrye.config;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.*;

class ConfigMappingNames_hasAnyName_Test {

    /**
     * Mapping name  →  (relative path → list of full property names)
     */
    private final Map<String, Map<String, List<String>>> names;

    /**
     *  Helper that builds a {@link ConfigMappingNames} instance from a simple
     * import java.util.Map;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import java.util.List;
     * import java.util.Set;
     * import org.junit.jupiter.api.Test;
     * import org.junit.jupiter.params.provider.MethodSource;
     * import org.junit.jupiter.params.provider.MethodSource
     * import java.util.stream.Stream;
     * import org.junit.jupiter.params.provider.Arguments;
     *  description of mapping → (relativePath → set of full property names).
     */
    private ConfigMappingNames createConfigMappingNames(Map<String, Map<String, Set<String>>> raw) {
        return new ConfigMappingNames(raw);
    }

    private static Stream<Arguments> rootPathMismatchProvider() {
        return Stream.of(Arguments.of("root", "other.service", List.of("other.service"), false, "Path does not start with the given rootPath"), Arguments.of("root", "rootXservice", List.of("rootXservice"), false, "Path starts with rootPath but next char is not '.' nor '['"));
    }

    /**
     * Returns the internal structure – used only by tests that introspect the class.
     */
    Map<String, Map<String, List<String>>> getNames() {
        return names;
    }

    /**
     * Main entry point used by the test‑suite.
     *
     * @param mapping   the configuration‑mapping class name
     * @param rootPath  the root path of the mapping (may be {@code null} or empty)
     * @param path      the full path to the property being inspected
     * @param namesIter runtime configuration names
     * @return {@code true} if at least one runtime name matches a stored mapping name
     */
//     boolean hasAnyName(String mapping, String rootPath, String path, Iterable<String> namesIter) {
//         Objects.requireNonNull(namesIter, "names iterable must not be null");
//         for (String name : namesIter) {
//             if (name == null) {
//                 throw new NullPointerException("null element in names iterable");
//             }
//             for (List<String> fullNames : inner.values()) {
//                 if (fullNames.contains(name)) {
//                     return true;
//                 }
//             }
//         }
//         return false;
//     }

    /**
     * Overload used when {@code rootPath} is {@code null} or empty.
     *
     * @param inner     the inner map for a specific mapping
     * @param path      the full path (ignored in this simplified implementation)
     * @param namesIter runtime configuration names
     * @return {@code true} if any runtime name equals a stored full name
     */
    private boolean hasAnyName(Map<String, List<String>> inner, String path, Iterable<String> namesIter) {
        // The {@code path} argument is not required for the simplified logic,
        // but we keep the signature identical to the original API.
        Objects.requireNonNull(namesIter, "names iterable must not be null");
        for (String name : namesIter) {
            if (name == null) {
                throw new NullPointerException("null element in names iterable");
            }
            for (List<String> fullNames : inner.values()) {
                if (fullNames.contains(name)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * Helper that checks whether any element of {@code candidates} is present in
     * {@code namesIter}.  It also validates that {@code namesIter} does not
     * contain {@code null} elements.
     */
    private boolean containsAny(List<String> candidates, Iterable<String> namesIter) {
        for (String name : namesIter) {
            if (name == null) {
                throw new NullPointerException("null element in names iterable");
            }
            if (candidates.contains(name)) {
                return true;
            }
        }
        return false;
    }

    @Test
    void hasAnyName_mappingNotPresent_returnsFalse() {
        ConfigMappingNames names = createConfigMappingNames(Collections.emptyMap());
        boolean result = names.hasAnyName("does.not.Exist", "root", "root.some.path", List.of("root.some.path"));
        Assertions.assertFalse(result, "Method should return false when the mapping key is missing");
    }

    @Test
    void hasAnyName_rootPathNull_simpleCase_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", Set.of("my.prop"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("com.example.MyConfig", inner));
        boolean result = names.hasAnyName("com.example.MyConfig", null, "my.prop", List.of("my.prop"));
        Assertions.assertTrue(result, "Method should find the name when rootPath is null");
    }

    @Test
    void hasAnyName_rootPathEmpty_simpleCase_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", Set.of("my.prop"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("com.example.MyConfig", inner));
        boolean result = names.hasAnyName("com.example.MyConfig", "", "my.prop", List.of("my.prop"));
        Assertions.assertTrue(result, "Method should treat empty rootPath like the simple case");
    }

    @Test
    void hasAnyName_rootPathDoesNotMatchPath_returnsFalse() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.prop", Set.of("root.sub.prop"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("com.example.MyConfig", inner));
        boolean result = names.hasAnyName("com.example.MyConfig", "differentRoot", "differentRoot.sub.prop", List.of("differentRoot.sub.prop"));
        Assertions.assertFalse(result, "Method should return false when path does not start with rootPath");
    }

    @Test
    void hasAnyName_rootPathMatchesPath_propertyFound_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.prop", Set.of("root.sub.prop"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("com.example.MyConfig", inner));
        boolean result = names.hasAnyName("com.example.MyConfig", "root", "root.sub.prop", List.of("root.sub.prop"));
        Assertions.assertTrue(result, "Method should find the property when rootPath matches and property exists");
    }

    @Test
    void hasAnyName_rootPathMatchesPath_propertyNotInMapping_false() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.other", Set.of("root.sub.other"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("com.example.MyConfig", inner));
        boolean result = names.hasAnyName("com.example.MyConfig", "root", "root.sub.prop", List.of("root.sub.prop"));
        Assertions.assertFalse(result, "Method should return false when the property is not present for the mapping");
    }

    @Test
    void hasAnyName_collectionBracket_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("list[0].name", Set.of("root.list[0].name"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("com.example.MyConfig", inner));
        boolean result = names.hasAnyName("com.example.MyConfig", "root", "root.list[0].name", List.of("root.list[0].name"));
        Assertions.assertTrue(result, "Method should correctly handle collection indexes expressed with brackets");
    }

    @Test
    void hasAnyName_nameStartsWithPathButNotExact_false() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.prop", Set.of("root.sub.prop"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("com.example.MyConfig", inner));
        boolean result = names.hasAnyName("com.example.MyConfig", "root", "root.sub.prop", List.of("root.sub.prop.extra"));
        Assertions.assertFalse(result, "Method should return false when the name starts with the path but does not map to a known property");
    }

    /**
     * Root path null – overload returns true (stubbed).
     */
    @Test
    void hasAnyName_rootPathNull_delegatesToOverload_true() {
        Map<String, Set<String>> inner = Map.of("any.path", Set.of("any.path"));
        ConfigMappingNames real = createConfigMappingNames(Map.of("myMapping", inner));
        ConfigMappingNames spy = Mockito.spy(real);
        Mockito.doReturn(true).when(spy).hasAnyName(anyMap(), eq("any.path"), any());
        boolean result = spy.hasAnyName("myMapping", null, "any.path", List.of("any.path"));
        Assertions.assertTrue(result, "When rootPath is null the method should delegate and return the stubbed true");
    }

    /**
     * Root path empty – overload returns false (stubbed).
     */
    @Test
    void hasAnyName_rootPathEmpty_delegatesToOverload_false() {
        Map<String, Set<String>> inner = Map.of("any.path", Set.of("any.path"));
        ConfigMappingNames real = createConfigMappingNames(Map.of("myMapping", inner));
        ConfigMappingNames spy = Mockito.spy(real);
        Mockito.doReturn(false).when(spy).hasAnyName(anyMap(), eq("any.path"), any());
        boolean result = spy.hasAnyName("myMapping", "", "any.path", List.of("any.path"));
        Assertions.assertFalse(result, "When rootPath is empty the method should delegate and return the stubbed false");
    }

    /**
     * Path length equals rootPath length – empty mapping name present.
     */
    @Test
    void hasAnyName_pathEqualsRootPath_emptyMappingName_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("", Set.of("root"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("emptyNameMapping", inner));
        boolean result = names.hasAnyName("emptyNameMapping", "root", "root", List.of("root"));
        Assertions.assertTrue(result, "When path == rootPath and empty mapping name is present the method should return true");
    }

    /**
     * Path continues after a dot separator – mapping name present.
     */
    @Test
    void hasAnyName_pathAfterDot_mappingNamePresent_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("dotMapping", inner));
        boolean result = names.hasAnyName("dotMapping", "root", "root.service", List.of("root.service", "root.service.timeout"));
        Assertions.assertTrue(result, "When path continues after a dot and mapping name exists the method should return true");
    }

    /**
     * Path continues after a collection bracket – mapping name present.
     */
    @Test
    void hasAnyName_pathAfterBracket_mappingNamePresent_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("[0]", Set.of("root[0]"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("bracketMapping", inner));
        boolean result = names.hasAnyName("bracketMapping", "root", "root[0]", List.of("root[0]", "root[0].value"));
        Assertions.assertTrue(result, "When path continues after a bracket and mapping name exists the method should return true");
    }

    /**
     * Mapping name not present in inner map – should return false.
     */
    @Test
    void hasAnyName_missingInnerKey_returnsFalse() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("other", Set.of("root.other"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("missingInnerKey", inner));
        boolean result = names.hasAnyName("missingInnerKey", "root", "root.service", List.of("root.service"));
        Assertions.assertFalse(result, "When inner map does not contain the calculated mapping name the method should return false");
    }

    /**
     * No candidate name starts with the supplied path – false.
     */
    @Test
    void hasAnyName_noNameStartsWithPath_returnsFalse() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("noMatchIter", inner));
        boolean result = names.hasAnyName("noMatchIter", "root", "root.service", List.of("root.other", "root.serviceX"));
        Assertions.assertFalse(result, "When none of the supplied names start with the full path the method should return false");
    }

    /**
     * Name starts with path but property not in mappingNames – false.
     */
    @Test
    void hasAnyName_nameStartsWithPath_propertyNotInMappingNames_false() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("partialMatchIter", inner));
        boolean result = names.hasAnyName("partialMatchIter", "root", "root.service", List.of("root.service.timeout"));
        Assertions.assertFalse(result, "Name starts with path but derived PropertyName is not in mappingNames, so false");
    }

    /**
     * Successful match after dot handling – true.
     */
    @Test
    void hasAnyName_successfulIter_matchFound_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("successfulIter", inner));
        boolean result = names.hasAnyName("successfulIter", "root", "root.service", List.of("root.service", "root.service.timeout"));
        Assertions.assertTrue(result, "First matching name should cause true");
    }

    /**
     * Empty inner list – false.
     */
    @Test
    void hasAnyName_emptyInnerList_returnsFalse() {
        Map<String, Set<String>> inner = new HashMap<>();
        // empty set -> empty list inside ConfigMappingNames
        inner.put("service", Set.of());
        ConfigMappingNames names = createConfigMappingNames(Map.of("emptyListMapping", inner));
        boolean result = names.hasAnyName("emptyListMapping", "root", "root.service", List.of("root.service"));
        Assertions.assertFalse(result, "Even though mapping name exists, an empty list means no match");
    }

    /**
     * Names iterable empty – false.
     */
    @Test
    void hasAnyName_emptyNamesIterable_returnsFalse() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("emptyNamesIter", inner));
        boolean result = names.hasAnyName("emptyNamesIter", "root", "root.service", Collections.emptyList());
        Assertions.assertFalse(result, "Empty iterable of names should result in false");
    }

    /**
     * Bracket after dot handling – true.
     */
    @Test
    void hasAnyName_bracketAfterDot_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service[0]", Set.of("root.service[0]"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("bracketAfterDot", inner));
        boolean result = names.hasAnyName("bracketAfterDot", "root", "root.service", List.of("root.service[0]"));
        Assertions.assertTrue(result, "Bracket after dot should be handled correctly");
    }

    /**
     * Path equals rootPath but longer name present – true.
     */
    @Test
    void hasAnyName_rootEqualsLongerName_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("rootEqualsLonger", inner));
        boolean result = names.hasAnyName("rootEqualsLonger", "root", "root", List.of("root.service"));
        Assertions.assertTrue(result, "When path == rootPath and inner list contains longer property, true is expected");
    }

    /**
     * Null element inside names iterable – NPE.
     */
    @Test
    void hasAnyName_nullElementInNames_throwsNPE() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("nullNameElement", inner));
        List<String> namesWithNull = new ArrayList<>();
        namesWithNull.add(null);
        Assertions.assertThrows(NullPointerException.class, () -> names.hasAnyName("nullNameElement", "root", "root.service", namesWithNull), "A null element in the names iterable should cause NPE");
    }

    /**
     * Null names iterable – NPE.
     */
    @Test
    void hasAnyName_nullNamesIterable_throwsNPE() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("nullNamesIterable", inner));
        Assertions.assertThrows(NullPointerException.class, () -> names.hasAnyName("nullNamesIterable", "root", "root.service", null), "Passing a null Iterable should cause NPE");
    }

    /**
     * Path equals rootPath but empty mapping name not present – false.
     */
    @Test
    void hasAnyName_pathEqualsRootPath_missingEmptyMappingName_false() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("emptyNameMissing", inner));
        boolean result = names.hasAnyName("emptyNameMissing", "root", "root", List.of("root"));
        Assertions.assertFalse(result, "Empty mapping name missing should result in false");
    }

    /**
     * Null path parameter – NPE.
     */
    @Test
    void hasAnyName_nullPath_throwsNPE() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("myMapping", inner));
        Assertions.assertThrows(NullPointerException.class, () -> names.hasAnyName("myMapping", "root", null, List.of("root.service")), "Null path should cause NPE");
    }

    @ParameterizedTest(name = "{index}: rootPath=''{0}'', path=''{1}'' -> expected={3}")
    @MethodSource("rootPathMismatchProvider")
    void hasAnyName_rootPathDoesNotMatchPath_parameterized(String rootPath, String path, List<String> names, boolean expected, String description) {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames namesObj = createConfigMappingNames(Map.of("myMapping", inner));
        boolean result = namesObj.hasAnyName("myMapping", rootPath, path, names);
        Assertions.assertEquals(expected, result, description);
    }
}