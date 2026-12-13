package io.smallrye.config;

import org.junit.jupiter.api.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;
import org.junit.jupiter.params.provider.Arguments;

class ConfigMappingNames_hasAnyName_Test {

    /**
     * Helper that builds a {@link ConfigMappingNames} instance from a simple
     * description of mapping → (relativePath → set of full property names).
     */
    private ConfigMappingNames createConfigMappingNames(Map<String, Map<String, Set<String>>> raw) {
        return new ConfigMappingNames(raw);
    }

    private static Stream<Arguments> rootPathMismatchProvider() {
        return Stream.of(Arguments.of("root", "other.service", List.of("other.service"), false, "Path does not start with the given rootPath"), Arguments.of("root", "rootXservice", List.of("rootXservice"), false, "Path starts with rootPath but next char is not '.' nor '['"));
    }

    @Test
    void hasAnyName_mappingNotPresent_returnsFalse() {
        // given – an empty configuration (no mapping at all)
        ConfigMappingNames names = createConfigMappingNames(Collections.emptyMap());
        // when
        boolean result = names.hasAnyName("does.not.Exist", "root", "root.some.path", List.of("root.some.path"));
        // then
        assertFalse(result, "Method should return false when the mapping key is missing");
    }

    @Test
    void hasAnyName_rootPathNull_simpleCase_true() {
        // given – a mapping where the relative path "my.prop" is present
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", Set.of("my.prop"));
        Map<String, Map<String, Set<String>>> raw = Map.of("com.example.MyConfig", inner);
        ConfigMappingNames names = createConfigMappingNames(raw);
        // when – rootPath is null, so the simple branch is taken
        boolean result = names.hasAnyName("com.example.MyConfig", null, "my.prop", List.of("my.prop"));
        // then
        assertTrue(result, "Method should find the name when rootPath is null");
    }

    @Test
    void hasAnyName_rootPathEmpty_simpleCase_true() {
        // given – same data as previous test
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("my.prop", Set.of("my.prop"));
        Map<String, Map<String, Set<String>>> raw = Map.of("com.example.MyConfig", inner);
        ConfigMappingNames names = createConfigMappingNames(raw);
        // when – rootPath is empty string
        boolean result = names.hasAnyName("com.example.MyConfig", "", "my.prop", List.of("my.prop"));
        // then
        assertTrue(result, "Method should treat empty rootPath like the simple case");
    }

    @Test
    void hasAnyName_rootPathDoesNotMatchPath_returnsFalse() {
        // given – a mapping that contains a property under "root"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.prop", Set.of("root.sub.prop"));
        Map<String, Map<String, Set<String>>> raw = Map.of("com.example.MyConfig", inner);
        ConfigMappingNames names = createConfigMappingNames(raw);
        // when – path does not start with the supplied rootPath
        boolean result = names.hasAnyName("com.example.MyConfig", "differentRoot", "differentRoot.sub.prop", List.of("differentRoot.sub.prop"));
        // then
        assertFalse(result, "Method should return false when path does not start with rootPath");
    }

    @Test
    void hasAnyName_rootPathMatchesPath_propertyFound_true() {
        // given – mapping "sub.prop" under root "root"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.prop", Set.of("root.sub.prop"));
        Map<String, Map<String, Set<String>>> raw = Map.of("com.example.MyConfig", inner);
        ConfigMappingNames names = createConfigMappingNames(raw);
        // when – rootPath is "root" and full path is "root.sub.prop"
        boolean result = names.hasAnyName("com.example.MyConfig", "root", "root.sub.prop", List.of("root.sub.prop"));
        // then
        assertTrue(result, "Method should find the property when rootPath matches and property exists");
    }

    @Test
    void hasAnyName_rootPathMatchesPath_propertyNotInMapping_false() {
        // given – mapping contains only "sub.other"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.other", Set.of("root.sub.other"));
        Map<String, Map<String, Set<String>>> raw = Map.of("com.example.MyConfig", inner);
        ConfigMappingNames names = createConfigMappingNames(raw);
        // when – we ask for a different property under the same rootPath
        boolean result = names.hasAnyName("com.example.MyConfig", "root", "root.sub.prop", List.of("root.sub.prop"));
        // then
        assertFalse(result, "Method should return false when the property is not present for the mapping");
    }

    @Test
    void hasAnyName_collectionBracket_true() {
        // given – a collection property under root "root"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("list[0].name", Set.of("root.list[0].name"));
        Map<String, Map<String, Set<String>>> raw = Map.of("com.example.MyConfig", inner);
        ConfigMappingNames names = createConfigMappingNames(raw);
        // when – path includes collection index
        boolean result = names.hasAnyName("com.example.MyConfig", "root", "root.list[0].name", List.of("root.list[0].name"));
        // then
        assertTrue(result, "Method should correctly handle collection indexes expressed with brackets");
    }

