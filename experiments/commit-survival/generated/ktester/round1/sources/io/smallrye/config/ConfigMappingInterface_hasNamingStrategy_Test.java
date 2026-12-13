package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.lang.reflect.ReflectPermission;
import java.security.Permission;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_hasNamingStrategy_Test {

    @ConfigMapping(prefix = "annotated")
    static interface InnerAnnotatedConfig {

        String dummy();
    }

    @ConfigMapping(prefix = "annotated")
//     static interface InnerAnnotatedConfig {

        String dummy();
    }

    @ConfigMapping(prefix = "annotated")
//     static interface InnerAnnotatedConfig {

        String dummy();
    }

    @ConfigMapping(prefix = "annotated")
//     static interface InnerAnnotatedConfig {

        String dummy();
    }

    /**
     * Annotated interface – dummy methods not used in this test.
     */
    @ConfigMapping(prefix = "annotated")
    interface AnnotatedConfig {

        String dummy();
    }

    /**
     * Non‑annotated interface – dummy methods not used in this test.
     */
    interface NonAnnotatedConfig {

        String dummy();
    }

    /**
     * Plain (non‑annotated) interface.
     */
    interface PlainConfig {

        String dummy();
    }

    /**
     * Sub‑interface that does NOT redeclare the annotation.
     */
    interface SubConfigWithoutAnnotation extends AnnotatedConfig {
    }

    /**
     * Annotated interface that also carries another runtime annotation.
     */
    @Deprecated
    @ConfigMapping(prefix = "annotated")
    interface AnnotatedWithOtherAnnotations {

        String dummy();
    }

    /**
     * Generic annotated interface – type parameters must not affect detection.
     */
    @ConfigMapping(prefix = "annotated")
    interface GenericAnnotatedConfig<T> {

        T dummy();
    }

    /**
     * Outer class containing a static inner annotated interface.
     */
    static class OuterClass {

        @ConfigMapping(prefix = "annotated")
        static interface InnerAnnotatedConfig {

            String dummy();
        }
    }

    @ConfigMapping(prefix = "annotated")
//     static interface InnerAnnotatedConfig {

        String dummy();
    }

    @ConfigMapping(prefix = "annotated")
//     static interface InnerAnnotatedConfig {

        String dummy();
    }

    /**
     * Concrete class (not an interface) annotated with {@code @ConfigMapping}.
     */
    @ConfigMapping(prefix = "annotated")
    static class ClassAnnotatedConfig {

        public String dummy() {
            return "value";
        }
    }

    /**
     * Provides all normal test cases for {@link ConfigMappingInterface#hasNamingStrategy()}.
     *
     * Each argument consists of:
     * <ul>
     *   <li>the class to be wrapped by {@code ConfigMappingInterface}</li>
     *   <li>the expected boolean result</li>
     *   <li>a short description (used as the test display name)</li>
     * </ul>
     */
    private static Stream<Arguments> provideHasNamingStrategyCases() {
        return Stream.of(Arguments.of(AnnotatedConfig.class, true, "Annotated interface → true"), Arguments.of(PlainConfig.class, false, "Non‑annotated interface → false"), Arguments.of(SubConfigWithoutAnnotation.class, false, "Sub‑interface without its own annotation → false"), Arguments.of(AnnotatedWithOtherAnnotations.class, true, "Annotated interface with extra annotations → true"), Arguments.of(GenericAnnotatedConfig.class, true, "Generic annotated interface → true"), Arguments.of(OuterClass.InnerAnnotatedConfig.class, true, "Static inner annotated interface → true"), Arguments.of(ClassAnnotatedConfig.class, true, "Annotated concrete class → true"));
    }

    @Test
    void hasNamingStrategyReturnsTrueWhenInterfaceIsAnnotated() {
        // Given: a ConfigMappingInterface built for an interface that carries @ConfigMapping
        ConfigMappingInterface mapping = new ConfigMappingInterface(AnnotatedConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // When / Then
        assertTrue(mapping.hasNamingStrategy(), "Expected hasNamingStrategy() to return true for an interface annotated with @ConfigMapping");
    }

    @Test
    void hasNamingStrategyReturnsFalseWhenInterfaceIsNotAnnotated() {
        // Given: a ConfigMappingInterface built for an interface without @ConfigMapping
        ConfigMappingInterface mapping = new ConfigMappingInterface(NonAnnotatedConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // When / Then
        assertFalse(mapping.hasNamingStrategy(), "Expected hasNamingStrategy() to return false for an interface without @ConfigMapping");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("provideHasNamingStrategyCases")
    void hasNamingStrategy_variousScenarios(Class<?> interfaceClass, boolean expected, String _displayName) {
        // Given a ConfigMappingInterface built for the supplied class
        ConfigMappingInterface mapping = new ConfigMappingInterface(interfaceClass, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // When
        boolean result = mapping.hasNamingStrategy();
        // Then
        assertEquals(expected, result, () -> "hasNamingStrategy() for " + interfaceClass.getName() + " should be " + expected);
    }

    @Test
    void hasNamingStrategy_throws_NullPointerException_whenInterfaceTypeIsNull() {
        // Construct a ConfigMappingInterface with a null internal type.
        ConfigMappingInterface mapping = new ConfigMappingInterface(null, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // The method dereferences the internal field, so a NPE is expected.
        assertThrows(NullPointerException.class, mapping::hasNamingStrategy, "Calling hasNamingStrategy() on a mapping with a null interface type must throw NPE");
    }

    @Test
    void hasNamingStrategy_propagates_SecurityException_whenReflectionIsDenied() {
        // Install a restrictive SecurityManager that denies reflective access to annotations.
        SecurityManager original = System.getSecurityManager();
        System.setSecurityManager(new SecurityManager() {

            @Override
            public void checkPermission(Permission perm) {
                // Deny reflective permission checks.
                if (perm instanceof ReflectPermission) {
                    throw new SecurityException("Reflective access denied by test SecurityManager");
                }
                // Delegate other permissions to the original manager, if any.
                if (original != null) {
                    original.checkPermission(perm);
                }
            }
        });
        try {
            ConfigMappingInterface mapping = new ConfigMappingInterface(AnnotatedConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
            // Expect the SecurityException to bubble up from getAnnotation(...)
            assertThrows(SecurityException.class, mapping::hasNamingStrategy, "hasNamingStrategy() should propagate SecurityException when annotation access is denied");
        } finally {
            // Restore the original SecurityManager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }
}