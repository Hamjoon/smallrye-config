package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
// <-- added
// import org.eclipse.microprofile.config.inject.ConfigMapping;

// <-- added import
@ExtendWith(MockitoExtension.class)
class ConfigMappingLoader_validateAnnotations_Test {

    /**
     * A concrete class annotated with {@code @ConfigMapping}. Should trigger validation failure.
     */
    @ConfigMapping(prefix = "invalid")
    static class InvalidConfigMappingClass {
        // empty
    }

    /**
     * An interface annotated with {@code @ConfigProperties}. Should trigger validation failure.
     */
    @ConfigProperties(prefix = "invalid")
    interface InvalidConfigPropertiesInterface {
        // empty
    }

    /**
     * A valid interface annotated with {@code @ConfigMapping}. No exception expected.
     */
    @ConfigMapping(prefix = "valid")
    interface ValidConfigMappingInterface {

        String name();
    }

    /**
     * A plain class without any mapping annotation. No exception expected.
     */
    static class PlainClass {
        // empty
    }

    /**
     * A concrete class annotated with {@code @ConfigMapping}. Should trigger validation failure.
     */
    @ConfigMapping(prefix = "invalid")
    static class AnnotatedClassWithConfigMapping {
    }

    /**
     * An interface annotated with {@code @ConfigProperties}. Should trigger validation failure.
     */
    @ConfigProperties(prefix = "invalid")
    interface AnnotatedInterfaceWithConfigProperties {
    }

    /**
     * A plain interface without any mapping annotation. No exception expected.
     */
    interface PlainInterface {
    }

    /**
     * A concrete class annotated with {@code @ConfigProperties}. No exception expected.
     */
    @ConfigProperties(prefix = "valid")
    static class AnnotatedClassWithConfigProperties {
    }

    /**
     * An interface annotated with {@code @ConfigMapping}. No exception expected.
     */
    @ConfigMapping(prefix = "valid")
    interface AnnotatedInterfaceWithConfigMapping {

        String name();
    }

    /**
     * An abstract class annotated with {@code @ConfigMapping}. Should be rejected like a concrete class.
     */
    @ConfigMapping(prefix = "invalid")
    static abstract class AbstractClassWithConfigMapping {
    }

    /**
     * An abstract class without any relevant annotation. No exception expected.
     */
    static abstract class AbstractPlainClass {
    }

    /**
     * An interface annotated with both {@code @ConfigMapping} and {@code @ConfigProperties}.
     */
    @ConfigMapping(prefix = "both")
    @ConfigProperties(prefix = "both")
    interface InterfaceWithBothAnnotations {
    }

    /**
     * A concrete class annotated with both {@code @ConfigMapping} and {@code @ConfigProperties}.
     */
    @ConfigMapping(prefix = "both")
    @ConfigProperties(prefix = "both")
    static class ClassWithBothAnnotations {
    }

    /**
     * Provides all test cases from the JSON specification except the security‑related ones.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the {@code Class<?>} to validate</li>
     *   <li>the expected exception type (or {@code null} when no exception is expected)</li>
     *   <li>a short description (used as the test name)</li>
     * </ul>
     */
    static Stream<Arguments> provideValidateAnnotationsCases() {
        return Stream.of(// ---- group: validateAnnotations ----
        Arguments.of(AnnotatedClassWithConfigMapping.class, IllegalArgumentException.class, "A concrete class annotated with @ConfigMapping should cause a mapping‑annotation‑not‑supported exception."), Arguments.of(AnnotatedInterfaceWithConfigProperties.class, IllegalArgumentException.class, "An interface annotated with @ConfigProperties should cause a properties‑annotation‑not‑supported exception."), Arguments.of(PlainClass.class, null, "A plain concrete class without any relevant annotations must pass validation."), Arguments.of(PlainInterface.class, null, "A plain interface without any relevant annotations must pass validation."), Arguments.of(AnnotatedClassWithConfigProperties.class, null, "A concrete class annotated with @ConfigProperties should NOT trigger the interface‑only branch."), Arguments.of(AnnotatedInterfaceWithConfigMapping.class, null, "An interface annotated with @ConfigMapping should NOT trigger the class‑only branch."), // ---- group: validateAnnotations_additional ----
        Arguments.of(AbstractClassWithConfigMapping.class, IllegalArgumentException.class, "An abstract class annotated with @ConfigMapping should be treated like any concrete class."), Arguments.of(AbstractPlainClass.class, null, "An abstract class without any relevant annotations must pass validation."), Arguments.of(InterfaceWithBothAnnotations.class, IllegalArgumentException.class, "Interface with both annotations should trigger the @ConfigProperties check (second check wins)."), Arguments.of(ClassWithBothAnnotations.class, IllegalArgumentException.class, "Class with both annotations should trigger the @ConfigMapping check first."), Arguments.of(AnnotatedEnum.class, IllegalArgumentException.class, "An enum annotated with @ConfigMapping must cause the same exception as a class."), Arguments.of(PlainEnum.class, null, "A plain enum without any relevant annotations should pass validation."), Arguments.of(int.class, null, "A primitive type (int) should pass validation without exception."), Arguments.of(null, NullPointerException.class, "Passing a null reference should result in NullPointerException."));
    }

