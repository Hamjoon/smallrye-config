package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.OptionalDouble;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import java.util.Map;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class Converters_newOptionalDoubleConverter_Test {

    /**
     * Simple {@link ConfigSource} implementation that builds a source from
     * an array of key/value strings.
     */
//     private static final class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private KeyValuesConfigSource(Map<String, String> properties) {
            this.properties = properties;
        }

        static ConfigSource config(String... keyValues) {
            if (keyValues.length % 2 != 0) {
                throw new IllegalArgumentException("Even number of arguments required");
            }
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < keyValues.length; i += 2) {
                map.put(keyValues[i], keyValues[i + 1]);
            }
            return new KeyValuesConfigSource(map);
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return "KeyValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 100;
        }
    }

    /**
     * Builds a {@link SmallRyeConfig} instance populated with the supplied
     * key/value pairs. The var‑args must be an even number of strings where
     * each even index is a key and the following odd index is its value.
     */
    private static SmallRyeConfig buildConfig(String... keyValues) {
        return new SmallRyeConfigBuilder().addDefaultSources().withSources(KeyValuesConfigSource.config(keyValues)).build();
    }

    /**
     * Verify that a valid double string is converted to an {@link OptionalDouble}
     * containing the parsed value.
     */
    @Test
    void validDoubleConversion() {
        SmallRyeConfig config = buildConfig("my.double", "3.1415");
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble result = config.getValue("my.double", conv);
        assertTrue(result.isPresent(), "OptionalDouble should be present for a non‑empty value");
        assertEquals(3.1415, result.getAsDouble(), 0.000001, "Parsed double value is incorrect");
    }

    /**
     * Verify that an empty string yields an empty {@link OptionalDouble}.
     */
    @Test
    void emptyStringYieldsEmptyOptional() {
        SmallRyeConfig config = buildConfig("empty.double", "");
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble result = config.getValue("empty.double", conv);
        assertFalse(result.isPresent(), "OptionalDouble should be empty for an empty string");
    }

    /**
     * Verify that a missing configuration key also yields an empty {@link OptionalDouble}.
     */
    @Test
    void missingKeyYieldsEmptyOptional() {
        // no entries
        SmallRyeConfig config = buildConfig();
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble result = config.getValue("non.existent", conv);
        assertFalse(result.isPresent(), "OptionalDouble should be empty when the key is missing");
    }

    /**
     * Parameterized test covering a variety of valid double literals,
     * whitespace handling and special values.
     */
    @ParameterizedTest(name = "[{index}] value=''{0}'' → expected={2}")
    @CsvSource({ // regular numbers
    // whitespace only → empty
    // whitespace only → empty
    // leading plus sign
    "'3.14',      3.14,                false", // negative zero
    "'  2.71  ',  2.71,                false", // scientific notation
    "'   ',       ,                    true", // NaN and infinities
    "'+5.0',      5.0,                 false", // hexadecimal floating‑point literal (supported by Double.valueOf)
    "'-0.0',     -0.0,                false", // hexadecimal floating‑point literal (supported by Double.valueOf)
    "'1e3',      1000.0,              false", // hexadecimal floating‑point literal (supported by Double.valueOf)
    "'NaN',      NaN,                 false", "'Infinity', Double.POSITIVE_INFINITY, false", "'-Infinity',Double.NEGATIVE_INFINITY, false", "'0x1.8p1', 3.0,                 false" })
    void conversionScenarios(String input, Double expectedValue, boolean expectEmpty) {
        // Use the real double converter as delegate – it already trims.
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        OptionalDouble result = conv.convert(input);
        if (expectEmpty) {
            assertFalse(result.isPresent(), "Expected empty OptionalDouble for input: '" + input + "'");
        } else {
            assertTrue(result.isPresent(), "Expected present OptionalDouble for input: '" + input + "'");
            double actual = result.getAsDouble();
            if (expectedValue.isNaN()) {
                assertTrue(Double.isNaN(actual), "Expected NaN for input: '" + input + "'");
            } else if (expectedValue.isInfinite()) {
                assertEquals(expectedValue, actual, "Infinity value mismatch for input: '" + input + "'");
            } else {
                assertEquals(expectedValue, actual, 0.000001, "Parsed double mismatch for input: '" + input + "'");
            }
        }
    }

    /**
     * Invalid numeric representation should cause the delegate converter to
     * throw the configuration exception produced by {@code ConfigMessages.msg.doubleExpected}.
     */
    @Test
    void invalidNumberThrowsConfigException() {
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(Converters.DOUBLE_CONVERTER);
        // The delegate throws a ConfigException – we just verify that something is thrown.
        assertThrows(RuntimeException.class, () -> conv.convert("abc"), "Expected a configuration exception for non‑numeric input");
    }

    /**
     * Passing a {@code null} delegate to {@code newOptionalDoubleConverter}
     * must result in a {@link NullPointerException}.
     */
    @Test
    void nullDelegateThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newOptionalDoubleConverter(null), "Creating an OptionalDouble converter with a null delegate should throw NPE");
    }

    /**
     * When the input is {@code null} the converter must treat it as empty
     * and must not invoke the delegate.
     */
    @Test
    void nullInputYieldsEmptyOptional_withoutDelegateCall(@Mock Converter<Double> mockDelegate) {
        // Configure the mock to fail the test if it is called.
        doThrow(new AssertionError("Delegate should not be invoked for null input")).when(mockDelegate).convert(anyString());
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(mockDelegate);
        OptionalDouble result = conv.convert(null);
        assertFalse(result.isPresent(), "Null input should produce an empty OptionalDouble");
        verifyNoInteractions(mockDelegate);
    }

    /**
     * Empty string input must be handled without invoking the delegate.
     */
    @Test
    void emptyStringInputYieldsEmptyOptional_withoutDelegateCall(@Mock Converter<Double> mockDelegate) {
        // Delegate should never be called – if it is, the test fails.
        doThrow(new AssertionError("Delegate should not be invoked for empty input")).when(mockDelegate).convert(anyString());
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(mockDelegate);
        OptionalDouble result = conv.convert("");
        assertFalse(result.isPresent(), "Empty string should produce an empty OptionalDouble");
        verifyNoInteractions(mockDelegate);
    }

    /**
     * A non‑empty value must be forwarded to the delegate. This test uses a
     * custom mock delegate that returns a fixed {@code Double} value.
     */
    @Test
    void nonEmptyInputForwardsToDelegate(@Mock Converter<Double> mockDelegate) {
        when(mockDelegate.convert("42.0")).thenReturn(42.0);
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(mockDelegate);
        OptionalDouble result = conv.convert("42.0");
        assertTrue(result.isPresent(), "Result should be present for non‑empty input");
        assertEquals(42.0, result.getAsDouble(), 0.000001, "Delegate value not forwarded correctly");
        verify(mockDelegate, times(1)).convert("42.0");
    }

    /**
     * If the delegate returns {@code null}, the {@code OptionalDoubleConverter}
     * should throw a {@link NullPointerException} when attempting to unbox.
     */
    @Test
    void delegateReturnsNullTriggersNPE(@Mock Converter<Double> mockDelegate) {
        when(mockDelegate.convert("1.23")).thenReturn(null);
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(mockDelegate);
        assertThrows(NullPointerException.class, () -> conv.convert("1.23"), "Delegate returning null should cause NPE in OptionalDoubleConverter");
    }

    /**
     * If the delegate throws an unchecked exception, it must propagate unchanged.
     */
    @Test
    void delegateThrowsUncheckedExceptionIsPropagated(@Mock Converter<Double> mockDelegate) {
        IllegalStateException cause = new IllegalStateException("delegate failure");
        when(mockDelegate.convert("5.0")).thenThrow(cause);
        Converter<OptionalDouble> conv = Converters.newOptionalDoubleConverter(mockDelegate);
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> conv.convert("5.0"), "Unchecked exception from delegate should propagate");
        assertSame(cause, thrown, "Propagated exception should be the original one");
    }
}