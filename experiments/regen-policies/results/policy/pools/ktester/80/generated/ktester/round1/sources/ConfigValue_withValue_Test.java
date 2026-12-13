package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.List;
import org.junit.jupiter.api.*;
import java.util.Collections;
import java.util.stream.Stream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ConfigValue_withValue_Test {

    /**
     * Creates a baseline {@link ConfigValue} with a full set of metadata.
     *
     * @param withProblems   if {@code true} a dummy problem is added (value will be null)
     * @param nullProblems   if {@code true} the builder never touches the problems field (remains {@code null})
     * @return a freshly built {@code ConfigValue}
     */
    private ConfigValue createBaseConfigValue(boolean withProblems, boolean nullProblems) {
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withName("my.prop").withValue("original").withRawValue("rawOriginal").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(200).withConfigSourcePosition(3).withLineNumber(42);
        if (!nullProblems) {
            if (withProblems) {
                // add a dummy problem – the concrete fields are irrelevant for the test
                ConfigValidationException.Problem problem = new ConfigValidationException.Problem("dummy");
                builder.addProblem(problem);
            } else {
                // creates an empty, non‑null list
                builder.noProblems();
            }
        }
        // When problems are present the builder will null the value automatically.
        return builder.build();
    }

    private static Stream<Arguments> provideValuesWithoutProblems() {
        return Stream.of(Arguments.of("hello", "Original ConfigValue has no problems; new value \"hello\""), Arguments.of(null, "Original ConfigValue has no problems; new value null"));
    }

    /**
     * Verifies that {@code ConfigValue.withValue(String)} returns a new {@code ConfigValue}
     * instance whose {@code value} is replaced while all other metadata stays identical.
     */
    @Test
    void withValueReplacesValueAndKeepsMetadata() {
        // Build an original ConfigValue with a full set of metadata
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("oldValue").withRawValue("oldRaw").withProfile("dev").withConfigSourceName("mySource").withConfigSourceOrdinal(200).withConfigSourcePosition(3).withLineNumber(42).noProblems().build();
        // Apply the method under test
        ConfigValue mutated = original.withValue("newValue");
        // The returned object must be a different instance
        assertNotSame(original, mutated, "withValue should return a new ConfigValue instance");
        // The name and all other metadata must be unchanged
        assertEquals(original.getName(), mutated.getName(), "Name must stay the same");
        assertEquals(original.getRawValue(), mutated.getRawValue(), "Raw value must stay the same");
        assertEquals(original.getProfile(), mutated.getProfile(), "Profile must stay the same");
        assertEquals(original.getSourceName(), mutated.getSourceName(), "Config source name must stay the same");
        assertEquals(original.getSourceOrdinal(), mutated.getSourceOrdinal(), "Config source ordinal must stay the same");
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition(), "Config source position must stay the same");
        assertEquals(original.getLineNumber(), mutated.getLineNumber(), "Line number must stay the same");
        assertEquals(original.getProblems(), mutated.getProblems(), "Problems list must stay the same (empty in this case)");
        // The value must be the one supplied to withValue()
        assertEquals("newValue", mutated.getValue(), "Value must be replaced by the argument of withValue()");
    }

    /**
     * When a {@code ConfigValue} already contains validation problems, the builder
     * clears the {@code value} during {@code build()}. This test ensures that the
     * same behaviour is observed when {@code withValue} is invoked on such an instance.
     */
    @Test
    void withValueOnProblematicConfigValueResultsInNullValue() {
        // Create a dummy problem – the concrete type is not important for the test,
        // only that the list is non‑empty.
        ConfigValidationException.Problem problem = new ConfigValidationException.Problem("dummy");
        // Build a ConfigValue that carries a problem
        ConfigValue problematic = ConfigValue.builder().withName("my.prop").withValue("original").addProblem(// makes the problems list non‑empty
        problem).build();
        // The original instance already has a null value because the builder
        // nulls it when problems are present.
        assertNull(problematic.getValue(), "A ConfigValue built with problems must have a null value");
        // Invoke withValue – the builder will still contain the problem, therefore
        // the resulting ConfigValue must also have a null value.
        ConfigValue after = problematic.withValue("newValue");
        assertNull(after.getValue(), "When problems are present, withValue should still result in a null value");
        assertEquals(problematic.getProblems(), after.getProblems(), "Problems list must be preserved");
        assertEquals(problematic.getName(), after.getName(), "Name must be preserved");
    }

    // -------------------------------------------------------------------------
    @ParameterizedTest(name = "[{index}] value = {0}")
    @MethodSource("provideValuesWithoutProblems")
    void withValueWithoutExistingProblems(String newValue, String description) {
        // original has no problems (empty list)
        ConfigValue original = createBaseConfigValue(false, false);
        assertFalse(original.hasProblems(), "pre‑condition: original must have no problems");
        ConfigValue mutated = original.withValue(newValue);
        // value must be replaced (null is allowed)
        assertEquals(newValue, mutated.getValue(), "mutated value must match the supplied argument");
        // problems list must stay empty (not become null)
        assertEquals(Collections.emptyList(), mutated.getProblems(), "problems list should remain empty");
        // other metadata must be unchanged
        assertEquals(original.getName(), mutated.getName());
        assertEquals(original.getRawValue(), mutated.getRawValue());
        assertEquals(original.getProfile(), mutated.getProfile());
        assertEquals(original.getSourceName(), mutated.getSourceName());
        assertEquals(original.getSourceOrdinal(), mutated.getSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), mutated.getLineNumber());
    }

    // -------------------------------------------------------------------------
    @Test
    void withValueWithExistingProblems() {
        // original contains a problem → value is already null
        ConfigValue original = createBaseConfigValue(true, false);
        assertTrue(original.hasProblems(), "pre‑condition: original must have problems");
        assertNull(original.getValue(), "pre‑condition: value must be null when problems exist");
        ConfigValue mutated = original.withValue("newValue");
        // Builder still contains the problem, therefore value stays null
        assertNull(mutated.getValue(), "value must remain null when problems are present");
        assertTrue(mutated.hasProblems(), "mutated instance must still report having problems");
        assertEquals(original.getProblems(), mutated.getProblems(), "problem list must be preserved");
    }

    // -------------------------------------------------------------------------
    @Test
    void withValueDoesNotAlterOtherFields() {
        ConfigValue original = createBaseConfigValue(false, false);
        ConfigValue mutated = original.withValue("updated");
        // Verify each piece of metadata unchanged
        assertEquals(original.getName(), mutated.getName());
        assertEquals(original.getRawValue(), mutated.getRawValue());
        assertEquals(original.getProfile(), mutated.getProfile());
        assertEquals(original.getSourceName(), mutated.getSourceName());
        assertEquals(original.getSourceOrdinal(), mutated.getSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), mutated.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), mutated.getLineNumber());
        // Only the value differs
        assertEquals("updated", mutated.getValue());
    }

    // -------------------------------------------------------------------------
    @Test
    void withValueReturnsNewInstanceAndDoesNotMutateOriginal() {
        ConfigValue original = createBaseConfigValue(false, false);
        String originalValue = original.getValue();
        ConfigValue mutated = original.withValue("newValue");
        // New instance
        assertNotSame(original, mutated, "should return a new ConfigValue instance");
        // Original untouched
        assertEquals(originalValue, original.getValue(), "original value must stay unchanged");
        // Mutated has the new value
        assertEquals("newValue", mutated.getValue());
        // No problems introduced
        assertFalse(mutated.hasProblems());
    }

    // -------------------------------------------------------------------------
    @Test
    void withValueWhenOriginalProblemsListIsNull() {
        // Build without ever touching the problems field → it stays null
        ConfigValue original = createBaseConfigValue(false, true);
        assertNull(original.getProblems(), "pre‑condition: problems list is null");
        assertFalse(original.hasProblems(), "pre‑condition: hasProblems() must be false");
        ConfigValue mutated = original.withValue("test");
        // Value is set, problems list stays null
        assertEquals("test", mutated.getValue());
        assertNull(mutated.getProblems(), "problems list must remain null");
        assertFalse(mutated.hasProblems(), "hasProblems() must stay false");
    }

    // -------------------------------------------------------------------------
    @Test
    void withValueWithEmptyStringValue() {
        ConfigValue original = createBaseConfigValue(false, false);
        ConfigValue mutated = original.withValue("");
        assertEquals("", mutated.getValue(), "empty string must be accepted as value");
        assertFalse(mutated.hasProblems(), "no problems should be introduced");
    }

    // -------------------------------------------------------------------------
    @Test
    void withValueWithSameValueAsOriginal() {
        ConfigValue original = createBaseConfigValue(false, false);
        String sameValue = original.getValue();
        ConfigValue mutated = original.withValue(sameValue);
        assertNotSame(original, mutated, "should still create a new instance");
        assertEquals(sameValue, mutated.getValue(), "value must be identical to original");
        assertEquals(original.getValue(), mutated.getValue(), "both original and mutated values must be the same");
    }

    // -------------------------------------------------------------------------
    @Test
    void withValuePreservesProfileAndLineNumber() {
        ConfigValue original = createBaseConfigValue(false, false);
        ConfigValue mutated = original.withValue("someValue");
        assertEquals("dev", mutated.getProfile(), "profile must be preserved");
        assertEquals(42, mutated.getLineNumber(), "line number must be preserved");
        assertEquals("someValue", mutated.getValue(), "value must be the supplied one");
        assertFalse(mutated.hasProblems(), "no problems should be introduced");
    }

    // -------------------------------------------------------------------------
    @Test
    void withValueWithNullName() {
        // Build a ConfigValue without a name (skip withName)
        ConfigValue.ConfigValueBuilder builder = ConfigValue.builder().withValue("original").withRawValue("raw").withProfile("dev").withConfigSourceName("src").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(10).// ensure problems list is empty, not null
        noProblems();
        ConfigValue original = builder.build();
        assertNull(original.getName(), "pre‑condition: name is null");
        ConfigValue mutated = original.withValue("val");
        assertNull(mutated.getName(), "name must remain null after withValue");
        assertEquals("val", mutated.getValue(), "value must be set to supplied argument");
        assertFalse(mutated.hasProblems(), "no problems should be introduced");
    }
}
