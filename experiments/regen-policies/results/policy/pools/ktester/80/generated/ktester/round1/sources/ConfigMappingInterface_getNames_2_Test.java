package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.HashMap;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.util.ConcurrentModificationException;
import java.util.stream.Stream;

class ConfigMappingInterface_getNames_2_Test {

    interface Dummy {
    }

    @ConfigMapping(prefix = "server")
    interface Server {

        String host();

        int port();
    }

    /**
     * Simple holder for a test scenario.
     */
    private static final class TestScenario {

        final String description;

        final ConfigMappingInterface configMapping;

        // JSON‑like representation of the expected map, null if expecting exception
        final String expectedJson;

        final Class<? extends Throwable> expectedException;

        final Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> propertiesMap;

        TestScenario(String description, ConfigMappingInterface configMapping, String expectedJson, Class<? extends Throwable> expectedException) {
            this.description = description;
            this.configMapping = configMapping;
            this.expectedJson = expectedJson;
            this.expectedException = expectedException;
            // Extract the map we passed to the mock (may be null for exception cases)
            this.propertiesMap = configMapping != null ? configMappingMockedMap : null;
        }

        // The map used when we built the mock – stored in a static thread‑local for retrieval
        private static final ThreadLocal<Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>>> mapHolder = new ThreadLocal<>();

        private static Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> configMappingMockedMap;

        // Helper to create a mock ConfigMappingInterface that carries the supplied map
        static ConfigMappingInterface mockConfigMapping(String name, Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> map) {
            ConfigMappingInterface mock = Mockito.mock(ConfigMappingInterface.class);
            // Store the map so the TestScenario constructor can retrieve it
            mapHolder.set(map);
            configMappingMockedMap = map;
            // The real implementation of getNames iterates over the types returned by the
            // ConfigMappingInterface instance.  We therefore need to stub getTypes()
            // (and getSuperTypes() for completeness) so that the method can discover the
            // classes present in the supplied map.
            // NOTE: The actual ConfigMappingInterface in the version used for compilation
            // does not expose getTypes() / getSuperTypes(), so we avoid stubbing them.
            // The static getProperties method will be mocked in the test itself.
            Mockito.when(mock.toString()).thenReturn(name);
            return mock;
        }
    }

    /**
     * Map implementation that throws {@link ConcurrentModificationException} on entrySet().
     */
    private static final class CmeMap extends HashMap<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> {

        @Override
        public Set<Entry<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>>> entrySet() {
            throw new ConcurrentModificationException("Simulated concurrent modification");
        }
    }

