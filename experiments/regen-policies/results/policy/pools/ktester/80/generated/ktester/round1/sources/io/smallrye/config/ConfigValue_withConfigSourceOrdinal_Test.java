package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withConfigSourceOrdinal_Test {

    /**
     * Asserts that all fields except the ordinal are equal between two instances.
     */
    private void assertOtherFieldsUnchanged(ConfigValue original, ConfigValue modified) {
        assertEquals(original.getName(), modified.getName(), "Name must be unchanged");
        assertEquals(original.getValue(), modified.getValue(), "Value must be unchanged");
        assertEquals(original.getRawValue(), modified.getRawValue(), "Raw value must be unchanged");
        assertEquals(original.getSourceName(), modified.getSourceName(), "Source name must be unchanged");
        assertEquals(original.getConfigSourcePosition(), modified.getConfigSourcePosition(), "Config source position must be unchanged");
        assertEquals(original.getLineNumber(), modified.getLineNumber(), "Line number must be unchanged");
        assertEquals(original.getProfile(), modified.getProfile(), "Profile must be unchanged");
    }

    static Stream<Integer> ordinalWithoutProblemsProvider() {
        return Stream.of(200);
    }

    static Stream<Integer> ordinalWithEmptyProblemsProvider() {
        return Stream.of(150);
    }

    static Stream<Integer> ordinalWithProblemsProvider() {
        return Stream.of(300);
    }

    static Stream<Integer> edgeCaseOrdinalsProvider() {
        return Stream.of(-1, 0, Integer.MAX_VALUE);
    }

    @Test
    void withConfigSourceOrdinal_ShouldReplaceOrdinalAndPreserveOtherFields() {
        // given – a fully populated ConfigValue instance
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("originalValue").withRawValue("originalRaw").withProfile("dev").withConfigSourceName("originalSource").withConfigSourceOrdinal(10).withConfigSourcePosition(5).withLineNumber(2).noProblems().build();
        // when – we change only the config source ordinal
        ConfigValue modified = original.withConfigSourceOrdinal(20);
        // then – the new instance reflects the new ordinal
        assertEquals(20, modified.getSourceOrdinal(), "The source ordinal must be the one supplied to withConfigSourceOrdinal()");
        // and – all other attributes stay identical
        assertEquals(original.getName(), modified.getName(), "Name must be unchanged");
        assertEquals(original.getValue(), modified.getValue(), "Value must be unchanged");
        assertEquals(original.getRawValue(), modified.getRawValue(), "Raw value must be unchanged");
        assertEquals(original.getSourceName(), modified.getSourceName(), "Source name must be unchanged");
        assertEquals(original.getConfigSourcePosition(), modified.getConfigSourcePosition(), "Config source position must be unchanged");
        assertEquals(original.getLineNumber(), modified.getLineNumber(), "Line number must be unchanged");
        assertEquals(original.getProfile(), modified.getProfile(), "Profile must be unchanged");
        // and – the original instance is not mutated
        assertEquals(10, original.getSourceOrdinal(), "Original ConfigValue must keep its original ordinal");
    }

    @Test
    void withConfigSourceOrdinal_OnValueWithoutExplicitOrdinal_ShouldSetGivenOrdinal() {
        // given – a ConfigValue built without an explicit ordinal (defaults to 0)
        ConfigValue original = ConfigValue.builder().withName("another.prop").withValue("value").build();
        // when – we set a new ordinal
        ConfigValue modified = original.withConfigSourceOrdinal(42);
        // then – the new ordinal is present
        assertEquals(42, modified.getSourceOrdinal(), "Ordinal supplied to withConfigSourceOrdinal must be reflected in the result");
        // and – other fields are still the same as the original
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getSourceName(), modified.getSourceName());
        // original stays unchanged (ordinal still 0)
        assertEquals(0, original.getSourceOrdinal(), "Original ConfigValue should retain its default ordinal");
    }

    /**
     * ---------- Ordinal Update Without Problems ----------
     */
    @ParameterizedTest(name = "{index}: ordinal={0}")
    @MethodSource("ordinalWithoutProblemsProvider")
    void ordinalUpdateWithoutProblems(int newOrdinal) {
        ConfigValue original = ConfigValue.builder().withName("prop.no.problems").withValue("originalValue").withRawValue("raw").withProfile("dev").withConfigSourceName("source").withConfigSourceOrdinal(5).withConfigSourcePosition(1).withLineNumber(// problems == null
        10).noProblems().build();
        ConfigValue modified = original.withConfigSourceOrdinal(newOrdinal);
        assertNotSame(original, modified, "A new ConfigValue instance must be returned");
        assertEquals(newOrdinal, modified.getSourceOrdinal(), "Ordinal must be updated");
        assertEquals("originalValue", modified.getValue(), "Value must stay the same");
        assertFalse(modified.hasProblems(), "hasProblems() must be false");
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Ordinal Update With Empty Problems ----------
     */
    @ParameterizedTest(name = "{index}: ordinal={0}")
    @MethodSource("ordinalWithEmptyProblemsProvider")
    void ordinalUpdateWithEmptyProblems(int newOrdinal) {
        ConfigValue original = ConfigValue.builder().withName("prop.empty.problems").withValue("originalValue").withRawValue("raw").withConfigSourceOrdinal(// will set problems = emptyList()
        7).noProblems().build();
        ConfigValue modified = original.withConfigSourceOrdinal(newOrdinal);
        assertNotSame(original, modified);
        assertEquals(newOrdinal, modified.getSourceOrdinal());
        assertEquals("originalValue", modified.getValue());
        assertFalse(modified.hasProblems(), "Empty problems list should be treated as no problems");
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Ordinal Update With Problems (value becomes null) ----------
     */
    @ParameterizedTest(name = "{index}: ordinal={0}")
    @MethodSource("ordinalWithProblemsProvider")
    void ordinalUpdateWithProblems(int newOrdinal) {
        // create a mock Problem – the concrete implementation is irrelevant for the test
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("msg");
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(problem);
        ConfigValue original = ConfigValue.builder().withName("prop.with.problems").// will be cleared because problems are non‑empty
        withValue("originalValue").withRawValue("raw").withConfigSourceOrdinal(9).withProblems(problems).build();
        ConfigValue modified = original.withConfigSourceOrdinal(newOrdinal);
        assertNotSame(original, modified);
        assertEquals(newOrdinal, modified.getSourceOrdinal());
        assertNull(modified.getValue(), "Value must be null when problems are present");
        assertTrue(modified.hasProblems(), "hasProblems() must be true");
        assertEquals(1, modified.getProblems().size(), "Problem count must be preserved");
        assertSame(problem, modified.getProblems().get(0), "The original problem instance must be retained");
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Edge Cases: negative, zero, MAX_VALUE ----------
     */
    @ParameterizedTest(name = "ordinal={0}")
    @MethodSource("edgeCaseOrdinalsProvider")
    void ordinalUpdateEdgeCases(int newOrdinal) {
        ConfigValue original = ConfigValue.builder().withName("edge.case").withValue("originalValue").withRawValue("raw").withConfigSourceOrdinal(1).build();
        ConfigValue modified = original.withConfigSourceOrdinal(newOrdinal);
        assertNotSame(original, modified);
        assertEquals(newOrdinal, modified.getSourceOrdinal());
        assertEquals("originalValue", modified.getValue());
        assertFalse(modified.hasProblems());
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Ordinal Update With Existing Problems (value already null) ----------
     */
    @Test
    void ordinalUpdateWithExistingProblemsValueNull() {
        ConfigValidationException.Problem p1 = new ConfigValidationException.Problem("msg1");
        ConfigValidationException.Problem p2 = new ConfigValidationException.Problem("msg2");
        List<ConfigValidationException.Problem> problems = new ArrayList<>();
        problems.add(p1);
        problems.add(p2);
        ConfigValue original = ConfigValue.builder().withName("prop.existing.problems").// will be cleared because problems are non‑empty
        withValue("shouldBeNull").withRawValue("raw").withConfigSourceOrdinal(3).withProblems(problems).build();
        ConfigValue modified = original.withConfigSourceOrdinal(400);
        assertNotSame(original, modified);
        assertEquals(400, modified.getSourceOrdinal());
        assertNull(modified.getValue(), "Value must stay null when problems already existed");
        assertTrue(modified.hasProblems());
        assertEquals(2, modified.getProblems().size());
        assertTrue(modified.getProblems().containsAll(problems));
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Preserve Profile and ConfigSourceName ----------
     */
    @Test
    void ordinalUpdatePreservesProfileAndSourceName() {
        ConfigValue original = ConfigValue.builder().withName("prop.profile").withValue("originalValue").withRawValue("raw").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(11).noProblems().build();
        ConfigValue modified = original.withConfigSourceOrdinal(250);
        assertNotSame(original, modified);
        assertEquals(250, modified.getSourceOrdinal());
        assertEquals("dev", modified.getProfile(), "Profile must be preserved");
        assertEquals("mySource", modified.getSourceName(), "Config source name must be preserved");
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Preserve Position and LineNumber ----------
     */
    @Test
    void ordinalUpdatePreservesPositionAndLineNumber() {
        ConfigValue original = ConfigValue.builder().withName("prop.position").withValue("originalValue").withRawValue("raw").withConfigSourceOrdinal(12).withConfigSourcePosition(5).withLineNumber(42).noProblems().build();
        ConfigValue modified = original.withConfigSourceOrdinal(123);
        assertNotSame(original, modified);
        assertEquals(123, modified.getSourceOrdinal());
        assertEquals(5, modified.getConfigSourcePosition(), "Config source position must be unchanged");
        assertEquals(42, modified.getLineNumber(), "Line number must be unchanged");
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Idempotent Same Ordinal ----------
     */
    @Test
    void ordinalUpdateIdempotentSameOrdinal() {
        ConfigValue original = ConfigValue.builder().withName("prop.idempotent").withValue("originalValue").withRawValue("raw").withConfigSourceOrdinal(100).noProblems().build();
        ConfigValue modified = original.withConfigSourceOrdinal(100);
        assertNotSame(original, modified, "Even when the ordinal is unchanged a new instance must be returned");
        assertEquals(100, modified.getSourceOrdinal());
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Ordinal Update With Integer.MIN_VALUE ----------
     */
    @Test
    void ordinalUpdateWithMinValue() {
        ConfigValue original = ConfigValue.builder().withName("prop.min").withValue("originalValue").withRawValue("raw").withConfigSourceOrdinal(0).noProblems().build();
        ConfigValue modified = original.withConfigSourceOrdinal(Integer.MIN_VALUE);
        assertNotSame(original, modified);
        assertEquals(Integer.MIN_VALUE, modified.getSourceOrdinal());
        assertOtherFieldsUnchanged(original, modified);
    }

    /**
     * ---------- Preserve Problems List Instance ----------
     */
    @Test
    void ordinalUpdatePreservesProblemsListInstance() {
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("msg");
        ConfigValue original = ConfigValue.builder().withName("prop.same.list").withValue("originalValue").withRawValue("raw").// creates a mutable list inside the builder
        addProblem(problem).build();
        List<ConfigValidationException.Problem> originalProblems = original.getProblems();
        ConfigValue modified = original.withConfigSourceOrdinal(555);
        assertNotSame(original, modified);
        assertEquals(555, modified.getSourceOrdinal());
        assertTrue(modified.hasProblems());
        assertEquals(1, modified.getProblems().size());
        // The list instance must be the same (builder.from() copies the reference)
        assertSame(originalProblems, modified.getProblems(), "The problems list reference must be preserved across the copy");
        assertOtherFieldsUnchanged(original, modified);
    }
}
