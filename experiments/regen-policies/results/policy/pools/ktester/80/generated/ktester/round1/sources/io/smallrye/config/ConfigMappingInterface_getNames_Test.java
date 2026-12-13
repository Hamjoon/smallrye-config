package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import io.smallrye.config.ConfigMappingInterface.Property;
import java.util.HashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class ConfigMappingInterface_getNames_Test {

    /**
     * The instance under test – created once per test method.
     */
    private ConfigMappingInterface configMapping;

    @ConfigMapping(prefix = "dummy")
    interface DummyMapping {
        // No methods – used only for the “empty configuration” baseline.
    }

    @BeforeEach
    void setupBeforeEach() {
        /*
         * Build a ConfigMappingInterface for an empty dummy mapping.
         * The dummy interface lives in this test class and has no methods,
         * which gives us a clean “no properties” baseline.
         */
        Class<?> dummyInterface = DummyMapping.class;
        configMapping = ConfigMappingInterface.getConfigurationInterface(dummyInterface);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance reference to help GC and avoid accidental reuse.
        configMapping = null;
    }

    /**
     * Provides successful test cases – each entry contains the interface class to
     * analyse, the JSON representation of the expected name map and a short description.
     */
    static Stream<Arguments> successfulNameMapProvider() {
        return Stream.of(Arguments.of("io.smallrye.config.test.SinglePropertyConfig", """
            {
              "SinglePropertyConfig": {
                "value": ["value"]
              }
            }
            """, "single property with default naming"), Arguments.of("io.smallrye.config.test.MultiPropertyConfig", """
            {
              "MultiPropertyConfig": {
                "first": ["first"],
                "second": ["second"],
                "third": ["third"]
              }
            }
            """, "multiple properties with default naming"), Arguments.of("io.smallrye.config.test.KebabCaseConfig", """
            {
              "KebabCaseConfig": {
                "first-name": ["first-name"],
                "last-name": ["last-name"]
              }
            }
            """, "custom kebab‑case naming strategy"), Arguments.of("io.smallrye.config.test.ParentConfig", """
            {
              "ParentConfig": {
                "host": ["host"],
                "port": ["port"],
                "database": ["database"]
              },
              "DatabaseConfig": {
                "url": ["url"],
                "username": ["username"],
                "password": ["password"]
              }
            }
            """, "nested configuration interface"), Arguments.of("io.smallrye.config.test.ChildConfig", """
            {
              "ChildConfig": {
                "child-prop": ["child-prop"],
                "parent-prop": ["parent-prop"]
              }
            }
            """, "inheritance from a super‑type"));
    }

    static Stream<Arguments> exceptionProvider() {
        return Stream.of(// method with parameters – should raise IllegalArgumentException
        Arguments.of("io.smallrye.config.test.ParamsConfig", IllegalArgumentException.class, "method with parameters is not a valid getter"), // unsupported return type (void) – IllegalArgumentException
        Arguments.of("io.smallrye.config.test.VoidReturnConfig", IllegalArgumentException.class, "void return type is not supported"), // duplicate property names under default naming – IllegalStateException
        Arguments.of("io.smallrye.config.test.DuplicateDefaultNamingConfig", IllegalStateException.class, "duplicate property names with default naming"), // duplicate property names under kebab‑case naming – IllegalStateException
        Arguments.of("io.smallrye.config.test.DuplicateKebabNamingConfig", IllegalStateException.class, "duplicate property names with kebab‑case naming"));
    }

    /**
     * Very small, permissive JSON parser that works for the specific JSON structures
     * used in the test data. It converts a JSON string into a {@code Map<String,
     * Map<String, Set<String>>>}.
     */
    private static Map<String, Map<String, Set<String>>> parseJson(String json) {
        Map<String, Map<String, Set<String>>> result = new HashMap<>();
        // Collapse whitespace to simplify regex processing.
        String compact = json.replaceAll("[\\n\\r]", " ");
        // Pattern for outer objects: "OuterKey": { ... }
        Pattern outerPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\{([^}]*)\\}");
        Matcher outerMatcher = outerPattern.matcher(compact);
        while (outerMatcher.find()) {
            String outerKey = outerMatcher.group(1);
            String innerContent = outerMatcher.group(2);
            Map<String, Set<String>> innerMap = new HashMap<>();
            // Pattern for inner entries: "prop": ["value"]
            Pattern innerPattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*\\[\\s*\"([^\"]*)\"\\s*\\]");
            Matcher innerMatcher = innerPattern.matcher(innerContent);
            while (innerMatcher.find()) {
                String prop = innerMatcher.group(1);
                String value = innerMatcher.group(2);
                innerMap.put(prop, Collections.singleton(value));
            }
            result.put(outerKey, innerMap);
        }
        return result;
    }

    /**
     * Verify that an empty {@code ConfigMappingInterface} returns an empty names map.
     */
    @Test
    void getNamesReturnsEmptyMapWhenNoProperties() {
        Map<String, Map<String, Set<String>>> names = configMapping.getNames();
        assertNotNull(names, "The returned map must never be null");
        assertTrue(names.isEmpty(), "Expected an empty map when there are no properties");
    }

    /**
     * Verify that the static helper {@code ConfigMappingInterface.getNames(ConfigMappingInterface)}
     * behaves identically to the instance method.
     */
    @Test
    void staticGetNamesDelegatesToInstanceMethod() {
        // Instance call
        Map<String, Map<String, Set<String>>> instanceResult = configMapping.getNames();
        // Static call
        Map<String, Map<String, Set<String>>> staticResult = ConfigMappingInterface.getNames(configMapping);
        assertEquals(instanceResult, staticResult, "Static getNames should produce the same result as the instance method");
    }

    /**
     * Verify that passing {@code null} to the static method results in a {@link NullPointerException}.
     *
     * The implementation does not guard against a {@code null} argument, so the expected
     * behaviour is the standard JDK NPE.
     */
    @Test
    void staticGetNamesThrowsNPEWhenArgumentIsNull() {
        assertThrows(NullPointerException.class, () -> ConfigMappingInterface.getNames(null));
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("successfulNameMapProvider")
    @DisplayName("getNames() produces the expected map for valid configuration interfaces")
    void getNamesProducesExpectedMap(String interfaceClassName, String expectedJson, String _description) throws Exception {
        // Load the interface class.
        Class<?> iface = Class.forName(interfaceClassName);
        // Build the ConfigMappingInterface metadata.
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(iface);
        // Actual result.
        Map<String, Map<String, Set<String>>> actual = cfg.getNames();
        // Parse the expected JSON into the same type.
        Map<String, Map<String, Set<String>>> expected = parseJson(expectedJson);
        assertEquals(expected, actual, "The name map does not match the expected structure");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("exceptionProvider")
    @DisplayName("getNames() throws the correct exception for illegal configuration interfaces")
    void getNamesThrowsForIllegalInterfaces(String interfaceClassName, Class<? extends Throwable> expectedException, String _description) throws Exception {
        Class<?> iface = Class.forName(interfaceClassName);
        ConfigMappingInterface cfg = ConfigMappingInterface.getConfigurationInterface(iface);
        assertThrows(expectedException, cfg::getNames);
    }
}
