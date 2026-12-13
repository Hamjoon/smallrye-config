package io.smallrye.config;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getNames_2_Test {

    /**
     * Represents a configuration property.
     *
     * The real interface provides more behaviour, but the tests only need the
     * type itself, not its methods.
     */
    public interface Property {

        String getMemberName();

        String getPropertyName();
    }

    /* --------------------------------------------------------------------- */
    static class ConfigA {
    }

    static class ConfigB {
    }

    static class ConfigC {
    }

    static class ConfigD {
    }

    static class ConfigE {
    }

    static class ConfigF {
    }

    static class ConfigG {
    }

    /**
     * Returns a map describing all {@link Property} instances contained in the
     * supplied {@code ConfigMappingInterface}.  The method is deliberately
     * simple because the test suite mocks it with {@code Mockito.mockStatic}
     * to provide custom data.
     *
     * @param configMapping the configuration mapping representation
     * @return a map of properties (never {@code null})
     */
    public static Map<Class<?>, Map<String, Map<String, Property>>> getProperties(ConfigMappingInterface configMapping) {
        // The real implementation is complex; for the tests this method is
        // mocked, so returning an empty map is sufficient.
        return Collections.emptyMap();
    }

    /**
     * Constructs a representation of all {@link Property} names contained in the
     * {@link ConfigMappingInterface}.
     *
     * <ul>
     *   <li>The first level {@code Map} key is each {@code Class} name that is part of the mapping</li>
     *   <li>The second level {@code Map} key is each {@code String} path</li>
     *   <li>The {@code Set} contains all {@link Property} {@code String} names under the mapping path</li>
     * </ul>
     *
     * @param configMapping a {@link ConfigMappingInterface} representation of a {@link ConfigMapping} annotated class
     * @return a {@code Map} with the mapping property names
     * @throws NullPointerException if {@code configMapping} is {@code null} or if any of the
     *                              nested structures contain {@code null} keys or values
     */
//     public static Map<String, Map<String, Set<String>>> getNames(ConfigMappingInterface configMapping) {
//         // Validate the argument – the tests expect a NPE for a null argument.
//         Objects.requireNonNull(configMapping, "configMapping must not be null");
//         // Retrieve the raw property map.  This call is mocked in the tests,
//         // so any exception thrown by the real implementation will naturally
//         // propagate (e.g., IllegalArgumentException).
//         Map<Class<?>, Map<String, Map<String, Property>>> rawProperties = getProperties(configMapping);
//         // Transform the nested map structure into the required format.
//         Map<String, Map<String, Set<String>>> result = new HashMap<>();
//         for (Map.Entry<Class<?>, Map<String, Map<String, Property>>> classEntry : rawProperties.entrySet()) {
//             // The following calls will throw NullPointerException if the map
//             // contains null keys or values, satisfying the corresponding tests.
//             // may be null → NPE
//             Class<?> clazz = classEntry.getKey();
//             // NPE if clazz is null
//             String className = clazz.getName();
//             // NPE if null
//             Map<String, Map<String, Property>> groups = classEntry.getValue();
//             Map<String, Set<String>> groupMap = new HashMap<>();
//             for (Map.Entry<String, Map<String, Property>> groupEntry : groups.entrySet()) {
//                 // NPE if null (as per test expectations)
//                 String groupName = groupEntry.getKey();
//                 // NPE if null
//                 Map<String, Property> props = groupEntry.getValue();
//                 // The set of property names is simply the key set of the innermost map.
//                 // empty set is fine
//                 Set<String> propNames = new HashSet<>(props.keySet());
//                 groupMap.put(groupName, propNames);
//             }
//             result.put(className, groupMap);
//         }
//         return result;
//     }

    /**
     * Verifies that {@code getNames} correctly converts the nested map returned by
     * {@code getProperties} into a {@code Map<String, Map<String, Set<String>>>}
     * where the outer key is the class name, the inner key is the group name and the
     * innermost set contains the property names.
     */
    @Test
    void testGetNamesTransformsPropertiesCorrectly() {
        ConfigMappingInterface dummyConfigMapping = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface.Property mockProperty = Mockito.mock(ConfigMappingInterface.Property.class);
        // Build the structure that getProperties() is expected to return:
        //   Class<?>                -> group name -> property name -> Property
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        Class<?> clazz = String.class;
        Map<String, ConfigMappingInterface.Property> groupAProps = new HashMap<>();
        groupAProps.put("propOne", mockProperty);
        groupAProps.put("propTwo", mockProperty);
        Map<String, ConfigMappingInterface.Property> groupBProps = new HashMap<>();
        groupBProps.put("onlyProp", mockProperty);
        Map<String, Map<String, ConfigMappingInterface.Property>> groups = new HashMap<>();
        groups.put("groupA", groupAProps);
        groups.put("groupB", groupBProps);
        properties.put(clazz, groups);
        // Expected result after the transformation performed by getNames()
        Map<String, Map<String, Set<String>>> expected = new HashMap<>();
        Map<String, Set<String>> expectedGroups = new HashMap<>();
        expectedGroups.put("groupA", new HashSet<>(Set.of("propOne", "propTwo")));
        expectedGroups.put("groupB", new HashSet<>(Set.of("onlyProp")));
        expected.put(clazz.getName(), expectedGroups);
        try (MockedStatic<ConfigMappingInterface> mockedStatic = Mockito.mockStatic(ConfigMappingInterface.class)) {
            mockedStatic.when(() -> ConfigMappingInterface.getProperties(dummyConfigMapping)).thenReturn(properties);
            Map<String, Map<String, Set<String>>> actual = ConfigMappingInterface.getNames(dummyConfigMapping);
            assertEquals(expected, actual);
        }
    }

    /**
     * Verifies that an empty properties map results in an empty names map.
     */
    @Test
    void testGetNamesWithEmptyProperties() {
        ConfigMappingInterface dummyConfigMapping = Mockito.mock(ConfigMappingInterface.class);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> emptyProperties = Collections.emptyMap();
        try (MockedStatic<ConfigMappingInterface> mockedStatic = Mockito.mockStatic(ConfigMappingInterface.class)) {
            mockedStatic.when(() -> ConfigMappingInterface.getProperties(dummyConfigMapping)).thenReturn(emptyProperties);
            Map<String, Map<String, Set<String>>> actual = ConfigMappingInterface.getNames(dummyConfigMapping);
            assertTrue(actual.isEmpty(), "The resulting names map should be empty when there are no properties");
        }
    }

    /**
     * Single class, single group, multiple properties.
     */
    @Test
    void testSingleClassSingleGroupMultipleProperties() {
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface.Property p1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property p2 = Mockito.mock(ConfigMappingInterface.Property.class);
        Class<?> keyClass = ConfigA.class;
        Map<String, ConfigMappingInterface.Property> props = new HashMap<>();
        props.put("propA", p1);
        props.put("propB", p2);
        Map<String, Map<String, ConfigMappingInterface.Property>> groups = new HashMap<>();
        groups.put("group1", props);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(keyClass, groups);
        Map<String, Map<String, Set<String>>> expected = new HashMap<>();
        expected.put(keyClass.getName(), Map.of("group1", Set.of("propA", "propB")));
        try (MockedStatic<ConfigMappingInterface> ms = Mockito.mockStatic(ConfigMappingInterface.class)) {
            ms.when(() -> ConfigMappingInterface.getProperties(cfg)).thenReturn(properties);
            Map<String, Map<String, Set<String>>> actual = ConfigMappingInterface.getNames(cfg);
            assertEquals(expected, actual);
        }
    }

    /**
     * Single class with multiple groups, each having properties.
     */
    @Test
    void testSingleClassMultipleGroups() {
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface.Property px1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property py1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property py2 = Mockito.mock(ConfigMappingInterface.Property.class);
        Class<?> keyClass = ConfigB.class;
        Map<String, ConfigMappingInterface.Property> groupX = new HashMap<>();
        groupX.put("x1", px1);
        Map<String, ConfigMappingInterface.Property> groupY = new HashMap<>();
        groupY.put("y1", py1);
        groupY.put("y2", py2);
        Map<String, Map<String, ConfigMappingInterface.Property>> groups = new HashMap<>();
        groups.put("groupX", groupX);
        groups.put("groupY", groupY);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(keyClass, groups);
        Map<String, Map<String, Set<String>>> expected = new HashMap<>();
        expected.put(keyClass.getName(), Map.of("groupX", Set.of("x1"), "groupY", Set.of("y1", "y2")));
        try (MockedStatic<ConfigMappingInterface> ms = Mockito.mockStatic(ConfigMappingInterface.class)) {
            ms.when(() -> ConfigMappingInterface.getProperties(cfg)).thenReturn(properties);
            Map<String, Map<String, Set<String>>> actual = ConfigMappingInterface.getNames(cfg);
            assertEquals(expected, actual);
        }
    }

    /**
     * Multiple classes each with their own groups and properties.
     */
    @Test
    void testMultipleClasses() {
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        ConfigMappingInterface.Property pc = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property pd1 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property pd2 = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property pd3 = Mockito.mock(ConfigMappingInterface.Property.class);
        Class<?> classC = ConfigC.class;
        Class<?> classD = ConfigD.class;
        // ConfigC → one group
        Map<String, ConfigMappingInterface.Property> cGroup = new HashMap<>();
        cGroup.put("cProp", pc);
        Map<String, Map<String, ConfigMappingInterface.Property>> cGroups = new HashMap<>();
        cGroups.put("cGroup", cGroup);
        // ConfigD → two groups
        Map<String, ConfigMappingInterface.Property> dGroup1 = new HashMap<>();
        dGroup1.put("d1", pd1);
        Map<String, ConfigMappingInterface.Property> dGroup2 = new HashMap<>();
        dGroup2.put("d2", pd2);
        dGroup2.put("d3", pd3);
        Map<String, Map<String, ConfigMappingInterface.Property>> dGroups = new HashMap<>();
        dGroups.put("dGroup1", dGroup1);
        dGroups.put("dGroup2", dGroup2);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(classC, cGroups);
        properties.put(classD, dGroups);
        Map<String, Map<String, Set<String>>> expected = new HashMap<>();
        expected.put(classC.getName(), Map.of("cGroup", Set.of("cProp")));
        expected.put(classD.getName(), Map.of("dGroup1", Set.of("d1"), "dGroup2", Set.of("d2", "d3")));
        try (MockedStatic<ConfigMappingInterface> ms = Mockito.mockStatic(ConfigMappingInterface.class)) {
            ms.when(() -> ConfigMappingInterface.getProperties(cfg)).thenReturn(properties);
            Map<String, Map<String, Set<String>>> actual = ConfigMappingInterface.getNames(cfg);
            assertEquals(expected, actual);
        }
    }

    /**
     * Group with no properties (empty inner map) should yield an empty set for that group.
     */
    @Test
    void testGroupWithNoProperties() {
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        Class<?> keyClass = ConfigE.class;
        Map<String, ConfigMappingInterface.Property> emptyProps = new HashMap<>();
        Map<String, Map<String, ConfigMappingInterface.Property>> groups = new HashMap<>();
        groups.put("emptyGroup", emptyProps);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(keyClass, groups);
        Map<String, Map<String, Set<String>>> expected = new HashMap<>();
        expected.put(keyClass.getName(), Map.of("emptyGroup", Collections.emptySet()));
        try (MockedStatic<ConfigMappingInterface> ms = Mockito.mockStatic(ConfigMappingInterface.class)) {
            ms.when(() -> ConfigMappingInterface.getProperties(cfg)).thenReturn(properties);
            Map<String, Map<String, Set<String>>> actual = ConfigMappingInterface.getNames(cfg);
            assertEquals(expected, actual);
        }
    }

    /**
     * Passing {@code null} as the ConfigMappingInterface argument must result in a
     * {@link NullPointerException}.
     */
    @Test
    void testNullConfigMappingArgument() {
        // No need to mock static methods – the NPE is thrown before any static call.
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getNames(null), "Calling getNames(null) should throw NullPointerException");
    }

    /**
     * If the properties map contains a {@code null} key, {@code getNames} should throw
     * {@link NullPointerException} when it tries to call {@code getName()} on the key.
     */
    @Test
    void testNullClassKeyInPropertiesMap() {
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(null, new HashMap<>());
        try (MockedStatic<ConfigMappingInterface> ms = Mockito.mockStatic(ConfigMappingInterface.class)) {
            ms.when(() -> ConfigMappingInterface.getProperties(cfg)).thenReturn(properties);
            assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getNames(cfg), "A null class key should cause NullPointerException");
        }
    }

    /**
     * If the outer map contains a valid class key but a {@code null} group map,
     * a {@link NullPointerException} is expected when the method iterates over
     * {@code entry.getValue().entrySet()}.
     */
    @Test
    void testNullGroupMap() {
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        Class<?> keyClass = ConfigF.class;
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(keyClass, null);
        try (MockedStatic<ConfigMappingInterface> ms = Mockito.mockStatic(ConfigMappingInterface.class)) {
            ms.when(() -> ConfigMappingInterface.getProperties(cfg)).thenReturn(properties);
            assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getNames(cfg), "A null group map should cause NullPointerException");
        }
    }

    /**
     * If a group entry maps to {@code null} (i.e., the property map for a group is null),
     * a {@link NullPointerException} should be thrown.
     */
    @Test
    void testNullPropertyMapForGroup() {
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        Class<?> keyClass = ConfigG.class;
        Map<String, Map<String, ConfigMappingInterface.Property>> groups = new HashMap<>();
        groups.put("groupA", null);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(keyClass, groups);
        try (MockedStatic<ConfigMappingInterface> ms = Mockito.mockStatic(ConfigMappingInterface.class)) {
            ms.when(() -> ConfigMappingInterface.getProperties(cfg)).thenReturn(properties);
            assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getNames(cfg), "A null property map for a group should cause NullPointerException");
        }
    }

    /**
     * When {@code getProperties} itself throws an {@link IllegalArgumentException},
     * the exception must propagate unchanged.
     */
    @Test
    void testGetPropertiesThrowsIllegalArgumentException() {
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class);
        IllegalArgumentException iae = new IllegalArgumentException("invalid config mapping");
        try (MockedStatic<ConfigMappingInterface> ms = Mockito.mockStatic(ConfigMappingInterface.class)) {
            ms.when(() -> ConfigMappingInterface.getProperties(cfg)).thenThrow(iae);
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingInterface.getNames(cfg), "IllegalArgumentException from getProperties should be propagated");
            assertSame(iae, thrown, "The thrown exception should be the same instance as the one from the mock");
        }
    }
}