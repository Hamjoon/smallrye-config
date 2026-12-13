package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import io.smallrye.config.ConfigValidationException.Problem;
import org.junit.jupiter.api.extension.ExtendWith;
import static io.smallrye.config.ConfigValidationException.Problem;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;

@ExtendWith(MockitoExtension.class)
class ConfigValue_from_Test {

    private ConfigValue original;

    private Problem mockProblem;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real Problem instance (no mocking needed)
        Problem problem = new Problem("dummy problem");
        List<Problem> problems = new ArrayList<>();
        problems.add(problem);
        // Build a ConfigValue with all mutable fields populated
        original = ConfigValue.builder().withName("my.prop").withValue("value").withRawValue("value").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(123).withConfigSourcePosition(5).withLineNumber(42).withProblems(problems).build();
    }

    /**
     * Provides a stream of {@link ConfigValue} instances that represent the
     * different scenarios described in the JSON test cases.
     */
    private static Stream<Arguments> configValueProvider() {
        // 1. All fields non‑null, with a non‑empty problems list
        Problem p1 = new Problem("invalid number format");
        ConfigValue cvAllFields = ConfigValue.builder().withName("my.prop").withValue("123").withRawValue("123").withProfile("dev").withConfigSourceName("sourceA").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(42).withProblems(List.of(p1)).build();
        // 2. All reference fields empty strings, primitives at defaults
        ConfigValue cvAllNulls = ConfigValue.builder().withName("").withValue("").withRawValue("").withProfile("").withConfigSourceName("").withConfigSourceOrdinal(0).withConfigSourcePosition(0).withLineNumber(-1).build();
        // 3. Empty strings and an explicit empty problems list
        ConfigValue cvEmptyStrings = ConfigValue.builder().withName("").withValue("").withRawValue("").withProfile("").withConfigSourceName("").withConfigSourceOrdinal(5).withConfigSourcePosition(2).withLineNumber(-1).withProblems(Collections.emptyList()).build();
        // 4. Problems field is null (no call to withProblems)
        ConfigValue cvNoProblemsField = ConfigValue.builder().withName("prop.with.problems").withValue("value").withRawValue("value").withProfile("test").withConfigSourceName("src").withConfigSourceOrdinal(200).withConfigSourcePosition(3).withLineNumber(10).build();
        // 5. Large lineNumber value
        Problem p5 = new Problem("some warning");
        ConfigValue cvLargeLineNumber = ConfigValue.builder().withName("line.number.test").withValue("abc").withRawValue("abc").withProfile("prod").withConfigSourceName("file").withConfigSourceOrdinal(300).withConfigSourcePosition(4).withLineNumber(9999).withProblems(List.of(p5)).build();
        // 6. Profiled name (starts with '%')
        ConfigValue cvProfiledName = ConfigValue.builder().withName("%dev.my.prop").withValue("devValue").withRawValue("devValue").withProfile("dev").withConfigSourceName("profileSource").withConfigSourceOrdinal(400).withConfigSourcePosition(5).withLineNumber(0).withProblems(Collections.emptyList()).build();
        return Stream.of(Arguments.of(cvAllFields, "All fields non‑null with a non‑empty problems list"), Arguments.of(cvAllNulls, "All reference fields empty strings, primitives at defaults"), Arguments.of(cvEmptyStrings, "Empty strings and explicit empty problems list"), Arguments.of(cvNoProblemsField, "Problems field is null (no problems added)"), Arguments.of(cvLargeLineNumber, "Boundary test for a large lineNumber value"), Arguments.of(cvProfiledName, "Profiled property name starting with '%'"));
    }

    @Test
    void fromCreatesExactCloneWhenBuilderIsUnmodified() {
        ConfigValue cloned = original.from().build();
        // The builder produced by `from()` should copy every field, therefore the resulting object must be equal
        assertEquals(original, cloned, "Cloned ConfigValue should be equal to the original");
        // Verify that the problems list contents are equal (reference equality is not guaranteed)
        assertEquals(original.getProblems(), cloned.getProblems(), "Problem list contents should be equal when cloning");
    }

    @Test
    void fromAllowsSelectiveModificationWhilePreservingOtherFields() {
        String newName = "my.prop.cloned";
        ConfigValue modified = original.from().withName(newName).build();
        // Name must be changed
        assertEquals(newName, modified.getName());
        // All other fields must stay identical to the original
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getProfile(), modified.getProfile());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), modified.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), modified.getLineNumber());
        assertEquals(original.getProblems(), modified.getProblems());
        // The two objects must not be equal because the name differs
        assertNotEquals(original, modified, "Objects with different names should not be equal");
    }

    @Test
    void fromHandlesNullProblemsGracefully() {
        // Build a ConfigValue without problems
        ConfigValue noProblems = ConfigValue.builder().withName("no.problems").withValue("val").withRawValue("val").build();
        ConfigValue cloned = noProblems.from().build();
        // Both should report no problems
        assertTrue(noProblems.getProblems() == null || noProblems.getProblems().isEmpty(), "Original should have no problems");
        assertTrue(cloned.getProblems() == null || cloned.getProblems().isEmpty(), "Cloned should also have no problems");
        // Equality must hold
        assertEquals(noProblems, cloned);
    }

    /**
     * Verifies that {@link ConfigValue#from()} creates a builder that, when built,
     * yields a {@link ConfigValue} equal to the original instance for a variety of
     * input configurations.
     *
     * @param original    the {@link ConfigValue} used as the source for {@code from()}
     * @param description textual description of the scenario (used for test naming)
     */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("configValueProvider")
    void fromProducesExactCloneForVariousScenarios(ConfigValue original, String description) {
        // Act: obtain a builder from the original and build a new instance
        ConfigValue cloned = original.from().build();
        // Assert: the cloned instance must be equal to the original
        assertEquals(original, cloned, () -> "Cloned ConfigValue should be equal to the original for scenario: " + description);
        // Additional sanity checks for the problems collection:
        // - If the original had a non‑null, non‑empty list, the cloned list should contain the same elements.
        // - If the original had no problems (null or empty), the cloned instance should also report no problems.
        if (original.getProblems() == null || original.getProblems().isEmpty()) {
            assertTrue(cloned.getProblems() == null || cloned.getProblems().isEmpty(), "Cloned should also have no problems for scenario: " + description);
        } else {
            assertNotNull(cloned.getProblems(), "Cloned problems list must not be null");
            assertEquals(original.getProblems().size(), cloned.getProblems().size(), "Problems list size must be preserved");
            assertIterableEquals(original.getProblems(), cloned.getProblems(), "Problems list contents must be preserved");
        }
    }

    /**
     * Ensures that modifications performed on the builder returned by {@code from()}
     * do not affect the original {@link ConfigValue} instance.
     */
    @Test
    void fromBuilderModificationDoesNotMutateOriginal() {
        // Arrange: obtain a builder and change several fields
        ConfigValue.ConfigValueBuilder builder = original.from().withName("changed.name").withValue("changed.value").withConfigSourceOrdinal(999);
        // Act: build the modified instance
        ConfigValue modified = builder.build();
        // Assert: original remains unchanged
        assertEquals("my.prop", original.getName(), "Original name must stay unchanged");
        assertEquals("value", original.getValue(), "Original value must stay unchanged");
        assertEquals(123, original.getConfigSourceOrdinal(), "Original ordinal must stay unchanged");
        // Modified instance reflects the changes
        assertEquals("changed.name", modified.getName());
        assertEquals("changed.value", modified.getValue());
        assertEquals(999, modified.getConfigSourceOrdinal());
    }
}
