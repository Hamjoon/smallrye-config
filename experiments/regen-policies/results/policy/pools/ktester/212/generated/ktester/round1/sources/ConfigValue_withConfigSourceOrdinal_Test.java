package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import java.util.List;
import static org.mockito.Mockito.*;

class ConfigValue_withConfigSourceOrdinal_Test {

    /**
     * Verify that {@code withConfigSourceOrdinal(int)} returns a new {@link ConfigValue}
     * instance whose {@code getSourceOrdinal()} reflects the supplied value while all
     * other metadata stays unchanged.
     */
    @Test
    void withConfigSourceOrdinalChangesOnlyOrdinal() {
        // given – a ConfigValue built with a known set of attributes
        final ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("1234").withRawValue("1234").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withConfigSourcePosition(5).withLineNumber(42).noProblems().build();
        // when – we create a clone with a different ordinal
        final ConfigValue cloned = original.withConfigSourceOrdinal(200);
        // then – the cloned instance must have the new ordinal
        assertEquals(200, cloned.getSourceOrdinal(), "The source ordinal should be the value supplied to withConfigSourceOrdinal");
        // and – all other attributes must be identical to the original
        assertEquals(original.getName(), cloned.getName(), "Name must be unchanged");
        assertEquals(original.getValue(), cloned.getValue(), "Value must be unchanged");
        assertEquals(original.getRawValue(), cloned.getRawValue(), "Raw value must be unchanged");
        assertEquals(original.getProfile(), cloned.getProfile(), "Profile must be unchanged");
        assertEquals(original.getSourceName(), cloned.getSourceName(), "Source name must be unchanged");
        assertEquals(original.getConfigSourcePosition(), cloned.getConfigSourcePosition(), "Source position must be unchanged");
        assertEquals(original.getLineNumber(), cloned.getLineNumber(), "Line number must be unchanged");
        assertEquals(original.getProblems(), cloned.getProblems(), "Problems list must be unchanged");
        // and – the method must return a *new* instance (reference inequality)
        assertNotSame(original, cloned, "withConfigSourceOrdinal should return a new ConfigValue instance");
    }

