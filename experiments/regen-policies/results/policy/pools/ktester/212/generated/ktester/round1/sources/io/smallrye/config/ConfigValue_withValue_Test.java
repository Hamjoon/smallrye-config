package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.Collections;
import java.util.List;
import static org.mockito.Mockito.*;

class ConfigValue_withValue_Test {

    @Test
    void withValueShouldReplaceValueOnly() {
        // given – a fully populated ConfigValue instance
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("oldValue").withRawValue("rawOld").withConfigSourceName("mySource").withConfigSourceOrdinal(200).withConfigSourcePosition(3).withLineNumber(42).build();
        // when – we invoke withValue with a new value
        ConfigValue cloned = original.withValue("newValue");
        // then – the new instance has the new value
        assertEquals("newValue", cloned.getValue(), "Cloned ConfigValue should contain the new value");
        // but the raw value, name and all other metadata stay the same
        assertEquals("rawOld", cloned.getRawValue(), "Raw value must be unchanged");
        assertEquals("my.prop", cloned.getName(), "Name must be unchanged");
        assertEquals("mySource", cloned.getConfigSourceName(), "Config source name must be unchanged");
        assertEquals(200, cloned.getConfigSourceOrdinal(), "Config source ordinal must be unchanged");
        assertEquals(3, cloned.getConfigSourcePosition(), "Config source position must be unchanged");
        assertEquals(42, cloned.getLineNumber(), "Line number must be unchanged");
    }

    @Test
    void withValueMustNotMutateOriginalInstance() {
        // given – an original ConfigValue
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("original").withRawValue("rawOriginal").build();
        // when – we create a new instance with a different value
        ConfigValue cloned = original.withValue("changed");
        // then – the original still holds its initial value
        assertEquals("original", original.getValue(), "Original ConfigValue must keep its original value");
        assertEquals("rawOriginal", original.getRawValue(), "Original raw value must stay the same");
        // and the cloned instance reflects the new value
        assertEquals("changed", cloned.getValue(), "Cloned ConfigValue should contain the changed value");
    }

    @Test
    void withValueWhenValueIsNullShouldResultInNullValue() {
        // given – a ConfigValue with a non‑null value
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("notNull").build();
        // when – we replace the value with null
        ConfigValue cloned = original.withValue(null);
        // then – the cloned instance reports a null value
        assertNull(cloned.getValue(), "Cloned ConfigValue should have a null value when null is supplied");
        // original stays unchanged
        assertEquals("notNull", original.getValue(), "Original ConfigValue must remain unchanged");
    }

    /**
     * Verify that {@code withValue} correctly substitutes a wide range of
     * possible input strings (including {@code null} and empty) while leaving
     * all other metadata untouched.
     */
    @ParameterizedTest(name = "withValue should replace value with \"{0}\"")
    @NullAndEmptySource
    @ValueSource(strings = { "simple", "   leadingSpace", "trailingSpace   ", // Unicode characters
    "特殊字符", // Quotes inside the string
    "\"quoted\"" })
    void withValueReplacesVariousValues(String newValue) {
        ConfigValue original = ConfigValue.builder().withName("prop.name").withValue("initial").withRawValue("rawInit").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(10).noProblems().build();
        ConfigValue cloned = original.withValue(newValue);
        assertEquals(newValue, cloned.getValue(), () -> "Cloned ConfigValue should contain the supplied value: " + newValue);
        // all other fields must be identical to the original
        assertAll("metadata unchanged", () -> assertEquals(original.getName(), cloned.getName()), () -> assertEquals(original.getRawValue(), cloned.getRawValue()), () -> assertEquals(original.getConfigSourceName(), cloned.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), cloned.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), cloned.getConfigSourcePosition()), () -> assertEquals(original.getLineNumber(), cloned.getLineNumber()), () -> assertEquals(original.getProblems(), cloned.getProblems()));
    }

    /**
     * When the original {@code ConfigValue} contains validation problems,
     * the builder forces the {@code value} to {@code null}. This test
     * confirms that {@code withValue} does not magically override that rule
     * and that the problems list is preserved.
     */
    @Test
    void withValuePreservesProblemsAndNullifiesValueWhenProblemsExist() {
        // Create a dummy Problem instance using Mockito
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problems = Collections.singletonList(problem);
        ConfigValue original = ConfigValue.builder().withName("prop.withProblems").withValue(// will be discarded because of problems
        "someValue").withRawValue("raw").withProblems(problems).build();
        // Builder nullifies the value when problems are present
        assertNull(original.getValue(), "Original value should be null when problems are present");
        // Attempt to replace the value with a non‑null string
        ConfigValue cloned = original.withValue("newValue");
        // The cloned instance must still report a null value
        assertNull(cloned.getValue(), "Cloned value must be null when the original ConfigValue carries validation problems");
        // Problems list must be carried over unchanged
        assertEquals(problems, cloned.getProblems(), "Problems list should be preserved unchanged after withValue");
        // All other metadata stays the same
        assertAll("metadata unchanged", () -> assertEquals(original.getName(), cloned.getName()), () -> assertEquals(original.getRawValue(), cloned.getRawValue()), () -> assertEquals(original.getConfigSourceName(), cloned.getConfigSourceName()), () -> assertEquals(original.getConfigSourceOrdinal(), cloned.getConfigSourceOrdinal()), () -> assertEquals(original.getConfigSourcePosition(), cloned.getConfigSourcePosition()), () -> assertEquals(original.getLineNumber(), cloned.getLineNumber()));
    }

    /**
     * Ensure that the profile information (derived from a profiled property name)
     * survives a {@code withValue} call.
     */
    @Test
    void withValueKeepsProfileField() {
        ConfigValue original = ConfigValue.builder().withName("%dev.my.prop").withProfile("dev").withValue("old").withRawValue("rawOld").build();
        ConfigValue cloned = original.withValue("new");
        assertEquals("dev", cloned.getProfile(), "Profile must be unchanged after withValue");
        assertEquals("%dev.my.prop", cloned.getName(), "Name must stay the same");
        assertEquals("rawOld", cloned.getRawValue(), "Raw value must stay unchanged");
    }
}