    @Test
    void shouldRejectConfigMappingOnConcreteClass() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.validateAnnotations(AnnotatedClassWithConfigMapping.class), "Expected validateAnnotations to reject @ConfigMapping on a concrete class");
        assertTrue(thrown.getMessage().contains("ConfigMapping"));
    }

    @Test
    void shouldRejectConfigPropertiesOnInterface() {
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.validateAnnotations(AnnotatedInterfaceWithConfigProperties.class), "Expected validateAnnotations to reject @ConfigProperties on an interface");
        assertTrue(thrown.getMessage().contains("ConfigProperties"));
    }

    @Test
    void shouldAcceptValidConfigMappingInterface() {
        assertDoesNotThrow(() -> ConfigMappingLoader.validateAnnotations(AnnotatedInterfaceWithConfigMapping.class), "Valid @ConfigMapping on an interface should not throw");
    }

    @Test
    void shouldAcceptPlainClassWithoutAnnotations() {
        assertDoesNotThrow(() -> ConfigMappingLoader.validateAnnotations(PlainClass.class), "A class without mapping annotations should not throw");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideValidateAnnotationsCases")
    void testValidateAnnotations(Class<?> type, Class<? extends Throwable> expected, String description) {
        if (expected != null) {
            Throwable thrown = assertThrows(expected, () -> ConfigMappingLoader.validateAnnotations(type), () -> "Expected exception of type " + expected.getSimpleName() + " for " + description);
            assertTrue(thrown.getMessage().contains("ConfigMapping") || thrown.getMessage().contains("ConfigProperties"), "Exception message should mention the offending annotation");
        } else {
            assertDoesNotThrow(() -> ConfigMappingLoader.validateAnnotations(type), () -> "No exception expected for " + description);
        }
    }

    /**
     * Simulates a {@link SecurityException} being thrown from {@code Class.isAnnotationPresent}
     * by using a Mockito mock for {@link Class}. The loader should propagate the exception.
     */
    @Test
    void shouldPropagateSecurityExceptionWhenAnnotationCheckFailsOnClass() {
        @SuppressWarnings("unchecked")
        Class<Object> mockClass = (Class<Object>) Mockito.mock(Class.class);
        // The method checks isInterface() first; return false (i.e. a concrete class)
        Mockito.when(mockClass.isInterface()).thenReturn(false);
        // Simulate a security manager denying reflective access
        Mockito.when(mockClass.isAnnotationPresent(ConfigMapping.class)).thenThrow(new SecurityException("access denied"));
        assertThrows(SecurityException.class, () -> ConfigMappingLoader.validateAnnotations(mockClass), "SecurityException should be propagated when annotation access is denied on a class");
    }

    /**
     * Same as above but for an interface annotated with {@code @ConfigProperties}.
     */
    @Test
    void shouldPropagateSecurityExceptionWhenAnnotationCheckFailsOnInterface() {
        @SuppressWarnings("unchecked")
        Class<Object> mockInterface = (Class<Object>) Mockito.mock(Class.class);
        // The method checks isInterface() first; return true (i.e. an interface)
        Mockito.when(mockInterface.isInterface()).thenReturn(true);
        // Simulate a security manager denying reflective access for the @ConfigProperties check
        Mockito.when(mockInterface.isAnnotationPresent(ConfigProperties.class)).thenThrow(new SecurityException("access denied"));
        assertThrows(SecurityException.class, () -> ConfigMappingLoader.validateAnnotations(mockInterface), "SecurityException should be propagated when annotation access is denied on an interface");
    }
}