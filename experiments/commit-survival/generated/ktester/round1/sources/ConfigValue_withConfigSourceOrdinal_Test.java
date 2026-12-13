package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withConfigSourceOrdinal_Test {

    private ConfigValue original;

    @BeforeEach
    void setupBeforeEach() {
        // Build a baseline ConfigValue that will be used in each test
        original = ConfigValue.builder().withName("test.prop").withValue("originalValue").withRawValue("originalValue").withConfigSourceName("originalSource").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(42).noProblems().build();
    }

    private static Stream<Arguments> provideBasicOrdinals() {
        return Stream.of(Arguments.of(0, "originalValue"), Arguments.of(-1, "originalValue"), Arguments.of(Integer.MAX_VALUE, "originalValue"));
    }

    @Test
    void withConfigSourceOrdinal_ShouldReturnNewInstanceWithUpdatedOrdinal() {
        // GIVEN – original ConfigValue is prepared in @BeforeEach
        // WHEN – we create a new ConfigValue with a different ordinal
        ConfigValue updated = original.withConfigSourceOrdinal(200);
        // THEN – the new instance reflects the new ordinal
        assertEquals(200, updated.getSourceOrdinal(), "The source ordinal of the updated ConfigValue should be the one supplied to withConfigSourceOrdinal");
        // and all other properties stay the same
        assertEquals(original.getName(), updated.getName(), "Name should be unchanged");
        assertEquals(original.getValue(), updated.getValue(), "Value should be unchanged");
        assertEquals(original.getRawValue(), updated.getRawValue(), "Raw value should be unchanged");
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName(), "Config source name should be unchanged");
        assertEquals(original.getConfigSourcePosition(), updated.getConfigSourcePosition(), "Config source position should be unchanged");
        assertEquals(original.getLineNumber(), updated.getLineNumber(), "Line number should be unchanged");
        assertEquals(original.getExtendedExpressionHandler(), updated.getExtendedExpressionHandler(), "Extended expression handler should be unchanged");
    }

    @Test
    void withConfigSourceOrdinal_ShouldNotMutateOriginalInstance() {
        // GIVEN – original ConfigValue is prepared in @BeforeEach
        int originalOrdinal = original.getSourceOrdinal();
        // WHEN – we call the method
        ConfigValue updated = original.withConfigSourceOrdinal(999);
        // THEN – the original instance must retain its original ordinal
        assertEquals(originalOrdinal, original.getSourceOrdinal(), "Original ConfigValue must remain unchanged after withConfigSourceOrdinal");
        // Also verify that the returned instance is not the same reference
        assertNotSame(original, updated, "withConfigSourceOrdinal should return a new ConfigValue instance");
    }

    @ParameterizedTest(name = "[{index}] ordinal={0}")
    @MethodSource("provideBasicOrdinals")
    void withConfigSourceOrdinal_BasicOrdinals(int newOrdinal, String expectedValue) {
        // GIVEN a ConfigValue without problems (baseline)
        // WHEN we change the ordinal
        ConfigValue updated = original.withConfigSourceOrdinal(newOrdinal);
        // THEN the ordinal is updated and everything else stays the same
        assertEquals(newOrdinal, updated.getSourceOrdinal(), "Source ordinal should be updated to the supplied value");
        assertEquals(expectedValue, updated.getValue(), "Value must stay unchanged");
        assertEquals(original.getName(), updated.getName(), "Name must stay unchanged");
        assertEquals(original.getRawValue(), updated.getRawValue(), "Raw value must stay unchanged");
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName(), "Config source name must stay unchanged");
        assertEquals(original.getConfigSourcePosition(), updated.getConfigSourcePosition(), "Config source position must stay unchanged");
        assertEquals(original.getLineNumber(), updated.getLineNumber(), "Line number must stay unchanged");
        assertEquals(original.getExtendedExpressionHandler(), updated.getExtendedExpressionHandler(), "Extended expression handler must stay unchanged");
        // Original instance must remain unchanged (immutability)
        assertEquals(100, original.getSourceOrdinal(), "Original instance must retain its original ordinal");
    }

    @Test
    void withConfigSourceOrdinal_EmptyProblemsListIsTreatedLikeNull() {
        ConfigValue cv = ConfigValue.builder().withName("empty.problems").withValue("some").withRawValue("some").// explicit empty list
        noProblems().withConfigSourceOrdinal(50).build();
        ConfigValue updated = cv.withConfigSourceOrdinal(200);
        assertEquals(200, updated.getSourceOrdinal(), "Ordinal must be updated");
        assertEquals("some", updated.getValue(), "Value must be preserved");
        assertTrue(updated.getProblems().isEmpty(), "Problems list should stay empty");
    }

    @Test
    void withConfigSourceOrdinal_WithOneProblem_ValueBecomesNull() {
        ConfigValidationException.Problem p = Mockito.mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> list = new ArrayList<>();
        list.add(p);
        ConfigValue cv = ConfigValue.builder().withName("problem.one").withValue("willBeNull").withRawValue("willBeNull").withProblems(// builder will detect non‑empty list
        list).withConfigSourceOrdinal(300).build();
        // value must be null because problems are present
        assertNull(cv.getValue(), "Value must be null when problems are attached");
        assertEquals(1, cv.getProblems().size(), "Exactly one problem must be present");
        ConfigValue updated = cv.withConfigSourceOrdinal(300);
        assertEquals(300, updated.getSourceOrdinal(), "Ordinal must be preserved");
        assertNull(updated.getValue(), "Value must stay null after ordinal change");
        assertEquals(1, updated.getProblems().size(), "Problems count must stay the same");
    }

    @Test
    void withConfigSourceOrdinal_WithTwoProblems_ValueBecomesNullAndProblemsPreserved() {
        ConfigValidationException.Problem p1 = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValidationException.Problem p2 = Mockito.mock(ConfigValidationException.Problem.class);
        ConfigValue cv = ConfigValue.builder().withName("problem.two").withValue("ignored").withRawValue("ignored").addProblem(p1).addProblem(p2).withConfigSourceOrdinal(400).build();
        assertNull(cv.getValue(), "Value must be null when problems exist");
        assertEquals(2, cv.getProblems().size(), "Two problems must be attached");
        ConfigValue updated = cv.withConfigSourceOrdinal(400);
        assertEquals(400, updated.getSourceOrdinal(), "Ordinal must be preserved");
        assertNull(updated.getValue(), "Value stays null");
        assertEquals(2, updated.getProblems().size(), "Problems list must be preserved");
    }

    @Test
    void withConfigSourceOrdinal_ImmutabilityDifferentOriginalOrdinal() {
        ConfigValue base = ConfigValue.builder().withName("immutable.test").withValue("val").withRawValue("val").withConfigSourceOrdinal(10).build();
        ConfigValue updated = base.withConfigSourceOrdinal(500);
        assertEquals(500, updated.getSourceOrdinal(), "Updated instance must have new ordinal");
        assertEquals(10, base.getSourceOrdinal(), "Original instance must keep its original ordinal");
        assertNotSame(base, updated, "Method must return a new instance");
    }

    @Test
    void withConfigSourceOrdinal_PreserveAllAttributes() {
        ConfigValue cv = ConfigValue.builder().withName("my.prop").withValue("someValue").withRawValue("raw").withProfile("dev").withConfigSourceName("mySource").// initial ordinal, will be overridden
        withConfigSourceOrdinal(1).withConfigSourcePosition(5).withLineNumber(42).withExtendedExpressionHandler("handler").noProblems().build();
        ConfigValue updated = cv.withConfigSourceOrdinal(123);
        assertEquals(123, updated.getSourceOrdinal(), "Ordinal must be updated");
        assertEquals("my.prop", updated.getName(), "Name must be preserved");
        assertEquals("someValue", updated.getValue(), "Value must be preserved");
        assertEquals("raw", updated.getRawValue(), "Raw value must be preserved");
        assertEquals("dev", updated.getProfile(), "Profile must be preserved");
        assertEquals("mySource", updated.getConfigSourceName(), "Config source name must be preserved");
        assertEquals(5, updated.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(42, updated.getLineNumber(), "Line number must be preserved");
        assertEquals("handler", updated.getExtendedExpressionHandler(), "Extended expression handler must be preserved");
        assertTrue(updated.getProblems().isEmpty(), "Problems list must stay empty");
    }

    @Test
    void withConfigSourceOrdinal_SameOrdinalReturnsNewInstance() {
        ConfigValue base = ConfigValue.builder().withName("same.ordinal").withValue("sameValue").withRawValue("sameValue").withConfigSourceOrdinal(77).noProblems().build();
        ConfigValue updated = base.withConfigSourceOrdinal(77);
        assertEquals(77, updated.getSourceOrdinal(), "Ordinal stays the same");
        assertEquals(base.getValue(), updated.getValue(), "Value stays the same");
        assertEquals(base.getName(), updated.getName(), "Name stays the same");
        assertEquals(base.getConfigSourceName(), updated.getConfigSourceName(), "Source name stays the same");
        assertEquals(base.getConfigSourcePosition(), updated.getConfigSourcePosition(), "Position stays the same");
        assertEquals(base.getLineNumber(), updated.getLineNumber(), "Line number stays the same");
        assertEquals(base.getExtendedExpressionHandler(), updated.getExtendedExpressionHandler(), "Extended handler stays the same");
        assertNotSame(base, updated, "A new instance must be returned even when the ordinal does not change");
        // original must stay unchanged
        assertEquals(77, base.getSourceOrdinal(), "Original instance must retain its ordinal");
    }

    @Test
    void withConfigSourceOrdinal_LineNumberAndPositionPreserved() {
        ConfigValue cv = ConfigValue.builder().withName("pos.test").withValue("posValue").withRawValue("posValue").withConfigSourceOrdinal(10).withConfigSourcePosition(3).withLineNumber(10).noProblems().build();
        ConfigValue updated = cv.withConfigSourceOrdinal(88);
        assertEquals(88, updated.getSourceOrdinal(), "Ordinal must be updated");
        assertEquals(3, updated.getConfigSourcePosition(), "Config source position must be preserved");
        assertEquals(10, updated.getLineNumber(), "Line number must be preserved");
        assertEquals("posValue", updated.getValue(), "Value must be preserved");
    }
}