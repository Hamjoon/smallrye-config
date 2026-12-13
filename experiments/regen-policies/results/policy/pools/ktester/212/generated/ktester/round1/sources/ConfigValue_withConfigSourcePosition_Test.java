package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class ConfigValue_withConfigSourcePosition_Test {

    private static Stream<Arguments> provideWithoutProblems() {
        ConfigValue original1 = ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withConfigSourceName("sourceA").withConfigSourceOrdinal(100).withConfigSourcePosition(5).noProblems().build();
        ConfigValue expected1 = ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withConfigSourceName("sourceA").withConfigSourceOrdinal(100).withConfigSourcePosition(10).noProblems().build();
        ConfigValue original2 = ConfigValue.builder().withName("my.prop").withValue("abc").withRawValue("abc").withConfigSourceName("sourceB").withConfigSourceOrdinal(200).withConfigSourcePosition(0).noProblems().build();
        ConfigValue expected2 = ConfigValue.builder().withName("my.prop").withValue("abc").withRawValue("abc").withConfigSourceName("sourceB").withConfigSourceOrdinal(200).withConfigSourcePosition(// unchanged
        0).noProblems().build();
        return Stream.of(Arguments.of("Update position from 5 to 10 without problems", original1, 10, expected1), Arguments.of("Update position from 0 to 0 (no change) without problems", original2, 0, expected2));
    }

    private static Stream<Arguments> provideEdgeValues() {
        ConfigValue maxOriginal = ConfigValue.builder().withName("edge.prop").withValue("val").withRawValue("val").withConfigSourceName("src").withConfigSourceOrdinal(1).withConfigSourcePosition(Integer.MAX_VALUE).noProblems().build();
        ConfigValue maxExpected = ConfigValue.builder().withName("edge.prop").withValue("val").withRawValue("val").withConfigSourceName("src").withConfigSourceOrdinal(1).withConfigSourcePosition(-1).noProblems().build();
        ConfigValue minOriginal = ConfigValue.builder().withName("edge.prop").withValue("val").withRawValue("val").withConfigSourceName("src").withConfigSourceOrdinal(1).withConfigSourcePosition(Integer.MIN_VALUE).noProblems().build();
        ConfigValue minExpected = ConfigValue.builder().withName("edge.prop").withValue("val").withRawValue("val").withConfigSourceName("src").withConfigSourceOrdinal(1).withConfigSourcePosition(0).noProblems().build();
        return Stream.of(Arguments.of("Negative position from Integer.MAX_VALUE", maxOriginal, -1, maxExpected), Arguments.of("Zero position from Integer.MIN_VALUE", minOriginal, 0, minExpected));
    }

    @Test
    void withConfigSourcePositionShouldUpdatePositionOnly() {
        // given – a fully populated ConfigValue instance
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("rawValue").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(100).withConfigSourcePosition(5).withLineNumber(42).noProblems().build();
        // when – we change the config source position
        ConfigValue updated = original.withConfigSourcePosition(20);
        // then – only the position is changed, everything else stays the same
        assertEquals(20, updated.getConfigSourcePosition(), "The config source position should be updated to the supplied value");
        assertEquals(original.getName(), updated.getName(), "Name must stay unchanged");
        assertEquals(original.getValue(), updated.getValue(), "Value must stay unchanged");
        assertEquals(original.getRawValue(), updated.getRawValue(), "Raw value must stay unchanged");
        assertEquals(original.getProfile(), updated.getProfile(), "Profile must stay unchanged");
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName(), "Config source name must stay unchanged");
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal(), "Config source ordinal must stay unchanged");
        assertEquals(original.getLineNumber(), updated.getLineNumber(), "Line number must stay unchanged");
        assertEquals(original.getProblems(), updated.getProblems(), "Problems list must stay unchanged");
        // original instance must retain its original position
        assertEquals(5, original.getConfigSourcePosition(), "Original instance must not be mutated");
    }

    @Test
    void withConfigSourcePositionAcceptsZeroAndNegativeValues() {
        ConfigValue base = ConfigValue.builder().withName("test.prop").withConfigSourcePosition(1).build();
        ConfigValue zeroPos = base.withConfigSourcePosition(0);
        assertEquals(0, zeroPos.getConfigSourcePosition(), "Zero is a valid position and should be stored");
        ConfigValue negativePos = base.withConfigSourcePosition(-10);
        assertEquals(-10, negativePos.getConfigSourcePosition(), "Negative positions are allowed by the API and should be stored");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideWithoutProblems")
    void updatePositionWithoutProblems(String description, ConfigValue original, int newPos, ConfigValue expected) {
        ConfigValue result = original.withConfigSourcePosition(newPos);
        // verify all fields against the expected instance
        assertEquals(expected.getConfigSourcePosition(), result.getConfigSourcePosition(), "Config source position should be updated");
        assertEquals(expected.getName(), result.getName(), "Name must stay unchanged");
        assertEquals(expected.getValue(), result.getValue(), "Value must stay unchanged");
        assertEquals(expected.getRawValue(), result.getRawValue(), "Raw value must stay unchanged");
        assertEquals(expected.getProfile(), result.getProfile(), "Profile must stay unchanged");
        assertEquals(expected.getConfigSourceName(), result.getConfigSourceName(), "Config source name must stay unchanged");
        assertEquals(expected.getConfigSourceOrdinal(), result.getConfigSourceOrdinal(), "Config source ordinal must stay unchanged");
        assertEquals(expected.getLineNumber(), result.getLineNumber(), "Line number must stay unchanged");
        assertEquals(expected.getProblems(), result.getProblems(), "Problems list must stay unchanged");
        // original instance must remain untouched
        assertNotSame(result, original, "A new ConfigValue instance must be created");
        // The original position is whatever it was set to in the test data
        // (we do not enforce a constant value here)
    }

    @Test
    void updatePositionWithExistingProblems() {
        // original contains a validation problem; builder will nullify the value
        List<ConfigValidationException.Problem> problems = Collections.singletonList(new ConfigValidationException.Problem("msg"));
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("bad").withRawValue("bad").withConfigSourceName("sourceC").withConfigSourceOrdinal(300).withConfigSourcePosition(2).withProblems(problems).build();
        ConfigValue updated = original.withConfigSourcePosition(7);
        // because problems are present, value must be null after build()
        assertNull(updated.getValue(), "Value should be null when problems are present");
        assertEquals("bad", updated.getRawValue(), "Raw value must stay unchanged");
        assertEquals(7, updated.getConfigSourcePosition(), "Position must be updated");
        assertEquals(problems, updated.getProblems(), "Problems list should be preserved");
        assertEquals(original.getName(), updated.getName(), "Name must stay unchanged");
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName(), "Config source name must stay unchanged");
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal(), "Config source ordinal must stay unchanged");
        // original must stay unchanged
        assertEquals(2, original.getConfigSourcePosition(), "Original position must remain 2");
        assertEquals("bad", original.getValue(), "Original value must remain unchanged");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideEdgeValues")
    void edgeValuesForConfigSourcePosition(String description, ConfigValue original, int newPos, ConfigValue expected) {
        ConfigValue result = original.withConfigSourcePosition(newPos);
        assertEquals(expected.getConfigSourcePosition(), result.getConfigSourcePosition(), "Edge position should be updated correctly");
        assertEquals(expected.getName(), result.getName(), "Name unchanged");
        assertEquals(expected.getValue(), result.getValue(), "Value unchanged");
        assertEquals(expected.getRawValue(), result.getRawValue(), "Raw value unchanged");
        assertEquals(expected.getConfigSourceName(), result.getConfigSourceName(), "Config source name unchanged");
        assertEquals(expected.getConfigSourceOrdinal(), result.getConfigSourceOrdinal(), "Config source ordinal unchanged");
        assertEquals(expected.getProblems(), result.getProblems(), "Problems unchanged");
        // original immutability check
        assertNotSame(result, original, "Result must be a new instance");
    }

    @Test
    void preserveProfileAndLineNumber() {
        ConfigValue original = ConfigValue.builder().withName("%dev.my.prop").withValue("42").withRawValue("42").withProfile("dev").withConfigSourceName("sourceX").withConfigSourceOrdinal(150).withConfigSourcePosition(3).withLineNumber(77).noProblems().build();
        ConfigValue updated = original.withConfigSourcePosition(8);
        assertEquals(8, updated.getConfigSourcePosition(), "Position must be updated");
        assertEquals("dev", updated.getProfile(), "Profile must be preserved");
        assertEquals(77, updated.getLineNumber(), "Line number must be preserved");
        assertEquals(original.getName(), updated.getName(), "Name unchanged");
        assertEquals(original.getValue(), updated.getValue(), "Value unchanged");
        assertEquals(original.getRawValue(), updated.getRawValue(), "Raw value unchanged");
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName(), "Config source name unchanged");
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal(), "Config source ordinal unchanged");
        // original immutability
        assertEquals(3, original.getConfigSourcePosition(), "Original position unchanged");
    }

    @Test
    void handleNullConfigSourceName() {
        ConfigValue original = ConfigValue.builder().withName("null.source.prop").withValue("val").withRawValue("val").withConfigSourceName(null).withConfigSourceOrdinal(10).withConfigSourcePosition(1).noProblems().build();
        ConfigValue updated = original.withConfigSourcePosition(5);
        assertEquals(5, updated.getConfigSourcePosition(), "Position must be updated");
        assertNull(updated.getConfigSourceName(), "Null config source name must be preserved");
        assertEquals(10, updated.getConfigSourceOrdinal(), "Ordinal unchanged");
        assertEquals(original.getName(), updated.getName(), "Name unchanged");
        assertEquals(original.getValue(), updated.getValue(), "Value unchanged");
        // original unchanged
        assertEquals(1, original.getConfigSourcePosition(), "Original position unchanged");
    }

    @Test
    void updatePositionWithExtremePositiveValue() {
        ConfigValue original = ConfigValue.builder().withName("extreme.pos").withValue("v").withRawValue("v").withConfigSourceName("src").withConfigSourceOrdinal(0).withConfigSourcePosition(0).noProblems().build();
        ConfigValue updated = original.withConfigSourcePosition(Integer.MAX_VALUE);
        assertEquals(Integer.MAX_VALUE, updated.getConfigSourcePosition(), "Position should be set to Integer.MAX_VALUE");
        assertEquals(original.getName(), updated.getName(), "Name unchanged");
        assertEquals(original.getValue(), updated.getValue(), "Value unchanged");
        assertEquals(original.getRawValue(), updated.getRawValue(), "Raw value unchanged");
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName(), "Config source name unchanged");
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal(), "Ordinal unchanged");
        // original unchanged
        assertEquals(0, original.getConfigSourcePosition(), "Original position unchanged");
    }

    @Test
    void immutableOriginalInstanceVerification() {
        ConfigValue original = ConfigValue.builder().withName("immutable.test").withValue("orig").withRawValue("orig").withConfigSourceName("src").withConfigSourceOrdinal(5).withConfigSourcePosition(2).noProblems().build();
        ConfigValue result = original.withConfigSourcePosition(2);
        // must be a different object even though the data is identical
        assertNotSame(original, result, "A new ConfigValue instance must be created");
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition(), "Positions are equal");
        assertEquals(original.getName(), result.getName(), "Names are equal");
        assertEquals(original.getValue(), result.getValue(), "Values are equal");
        assertEquals(original.getRawValue(), result.getRawValue(), "Raw values are equal");
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName(), "Config source names are equal");
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal(), "Ordinals are equal");
        // original remains untouched
        assertEquals(2, original.getConfigSourcePosition(), "Original position unchanged");
    }

    @Test
    void updatePositionWhenOriginalHasNullProblemsList() {
        // Build via the builder constructor directly to avoid calling noProblems()
        ConfigValue original = new ConfigValue.ConfigValueBuilder().withName("null.problems").withValue("val").withRawValue("val").withConfigSourceName("src").withConfigSourceOrdinal(20).withConfigSourcePosition(// problems list stays null
        4).build();
        ConfigValue updated = original.withConfigSourcePosition(9);
        assertEquals(9, updated.getConfigSourcePosition(), "Position must be updated");
        assertEquals("val", updated.getValue(), "Value must stay intact because problems list is null");
        assertNull(updated.getProblems(), "Problems list should remain null");
        // other fields unchanged
        assertEquals(original.getName(), updated.getName(), "Name unchanged");
        assertEquals(original.getRawValue(), updated.getRawValue(), "Raw value unchanged");
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName(), "Config source name unchanged");
        assertEquals(original.getConfigSourceOrdinal(), updated.getConfigSourceOrdinal(), "Ordinal unchanged");
        // original unchanged
        assertEquals(4, original.getConfigSourcePosition(), "Original position unchanged");
    }
}
