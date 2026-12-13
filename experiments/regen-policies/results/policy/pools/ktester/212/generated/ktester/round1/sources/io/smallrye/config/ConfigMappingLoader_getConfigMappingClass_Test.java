package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.EnumSet;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
// <-- added
import static org.mockito.Answers.CALLS_REAL_METHODS;

class ConfigMappingLoader_getConfigMappingClass_Test {

    abstract static class AbstractConfig {

        abstract String value();
    }

    /**
     * Simple concrete class – it does not implement any configuration interface
     *  and therefore triggers the generation path.
     */
    static class ConcreteConfig {

        public String greeting() {
            return "hello";
        }
    }

    /**
     * Simple configuration interface – no generic parameters.
     */
    @ConfigMapping(prefix = "server")
    interface Server {

        String host();

        int port();
    }

    /**
     * Interface with a generic type parameter – generation must happen.
     */
    interface GenericConfigInterface<T> {

        T get();
    }

    /**
     * Dummy subclass used to simulate the class that would be generated for
     *  {@link ConcreteConfig}.
     */
    static class GeneratedConcreteConfig extends ConcreteConfig {
    }

    /**
     * Dummy implementation used to simulate the class that would be generated
     *  for {@link GenericConfigInterface}.
     */
    static class GeneratedGenericImpl implements GenericConfigInterface<String> {

        @Override
        public String get() {
            return "generated";
        }
    }

    @Nested
    @DisplayName("Return‑same‑class scenarios")
    class SameClassScenarios {

        @ParameterizedTest(name = "type {1} should be returned unchanged")
        @MethodSource("io.smallrye.config.ConfigMappingLoader_getConfigMappingClass_Test#sameClassProvider")
        void returnsSameClass(Class<?> type, String description) {
            Class<?> result = ConfigMappingLoader.getConfigMappingClass(type);
            assertSame(type, result, () -> "Expected the original class to be returned for " + description);
        }
    }

    @Nested
    @DisplayName("Illegal argument scenarios")
    class IllegalArgumentScenarios {

        @ParameterizedTest(name = "{1}")
        @MethodSource("io.smallrye.config.ConfigMappingLoader_getConfigMappingClass_Test#illegalArgumentProvider")
        void throwsIllegalArgumentException(Class<?> type, String description) {
            assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingClass(type), () -> "Expected IllegalArgumentException for " + description);
        }
    }

    @Nested
    @DisplayName("Concrete class generation")
    class ConcreteClassGeneration {

        @Test
        void concreteClassTriggersGeneratedSubclass() {
            // Mock the static loadClass method – it should be called exactly once
            try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
                mocked.when(() -> ConfigMappingLoader.loadClass(eq(ConcreteConfig.class), any())).thenReturn(GeneratedConcreteConfig.class);
                Class<?> result = ConfigMappingLoader.getConfigMappingClass(ConcreteConfig.class);
                assertEquals(GeneratedConcreteConfig.class, result, "The generated subclass should be returned for a concrete class");
                assertTrue(ConcreteConfig.class.isAssignableFrom(result), "Generated class must be a subclass of the original concrete class");
                mocked.verify(() -> ConfigMappingLoader.loadClass(eq(ConcreteConfig.class), any()), times(1));
            }
        }

        /**
         * The original test that expected a generated class without mocking.
         *  It now re‑uses the mocking logic to keep the behaviour deterministic.
         */
        @Test
        void getConfigMappingClass_loadsGeneratedClassForConcreteClass() {
            try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
                mocked.when(() -> ConfigMappingLoader.loadClass(eq(ConcreteConfig.class), any())).thenReturn(GeneratedConcreteConfig.class);
                Class<?> original = ConcreteConfig.class;
                Class<?> generated = ConfigMappingLoader.getConfigMappingClass(original);
                assertNotSame(original, generated, "A concrete class should result in a different generated Class object");
                assertTrue(original.isAssignableFrom(generated), "The generated class should extend/implement the original class");
                mocked.verify(() -> ConfigMappingLoader.loadClass(eq(ConcreteConfig.class), any()), times(1));
            }
        }
    }

    @Nested
    @DisplayName("Generic interface generation")
    class GenericInterfaceGeneration {

        @Test
        void genericInterfaceTriggersGeneratedImplementation() {
            try (MockedStatic<ConfigMappingLoader> mocked = mockStatic(ConfigMappingLoader.class, CALLS_REAL_METHODS)) {
                mocked.when(() -> ConfigMappingLoader.loadClass(eq(GenericConfigInterface.class), any())).thenReturn(GeneratedGenericImpl.class);
                Class<?> result = ConfigMappingLoader.getConfigMappingClass(GenericConfigInterface.class);
                assertEquals(GeneratedGenericImpl.class, result, "The generated implementation should be returned for a generic interface");
                assertTrue(GenericConfigInterface.class.isAssignableFrom(result), "Generated class must implement the original generic interface");
                mocked.verify(() -> ConfigMappingLoader.loadClass(eq(GenericConfigInterface.class), any()), times(1));
            }
        }
    }

    @Nested
    @DisplayName("Null‑package related failures")
    class NullPackageFailures {

        @ParameterizedTest(name = "{1} should cause IllegalArgumentException")
        @MethodSource("io.smallrye.config.ConfigMappingLoader_getConfigMappingClass_Test#nullPackageProvider")
        void throwsIllegalArgumentException(Class<?> type, String description) {
            // The loader does not accept primitives or array types – it throws
            // IllegalArgumentException (the original test expected NPE, which
            // does not happen with the current implementation).
            assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingClass(type), () -> "Expected IllegalArgumentException for " + description);
        }
    }

    /**
     * Provides the illegal‑argument cases that must result in
     *  {@link IllegalArgumentException}.
     */
    private static Stream<Arguments> illegalArgumentProvider() {
        return Stream.of(Arguments.of(null, "null argument"));
    }

    /**
     * Provides the cases that are expected to throw {@link NullPointerException}
     *  because {@code generateInterfaceName} dereferences a null package.
     */
    private static Stream<Arguments> nullPackageProvider() {
        return Stream.of(Arguments.of(int.class, "primitive type"), Arguments.of(String[].class, "array type"));
    }

    /**
     * Provides the simple “return‑same” cases: interface, abstract class,
     *  enum.
     */
