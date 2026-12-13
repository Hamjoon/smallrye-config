package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

// Mockito not strictly required but kept from template
@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getClassInternalName_Test {

    private ConfigMappingInterface mapping;

    /**
     * Simple interface used only for constructing a ConfigMappingInterface instance.
     */
    interface DummyInterface {
    }

    class NoPackageDummy {
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor is package‑private, therefore we can call it directly from this test class
        // (the test class resides in the same package as ConfigMappingInterface).
        mapping = new ConfigMappingInterface(DummyInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        mapping = null;
    }

    /**
     * Helper that creates a {@link ConfigMappingInterface} instance and forces the
     * private {@code className} field to the supplied value via reflection.
     *
     * @param className the value we want {@code getClassInternalName()} to operate on
     * @return a ready‑to‑use {@link ConfigMappingInterface}
     */
    private static ConfigMappingInterface createMappingWithClassName(String className) {
        ConfigMappingInterface instance = new ConfigMappingInterface(DummyInterface.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        try {
            Field f = ConfigMappingInterface.class.getDeclaredField("className");
            f.setAccessible(true);
            // The field is final, but reflection can still modify it for testing purposes.
            f.set(instance, className);
        } catch (ReflectiveOperationException e) {
            throw new RuntimeException("Failed to set className via reflection", e);
        }
        return instance;
    }

    /**
     * Supplies all test cases defined in the JSON document, grouped by description.
     */
    private static Stream<Arguments> classNameProvider() {
        return Stream.of(// Standard class name conversion
        Arguments.of("com.example.MyConfig", "com/example/MyConfig", "Typical fully‑qualified name"), Arguments.of("MyConfig", "MyConfig", "Name without any dot"), // Edge cases with dot positions
        Arguments.of("com..example..MyConfig", "com//example//MyConfig", "Consecutive dots become consecutive slashes"), Arguments.of(".MyConfig", "/MyConfig", "Leading dot becomes leading slash"), Arguments.of("com.example.", "com/example/", "Trailing dot becomes trailing slash"), Arguments.of("", "", "Empty class name stays empty"), // Exception handling (null)
        Arguments.of(null, NullPointerException.class.getName(), "Null className should cause NPE"), // Unicode and special characters
        Arguments.of("com.exämple.配置", "com/exämple/配置", "Unicode characters are preserved, only dots change"), Arguments.of("com.example.Outer$Inner", "com/example/Outer$Inner", "Inner‑class separator '$' is untouched"), // Only dot characters
        Arguments.of("...", "///", "Three dots become three slashes"), // Mixed dot and slash characters
        Arguments.of("com/example.MyConfig", "com/example/MyConfig", "Existing '/' stays, '.' becomes '/'"), // Multiple leading and trailing dots
        Arguments.of("..com.example", "//com/example", "Two leading dots become two leading slashes"), Arguments.of("com.example..", "com/example//", "Two trailing dots become two trailing slashes"), // Whitespace handling
        Arguments.of(" com .example . MyConfig ", " com /example / MyConfig ", "Spaces are preserved, only '.' is replaced"), // Dot combined with other punctuation
        Arguments.of("com.example-foo.Bar", "com/example-foo/Bar", "Hyphens stay untouched"));
    }

    @Test
    void getClassInternalNameReplacesDotsWithSlashes() {
        // Build the expected class name exactly as the constructor does:
        //   interfaceType.getName() + interfaceType.getName().hashCode() + "Impl"
        String rawClassName = DummyInterface.class.getName() + DummyInterface.class.getName().hashCode() + "Impl";
        // The internal name is the raw name with '.' replaced by '/'
        String expectedInternalName = rawClassName.replace('.', '/');
        assertEquals(expectedInternalName, mapping.getClassInternalName(), "The internal name should replace '.' with '/'");
    }

    @Test
    void getClassInternalNameIsIdempotent() {
        String first = mapping.getClassInternalName();
        String second = mapping.getClassInternalName();
        assertEquals(first, second, "Repeated calls must return the same value");
    }

    @Test
    void getClassInternalNameHandlesNoDots() {
        // Create a dummy interface in the default (no‑package) context via an anonymous class
        // to guarantee a class name without a dot.
        class NoPackageDummy {
        }
        // Use reflection to obtain the Class object for the synthetic class.
        Class<?> noPkgClass = NoPackageDummy.class;
        ConfigMappingInterface noPkgMapping = new ConfigMappingInterface(noPkgClass, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // Expected raw name: simple name + hashcode + "Impl" (no package, thus no dots)
        String raw = noPkgClass.getName() + noPkgClass.getName().hashCode() + "Impl";
        // Since there are no dots, replace does nothing
        String expected = raw.replace('.', '/');
        assertEquals(expected, noPkgMapping.getClassInternalName(), "When the class name contains no dots the method should return the raw name unchanged");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("classNameProvider")
    void getClassInternalNameVariousScenarios(String className, String expectedResult, String description) {
        ConfigMappingInterface testMapping = createMappingWithClassName(className);
        if (className == null) {
            // Expect a NullPointerException when className is null
            assertThrows(NullPointerException.class, testMapping::getClassInternalName, "Calling getClassInternalName() with a null className should throw NPE");
        } else {
            String actual = testMapping.getClassInternalName();
            assertEquals(expectedResult, actual, () -> "Failed for case: " + description + " – expected \"" + expectedResult + "\" but got \"" + actual + "\"");
        }
    }
}