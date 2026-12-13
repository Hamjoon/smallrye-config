package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getInterfaceType_Test {

    private ConfigMappingInterface simpleMapping;

    private ConfigMappingInterface anotherMapping;

    interface InnerConfig {

        String bar();
    }

//     interface InnerConfig {

        String bar();
    }

    // top‑level inner interface used in the parameterized tests
//     interface InnerConfig {

        String bar();
    }

//     interface InnerConfig {

        String bar();
    }

//     interface InnerConfig {

        String bar();
    }

    // Simple configuration interface
    interface SimpleConfig {

        String name();
    }

    // Another configuration interface with a primitive property
    interface AnotherConfig {

        int value();
    }

    // Plain custom interface used in the parameterized tests
    interface TestConfig {

        String foo();
    }

    // Static nested interface used in the parameterized tests
    static class Outer {

        interface InnerConfig {

            String bar();
        }
    }

//     interface InnerConfig {

        String bar();
    }

//     interface InnerConfig {

        String bar();
    }

    // Interface hierarchy used in the parameterized tests
    interface BaseConfig {

        String base();
    }

    interface SubConfig extends BaseConfig {

        String sub();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create ConfigMappingInterface instances using the package‑private constructor.
        // The constructor signature is:
        // ConfigMappingInterface(Class<?> interfaceType,
        //                        ConfigMappingInterface[] superTypes,
        //                        Property[] properties)
        simpleMapping = new ConfigMappingInterface(SimpleConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        anotherMapping = new ConfigMappingInterface(AnotherConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references – not strictly necessary but keeps the test tidy.
        simpleMapping = null;
        anotherMapping = null;
    }

    /* --------------------------------------------------------------------- *
     *  Parameterized tests for *valid* interface types (JSON group)        *
     * --------------------------------------------------------------------- */
    private static Stream<Arguments> validInterfaceProvider() {
        return Stream.of(// standard java.util.List
        Arguments.of(java.util.List.class, java.util.List.class, "Standard java.util.List interface"), // custom test interface
        Arguments.of(TestConfig.class, TestConfig.class, "Custom TestConfig interface"), // generic raw type java.util.Map
        Arguments.of(java.util.Map.class, java.util.Map.class, "Raw type of generic interface java.util.Map"), // static nested interface Outer.InnerConfig
        Arguments.of(Outer.InnerConfig.class, Outer.InnerConfig.class, "Static nested interface Outer.InnerConfig"), // interface that extends another one (SubConfig)
        Arguments.of(SubConfig.class, SubConfig.class, "Interface SubConfig extending BaseConfig"));
    }

    @Test
    void getInterfaceTypeReturnsExactClassProvidedAtConstruction() {
        assertEquals(SimpleConfig.class, simpleMapping.getInterfaceType(), "getInterfaceType() should return the interface class supplied to the constructor");
        assertEquals(AnotherConfig.class, anotherMapping.getInterfaceType(), "getInterfaceType() should return the interface class supplied to the constructor");
    }

    @Test
    void getInterfaceTypeIsConsistentAcrossMultipleCalls() {
        Class<?> firstCall = simpleMapping.getInterfaceType();
        Class<?> secondCall = simpleMapping.getInterfaceType();
        assertSame(firstCall, secondCall, "Multiple invocations of getInterfaceType() should return the same Class instance");
    }

    @Test
    void getInterfaceTypeNeverReturnsNull() {
        assertNotNull(simpleMapping.getInterfaceType(), "getInterfaceType() must never return null for a properly constructed mapping");
        assertNotNull(anotherMapping.getInterfaceType(), "getInterfaceType() must never return null for a properly constructed mapping");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("validInterfaceProvider")
    void getInterfaceTypeReturnsProvidedInterface(Class<?> supplied, Class<?> expected, String description) {
        ConfigMappingInterface mapping = new ConfigMappingInterface(supplied, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        assertEquals(expected, mapping.getInterfaceType(), () -> "Expected getInterfaceType() to return " + expected.getName() + " for " + description);
    }

    @Test
    void getInterfaceTypeWithNullArgument() {
        // The constructor is expected to reject a null interface type.
        assertThrows(NullPointerException.class, () -> new ConfigMappingInterface(null, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES), "Passing null to the constructor should throw NullPointerException");
    }

    @Test
    void getInterfaceTypeWithNonInterfaceClass() {
        // java.lang.String is a concrete class, not an interface.
        assertThrows(IllegalArgumentException.class, () -> new ConfigMappingInterface(String.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES), "Constructor should reject non‑interface types and throw IllegalArgumentException");
    }

    @Test
    void getInterfaceTypeWithPrimitiveType() {
        // Primitive types are not interfaces.
        assertThrows(IllegalArgumentException.class, () -> new ConfigMappingInterface(int.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES), "Constructor should reject primitive types and throw IllegalArgumentException");
    }

    @Test
    void getInterfaceTypeWithArrayType() {
        // Array types are not interfaces.
        assertThrows(IllegalArgumentException.class, () -> new ConfigMappingInterface(String[].class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES), "Constructor should reject array types and throw IllegalArgumentException");
    }
}