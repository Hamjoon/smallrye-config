package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.*;
import org.junit.jupiter.params.provider.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Converters_newArrayConverter_Test {

    /**
     * Simple dummy converter that implements {@link Converter}.
     */
    private static class DummyConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            // For testing purposes we simply return null – the conversion logic is not exercised here.
            return null;
        }
    }

    /**
     * User‑defined class used for array‑type tests.
     */
    private static class MyClass {
        // No fields required
    }

    /**
     * User‑defined interface used for array‑type tests.
     */
    private interface MyInterface {
        // No methods required
    }

    static Stream<Arguments> nonArrayTypeProvider() {
        return Stream.of(// non‑array class, valid converter
        Arguments.of("String.class is not an array – expect ConfigMessages.notArrayType", Converters.STRING_CONVERTER, String.class, RuntimeException.class), // non‑array class, null itemConverter – still should throw notArrayType, not NPE
        Arguments.of("Integer.class is not an array – null itemConverter", null, Integer.class, RuntimeException.class), // null arrayType – should trigger NullPointerException when calling isArray()
        Arguments.of("null arrayType – expect NullPointerException", Converters.STRING_CONVERTER, null, NullPointerException.class));
    }

    static Stream<Arguments> validArrayTypeProvider() {
        return Stream.of(// Simple object array
        Arguments.of("String[] – normal object array", Converters.STRING_CONVERTER, String[].class), // Primitive array
        Arguments.of("int[] – primitive array", Converters.INTEGER_CONVERTER, int[].class), // Null itemConverter is allowed – construction only validates the array type
        Arguments.of("Boolean[] – null itemConverter", null, Boolean[].class), // Multi‑dimensional object array
        Arguments.of("String[][] – two‑dimensional object array", Converters.STRING_CONVERTER, String[][].class), // Multi‑dimensional primitive array
        Arguments.of("int[][][] – three‑dimensional primitive array", Converters.INTEGER_CONVERTER, int[][][].class), // User‑defined class array
        Arguments.of("MyClass[] – user defined class array", new DummyConverter<MyClass>(), MyClass[].class), // User‑defined class array with null converter
        Arguments.of("MyClass[] – null itemConverter", null, MyClass[].class), // Interface array
        Arguments.of("MyInterface[] – array of an interface type", new DummyConverter<MyInterface>(), MyInterface[].class), // Wrapper type array – Integer[]
        Arguments.of("Integer[] – wrapper type array", Converters.INTEGER_CONVERTER, Integer[].class), // Wrapper type array – Boolean[]
        Arguments.of("Boolean[] – wrapper type array", Converters.BOOLEAN_CONVERTER, Boolean[].class), // Mismatched itemConverter – Integer converter for String[]
        Arguments.of("String[] – mismatched itemConverter (Integer)", Converters.INTEGER_CONVERTER, String[].class), // Mismatched itemConverter – Boolean converter for int[]
        Arguments.of("int[] – mismatched itemConverter (Boolean)", Converters.BOOLEAN_CONVERTER, int[].class));
    }

    @Test
    void notArrayTypeThrowsException() {
        // The method must reject a non‑array class
        assertThrows(RuntimeException.class, () -> Converters.newArrayConverter(Converters.STRING_CONVERTER, Integer.class));
    }

    @Test
    void arrayConversionWorks() {
        // Use the built‑in implicit String converter as the item converter
        Converter<String> itemConverter = Converters.getImplicitConverter(String.class);
        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String[].class);
        // Normal conversion – leading/trailing commas are ignored by the underlying collection logic
        assertArrayEquals(new String[] { "foo" }, arrayConverter.convert(",foo"));
        assertArrayEquals(new String[] { "foo", "bar" }, arrayConverter.convert("foo,,bar,,"));
    }

    @Test
    void emptyOrMissingValueThrowsNoSuchElementException() {
        Converter<String> itemConverter = Converters.getImplicitConverter(String.class);
        Converter<String[]> arrayConverter = Converters.newArrayConverter(itemConverter, String[].class);
        // Empty string – should behave like the collection converters and throw NoSuchElementException
        assertThrows(NoSuchElementException.class, () -> arrayConverter.convert(""));
        // Null is not allowed – the underlying converters also throw NPE, but we focus on empty handling
    }

    @Test
    void newEmptyValueConverterProvidesDefaultArray() {
        Converter<String> itemConverter = Converters.getImplicitConverter(String.class);
        Converter<String[]> baseArrayConverter = Converters.newArrayConverter(itemConverter, String[].class);
        Converter<String[]> emptyValueConverter = Converters.newEmptyValueConverter(baseArrayConverter, new String[0]);
        // Empty input now yields the supplied default (empty array) instead of an exception
        assertArrayEquals(new String[0], emptyValueConverter.convert(""));
        // Normal conversion still works
        assertArrayEquals(new String[] { "foo", "bar" }, emptyValueConverter.convert("foo,,bar,,"));
    }

    @Test
    void optionalArrayConverterHandlesEmptyValues() {
        Converter<String> itemConverter = Converters.getImplicitConverter(String.class);
        Converter<String[]> baseArrayConverter = Converters.newArrayConverter(itemConverter, String[].class);
        Converter<Optional<String[]>> optionalConverter = Converters.newOptionalConverter(baseArrayConverter);
        // Empty string yields Optional.empty()
        Optional<String[]> emptyResult = optionalConverter.convert("");
        assertTrue(emptyResult.isEmpty());
        // Non‑empty string yields an Optional containing the array
        Optional<String[]> presentResult = optionalConverter.convert(",foo");
        assertTrue(presentResult.isPresent());
        assertArrayEquals(new String[] { "foo" }, presentResult.get());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("nonArrayTypeProvider")
    void nonArrayTypeThrowsException(String description, Converter<?> itemConverter, Class<?> arrayType, Class<? extends Throwable> expectedException) {
        // The method must reject a non‑array class (or a null class) before touching the itemConverter.
        assertThrows(expectedException, () -> Converters.newArrayConverter(itemConverter, arrayType), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("validArrayTypeProvider")
    void validArrayTypesReturnArrayConverter(String description, Converter<?> itemConverter, Class<?> arrayType) {
        // Construction must succeed and return an implementation whose class name contains "ArrayConverter".
        Converter<?> result = Converters.newArrayConverter(itemConverter, arrayType);
        assertNotNull(result, "Converter should not be null");
        assertTrue(result.getClass().getSimpleName().contains("ArrayConverter"), "Returned converter should be an ArrayConverter, but was: " + result.getClass().getName());
        // Additional sanity check: the supplied array type must indeed be an array.
        assertTrue(arrayType.isArray(), "Test data error – arrayType must be an array");
    }
}
