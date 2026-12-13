package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Optional;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.lang.reflect.Proxy;
import java.time.Duration;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConverter_Test {

    private SmallRyeConfig config;

    /* --------------------------------------------------------------------- */
    @Mock
    Converter<CustomWithConverter> mockCustomConverter;

    /**
     * Placeholder type with no registered converter.
     */
    private static class MyCustomClass {
        // empty
    }

    /**
     * User type for which we will register a custom converter.
     */
    private static class CustomWithConverter {

        private final String value;

        CustomWithConverter(String value) {
            this.value = value;
        }

        String getValue() {
            return value;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Build a plain configuration – the default converters (e.g. Integer, Boolean, etc.) are
        // registered automatically by SmallRyeConfigBuilder.
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up between tests
        config = null;
    }

    private static Stream<Arguments> builtInConverterProvider() {
        return Stream.of(arguments(String.class, "hello", "hello"), arguments(Integer.class, "42", 42), arguments(Duration.class, "PT20.345S", Duration.parse("PT20.345S")));
    }

    private static Stream<Arguments> illegalClassProvider() {
        return Stream.of(arguments(int.class), arguments(void.class), arguments(String[].class), arguments(Optional.class), // Proxy.class is abstract and cannot be instantiated
        arguments(Proxy.class));
    }

    @Test
    void getConverterForKnownType_returnsOptionalWithConverter() {
        // Integer is a built‑in type; a converter must be present
        Optional<Converter<Integer>> opt = config.getConverter(Integer.class);
        assertTrue(opt.isPresent(), "Converter for Integer should be present");
        // Verify that the converter actually converts a string value
        Converter<Integer> converter = opt.get();
        Integer result = converter.convert("42");
        assertEquals(42, result.intValue());
    }

    @Test
    void getConverterForUnknownType_returnsEmptyOptional() {
        // A user defined class without a registered converter should yield an empty Optional
        Optional<Converter<MyCustomClass>> opt = config.getConverter(MyCustomClass.class);
        assertFalse(opt.isPresent(), "Converter for MyCustomClass should not be present");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Built‑in converter for {0}")
    @MethodSource("builtInConverterProvider")
    void getConverter_forBuiltInTypes_returnsOptionalWithConverter(Class<?> targetType, String sampleValue, Object expectedResult) {
        // Act
        @SuppressWarnings("unchecked")
        Optional<Converter<Object>> opt = (Optional) config.getConverter(targetType);
        // Assert – the Optional must be present
        assertTrue(opt.isPresent(), () -> "Converter for " + targetType.getSimpleName() + " should be present");
        // Verify that the converter actually converts the supplied sample value
        Converter<Object> converter = opt.get();
        Object result = converter.convert(sampleValue);
        assertEquals(expectedResult, result, () -> "Converter for " + targetType.getSimpleName() + " produced unexpected result");
    }

    @Test
    void getConverter_forUserRegisteredConverter_returnsProvidedInstance() {
        // Arrange – build a config that knows about the mock converter
        SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(CustomWithConverter.class, 0, mockCustomConverter).build();
        // Act
        Optional<Converter<CustomWithConverter>> opt = customConfig.getConverter(CustomWithConverter.class);
        // Assert
        assertTrue(opt.isPresent(), "Custom converter should be present");
        assertSame(mockCustomConverter, opt.get(), "Returned converter must be the same instance that was registered");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConverter_forUnregisteredType_returnsEmptyOptional() {
        Optional<Converter<MyCustomClass>> opt = config.getConverter(MyCustomClass.class);
        assertFalse(opt.isPresent(), "Converter for MyCustomClass should not be present");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getConverter_nullClass_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getConverter(null), "Calling getConverter(null) must throw NullPointerException");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] Illegal argument {0}")
    @MethodSource("illegalClassProvider")
    void getConverter_illegalClass_throwsIllegalArgumentException(Class<?> illegalClass) {
        assertThrows(IllegalArgumentException.class, () -> config.getConverter(illegalClass), () -> "Calling getConverter(" + illegalClass + ") must throw IllegalArgumentException");
    }
}