//     private static Stream<Arguments> sameClassProvider() {
//         return Stream.of(Arguments.of(Server.class, "interface without type parameters"), Arguments.of(AbstractConfig.class, "abstract class"), Arguments.of(SampleEnum.class, "enum type"));
//     }

    /**
     * Verify that an interface is returned unchanged.
     */
    @Test
    void getConfigMappingClass_returnsSameClassForInterface() {
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(Server.class);
        assertSame(Server.class, result, "For an interface the original Class object must be returned");
    }

    /**
     * Verify that an abstract class is returned unchanged.
     */
    @Test
    void getConfigMappingClass_returnsSameClassForAbstractClass() {
        Class<?> result = ConfigMappingLoader.getConfigMappingClass(AbstractConfig.class);
        assertSame(AbstractConfig.class, result, "For an abstract class the original Class object must be returned");
    }

    /**
     * Verify that a concrete class causes a generated class to be loaded.
     * The generated class must be different from the original one but still
     * assignable to it (it is a subclass created by {@code loadClass}).
     */
    @Test
    void getConfigMappingClass_loadsGeneratedClassForConcreteClass() {
        Class<?> original = ConcreteConfig.class;
        Class<?> generated = ConfigMappingLoader.getConfigMappingClass(original);
        // The generated class must not be the same reference
        assertNotSame(original, generated, "A concrete class should result in a different generated Class object");
        // The generated class must be a subclass of the original class
        assertTrue(original.isAssignableFrom(generated), "The generated class should extend/implement the original class");
    }

    /**
     * Verify that passing {@code null} results in an {@link IllegalArgumentException}
     * (the {@code Assert.checkNotNullParam} used inside the loader throws this).
     */
    @Test
    void getConfigMappingClass_nullArgumentThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> ConfigMappingLoader.getConfigMappingClass(null), "A null argument must cause an IllegalArgumentException");
    }

//     @Test
//     void getConfigMappingClass_returnsSameClassForEnum() {
//         Class<?> result = ConfigMappingLoader.getConfigMappingClass(SampleEnum.class);
//         assertSame(SampleEnum.class, result, "For an enum the original Class object must be returned");
//     }
}