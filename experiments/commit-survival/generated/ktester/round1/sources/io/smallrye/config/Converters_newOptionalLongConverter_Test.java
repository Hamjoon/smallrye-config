import java.util.OptionalLong;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class Converters_newOptionalLongConverter_Test {

    // mocked delegate converter
    @Mock
    Converter<Long> delegate;

    private Converter<OptionalLong> optionalLongConverter;

    class RecordingConverter implements Converter<Long> {

        String lastInput = null;

        @Override
        public Long convert(String value) {
            lastInput = value;
            return Long.valueOf(value);
        }
    }

    /**
     * Simple recording converter used in a few tests.
     */
//     class RecordingConverter implements Converter<Long> {

        String lastInput = null;

        @Override
        public Long convert(String value) {
            lastInput = value;
            return Long.valueOf(value);
        }
    }

//     class RecordingConverter implements Converter<Long> {

        String lastInput = null;

        @Override
        public Long convert(String value) {
            lastInput = value;
            return Long.valueOf(value);
        }
    }

    /**
     * Simple recording converter used in a few tests.
     */
    @BeforeEach
    void setupBeforeEach() {
        // By default we use the mocked delegate; individual tests may replace this
//         optionalLongConverter = Converters.newOptionalLongConverter(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock after each test
        reset(delegate);
    }

    @Test
    void convertValidLongString() {
        // Arrange
        when(delegate.convert("12345")).thenReturn(12345L);
        // Act
        OptionalLong result = optionalLongConverter.convert("12345");
        // Assert
        assertTrue(result.isPresent(), "OptionalLong should be present for a valid number");
        assertEquals(12345L, result.getAsLong(), "Converted value does not match expected long");
        verify(delegate, times(1)).convert("12345");
    }

    @Test
    void convertEmptyStringReturnsEmptyOptional() {
        // The OptionalLongConverter is expected to treat an empty string as “no value”.
        // No interaction with the delegate should occur.
        OptionalLong result = optionalLongConverter.convert("");
        assertFalse(result.isPresent(), "OptionalLong should be empty for an empty string");
        verifyNoInteractions(delegate);
    }

    @Test
    void delegateConversionFailurePropagatesException() {
        // Arrange: simulate a conversion failure in the delegate
        when(delegate.convert("not-a-number")).thenThrow(new IllegalArgumentException("invalid number"));
        // Act & Assert
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalLongConverter.convert("not-a-number"), "Exception from delegate should be propagated");
        assertEquals("invalid number", thrown.getMessage());
        verify(delegate, times(1)).convert("not-a-number");
    }

    @Test
    void nullInputThrowsNullPointerException() {
        // The contract of converters in SmallRye is to reject null values.
        assertThrows(NullPointerException.class, () -> optionalLongConverter.convert(null), "Converter should throw NPE for null input");
        // The delegate should not be invoked when the input is null
        verifyNoInteractions(delegate);
    }

//     @Test
//     void creationWithNullDelegateThrowsNPE() {
//         assertThrows(NullPointerException.class, () -> Converters.newOptionalLongConverter(null), "Calling newOptionalLongConverter with a null delegate must throw NPE");
//     }

//     @Test
//     void creationWithNonNullDelegateReturnsConverter() {
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
//         assertNotNull(conv, "Converter should not be null when a valid delegate is supplied");
//         // Simple functional check – conversion of a known value must delegate to LONG_CONVERTER
//         OptionalLong result = conv.convert("7");
//         assertTrue(result.isPresent());
//         assertEquals(7L, result.getAsLong());
//     }

//     @ParameterizedTest(name = "[{index}] value=\"{0}\" → {1}")
//     @CsvSource({ "'12345', 12345", "'0', 0", "'-9223372036854775808', -9223372036854775808", "'9223372036854775807', 9223372036854775807" })
//     void convertValidNumericValues(String input, long expected) {
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
//         OptionalLong result = conv.convert(input);
//         assertTrue(result.isPresent(), "Result must be present for valid numeric input");
//         assertEquals(expected, result.getAsLong(), () -> "Converted value does not match expected for input: " + input);
//     }

//     @Test
//     void convertNullInputReturnsEmptyOptional() {
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
//         OptionalLong result = conv.convert(null);
//         assertFalse(result.isPresent(), "Null input must be treated as missing and map to OptionalLong.empty()");
//     }

//     @ParameterizedTest(name = "[{index}] value=\"{0}\" → {1}")
//     @CsvSource({ "'  12345  ', 12345", "'\\t\\n 0 \\r', 0" })
//     void whitespaceIsTrimmedBeforeDelegation(String input, long expected) {
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
//         OptionalLong result = conv.convert(input);
//         assertTrue(result.isPresent());
//         assertEquals(expected, result.getAsLong());
//     }

