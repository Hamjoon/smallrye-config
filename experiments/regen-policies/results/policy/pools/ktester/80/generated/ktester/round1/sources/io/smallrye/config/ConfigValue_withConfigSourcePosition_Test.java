package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withConfigSourcePosition_Test {

    /**
     * Verify that {@code withConfigSourcePosition(int)} returns a new {@link ConfigValue}
     * instance whose {@code configSourcePosition} matches the supplied argument,
     * while preserving all other attributes of the original instance.
     */
    @Test
    void withConfigSourcePosition_shouldSetPositionAndPreserveOtherFields() {
        // given – a ConfigValue built with a known set of attributes
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("1234").withRawValue("1234").withConfigSourceName("TestSource").withConfigSourceOrdinal(100).withConfigSourcePosition(// initial position
        5).withLineNumber(10).noProblems().build();
        // when – we change the position using the method under test
        ConfigValue updated = original.withConfigSourcePosition(42);
        // then – the new instance reflects the new position
        assertEquals(42, updated.getConfigSourcePosition(), "The config source position should be updated to the supplied value");
        // and – all other fields remain identical to the original
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getSourceName(), updated.getSourceName());
        assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals(original.getLineNumber(), updated.getLineNumber());
        assertEquals(original.getProfile(), updated.getProfile());
        assertEquals(original.getProblems(), updated.getProblems());
        // and – the original instance has not been mutated
        assertEquals(5, original.getConfigSourcePosition(), "The original ConfigValue must remain unchanged (immutability)");
    }

    /**
     * Ensure that calling {@code withConfigSourcePosition} on a {@link ConfigValue}
     * that was created without an explicit position (default is 0) still yields a
     * correctly populated instance.
     */
    @Test
    void withConfigSourcePosition_onDefaultPosition() {
        // given – a ConfigValue built without specifying a position (defaults to 0)
        ConfigValue original = ConfigValue.builder().withName("another.prop").withValue("value").build();
        assertEquals(0, original.getConfigSourcePosition(), "Default config source position should be 0 when not set explicitly");
        // when – we set a new position
        ConfigValue updated = original.withConfigSourcePosition(7);
        // then – the new position is reflected
        assertEquals(7, updated.getConfigSourcePosition());
        // and – other data stays the same
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
    }

    /* --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] set position = {0}")
    @CsvSource({ "5", "0", "-1", // Integer.MAX_VALUE
    "2147483647" })
    void testWithConfigSourcePositionUpdatesPosition(int newPosition) {
        // given – a ConfigValue with a known initial position (2)
        ConfigValue original = ConfigValue.builder().withName("sample.prop").withValue("val").withRawValue("val").withProfile("dev").withConfigSourceName("TestSource").withConfigSourceOrdinal(100).withConfigSourcePosition(2).withLineNumber(42).noProblems().build();
        // when – we change the position
        ConfigValue updated = original.withConfigSourcePosition(newPosition);
        // then – the new instance reports the supplied position
        assertEquals(newPosition, updated.getConfigSourcePosition(), "Config source position should be updated to the supplied value");
        // and – all other attributes remain unchanged
        assertAll("other fields unchanged", () -> assertEquals(original.getName(), updated.getName()), () -> assertEquals(original.getValue(), updated.getValue()), () -> assertEquals(original.getRawValue(), updated.getRawValue()), () -> assertEquals(original.getProfile(), updated.getProfile()), () -> assertEquals(original.getSourceName(), updated.getSourceName()), () -> assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal()), () -> assertEquals(original.getLineNumber(), updated.getLineNumber()), () -> assertEquals(original.getProblems(), updated.getProblems()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testWithConfigSourcePositionImmutability() {
        // given – original with position 2
        ConfigValue original = ConfigValue.builder().withName("immutable.prop").withValue("v").withConfigSourcePosition(2).build();
        // when – call with a different position
        ConfigValue updated = original.withConfigSourcePosition(10);
        // then – original still reports 2
        assertEquals(2, original.getConfigSourcePosition(), "Original ConfigValue must remain unchanged (immutability)");
        // and – updated reports 10
        assertEquals(10, updated.getConfigSourcePosition(), "Updated ConfigValue should reflect the new position");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testWithConfigSourcePositionPreservesOtherFields() {
        // given – a fully populated ConfigValue
        ConfigValue original = ConfigValue.builder().withName("full.prop").withValue("123").withRawValue("123").withProfile("prod").withConfigSourceName("SourceA").withConfigSourceOrdinal(200).withConfigSourcePosition(3).withLineNumber(7).noProblems().build();
        // when – change only the position
        ConfigValue updated = original.withConfigSourcePosition(7);
        // then – only the position differs
        assertEquals(7, updated.getConfigSourcePosition(), "New position should be the supplied value");
        assertAll("all other fields must be identical", () -> assertEquals(original.getName(), updated.getName()), () -> assertEquals(original.getValue(), updated.getValue()), () -> assertEquals(original.getRawValue(), updated.getRawValue()), () -> assertEquals(original.getProfile(), updated.getProfile()), () -> assertEquals(original.getSourceName(), updated.getSourceName()), () -> assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal()), () -> assertEquals(original.getLineNumber(), updated.getLineNumber()), () -> assertEquals(original.getProblems(), updated.getProblems()));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testWithConfigSourcePositionHandlesProblems(@Mock ConfigValidationException.Problem mockProblem) {
        // given – a ConfigValue that already contains a problem; builder will nullify the value
        List<ConfigValidationException.Problem> problems = Collections.singletonList(mockProblem);
        ConfigValue original = ConfigValue.builder().withName("problem.prop").withValue("shouldBeNull").withProblems(// adds problem, triggers nullification on build()
        problems).build();
        // sanity check – builder logic nullifies the value when problems are present
        assertNull(original.getValue(), "When problems are present the value must be null according to builder contract");
        // when – we call withConfigSourcePosition
        ConfigValue updated = original.withConfigSourcePosition(3);
        // then – the problem list is retained
        assertEquals(problems, updated.getProblems(), "Problem list must be preserved in the new instance");
        // and – the value remains null (builder does not re‑introduce a value)
        assertNull(updated.getValue(), "Value should stay null when problems are present");
        // and – the position is updated
        assertEquals(3, updated.getConfigSourcePosition(), "Config source position should be updated even when problems exist");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void testWithConfigSourcePositionChaining() {
        // given – an initial ConfigValue
        ConfigValue base = ConfigValue.builder().withName("chain.prop").withValue("val").withConfigSourceName("Src").withConfigSourceOrdinal(10).withConfigSourcePosition(2).noProblems().build();
        // when – we chain two calls
        ConfigValue afterFirst = base.withConfigSourcePosition(2);
        ConfigValue afterSecond = afterFirst.withConfigSourcePosition(4);
        // then – the final instance reflects the last supplied position
        assertEquals(4, afterSecond.getConfigSourcePosition(), "The latest withConfigSourcePosition call should determine the final position");
        // and – all other fields are identical to the original base instance
        assertAll("fields unchanged after chaining", () -> assertEquals(base.getName(), afterSecond.getName()), () -> assertEquals(base.getValue(), afterSecond.getValue()), () -> assertEquals(base.getRawValue(), afterSecond.getRawValue()), () -> assertEquals(base.getProfile(), afterSecond.getProfile()), () -> assertEquals(base.getSourceName(), afterSecond.getSourceName()), () -> assertEquals(base.getSourceOrdinal(), afterSecond.getSourceOrdinal()), () -> assertEquals(base.getLineNumber(), afterSecond.getLineNumber()), () -> assertEquals(base.getProblems(), afterSecond.getProblems()));
    }
}