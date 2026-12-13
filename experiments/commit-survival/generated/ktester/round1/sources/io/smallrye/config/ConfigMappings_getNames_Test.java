import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.IntStream;

@ExtendWith(MockitoExtension.class)
class ConfigMappings_getNames_Test {

    /**
     * Mocked static version of {@link ConfigMappings}.
     */
    private MockedStatic<ConfigMappings> configMappingsMock;

    interface Nested {

        int value();
    }

    interface Nested {

        int value();
    }

    interface Nested {

        int value();
    }

    interface Nested {

        int value();
    }

    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {

        String name();

        Nested nested();
    }

    class ConfigA {
    }

    class ConfigB {
    }

    class ConfigC {
    }

    class ConfigNoGroups {
    }

    class ConfigX {
    }

    class ConfigY {
    }

    class ConfigSpecial {
    }

    class ConfigLarge {
    }

    @BeforeEach
    void setupBeforeEach() {
        configMappingsMock = mockStatic(ConfigMappings.class);
    }

    @AfterEach
    void teardownAfterEach() {
        configMappingsMock.close();
    }

    /**
     * Creates a {@link ConfigMappingInterface.Property} mock.  The concrete behaviour of
     * the property is irrelevant for {@code getNames}; only the key (property name) is used.
     */
    private Property mockProperty() {
        return mock(ConfigMappingInterface.Property.class);
    }

    /**
     * Builds the complex {@code Map<Class<?>, Map<String, Map<String, Property>>} }
     * structure that {@link ConfigMappings#getProperties(ConfigClassWithPrefix)} is expected
     * to return, based on a simpler description:
     *
     * <pre>
     *   className -> groupName -> [propertyName, ...]
     * </pre>
     */
    private Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> buildPropertiesMap(Map<Class<?>, Map<String, Set<String>>> description) {
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result = new HashMap<>();
        description.forEach((clazz, groups) -> {
            Map<String, Map<String, ConfigMappingInterface.Property>> groupMap = new HashMap<>();
            groups.forEach((groupName, propNames) -> {
                Map<String, ConfigMappingInterface.Property> props = new HashMap<>();
                for (String propName : propNames) {
                    props.put(propName, mockProperty());
                }
                groupMap.put(groupName, props);
            });
            result.put(clazz, groupMap);
        });
        return result;
    }

    /**
     * Creates a deep copy of the complex properties map.  This is used in the
     * {@code testPropertiesMapIsUnmodified} test to ensure the original map is not mutated.
     */
    private Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> deepCopy(Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> source) {
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> copy = new HashMap<>();
        source.forEach((clazz, groups) -> {
            Map<String, Map<String, ConfigMappingInterface.Property>> groupsCopy = new HashMap<>();
            groups.forEach((groupName, props) -> {
                groupsCopy.put(groupName, new HashMap<>(props));
            });
            copy.put(clazz, groupsCopy);
        });
        return copy;
    }

    /**
     * Verify that {@code getNames} correctly transforms the map returned by
     * {@code getProperties} into the expected {@code Map<String, Map<String, Set<String>>>}
     * structure.
     */
    @Test
    void testGetNamesReturnsCorrectStructure() {
        Map<String, ConfigMappingInterface.Property> innerProps = new HashMap<>();
        innerProps.put("name", mockProperty());
        innerProps.put("nested", mockProperty());
        Map<String, Map<String, ConfigMappingInterface.Property>> prefixMap = new HashMap<>();
        prefixMap.put("dummy", innerProps);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(DummyConfig.class, prefixMap);
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(properties);
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(DummyConfig.class, "dummy");
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
        assertNotNull(result, "Result must not be null");
        assertEquals(1, result.size(), "Exactly one top‑level entry expected");
        String expectedClassName = DummyConfig.class.getName();
        assertTrue(result.containsKey(expectedClassName), "Result must contain the class name as key");
        Map<String, Set<String>> groups = result.get(expectedClassName);
        assertNotNull(groups, "Groups map must not be null");
        assertEquals(1, groups.size(), "Exactly one group (the prefix) expected");
        assertTrue(groups.containsKey("dummy"), "Group key must be the configured prefix");
        Set<String> propertyNames = groups.get("dummy");
        assertNotNull(propertyNames, "Property name set must not be null");
        assertEquals(Set.of("name", "nested"), propertyNames, "Property names must match those supplied in the stubbed map");
    }

