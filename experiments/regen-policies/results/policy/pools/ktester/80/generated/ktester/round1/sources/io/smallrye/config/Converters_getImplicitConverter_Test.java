import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.InetAddress;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.atomic.*;
import java.util.regex.Pattern;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class Converters_getImplicitConverter_Test {

    class Custom {
    }

//     class Custom {
    }

    @Nested
    @DisplayName("Behavioural sanity checks for a few converters")
    class BehaviouralChecks {

//         @Test
//         @DisplayName("UUID converter parses a valid UUID string")
//         void uuidConverterParsesValidString() {
//             Converter<UUID> conv = Converters.getImplicitConverter(UUID.class);
//             assertNotNull(conv);
//             UUID expected = UUID.fromString("123e4567-e89b-12d3-a456-426655440000");
//             assertEquals(expected, conv.convert(expected.toString()));
//         }

//         @Test
//         @DisplayName("Currency converter resolves known currency code")
//         void currencyConverterResolvesCode() {
//             Converter<Currency> conv = Converters.getImplicitConverter(Currency.class);
//             assertNotNull(conv);
//             Currency usd = Currency.getInstance("USD");
//             assertEquals(usd, conv.convert("USD"));
//         }

//         @Test
//         @DisplayName("Pattern converter compiles a regular expression")
//         void patternConverterCompilesRegex() {
//             Converter<Pattern> conv = Converters.getImplicitConverter(Pattern.class);
//             assertNotNull(conv);
//             Pattern p = conv.convert("\\d+");
//             assertTrue(p.matcher("12345").matches());
//         }
    }

//     class Custom {
    }

    /**
     * Provides a stream of arguments where each argument contains:
     * <ul>
     *   <li>a {@code Class<?>} to query, and</li>
     *   <li>the expected {@code Converter<?>} instance defined in {@link Converters}.</li>
     * </ul>
     */
//     static Stream<Arguments> knownImplicitConverters() {
//         return Stream.of(Arguments.of(Boolean.class, Converters.BOOLEAN_CONVERTER), Arguments.of(Integer.class, Converters.INTEGER_CONVERTER), Arguments.of(Long.class, Converters.LONG_CONVERTER), Arguments.of(Double.class, Converters.DOUBLE_CONVERTER), Arguments.of(Float.class, Converters.FLOAT_CONVERTER), Arguments.of(Short.class, Converters.SHORT_CONVERTER), Arguments.of(Byte.class, Converters.BYTE_CONVERTER), Arguments.of(boolean.class, Converters.BOOLEAN_CONVERTER), Arguments.of(int.class, Converters.INTEGER_CONVERTER), Arguments.of(long.class, Converters.LONG_CONVERTER), Arguments.of(double.class, Converters.DOUBLE_CONVERTER), Arguments.of(float.class, Converters.FLOAT_CONVERTER), Arguments.of(short.class, Converters.SHORT_CONVERTER), Arguments.of(byte.class, Converters.BYTE_CONVERTER), Arguments.of(String.class, Converters.STRING_CONVERTER), Arguments.of(UUID.class, Converters.UUID_CONVERTER), Arguments.of(Currency.class, Converters.CURRENCY_CONVERTER), Arguments.of(Pattern.class, Converters.PATTERN_CONVERTER), Arguments.of(Path.class, Converters.PATH_CONVERTER), Arguments.of(OptionalInt.class, Converters.OPTIONAL_INT_CONVERTER), Arguments.of(OptionalLong.class, Converters.OPTIONAL_LONG_CONVERTER), Arguments.of(OptionalDouble.class, Converters.OPTIONAL_DOUBLE_CONVERTER), Arguments.of(Class.class, Converters.CLASS_CONVERTER), Arguments.of(InetAddress.class, Converters.INET_ADDRESS_CONVERTER), Arguments.of(Character.class, Converters.CHARACTER_CONVERTER), Arguments.of(BitSet.class, Converters.BITSET_CONVERTER));
//     }

//     static Stream<Arguments> unknownTypes() {
//         return Stream.of(Arguments.of(LocalDate.class), Arguments.of(List.class), Arguments.of(Optional.class), Arguments.of(MyEnum.class), Arguments.of(int[].class), Arguments.of(Integer[].class));
//     }

//     @Test
//     void stringConverterReturnsIdentity() {
//         Converter<String> conv = Converters.getImplicitConverter(String.class);
//         assertNotNull(conv, "Converter for String should not be null");
//         assertEquals("hello", conv.convert("hello"));
//     }

//     @Test
//     void booleanConverterAcceptsVariousTrueValues() {
//         Converter<Boolean> conv = Converters.getImplicitConverter(Boolean.class);
//         assertNotNull(conv, "Converter for Boolean should not be null");
//         List<String> trueValues = List.of("true", "TRUE", "1", "yes", "YES", "y", "Y", "on", "ON", "ja", "JA", "j", "J", "si", "SI", "sim", "SIM", "oui", "OUI");
//         for (String v : trueValues) {
//             assertTrue(conv.convert(v), "Expected true for value: " + v);
//         }
//         List<String> falseValues = List.of("false", "FALSE", "0", "no", "NO", "n", "N", "off", "OFF");
//         for (String v : falseValues) {
//             assertFalse(conv.convert(v), "Expected false for value: " + v);
//         }
//     }

//     @Test
//     void integerConverterParsesValidNumber() {
//         Converter<Integer> conv = Converters.getImplicitConverter(Integer.class);
//         assertNotNull(conv, "Converter for Integer should not be null");
//         assertEquals(123, conv.convert("123"));
//         assertEquals(-7, conv.convert("-7"));
//     }

//     @Test
//     void integerConverterThrowsOnInvalidNumber() {
//         Converter<Integer> conv = Converters.getImplicitConverter(Integer.class);
//         assertNotNull(conv, "Converter for Integer should not be null");
//         assertThrows(RuntimeException.class, () -> conv.convert("not-a-number"));
//     }

//     @Test
//     void unknownClassReturnsNull() {
//         class Custom {
//         }
//         Converter<Custom> conv = Converters.getImplicitConverter(Custom.class);
//         assertNull(conv, "Converter for an unknown class should be null");
//     }

//     @ParameterizedTest(name = "[{index}] {0} should resolve to its built‑in converter")
//     @MethodSource("knownImplicitConverters")
//     @DisplayName("Known implicit converters are correctly resolved")
//     void testKnownImplicitConverters(Class<?> type, Converter<?> expectedConverter) {
//         // Act
//         Converter<?> actual = Converters.getImplicitConverter(type);
//         // Assert
//         assertNotNull(actual, () -> "Expected a non‑null converter for type " + type.getName());
//         // The implementation returns the exact static instance, so identity check is appropriate.
//         assertSame(expectedConverter, actual, () -> ("Converter for " + type.getName()) + " should be the same instance as the predefined one.");
//     }

//     @ParameterizedTest(name = "[{index}] {0} should return null")
//     @MethodSource("unknownTypes")
//     @DisplayName("Unsupported or ambiguous types return null")
//     void testUnsupportedTypesReturnNull(Class<?> type) {
//         // Act
//         Converter<?> actual = Converters.getImplicitConverter(type);
//         // Assert
//         assertNull(actual, () -> "Expected null for unsupported type " + type.getName());
//     }

//     @Test
//     @DisplayName("Calling getImplicitConverter(null) throws NullPointerException")
//     void testNullArgumentThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> Converters.getImplicitConverter(null));
//     }
}