package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ConfigValue_withProfile_Test {

    @Test
    void withProfileAddsProfileAndLeavesOtherFieldsIntact() {
        // Build a ConfigValue with a few explicit fields
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("originalValue").withRawValue("originalRaw").withConfigSourceName("source").withConfigSourceOrdinal(100).withConfigSourcePosition(1).withLineNumber(42).build();
        // Apply a profile
        ConfigValue profiled = original.withProfile("dev");
        // The new instance must contain the profile
        assertEquals("dev", profiled.getProfile(), "The returned ConfigValue should contain the supplied profile");
        // All other attributes must be equal to the original ones
        assertEquals(original.getName(), profiled.getName());
        assertEquals(original.getValue(), profiled.getValue());
        assertEquals(original.getRawValue(), profiled.getRawValue());
        assertEquals(original.getConfigSourceName(), profiled.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), profiled.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), profiled.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), profiled.getLineNumber());
        // The original instance must stay unchanged (profile stays null)
        assertNull(original.getProfile(), "The original ConfigValue must not be mutated by withProfile");
    }

    @Test
    void withProfileCreatesANewInstance() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("value").build();
        ConfigValue withProfile = base.withProfile("prod");
        // Ensure a different object is returned
        assertNotSame(base, withProfile, "withProfile should return a new ConfigValue instance");
        // Original must stay without a profile
        assertNull(base.getProfile());
        // New instance must have the profile set
        assertEquals("prod", withProfile.getProfile());
    }

    @Test
    void withProfileViaBuilderFromEqualsDirectWithProfile() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("v").build();
        // Using the builder returned by from()
        ConfigValue viaBuilder = base.from().withProfile("stage").build();
        // Direct call to withProfile should give an equivalent result
        ConfigValue direct = base.withProfile("stage");
        assertEquals(direct, viaBuilder, "ConfigValue produced via from().withProfile(...).build() must be equal to direct withProfile call");
    }

    @Test
    @DisplayName("Case: original has problems → value becomes null, profile set")
    void withProfileWhenProblemsNonEmpty() {
        // Create a dummy problem instance
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        List<ConfigValidationException.Problem> problems = Collections.singletonList(problem);
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("valueWithProblem").// non‑empty problems list
        withProblems(problems).build();
        ConfigValue result = original.withProfile("test");
        // Problems must be preserved
        assertEquals(problems, result.getProblems(), "Problems list should be carried over to the new instance");
        // Because problems are present, value must be null per builder logic
        assertNull(result.getValue(), "When problems are present, the built ConfigValue must have a null value");
        // Profile is set correctly
        assertEquals("test", result.getProfile());
        // All other fields stay identical
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getRawValue(), result.getRawValue());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
    }

    @Test
    @DisplayName("Case: null profile, empty problems list (via noProblems())")
    void withProfileNullProfileEmptyProblems() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue(// creates an explicit empty list
        "unchanged").noProblems().build();
        ConfigValue result = original.withProfile(null);
        assertNull(result.getProfile(), "Resulting profile should be null");
        assertEquals("unchanged", result.getValue(), "Value must stay unchanged when problems list is empty");
        assertEquals(original.getProblems(), result.getProblems(), "Problems list (empty) should be preserved");
    }

    @Test
    @DisplayName("Case: null profile, problems field never initialised (null)")
    void withProfileNullProfileProblemsNull() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue(// problems stays null
        "stillThere").build();
        ConfigValue result = original.withProfile(null);
        assertNull(result.getProfile(), "Resulting profile should be null");
        assertEquals("stillThere", result.getValue(), "When problems == null, value must stay unchanged");
        assertNull(result.getProblems(), "Problems should remain null");
    }

    @Test
    @DisplayName("Case: override existing profile")
    void withProfileOverridesExistingProfile() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withProfile("dev").build();
        ConfigValue result = original.withProfile("qa");
        // New profile applied
        assertEquals("qa", result.getProfile());
        // Original stays unchanged
        assertEquals("dev", original.getProfile());
        // All other attributes are identical
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getRawValue(), result.getRawValue());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler());
        assertEquals(original.getProblems(), result.getProblems());
    }

    @Test
    @DisplayName("Case: null profile with existing non‑empty problems")
    void withProfileNullProfileExistingProblems() {
        ConfigValidationException.Problem problem = mock(ConfigValidationException.Problem.class);
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("original").withProfile("dev").// creates a non‑empty problems list
        addProblem(problem).build();
        ConfigValue result = original.withProfile(null);
        assertNull(result.getProfile(), "Resulting profile should be null");
        assertNull(result.getValue(), "When problems are present, the new ConfigValue must have a null value");
        assertEquals(Collections.singletonList(problem), result.getProblems(), "Problems list must be preserved");
    }

    @Test
    @DisplayName("Case: preserve lineNumber and extendedExpressionHandler")
    void withProfilePreservesOptionalFields() {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("value").withLineNumber(42).withExtendedExpressionHandler("handlerX").build();
        ConfigValue result = original.withProfile("prod");
        assertEquals("prod", result.getProfile());
        assertEquals(42, result.getLineNumber(), "lineNumber must be copied");
        assertEquals("handlerX", result.getExtendedExpressionHandler(), "extendedExpressionHandler must be copied");
    }

    @Test
    @DisplayName("Case: equals / hashCode differ when profile differs")
    void equalsAndHashCodeDifferWhenProfileDiffers() {
        ConfigValue base = ConfigValue.builder().withName("my.prop").withValue("123").build();
        ConfigValue withProfile = base.withProfile("test");
        // Equality must be false because profile is part of the equality contract
        assertNotEquals(base, withProfile, "Instances with different profiles must not be equal");
        // Hash codes should differ as well (not a strict requirement but expected)
        assertNotEquals(base.hashCode(), withProfile.hashCode(), "Hash codes should differ when profiles differ");
    }

    /* -------------------------------------------------------------
     *  Parameterized test for the basic “profile string” variations
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "withProfile(''{0}'') on a simple ConfigValue")
    @CsvSource({ "'dev'", "'test'", "'prod'", "'staging'" })
    void withProfileBasicParameterized(String profile) {
        ConfigValue original = ConfigValue.builder().withName("my.prop").withValue("val").withRawValue("raw").withConfigSourceName("src").withConfigSourceOrdinal(200).withConfigSourcePosition(2).withLineNumber(7).withExtendedExpressionHandler("handler").build();
        ConfigValue result = original.withProfile(profile);
        assertEquals(profile, result.getProfile());
        assertEquals(original.getName(), result.getName());
        assertEquals(original.getValue(), result.getValue());
        assertEquals(original.getRawValue(), result.getRawValue());
        assertEquals(original.getConfigSourceName(), result.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), result.getConfigSourceOrdinal());
        assertEquals(original.getConfigSourcePosition(), result.getConfigSourcePosition());
        assertEquals(original.getLineNumber(), result.getLineNumber());
        assertEquals(original.getExtendedExpressionHandler(), result.getExtendedExpressionHandler());
        assertNull(original.getProfile(), "Original must stay unchanged");
    }
}
