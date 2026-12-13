package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withLineNumber_Test {

    /**
     * Creates a baseline {@link ConfigValue} with a rich set of attributes.
     * The caller can decide whether to attach a list of problems or to use an empty list.
     */
    private ConfigValue createBaselineConfigValue(List<ConfigValidationException.Problem> problems) {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop").withValue("someValue").withRawValue("rawValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withConfigSourcePosition(2);
        if (problems != null) {
            builder.withProblems(problems);
        } else {
            builder.noProblems();
        }
        return builder.build();
    }

    private static Stream<Arguments> provideLineNumbersForBasicAndBoundary() {
        return Stream.of(// basic values
        Arguments.of(0), Arguments.of(42), Arguments.of(-5), // boundary values
        Arguments.of(Integer.MAX_VALUE), Arguments.of(Integer.MIN_VALUE));
    }

    @Test
    void withLineNumberCreatesNewInstanceAndPreservesOtherProperties() {
        // given – a ConfigValue without a line number
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("someValue").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withConfigSourcePosition(2).build();
        // when – we add a line number
        ConfigValue withLine = original.withLineNumber(42);
        // then – a new instance is returned
        assertNotSame(original, withLine, "withLineNumber should return a new ConfigValue instance");
        // the line number is set on the new instance
        assertEquals(42, withLine.getLineNumber());
        // other fields are unchanged
        assertEquals(original.getName(), withLine.getName());
        assertEquals(original.getValue(), withLine.getValue());
        assertEquals(original.getRawValue(), withLine.getRawValue());
        assertEquals(original.getConfigSourceName(), withLine.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), withLine.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), withLine.getConfigSourcePosition());
        // the original instance still has the default line number (-1)
        assertEquals(-1, original.getLineNumber());
    }

    @Test
    void withLineNumberDoesNotInfluenceEquality() {
        // given – two ConfigValue objects that differ only by line number
        ConfigValue cv1 = ConfigValue.builder().withName("my.prop").withLineNumber(1).build();
        ConfigValue cv2 = ConfigValue.builder().withName("my.prop").withLineNumber(99).build();
        // then – they are considered equal (lineNumber is ignored in equals)
        assertEquals(cv1, cv2);
    }

    @Test
    void builderLineNumberIsPreservedInBuiltInstance() {
        // given – a builder with an explicit line number
        ConfigValue built = ConfigValue.builder().withName("my.prop").withLineNumber(7).build();
        // then – the built ConfigValue reports that line number
        assertEquals(7, built.getLineNumber());
    }

    @ParameterizedTest(name = "[{index}] lineNumber={0}")
    @MethodSource("provideLineNumbersForBasicAndBoundary")
    void withLineNumberPreservesAllOtherProperties(int lineNumber) {
        // given – a fully‑populated ConfigValue (no problems)
        ConfigValue original = createBaselineConfigValue(null);
        // when – we set a new line number
        ConfigValue result = original.withLineNumber(lineNumber);
        // then – a brand‑new instance is returned
        assertNotSame(original, result, "withLineNumber should return a new ConfigValue instance");
        // the line number is the one we supplied
        assertEquals(lineNumber, result.getLineNumber(), "Resulting ConfigValue must expose the supplied line number");
        // all other attributes must be identical to the source instance
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getRawValue(), result.getRawValue());
        assertEquals(original.getProfile(), result.getProfile());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getProblems(), result.getProblems());
        // the original instance stays untouched (default line number = -1)
        assertEquals(-1, original.getLineNumber(), "Original ConfigValue must keep its original line number");
    }

    @Test
    void withLineNumberDoesNotMutateOriginal() {
        // given – a ConfigValue with the default line number (-1)
        ConfigValue original = ConfigValue.builder().withName("immutable.prop").build();
        // when – we request a new instance with a different line number
        ConfigValue modified = original.withLineNumber(123);
        // then – the original is unchanged and a new object is returned
        assertNotSame(original, modified);
        assertEquals(-1, original.getLineNumber(), "Original instance must retain its original line number");
        assertEquals(123, modified.getLineNumber(), "New instance must expose the supplied line number");
    }

    @Test
    void withLineNumberKeepsProblemsUnchanged(@Mock ConfigValidationException.Problem problem1, @Mock ConfigValidationException.Problem problem2) {
        // given – a ConfigValue that already carries two validation problems
        List<ConfigValidationException.Problem> problems = new ArrayList<>(Arrays.asList(problem1, problem2));
        ConfigValue original = ConfigValue.builder().withName("prop.with.problems").withProblems(problems).build();
        // when – we add a line number
        ConfigValue result = original.withLineNumber(77);
        // then – the problem list is preserved (size and content)
        assertEquals(problems.size(), result.getProblems().size(), "Problem list size must be preserved");
        assertTrue(result.getProblems().containsAll(problems), "All original problems must be present in the new ConfigValue");
        assertEquals(77, result.getLineNumber(), "Line number on the new instance must be the supplied value");
    }

    @Test
    void withLineNumberKeepsEmptyProblemsList() {
        // given – a ConfigValue without any problems
        ConfigValue original = ConfigValue.builder().withName("prop.no.problems").noProblems().build();
        // when – we set a line number
        ConfigValue result = original.withLineNumber(10);
        // then – the problems list stays empty (never null)
        assertNotNull(result.getProblems(), "Problems list should never be null");
        assertTrue(result.getProblems().isEmpty(), "Problems list should remain empty");
        assertEquals(10, result.getLineNumber(), "Line number must be set correctly");
    }
}