package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getLocation_Test {

    /**
     * Supplies the test data extracted from the provided JSON description.
     */
    private static Stream<Arguments> provideGetLocationCases() {
        return Stream.of(// lineNumber = -1 → only source name
        arguments("application.properties", -1, "application.properties"), // positive line number
        arguments("application.properties", 42, "application.properties:42"), // zero line number (still concatenated)
        arguments("config.yml", 0, "config.yml:0"), // negative line number other than -1
        arguments("env", -2, "env:-2"), // empty source name with line number
        arguments("", 5, ":5"), // empty source name and -1 line number → empty string
        arguments("", -1, ""), // null source name and -1 line number → null
        arguments(null, -1, null), // null source name with normal line number → "null:<line>"
        arguments(null, 10, "null:10"), // whitespace source name with -1 line number → whitespace unchanged
        arguments("   ", -1, "   "), // whitespace source name with positive line number
        arguments("   ", 7, "   :7"), // source name already containing colon
        arguments("file:config", 3, "file:config:3"), // maximum int value
        arguments("config.properties", Integer.MAX_VALUE, "config.properties:2147483647"), // minimum int value (different from -1)
        arguments("config.properties", Integer.MIN_VALUE, "config.properties:-2147483648"), // another typical name with -1 line number
        arguments("custom.yml", -1, "custom.yml"));
    }

    @Test
    void getLocation_withLineNumber_shouldContainSourceAndLine() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withConfigSourceName("my-source").withLineNumber(42).build();
        // when
        String location = configValue.getLocation();
        // then
        assertEquals("my-source:42", location, "When a line number is set, location must be 'sourceName:lineNumber'");
    }

    @Test
    void getLocation_withoutLineNumber_shouldReturnOnlySourceName() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withConfigSourceName("my-source").withLineNumber(// explicit “no line” value
        -1).build();
        // when
        String location = configValue.getLocation();
        // then
        assertEquals("my-source", location, "When line number is -1, location must be just the source name");
    }

    @Test
    void getLocation_whenSourceNameIsNull_andLineNumberSet_shouldHandleGracefully() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withConfigSourceName(null).withLineNumber(7).build();
        // when
        String location = configValue.getLocation();
        // then
        // The implementation concatenates null with ":" which yields "null:7"
        assertEquals("null:7", location, "Null source name should be represented as the string \"null\" followed by the line number");
    }

    @Test
    void getLocation_whenSourceNameIsNull_andNoLineNumber_shouldReturnNullString() {
        // given
        ConfigValue configValue = ConfigValue.builder().withName("some.prop").withConfigSourceName(null).withLineNumber(-1).build();
        // when
        String location = configValue.getLocation();
        // then
        assertEquals("null", location, "Null source name with no line number should result in the string \"null\"");
    }

    /**
     * Parameterised test that iterates over the exhaustive JSON matrix.
     *
     * <p>
     * Each {@link Arguments} entry contains:
     * <ul>
     *   <li>configSourceName – may be {@code null}, empty or any string</li>
     *   <li>lineNumber – any {@code int} value (including {@code -1} sentinel)</li>
     *   <li>expected – the exact string that {@link ConfigValue#getLocation()} should return,
     *                  or {@code null} when the method is expected to return {@code null}</li>
     * </ul>
     * </p>
     */
    @ParameterizedTest(name = "[{index}] source=''{0}'', line={1} => expected=''{2}''")
    @MethodSource("provideGetLocationCases")
    void getLocation_variousInputs(String configSourceName, int lineNumber, String expected) {
        // given – we only need a dummy property name; it does not influence getLocation()
        ConfigValue configValue = ConfigValue.builder().withName("dummy.prop").withConfigSourceName(configSourceName).withLineNumber(lineNumber).build();
        // when
        String location = configValue.getLocation();
        // then
        if (expected == null) {
            assertNull(location, "Expected null when configSourceName is null and lineNumber is -1");
        } else {
            assertEquals(expected, location, () -> String.format("Unexpected location for source='%s' and line=%d", configSourceName, lineNumber));
        }
    }
}