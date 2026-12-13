package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ConfigMappingClass_getClassName_Test {

    /**
     * A dummy interface used as a source type for the mapping.
     */
    interface SampleInterface {
        // no members needed
    }

    /**
     * Another dummy type – distinct from {@link SampleInterface}.
     */
    static class FirstSample {
        // no members needed
    }

    /**
     * Yet another dummy type – distinct from {@link FirstSample}.
     */
    static class SecondSample {
        // no members needed
    }

    /**
     * Edge‑case scenarios where the internal {@code interfaceName} field is forced
     * to a specific value (including {@code null}) via reflection.
     *
     * <p>Each argument consists of the value to inject into {@code interfaceName}
     * and a short description used only for readability.</p>
     */
    private static Stream<Arguments> provideInterfaceNameScenarios() {
        return Stream.of(Arguments.of("com.example.MyConfig", "non‑empty explicit name"), Arguments.of("", "empty string"), Arguments.of(null, "null value"));
    }

    /**
     * Verify that {@link ConfigMappingClass#getClassName()} returns a non‑null,
     * non‑empty string that contains the simple name of the class used to create the
     * {@code ConfigMappingClass} instance.
     */
    @Test
    void getClassNameContainsSimpleClassName() {
        // GIVEN a ConfigMappingClass created for a sample interface
        ConfigMappingClass mapping = new ConfigMappingClass(SampleInterface.class);
        // WHEN we retrieve the generated class name
        String className = mapping.getClassName();
        // THEN the result must be non‑null, non‑empty and contain the simple name of the class
        assertNotNull(className, "className should not be null");
        assertFalse(className.isEmpty(), "className should not be empty");
        assertTrue(className.contains(SampleInterface.class.getSimpleName()), "className should contain the simple name of the supplied class");
    }

    /**
     * Verify that two different source classes produce two different interface names.
     */
    @Test
    void differentSourceClassesYieldDifferentNames() {
        // GIVEN two ConfigMappingClass instances built from different source classes
        ConfigMappingClass mappingA = new ConfigMappingClass(FirstSample.class);
        ConfigMappingClass mappingB = new ConfigMappingClass(SecondSample.class);
        // WHEN we obtain their generated class names
        String nameA = mappingA.getClassName();
        String nameB = mappingB.getClassName();
        // THEN the names must be distinct
        assertNotEquals(nameA, nameB, "Interface names for different source classes should differ");
    }

    /**
     * For every scenario supplied by {@link #provideInterfaceNameScenarios()},
     * the test forces the private {@code interfaceName} field to the given value
     * and asserts that {@link ConfigMappingClass#getClassName()} returns exactly that
     * value (or {@code null} when appropriate) without throwing an exception.
     */
    @ParameterizedTest(name = "[{index}] interfaceName = {0}")
    @MethodSource("provideInterfaceNameScenarios")
    void getClassNameRespectsInjectedInterfaceName(String injectedValue, String _description) throws Exception {
        // GIVEN a ConfigMappingClass instance (the concrete class used for construction is irrelevant)
        ConfigMappingClass mapping = new ConfigMappingClass(SampleInterface.class);
        // Use reflection to replace the final private field `interfaceName`
        Field field = ConfigMappingClass.class.getDeclaredField("interfaceName");
        field.setAccessible(true);
        // In recent JVMs a final field can still be overwritten via reflection when made accessible.
        field.set(mapping, injectedValue);
        // WHEN we call getClassName()
        String result = mapping.getClassName();
        // THEN the result must be exactly the injected value (including null)
        assertEquals(injectedValue, result, () -> "Expected getClassName() to return the injected value [" + injectedValue + "]");
    }
}
