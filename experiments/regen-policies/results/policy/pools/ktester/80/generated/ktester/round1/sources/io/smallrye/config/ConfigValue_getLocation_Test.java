package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_getLocation_Test {

    private static Stream<Arguments> provideGetLocationCases() {
        return Stream.of(// group: getLocation
        Arguments.of("application.properties", 10, "application.properties:10"), Arguments.of("system", 0, "system:0"), Arguments.of("env", -1, "env"), Arguments.of("custom", -5, "custom:-5"));
    }

    private static Stream<Arguments> provideGetLocationAdditionalCases() {
        return Stream.of(// group: getLocation_additional
        Arguments.of("", 5, ":5"), Arguments.of("", -1, ""), Arguments.of(null, 2, "null:2"), Arguments.of("maxsource", Integer.MAX_VALUE, "maxsource:2147483647"), Arguments.of("minsource", Integer.MIN_VALUE, "minsource:-2147483648"));
    }

    /**
     * Verify that {@link ConfigValue#getLocation()} returns the
     * {@code configSourceName} followed by a colon and the line number
     * when a line number is supplied (i.e. lineNumber != -1).
     */
    @Test
    void locationIncludesLineNumberWhenPresent() {
        // given
        ConfigValue configValue = ConfigValue.builder().withConfigSourceName("my-config-source").withLineNumber(42).build();
        // when
        String location = configValue.getLocation();
        // then
        assertEquals("my-config-source:42", location, "Location should contain the source name and the line number separated by a colon");
    }

    /**
     * Verify that {@link ConfigValue#getLocation()} returns only the
     * {@code configSourceName} when the line number is {@code -1}
     * (the sentinel value used by the implementation to indicate “no line number”).
     */
    @Test
    void locationOmitsLineNumberWhenAbsent() {
        // given
        ConfigValue configValue = ConfigValue.builder().withConfigSourceName("my-config-source").withLineNumber(// explicitly set to the sentinel value
        -1).build();
        // when
        String location = configValue.getLocation();
        // then
        assertEquals("my-config-source", location, "Location should contain only the source name when line number is -1");
    }

    /**
     * Edge case: when the {@code configSourceName} itself is {@code null}
     * the method should still behave gracefully and return the string
     * “null” or “null:<line>”. This mirrors the actual implementation
     * which concatenates the fields without null‑checks.
     */
    @Test
    void locationHandlesNullSourceName() {
        // given – line number present
        ConfigValue withLine = ConfigValue.builder().withConfigSourceName(null).withLineNumber(7).build();
        // when
        String locationWithLine = withLine.getLocation();
        // then
        assertEquals("null:7", locationWithLine, "When source name is null and line number is set, location should be \"null:<line>\"");
        // given – line number absent
        ConfigValue withoutLine = ConfigValue.builder().withConfigSourceName(null).withLineNumber(-1).build();
        // when
        String locationWithoutLine = withoutLine.getLocation();
        // then
        assertEquals("null", locationWithoutLine, "When source name is null and line number is -1, location should be \"null\"");
    }

    /**
     * Test cases for the primary {@code getLocation()} behaviour.
     *
     * <ul>
     *   <li>positive line numbers</li>
     *   <li>zero line number</li>
     *   <li>sentinel {@code -1}</li>
     *   <li>negative line numbers other than {@code -1}</li>
     * </ul>
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'' line={1} => expected=''{2}''")
    @MethodSource("provideGetLocationCases")
    void getLocation_parameterised(String configSourceName, int lineNumber, String expected) {
        // given
        ConfigValue cv = ConfigValue.builder().withConfigSourceName(configSourceName).withLineNumber(lineNumber).build();
        // when
        String actual = cv.getLocation();
        // then
        assertEquals(expected, actual);
    }

    /**
     * Additional edge‑case tests covering empty source names, {@code null},
     * and extreme integer values.
     */
    @ParameterizedTest(name = "[{index}] name=''{0}'' line={1} => expected=''{2}''")
    @MethodSource("provideGetLocationAdditionalCases")
    void getLocation_additional_parameterised(String configSourceName, int lineNumber, String expected) {
        // given
        ConfigValue cv = ConfigValue.builder().withConfigSourceName(configSourceName).withLineNumber(lineNumber).build();
        // when
        String actual = cv.getLocation();
        // then
        assertEquals(expected, actual);
    }
}