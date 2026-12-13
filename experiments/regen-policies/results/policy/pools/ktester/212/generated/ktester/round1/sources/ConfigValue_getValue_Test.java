package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

// Mockito is not required for these tests but kept to match the template
@ExtendWith(MockitoExtension.class)
class ConfigValue_getValue_Test {

    /**
     * Provides a stream of arguments where each argument consists of:
     * <ul>
     *   <li>a description (used only for readability in the test report),</li>
     *   <li>the string to set via the builder,</li>
     *   <li>the expected result from {@link ConfigValue#getValue()}.</li>
     * </ul>
     */
    static Stream<Arguments> valueProvider() {
        return Stream.of(// empty string
        Arguments.of("empty string", "", ""), // normal non‑empty string
        Arguments.of("regular value", "example-value", "example-value"), // whitespace only
        Arguments.of("whitespace only", "   ", "   "), // control characters (tab + newline)
        Arguments.of("control characters", "\t\n", "\t\n"), // punctuation / special symbols
        Arguments.of("punctuation", "!@#$%^&*()_+-=[]{}|;':,.<>/?", "!@#$%^&*()_+-=[]{}|;':,.<>/?"), // Unicode (Japanese)
        Arguments.of("unicode Japanese", "こんにちは世界", "こんにちは世界"), // very long string (10,000 'a')
        Arguments.of("very long string", "a".repeat(10_000), "a".repeat(10_000)), // multi‑line with CRLF
        Arguments.of("multiline CRLF", "line1\r\nline2\r\nline3", "line1\r\nline2\r\nline3"), // embedded null character
        Arguments.of("embedded null character", "null\u0000character", "null\u0000character"));
    }

    /**
     * Verifies that {@link ConfigValue#getValue()} returns the value that was supplied
     * to the builder.
     */
    @Test
    void getValue_returnsConfiguredValue() {
        // given
        final String expected = "the‑value";
        final ConfigValue configValue = ConfigValue.builder().withName("some.prop").withValue(expected).build();
        // when
        final String actual = configValue.getValue();
        // then
        assertEquals(expected, actual, "ConfigValue#getValue() should return the value set via the builder");
    }

    /**
     * Verifies that {@link ConfigValue#getValue()} returns {@code null} when no value
     * was supplied to the builder.
     */
    @Test
    void getValue_returnsNullWhenNotSet() {
        // given
        final ConfigValue configValue = ConfigValue.builder().withName("some.prop").// no .withValue(...)
        build();
        // when
        final String actual = configValue.getValue();
        // then
        assertNull(actual, "ConfigValue#getValue() should return null if no value was configured");
    }

    /**
     * Ensures that the value returned by {@code getValue()} is independent of the
     * raw value (which may differ when a conversion has taken place). The builder
     * sets both fields; we only assert the behaviour of {@code getValue()}.
     */
    @Test
    void getValue_isIndependentFromRawValue() {
        // given
        final String raw = "raw‑value";
        final String converted = "converted‑value";
        final ConfigValue configValue = ConfigValue.builder().withName("some.prop").withValue(converted).withRawValue(raw).build();
        // when
        final String value = configValue.getValue();
        final String rawValue = configValue.getRawValue();
        // then
        assertEquals(converted, value, "getValue() must return the converted value");
        assertEquals(raw, rawValue, "getRawValue() must return the raw value");
        assertNotEquals(value, rawValue, "Converted and raw values should be distinct when they differ");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("valueProvider")
    @DisplayName("ConfigValue.getValue() returns the exact string supplied to the builder")
    void getValue_returnsExactString(String description, String supplied, String expected) {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withValue(supplied).build();
        // when
        String actual = configValue.getValue();
        // then
        assertEquals(expected, actual, () -> "For case '" + description + "', getValue() should return the exact string that was set");
    }

    @Test
    @DisplayName("ConfigValue.withValue creates a new instance without mutating the original")
    void withValue_createsNewInstancePreservingOriginal() {
        // given: original instance with an initial value
        ConfigValue original = ConfigValue.builder().withName("some.prop").withValue("example-value").build();
        // when: create a new instance by calling withValue
        ConfigValue updated = original.withValue("new-value");
        // then: the new instance reflects the new value
        assertEquals("new-value", updated.getValue(), "The instance returned by withValue should expose the new value");
        // and: the original instance remains unchanged
        assertEquals("example-value", original.getValue(), "The original instance must retain its original value after withValue is called");
    }

    @Test
    @DisplayName("Builder without withValue results in getValue() == null")
    void builderWithoutValue_returnsNull() {
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").build();
        assertNull(configValue.getValue(), "When the builder does not set a value, getValue() must return null");
    }
}
