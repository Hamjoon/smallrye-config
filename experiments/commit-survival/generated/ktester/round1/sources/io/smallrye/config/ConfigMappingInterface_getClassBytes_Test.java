package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Arrays;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class ConfigMappingInterface_getClassBytes_Test {

    /**
     * Mocked static version of {@link ConfigMappingGenerator}.
     */
    private MockedStatic<ConfigMappingGenerator> generatorMock;

    /**
     * Dummy configuration interface used only for constructing {@link ConfigMappingInterface}.
     */
    interface DummyConfig {
        // No methods – the interface is only a placeholder.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the static mock before each test.
        generatorMock = mockStatic(ConfigMappingGenerator.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to avoid leaking it to other tests.
        if (generatorMock != null) {
            generatorMock.close();
        }
    }

    /**
     * Helper that builds a minimal {@link ConfigMappingInterface} instance.
     */
    private ConfigMappingInterface createCmi() {
        // The constructor is package‑private; we are in the same package, so we can call it directly.
        return new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
    }

    private static Stream<Arguments> provideGeneratorReturnValues() {
        return Stream.of(Arguments.of(new byte[] { 0x01, 0x02, 0x03 }, "non‑empty byte array"), Arguments.of(new byte[0], "empty byte array"), Arguments.of(null, "null"));
    }

    private static Stream<Arguments> provideExceptionScenarios() {
        return Stream.of(Arguments.of(new RuntimeException("generation failed")), Arguments.of(new IllegalStateException("generation error")), Arguments.of(new IllegalArgumentException("invalid argument")), Arguments.of(new SecurityException("access denied")), Arguments.of(new AssertionError("assertion failed")), Arguments.of(new OutOfMemoryError("heap exhausted")), Arguments.of(new NoClassDefFoundError("generation class missing")));
    }

    /**
     * Verify that {@code getClassBytes()} returns exactly what
     * {@link ConfigMappingGenerator#generate(ConfigMappingInterface)} returns
     * and that the static method is invoked once with the correct argument.
     */
    @Test
    void getClassBytes_delegatesToGenerator() {
        // Arrange – expected byte array and stub the static method.
        byte[] expectedBytes = new byte[] { 0x01, 0x02, 0x03 };
        generatorMock.when(() -> ConfigMappingGenerator.generate(any(ConfigMappingInterface.class))).thenReturn(expectedBytes);
        // Build a minimal ConfigMappingInterface instance.
        // The constructor is package‑private, but this test resides in the same package,
        // so we can call it directly.
        ConfigMappingInterface cmi = new ConfigMappingInterface(DummyConfig.class, ConfigMappingInterface.NO_TYPES, ConfigMappingInterface.NO_PROPERTIES);
        // Act – invoke the method under test.
        byte[] actualBytes = cmi.getClassBytes();
        // Assert – the returned array is the exact one we stubbed.
        assertSame(expectedBytes, actualBytes, "Returned byte array should be the one produced by ConfigMappingGenerator");
        // Verify that the static generate method was called exactly once with the same instance.
        generatorMock.verify(() -> ConfigMappingGenerator.generate(cmi), times(1));
    }

    @ParameterizedTest(name = "Generator returns {1}")
    @MethodSource("provideGeneratorReturnValues")
    void getClassBytes_returnsGeneratorResult(byte[] generated, String description) {
        generatorMock.when(() -> ConfigMappingGenerator.generate(any(ConfigMappingInterface.class))).thenReturn(generated);
        ConfigMappingInterface cmi = createCmi();
        byte[] result = cmi.getClassBytes();
        if (generated == null) {
            assertNull(result, "When the generator returns null the method must propagate null");
        } else {
            // For arrays we check identity (the method does not copy the array)
            assertSame(generated, result, "The returned array must be the exact instance from the generator");
        }
        generatorMock.verify(() -> ConfigMappingGenerator.generate(cmi), times(1));
    }

    @ParameterizedTest(name = "Generator throws {0}")
    @MethodSource("provideExceptionScenarios")
    void getClassBytes_propagatesExceptions(Throwable toThrow) {
        generatorMock.when(() -> ConfigMappingGenerator.generate(any(ConfigMappingInterface.class))).thenThrow(toThrow);
        ConfigMappingInterface cmi = createCmi();
        Throwable thrown = assertThrows(toThrow.getClass(), cmi::getClassBytes, "The method must propagate the exception unchanged");
        assertEquals(toThrow.getMessage(), thrown.getMessage(), "Exception message must be preserved");
        generatorMock.verify(() -> ConfigMappingGenerator.generate(cmi), times(1));
    }

    @Test
    void getClassBytes_handlesLargePayload() {
        // Build a 10 000‑byte array filled with incremental values (mod 256).
        byte[] large = new byte[10_000];
        for (int i = 0; i < large.length; i++) {
            large[i] = (byte) (i & 0xFF);
        }
        generatorMock.when(() -> ConfigMappingGenerator.generate(any(ConfigMappingInterface.class))).thenReturn(large);
        ConfigMappingInterface cmi = createCmi();
        byte[] result = cmi.getClassBytes();
        assertSame(large, result, "The large payload must be returned unchanged");
        assertEquals(10_000, result.length, "Payload size must be preserved");
        generatorMock.verify(() -> ConfigMappingGenerator.generate(cmi), times(1));
    }

    @Test
    void getClassBytes_immutabilityContract() {
        // Base content that the generator will clone on each invocation.
        final byte[] base = new byte[] { 0x0A, 0x0B, 0x0C };
        // The generator returns a fresh copy each time (clone) to emulate defensive copying.
        generatorMock.when(() -> ConfigMappingGenerator.generate(any(ConfigMappingInterface.class))).thenAnswer(invocation -> base.clone());
        ConfigMappingInterface cmi = createCmi();
        // First call – obtain the array and corrupt it.
        byte[] first = cmi.getClassBytes();
        assertArrayEquals(base, first, "First call must return the original content");
        // external mutation
        first[0] = (byte) 0xFF;
        // Second call – should return an unmodified copy.
        byte[] second = cmi.getClassBytes();
        assertArrayEquals(base, second, "Second call must return the original unmodified content");
        // Verify that generate was called twice (once per call).
        generatorMock.verify(() -> ConfigMappingGenerator.generate(cmi), times(2));
    }
}