    /**
     * When {@code getProperties} returns an empty map, {@code getNames}
     * should also return an empty map.
     */
    @Test
    void testGetNamesWithEmptyProperties() {
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(Map.of());
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(Object.class, "any");
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
        assertNotNull(result, "Result must not be null");
        assertTrue(result.isEmpty(), "Result should be empty when no properties are present");
    }

    // ---------- 1. EmptyProperties ----------
    @Test
    void testEmptyProperties() {
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(Map.of());
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(Object.class, "any");
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
        assertTrue(result.isEmpty(), "Result should be empty when no configuration classes are present");
    }

    // ---------- 2. SingleClassSingleGroup ----------
//     @Test
//     void testSingleClassSingleGroup() {
//         Map<Class<?>, Map<String, Set<String>>> description = Map.of(ConfigA.class, Map.of("groupA", Set.of("prop1", "prop2", "prop3")));
//         ???;
//         configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(properties);
//         ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(ConfigA.class, "groupA");
//         Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
//         String expectedClassName = ConfigA.class.getName();
//         assertEquals(1, result.size());
//         assertTrue(result.containsKey(expectedClassName));
//         Map<String, Set<String>> groups = result.get(expectedClassName);
//         assertEquals(1, groups.size());
//         assertTrue(groups.containsKey("groupA"));
//         assertEquals(Set.of("prop1", "prop2", "prop3"), groups.get("groupA"));
//     }

    // ---------- 3. MultipleClassesMultipleGroups ----------
//     @Test
//     void testMultipleClassesMultipleGroups() {
//         Map<Class<?>, Map<String, Set<String>>> description = Map.of(ConfigA.class, Map.of("groupA", Set.of("a1", "a2"), "groupB", Set.of("b1")), ConfigB.class, Map.of("groupX", Set.of("x1", "x2", "x3"), "groupY", Set.of()));
//         ???;
//         configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(properties);
//         ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(Object.class, "any");
//         Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
//         String classA = ConfigA.class.getName();
//         assertTrue(result.containsKey(classA));
//         Map<String, Set<String>> groupsA = result.get(classA);
//         assertEquals(Set.of("a1", "a2"), groupsA.get("groupA"));
//         assertEquals(Set.of("b1"), groupsA.get("groupB"));
//         String classB = ConfigB.class.getName();
//         assertTrue(result.containsKey(classB));
//         Map<String, Set<String>> groupsB = result.get(classB);
//         assertEquals(Set.of("x1", "x2", "x3"), groupsB.get("groupX"));
//         assertTrue(groupsB.get("groupY").isEmpty(), "Empty group should map to an empty set");
//     }

    // ---------- 4. GroupWithNoProperties ----------
    @Test
    void testGroupWithNoProperties() {
        Map<Class<?>, Map<String, Set<String>>> description = Map.of(ConfigC.class, Map.of("emptyGroup", Set.of()));
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = buildPropertiesMap(description);
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(properties);
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(ConfigC.class, "emptyGroup");
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
        String className = ConfigC.class.getName();
        assertTrue(result.containsKey(className));
        Map<String, Set<String>> groups = result.get(className);
        assertEquals(1, groups.size());
        assertTrue(groups.containsKey("emptyGroup"));
        assertTrue(groups.get("emptyGroup").isEmpty(), "Group with no properties should result in an empty set");
    }

    // ---------- 5. NullInput ----------
    @Test
    void testNullInput() {
        assertThrows(NullPointerException.class, () -> ConfigMappings.getNames(null), "Passing null should trigger a NullPointerException");
    }