    /**
     * Supplies arguments for the parameterised tests.  Each element is an
     * {@link TestScenario} describing the mock configuration and the expected
     * outcome (either a JSON‑like string that we parse into a map, or an
     * exception class).
     */
    static java.util.stream.Stream<TestScenario> scenarios() {
        return Stream.of(// 1. Empty properties
        new TestScenario("Empty properties", TestScenario.mockConfigMapping("mockConfigMappingEmpty", Collections.emptyMap()), "{}", null), // 2. Single class – single group – single property
        new TestScenario("Single class – single group – single property", TestScenario.mockConfigMapping("mockConfigMappingSingle", mapOf(classOf("com.example.ConfigA"), mapOf("group1", mapOf("propA", mockProperty())))), "{\"com.example.ConfigA\":{\"group1\":[\"propA\"]}}", null), // 3. Single class – multiple groups – multiple properties
        new TestScenario("Single class – multiple groups – multiple properties", TestScenario.mockConfigMapping("mockConfigMappingMultiGroup", mapOf(classOf("com.example.ConfigB"), mapOf("g1", mapOf("p1", mockProperty(), "p2", mockProperty()), "g2", mapOf("p3", mockProperty())))), "{\"com.example.ConfigB\":{\"g1\":[\"p1\",\"p2\"],\"g2\":[\"p3\"]}}", null), // 4. Multiple classes – each with their own groups
        new TestScenario("Multiple classes – each with their own groups", TestScenario.mockConfigMapping("mockConfigMappingMultipleClasses", mapOf(classOf("com.example.ConfigC"), mapOf("cGroup", mapOf("c1", mockProperty())), classOf("com.example.ConfigD"), mapOf("d1", mapOf("dProp1", mockProperty(), "dProp2", mockProperty()), "d2", mapOf("dProp3", mockProperty())))), "{\"com.example.ConfigC\":{\"cGroup\":[\"c1\"]},\"com.example.ConfigD\":{\"d1\":[\"dProp1\",\"dProp2\"],\"d2\":[\"dProp3\"]}}", null), // 5. Null argument handling
        new TestScenario("Null argument handling", null, null, NullPointerException.class), // 6. Null class key in properties map
        new TestScenario("Null class key in properties map", TestScenario.mockConfigMapping("mockConfigMappingNullClassKey", mapOf(null, mapOf("anyGroup", mapOf("anyProp", mockProperty())))), null, NullPointerException.class), // 7. Null group map value
        new TestScenario("Null group map value", TestScenario.mockConfigMapping("mockConfigMappingNullGroupMap", mapOf(classOf("com.example.ConfigX"), null)), null, NullPointerException.class), // 8. Null property map inside a group
        new TestScenario("Null property map inside a group", TestScenario.mockConfigMapping("mockConfigMappingNullPropertyMap", mapOf(classOf("com.example.ConfigY"), mapOf("groupY", null))), null, NullPointerException.class), // 9. Underlying getProperties throws IllegalArgumentException
        new TestScenario("Underlying getProperties throws IllegalArgumentException", TestScenario.mockConfigMapping("mockConfigMappingInvalid", null), null, IllegalArgumentException.class), // 10. Concurrent modification during iteration
        new TestScenario("Concurrent modification during iteration", TestScenario.mockConfigMapping("mockConfigMappingConcurrentModification", new CmeMap()), null, ConcurrentModificationException.class));
    }

    /**
     * Creates a {@link Class} instance from a fully‑qualified name.
     */
    private static Class<?> classOf(String fqcn) {
        try {
            return Class.forName(fqcn);
        } catch (ClassNotFoundException e) {
            // For the purpose of the test we can use an anonymous class as a synthetic key
            return new Object() {
            }.getClass();
        }
    }

    /**
     * Creates a mock {@link ConfigMappingInterface.Property}.
     */
    private static ConfigMappingInterface.Property mockProperty() {
        return Mockito.mock(ConfigMappingInterface.Property.class);
    }

    /**
     * Parses a very small subset of JSON‑like strings used in the test data
     * into a {@code Map<String, Map<String, Set<String>>>}.  The format is
     * predictable and does not require a full JSON parser.
     */
    private static Map<String, Map<String, Set<String>>> parseJsonLikeMap(String json) {
        if (json == null || json.trim().isEmpty() || json.equals("{}")) {
            return Collections.emptyMap();
        }
        // Remove outer braces
        String inner = json.trim();
        // strip {}
        inner = inner.substring(1, inner.length() - 1);
        Map<String, Map<String, Set<String>>> result = new HashMap<>();
        // Split top‑level entries by "},"
        String[] classEntries = inner.split("},");
        for (String classEntry : classEntries) {
            // Ensure each entry ends with }
            if (!classEntry.endsWith("}")) {
                classEntry = classEntry + "}";
            }
            // classEntry looks like: "com.example.ConfigA":{"group1":["propA"]}
            int colonIdx = classEntry.indexOf("\":{");
            String className = classEntry.substring(1, colonIdx);
            // strip outer {}
            String groupsPart = classEntry.substring(colonIdx + 3, classEntry.length() - 1);
            Map<String, Set<String>> groups = new HashMap<>();
            // Split groups by "],"
            String[] groupEntries = groupsPart.split("],");
            for (String groupEntry : groupEntries) {
                if (!groupEntry.endsWith("]")) {
                    groupEntry = groupEntry + "]";
                }
                int gColon = groupEntry.indexOf("\":[");
                String groupName = groupEntry.substring(1, gColon);
                String propsPart = groupEntry.substring(gColon + 3, groupEntry.length() - 1);
                Set<String> props = Set.of(propsPart.split("\",\""));
                // Clean quotes
                props = props.stream().map(s -> s.replaceAll("^\"|\"$", "")).collect(java.util.stream.Collectors.toSet());
                groups.put(groupName, props);
            }
            result.put(className, groups);
        }
        return result;
    }

