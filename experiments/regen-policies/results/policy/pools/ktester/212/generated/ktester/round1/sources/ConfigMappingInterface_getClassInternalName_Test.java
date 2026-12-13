package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;

class ConfigMappingInterface_getClassInternalName_Test {

    /**
     * Simple interface used only for the purpose of the test.
     */
    interface DummyInterface {
    }

    /**
     * Another interface placed in a sub‑package to ensure the class name contains several dots.
     */
    interface SubPackageInterface {
    }

    // ------------------------------------------------------------------------
    private ConfigMappingInterface createMappingWithClassName(String className) throws Exception {
        // Use the public constructor that the library provides (interface type,
        // super‑type array, property array). The actual values of the latter two
        // are irrelevant for these tests.
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // Inject the desired className (private final field) using reflection.
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(mapping, className);
        return mapping;
    }

    private static Stream<Arguments> provideNormalCases() {
        return Stream.of(// Standard class names with package separators
        Arguments.of("com.example.MyClass", "com/example/MyClass", "When className is \"com.example.MyClass\", replace '.' with '/'"), Arguments.of("org.eclipse.microprofile.config.Config", "org/eclipse/microprofile/config/Config", "When className contains multiple package segments, all '.' characters are replaced."), // Class name without any package separator
        Arguments.of("MyClass", "MyClass", "When className has no '.' characters, the method should return the original string unchanged."), // Edge cases with leading, trailing, or consecutive dots
        Arguments.of(".leading.Dot", "/leading/Dot", "When className starts with a dot, it should be replaced resulting in a leading '/' in the output."), Arguments.of("trailing.Dot.", "trailing/Dot/", "When className ends with a dot, the trailing '.' is replaced with '/' resulting in a trailing '/' in the output."), Arguments.of("multiple...dots", "multiple///dots", "When className contains consecutive dots, each '.' is replaced, producing multiple '/' characters."), // Empty and whitespace class names
        Arguments.of("", "", "An empty className should remain empty after replacement."), Arguments.of(" ", " ", "A className consisting of a single space should remain unchanged because there are no '.' characters."), // Single dot handling
        Arguments.of(".", "/", "A className consisting of a single dot should be replaced by a single forward slash."), // Double dot handling
        Arguments.of("..", "//", "Two consecutive dots should each be replaced, yielding two slashes."), // Dot with surrounding characters
        Arguments.of(".a.", "/a/", "Dots at the start and end of the string are replaced while the middle character remains unchanged."), // Class name containing existing slash characters
        Arguments.of("com/example.MyClass", "com/example/MyClass", "Existing '/' characters are left untouched; only '.' characters are converted to '/'."), // Inner class delimiter ($) preservation
        Arguments.of("com.example.Outer$Inner", "com/example/Outer$Inner", "The '$' used for inner classes must remain unchanged while '.' are replaced."), // Numeric and underscore segments
        Arguments.of("com.example.v1_2.Class_Name", "com/example/v1_2/Class_Name", "Digits and underscores are treated as ordinary characters; only '.' are transformed."), // Unicode characters handling
        Arguments.of("com.exämple.测试", "com/exämple/测试", "Unicode characters are preserved; the method only replaces '.' with '/'."), // Mixed dot and slash sequences
        Arguments.of("a..b/.c", "a//b//c", "Combination of consecutive dots and existing slashes results in each '.' becoming '/' while existing '/' stay unchanged."));
    }

    /**
     * Verify that {@code getClassInternalName()} simply replaces the dot
     * separators of the implementation class name with slashes.
     */
    @Test
    void getClassInternalName_replacesDotsWithSlashes() {
        // Build a ConfigMappingInterface instance for DummyInterface.
        ConfigMappingInterface mapping = new ConfigMappingInterface(DummyInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // Expected value is the implementation class name (as returned by getClassName())
        // with every '.' replaced by '/'.
        String expected = mapping.getClassName().replace('.', '/');
        assertEquals(expected, mapping.getClassInternalName(), "The internal name should be the class name with '.' replaced by '/'");
    }

    /**
     * Verify the same behaviour when the implementation class name contains multiple
     * package components (i.e. several dots).
     */
    @Test
    void getClassInternalName_multiplePackageComponents() {
        // Build a ConfigMappingInterface instance for SubPackageInterface.
        ConfigMappingInterface mapping = new ConfigMappingInterface(SubPackageInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        String expected = mapping.getClassName().replace('.', '/');
        assertEquals(expected, mapping.getClassInternalName(), "The internal name should correctly replace all '.' characters with '/'");
    }

    // ------------------------------------------------------------------------
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNormalCases")
    void getClassInternalName_variousInputs(String inputClassName, String expectedInternalName, String description) throws Exception {
        ConfigMappingInterface mapping = createMappingWithClassName(inputClassName);
        assertEquals(expectedInternalName, mapping.getClassInternalName(), () -> "Failed for case: " + description);
    }

    // ------------------------------------------------------------------------
    @Test
    void getClassInternalName_nullClassName_throwsNPE() throws Exception {
        ConfigMappingInterface mapping = createMappingWithClassName(null);
        assertThrows(NullPointerException.class, mapping::getClassInternalName, "Invoking getClassInternalName() with a null className should throw NullPointerException.");
    }
}
