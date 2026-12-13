package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.*;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigMappingClass_getClassBytes_Test {

    /**
     * Mocked static scope for {@link ConfigMappingGenerator}.
     */
    private MockedStatic<ConfigMappingGenerator> generatorMock;

    /**
     * A minimal class used solely as a placeholder for the {@code classType}
     * argument. It mirrors the empty class defined in the original test suite.
     */
    static class Empty {
        // intentionally empty
    }

    /* --------------------------------------------------------------
     * Dummy classes used as test data.
     * -------------------------------------------------------------- */
    static class TestConfigClass {
    }

    static class EmptyConfigClass {
    }

    static class NullReturnConfigClass {
    }

    static class ExceptionConfigClass {
    }

    static class RuntimeExceptionConfigClass {
    }

    static class ValidConfigClass {
    }

    static abstract class AbstractConfigClass {
    }

    static class LargeConfigClass {
    }

    static class RepeatedConfigClass {
    }

    /**
     * Holds data for successful generation cases.
     */
    static final class SuccessCase {

        private final Class<?> classType;

        private final String interfaceName;

        private final byte[] expectedBytes;

        private final String description;

        SuccessCase(Class<?> classType, String interfaceName, byte[] expectedBytes, String description) {
            this.classType = classType;
            this.interfaceName = interfaceName;
            this.expectedBytes = expectedBytes;
            this.description = description;
        }

        Class<?> classType() {
            return classType;
        }

        String interfaceName() {
            return interfaceName;
        }

        byte[] expectedBytes() {
            return expectedBytes;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Holds data for exception‑propagation cases.
     */
    static final class ExceptionCase {

        private final Class<?> classType;

        private final String interfaceName;

        private final Class<? extends Throwable> exceptionClass;

        private final String description;

        ExceptionCase(Class<?> classType, String interfaceName, Class<? extends Throwable> exceptionClass, String description) {
            this.classType = classType;
            this.interfaceName = interfaceName;
            this.exceptionClass = exceptionClass;
            this.description = description;
        }

        Class<?> classType() {
            return classType;
        }

        String interfaceName() {
            return interfaceName;
        }

        Class<? extends Throwable> exceptionClass() {
            return exceptionClass;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Holds data for null‑argument propagation cases.
     */
    static final class NullArgCase {

        private final Class<?> classType;

        private final String interfaceName;

        private final String description;

        NullArgCase(Class<?> classType, String interfaceName, String description) {
            this.classType = classType;
            this.interfaceName = interfaceName;
            this.description = description;
        }

        Class<?> classType() {
            return classType;
        }

        String interfaceName() {
            return interfaceName;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Holds data for unsupported class‑type cases.
     */
    static final class UnsupportedCase {

        private final Class<?> classType;

        private final String interfaceName;

        // may be null
        private final byte[] generatorResult;

        // may be null
        private final Class<? extends Throwable> expectedException;

        private final String description;

        UnsupportedCase(Class<?> classType, String interfaceName, byte[] generatorResult, Class<? extends Throwable> expectedException, String description) {
            this.classType = classType;
            this.interfaceName = interfaceName;
            this.generatorResult = generatorResult;
            this.expectedException = expectedException;
            this.description = description;
        }

        Class<?> classType() {
            return classType;
        }

        String interfaceName() {
            return interfaceName;
        }

        byte[] generatorResult() {
            return generatorResult;
        }

        Class<? extends Throwable> expectedException() {
            return expectedException;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * Holds data for invalid interface‑name cases.
     */
    static final class InvalidInterfaceNameCase {

        private final Class<?> classType;

        private final String interfaceName;

        private final String description;

        InvalidInterfaceNameCase(Class<?> classType, String interfaceName, String description) {
            this.classType = classType;
            this.interfaceName = interfaceName;
            this.description = description;
        }

        Class<?> classType() {
            return classType;
        }

        String interfaceName() {
            return interfaceName;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test.
        generatorMock = mockStatic(ConfigMappingGenerator.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock to avoid interference with other tests.
        if (generatorMock != null) {
            generatorMock.close();
        }
    }

    /* --------------------------------------------------------------
     * Helper to build a ConfigMappingClass instance with arbitrary
     * private fields (classType & interfaceName) via reflection.
     * -------------------------------------------------------------- */
    private ConfigMappingClass createMapping(Class<?> classType, String interfaceName) throws Exception {
        // The class has a package‑private constructor that takes only the class type.
        ConfigMappingClass mapping = new ConfigMappingClass(classType);
        // Set the private fields directly.
        Field classTypeField = ConfigMappingClass.class.getDeclaredField("classType");
        classTypeField.setAccessible(true);
        classTypeField.set(mapping, classType);
        Field ifaceField = ConfigMappingClass.class.getDeclaredField("interfaceName");
        ifaceField.setAccessible(true);
        ifaceField.set(mapping, interfaceName);
        return mapping;
    }

    private static Stream<Arguments> successCases() {
        return Stream.of(Arguments.of(new SuccessCase(TestConfigClass.class, "io.smallrye.config.TestConfigInterface", new byte[] { 1, 2, 3 }, "non‑empty byte array")), Arguments.of(new SuccessCase(EmptyConfigClass.class, "io.smallrye.config.EmptyConfigInterface", new byte[0], "empty byte array")), Arguments.of(new SuccessCase(NullReturnConfigClass.class, "io.smallrye.config.NullReturnConfigInterface", null, "null return")));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(Arguments.of(new ExceptionCase(ExceptionConfigClass.class, "io.smallrye.config.ExceptionConfigInterface", IllegalArgumentException.class, "generator throws IllegalArgumentException")), Arguments.of(new ExceptionCase(RuntimeExceptionConfigClass.class, "io.smallrye.config.RuntimeExceptionConfigInterface", RuntimeException.class, "generator throws generic RuntimeException")));
    }

    private static Stream<Arguments> nullArgCases() {
        return Stream.of(Arguments.of(new NullArgCase(null, "io.smallrye.config.ValidInterface", "null classType")), Arguments.of(new NullArgCase(ValidConfigClass.class, null, "null interfaceName")), Arguments.of(new NullArgCase(null, null, "both null")));
    }

    private static Stream<Arguments> unsupportedCases() {
        return Stream.of(// Primitive type – generator throws IllegalArgumentException
        Arguments.of(new UnsupportedCase(int.class, "io.smallrye.config.PrimitiveInterface", null, IllegalArgumentException.class, "primitive class type")), // Interface type – generator returns a non‑empty array
        Arguments.of(new UnsupportedCase(java.util.List.class, "io.smallrye.config.ListInterface", new byte[] { 10, 20, 30 }, null, "interface class type")), // Abstract class – generator returns a specific array
        Arguments.of(new UnsupportedCase(AbstractConfigClass.class, "io.smallrye.config.AbstractConfigInterface", new byte[] { 5, 5, 5 }, null, "abstract class type")));
    }

    private static Stream<Arguments> invalidInterfaceNameCases() {
        return Stream.of(Arguments.of(new InvalidInterfaceNameCase(ValidConfigClass.class, "", "empty string")), Arguments.of(new InvalidInterfaceNameCase(ValidConfigClass.class, "   ", "whitespace only")), Arguments.of(new InvalidInterfaceNameCase(ValidConfigClass.class, "com..InvalidInterface", "double dot in name")));
    }

    /**
     * Verify that {@code getClassBytes()} returns exactly the byte array produced by
     * {@link ConfigMappingGenerator#generate(Class, String)} and that the static
     * method is called with the proper class and the generated interface name.
     */
    @Test
    void getClassBytes_returnsGeneratedBytes() {
        // Arrange – a simple class to act as the mapping target.
        Class<?> targetClass = Empty.class;
        // The expected bytecode that the generator would produce.
        byte[] expectedBytes = new byte[] { 0x01, 0x02, 0x03 };
        // Stub the static generate method. We capture the interface name argument
        // to assert that it matches the value computed by ConfigMappingClass.
        generatorMock.when(() -> ConfigMappingGenerator.generate(eq(targetClass), anyString())).thenAnswer(invocation -> {
            String interfaceName = invocation.getArgument(1);
            assertTrue(interfaceName.contains(targetClass.getSimpleName()), "Interface name should contain the original class name");
            return expectedBytes;
        });
        // Act – create the ConfigMappingClass instance and invoke the method under test.
        ConfigMappingClass mapping = new ConfigMappingClass(targetClass);
        byte[] actualBytes = mapping.getClassBytes();
        // Assert – the returned array must be exactly the one we stubbed.
        assertArrayEquals(expectedBytes, actualBytes, "The byte array returned by getClassBytes() should match the generator output");
    }

    @ParameterizedTest(name = "{index} ⇒ {3}")
    @MethodSource("successCases")
    void getClassBytes_successfulGeneration(SuccessCase tc) throws Exception {
        // Stub the static generate method.
        generatorMock.when(() -> ConfigMappingGenerator.generate(eq(tc.classType()), eq(tc.interfaceName()))).thenReturn(tc.expectedBytes());
        ConfigMappingClass mapping = createMapping(tc.classType(), tc.interfaceName());
        if (tc.expectedBytes() == null) {
            assertNull(mapping.getClassBytes(), "Expected null to be propagated unchanged");
        } else {
            assertArrayEquals(tc.expectedBytes(), mapping.getClassBytes(), "Returned byte array must match the generator output");
        }
        // Verify the static method was invoked exactly once with the expected args.
        generatorMock.verify(() -> ConfigMappingGenerator.generate(eq(tc.classType()), eq(tc.interfaceName())), times(1));
    }

    @ParameterizedTest(name = "{index} ⇒ {3}")
    @MethodSource("exceptionCases")
    void getClassBytes_exceptionPropagation(ExceptionCase tc) throws Exception {
        generatorMock.when(() -> ConfigMappingGenerator.generate(eq(tc.classType()), eq(tc.interfaceName()))).thenThrow(tc.exceptionClass());
        ConfigMappingClass mapping = createMapping(tc.classType(), tc.interfaceName());
        Throwable thrown = assertThrows(tc.exceptionClass(), mapping::getClassBytes, "Exception must propagate unchanged");
        assertEquals(tc.exceptionClass(), thrown.getClass());
        generatorMock.verify(() -> ConfigMappingGenerator.generate(eq(tc.classType()), eq(tc.interfaceName())), times(1));
    }

    @ParameterizedTest(name = "{index} ⇒ {3}")
    @MethodSource("nullArgCases")
    void getClassBytes_nullArgumentsPropagation(NullArgCase tc) throws Exception {
        // Stub to throw NPE when either argument is null.
        generatorMock.when(() -> ConfigMappingGenerator.generate(isNull(), anyString())).thenThrow(NullPointerException.class);
        generatorMock.when(() -> ConfigMappingGenerator.generate(any(), isNull())).thenThrow(NullPointerException.class);
        // Build mapping – we must set the private fields manually because the
        // constructor does not accept null.
        ConfigMappingClass mapping = createMapping(ValidConfigClass.class, "io.smallrye.config.ValidInterface");
        // Overwrite the fields with the test values.
        Field classTypeField = ConfigMappingClass.class.getDeclaredField("classType");
        classTypeField.setAccessible(true);
        classTypeField.set(mapping, tc.classType());
        Field ifaceField = ConfigMappingClass.class.getDeclaredField("interfaceName");
        ifaceField.setAccessible(true);
        ifaceField.set(mapping, tc.interfaceName());
        assertThrows(NullPointerException.class, mapping::getClassBytes, "NullPointerException must propagate when arguments are null");
    }

    @ParameterizedTest(name = "{index} ⇒ {3}")
    @MethodSource("unsupportedCases")
    void getClassBytes_unsupportedClassTypes(UnsupportedCase tc) throws Exception {
        if (tc.expectedException() != null) {
            generatorMock.when(() -> ConfigMappingGenerator.generate(eq(tc.classType()), eq(tc.interfaceName()))).thenThrow(tc.expectedException());
        } else {
            generatorMock.when(() -> ConfigMappingGenerator.generate(eq(tc.classType()), eq(tc.interfaceName()))).thenReturn(tc.generatorResult());
        }
        ConfigMappingClass mapping = createMapping(tc.classType(), tc.interfaceName());
        if (tc.expectedException() != null) {
            assertThrows(tc.expectedException(), mapping::getClassBytes, "Expected exception for unsupported class type");
        } else {
            assertArrayEquals(tc.generatorResult(), mapping.getClassBytes(), "Returned bytes must match generator output for supported (though special) class types");
        }
    }

    /* --------------------------------------------------------------
     * 5. Large payload handling – 1 MiB byte array.
     * -------------------------------------------------------------- */
    @Test
    void getClassBytes_largePayload() throws Exception {
        // 1 MiB
        byte[] largePayload = new byte[1 << 20];
        for (int i = 0; i < largePayload.length; i++) {
            largePayload[i] = (byte) (i & 0xFF);
        }
        generatorMock.when(() -> ConfigMappingGenerator.generate(eq(LargeConfigClass.class), eq("io.smallrye.config.LargeConfigInterface"))).thenReturn(largePayload);
        ConfigMappingClass mapping = createMapping(LargeConfigClass.class, "io.smallrye.config.LargeConfigInterface");
        byte[] result = mapping.getClassBytes();
        assertNotNull(result, "Result must not be null");
        assertEquals(largePayload.length, result.length, "Length must be exactly 1 MiB");
        assertArrayEquals(largePayload, result, "Content must be identical to the generated payload");
    }

    /* --------------------------------------------------------------
     * 6. Idempotent multiple invocations.
     * -------------------------------------------------------------- */
    @Test
    void getClassBytes_idempotentMultipleInvocations() throws Exception {
        byte[] payload = new byte[] { 9, 9, 9 };
        generatorMock.when(() -> ConfigMappingGenerator.generate(eq(RepeatedConfigClass.class), eq("io.smallrye.config.RepeatedConfigInterface"))).thenReturn(payload);
        ConfigMappingClass mapping = createMapping(RepeatedConfigClass.class, "io.smallrye.config.RepeatedConfigInterface");
        byte[] first = mapping.getClassBytes();
        byte[] second = mapping.getClassBytes();
        assertArrayEquals(payload, first, "First call must return the generated bytes");
        assertArrayEquals(payload, second, "Second call must return the same bytes");
        // Ensure the static method was invoked twice (deterministic but not cached)
        generatorMock.verify(() -> ConfigMappingGenerator.generate(eq(RepeatedConfigClass.class), eq("io.smallrye.config.RepeatedConfigInterface")), times(2));
    }

    @ParameterizedTest(name = "{index} ⇒ {3}")
    @MethodSource("invalidInterfaceNameCases")
    void getClassBytes_invalidInterfaceName(InvalidInterfaceNameCase tc) throws Exception {
        generatorMock.when(() -> ConfigMappingGenerator.generate(eq(tc.classType()), eq(tc.interfaceName()))).thenThrow(IllegalArgumentException.class);
        ConfigMappingClass mapping = createMapping(tc.classType(), tc.interfaceName());
        assertThrows(IllegalArgumentException.class, mapping::getClassBytes, "IllegalArgumentException must propagate for invalid interface names");
    }
}
