import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
// ----- SmallRye Config imports ------------------------------------------------
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
// import io.smallrye.config.Converter;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_convert_Test {

    private SmallRyeConfig config;

    /* --------------------------------------------------------------------- */
    class NullableType {

        final String value;

        NullableType(String value) {
            this.value = value;
        }
    }

    class UnknownType {
    }

    class FaultyType {
    }

    class CustomType {

        final String id;

        CustomType(String id) {
            this.id = id;
        }

        @Override
        public String toString() {
            return ("CustomType{id='" + id) + "'}";
        }
    }

    /**
     * Simple POJO used in a custom‑converter test.
     */
    class MyType {

        final String value;

        MyType(String value) {
            this.value = value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a plain SmallRyeConfig instance – the default converters (e.g. Integer,
        // Boolean) are automatically registered by the builder.
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    static Stream<Arguments> primitiveIntProvider() {
        return Stream.of(Arguments.of("0", 0), Arguments.of("-5", -5), Arguments.of("12345", 12345));
    }

    @Test
    void convertStringToInteger() {
        Integer result = config.convert("1234", Integer.class);
        assertNotNull(result);
        assertEquals(1234, result.intValue());
    }

    @Test
    void convertNullReturnsNull() {
        Integer result = config.convert(null, Integer.class);
        assertNull(result);
    }

    @Test
    void convertStringToBoolean() {
        assertTrue(config.convert("true", Boolean.class));
        assertFalse(config.convert("false", Boolean.class));
    }

    @Test
    void convertWithCustomConverter() {
        // Register a converter that creates a MyType instance from the raw string
        Converter<MyType> myTypeConverter = value -> new MyType(value);
        SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(MyType.class, myTypeConverter).build();
        MyType result = customConfig.convert("custom-value", MyType.class);
        assertNotNull(result);
        assertEquals("custom-value", result.value);
    }

    @Test
    void convertNullValueReturnsNullRegardlessOfTargetType() {
        String result = config.convert(null, String.class);
        assertNull(result);
    }

    @Test
    void convertStringToLong() {
        Long result = config.convert("9876543210", Long.class);
        assertNotNull(result);
        assertEquals(9876543210L, result.longValue());
    }

    @Test
    void convertStringToDouble() {
        Double result = config.convert("3.1415", Double.class);
        assertNotNull(result);
        assertEquals(3.1415, result);
    }

    @Test
    void convertStringToCharacter() {
        Character result = config.convert("Z", Character.class);
        assertNotNull(result);
        assertEquals('Z', result.charValue());
    }

    @Test
    void convertStringToEnum() {
        MyEnum result = config.convert("ONE", MyEnum.class);
        assertNotNull(result);
        assertEquals(MyEnum.ONE, result);
    }

    @Test
    void convertStringToStringIdentity() {
        String result = config.convert("hello", String.class);
        assertEquals("hello", result);
    }

    @Test
    void convertEmptyStringToString() {
        String result = config.convert("", String.class);
        assertEquals("", result);
    }

    @Test
    void convertStringToPrimitiveInt() {
        Integer result = config.convert("42", int.class);
        assertNotNull(result);
        assertEquals(42, result.intValue());
    }

    @Test
    void convertStringWithWhitespaceToBoolean() {
        Boolean result = config.convert("  true  ", Boolean.class);
        assertTrue(result);
    }

    @Test
    void convertUsingCustomConverterReturnsNull() {
        Converter<NullableType> converter = v -> null;
        SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(NullableType.class, converter).build();
        NullableType result = customConfig.convert("null-value", NullableType.class);
        assertNull(result);
    }

    @Test
    void convertWithMissingConverterThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.convert("some-text", UnknownType.class));
    }

    @Test
    void convertWithBuiltInIntegerConverterThrowsNumberFormatException() {
        assertThrows(NumberFormatException.class, () -> config.convert("not-a-number", Integer.class));
    }

    @Test
    void convertWithCustomConverterThrowsIllegalStateException() {
        Converter<FaultyType> faultyConverter = v -> {
            throw new IllegalStateException("Conversion failed deliberately");
        };
        SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(FaultyType.class, faultyConverter).build();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> customConfig.convert("bad", FaultyType.class));
        assertEquals("Conversion failed deliberately", ex.getMessage());
    }

    @Test
    void convertWithNullTargetTypeThrowsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.convert("someValue", null));
    }

    @Test
    void convertCustomTypeUsingRegisteredConverter() {
        Converter<CustomType> converter = CustomType::new;
        SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(CustomType.class, converter).build();
        CustomType result = customConfig.convert("custom-value", CustomType.class);
        assertNotNull(result);
        assertEquals("custom-value", result.id);
        assertEquals("CustomType{id='custom-value'}", result.toString());
    }

    @ParameterizedTest
    @MethodSource("primitiveIntProvider")
    void convertVariousStringsToPrimitiveInt(String input, int expected) {
        Integer result = config.convert(input, int.class);
        assertNotNull(result);
        assertEquals(expected, result.intValue());
    }
}