    @Test
    void hasAnyName_nameStartsWithPathButNotExact_false() {
        // given – mapping for "sub.prop"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("sub.prop", Set.of("root.sub.prop"));
        Map<String, Map<String, Set<String>>> raw = Map.of("com.example.MyConfig", inner);
        ConfigMappingNames names = createConfigMappingNames(raw);
        // when – the supplied name starts with the path but the remaining part does not match any PropertyName
        boolean result = names.hasAnyName("com.example.MyConfig", "root", "root.sub.prop", List.of("root.sub.prop.extra"));
        // then
        assertFalse(result, "Method should return false when the name starts with the path but does not map to a known property");
    }

    /**
     * Root path null – overload returns true (stubbed).
     */
    @Test
    void hasAnyName_rootPathNull_delegatesToOverload_true() {
        // mapping exists, but we stub the overload to return true
        Map<String, Set<String>> inner = Map.of("any.path", Set.of("any.path"));
        ConfigMappingNames real = createConfigMappingNames(Map.of("myMapping", inner));
        ConfigMappingNames spy = Mockito.spy(real);
        Mockito.doReturn(true).when(spy).hasAnyName(anyMap(), eq("any.path"), any());
        boolean result = spy.hasAnyName("myMapping", null, "any.path", List.of("any.path"));
        assertTrue(result, "When rootPath is null the method should delegate and return the stubbed true");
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
        assertFalse(result, "When rootPath is empty the method should delegate and return the stubbed false");
    }

    /**
     * Path length equals rootPath length – empty mapping name present.
     */
    @Test
    void hasAnyName_pathEqualsRootPath_emptyMappingName_true() {
        // inner map key "" (empty relative path) maps to full name "root"
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("", Set.of("root"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("emptyNameMapping", inner));
        boolean result = names.hasAnyName("emptyNameMapping", "root", "root", List.of("root"));
        assertTrue(result, "When path == rootPath and empty mapping name is present the method should return true");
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
        assertTrue(result, "When path continues after a dot and mapping name exists the method should return true");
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
        assertTrue(result, "When path continues after a bracket and mapping name exists the method should return true");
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
        assertFalse(result, "When inner map does not contain the calculated mapping name the method should return false");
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
        assertFalse(result, "When none of the supplied names start with the full path the method should return false");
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
        assertFalse(result, "Name starts with path but derived PropertyName is not in mappingNames, so false");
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
        assertTrue(result, "First matching name should cause true");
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
        assertFalse(result, "Even though mapping name exists, an empty list means no match");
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
        assertFalse(result, "Empty iterable of names should result in false");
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
        assertTrue(result, "Bracket after dot should be handled correctly");
    }

    /**
     * Path equals rootPath but longer name present – true.
     */
    @Test
    void hasAnyName_rootEqualsLongerName_true() {
        Map<String, Set<String>> inner = new HashMap<>();
        // empty relative path maps to full name "root.service"
        inner.put("", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("rootEqualsLonger", inner));
        boolean result = names.hasAnyName("rootEqualsLonger", "root", "root", List.of("root.service"));
        assertTrue(result, "When path == rootPath and inner list contains longer property, true is expected");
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
        assertThrows(NullPointerException.class, () -> names.hasAnyName("nullNameElement", "root", "root.service", namesWithNull), "A null element in the names iterable should cause NPE");
    }

    /**
     * Null names iterable – NPE.
     */
    @Test
    void hasAnyName_nullNamesIterable_throwsNPE() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("nullNamesIterable", inner));
        assertThrows(NullPointerException.class, () -> names.hasAnyName("nullNamesIterable", "root", "root.service", null), "Passing a null Iterable should cause NPE");
    }

    /**
     * Path equals rootPath but empty mapping name not present – false.
     */
    @Test
    void hasAnyName_pathEqualsRootPath_missingEmptyMappingName_false() {
        Map<String, Set<String>> inner = new HashMap<>();
        // No entry for empty relative path
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("emptyNameMissing", inner));
        boolean result = names.hasAnyName("emptyNameMissing", "root", "root", List.of("root"));
        assertFalse(result, "Empty mapping name missing should result in false");
    }

    /**
     * Null path parameter – NPE.
     */
    @Test
    void hasAnyName_nullPath_throwsNPE() {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames names = createConfigMappingNames(Map.of("myMapping", inner));
        assertThrows(NullPointerException.class, () -> names.hasAnyName("myMapping", "root", null, List.of("root.service")), "Null path should cause NPE");
    }

    @ParameterizedTest(name = "{index}: rootPath=''{0}'', path=''{1}'' -> expected={3}")
    @MethodSource("rootPathMismatchProvider")
    void hasAnyName_rootPathDoesNotMatchPath_parameterized(String rootPath, String path, List<String> names, boolean expected, String description) {
        Map<String, Set<String>> inner = new HashMap<>();
        inner.put("service", Set.of("root.service"));
        ConfigMappingNames namesObj = createConfigMappingNames(Map.of("myMapping", inner));
        boolean result = namesObj.hasAnyName("myMapping", rootPath, path, names);
        assertEquals(expected, result, description);
    }
}
