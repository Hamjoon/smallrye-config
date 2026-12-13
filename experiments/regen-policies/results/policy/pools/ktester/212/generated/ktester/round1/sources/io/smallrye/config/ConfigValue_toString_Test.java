package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_toString_Test {

    private static Stream<Arguments> representationTestCases() {
        return Stream.of(// All fields are non‑null and contain typical values.
        Arguments.of("All fields populated with typical values", ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withConfigSourcePosition(5).withLineNumber(10).build(), "ConfigValue{name='my.prop', value='123', rawValue='123', profile='dev', configSourceName='mySource', configSourceOrdinal=100, configSourcePosition=5, lineNumber=10}"), // All object fields are null and numeric fields are zero.
        Arguments.of("All fields null / zero", ConfigValue.builder().withName(null).withValue(null).withRawValue(null).withProfile(null).withConfigSourceName(null).withConfigSourceOrdinal(0).withConfigSourcePosition(0).withLineNumber(0).build(), "ConfigValue{name='null', value='null', rawValue='null', profile='null', configSourceName='null', configSourceOrdinal=0, configSourcePosition=0, lineNumber=0}"), // Empty strings and positive numeric values.
        Arguments.of("Empty string fields, positive numeric values", ConfigValue.builder().withName("").withValue("").withRawValue("").withProfile("").withConfigSourceName("").withConfigSourceOrdinal(1).withConfigSourcePosition(2).withLineNumber(3).build(), "ConfigValue{name='', value='', rawValue='', profile='', configSourceName='', configSourceOrdinal=1, configSourcePosition=2, lineNumber=3}"), // Special characters and negative numbers.
        Arguments.of("Special characters and negative numeric values", ConfigValue.builder().withName("prop%name").withValue(// contains a single quote
        "val'ue").withRawValue(// contains a double quote
        "raw\"value").withProfile("prod%env").withConfigSourceName("source,Name").withConfigSourceOrdinal(-1).withConfigSourcePosition(-5).withLineNumber(-10).build(), "ConfigValue{name='prop%name', value='val'ue', rawValue='raw\"value', profile='prod%env', configSourceName='source,Name', configSourceOrdinal=-1, configSourcePosition=-5, lineNumber=-10}"));
    }

    private static Stream<Arguments> additionalEdgeCaseTestCases() {
        return Stream.of(// Mixed null and non‑null fields.
        Arguments.of("Mixed null and non‑null fields", ConfigValue.builder().withName("my.name").withValue(null).withRawValue("raw").withProfile(null).withConfigSourceName("source").withConfigSourceOrdinal(42).withConfigSourcePosition(7).withLineNumber(0).build(), "ConfigValue{name='my.name', value='null', rawValue='raw', profile='null', configSourceName='source', configSourceOrdinal=42, configSourcePosition=7, lineNumber=0}"), // Unicode characters and maximum positive ints.
        Arguments.of("Unicode characters and max int values", ConfigValue.builder().withName("属性").withValue("😀").withRawValue("éèê").withProfile("прод").withConfigSourceName("源").withConfigSourceOrdinal(Integer.MAX_VALUE).withConfigSourcePosition(Integer.MAX_VALUE - 1).withLineNumber(Integer.MAX_VALUE - 2).build(), "ConfigValue{name='属性', value='😀', rawValue='éèê', profile='прод', configSourceName='源', configSourceOrdinal=2147483647, configSourcePosition=2147483646, lineNumber=2147483645}"), // Whitespace and control characters.
        Arguments.of("Whitespace and control characters", ConfigValue.builder().withName(// leading space + tab
        " name\t").withValue(// newline inside value
        "line1\nline2").withRawValue(// carriage return
        "carriage\rreturn").withProfile(// two spaces
        "  ").withConfigSourceName(// newline at end
        "src\n").withConfigSourceOrdinal(0).withConfigSourcePosition(-1).withLineNumber(1).build(), "ConfigValue{name=' name\t', value='line1\nline2', rawValue='carriage\rreturn', profile='  ', configSourceName='src\n', configSourceOrdinal=0, configSourcePosition=-1, lineNumber=1}"), // Very long strings (50 characters each) and max ints.
        Arguments.of("Very long strings and max int values", ConfigValue.builder().withName(repeat('a', 50)).withValue(repeat('b', 50)).withRawValue(repeat('c', 50)).withProfile(repeat('d', 50)).withConfigSourceName(repeat('e', 50)).withConfigSourceOrdinal(Integer.MAX_VALUE).withConfigSourcePosition(Integer.MAX_VALUE - 1).withLineNumber(Integer.MAX_VALUE - 2).build(), "ConfigValue{name='" + repeat('a', 50) + "', value='" + repeat('b', 50) + "', rawValue='" + repeat('c', 50) + "', profile='" + repeat('d', 50) + "', configSourceName='" + repeat('e', 50) + "', configSourceOrdinal=2147483647, configSourcePosition=2147483646, lineNumber=2147483645}"));
    }

    /**
     * Helper to generate a {@code String} consisting of {@code count} repetitions of {@code ch}.
     *
     * @param ch    the character to repeat
     * @param count number of repetitions
     * @return the generated string
     */
    private static String repeat(char ch, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) {
            sb.append(ch);
        }
        return sb.toString();
    }

    @Test
    void toStringAllFieldsPopulated() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("val").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(2).withLineNumber(5).build();
        String expected = "ConfigValue{name='my.prop', value='val', rawValue='raw', profile='dev', configSourceName='source', configSourceOrdinal=100, configSourcePosition=2, lineNumber=5}";
        assertEquals(expected, cv.toString());
    }

    @Test
    void toStringWithDefaultValues() {
        ConfigValue cv = ConfigValue.builder().withName("onlyName").build();
        String expected = "ConfigValue{name='onlyName', value='null', rawValue='null', profile='null', configSourceName='null', configSourceOrdinal=0, configSourcePosition=0, lineNumber=0}";
        assertEquals(expected, cv.toString());
    }

    @Test
    void toStringHandlesNullNameGracefully() {
        ConfigValue cv = ConfigValue.builder().withName(null).withValue(null).withRawValue(null).withProfile(null).withConfigSourceName(null).withConfigSourceOrdinal(0).withConfigSourcePosition(0).withLineNumber(0).build();
        String expected = "ConfigValue{name='null', value='null', rawValue='null', profile='null', configSourceName='null', configSourceOrdinal=0, configSourcePosition=0, lineNumber=0}";
        assertEquals(expected, cv.toString());
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("representationTestCases")
    @DisplayName("ConfigValue.toString() representation tests")
    void toStringRepresentationTests(String description, ConfigValue cv, String expected) {
        // Verify that the generated string matches the contract exactly.
        assertEquals(expected, cv.toString(), description);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("additionalEdgeCaseTestCases")
    @DisplayName("ConfigValue.toString() additional edge cases")
    void toStringAdditionalEdgeCases(String description, ConfigValue cv, String expected) {
        assertEquals(expected, cv.toString(), description);
    }
}