    /**
     * Verify that {@code getNames} returns an empty map when the
     * {@link ConfigMappingInterface} instance contains no properties.
     */
    @Test
    void getNamesEmptyWhenNoProperties() {
        // Build a ConfigMappingInterface with no super‑types and no properties
        ConfigMappingInterface configMapping = new ConfigMappingInterface(Dummy.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(configMapping);
        // Because there are no properties, the resulting map must be empty
        assertTrue(names.isEmpty(), "Expected empty names map when no properties are present");
    }

    /**
     * Verify that {@code getNames} correctly reports the property names of a
     * simple {@code @ConfigMapping} interface.
     */
    @Test
    void getNamesFromSimpleConfigMapping() {
        // Obtain the metadata representation for the interface
        ConfigMappingInterface configMapping = ConfigMappingInterface.getConfigurationInterface(Server.class);
        // Compute the names map
        Map<String, Map<String, Set<String>>> names = ConfigMappingInterface.getNames(configMapping);
        // The outer map should contain a single entry keyed by the interface's fully‑qualified name
        assertEquals(1, names.size(), "Expected exactly one top‑level entry");
        assertTrue(names.containsKey(Server.class.getName()), "Missing entry for Server interface");
        // The inner map represents groups – for a plain mapping there is a single (empty) group
        Map<String, Set<String>> groups = names.get(Server.class.getName());
        assertEquals(1, groups.size(), "Expected exactly one group for the Server mapping");
        assertTrue(groups.containsKey(""), "Expected the default (empty) group");
        // The set of property names for the default group must contain both declared methods
        Set<String> propertyNames = groups.get("");
        assertEquals(2, propertyNames.size(), "Unexpected number of property names");
        assertTrue(propertyNames.contains("host"), "Missing property name 'host'");
        assertTrue(propertyNames.contains("port"), "Missing property name 'port'");
    }

    /**
     * Parameterised test that executes each scenario defined above.
     */
    @ParameterizedTest(name = "{index} ⇒ {0}")
    @MethodSource("scenarios")
    void getNamesScenarios(TestScenario scenario) {
        // -----------------------------------------------------------------
        // Arrange – mock the static getProperties method
        // -----------------------------------------------------------------
        try (MockedStatic<ConfigMappingInterface> staticMock = Mockito.mockStatic(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS)) {
            if (scenario.expectedException == NullPointerException.class && scenario.configMapping == null) {
                // Directly call the method with null – no need to stub static method
                assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getNames(null), scenario.description);
                return;
            }
            // For the "throws IllegalArgumentException" case we make the static method throw.
            if (scenario.description.contains("throws IllegalArgumentException")) {
                staticMock.when(() -> ConfigMappingInterface.getProperties(scenario.configMapping)).thenThrow(new IllegalArgumentException("invalid config"));
            } else {
                // Normal stub – return the prepared map (may be null to trigger NPE later)
                staticMock.when(() -> ConfigMappingInterface.getProperties(scenario.configMapping)).thenReturn(scenario.propertiesMap);
            }
            // -----------------------------------------------------------------
            // Act & Assert
            // -----------------------------------------------------------------
            if (scenario.expectedException != null) {
                assertThrows(scenario.expectedException, () -> ConfigMappingInterface.getNames(scenario.configMapping), scenario.description);
            } else {
                Map<String, Map<String, Set<String>>> result = ConfigMappingInterface.getNames(scenario.configMapping);
                // Convert expected JSON‑like string into a comparable map
                Map<String, Map<String, Set<String>>> expected = parseJsonLikeMap(scenario.expectedJson);
                assertEquals(expected, result, scenario.description);
            }
        }
    }

    /**
     * Utility to build a map with var‑args (key, value, …).
     */
    @SafeVarargs
    private static <K, V> Map<K, V> mapOf(Object... entries) {
        Map<K, V> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            @SuppressWarnings("unchecked")
            K key = (K) entries[i];
            @SuppressWarnings("unchecked")
            V value = (V) entries[i + 1];
            map.put(key, value);
        }
        return map;
    }
}
