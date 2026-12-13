package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ConfigMappingClass_getClassName_Test {

    class DummyConfig {
    }

    class FirstConfig {
    }

    class SecondConfig {
    }

    /**
     * Helper that creates a {@link ConfigMappingClass} instance and forces the
     * internal {@code interfaceName} field to the supplied value using reflection.
     *
     * @param interfaceName the value to set into the private field (may be {@code null})
     * @return a ready‑to‑test {@code ConfigMappingClass} instance
     */
    private static ConfigMappingClass createWithInterfaceName(String interfaceName) {
        // Use any dummy class for the public constructor – the actual value will be overwritten.
        ConfigMappingClass instance = new ConfigMappingClass(Object.class);
        try {
            Field field = ConfigMappingClass.class.getDeclaredField("interfaceName");
            field.setAccessible(true);
            // The field is final; reflection can still modify it for testing purposes.
            field.set(instance, interfaceName);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError("Failed to set interfaceName via reflection", e);
        }
        return instance;
    }

    /**
     * Supplies test data for the parameterised {@code getClassName} test.
     *
     * Each {@link org.junit.jupiter.params.provider.Arguments} consists of:
     * <ul>
     *   <li>the value to inject into the private {@code interfaceName} field</li>
     *   <li>the expected result from {@code getClassName()}</li>
     *   <li>a human‑readable description used as the test display name</li>
     * </ul>
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> classNameProvider() {
        // 10,000 characters
        String veryLong = "a".repeat(10_000);
        return Stream.of(// typical interface name
        org.junit.jupiter.params.provider.Arguments.of("com.example.MyConfig", "com.example.MyConfig", "Typical fully‑qualified interface name"), // empty interface name
        org.junit.jupiter.params.provider.Arguments.of("", "", "Empty string as interface name"), // null interface name
        org.junit.jupiter.params.provider.Arguments.of(null, null, "Null interface name"), // whitespace only
        org.junit.jupiter.params.provider.Arguments.of("   ", "   ", "String consisting only of whitespace"), // very long interface name
        org.junit.jupiter.params.provider.Arguments.of(veryLong, veryLong, "Very long (10,000 characters) interface name"), // special characters
        org.junit.jupiter.params.provider.Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "!@#$%^&*()_+-=[]{}|;':\",.<>/?`~", "Interface name with assorted special characters"), // Unicode characters
        org.junit.jupiter.params.provider.Arguments.of("配置类", "配置类", "Interface name containing Unicode (non‑ASCII) characters"), // leading and trailing spaces
        org.junit.jupiter.params.provider.Arguments.of(" com.example.Config ", " com.example.Config ", "Interface name with leading and trailing spaces"));
    }

    /**
     * Verify that {@link ConfigMappingClass#getClassName()} returns a non‑null
     * string that contains the simple name of the supplied class type.
     */
    @Test
    void getClassNameContainsSimpleClassName() {
        // Arrange – a simple interface to be used as the mapping type
        class DummyConfig {
        }
        // Act
        ConfigMappingClass mappingClass = new ConfigMappingClass(DummyConfig.class);
        String className = mappingClass.getClassName();
        // Assert
        assertNotNull(className, "className must not be null");
        assertTrue(className.contains(DummyConfig.class.getSimpleName()), () -> "className [" + className + "] should contain the simple name of the class type");
    }

    /**
     * Verify that two different class types produce different generated class names.
     */
    @Test
    void getClassNameIsDifferentForDifferentTypes() {
        // Arrange
        class FirstConfig {
        }
        class SecondConfig {
        }
        ConfigMappingClass first = new ConfigMappingClass(FirstConfig.class);
        ConfigMappingClass second = new ConfigMappingClass(SecondConfig.class);
        // Act
        String firstName = first.getClassName();
        String secondName = second.getClassName();
        // Assert
        assertNotNull(firstName);
        assertNotNull(secondName);
        assertNotEquals(firstName, secondName, () -> "Generated class names for different types should differ: " + firstName + " vs " + secondName);
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("classNameProvider")
    @DisplayName("ConfigMappingClass#getClassName() returns the injected interface name")
    void getClassName_returnsInjectedValue(String injectedInterfaceName, String expected, String description) {
        // Arrange – create an instance with the desired internal state
        ConfigMappingClass mapping = createWithInterfaceName(injectedInterfaceName);
        // Act
        String actual = mapping.getClassName();
        // Assert – the method should return exactly what we injected (including null)
        assertEquals(expected, actual, () -> "Expected getClassName() to return [" + expected + "] but got [" + actual + "]");
    }
}
