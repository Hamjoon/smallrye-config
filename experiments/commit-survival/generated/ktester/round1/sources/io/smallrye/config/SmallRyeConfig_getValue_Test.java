package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValue_Test {

//     private static final Converter<MyEnum> MY_ENUM_CONVERTER = s -> MyEnum.valueOf(s);

    private static Stream<Arguments> successfulCases() {
        return Stream.of(Arguments.of("app.timeout", Integer.class, 30, "Integer conversion"), Arguments.of("app.enabled", Boolean.class, true, "Boolean conversion"), Arguments.of("app.pi", Double.class, 3.14, "Double conversion"), Arguments.of("app.mode", MyEnum.class, MyEnum.FAST, "Custom enum conversion"), Arguments.of("list[0]", String.class, "first", "Indexed property"));
    }

    private static Stream<Arguments> exceptionCases() {
        return Stream.of(// Missing property
        Arguments.of("app.missing", String.class, NoSuchElementException.class, "Missing property should result in NoSuchElementException"), // Missing converter (Duration)
        Arguments.of("app.timeout", Duration.class, IllegalArgumentException.class, "Missing converter should cause IllegalArgumentException"), // Null property name
        Arguments.of(null, String.class, NullPointerException.class, "Null property name should cause NullPointerException"), // Null class argument
        Arguments.of("app.timeout", null, NullPointerException.class, "Null class argument should cause NullPointerException"), // Empty property name
        Arguments.of("", String.class, IllegalArgumentException.class, "Empty property name should cause IllegalArgumentException"), // Whitespace‑only name (implementation does not trim)
        Arguments.of("  app.timeout  ", Integer.class, NoSuchElementException.class, "Whitespace in name leads to NoSuchElementException"), // Conversion failure (non‑numeric string to Integer)
        Arguments.of("app.invalid", Integer.class, IllegalArgumentException.class, "Invalid numeric conversion should throw IllegalArgumentException"));
    }

    @Test
    void getValueString() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.prop", "hello")).build();
        String value = config.getValue("my.prop", String.class);
        assertEquals("hello", value);
    }

    @Test
    void getValueInteger() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.number", "42")).build();
        Integer value = config.getValue("my.number", Integer.class);
        assertEquals(42, value);
    }

    @Test
    void getValueBoolean() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.flag", "true")).build();
        Boolean value = config.getValue("my.flag", Boolean.class);
        assertTrue(value);
    }

    @Test
    void getValueMissingPropertyThrows() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> config.getValue("non.existent", String.class));
    }

    @Test
    void getValueWithCustomConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("my.colour", "GREEN")).withConverter(Colour.class, s -> Colour.valueOf(s)).build();
        Colour colour = config.getValue("my.colour", Colour.class);
        assertEquals(Colour.GREEN, colour);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("successfulCases")
    @DisplayName("getValue – successful conversions")
    void getValue_successful(String name, Class<?> targetClass, Object expected, String _desc) {
        // Build a config containing all required properties.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// Integer property
        KeyValuesConfigSource.config("app.timeout", "30"), // Boolean property
        KeyValuesConfigSource.config("app.enabled", "true"), // Double property
        KeyValuesConfigSource.config("app.pi", "3.14"), // Enum property
        KeyValuesConfigSource.config("app.mode", "FAST"), // Indexed list entry
        KeyValuesConfigSource.config("list[0]", "first")).// Register the custom enum converter
        withConverter(MyEnum.class, MY_ENUM_CONVERTER).build();
        Object actual = config.getValue(name, targetClass);
        assertEquals(expected, actual);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("exceptionCases")
    @DisplayName("getValue – expected exceptions")
    void getValue_exceptions(String name, Class<?> targetClass, Class<? extends Throwable> expectedException, String _desc) {
        // Build a config that contains only the properties needed for the
        // conversion‑failure test; other cases rely on the absence of a property.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources(// Property used for conversion‑failure test
        KeyValuesConfigSource.config("app.invalid", "notANumber")).// Register the custom enum converter (used by a successful case)
        withConverter(MyEnum.class, MY_ENUM_CONVERTER);
        SmallRyeConfig config = builder.build();
        // The method under test should throw the expected exception.
        assertThrows(expectedException, () -> config.getValue(name, targetClass));
    }

    @Test
    @DisplayName("getValue – missing converter for java.time.Duration")
    void getValue_missingConverterForDuration() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.timeout", "30")).build();
        // Duration converter is not registered → IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> config.getValue("app.timeout", Duration.class));
    }

    @Test
    @DisplayName("getValue – null property name")
    void getValue_nullName() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getValue(null, String.class));
    }

    @Test
    @DisplayName("getValue – null class argument")
    void getValue_nullClass() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.timeout", "30")).build();
        assertThrows(NullPointerException.class, () -> config.getValue("app.timeout", null));
    }

    @Test
    @DisplayName("getValue – empty property name")
    void getValue_emptyName() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.timeout", "30")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValue("", String.class));
    }

    @Test
    @DisplayName("getValue – whitespace‑padded name")
    void getValue_whitespaceName() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.timeout", "30")).build();
        // Implementation does not trim the name; property is not found.
        assertThrows(NoSuchElementException.class, () -> config.getValue("  app.timeout  ", Integer.class));
    }

    @Test
    @DisplayName("getValue – conversion failure (non‑numeric to Integer)")
    void getValue_conversionFailure() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(KeyValuesConfigSource.config("app.invalid", "notANumber")).build();
        assertThrows(IllegalArgumentException.class, () -> config.getValue("app.invalid", Integer.class));
    }
}