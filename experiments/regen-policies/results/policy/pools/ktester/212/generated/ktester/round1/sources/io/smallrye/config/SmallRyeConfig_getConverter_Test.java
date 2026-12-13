import static org.junit.jupiter.api.Assertions.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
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

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getConverter_Test {

//     private SmallRyeConfig config;

    class CustomType {
    }

    /**
     * Simple custom type used in a few tests.
     */
//     class CustomType {
    }

//     class CustomType {
    }

    /**
     * Build a fresh {@link SmallRyeConfig} before each test using the default builder.
     * The default builder registers the standard converters (e.g. Integer, Boolean, etc.).
     */
    @BeforeEach
    void setupBeforeEach() {
//         config = new SmallRyeConfigBuilder().build();
    }

    @AfterEach
    void teardownAfterEach() {
        // No resources to release for the current tests.
        config = null;
    }

    /**
     * Provides a stream of arguments for successful conversion look‑ups.
     * Each argument is a {@link Class} that is expected to have a built‑in converter
     * and a short description used for the test display name.
     */
    private static Stream<Arguments> presentConverterProvider() {
        return Stream.of(Arguments.of(Integer.class, "built‑in Integer converter"), Arguments.of(int.class, "primitive int maps to Integer converter"), Arguments.of(DayOfWeek.class, "generic Enum converter"), Arguments.of(Optional.class, "converter for java.util.Optional"), Arguments.of(Map.class, "generic Map converter"));
    }

    /**
     * Provides a stream of arguments for types that have no registered converter.
     */
    private static Stream<Arguments> absentConverterProvider() {
        return Stream.of(Arguments.of(LocalDate.class, "no built‑in LocalDate converter"), Arguments.of(String[].class, "array types are not supported by default"));
    }

    @Test
    void getConverterForKnownType_returnsOptionalWithConverter() {
        Optional<Converter<Integer>> opt = config.getConverter(Integer.class);
        assertTrue(opt.isPresent(), "Converter for Integer should be present");
        Converter<Integer> converter = opt.get();
        assertNotNull(converter);
        // Verify the converter works as expected
        assertEquals(42, converter.convert("42"));
    }

    @Test
    void getConverterForStringArray_returnsOptionalWithConverter() {
        Optional<Converter<String[]>> opt = config.getConverter(String[].class);
        assertTrue(opt.isPresent(), "Converter for String[] should be present");
        Converter<String[]> converter = opt.get();
        String[] result = converter.convert("a,b,c");
        assertArrayEquals(new String[] { "a", "b", "c" }, result);
    }

    @Test
    void getConverterForCustomType_withoutRegistration_returnsEmptyOptional() {
        Optional<Converter<CustomType>> opt = config.getConverter(SmallRyeConfig_getConverter_Test.CustomType.class);
        assertFalse(opt.isPresent(), "Converter for an unregistered custom type should be empty");
    }

//     @Test
//     void getConverterForCustomType_withRegistration_returnsConverter() {
//         // Define a simple custom converter
//         Converter<CustomType> customConverter = source -> new CustomType();
//         // Build a config that registers the custom converter (priority is arbitrary)
//         SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(SmallRyeConfig_getConverter_Test.CustomType.class, 100, customConverter).build();
//         Optional<Converter<CustomType>> opt = customConfig.getConverter(SmallRyeConfig_getConverter_Test.CustomType.class);
//         assertTrue(opt.isPresent(), "Custom converter should be present after registration");
//         assertSame(customConverter, opt.get(), "Returned converter should be the one that was registered");
//     }

    @ParameterizedTest(name = "getConverter({1}) should return a non‑empty Optional")
    @MethodSource("presentConverterProvider")
    void getConverter_presentConverters_returnOptional(Class<?> type, String _description) {
        // The cast is safe for the purpose of the test – we only check presence.
        @SuppressWarnings("unchecked")
        Optional<Converter<?>> opt = (Optional<Converter<?>>) (Object) (config.getConverter(type));
        assertTrue(opt.isPresent(), () -> ("Expected a converter for " + type.getName() + " (" + _description + ")"));
        // Basic sanity check: the converter must not be null and must be able to convert a string.
        Converter<?> converter = opt.get();
        assertNotNull(converter, "Converter instance must not be null");
        // For primitive int we expect the same behaviour as Integer.
        if (type == int.class) {
            @SuppressWarnings("unchecked")
            Converter<Integer> intConv = (Converter<Integer>) converter;
            assertEquals(7, intConv.convert("7"));
        }
        // For Enum we test a concrete value.
        if (type == DayOfWeek.class) {
            @SuppressWarnings("unchecked")
            Converter<DayOfWeek> enumConv = (Converter<DayOfWeek>) converter;
            assertEquals(DayOfWeek.MONDAY, enumConv.convert("MONDAY"));
        }
        // For Optional we verify it can wrap a simple value.
        if (type == Optional.class) {
            @SuppressWarnings("unchecked")
            Converter<Optional<?>> optConv = (Converter<Optional<?>>) converter;
            assertDoesNotThrow(() -> optConv.convert("any"));
        }
        // For Map we check that a simple CSV map string is parsed (implementation dependent,
        // but the converter must return a non‑null Map).
        if (type == Map.class) {
            @SuppressWarnings("unchecked")
            Converter<Map<?, ?>> mapConv = (Converter<Map<?, ?>>) converter;
            Object result = mapConv.convert("k1=v1,k2=v2");
            assertNotNull(result, "Map converter must return a non‑null map");
            assertTrue(result instanceof Map, "Result must be a Map");
        }
    }

    @ParameterizedTest(name = "getConverter({1}) should return Optional.empty()")
    @MethodSource("absentConverterProvider")
    void getConverter_absentConverters_returnEmpty(Class<?> type, String _description) {
        Optional<?> opt = config.getConverter(type);
        assertTrue(opt.isEmpty(), () -> ("Expected empty Optional for " + type.getName() + " (" + _description + ")"));
    }

    @Test
    void getConverter_nullArgument_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> config.getConverter(null), "Calling getConverter(null) must throw NullPointerException");
    }

    @Test
    void getConverter_voidArgument_throwsIllegalArgumentException() {
        assertThrows(IllegalArgumentException.class, () -> config.getConverter(void.class), "Calling getConverter(void.class) must throw IllegalArgumentException");
    }

//     @Test
//     void getConverter_customRegisteredConverter_isFound() {
//         // Custom type used only for this test
//         class CustomType {
//         }
//         Converter<CustomType> customConverter = source -> new CustomType();
//         SmallRyeConfig customConfig = new SmallRyeConfigBuilder().withConverter(CustomType.class, 200, customConverter).build();
//         Optional<Converter<CustomType>> opt = customConfig.getConverter(CustomType.class);
//         assertTrue(opt.isPresent(), "Custom converter should be present after registration");
//         assertSame(customConverter, opt.get(), "Returned converter must be the exact instance that was registered");
//     }
}