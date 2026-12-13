package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getClassInternalName_Test {

    private ConfigMappingInterface mappingDummy;

    private ConfigMappingInterface mappingAnother;

    /**
     * Simple interface used only for creating a {@link ConfigMappingInterface} instance.
     */
    interface DummyConfig {
    }

    /**
     * Another interface placed in a sub‑package to test a different fully‑qualified name.
     */
    interface // intentionally lower‑case name to ensure different hash code
    another {
    }

    @BeforeEach
    void setupBeforeEach() {
        // The constructor is package‑private, therefore we can call it directly.
        mappingDummy = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        mappingAnother = new ConfigMappingInterface(another.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up between tests.
        mappingDummy = null;
        mappingAnother = null;
    }

    /**
     * Supplies test data extracted from the JSON specification.
     *
     * Each {@link Arguments} contains:
     * <ul>
     *   <li>The value to assign to the private {@code className} field (may be {@code null}).</li>
     *   <li>The expected outcome:
     *       <ul>
     *         <li>a {@link String} when the method should return a value, or</li>
     *         <li>a {@link Class} of {@link Throwable} when an exception is expected.</li>
     *       </ul>
     *   </li>
     * </ul>
     */
    private static Stream<Arguments> classNameProvider() {
        return Stream.of(// standard fully‑qualified name
        Arguments.of("com.example.MyConfig", "com/example/MyConfig"), // name without any dot
        Arguments.of("MyConfig", "MyConfig"), // empty string
        Arguments.of("", ""), // leading dot
        Arguments.of(".leading.dot", "/leading/dot"), // trailing dot
        Arguments.of("trailing.dot.", "trailing/dot/"), // consecutive dots
        Arguments.of("multiple..dots", "multiple//dots"), // inner class dollar sign
        Arguments.of("com.example.inner$Class", "com/example/inner$Class"), // multiple dollar signs
        Arguments.of("com.example.Outer$Inner$Nested", "com/example/Outer$Inner$Nested"), // mixed dollar and dot
        Arguments.of("com.example.Outer$Inner.Class", "com/example/Outer$Inner/Class"), // already contains slashes – should stay unchanged for slashes
        Arguments.of("com/example/AlreadySlash", "com/example/AlreadySlash"), // Unicode characters
        Arguments.of("cöm.exämple.配置", "cöm/exämple/配置"), // leading, trailing and consecutive dots
        Arguments.of("..both..", "//both//"), // only dots
        Arguments.of("...", "///"), // null value – expect NPE
        Arguments.of(null, NullPointerException.class));
    }

    @Test
    void getClassInternalName_returnsCorrectInternalName_forDummyConfig() {
        // Build the expected class name exactly as the constructor does.
        String expectedClassName = DummyConfig.class.getName() + DummyConfig.class.getName().hashCode() + "Impl";
        String expectedInternalName = expectedClassName.replace('.', '/');
        assertEquals(expectedInternalName, mappingDummy.getClassInternalName(), "The internal name should be the class name with '.' replaced by '/'");
    }

    @Test
    void getClassInternalName_returnsCorrectInternalName_forAnotherInterface() {
        String expectedClassName = another.class.getName() + another.class.getName().hashCode() + "Impl";
        String expectedInternalName = expectedClassName.replace('.', '/');
        assertEquals(expectedInternalName, mappingAnother.getClassInternalName(), "The internal name should correctly reflect the fully‑qualified name of the interface");
    }

    /**
     * Executes the test cases defined in {@link #classNameProvider()}.
     *
     * <p>For each case we:
     * <ol>
     *   <li>Instantiate a {@link ConfigMappingInterface} using the package‑private constructor.</li>
     *   <li>Inject the supplied {@code className} value into the private field via reflection.</li>
     *   <li>Invoke {@link ConfigMappingInterface#getClassInternalName()} and verify the result
     *       or the expected exception.</li>
     * </ol>
     */
    @ParameterizedTest(name = "[{index}] className=''{0}'' → expected=''{1}''")
    @MethodSource("classNameProvider")
    void getClassInternalName_behaviourBasedOnClassNameField(String className, Object expected) throws Exception {
        // 1. create a fresh instance (the actual values of the constructor arguments are irrelevant
        //    because we will overwrite the private field afterwards)
        ConfigMappingInterface instance = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // 2. set the private `className` field via reflection
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(instance, className);
        // 3. verify outcome
        if (expected instanceof Class && Throwable.class.isAssignableFrom((Class<?>) expected)) {
            // Expected an exception (only NullPointerException is defined in the spec)
            assertThrows((Class<? extends Throwable>) expected, instance::getClassInternalName, "Expected a " + ((Class<?>) expected).getSimpleName() + " when className is null");
        } else {
            // Expected a normal string result
            assertEquals(expected, instance.getClassInternalName(), "The internal name did not match the expected transformation");
        }
    }
}
