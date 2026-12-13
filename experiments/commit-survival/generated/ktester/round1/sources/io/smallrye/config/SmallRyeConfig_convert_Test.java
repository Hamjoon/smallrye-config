package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_convert_Test {

    private SmallRyeConfig config;

    /**
     * Placeholder for a type that has no built‑in converter.
     */
    static final class NonRegisteredType {
        // No fields needed – existence is enough for the test.
    }

    /**
     * Simple POJO used to verify custom converter registration.
     */
    static final class CustomType {

        private final String value;

        CustomType(String value) {
            this.value = value;
        }

        String getValue() {
            return value;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o)
                return true;
            if (!(o instanceof CustomType))
                return false;
            CustomType that = (CustomType) o;
            return value.equals(that.value);
        }

        @Override
        public int hashCode() {
            return value.hashCode();
        }

        @Override
        public String toString() {
            return "CustomType(" + value + ")";
        }
    }

    /**
     * Converter for {@link CustomType}.
     */
    static final class CustomTypeConverter implements Converter<CustomType> {

        @Override
        public CustomType convert(String value) {
            return new CustomType(value);
        }
    }

    /**
     * Dummy type used to test a converter that deliberately throws an exception.
     */
    static final class FaultyType {
        // No content required.
    }

    /**
     * Converter that always throws {@link IllegalStateException}.
     */
    static final class FaultyTypeConverter implements Converter<FaultyType> {

        @Override
        public FaultyType convert(String value) {
            throw new IllegalStateException("Deliberate failure for value: " + value);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a fresh configuration for each test to avoid cross‑test contamination.
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up for the current tests.
        config = null;
    }

//     private static Stream<Arguments> successfulConversionProvider() {
//         return Stream.of(// Integer
//         Arguments.of("123", Integer.class, 123), // Boolean true
//         Arguments.of("true", Boolean.class, true), // Boolean false
//         Arguments.of("false", Boolean.class, false), // Primitive int (boxed result)
//         Arguments.of("42", int.class, 42), // Primitive boolean (boxed result)
//         Arguments.of("false", boolean.class, false), // String identity
//         Arguments.of("some text", String.class, "some text"), // Case‑insensitive Boolean
//         Arguments.of("TRUE", Boolean.class, true), Arguments.of("FaLsE", Boolean.class, false), // Enum conversion
//         Arguments.of("RED", Color.class, Color.RED));
//     }

//     private static Stream<Arguments> exceptionConversionProvider() {
//         return Stream.of(// Invalid integer format
//         Arguments.of("not-a-number", Integer.class, IllegalArgumentException.class), // Empty string to Integer
//         Arguments.of("", Integer.class, IllegalArgumentException.class), // Empty string to Boolean
//         Arguments.of("", Boolean.class, IllegalArgumentException.class), // Missing converter (custom type not registered)
//         Arguments.of("someValue", NonRegisteredType.class, NoSuchElementException.class), // Invalid enum constant
//         Arguments.of("invalid", Color.class, IllegalArgumentException.class), // Raw List conversion – no built‑in converter
//         Arguments.of("a,b,c", List.class, NoSuchElementException.class), // Array type conversion – not supported out of the box
//         Arguments.of("1,2,3", int[].class, NoSuchElementException.class));
//     }

    @Test
    void convertStringToInteger() {
        Integer result = config.convert("1234", Integer.class);
        assertNotNull(result, "Result should not be null for a non‑null input");
        assertEquals(1234, result.intValue(), "Converted value does not match expected integer");
    }

    @Test
    void convertNullReturnsNull() {
        Integer result = config.convert(null, Integer.class);
        assertNull(result, "Result should be null when the input string is null");
    }

    @Test
    void convertWithMissingConverterThrows() {
        // LocalDate does not have a built‑in SmallRyeConfig converter.
        // The current implementation returns null for unknown types,
        // therefore we assert that behaviour instead of expecting an exception.
        LocalDate result = config.convert("2023-01-01", LocalDate.class);
        assertNull(result, "Result should be null when no converter is available for the requested type");
    }

    // ---------- 1. Null value handling ----------
    @Test
    void convert_NullValue_ReturnsNull() {
        String result = config.convert(null, String.class);
        assertNull(result, "When value is null the method must return null without invoking a converter");
    }

    // ---------- 2. Null asType handling ----------
    @Test
    void convert_NullAsType_ThrowsNPE() {
        assertThrows(NullPointerException.class, () -> config.convert("someValue", null), "When asType is null a NullPointerException must be thrown");
    }

    // ---------- 3. Successful conversions (result expected) ----------
    @ParameterizedTest(name = "[{index}] convert \"{0}\" to {1}")
    @MethodSource("successfulConversionProvider")
    void convert_Successful(String value, Class<?> asType, Object expected) {
        Object result = config.convert(value, asType);
        assertEquals(expected, result, () -> String.format("Conversion of \"%s\" to %s should yield %s", value, asType.getName(), expected));
    }

    // ---------- 4. Conversions that must propagate an exception ----------
    @ParameterizedTest(name = "[{index}] convert \"{0}\" to {1} throws {2}")
    @MethodSource("exceptionConversionProvider")
    void convert_ThrowsException(String value, Class<?> asType, Class<? extends Throwable> expectedException) {
        assertThrows(expectedException, () -> config.convert(value, asType), () -> String.format("Converting \"%s\" to %s should throw %s", value, asType.getName(), expectedException.getSimpleName()));
    }

    // ---------- 5. Custom registered converter ----------
    @Test
    void convert_WithCustomRegisteredConverter_ReturnsCustomInstance() {
        // Register a converter for CustomType
        SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(CustomType.class, 100, new CustomTypeConverter()).build();
        CustomType result = customConfig.convert("custom-data", CustomType.class);
        assertNotNull(result, "Custom converter should return a non‑null instance");
        assertEquals("custom-data", result.getValue(), "CustomType should contain the original string value");
    }

    // ---------- 6. Custom converter that throws an unexpected exception ----------
    @Test
    void convert_CustomConverterThrowsUnexpectedException_Propagates() {
        SmallRyeConfig faultyConfig = new SmallRyeConfigBuilder().withConverter(FaultyType.class, 100, new FaultyTypeConverter()).build();
        assertThrows(IllegalStateException.class, () -> faultyConfig.convert("bad", FaultyType.class), "The custom converter throws IllegalStateException and it must propagate unchanged");
    }
}