    /**
     * Verify that calling {@code withConfigSourceOrdinal} with the same ordinal as the
     * current one still returns a new instance but does not alter any other data.
     */
    @Test
    void withConfigSourceOrdinalSameValueKeepsDataIntact() {
        // given
        final ConfigValue original = ConfigValue.builder().withName("another.prop").withValue("value").withConfigSourceOrdinal(300).build();
        // when
        final ConfigValue cloned = original.withConfigSourceOrdinal(300);
        // then
        assertEquals(300, cloned.getSourceOrdinal(), "Ordinal should stay the same when the same value is supplied");
        assertEquals(original.getName(), cloned.getName());
        assertEquals(original.getValue(), cloned.getValue());
        assertEquals(original.getRawValue(), cloned.getRawValue());
        assertEquals(original.getSourceName(), cloned.getSourceName());
        assertEquals(original.getConfigSourcePosition(), cloned.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), cloned.getLineNumber());
        assertEquals(original.getProblems(), cloned.getProblems());
        assertNotSame(original, cloned, "Even when the ordinal is unchanged a new instance must be returned");
    }

    /**
     * Parameterised test covering typical, negative and extreme integer values for the ordinal.
     *
     * <p>All fields except {@code getSourceOrdinal()} must stay identical to the original instance.
     */
    @ParameterizedTest(name = "[{index}] update ordinal to {0}")
    @CsvSource({ // typical case
    // negative value
    "200", // Integer.MAX_VALUE
    "-10", // Integer.MIN_VALUE
    "2147483647", "-2147483648" })
    void withConfigSourceOrdinalVariousValues(int newOrdinal) {
        // given – a baseline ConfigValue
        final ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(// original ordinal
        100).withConfigSourcePosition(5).withLineNumber(42).noProblems().build();
        // when – we request a new ordinal
        final ConfigValue updated = original.withConfigSourceOrdinal(newOrdinal);
        // then – ordinal is updated
        assertEquals(newOrdinal, updated.getSourceOrdinal(), "Updated ConfigValue should expose the supplied ordinal");
        // and – everything else stays the same
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getProfile(), updated.getProfile());
        assertEquals(original.getSourceName(), updated.getSourceName());
        assertEquals(original.getConfigSourcePosition(), updated.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), updated.getLineNumber());
        assertEquals(original.getProblems(), updated.getProblems());
        // and – original instance is unchanged
        assertEquals(100, original.getSourceOrdinal(), "Original ConfigValue must retain its original ordinal");
        assertNotSame(original, updated, "Method must return a new ConfigValue instance");
    }

    /**
     * Verify that when the original {@code ConfigValue} contains validation problems,
     * the new instance keeps those problems and therefore has a {@code null} value.
     */
    @Test
    void withConfigSourceOrdinalPreservesProblemsAndNullifiesValue() {
        // given – a mock Problem and a ConfigValue that contains it
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        final ConfigValue original = ConfigValue.builder().withName("prop.with.problem").withValue(// will be cleared because of problems
        "shouldBeNull").withConfigSourceOrdinal(100).addProblem(// adds a problem, causing value to become null on build
        problem).build();
        // sanity check – the builder clears the value when problems are present
        assertNull(original.getValue(), "Builder should set value to null when problems are present");
        // when – we change the ordinal
        final ConfigValue updated = original.withConfigSourceOrdinal(300);
        // then – ordinal is updated
        assertEquals(300, updated.getSourceOrdinal());
        // and – the problems list is preserved
        List<ConfigValidationException.Problem> problems = updated.getProblems();
        assertNotNull(problems, "Problems list must not be null");
        assertEquals(1, problems.size(), "Exactly one problem should be present");
        assertSame(problem, problems.get(0), "The original problem instance must be retained");
        // and – value remains null because problems exist
        assertNull(updated.getValue(), "Value must stay null when the ConfigValue carries validation problems");
        // original remains unchanged
        assertEquals(100, original.getSourceOrdinal(), "Original ConfigValue must keep its original ordinal");
        assertNotSame(original, updated, "A new ConfigValue instance must be returned");
    }

    /**
     * Verify that when the original {@code ConfigValue} has an empty problems list
     * (created via {@code noProblems()}), calling {@code withConfigSourceOrdinal}
     * does **not** nullify the value.
     */
    @Test
    void withConfigSourceOrdinalKeepsValueWhenNoProblems() {
        // given – a ConfigValue without problems
        final ConfigValue original = ConfigValue.builder().withName("prop.no.problems").withValue("123").withRawValue("123").withConfigSourceOrdinal(100).noProblems().build();
        // sanity check – problems list is empty, value is present
        assertTrue(original.getProblems().isEmpty(), "Problems list should be empty");
        assertEquals("123", original.getValue());
        // when – we change the ordinal
        final ConfigValue updated = original.withConfigSourceOrdinal(400);
        // then – ordinal is updated and value stays intact
        assertEquals(400, updated.getSourceOrdinal());
        assertEquals("123", updated.getValue(), "Value must remain unchanged when there are no validation problems");
        assertTrue(updated.getProblems().isEmpty(), "Problems list must still be empty after the update");
        // original unchanged
        assertEquals(100, original.getSourceOrdinal());
        assertNotSame(original, updated);
    }

    /**
     * Additional immutability check: ensure that after calling
     * {@code withConfigSourceOrdinal} the original instance's ordinal does not change.
     */
    @Test
    void withConfigSourceOrdinalDoesNotMutateOriginal() {
        // given
        final ConfigValue original = ConfigValue.builder().withName("immutable.prop").withValue("value").withConfigSourceOrdinal(100).build();
        // when
        final ConfigValue updated = original.withConfigSourceOrdinal(555);
        // then
        assertEquals(100, original.getSourceOrdinal(), "Original ConfigValue must retain its original ordinal after the operation");
        assertEquals(555, updated.getSourceOrdinal(), "Updated ConfigValue should expose the newly supplied ordinal");
        assertNotSame(original, updated, "A new instance must be created");
    }
}
