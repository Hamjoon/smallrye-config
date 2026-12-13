package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.eclipse.microprofile.config.Config;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withLineNumber_Test {

    private ConfigValue baseConfigValue;

    @BeforeEach
    void setupBeforeEach() {
        // Re‑use a simple ConfigValue without a line number for the
        // non‑parameterised tests.
        baseConfigValue = ConfigValue.builder().withName("my.prop").withValue("someValue").build();
    }

    private static Stream<Arguments> basicBehaviourProvider() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("123").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).noProblems().build();
        return Stream.of(Arguments.of(cv, 42), Arguments.of(cv, -5));
    }

    private static Stream<Arguments> extremeValuesProvider() {
        ConfigValue cv = ConfigValue.builder().withName("extreme.prop").withValue("v").withConfigSourceName("src").withConfigSourceOrdinal(1).withConfigSourcePosition(1).noProblems().build();
        return Stream.of(Arguments.of(cv, Integer.MAX_VALUE), Arguments.of(cv, Integer.MIN_VALUE));
    }

    @Test
    void withLineNumberShouldSetLineNumberAndPreserveOtherFields() {
        int expectedLine = 42;
        ConfigValue withLine = baseConfigValue.withLineNumber(expectedLine);
        // Verify the new instance has the requested line number
        assertEquals(expectedLine, withLine.getLineNumber(), "Line number should be set to the value passed to withLineNumber()");
        // Verify other properties are unchanged
        assertEquals(baseConfigValue.getName(), withLine.getName(), "Name must be preserved");
        assertEquals(baseConfigValue.getValue(), withLine.getValue(), "Value must be preserved");
        assertEquals(baseConfigValue.getRawValue(), withLine.getRawValue(), "Raw value must be preserved");
        assertEquals(baseConfigValue.getConfigSourceName(), withLine.getConfigSourceName(), "Config source name must be preserved");
        assertEquals(baseConfigValue.getConfigSourceOrdinal(), withLine.getConfigSourceOrdinal(), "Config source ordinal must be preserved");
        assertEquals(baseConfigValue.getConfigSourcePosition(), withLine.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(baseConfigValue.getExtendedExpressionHandler(), withLine.getExtendedExpressionHandler(), "Extended expression handler must be preserved");
        assertEquals(baseConfigValue.getProfile(), withLine.getProfile(), "Profile must be preserved");
        // Original instance must keep its default line number (-1)
        assertEquals(-1, baseConfigValue.getLineNumber(), "Original ConfigValue should retain its original line number");
    }

    @Test
    void withLineNumberEqualityIgnoresLineNumber() {
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withLineNumber(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(2).build();
        // According to the contract, lineNumber is not part of equality
        assertEquals(cv1, cv2, "ConfigValue instances with different line numbers should be equal");
        assertEquals(cv1.hashCode(), cv2.hashCode(), "Hash codes should be equal when the objects are considered equal");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] lineNumber={1}")
    @MethodSource("basicBehaviourProvider")
    void withLineNumberBasicBehaviour(ConfigValue original, int lineNumber) {
        ConfigValue result = original.withLineNumber(lineNumber);
        // line number must be stored as‑is (including negative values)
        assertEquals(lineNumber, result.getLineNumber(), "Line number should be stored exactly as supplied");
        // all other fields must be equal to the original
        assertAll("field copy verification", () -> assertEquals(original.getName(), result.getName()), () -> assertEquals(original.getValue(), result.getValue()), () -> assertEquals(original.getRawValue(), result.getRawValue()), () -> assertEquals(original.getConfigSourceName(), result.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition()), () -> assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler()), () -> assertEquals(original.getProfile(), result.getProfile()), () -> assertEquals(original.hasProblems(), result.hasProblems()));
        // original must stay unchanged (lineNumber stays at default -1)
        assertEquals(-1, original.getLineNumber(), "Original instance must keep its original line number");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withLineNumberCopiesProblemsAndClearsValueWhenProblemsExist() {
        // Build a ConfigValue that contains a validation problem.
        // The current SmallRye Config API provides a Problem constructor that
        // only accepts a message string.
        ConfigValue original = ConfigValue.builder().withName("bad.prop").withValue("oops").withConfigSourceName("src").withConfigSourceOrdinal(200).withConfigSourcePosition(2).withProblems(Collections.singletonList(new ConfigValidationException.Problem("invalid"))).build();
        ConfigValue result = original.withLineNumber(10);
        // line number is set
        assertEquals(10, result.getLineNumber());
        // problems are preserved
        assertTrue(result.hasProblems(), "Result should report having problems");
        List<ConfigValidationException.Problem> problems = result.getProblems();
        assertEquals(1, problems.size(), "Exactly one problem must be present");
        // Verify the problem's message (the only accessible detail)
        assertEquals("invalid", problems.get(0).getMessage(), "Problem message must be preserved");
        // because problems exist, the value must be cleared (null)
        assertNull(result.getValue(), "Value must be null when the ConfigValue has validation problems");
        // other metadata must be unchanged
        assertAll("metadata unchanged", () -> assertEquals(original.getName(), result.getName()), () -> assertEquals(original.getConfigSourceName(), result.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition()));
        // original stays unchanged (value is cleared by the ConfigValue implementation when problems are present)
        // The SmallRye Config implementation clears the value of a ConfigValue that carries problems,
        // therefore we expect the original value to be null as well.
        assertNull(original.getValue(), "Original instance must have its value cleared when it contains problems");
        assertEquals(-1, original.getLineNumber(), "Original instance must keep its original line number");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withLineNumberCreatesNewInstance() {
        ConfigValue original = ConfigValue.builder().withName("immutable.prop").withValue("val").withConfigSourceName("src").withConfigSourceOrdinal(50).withConfigSourcePosition(5).noProblems().build();
        ConfigValue result = original.withLineNumber(0);
        // Different object references
        assertNotSame(original, result, "withLineNumber must return a new ConfigValue instance");
        // All fields except lineNumber must be equal
        assertAll("field equality (except lineNumber)", () -> assertEquals(original.getName(), result.getName()), () -> assertEquals(original.getValue(), result.getValue()), () -> assertEquals(original.getRawValue(), result.getRawValue()), () -> assertEquals(original.getConfigSourceName(), result.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition()), () -> assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler()), () -> assertEquals(original.getProfile(), result.getProfile()), () -> assertEquals(original.hasProblems(), result.hasProblems()));
        // line number specific checks
        assertEquals(0, result.getLineNumber());
        assertEquals(-1, original.getLineNumber(), "Original instance must retain its default line number");
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] lineNumber={1}")
    @MethodSource("extremeValuesProvider")
    void withLineNumberAcceptsExtremeIntegers(ConfigValue original, int lineNumber) {
        ConfigValue result = original.withLineNumber(lineNumber);
        assertEquals(lineNumber, result.getLineNumber(), "Extreme line number should be stored correctly");
        // other fields unchanged – reuse the generic verification
        assertAll("field copy verification", () -> assertEquals(original.getName(), result.getName()), () -> assertEquals(original.getValue(), result.getValue()), () -> assertEquals(original.getRawValue(), result.getRawValue()), () -> assertEquals(original.getConfigSourceName(), result.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition()), () -> assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler()), () -> assertEquals(original.getProfile(), result.getProfile()), () -> assertEquals(original.hasProblems(), result.hasProblems()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void withLineNumberPreservesOptionalMetadata() {
        ConfigValue original = ConfigValue.builder().withName("full.prop").withValue("val").withRawValue("${val}").withProfile("dev").withExtendedExpressionHandler("handler").withConfigSourceName("src").withConfigSourceOrdinal(10).withConfigSourcePosition(3).noProblems().build();
        ConfigValue result = original.withLineNumber(7);
        // Verify line number
        assertEquals(7, result.getLineNumber());
        // Verify optional fields are unchanged
        assertEquals("${val}", result.getRawValue(), "Raw value must be preserved");
        assertEquals("dev", result.getProfile(), "Profile must be preserved");
        assertEquals("handler", result.getExtendedExpressionHandler(), "Extended expression handler must be preserved");
        // Verify the rest of the fields are also unchanged
        assertAll("remaining metadata unchanged", () -> assertEquals(original.getName(), result.getName()), () -> assertEquals(original.getValue(), result.getValue()), () -> assertEquals(original.getConfigSourceName(), result.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition()), () -> assertEquals(original.hasProblems(), result.hasProblems()));
        // Original must stay unchanged (lineNumber -1)
        assertEquals(-1, original.getLineNumber(), "Original instance must keep its original line number");
    }
}
