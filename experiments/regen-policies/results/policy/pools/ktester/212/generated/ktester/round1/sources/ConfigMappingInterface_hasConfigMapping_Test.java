package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_hasConfigMapping_Test {

    /**
     * Test interface annotated with {@link ConfigMapping}.
     */
    @ConfigMapping(prefix = "test")
    interface AnnotatedConfig {

        String value();
    }

    /**
     * Test interface without any {@link ConfigMapping} annotation.
     */
    interface PlainConfig {

        String value();
    }

    /**
     * Interface annotated with {@link ConfigMapping}.
     */
    @ConfigMapping(prefix = "annotated")
    interface AnnotatedInterface {

        String value();
    }

    /**
     * Plain interface without any annotation.
     */
    interface PlainInterface {

        String value();
    }

    /**
     * Concrete class annotated with {@link ConfigMapping}.
     */
    @ConfigMapping(prefix = "annotatedClass")
    static class AnnotatedClass {

        public String value() {
            return "x";
        }
    }

    /**
     * Plain concrete class without any annotation.
     */
    static class PlainClass {

        public String value() {
            return "x";
        }
    }

    /**
     * Parent interface annotated – child does NOT redeclare the annotation.
     */
    @ConfigMapping(prefix = "parent")
    interface ParentAnnotatedInterface {

        String parentValue();
    }

    /**
     * Child interface inherits from the annotated parent but does not have the annotation itself.
     */
    interface ChildInterface extends ParentAnnotatedInterface {

        String childValue();
    }

    /**
     * Generic interface annotated with {@link ConfigMapping}.
     */
    @ConfigMapping(prefix = "generic")
    interface GenericAnnotatedInterface<T> {

        T get();
    }

    /**
     * Provides a stream of arguments: the class to analyse, the expected result
     * of {@code hasConfigMapping()}, and a short description used as the test
     * display name.
     */
    private static Stream<Arguments> hasConfigMappingProvider() {
        return Stream.of(// annotated interface → true
        Arguments.of(AnnotatedInterface.class, true, "annotated interface returns true"), // plain interface → false
        Arguments.of(PlainInterface.class, false, "non‑annotated interface returns false"), // plain class → false
        Arguments.of(PlainClass.class, false, "non‑annotated class returns false"), // annotated class → true
        Arguments.of(AnnotatedClass.class, true, "annotated class returns true"), // sub‑interface without inherited annotation → false
        Arguments.of(ChildInterface.class, false, "annotation not inherited on sub‑interface returns false"), // generic annotated interface → true
        Arguments.of(GenericAnnotatedInterface.class, true, "generic annotated interface returns true"));
    }

    /**
     * Verify that {@code hasConfigMapping()} returns {@code true} when the interface is annotated
     * with {@link ConfigMapping}.
     */
    @Test
    void hasConfigMappingWhenAnnotationPresent() {
        // The constructor expects: interface type, super‑type array and property array.
        ConfigMappingInterface mapping = new ConfigMappingInterface(AnnotatedConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        assertTrue(mapping.hasConfigMapping(), "Expected hasConfigMapping() to be true for an interface annotated with @ConfigMapping");
    }

    /**
     * Verify that {@code hasConfigMapping()} returns {@code false} when the interface is not
     * annotated with {@link ConfigMapping}.
     */
    @Test
    void hasConfigMappingWhenAnnotationAbsent() {
        ConfigMappingInterface mapping = new ConfigMappingInterface(PlainConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        assertFalse(mapping.hasConfigMapping(), "Expected hasConfigMapping() to be false for an interface without @ConfigMapping");
    }

    /**
     * Ensure that the method works correctly for a class that is {@code null} – this is a defensive
     * check. The implementation does not guard against a null {@code interfaceType} because the
     * constructor never allows it, but we still verify that a {@link NullPointerException} is
     * thrown rather than an unexpected behaviour.
     */
    @Test
    void hasConfigMappingWithNullInterface() {
        // The constructor will throw NPE when we pass null, which is the expected contract.
        assertThrows(NullPointerException.class, () -> {
            new ConfigMappingInterface(null, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        });
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("hasConfigMappingProvider")
    void hasConfigMapping_variousTypes(Class<?> type, boolean expected, String _displayName) {
        // Try to obtain the metadata object via the public factory method.
        ConfigMappingInterface mapping = ConfigMappingInterface.getConfigurationInterface(type);
        // The factory method returns null for non‑interface types (plain classes) and for
        // generic interfaces in the current implementation. In those cases we fall back
        // to the package‑private constructor which is used elsewhere in the test suite.
        ConfigMappingInterface effectiveMapping = (mapping != null) ? mapping : new ConfigMappingInterface(type, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // Verify that the method under test returns the expected boolean.
        assertEquals(expected, effectiveMapping.hasConfigMapping(), () -> String.format("hasConfigMapping() for %s should be %s", type.getSimpleName(), expected));
    }

    /**
     * Verify that {@code hasConfigMapping()} returns {@code true} when the interface
     * is annotated with {@link ConfigMapping}. This test uses the package‑private
     * constructor directly to demonstrate that both construction paths behave
     * identically.
     */
    @Test
    void hasConfigMappingWhenAnnotationPresent_usingConstructor() {
        ConfigMappingInterface mapping = new ConfigMappingInterface(AnnotatedInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        assertTrue(mapping.hasConfigMapping(), "Expected hasConfigMapping() to be true for an interface annotated with @ConfigMapping");
    }

    /**
     * Verify that {@code hasConfigMapping()} returns {@code false} when the interface
     * is not annotated with {@link ConfigMapping}.
     */
    @Test
    void hasConfigMappingWhenAnnotationAbsent_usingConstructor() {
        ConfigMappingInterface mapping = new ConfigMappingInterface(PlainInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        assertFalse(mapping.hasConfigMapping(), "Expected hasConfigMapping() to be false for an interface without @ConfigMapping");
    }
}
