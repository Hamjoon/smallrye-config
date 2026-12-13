import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.time.Duration;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
// import io.smallrye.config.Color;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_convert_Test {

    /**
     * Instance used in the tests.
     */
    private SmallRyeConfig config;

    class UnregisteredType {
    }

    class NonExistingType {
    }

    /**
     * Build a fresh {@link SmallRyeConfig} before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        // The default builder registers the standard converters (Integer, Boolean, …)
        config = new SmallRyeConfigBuilder().build();
    }

    /**
     * Release the reference after each test – not strictly required but keeps the pattern clear.
     */
    @AfterEach
    void teardownAfterEach() {
        config = null;
    }

    private static Stream<Arguments> provideSuccessfulBuiltInConversions() {
        return Stream.of(Arguments.of("123", Integer.class, 123), Arguments.of("true", Boolean.class, true));
    }

    private static Stream<Arguments> provideStringIdentityCases() {
        return Stream.of(Arguments.of("hello world", "hello world"), Arguments.of("", ""));
    }

    private static Stream<Arguments> provideLongBoundaryCases() {
        return Stream.of(Arguments.of("9223372036854775807", Long.MAX_VALUE), Arguments.of("-9223372036854775808", Long.MIN_VALUE));
    }

    private static Stream<Arguments> provideWhitespaceCases() {
        return Stream.of(Arguments.of("   true   ", Boolean.class, true), Arguments.of("   42   ", Integer.class, 42));
    }

    @Test
    void convertStringToInteger() {
        Integer result = config.convert("1234", Integer.class);
        assertNotNull(result);
        assertEquals(1234, result.intValue());
    }

    @Test
    void convertStringToBoolean() {
        Boolean result = config.convert("true", Boolean.class);
        assertNotNull(result);
        assertTrue(result);
    }

    @Test
    void convertNullReturnsNull() {
        assertNull(config.convert(null, Integer.class));
    }

    /**
     * The {@code convert} method delegates to {@link SmallRyeConfig#requireConverter(Class)}.
     * If no converter is registered for the requested type, a {@link NoSuchElementException}
     * is thrown. We verify that behaviour with a custom type that has no built‑in converter.
     */
    @Test
    void convertWithMissingConverterThrows() {
        NoSuchElementException thrown = assertThrows(NoSuchElementException.class, () -> config.convert("whatever", UnregisteredType.class));
        // The message is implementation‑specific; we only assert that an exception was raised.
        assertNotNull(thrown.getMessage());
    }

    /**
     * Verify that a converter obtained from the configuration is actually used.
     * This test obtains the built‑in {@code Integer} converter and calls {@code convert}
     * with it indirectly via the public API – the result must be the same as the direct call.
     */
    @Test
    void convertUsesRegisteredConverter() {
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Integer converter not present"));
        // The public {@code convert} method uses the same converter internally.
        Integer viaConvert = config.convert("5678", Integer.class);
        Integer viaDirect = intConverter.convert("5678");
        assertEquals(viaDirect, viaConvert);
    }

    /**
     * When the supplied value is {@code null} the method must return {@code null}
     * without delegating to {@link SmallRyeConfig#requireConverter(Class)}.
     */
    @Test
    void convert_nullValue() {
        // Spy the real config to verify that requireConverter is never called.
        SmallRyeConfig spy = spy(config);
        assertNull(spy.convert(null, String.class));
        // verify that requireConverter was never invoked
        verify(spy, never()).requireConverter(any());
    }

    /**
     * Successful conversions for built‑in types. The test is parameterised
     * because the logic is identical for each case.
     */
    @ParameterizedTest(name = "[{index}] convert \"{0}\" to {1}")
    @MethodSource("provideSuccessfulBuiltInConversions")
    void convert_nonNullValue_success(String value, Class<?> targetType, Object expected) {
        Object result = config.convert(value, targetType);
        assertEquals(expected, result);
    }

    /**
     * Converters that throw an exception (e.g. NumberFormatException wrapped in
     * IllegalArgumentException) must have that exception propagated.
     */
    @Test
    void convert_nonNullValue_converterThrows() {
        assertThrows(IllegalArgumentException.class, () -> config.convert("not-a-number", Integer.class));
    }

    /**
     * When no converter is registered for the requested type {@code requireConverter}
     * throws {@link NoSuchElementException}; the exception must propagate.
     */
    @Test
    void convert_noConverterFound() {
        assertThrows(NoSuchElementException.class, () -> config.convert("someValue", NonExistingType.class));
    }

    /**
     * A custom converter that legitimately returns {@code null}. We stub
     * {@code requireConverter} to return this mock for {@link Duration}.
     */
    @Test
    void convert_converterReturnsNull() {
        @SuppressWarnings("unchecked")
        Converter<Duration> durationConverter = mock(Converter.class);
        when(durationConverter.convert("any")).thenReturn(null);
        SmallRyeConfig spy = spy(config);
        doReturn(durationConverter).when(spy).requireConverter(Duration.class);
        Duration result = spy.convert("any", Duration.class);
        assertNull(result);
    }

    /**
     * Identity conversion for {@code String}. The built‑in converter returns the
     * original string unchanged.
     */
    @ParameterizedTest(name = "[{index}] convert \"{0}\" to String")
    @MethodSource("provideStringIdentityCases")
    void convert_stringIdentity(String value, String expected) {
        String result = config.convert(value, String.class);
        assertEquals(expected, result);
    }

    @Test
    void convert_customEnum_success() {
        @SuppressWarnings("unchecked")
        Converter<Color> enumConverter = mock(Converter.class);
        when(enumConverter.convert("RED")).thenReturn(Color.RED);
        when(enumConverter.convert("invalid")).thenThrow(new IllegalArgumentException("Invalid enum value"));
        SmallRyeConfig spy = spy(config);
        doReturn(enumConverter).when(spy).requireConverter(Color.class);
        // successful conversion
        Color result = spy.convert("RED", Color.class);
        assertEquals(Color.RED, result);
        // failure path – exception must be propagated
        assertThrows(IllegalArgumentException.class, () -> spy.convert("invalid", Color.class));
    }

    /**
     * Boundary checks for {@code Long} conversion (max and min values).
     */
    @ParameterizedTest(name = "[{index}] convert \"{0}\" to Long")
    @MethodSource("provideLongBoundaryCases")
    void convert_primitiveWrapperEdge(String value, Long expected) {
        Long result = config.convert(value, Long.class);
        assertEquals(expected, result);
    }

    /**
     * Converters should ignore surrounding whitespace.
     */
    @ParameterizedTest(name = "[{index}] convert \"{0}\" (whitespace) to {1}")
    @MethodSource("provideWhitespaceCases")
    void convert_valueWithWhitespace(String raw, Class<?> target, Object expected) {
        Object result = config.convert(raw, target);
        assertEquals(expected, result);
    }

    /**
     * Passing a {@code null} {@code asType} must result in a {@link NullPointerException}
     * (the method delegates to {@code requireConverter(null)} which throws NPE).
     */
    @Test
    void convert_nullAsType() {
        assertThrows(NullPointerException.class, () -> config.convert("someValue", null));
    }

    /**
     * Primitive types are not supported as conversion targets; the underlying
     * {@code requireConverter} throws {@link NoSuchElementException}.
     */
    @Test
    void convert_primitiveAsType() {
        assertThrows(NoSuchElementException.class, () -> config.convert("123", int.class));
    }

    /**
     * {@code void.class} is also not a valid conversion target.
     */
    @Test
    void convert_voidAsType() {
        assertThrows(NoSuchElementException.class, () -> config.convert("anything", void.class));
    }

    /**
     * Array types have no registered converters. The implementation may throw
     * {@link IllegalArgumentException} or {@link NoSuchElementException};
     * we accept either.
     */
    @Test
    void convert_arrayAsType() {
        // catches both IllegalArgumentException & NoSuchElementException
        assertThrows(RuntimeException.class, () -> config.convert("1,2,3", int[].class));
    }

    /**
     * An empty string cannot be parsed as an {@code Integer}; the built‑in
     * converter throws {@link IllegalArgumentException}.
     */
    @Test
    void convert_emptyStringToIntegerThrows() {
        assertThrows(IllegalArgumentException.class, () -> config.convert("", Integer.class));
    }
}