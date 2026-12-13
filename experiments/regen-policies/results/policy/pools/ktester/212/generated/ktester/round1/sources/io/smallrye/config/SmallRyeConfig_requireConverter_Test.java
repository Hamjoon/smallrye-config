package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DayOfWeek;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_requireConverter_Test {

    /**
     * A simple class that has no built‑in converter in SmallRyeConfig.
     */
    private static final class UnregisteredType {
        // no fields or methods required
    }

    /**
     * Simple POJO used to verify custom converter registration.
     */
    private static final class MyPojo {

        private final String value;

        MyPojo(String value) {
            this.value = value;
        }

        String getValue() {
            return value;
        }
    }

    private static Stream<Arguments> positiveTypeProvider() {
        return Stream.of(Arguments.of(String.class), Arguments.of(Integer.class), Arguments.of(int.class), Arguments.of(DayOfWeek.class));
    }

    private static Stream<Arguments> negativeTypeProvider() {
        return Stream.of(Arguments.of(UnregisteredType.class), Arguments.of(List.class));
    }

    /**
     * Verify that a converter that is part of the default SmallRyeConfig
     * registration (e.g. {@code Integer}) is returned correctly.
     */
    @Test
    void requireConverterReturnsRegisteredConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> converter = config.requireConverter(Integer.class);
        assertNotNull(converter, "Converter should not be null for a registered type");
        Optional<Converter<Integer>> optional = config.getConverter(Integer.class);
        assertTrue(optional.isPresent(), "Optional converter should be present for Integer");
        assertSame(optional.get(), converter, "requireConverter should return the same instance as getConverter");
    }

    /**
     * Verify that calling {@code requireConverter} for a type without a registered
     * converter results in an exception.
     */
    @Test
    void requireConverterThrowsWhenNoConverterRegistered() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.requireConverter(UnregisteredType.class), "Expected requireConverter to throw when no converter is registered");
        assertTrue(thrown.getMessage().contains(UnregisteredType.class.getName()), "Exception message should mention the missing type");
    }

    @Test
    @DisplayName("requireConverter returns the built‑in String converter")
    void requireConverterReturnsStringConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> converter = config.requireConverter(String.class);
        assertNotNull(converter, "Converter for String should not be null");
        Optional<Converter<String>> optional = config.getConverter(String.class);
        assertTrue(optional.isPresent(), "Optional converter for String should be present");
        assertSame(optional.get(), converter, "requireConverter should return the same instance as getConverter");
    }

    @Test
    @DisplayName("requireConverter returns a primitive int converter (mapped to Integer)")
    void requireConverterReturnsPrimitiveIntConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> converter = config.requireConverter(int.class);
        assertNotNull(converter, "Converter for primitive int should not be null");
        Optional<Converter<Integer>> optional = config.getConverter(Integer.class);
        assertTrue(optional.isPresent(), "Optional converter for Integer should be present");
        assertSame(optional.get(), converter, "Primitive int request should resolve to the Integer converter");
    }

    @Test
    @DisplayName("requireConverter returns a built‑in enum converter")
    void requireConverterReturnsEnumConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<DayOfWeek> converter = config.requireConverter(DayOfWeek.class);
        assertNotNull(converter, "Converter for DayOfWeek enum should not be null");
        DayOfWeek dow = converter.convert("MONDAY");
        assertEquals(DayOfWeek.MONDAY, dow, "Enum converter should correctly parse the string value");
    }

    @Test
    @DisplayName("requireConverter returns a custom‑registered converter")
    void requireConverterReturnsCustomConverter() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withConverter(MyPojo.class, 0, (String s) -> new MyPojo(s));
        SmallRyeConfig config = builder.build();
        Converter<MyPojo> converter = config.requireConverter(MyPojo.class);
        assertNotNull(converter, "Custom converter for MyPojo should not be null");
        MyPojo pojo = converter.convert("test");
        assertEquals("test", pojo.getValue(), "Custom converter should create MyPojo with the supplied value");
    }

    @Test
    @DisplayName("requireConverter returns the same instance on repeated calls (caching)")
    void requireConverterCaching() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> first = config.requireConverter(String.class);
        Converter<String> second = config.requireConverter(String.class);
        assertSame(first, second, "Subsequent calls should return the identical Converter instance");
    }

    @Test
    @DisplayName("requireConverter throws when the requested class is null")
    void requireConverterNullArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.requireConverter(null), "Passing a null class should result in NullPointerException");
    }

    @Test
    @DisplayName("requireConverter throws for an interface type without a converter (List)")
    void requireConverterInterfaceWithoutConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.requireConverter(List.class), "Expected exception for interface type without a registered converter");
        assertTrue(thrown.getMessage().contains(List.class.getName()), "Exception message should contain the requested interface name");
    }

    @Test
    @DisplayName("requireConverter throws for an array type without a registered converter")
    void requireConverterArrayWithoutConverter() {
        // given
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.requireConverter(String[].class), "Expected exception for array type without a registered converter");
        assertTrue(thrown.getMessage().contains(String[].class.getName()), "Exception message should contain the array class name");
    }

    @ParameterizedTest(name = "{index} => type={0}")
    @MethodSource("positiveTypeProvider")
    @DisplayName("requireConverter returns a non‑null converter for supported types")
    void requireConverterPositiveTypes(Class<?> type) {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        @SuppressWarnings("unchecked")
        Converter<Object> converter = (Converter<Object>) config.requireConverter(type);
        assertNotNull(converter, "Converter should be non‑null for type " + type.getName());
    }

    @ParameterizedTest(name = "{index} => type={0}")
    @MethodSource("negativeTypeProvider")
    @DisplayName("requireConverter throws for unsupported types")
    void requireConverterNegativeTypes(Class<?> type) {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> config.requireConverter(type), "Expected exception for unsupported type " + type.getName());
        assertTrue(thrown.getMessage().contains(type.getName()), "Exception message should contain the missing type name");
    }

    @Test
    @DisplayName("requireConverter returns a converter for String[] (array) type")
    void requireConverterArrayReturnsConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // SmallRyeConfig provides a built‑in converter for String[]; verify it is present.
        Converter<String[]> converter = config.requireConverter(String[].class);
        assertNotNull(converter, "Converter for String[] should not be null");
        // Simple sanity check: converting a comma‑separated string should produce an array.
        String[] result = converter.convert("a,b,c");
        assertArrayEquals(new String[] { "a", "b", "c" }, result, "String[] converter should split comma‑separated values");
    }
}