    // ---------- 6. ClassWithNoGroups ----------
    @Test
    void testClassWithNoGroups() {
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = new HashMap<>();
        properties.put(ConfigNoGroups.class, new HashMap<>());
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(properties);
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(ConfigNoGroups.class, "any");
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
        String className = ConfigNoGroups.class.getName();
        assertEquals(1, result.size());
        assertTrue(result.containsKey(className));
        assertTrue(result.get(className).isEmpty(), "Class with no groups should map to an empty inner map");
    }

    // ---------- 7. MultipleClassesWithSharedGroupName ----------
    @Test
    void testMultipleClassesWithSharedGroupName() {
        Map<Class<?>, Map<String, Set<String>>> description = Map.of(ConfigX.class, Map.of("common", Set.of("x1", "x2")), ConfigY.class, Map.of("common", Set.of("y1")));
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = buildPropertiesMap(description);
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(properties);
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(Object.class, "any");
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
        String nameX = ConfigX.class.getName();
        assertTrue(result.containsKey(nameX));
        assertEquals(Set.of("x1", "x2"), result.get(nameX).get("common"));
        String nameY = ConfigY.class.getName();
        assertTrue(result.containsKey(nameY));
        assertEquals(Set.of("y1"), result.get(nameY).get("common"));
    }

    // ---------- 8. PropertyNamesWithSpecialCharacters ----------
    @Test
    void testPropertyNamesWithSpecialCharacters() {
        Map<Class<?>, Map<String, Set<String>>> description = Map.of(ConfigSpecial.class, Map.of("weirdGroup", Set.of("prop.one", "prop-two", "prop_three")));
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = buildPropertiesMap(description);
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(properties);
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(ConfigSpecial.class, "weirdGroup");
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
        String className = ConfigSpecial.class.getName();
        assertTrue(result.containsKey(className));
        Set<String> props = result.get(className).get("weirdGroup");
        assertEquals(Set.of("prop.one", "prop-two", "prop_three"), props);
    }

    // ---------- 9. LargeNumberOfProperties ----------
    @Test
    void testLargeNumberOfProperties() {
        Set<String> manyProps = IntStream.range(0, 100).mapToObj(i -> "p" + i).collect(Collectors.toSet());
        Map<Class<?>, Map<String, Set<String>>> description = Map.of(ConfigLarge.class, Map.of("bigGroup", manyProps));
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> properties = buildPropertiesMap(description);
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(properties);
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(ConfigLarge.class, "bigGroup");
        Map<String, Map<String, Set<String>>> result = ConfigMappings.getNames(configClass);
        String className = ConfigLarge.class.getName();
        assertTrue(result.containsKey(className));
        Set<String> resultProps = result.get(className).get("bigGroup");
        assertEquals(100, resultProps.size());
        assertEquals(manyProps, resultProps);
    }

    // ---------- 10. PropertiesMapIsUnmodified ----------
    @Test
    void testPropertiesMapIsUnmodified() {
        Map<Class<?>, Map<String, Set<String>>> description = Map.of(ConfigA.class, Map.of("groupA", Set.of("prop1", "prop2")));
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> originalProperties = buildPropertiesMap(description);
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> copyBefore = deepCopy(originalProperties);
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(originalProperties);
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(ConfigA.class, "groupA");
        ConfigMappings.getNames(configClass);
        assertEquals(copyBefore, originalProperties, "The properties map returned by getProperties must remain unchanged after getNames");
    }

    // ---------- 11. GetPropertiesReturnsNull ----------
    @Test
    void testGetPropertiesReturnsNull() {
        configMappingsMock.when(() -> ConfigMappings.getProperties(any())).thenReturn(null);
        ConfigMappings.ConfigClassWithPrefix configClass = ConfigMappings.ConfigClassWithPrefix.configClassWithPrefix(Object.class, "any");
        assertThrows(NullPointerException.class, () -> ConfigMappings.getNames(configClass), "If getProperties returns null, getNames should throw NullPointerException");
    }
}