package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ConfigValue_getLocation_Test {

    /**
     * Supplies test arguments matching the JSON specification.
     *
     * @return a stream of arguments: configSourceName, lineNumber, expected result,
     *         description (used as test name)
     */
    static Stream<Arguments> locationProvider() {
        // Helper to generate a very long source name (≈ 10 KB)
        // 14 000+ chars
        String veryLongName = "veryLongName_".repeat(1000);
        return Stream.of(// Typical case where a line number is present (lineNumber != -1)
        Arguments.of("file.properties", 10, "file.properties:10", "Typical case where a line number is present (lineNumber != -1)"), // When lineNumber equals -1 the location should be just the source name
        Arguments.of("env", -1, "env", "When lineNumber equals -1 the location should be just the source name"), // Zero is a valid line number (0 != -1)
        Arguments.of("system", 0, "system:0", "Zero is a valid line number (0 != -1)"), // Any integer other than -1 (including negative values) should trigger the "source:line" format
        Arguments.of("custom", -2, "custom:-2", "Negative line number other than -1 should be appended"), // Empty source name but a line number is present
        Arguments.of("", 5, ":5", "Empty source name with line number should produce ':<line>'"), // Null source name – expect NullPointerException
        Arguments.of(null, 3, "java.lang.NullPointerException", "Null source name should cause NPE"), // Source name already contains a colon; method should simply append another colon
        Arguments.of("file:properties", 2, "file:properties:2", "Source name containing colon should be appended with another colon"), // Maximum int value for lineNumber
        Arguments.of("max", Integer.MAX_VALUE, "max:" + Integer.MAX_VALUE, "Maximum int value for lineNumber"), // Minimum int value for lineNumber (not -1)
        Arguments.of("min", Integer.MIN_VALUE, "min:" + Integer.MIN_VALUE, "Minimum int value for lineNumber (not -1)"), // lineNumber is -1, source name is a regular non‑empty string
        Arguments.of("emptyLine", -1, "emptyLine", "lineNumber -1 with regular source name"), // Both source name is empty and lineNumber is -1 → empty string
        Arguments.of("", -1, "", "Both source name empty and lineNumber -1 should yield empty string"), // Source name contains leading and trailing whitespace
        Arguments.of(" whitespace ", 7, " whitespace :7", "Whitespace should be preserved in the result"), // Source name includes a non‑ASCII Unicode character
        Arguments.of("unicode-µ", 1, "unicode-µ:1", "Unicode characters should be handled correctly"), // Very long source name with a typical line number
        Arguments.of(veryLongName, 1234567890, veryLongName + ":1234567890", "Very long source name should be handled without performance issues"));
    }

    @Test
    void getLocation_returnsSourceNameAndLineNumber_whenLineNumberIsSet() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withConfigSourceName("my-config-source").withLineNumber(42).build();
        // when
        String location = configValue.getLocation();
        // then
        assertEquals("my-config-source:42", location, "Location should contain the source name followed by a colon and the line number");
    }

    @Test
    void getLocation_returnsOnlySourceName_whenLineNumberIsMinusOne() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withConfigSourceName("my-config-source").withLineNumber(// the sentinel value used by ConfigValue
        -1).build();
        // when
        String location = configValue.getLocation();
        // then
        assertEquals("my-config-source", location, "Location should contain only the source name when line number is -1");
    }

    @Test
    void getLocation_returnsOnlySourceName_whenLineNumberIsNotProvided() {
        // given – the builder defaults lineNumber to -1 when not set
        ConfigValue configValue = ConfigValue.builder().withName("my.prop").withConfigSourceName("my-config-source").build();
        // when
        String location = configValue.getLocation();
        // then
        assertEquals("my-config-source", location, "Location should contain only the source name when line number is absent");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("locationProvider")
    @DisplayName("getLocation() – parameterized scenarios")
    void getLocation_parameterized(String configSourceName, int lineNumber, String expected, String description) {
        // Build a ConfigValue with the supplied parameters.
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName(// name is required by the builder
        "test.name").withConfigSourceName(configSourceName).withLineNumber(lineNumber);
        ConfigValue configValue = builder.build();
        // If the expected result signals an exception, verify it is thrown.
        if ("java.lang.NullPointerException".equals(expected)) {
            Executable call = configValue::getLocation;
            assertThrows(NullPointerException.class, call, "Expected NullPointerException when configSourceName is null");
        } else {
            // Normal case – verify the returned location string.
            String actual = configValue.getLocation();
            assertEquals(expected, actual, "Incorrect location for configSourceName='" + configSourceName + "' and lineNumber=" + lineNumber);
        }
    }
}
