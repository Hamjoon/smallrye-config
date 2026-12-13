package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withLineNumber_Test {

    /**
     * Creates a {@link ConfigValue} using the builder based on the supplied parameters.
     *
     * @param name                configuration property name
     * @param value               resolved value (may be {@code null})
     * @param rawValue            raw string value (may be {@code null})
     * @param profile             profile name (may be {@code null})
     * @param configSourceName    name of the config source
     * @param configSourceOrdinal ordinal of the config source
     * @param configSourcePos     position within the config source
     * @param lineNumber          line number (may be negative)
     * @param problems            list of validation problems (may be empty)
     * @return a fully built {@link ConfigValue}
     */
    private static ConfigValue buildConfigValue(String name, String value, String rawValue, String profile, String configSourceName, int configSourceOrdinal, int configSourcePos, int lineNumber, List<ConfigValidationException.Problem> problems) {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName(name).withValue(value).withRawValue(rawValue).withConfigSourceName(configSourceName).withConfigSourceOrdinal(configSourceOrdinal).withConfigSourcePosition(configSourcePos).withLineNumber(lineNumber);
        if (profile != null) {
            builder.withProfile(profile);
        }
        if (problems != null && !problems.isEmpty()) {
            builder.withProblems(problems);
        } else {
            builder.noProblems();
        }
        return builder.build();
    }

    /**
     * Convenience factory for a {@link ConfigValidationException.Problem}.
     *
     * @param message problem description
     * @return a new problem instance
     */
    private static ConfigValidationException.Problem problem(String message) {
        // The inner class {@code Problem} has a public constructor that accepts a message.
        // If the actual constructor differs, adjust accordingly.
        return new ConfigValidationException.Problem(message);
    }

    private static Stream<Arguments> lineNumberSettingProvider() {
        return Stream.of(// Positive line number, no problems
        Arguments.of(buildConfigValue("app.timeout", "30", "30", null, "system-properties", 400, 0, -1, Collections.emptyList()), 42, // Expected values after withLineNumber
        42, "app.timeout", "30", "30", null, "system-properties", 400, 0, Collections.emptyList()), // Existing line number, profile present, no problems
        Arguments.of(buildConfigValue("db.url", "jdbc:h2:mem", "jdbc:h2:mem", "dev", "file", 100, 5, 10, Collections.emptyList()), 20, 20, "db.url", "jdbc:h2:mem", "jdbc:h2:mem", "dev", "file", 100, 5, Collections.emptyList()), // Negative line number, no problems
        Arguments.of(buildConfigValue("feature.enabled", "true", "true", null, "env", 300, 2, -1, Collections.emptyList()), -5, -5, "feature.enabled", "true", "true", null, "env", 300, 2, Collections.emptyList()));
    }

    private static Stream<Arguments> lineNumberWithProblemsProvider() {
        return Stream.of(// Single problem, value null
        Arguments.of(buildConfigValue("service.endpoint", null, null, null, "application.properties", 200, 3, -1, List.of(problem("Invalid URL format"))), 15, 15, "service.endpoint", null, null, null, "application.properties", 200, 3, List.of(problem("Invalid URL format"))), // Multiple problems, existing line number
        Arguments.of(buildConfigValue("cache.size", null, null, "prod", "file", 100, 7, 8, List.of(problem("Size must be a positive integer"), problem("Value missing"))), 42, 42, "cache.size", null, null, "prod", "file", 100, 7, List.of(problem("Size must be a positive integer"), problem("Value missing"))));
    }

    private static Stream<Arguments> lineNumberBoundaryValuesProvider() {
        return Stream.of(// Integer.MAX_VALUE
        Arguments.of(buildConfigValue("max.connections", "1000", "1000", null, "env", 300, 1, -1, Collections.emptyList()), Integer.MAX_VALUE, Integer.MAX_VALUE, "max.connections", "1000", "1000", null, "env", 300, 1, Collections.emptyList()), // Integer.MIN_VALUE (negative extreme)
        Arguments.of(buildConfigValue("min.connections", "1", "1", null, "system-properties", 400, 0, -1, Collections.emptyList()), Integer.MIN_VALUE, Integer.MIN_VALUE, "min.connections", "1", "1", null, "system-properties", 400, 0, Collections.emptyList()));
    }

    private static Stream<Arguments> lineNumberZeroProvider() {
        return Stream.of(Arguments.of(buildConfigValue("logging.level", "INFO", "INFO", null, "default-config", 50, 0, -1, Collections.emptyList()), 0, 0, "logging.level", "INFO", "INFO", null, "default-config", 50, 0, Collections.emptyList()));
    }

    @Test
    void withLineNumberShouldSetLineNumberAndPreserveOtherFields() {
        // given
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("1234").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withConfigSourcePosition(5).build();
        // when
        ConfigValue withLine = original.withLineNumber(42);
        // then
        assertEquals(42, withLine.getLineNumber(), "Line number should be set to the supplied value");
        assertEquals(original.getName(), withLine.getName(), "Name must stay unchanged");
        assertEquals(original.getValue(), withLine.getValue(), "Value must stay unchanged");
        assertEquals(original.getConfigSourceName(), withLine.getConfigSourceName(), "Config source name must stay unchanged");
        assertEquals(original.getConfigSourceOrdinal(), withLine.getConfigSourceOrdinal(), "Config source ordinal must stay unchanged");
        assertEquals(original.getConfigSourcePosition(), withLine.getConfigSourcePosition(), "Config source position must stay unchanged");
        // original instance must remain unchanged (lineNumber default is -1)
        assertEquals(-1, original.getLineNumber(), "Original ConfigValue should retain its original line number (-1)");
    }

    @Test
    void withLineNumberDoesNotInfluenceEquality() {
        // given
        ConfigValue a = ConfigValue.builder().withName("my.prop").withLineNumber(1).build();
        ConfigValue b = ConfigValue.builder().withName("my.prop").withLineNumber(999).build();
        // then
        assertEquals(a, b, "ConfigValue equality must ignore lineNumber");
        assertEquals(a.hashCode(), b.hashCode(), "Hash code must be consistent with equals");
    }

    @Test
    void fromBuilderClonesLineNumberCorrectly() {
        // given
        ConfigValue original = ConfigValue.builder().withName("my.prop").withLineNumber(7).build();
        // when
        ConfigValue cloned = ((ConfigValue) original).from().withLineNumber(13).build();
        // then
        assertEquals(7, original.getLineNumber(), "Original line number must stay unchanged");
        assertEquals(13, cloned.getLineNumber(), "Cloned instance must have the new line number");
        assertEquals(original.getName(), cloned.getName(), "Name should be copied by from()");
        assertEquals(original.getValue(), cloned.getValue(), "Value should be copied by from()");
    }

    @ParameterizedTest(name = "[{index}] withLineNumber({1}) on {0.getName()}")
    @MethodSource("lineNumberSettingProvider")
    void lineNumberSetting_ShouldCreateNewInstanceWithCorrectLineNumber(ConfigValue original, int newLineNumber, int expectedLineNumber, String expName, String expValue, String expRawValue, String expProfile, String expConfigSourceName, int expConfigSourceOrdinal, int expConfigSourcePos, List<ConfigValidationException.Problem> expProblems) {
        // when
        ConfigValue result = original.withLineNumber(newLineNumber);
        // then – new instance reflects the supplied line number
        assertEquals(expectedLineNumber, result.getLineNumber(), "Resulting ConfigValue must contain the new line number");
        assertEquals(expName, result.getName(), "Name must be preserved");
        assertEquals(expValue, result.getValue(), "Value must be preserved");
        assertEquals(expRawValue, result.getRawValue(), "Raw value must be preserved");
        assertEquals(expProfile, result.getProfile(), "Profile must be preserved");
        assertEquals(expConfigSourceName, result.getConfigSourceName(), "Config source name must be preserved");
        assertEquals(expConfigSourceOrdinal, result.getConfigSourceOrdinal(), "Config source ordinal must be preserved");
        assertEquals(expConfigSourcePos, result.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(expProblems, result.getProblems(), "Problems list must be preserved");
        // original instance must stay unchanged
        assertEquals(-1, original.getLineNumber(), "Original ConfigValue should retain its original line number (-1) when it was -1");
    }

    @ParameterizedTest(name = "[{index}] withLineNumber({1}) on {0.getName()} (problems present)")
    @MethodSource("lineNumberWithProblemsProvider")
    void lineNumberWithProblems_ShouldPreserveProblemsAndSetLineNumber(ConfigValue original, int newLineNumber, int expectedLineNumber, String expName, String expValue, String expRawValue, String expProfile, String expConfigSourceName, int expConfigSourceOrdinal, int expConfigSourcePos, List<ConfigValidationException.Problem> expProblems) {
        // when
        ConfigValue result = original.withLineNumber(newLineNumber);
        // then – line number is updated, problems are unchanged
        assertEquals(expectedLineNumber, result.getLineNumber(), "Resulting ConfigValue must contain the new line number");
        assertEquals(expName, result.getName(), "Name must be preserved");
        assertEquals(expValue, result.getValue(), "Value must be preserved (may be null)");
        assertEquals(expRawValue, result.getRawValue(), "Raw value must be preserved (may be null)");
        assertEquals(expProfile, result.getProfile(), "Profile must be preserved");
        assertEquals(expConfigSourceName, result.getConfigSourceName(), "Config source name must be preserved");
        assertEquals(expConfigSourceOrdinal, result.getConfigSourceOrdinal(), "Config source ordinal must be preserved");
        assertEquals(expConfigSourcePos, result.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(expProblems, result.getProblems(), "Problems list must be preserved");
        // original instance must stay unchanged
        assertEquals(-1, original.getLineNumber(), "Original ConfigValue should retain its original line number (-1) when it was -1");
    }

    @ParameterizedTest(name = "[{index}] withLineNumber({1}) on {0.getName()} (boundary values)")
    @MethodSource("lineNumberBoundaryValuesProvider")
    void lineNumberBoundaryValues_ShouldAcceptExtremeIntegers(ConfigValue original, int newLineNumber, int expectedLineNumber, String expName, String expValue, String expRawValue, String expProfile, String expConfigSourceName, int expConfigSourceOrdinal, int expConfigSourcePos, List<ConfigValidationException.Problem> expProblems) {
        // when
        ConfigValue result = original.withLineNumber(newLineNumber);
        // then – extreme values are stored correctly
        assertEquals(expectedLineNumber, result.getLineNumber(), "Resulting ConfigValue must contain the extreme line number");
        assertEquals(expName, result.getName(), "Name must be preserved");
        assertEquals(expValue, result.getValue(), "Value must be preserved");
        assertEquals(expRawValue, result.getRawValue(), "Raw value must be preserved");
        assertEquals(expProfile, result.getProfile(), "Profile must be preserved");
        assertEquals(expConfigSourceName, result.getConfigSourceName(), "Config source name must be preserved");
        assertEquals(expConfigSourceOrdinal, result.getConfigSourceOrdinal(), "Config source ordinal must be preserved");
        assertEquals(expConfigSourcePos, result.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(expProblems, result.getProblems(), "Problems list must be preserved");
    }

    @ParameterizedTest(name = "[{index}] withLineNumber({1}) on {0.getName()} (zero value)")
    @MethodSource("lineNumberZeroProvider")
    void lineNumberZero_ShouldTreatZeroAsValid(ConfigValue original, int newLineNumber, int expectedLineNumber, String expName, String expValue, String expRawValue, String expProfile, String expConfigSourceName, int expConfigSourceOrdinal, int expConfigSourcePos, List<ConfigValidationException.Problem> expProblems) {
        // when
        ConfigValue result = original.withLineNumber(newLineNumber);
        // then – zero is stored correctly and everything else stays the same
        assertEquals(expectedLineNumber, result.getLineNumber(), "Resulting ConfigValue must contain line number 0");
        assertEquals(expName, result.getName(), "Name must be preserved");
        assertEquals(expValue, result.getValue(), "Value must be preserved");
        assertEquals(expRawValue, result.getRawValue(), "Raw value must be preserved");
        assertEquals(expProfile, result.getProfile(), "Profile must be preserved");
        assertEquals(expConfigSourceName, result.getConfigSourceName(), "Config source name must be preserved");
        assertEquals(expConfigSourceOrdinal, result.getConfigSourceOrdinal(), "Config source ordinal must be preserved");
        assertEquals(expConfigSourcePos, result.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(expProblems, result.getProblems(), "Problems list must be preserved");
    }
}