//     @Test
//     void onlyWhitespaceIsTreatedAsMissing() {
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
//         OptionalLong result = conv.convert("   ");
//         assertFalse(result.isPresent(), "String containing only whitespace must map to empty OptionalLong");
//     }

//     @ParameterizedTest(name = "[{index}] value=\"{0}\" → {1}")
//     @CsvSource({ "'+123', 123", "'-0', 0" })
//     void signedNumbersAreHandledCorrectly(String input, long expected) {
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(Converters.LONG_CONVERTER);
//         OptionalLong result = conv.convert(input);
//         assertTrue(result.isPresent());
//         assertEquals(expected, result.getAsLong());
//     }

//     @Test
//     void customDelegateReturnsFixedValue() {
//         // returns 42 for any non‑empty input
//         Converter<Long> custom = value -> 42L;
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(custom);
//         OptionalLong result = conv.convert("anyString");
//         assertTrue(result.isPresent());
//         assertEquals(42L, result.getAsLong());
//     }

//     @Test
//     void customDelegateThrowsRuntimeExceptionIsPropagated() {
//         Converter<Long> custom = value -> {
//             if ("boom".equals(value)) {
//                 throw new IllegalStateException("boom");
//             }
//             return 0L;
//         };
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(custom);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> conv.convert("boom"), "Exception thrown by delegate must be propagated unchanged");
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void delegateNotInvokedForEmptyInput() {
//         Converter<Long> asserting = value -> {
//             throw new AssertionError("Delegate should not be called for empty input");
//         };
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(asserting);
//         OptionalLong result = conv.convert("");
//         assertFalse(result.isPresent(), "Empty input must produce empty OptionalLong without invoking delegate");
//     }

//     @Test
//     void delegateNotInvokedForNullInput() {
//         Converter<Long> asserting = value -> {
//             throw new AssertionError("Delegate should not be called for null input");
//         };
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(asserting);
//         OptionalLong result = conv.convert(null);
//         assertFalse(result.isPresent(), "Null input must produce empty OptionalLong without invoking delegate");
//     }

//     @Test
//     void delegateReceivesTrimmedValue() {
//         class RecordingConverter implements Converter<Long> {
// 
//             String lastInput = null;
// 
//             @Override
//             public Long convert(String value) {
//                 lastInput = value;
//                 return Long.valueOf(value);
//             }
//         }
//         RecordingConverter rec = new RecordingConverter();
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(rec);
//         OptionalLong result = conv.convert("  9876  ");
//         assertTrue(result.isPresent());
//         assertEquals(9876L, result.getAsLong());
//         assertEquals("9876", rec.lastInput, "Delegate must receive a trimmed string");
//     }

//     @Test
//     void delegateReturningNullYieldsEmptyOptional() {
//         Converter<Long> nullReturning = value -> null;
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(nullReturning);
//         OptionalLong result = conv.convert("123");
//         assertFalse(result.isPresent(), "If delegate returns null, the OptionalLongConverter must return empty");
//     }

//     @Test
//     void delegateReturningWrongTypeCausesClassCastException() {
//         // intentional bad cast
//         @SuppressWarnings("unchecked")
//         Converter<Long> wrongType = value -> ((Long) (Object) (Integer.valueOf(1)));
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(wrongType);
//         assertThrows(ClassCastException.class, () -> conv.convert("123"), "A ClassCastException should be thrown when delegate returns an incompatible type");
//     }

//     @Test
//     void delegateThrowsNullPointerExceptionIsPropagated() {
//         Converter<Long> npeThrowing = value -> {
//             throw new NullPointerException("delegate NPE");
//         };
//         Converter<OptionalLong> conv = Converters.newOptionalLongConverter(npeThrowing);
//         NullPointerException ex = assertThrows(NullPointerException.class, () -> conv.convert("any"), "NullPointerException from delegate must be propagated");
//         assertEquals("delegate NPE", ex.getMessage());
//     }

    @Test
    void convertValidLongString_WithMockedDelegate() {
        when(delegate.convert("12345")).thenReturn(12345L);
        OptionalLong result = optionalLongConverter.convert("12345");
        assertTrue(result.isPresent());
        assertEquals(12345L, result.getAsLong());
        verify(delegate, times(1)).convert("12345");
    }

    @Test
    void delegateConversionFailurePropagatesException_WithMock() {
        when(delegate.convert("not-a-number")).thenThrow(new IllegalArgumentException("invalid number"));
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> optionalLongConverter.convert("not-a-number"));
        assertEquals("invalid number", thrown.getMessage());
        verify(delegate, times(1)).convert("not-a-number");
    }
}