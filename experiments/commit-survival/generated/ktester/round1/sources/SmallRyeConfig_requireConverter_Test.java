package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.Test;

class SmallRyeConfig_requireConverter_Test {

    /**
     * Simple placeholder class used to test the “missing converter” scenario.
     */
    static class MyUnregisteredClass {
        // No fields or methods – just a distinct type
    }

    static Stream<Arguments> presentTypeProvider() {
        return Stream.of(Arguments.of(String.class), Arguments.of(List.class));
    }

    static Stream<Arguments> absentTypeProvider() {
        return Stream.of(// primitive wrapper
        Arguments.of(Integer.class), // primitive type
        Arguments.of(int.class), // array type
        Arguments.of(String[].class), // subclass without explicit converter
        Arguments.of(StringBuilder.class), // void type
        Arguments.of(void.class));
    }

    /**
     * Verify that {@code requireConverter} returns a non‑null converter for a type that has a
     * built‑in converter (e.g. {@link Integer}).
     */
//     @Test
//     void requireConverterReturnsExistingConverter() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         // The method is generic, but we can safely cast because we know the target type.
//         @SuppressWarnings("unchecked")
//         Converter<Object> converter = (Converter<Object>) config.requireConverter(asType);
//         assertNotNull(converter, "Converter for " + asType.getName() + " should not be null");
//         // Spot‑check conversion for a couple of concrete types
//         if (asType == String.class) {
//             Object value = converter.convert("hello");
//             assertEquals("hello", value);
//         } else if (asType == List.class) {
//             // The default collection converter expects a comma‑separated string.
//             Object value = converter.convert("a,b,c");
//             assertTrue(value instanceof List, "Converted value should be a List");
//         }
//     }

    /**
     * Verify that {@code requireConverter} throws an exception when no converter is registered
     * for the supplied type.
     */
//     @Test
//     void requireConverterThrowsWhenMissing() {
//         // Build a real config and then spy on it so we can control the lookup result.
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig configSpy = spy(realConfig);
//         // Force the internal lookup to return null for the supplied type.
//         doReturn(null).when(configSpy).getConverterOrNull(eq(asType));
//         assertThrows(ConfigException.class, () -> configSpy.requireConverter(asType), "Calling requireConverter on an unregistered type should throw ConfigException");
//     }

    /**
     * Verify that passing a {@code null} {@link Class} reference results in a
     * {@link NullPointerException}. The implementation delegates to {@code getConverterOrNull},
     * which validates the argument.
     */
    @Test
    void requireConverterThrowsOnNullArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.requireConverter(null), "Calling requireConverter with a null Class should throw NullPointerException");
    }

    /**
     * Primitive types are not supported as conversion targets; the method must throw
     * {@link ConfigException}.
     */
//     @Test
//     void requireConverterPrimitiveInt() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(ConfigException.class, () -> config.requireConverter(int.class), "Primitive int should trigger ConfigException");
//     }

    /**
     * The {@code void} type is not a valid conversion target.
     */
//     @Test
//     void requireConverterVoidType() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         assertThrows(ConfigException.class, () -> config.requireConverter(void.class), "void type should trigger ConfigException");
//     }
}